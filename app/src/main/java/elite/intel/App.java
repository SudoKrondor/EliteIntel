package elite.intel;

import elite.intel.ai.LlmProviderUpgrade;
import elite.intel.ai.brain.actions.handlers.commands.CommandRegistry;
import elite.intel.ai.brain.actions.handlers.commands.custom.CustomCommandRegistry;
import elite.intel.ai.brain.actions.handlers.queries.QueryRegistry;
import elite.intel.ai.brain.vega.memory.facts.MemoryFactSourceRegistry;
import elite.intel.appdata.PendingRestore;
import elite.intel.bindforge.storage.StartupBackup;
import elite.intel.db.managers.FirstRunWizardManager;
import elite.intel.db.managers.ShipMakeManager;
import elite.intel.db.util.Database;
import elite.intel.diagnostics.*;
import elite.intel.eventbus.GameEventBus;
import elite.intel.gameapi.JournalPreScanner;
import elite.intel.gameapi.SubscriberRegistration;
import elite.intel.community.CommunitySync;
import elite.intel.gameapi.eddn.EddnListener;
import elite.intel.mobilehud.MobileHudServer;
import elite.intel.session.LoadSessionEvent;
import elite.intel.session.PlayerSession;
import elite.intel.session.SystemSession;
import elite.intel.ui.controller.AppController;
import elite.intel.ui.dialog.HudConfirmDialog;
import elite.intel.ui.firstrun.FirstRunWizard;
import elite.intel.ui.screen.AppView;
import elite.intel.ui.theme.ActiveTheme;
import elite.intel.ui.theme.ColorTheme;
import elite.intel.ui.theme.HudLookAndFeel;
import elite.intel.ui.theme.ThemeStore;
import elite.intel.util.AppPaths;
import elite.intel.util.AppRelauncher;
import elite.intel.util.AudioPlayer;
import elite.intel.util.Cypher;
import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.core.config.Configurator;

import javax.swing.*;
import java.awt.Font;
import java.io.IOException;

import static elite.intel.ui.i18n.MultiLingualTextProvider.getText;

public class App {

    private static final Logger log = LogManager.getLogger(App.class);

    // NOTE: do NOT set sun.java2d.opengl here. The HUD overlay needs the GL
    // pipeline to stop per-pixel translucent windows flickering, but the
    // property is JVM-wide and corrupts the FlatLaf main window (missing tab
    // bar, blank section frames). The overlay has to obtain that pipeline
    // without imposing it on the rest of the UI.

    public static void main(String[] args) {

        // WHY first, before anything that can start a thread: until this is installed, a thread that dies
        // prints a bare stack trace to stderr and nothing reaches the log file. That is how the startup DAO
        // failures reported from the field were lost - the pre-scan and the journal subscribers both run on
        // virtual threads, which are unnamed, so the JVM's own message is the unusable: Exception in thread "".
        Thread.setDefaultUncaughtExceptionHandler(
                (thread, throwable) -> log.error("Uncaught exception on {}", identify(thread), throwable));

        // WHY before any java.awt.Robot exists: on a Wayland session with GNOME Shell 47+, JDK 24+ (and the
        // JBR we ship) defaults Robot.keyPress to the XDG RemoteDesktop portal - a permission prompt per
        // keypress, and the key never reaches Elite under Proton, which is an XWayland client. "x11" keeps
        // Robot on XTEST through XWayland, the path every other desktop takes and the one the game hears.
        // The JDK reads the property once at class-init of sun.awt.screencast.XdgDesktopPortal.
        System.setProperty("awt.robot.screenshotMethod", "x11");

        // A restore swaps in the commander's data, key included, so it runs before either is opened. A restart
        // that began it first waits for the old process to let go of the files.
        AppRelauncher.awaitPreviousInstance(args);
        PendingRestore.Outcome restore = PendingRestore.applyAtStartup();

        // init kry and db first!
        Cypher.initializeKey();
        Database.init();
        if (Database.isNewThisStart()) FirstRunWizardManager.getInstance().markNeeded();
        // WHY read once, here: the wizard decides both what starts now and which window opens first.
        boolean wizardNeeded = FirstRunWizardManager.getInstance().isNeeded();
        // WHY here: the palette reads the theme once, when it first loads, and nothing has touched it yet.
        installColorTheme();
        // BindForge's silent backup of every game input configuration file, on a thread of its own, before anything
        // else BindForge does (storage.md rule 12). It needs only the database, never the services.
        StartupBackup.getInstance().startInBackground();
        // Before anything builds an LLM client or the settings tab reads the provider.
        LlmProviderUpgrade.run();
        CustomCommandRegistry.getInstance().load();
        CommandRegistry.getInstance().load();
        QueryRegistry.getInstance().load();
        MemoryFactSourceRegistry.getInstance().load();
        // Warm the ship-make cache off the EDT so the fleet table never triggers the first DB read while painting.
        ShipMakeManager.getInstance();

        // File-driven diagnostics harness: when a phrase input file is present, feed it as commander input and
        // mirror the SYSTEM LOG to a session log so an automated tester can drive and observe VEGA.
        if (DiagnosticsMode.isEnabled()) {
            DiagnosticsLog.open();
            // Must precede service start: VEGA's semantic reducer freezes the language at construction.
            DiagnosticsMode.applyBootLanguage();
            DiagnosticsPacer.getInstance().start();
            new DiagnosticsLogWriter().start();
            new DiagnosticsInputTailer().start();
            log.info("Diagnostics mode enabled");
        }

        // change the debug log level when we have version 1.0
        Configurator.setRootLevel(Level.ALL);

        // WHY not while the wizard runs: one of its screens may change the journal folder the pre-scan reads.
        if (!wizardNeeded) startJournalPreScan();

        // Listen to the EDDN relay for where the resource sites and the wars are. Subscribe-only,
        // silent, one daemon thread: the app is whole without it and just learns more slowly.
        EddnListener.getInstance().start();

        // The daily stats ping, and the massacre sets traded with other installs while the commander shares.
        // Background and silent: the app is whole without it.
        CommunitySync.getInstance().start();

        // The phone HUD, if the commander left it on. On a thread of its own: the WebSocket library must not
        // initialise on this one during startup (see IntegrationSocket).
        Thread.ofPlatform().daemon().name("mobile-hud-start").start(() -> MobileHudServer.getInstance().restore());

        // Event subscribers
        SubscriberRegistration.registerSubscribers();
        AudioPlayer.getInstance();

        // spin up the session
        GameEventBus.publish(new LoadSessionEvent());

        // init UI
        HudLookAndFeel.prepare();
        SwingUtilities.invokeLater(() -> {
            Font monoFont = HudLookAndFeel.install();
            if (!wizardNeeded) {
                openMainWindow(monoFont, restore);
                return;
            }
            // WHY before the main window: building AppController starts the services, and the wizard's language
            // must be chosen before AppView reads its words (docs/FIRST_RUN_WIZARD.md, Startup order).
            FirstRunWizard.open(() -> {
                startJournalPreScan();
                openMainWindow(monoFont, restore);
            });
        });
    }

    /**
     * Seeds the database from earlier journal sessions so the first queries have data. Runs on its own thread with a
     * private EventBus: no live subscriber is triggered, nothing is spoken, nothing reaches EDSM or the game.
     */
    private static void startJournalPreScan() {
        Thread.ofVirtual().name("journal-pre-scan").start(
                () -> JournalPreScanner.scan(PlayerSession.getInstance().getJournalPath())
        );
    }

    /** The main window and its controller, which starts the services. On the EDT. */
    private static void openMainWindow(Font monoFont, PendingRestore.Outcome restore) {
        AppView view = new AppView(monoFont);
        new AppController();
        view.getUiComponent().setVisible(true);
        reportRestore(view.getUiComponent(), restore);
    }

    private static void reportRestore(JFrame window, PendingRestore.Outcome restore) {
        if (restore == PendingRestore.Outcome.NONE) return;
        String message = getText(switch (restore) {
            case RESTORED -> "settings.appData.restore.done";
            case RETRYING -> "settings.appData.restore.retrying";
            case FAILED, NONE -> "settings.appData.restore.failed";
        });
        HudConfirmDialog.info(window, getText("settings.appData.restore.title"), message, getText("button.ok"));
    }

    /**
     * A thread's name, or its full identity when it has none. Virtual threads are unnamed unless the
     * caller names them, and most of this app's background work runs on bare {@code Thread.ofVirtual()},
     * so logging the name alone would attribute every one of those failures to the empty string.
     */
    private static String identify(Thread thread) {
        String name = thread.getName();
        return name == null || name.isBlank() ? thread.toString() : "thread " + name;
    }

    /**
     * Installs the commander's colour theme for this run. A theme that cannot be loaded leaves the app on Default
     * ({@link ThemeStore#loadOrDefault}): a theme file must never stop the app from starting.
     */
    private static void installColorTheme() {
        try {
            ThemeStore store = new ThemeStore(AppPaths.getThemesDir());
            ActiveTheme.install(store.loadOrDefault(SystemSession.getInstance().getUiTheme()));
        } catch (IOException e) {
            log.error("Could not open the themes folder, using the Default colour theme", e);
            ActiveTheme.install(ColorTheme.DEFAULT);
        }
    }
}
