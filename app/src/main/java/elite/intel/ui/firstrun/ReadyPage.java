package elite.intel.ui.firstrun;

import elite.intel.ai.ProviderEnum;
import elite.intel.ai.LlmProviderResolver;
import elite.intel.bindforge.io.BindingsMonitor;
import elite.intel.bindforge.storage.VegaControlsSetUp;
import elite.intel.session.PlayerSession;
import elite.intel.session.SystemSession;
import elite.intel.setup.SetupCheck;
import elite.intel.ui.theme.AppTheme;
import elite.intel.ui.theme.HudPalette;
import elite.intel.util.OsDetector;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javax.swing.*;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

import static elite.intel.ui.i18n.MultiLingualTextProvider.getText;

/**
 * Screen 7 (docs/FIRST_RUN_WIZARD.md): the rules that make a working setup look broken, said once, short, before the
 * commander leaves - how to wake VEGA, that commands need the game window in front, that push-to-talk works best - and
 * whichever of these is true of this setup: where their words go with an AI online, that VEGA has no AI yet or is
 * still getting one, that VEGA's controls are not set. Then a test voice, and on Windows the administrator line, which
 * Finish waits for.
 * <p>
 * The wake phrase is the one the sleep notice names ({@code FreshInstallWakePhraseTest} keeps the two in step), and
 * the places named are named by the tabs' own labels, so they follow any rename.
 */
final class ReadyPage extends JPanel implements FirstRunPage {

    private static final Logger log = LogManager.getLogger(ReadyPage.class);
    private static final boolean WINDOWS = OsDetector.getOs() == OsDetector.OS.WINDOWS;

    private final Wizard wizard;
    private final JCheckBox administrator = new JCheckBox(getText("wizard.ready.administrator"));
    private final JComponent controlsLine = PageParts.text("•  " + getText("wizard.ready.controlsNotSet"));
    private final JComponent heardIt = PageParts.note(getText("wizard.ready.heardIt",
            getText("tab.services"), getText("settings.tab.audio")));
    private final JButton testVoice = AppTheme.makeButton(getText("wizard.ready.testVoice"));

    ReadyPage(Wizard wizard) {
        this.wizard = wizard;
        PageParts.stack(this);
        add(PageParts.heading(getText("wizard.ready.title")));
        rule(getText("wizard.ready.talk", getText("wizard.ready.wakePhrase"), getText("wizard.ready.sleepPhrase")));
        rule(getText("wizard.ready.gameInFront"));
        rule(getText("wizard.ready.pushToTalk", getText("tab.services"), getText("settings.tab.comms")));
        aiLine().ifPresent(this::rule);
        add(PageParts.gap());
        controlsLine.setVisible(false);
        add(controlsLine);

        add(PageParts.gap());
        testVoice.addActionListener(e -> playTestVoice());
        add(PageParts.row(testVoice));
        heardIt.setVisible(false);
        add(heardIt);

        if (WINDOWS) {
            add(PageParts.gap());
            add(PageParts.note(getText("wizard.ready.administratorWhy")));
            administrator.setOpaque(false);
            administrator.setForeground(HudPalette.HUD_COLOR_ROLE_PRIMARY_TEXT);
            administrator.setFont(administrator.getFont().deriveFont(HudPalette.HUD_FONT_MD));
            administrator.setAlignmentX(LEFT_ALIGNMENT);
            administrator.addActionListener(e -> wizard.completionChanged());
            add(administrator);
        }
        // WHY off the EDT: reading the bindings folder and the installations touches the disk and the database.
        PageParts.inBackground("wizard-ready-controls", ReadyPage::controlsNotSet, notSet -> {
            controlsLine.setVisible(notSet);
            revalidate();
        });
    }

    /** Finish waits on Windows for the administrator line to be ticked: the app cannot tell how the game was run. */
    @Override
    public boolean complete() {
        return !WINDOWS || administrator.isSelected();
    }

    /**
     * The line about the AI, if one is needed: an install still running, no AI at all, or where the commander's words
     * go when the AI is online.
     */
    private static Optional<String> aiLine() {
        if (WizardLmStudioRun.state() == WizardLmStudioRun.State.RUNNING) {
            return Optional.of(getText("wizard.ready.aiInstalling"));
        }
        if (SetupCheck.llmGapSpeechKey().isPresent()) {
            return Optional.of(getText("wizard.ready.noAi", getText("tab.services"),
                    getText("settings.tab.aiServices")));
        }
        if (SystemSession.getInstance().useLocalCommandLlm()) return Optional.empty();
        return LlmProviderResolver.cloudProvider().map(ProviderEnum::displayName)
                .map(provider -> getText("wizard.ready.cloud", provider));
    }

    /** Off the EDT. Whether VEGA's controls are known not to be set: no bindings folder, or controls missing. */
    private static boolean controlsNotSet() {
        Path folder = PlayerSession.getInstance().getBindingsDir();
        if (folder == null || !Files.isDirectory(folder)) return true;
        try {
            VegaControlsSetUp.Situation situation =
                    VegaControlsSetUp.assessFolder(folder, BindingsMonitor.requiredControls());
            return situation == VegaControlsSetUp.Situation.MISSING_IN_OWN
                    || situation == VegaControlsSetUp.Situation.STOCK;
        } catch (IOException | RuntimeException e) {
            // WHY broad and silent to the commander: the line is a reminder, and the BindForge tab reports what it
            // could not read. Without it the screen is still right about everything else.
            log.warn("First-run wizard could not check the controls for the Ready screen", e);
            return false;
        }
    }

    private void playTestVoice() {
        testVoice.setEnabled(false);
        PageParts.inBackground("wizard-test-voice", () -> {
            try {
                WizardTestVoice.play();
            } catch (RuntimeException e) {
                // WHY broad: the speech engine is native code. The line under the button already says what to check
                // when nothing is heard, and the log keeps the cause.
                log.error("First-run wizard test voice failed", e);
            }
            return true;
        }, played -> {
            testVoice.setEnabled(true);
            heardIt.setVisible(true);
            revalidate();
        });
    }

    private void rule(String text) {
        add(PageParts.gap());
        add(PageParts.text("•  " + text));
    }
}
