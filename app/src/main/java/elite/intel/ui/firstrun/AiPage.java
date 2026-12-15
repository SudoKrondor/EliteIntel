package elite.intel.ui.firstrun;

import elite.intel.ai.ProviderEnum;
import elite.intel.ai.brain.health.AiServiceCheck;
import elite.intel.ai.brain.health.AiServiceVerdict;
import elite.intel.ai.brain.inference.lmstudio.LmStudioDefaults;
import elite.intel.ai.brain.inference.lmstudio.install.GpuRequirement;
import elite.intel.ai.brain.inference.lmstudio.install.LmStudioSetupOffer;
import elite.intel.session.SystemSession;
import elite.intel.setup.SetupCheck;
import elite.intel.ui.dialog.HudConfirmDialog;
import elite.intel.ui.widget.HudText;
import elite.intel.ui.theme.AppTheme;
import elite.intel.ui.widget.HudComboBox;
import elite.intel.util.BrowserUtil;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javax.swing.*;
import java.awt.*;

import static elite.intel.ui.i18n.MultiLingualTextProvider.getText;

/**
 * Screen 5 (docs/FIRST_RUN_WIZARD.md): the AI. What it offers depends on the computer - whether its graphics card
 * can run the game and the model together ({@link GpuRequirement}), and what LM Studio it has
 * ({@link LmStudioSetupOffer}). A computer that can is offered LM Studio, which installs in its own window while the
 * commander carries on ({@link WizardLmStudioRun}); one that cannot is offered Claude online, with a key they paste
 * and test. Either can choose the other, or their own server, or to skip.
 */
final class AiPage extends JPanel implements FirstRunPage {

    private static final Logger log = LogManager.getLogger(AiPage.class);
    static final String CLAUDE_CONSOLE = "https://platform.claude.com";
    private static final int FIELD_WIDTH = 460;

    /** What this computer is offered first. */
    enum Variant {
        /** No LM Studio here: install it. */
        INSTALL,
        /** The app's own install stopped part-way: finish it. */
        CONTINUE,
        /** An LM Studio the commander installed: add the model to it. */
        SET_UP_EXISTING,
        /** The graphics card cannot run the game and the model together: an AI online. */
        CANNOT_RUN,
        /** Nothing to install here, and no AI set up: an AI online, the computer being able to run one is moot. */
        ONLINE,
        /** An AI is already set up. */
        READY
    }

    /** What the screen shows now. */
    private enum View { CHOICES, CLOUD, OWN_SERVER }

    /** How the last key test went. */
    enum KeyTest { TESTING, WORKS, FAILED, UNREACHABLE }

    private final Wizard wizard;
    private final SystemSession session = SystemSession.getInstance();
    private final JPasswordField keyField = AppTheme.makePasswordField();
    private final HudComboBox<ProviderEnum> providerCombo =
            new HudComboBox<>(ProviderEnum.values(), ProviderEnum::displayName);
    private final JTextField addressField = AppTheme.makeTextField();
    private final JTextField modelField = AppTheme.makeTextField();
    private Variant variant;
    private boolean onAmd;
    private View view = View.CHOICES;
    private boolean otherService;
    private KeyTest keyTest;
    private boolean serverSaved;
    /**
     * Whether the stored settings hold an AI that counts: the one already set up when the screen opened, a server the
     * commander gave, or a key that tested. A key that did not test is not one. What Next follows, rather than the
     * flags of each view, because whichever action ran last is the one stored.
     */
    private boolean aiInEffect;
    /** One object, so the same one that followed the install can stop following it. */
    private final Runnable installListener = this::installChanged;

    AiPage(Wizard wizard) {
        this.wizard = wizard;
        PageParts.stack(this);
        size(keyField);
        size(providerCombo);
        size(addressField);
        addressField.setToolTipText(getText("settings.ai.address.tooltip"));
        size(modelField);
        providerCombo.setSelectedItem(ProviderEnum.ANTHROPIC);
        providerCombo.addActionListener(e -> providerChanged());
        add(PageParts.text(getText("wizard.ai.checking")));
        // WHY off the EDT: reading the graphics cards and asking LM Studio for its models can take seconds. The cards
        // were read when the wizard opened (lookAhead), so this is usually LM Studio alone.
        PageParts.inBackground("wizard-ai-offer", AiPage::lookAtThisPc, this::decided);
    }

    @Override
    public boolean complete() {
        WizardLmStudioRun.State install = WizardLmStudioRun.state();
        return install == WizardLmStudioRun.State.RUNNING || install == WizardLmStudioRun.State.DONE || aiInEffect;
    }

    @Override
    public void addNotify() {
        super.addNotify();
        WizardLmStudioRun.follow(installListener);
    }

    @Override
    public void removeNotify() {
        WizardLmStudioRun.unfollow(installListener);
        super.removeNotify();
    }

    // ------------------------------------------------------------------ deciding

    /**
     * Reads the graphics cards in the background, so the answer is ready long before this screen
     * (docs/FIRST_RUN_WIZARD.md, <em>Startup order</em>): the read can take as long as {@code nvidia-smi}'s timeout,
     * and {@link GpuRequirement#forThisPc} keeps it for the rest of the run. Only the cards: what LM Studio and the
     * settings say can change while the wizard runs, so those are read when the screen opens.
     */
    static void lookAhead() {
        Thread.ofVirtual().name("wizard-gpu-check").start(() -> {
            try {
                GpuRequirement.forThisPc();
            } catch (RuntimeException e) {
                // WHY: only a head start. The screen asks again, and handles a failure there.
                log.error("First-run wizard could not read the graphics cards ahead of the AI screen", e);
            }
        });
    }

    private record Look(Variant variant, boolean onAmd) {
    }

    /** Off the EDT. */
    private static Look lookAtThisPc() {
        try {
            GpuRequirement.Verdict gpu = GpuRequirement.forThisPc();
            LmStudioSetupOffer offer = LmStudioSetupOffer.forThisPc();
            boolean setUp = SetupCheck.llmGapSpeechKey().isEmpty();
            return new Look(variantFor(gpu, offer, setUp), gpu == GpuRequirement.Verdict.MET_BY_AMD);
        } catch (RuntimeException e) {
            // WHY broad: the check reads the graphics cards and LM Studio, whose failures are not the commander's to
            // fix here. An AI online works on any computer, so it is what the screen falls back to.
            log.error("First-run wizard could not work out what AI this computer can run", e);
            return new Look(Variant.ONLINE, false);
        }
    }

    /**
     * What to offer first.
     *
     * @param setUp whether an AI is set up already ({@link SetupCheck#llmGapSpeechKey()} finds no gap)
     */
    static Variant variantFor(GpuRequirement.Verdict gpu, LmStudioSetupOffer offer, boolean setUp) {
        // WHY the app's own install before the card: one that stopped part-way can always be finished.
        if (offer == LmStudioSetupOffer.CONTINUE_SETUP) return Variant.CONTINUE;
        if (setUp) return Variant.READY;
        if (gpu == GpuRequirement.Verdict.NOT_MET) return Variant.CANNOT_RUN;
        return switch (offer) {
            case INSTALL -> Variant.INSTALL;
            case SET_UP_EXISTING -> Variant.SET_UP_EXISTING;
            case CONTINUE_SETUP -> Variant.CONTINUE;
            // WHY ONLINE: the app's own finished install with no model saved, or an LM Studio answering that the app
            // cannot drive - neither is the commander's first job on a first run.
            case NONE, UNINSTALL -> Variant.ONLINE;
        };
    }

    private void decided(Look look) {
        variant = look.variant();
        onAmd = look.onAmd();
        aiInEffect = variant == Variant.READY;
        view = variant == Variant.CANNOT_RUN || variant == Variant.ONLINE ? View.CLOUD : View.CHOICES;
        showView();
        wizard.completionChanged();
    }

    // ------------------------------------------------------------------ showing

    private void showView() {
        removeAll();
        switch (view) {
            case CHOICES -> showChoices();
            case CLOUD -> showCloud();
            case OWN_SERVER -> showOwnServer();
        }
        revalidate();
        repaint();
    }

    private void showChoices() {
        if (variant == Variant.READY) {
            add(PageParts.heading(getText("wizard.ai.ready.title")));
            add(PageParts.gap());
            add(PageParts.tick(getText("wizard.ai.ready")));
            add(PageParts.gap());
            add(PageParts.row(link("wizard.ai.useOnline", this::toCloud), link("wizard.ai.ownServer", this::toOwnServer)));
            return;
        }
        String key = switch (variant) {
            case CONTINUE -> "wizard.ai.continue";
            case SET_UP_EXISTING -> "wizard.ai.existing";
            default -> "wizard.ai.local";
        };
        add(PageParts.heading(getText(key + ".title")));
        add(PageParts.gap());
        add(PageParts.text(getText("wizard.ai.why")));
        add(PageParts.gap());
        add(PageParts.text(getText(key + ".text")));
        if (onAmd) {
            add(PageParts.gap());
            add(PageParts.note(getText("lmStudioInstall.amdBeta")));
        }
        add(PageParts.gap());
        WizardLmStudioRun.State install = WizardLmStudioRun.state();
        switch (install) {
            case RUNNING -> add(PageParts.note(getText("wizard.ai.installing")));
            case DONE -> add(PageParts.tick(getText("wizard.ai.installDone")));
            case STOPPED -> add(PageParts.note(getText("wizard.ai.installStopped", getText("tab.services"),
                    getText("settings.tab.aiServices"))));
            case NOT_STARTED -> {
            }
        }
        if (install != WizardLmStudioRun.State.DONE) {
            if (install != WizardLmStudioRun.State.NOT_STARTED) add(PageParts.gap());
            JButton go = AppTheme.makeButton(getText(install == WizardLmStudioRun.State.RUNNING
                    ? "wizard.ai.showInstall" : key + ".button"));
            go.addActionListener(e -> WizardLmStudioRun.open(offerFor(variant), onAmd));
            add(PageParts.row(go));
        }
        add(PageParts.gap());
        if (install == WizardLmStudioRun.State.RUNNING || install == WizardLmStudioRun.State.DONE) return;
        add(PageParts.row(link("wizard.ai.useOnline", this::toCloud)));
        if (variant == Variant.SET_UP_EXISTING) {
            add(PageParts.row(link("wizard.ai.skip", this::askToSkip)));
        } else {
            add(PageParts.row(link("wizard.ai.ownServer", this::toOwnServer), link("wizard.ai.skip", this::askToSkip)));
        }
    }

    private static LmStudioSetupOffer offerFor(Variant variant) {
        return switch (variant) {
            case INSTALL -> LmStudioSetupOffer.INSTALL;
            case CONTINUE -> LmStudioSetupOffer.CONTINUE_SETUP;
            case SET_UP_EXISTING -> LmStudioSetupOffer.SET_UP_EXISTING;
            case CANNOT_RUN, ONLINE, READY -> throw new IllegalStateException(variant + " installs nothing");
        };
    }

    private void showCloud() {
        boolean cannotRun = variant == Variant.CANNOT_RUN;
        add(PageParts.heading(getText(cannotRun ? "wizard.ai.cloud.cannotRun.title" : "wizard.ai.cloud.online.title")));
        add(PageParts.gap());
        add(PageParts.text(getText("wizard.ai.why")));
        if (cannotRun) add(PageParts.text(getText("wizard.ai.cloud.instead")));
        add(PageParts.text(getText("wizard.ai.cloud.recommend")));
        add(PageParts.gap());
        if (otherService) {
            add(PageParts.text(getText("wizard.ai.cloud.pickService")));
            add(PageParts.row(providerCombo));
            add(PageParts.gap());
            add(PageParts.text(getText("wizard.ai.cloud.pasteServiceKey")));
        } else {
            JButton console = AppTheme.makeButton(getText("wizard.ai.cloud.openConsole"));
            console.addActionListener(e -> BrowserUtil.openUrl(CLAUDE_CONSOLE));
            add(PageParts.row(console));
            add(PageParts.text(getText("wizard.ai.cloud.console")));
            add(PageParts.gap());
            add(PageParts.text(getText("wizard.ai.cloud.pasteKey")));
        }
        JButton test = AppTheme.makeButton(getText("wizard.ai.cloud.test"));
        test.setEnabled(keyTest != KeyTest.TESTING);
        test.addActionListener(e -> testKey());
        add(PageParts.row(keyField, test));
        if (keyTest != null) add(keyTestLine());
        if (!otherService) add(PageParts.note(getText("wizard.ai.cloud.subscription")));
        add(PageParts.note(getText("wizard.ai.cloud.privacy", provider().displayName())));
        add(PageParts.gap());
        JButton switchService = otherService
                ? link("wizard.ai.cloud.useClaude", () -> setOtherService(false))
                : link("wizard.ai.cloud.otherService", () -> setOtherService(true));
        if (variant == Variant.CANNOT_RUN || variant == Variant.ONLINE) {
            add(PageParts.row(switchService, link("wizard.ai.ownServer", this::toOwnServer),
                    link("wizard.ai.skip", this::askToSkip)));
        } else {
            add(PageParts.row(switchService, link("wizard.ai.backToChoices", this::toChoices)));
        }
    }

    private JComponent keyTestLine() {
        return switch (keyTest) {
            case TESTING -> PageParts.note(getText("wizard.ai.cloud.testing"));
            case WORKS -> PageParts.tick(getText("wizard.ai.cloud.works"));
            case FAILED -> PageParts.note(getText("wizard.ai.cloud.failed"));
            case UNREACHABLE -> PageParts.note(getText("wizard.ai.cloud.unreachable", provider().displayName()));
        };
    }

    private void showOwnServer() {
        add(PageParts.heading(getText("wizard.ai.server.title")));
        add(PageParts.gap());
        add(PageParts.text(getText("wizard.ai.server.text")));
        add(PageParts.gap());
        if (addressField.getText().isBlank()) addressField.setText(nz(session.getLmStudioAddress(), LmStudioDefaults.ADDRESS));
        if (modelField.getText().isBlank()) modelField.setText(nz(session.getLmStudioCommandModel(), LmStudioDefaults.MODEL));
        add(PageParts.text(getText("wizard.ai.server.address")));
        add(PageParts.row(addressField));
        add(PageParts.text(getText("wizard.ai.server.model")));
        add(PageParts.row(modelField));
        add(PageParts.gap());
        JButton use = AppTheme.makeButton(getText("wizard.ai.server.use"));
        use.addActionListener(e -> saveOwnServer());
        add(PageParts.row(use));
        if (serverSaved) {
            add(PageParts.gap());
            add(PageParts.tick(getText("wizard.ai.server.saved")));
        }
        add(PageParts.gap());
        add(PageParts.row(link("wizard.ai.backToChoices", this::toChoices), link("wizard.ai.skip", this::askToSkip)));
    }

    // ------------------------------------------------------------------ moving between views

    private void toCloud() {
        view = View.CLOUD;
        showView();
    }

    private void toOwnServer() {
        view = View.OWN_SERVER;
        showView();
    }

    /** Back to the first view: LM Studio's for a computer that can run it, the AI online for one that cannot. */
    private void toChoices() {
        view = variant == Variant.CANNOT_RUN || variant == Variant.ONLINE ? View.CLOUD : View.CHOICES;
        showView();
    }

    private void setOtherService(boolean other) {
        otherService = other;
        if (!other) providerCombo.setSelectedItem(ProviderEnum.ANTHROPIC);
        showView();
    }

    private void providerChanged() {
        // WHY: a key belongs to one service, so a test of the last one says nothing about this one.
        keyTest = null;
        wizard.completionChanged();
        if (view == View.CLOUD) showView();
    }

    private void installChanged() {
        if (view == View.CHOICES) showView();
        wizard.completionChanged();
    }

    // ------------------------------------------------------------------ acting

    /**
     * Stores the service and key, then sends one real request through them ({@link AiServiceCheck}, the check VEGA's
     * own connection test uses). WHY stored first: the check tests the stored settings.
     * <p>
     * A key that does not test puts back the AI that was in effect before, if there was one: trying a service online
     * must not cost the commander a setup that worked. With none before, the key stays, the commander's to fix in the
     * Services tab later.
     */
    private void testKey() {
        String key = new String(keyField.getPassword()).strip();
        if (key.isEmpty()) return;
        ProviderEnum provider = provider();
        boolean hadAi = aiInEffect;
        keyTest = KeyTest.TESTING;
        aiInEffect = false;
        wizard.completionChanged();
        showView();
        PageParts.inBackground("wizard-ai-key-test", () -> test(provider, key, hadAi), result -> {
            keyTest = result;
            aiInEffect = result == KeyTest.WORKS || hadAi;
            // WHY: a key that works is now the AI in effect, so the server's tick no longer is.
            if (result == KeyTest.WORKS) serverSaved = false;
            showView();
            wizard.completionChanged();
        });
    }

    /** Off the EDT. */
    private KeyTest test(ProviderEnum provider, String key, boolean hadAi) {
        AiSettings before = hadAi ? AiSettings.read(session) : null;
        KeyTest result;
        try {
            session.setLlmProvider(provider);
            session.setAiApiKey(key);
            session.setUseLocalCommandLlm(false);
            session.setUseLocalQueryLlm(false);
            result = keyTestOf(AiServiceCheck.live().run());
        } catch (RuntimeException e) {
            // WHY broad: the check runs the provider's client. Whatever it throws, the commander gets a line and the
            // Test button back rather than a screen stuck on "Testing", and the log keeps the cause.
            log.error("First-run wizard key test failed", e);
            result = KeyTest.FAILED;
        }
        if (result != KeyTest.WORKS && before != null) before.restore(session);
        return result;
    }

    /** The settings a key test replaces, kept to put back. Holds the key in memory only, never logged. */
    private record AiSettings(ProviderEnum provider, String key, boolean localCommand, boolean localQuery) {

        static AiSettings read(SystemSession session) {
            return new AiSettings(session.getLlmProvider().orElse(null), session.getAiApiKey(),
                    session.useLocalCommandLlm(), session.useLocalQueryLlm());
        }

        void restore(SystemSession session) {
            session.setLlmProvider(provider);
            session.setAiApiKey(key);
            session.setUseLocalCommandLlm(localCommand);
            session.setUseLocalQueryLlm(localQuery);
        }

        /** WHY overridden: a record's own would print the key, and this must never reach a log line. */
        @Override
        public String toString() {
            return "AiSettings[provider=" + provider + ", local=" + localCommand + "/" + localQuery + "]";
        }
    }

    /**
     * What a check says to the commander. WHY only two failures: provider error codes are not reliable enough to name
     * a cause, while "nothing answered" is what the wire saw.
     * <p>
     * WHY every verdict named, no {@code default}: a verdict added later must be placed here by someone who decided
     * what it tells the commander, not read as a bad key by accident.
     */
    static KeyTest keyTestOf(AiServiceVerdict verdict) {
        return switch (verdict) {
            case AiServiceVerdict.Connected ignored -> KeyTest.WORKS;
            case AiServiceVerdict.Unreachable ignored -> KeyTest.UNREACHABLE;
            case AiServiceVerdict.NoAnswer ignored -> KeyTest.UNREACHABLE;
            case AiServiceVerdict.Refused ignored -> KeyTest.FAILED;
            case AiServiceVerdict.MistralNeedsFunding ignored -> KeyTest.FAILED;
            // WHY FAILED for the setup verdicts: the key was stored just before the check, so one of these means the
            // stored settings did not take, which the commander can only answer by trying again.
            case AiServiceVerdict.NotConfigured ignored -> KeyTest.FAILED;
            case AiServiceVerdict.NoProvider ignored -> KeyTest.FAILED;
            case AiServiceVerdict.LocalSetupUnfinished ignored -> KeyTest.FAILED;
            case AiServiceVerdict.LocalHostNotRunning ignored -> KeyTest.FAILED;
            case AiServiceVerdict.LocalModelMissing ignored -> KeyTest.FAILED;
            case AiServiceVerdict.LocalNoChatReply ignored -> KeyTest.FAILED;
        };
    }

    private void saveOwnServer() {
        String address = addressField.getText().strip();
        String model = modelField.getText().strip();
        if (address.isEmpty() || model.isEmpty()) return;
        session.setLmStudioSettings(address, model);
        session.setUseLocalCommandLlm(true);
        session.setUseLocalQueryLlm(true);
        serverSaved = true;
        aiInEffect = true;
        // WHY: the server is now the AI in effect, so the last key test's line no longer speaks for it.
        keyTest = null;
        showView();
        wizard.completionChanged();
    }

    private void askToSkip() {
        boolean skip = HudConfirmDialog.confirm(this, getText("wizard.ai.skip.title"),
                getText("wizard.ai.skip.message", getText("tab.services"), getText("settings.tab.aiServices")),
                getText("wizard.ai.skip.confirm"), getText("wizard.quit.goBack"));
        if (skip) wizard.next();
    }

    // ------------------------------------------------------------------ parts

    private ProviderEnum provider() {
        return (ProviderEnum) providerCombo.getSelectedItem();
    }

    private static JButton link(String key, Runnable action) {
        JButton link = HudText.link(getText(key));
        link.addActionListener(e -> action.run());
        return link;
    }

    private static void size(JComponent field) {
        Dimension size = new Dimension(FIELD_WIDTH, field.getPreferredSize().height);
        field.setPreferredSize(size);
        field.setMaximumSize(size);
    }

    private static String nz(String value, String fallback) {
        return value == null || value.isBlank() ? fallback : value;
    }
}
