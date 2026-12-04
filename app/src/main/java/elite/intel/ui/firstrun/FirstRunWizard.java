package elite.intel.ui.firstrun;

import elite.intel.db.managers.FirstRunWizardManager;
import elite.intel.i18n.Language;
import elite.intel.session.PlayerSession;
import elite.intel.session.SystemSession;
import elite.intel.setup.FirstRunStep;
import elite.intel.setup.GameFiles;
import elite.intel.ui.dialog.HudConfirmDialog;
import elite.intel.ui.theme.AppTheme;
import elite.intel.ui.widget.HudModalSpec;

import javax.swing.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.nio.file.Files;
import java.util.Locale;

import static elite.intel.ui.i18n.MultiLingualTextProvider.getText;

/**
 * The first-run setup wizard (docs/FIRST_RUN_WIZARD.md): one screen at a time, before the main window exists and
 * before any service starts. It is the app's only window while it runs, so it is a frame of its own, on the taskbar.
 * <p>
 * Every move between screens is saved, so the next start resumes where this one stopped. A screen with nothing to ask
 * is passed over in both directions ({@link #shows}). Next is enabled only while the screen is
 * {@linkplain FirstRunPage#complete() complete}. Closing the window asks whether to quit, and quits the app: there is
 * no way to the main window half set up. Leaving the last screen marks the wizard done and hands over to the main
 * window.
 * <p>
 * The whole window is rebuilt on every move and every language choice, so each screen reads its words in the
 * language just chosen. On the EDT.
 */
public final class FirstRunWizard extends JFrame implements FirstRunPage.Wizard {

    private static final int WIDTH = 900;
    private static final int HEIGHT = 620;
    /** How wide a screen's wrapped text may be, inside the dialog body's insets. */
    static final int TEXT_WIDTH = 780;

    private final FirstRunWizardManager wizard = FirstRunWizardManager.getInstance();
    private final SystemSession session = SystemSession.getInstance();
    private final PlayerSession player = PlayerSession.getInstance();
    private final Runnable onFinished;
    private FirstRunStep current;
    private FirstRunPage page;
    private JButton nextButton;
    /** {@code null} on the first screen, which has no Back. */
    private JButton backButton;

    /**
     * Shows the wizard at the screen it reached, or at its first screen. On the EDT, with the look and feel installed.
     *
     * @param onFinished run on the EDT once the commander leaves the last screen
     */
    public static void open(Runnable onFinished) {
        new FirstRunWizard(onFinished).start();
    }

    private FirstRunWizard(Runnable onFinished) {
        this.onFinished = onFinished;
        setUndecorated(true);
        AppTheme.applyAppIcon(this);
        setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                askToQuit();
            }
        });
        setSize(WIDTH, HEIGHT);
        setLocationRelativeTo(null);
    }

    private void start() {
        AiPage.lookAhead();
        current = wizard.reachedStep().orElseGet(this::firstVisit);
        render();
        setVisible(true);
    }

    /**
     * The very first look at the wizard: the language starts as the operating system's (docs/FIRST_RUN_WIZARD.md,
     * screen 1), and the screen is saved at once, so a later start keeps what the commander picks over it.
     */
    private FirstRunStep firstVisit() {
        session.setLanguage(Language.of(Locale.getDefault(Locale.Category.DISPLAY)));
        wizard.saveStep(FirstRunStep.LANGUAGE);
        return FirstRunStep.LANGUAGE;
    }

    private void render() {
        String title = getText("wizard.title");
        setTitle(title);
        nextButton = AppTheme.makeButton(getText(current.isLast() ? "wizard.finish" : "wizard.next"));
        nextButton.addActionListener(e -> next());
        JComponent body = page();
        page = (FirstRunPage) body;
        backButton = null;
        HudModalSpec.Builder spec = HudModalSpec.builder()
                .title(title)
                .onClose(this::askToQuit)
                .body(body)
                .scrollBody(false)
                .primary(nextButton);
        if (!current.isFirst()) {
            backButton = AppTheme.makeButtonSubtle(getText("wizard.back"));
            backButton.addActionListener(e -> goBack());
            spec.dismiss(backButton);
        }
        followPage();
        setContentPane(AppTheme.hudModalScaffold(spec.build()));
        getRootPane().setDefaultButton(nextButton);
        revalidate();
        repaint();
    }

    private JComponent page() {
        return switch (current) {
            case LANGUAGE -> new LanguagePage(session.getLanguage(), this::chooseLanguage);
            case GAME -> new GamePage(this);
            case GAME_FILES -> new GameFilesPage(this);
            case MICROPHONE -> new MicrophonePage(this);
            case AI -> new AiPage(this);
            case CONTROLS -> new ControlsPage(this);
            case READY -> new ReadyPage(this);
        };
    }

    private void chooseLanguage(Language language) {
        session.setLanguage(language);
        render();
    }

    @Override
    public void completionChanged() {
        followPage();
    }

    private void followPage() {
        boolean busy = page.busy();
        nextButton.setEnabled(page.complete() && !busy);
        if (backButton != null) backButton.setEnabled(!busy);
    }

    @Override
    public void next() {
        if (current.isLast()) {
            finish();
            return;
        }
        FirstRunStep step = current.next();
        while (!shows(step)) step = step.next();
        moveTo(step);
    }

    @Override
    public void quitNow() {
        System.exit(0);
    }

    private void goBack() {
        // WHY checked here too: a click queued before the button was disabled still arrives.
        if (page.busy()) return;
        FirstRunStep step = current.previous();
        while (!shows(step)) step = step.previous();
        moveTo(step);
    }

    /**
     * Whether a screen has anything to ask. The first and last screens always do, so passing over the ones between
     * never runs off either end.
     */
    private boolean shows(FirstRunStep step) {
        return switch (step) {
            case GAME_FILES -> !GameFiles.look(player.getJournalPath(), player.getBindingsDir()).allReady();
            // WHY: a new player before the training has no bindings folder, so nothing of theirs to add controls to;
            // screen 3 already said their controls will be set up once the game has made it.
            case CONTROLS -> player.getBindingsDir() != null && Files.isDirectory(player.getBindingsDir());
            case LANGUAGE, GAME, MICROPHONE, AI, READY -> true;
        };
    }

    private void moveTo(FirstRunStep step) {
        current = step;
        wizard.saveStep(step);
        render();
    }

    private void finish() {
        wizard.markDone();
        dispose();
        // WHY off the EDT, and the services only after it: the test voice's engine may still be loading, and the
        // services must find it stopped (WizardTestVoice).
        Thread.ofVirtual().name("wizard-finish").start(() -> {
            try {
                WizardTestVoice.stopIfStarted();
            } finally {
                // WHY finally: the wizard is already gone and marked done. Whatever the native engine throws, the main
                // window must still open, or the commander is left with no window at all.
                SwingUtilities.invokeLater(this::handOver);
            }
        });
    }

    private void handOver() {
        onFinished.run();
        WizardLmStudioRun.raise();
    }

    /** The one way out before the last screen: quit the app, and resume at the next start. */
    private void askToQuit() {
        boolean quit = HudConfirmDialog.confirm(this, getText("wizard.quit.title"), getText("wizard.quit.message"),
                getText("wizard.quit.confirm"), getText("wizard.quit.goBack"));
        if (quit) quitNow();
    }
}
