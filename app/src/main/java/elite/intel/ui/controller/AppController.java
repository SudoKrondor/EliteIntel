package elite.intel.ui.controller;

import com.google.common.eventbus.Subscribe;
import elite.intel.ai.ApiFactory;
import elite.intel.ai.brain.LocalLlmModelCheck;
import elite.intel.ai.brain.actions.handlers.commands.custom.CustomCommandLoadAnnouncement;
import elite.intel.ai.brain.health.AiServiceCheck;
import elite.intel.ai.brain.health.AiServiceHealth;
import elite.intel.ai.brain.health.AiServiceReport;
import elite.intel.ai.brain.health.AiServiceVerdict;
import elite.intel.ai.brain.inference.lmstudio.install.LmStudioHost;
import elite.intel.ai.brain.vega.input.VegaSubsystemGate;
import elite.intel.ai.brain.vega.prompt.SemanticCatalogWarmer;
import elite.intel.ai.ears.*;
import elite.intel.ai.hands.HandsService;
import elite.intel.ai.mouth.RadioVoicing;
import elite.intel.ai.mouth.TtsProvider;
import elite.intel.ai.mouth.sherpa.SherpaOnnxTTS;
import elite.intel.ai.mouth.subscribers.events.AiVoxResponseEvent;
import elite.intel.ai.mouth.subscribers.events.MissionCriticalAnnouncementEvent;
import elite.intel.ai.mouth.subscribers.events.VocalisationRequestEvent;
import elite.intel.ai.mouth.supertonic.SupertonicTTS;
import elite.intel.bindforge.install.PlayedInstallationFollower;
import elite.intel.bindforge.io.BindingsMonitor;
import elite.intel.bindforge.rules.KeyBindCheck;
import elite.intel.bindforge.rules.VegaControlsReadiness;
import elite.intel.bindforge.storage.StartupNotice;
import elite.intel.devices.DeviceService;
import elite.intel.diagnostics.*;
import elite.intel.eventbus.GameEventBus;
import elite.intel.eventbus.UiBus;
import elite.intel.gameapi.AuxiliaryFilesMonitor;
import elite.intel.gameapi.DeferredNotificationMonitor;
import elite.intel.gameapi.JournalParser;
import elite.intel.gameapi.journal.MissingMissionMonitor;
import elite.intel.mobilehud.MobileHudServer;
import elite.intel.session.PlayerSession;
import elite.intel.session.SystemSession;
import elite.intel.session.VegaControlsHold;
import elite.intel.setup.GameEditionCheck;
import elite.intel.setup.SetupCheck;
import elite.intel.integration.IntegrationSocket;
import elite.intel.ui.event.*;
import elite.intel.util.StringUtls;
import elite.intel.util.Updater;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javax.sound.sampled.Mixer;
import javax.swing.*;
import javax.swing.Timer;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Supplier;

public class AppController {

    private static final Logger log = LogManager.getLogger(AppController.class);

    // WHY: intentionally process-lifetime and never shut down. Connection checks run on every service
    // start (and on brain restart), so the executor must outlive stopServices()/restart cycles. Its single
    // worker is a daemon thread, so it never blocks JVM exit and needs no explicit teardown.
    private final ExecutorService bgExecutor = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "ConnectionCheck-Worker");
        t.setDaemon(true);
        return t;
    });

    private final Object lifecycleLock = new Object();
    private final AtomicBoolean audioCalibrationRunning = new AtomicBoolean(false);
    // Read and written only under lifecycleLock.
    private boolean sleepNoticeHeldBack = false;
    // Written only under lifecycleLock; volatile so the off-lock reads (e.g. onLlmConnectionStatus on the
    // EDT) observe the latest transition.
    private volatile ServicesStateEvent.State serviceState = ServicesStateEvent.State.STOPPED;
    private final PlayerSession playerSession = PlayerSession.getInstance();
    private final SystemSession systemSession = SystemSession.getInstance();

    /// NOTE Order of services is important
    private final Map<ServiceType, ServiceHolder> services = new LinkedHashMap<>();
    private Timer retryConnectionTimer;
    // Written on the EDT (retry Timer callback, stopRetryTimer), read on the ConnectionCheck-Worker
    // thread in onLlmConnectionStatus; volatile to make that cross-thread read safe.
    private volatile int retryAttemptNumber = 0;
    // Silences the spoken "connection failed" message during silent retries (first failure still speaks).
    // Written on the EDT in onLlmConnectionStatus, read on the ConnectionCheck-Worker thread; volatile.
    private volatile boolean suppressConnectionFailSpeech = false;

    public AppController() {
        UiBus.register(this);
        startUnlessControlsWait();
    }

    private void checkForUpdates() {
        // WHY: the check is a network call; react on completion so the EDT never waits on it.
        // Every UpdateAvailableEvent subscriber hops to the EDT itself.
        Updater.isUpdateAvailableAsync().whenComplete((updateAvailable, e) -> {
            if (e != null) {
                log.warn("Update check failed", e);
            } else if (updateAvailable) {
                GameEventBus.publish(new AiVoxResponseEvent(StringUtls.localizedSpeech("speech.updateAvailable")));
                UiBus.publish(new UpdateAvailableEvent());
            }
        });
    }

    /**
     * Starts the services - unless VEGA cannot drive the game with the binds file the game uses: a control it presses
     * is unbound, or on a chord in a blocking conflict. Then nothing starts - no AI, no microphone, no voice - and the
     * main window opens on BindForge, where those are fixed; they start by themselves once APPLY has sorted them
     * ({@link #onBindForgeEditsChanged}), or when the commander starts them by hand (Krondor, 2026-12-03). The binds file
     * is read off the EDT, which builds this controller.
     */
    private void startUnlessControlsWait() {
        Thread.ofPlatform().name("VegaControls-Check").start(() -> {
            VegaControlsReadiness readiness = BindingsMonitor.getInstance().readinessOnDisk();
            if (readiness.ready()) {
                VegaControlsHold.shared().release();
                UiBus.publish(new ToggleServicesEvent(true));
                return;
            }
            // WHY: the commander may have started the services by hand while the file was read - their choice stands.
            if (!VegaControlsHold.shared().hold()) return;
            // ERROR so the reason reaches the support bundle: "VEGA never starts" begins there.
            log.error("Services held back until VEGA's controls are set: readable={}, missing={}, blocking={}",
                    readiness.readable(), readiness.missing(), readiness.blocking().size());
            // WHY the way out too: starting by hand is the commander's choice, as long as they know what will fail.
            appendToLog(readiness.readable()
                    ? StringUtls.localizedSpeech("log.vegaControlsWait.controls",
                    readiness.missing().size() + readiness.blocking().size())
                    : StringUtls.localizedSpeech("log.vegaControlsWait.noFile"));
            UiBus.publish(new VegaControlsWaitEvent(true));
        });
    }

    /**
     * The BindForge edits changed - any edit, APPLY, RESTORE or first-time startup among them: the controls on disk may
     * be set now. Only a write changes the disk, so the other reads find what they found before.
     */
    @Subscribe
    public void onBindForgeEditsChanged(BindForgeEditsChangedEvent event) {
        startIfControlsNowSet();
    }

    @Subscribe
    public void onVegaControlsCheck(VegaControlsCheckEvent event) {
        startIfControlsNowSet();
    }

    /** While the services are held for VEGA's controls: reads them again, off the caller's thread, and starts if set. */
    private void startIfControlsNowSet() {
        if (!VegaControlsHold.shared().holding()) return;
        Thread.ofPlatform().name("VegaControls-Recheck").start(() -> {
            if (!VegaControlsHold.shared().holding()) return;
            if (!BindingsMonitor.getInstance().readinessOnDisk().ready()) return;
            if (releaseHold()) UiBus.publish(new ToggleServicesEvent(true));
        });
    }

    /** Ends the hold for this run, telling the screens if one was under way. @return whether a hold ended now */
    private static boolean releaseHold() {
        boolean ended = VegaControlsHold.shared().release();
        if (ended) UiBus.publish(new VegaControlsWaitEvent(false));
        return ended;
    }

    @Subscribe
    public void onBeepVolumeChangeEvent(NotificationVolumeChangedEvent event) {
        systemSession.setBeepVolume(event.getVolume());
    }

    @Subscribe
    public void onSttThreadsChangedEvent(SttThreadsChangedEvent event) {
        systemSession.setSttThreads(event.getNumThreads());
    }

    @Subscribe
    public void onSttVolumeChangedEvent(SttVolumeChangedEvent event) {
        systemSession.setVoiceVolume(event.getVolume());
    }

    @Subscribe
    public void onRadioVolumeChangedEvent(RadioVolumeChangedEvent event) {
        systemSession.setRadioVolume(event.volume());
    }

    /**
     * Answers every request to move the Sleep/Wake gate - the AI tab button, and the spoken "go to sleep" /
     * "wake up" commands alike. Persists the new state, announces it so the views that show the gate are told
     * by one place, then says it out loud.
     */
    @Subscribe
    public void onToggleSleepWake(ToggleSleepWakeEvent event) {
        appendToLog(event.sleeping() ? "Sleep mode on" : "Sleep mode off");
        systemSession.setSleeping(event.sleeping());
        UiBus.publish(new SleepWakeStateChangedEvent(event.sleeping()));
        GameEventBus.publish(new AiVoxResponseEvent(StringUtls.localizedSpeech(
                event.sleeping() ? "speech.sleepModeOn" : "speech.sleepModeOff")));
    }

    @Subscribe
    public void onRecalibrateAudio(RecalibrateAudioEvent event) {
        if (!audioCalibrationRunning.compareAndSet(false, true)) return;
        new Thread(this::runAudioCalibration, "AudioCalibrator-Thread").start();
    }

    /**
     * Stops voice input, calibrates and restarts it, all off the EDT: the capture line, the prompts and the speech
     * model together take about 20 seconds. The lifecycle lock is held throughout so no restart or service stop can
     * pull voice input out from under the run.
     */
    private void runAudioCalibration() {
        try {
            synchronized (lifecycleLock) {
                if (!isServiceRunning()) return;
                ServiceHolder holder = services.get(ServiceType.EARS);
                EarsInterface ears = holder == null ? null : holder.get();
                if (ears == null) return;

                appendToLog(StringUtls.localizedSpeech("log.audioCalibrationStarting"));
                ears.stop();
                boolean calibrated = calibrateAudio();
                try {
                    ears.start();
                } catch (Exception e) {
                    log.error("Failed to restart STT service after calibration", e);
                    appendToLog(StringUtls.localizedSpeech("log.sttRestartFailed", String.valueOf(e.getMessage())));
                }
                GameEventBus.publish(new MissionCriticalAnnouncementEvent(StringUtls.localizedResponse(
                        calibrated ? "speech.audioCalibrationComplete" : "speech.audioCalibrationFailed")));
            }
        } finally {
            audioCalibrationRunning.set(false);
            UiBus.publish(new AudioCalibrationFinishedEvent());
        }
    }

    private boolean calibrateAudio() {
        try {
            Mixer.Info inputMixerInfo = AudioDeviceEnumerator.resolveInputDevice(systemSession.getAudioInputDevice());
            AudioFormatDetector.Format format = AudioFormatDetector.detectSupportedFormat(inputMixerInfo);
            AudioCalibrator.calibrateRMS(format, inputMixerInfo);
            return true;
        } catch (Exception e) {
            // WHY broad and returning false: the calibration runs vendor audio code, and whatever it throws, voice input
            // restarts on the old thresholds. The on-screen line is for the commander; the log is for support.
            log.error("Audio calibration failed", e);
            appendToLog(StringUtls.localizedSpeech("log.audioCalibrationFailed", String.valueOf(e.getMessage())));
            return false;
        }
    }

    @Subscribe
    void onToggleServiceEvent(ToggleServicesEvent event) {
        new Thread(() -> {
            if (event.isStartService()) {
                // WHY: started by hand while held for VEGA's controls - the commander's choice ends the hold.
                releaseHold();
                try {
                    startServices();
                } catch (Exception e) {
                    log.error("Failed to start services, stopping", e);
                    // Surface the reason to the user (e.g. an unsupported LLM provider), not just the log file.
                    appendToLog(StringUtls.localizedSpeech("log.serviceStartFailed", String.valueOf(e.getMessage())));
                    stopServices();
                }
            } else {
                stopServices();
            }
        }).start();
    }

    /**
     * WHY on the publishing thread, unlike the restarts: the uninstall that publishes it deletes LM Studio's folder
     * next, and must not start before LM Studio has let go of its files.
     */
    @Subscribe
    void onStopLocalLlmHostEvent(StopLocalLlmHostEvent event) {
        synchronized (lifecycleLock) {
            ServiceHolder host = services.get(ServiceType.LOCAL_LLM_HOST);
            if (host != null) host.stop();
        }
    }

    @Subscribe
    void onRestartBrainEvent(RestartBrainEvent event) {
        new Thread(this::restartBrainService, "BrainRestart-Thread").start();
    }

    /**
     * The installation being played changed (linux-several-installations.md, rule 2): only what reads its two folders
     * restarts - the journal parser, the auxiliary-files monitor and the bindings monitor - so push-to-talk, VEGA and
     * the Hands thread, with its input-permission prompt, are left running.
     */
    @Subscribe
    void onGameFoldersChanged(GameFoldersChangedEvent event) {
        new Thread(this::restartGameFolderReaders, "GameFoldersRestart-Thread").start();
    }

    private void restartGameFolderReaders() {
        synchronized (lifecycleLock) {
            if (!isServiceRunning()) return;
            for (ServiceType type : List.of(ServiceType.JOURNAL_PARSER, ServiceType.AUXILIARY_FILES_MONITOR)) {
                ServiceHolder holder = services.get(type);
                if (holder == null) continue;
                holder.stop();
                try {
                    holder.start();
                } catch (RuntimeException e) {
                    // WHY: broad at the worker-thread boundary - one reader that cannot start must not keep the other
                    // stopped; the log says which.
                    log.error("Failed to restart {} on the new game folders", type, e);
                }
            }
            BindingsMonitor.getInstance().watchAgain();
            appendToLog("Game folders changed: " + PlayerSession.getInstance().getJournalPath());
        }
    }

    @Subscribe
    void onRestartServicesEvent(RestartServicesEvent event) {
        new Thread(this::restartAllServices, "ServicesRestart-Thread").start();
    }

    /**
     * Full stop/start of every service. Used when a setting change alters the service registry
     * itself rather than the config of an existing service (e.g. a change that adds or removes a
     * {@link ServiceType}). A granular {@link RestartBrainEvent} cannot do that, so the whole set is
     * rebuilt. No-op when services are stopped (the change takes effect on the next Start).
     */
    private void restartAllServices() {
        synchronized (lifecycleLock) {
            if (!isServiceRunning()) return;
            stopServices();
            try {
                startServices();
            } catch (Exception e) {
                // WHY: broad catch at the worker-thread boundary - a startup failure must be surfaced to the
                // user (console log) and leave services cleanly stopped, not kill the thread half-running.
                log.error("Failed to restart services", e);
                appendToLog(StringUtls.localizedSpeech("log.serviceStartFailed", String.valueOf(e.getMessage())));
                stopServices();
            }
        }
    }

    /**
     * Starts the app's own LM Studio when the settings now call for it - an install that just finished saved them -
     * and stops it when they no longer do, such as a switch to a cloud model. Left alone when nothing changed for it,
     * since stopping and starting it reloads the model. An LM Studio an install run left up with no host is stopped
     * too when the brain has moved off this PC.
     */
    private void matchLocalLlmHostToSettings() {
        ServiceHolder host = services.get(ServiceType.LOCAL_LLM_HOST);
        if (host == null) return;
        boolean wanted = LmStudioHost.isWanted();
        if (wanted && !host.isStarted()) {
            host.start();
        } else if (!wanted) {
            if (host.isStarted()) {
                host.stop();
                LmStudioHost.reportStoppedIfBrainMovedAway();
            }
            LmStudioHost.stopIfBrainMovedAway();
        }
    }

    private void restartBrainService() {
        synchronized (lifecycleLock) {
            if (!isServiceRunning()) {
                // WHY: with the services stopped there is no brain to restart, but an install run may have left the
                // app's own LM Studio up, and a move off this PC should free its model now, not at exit.
                LmStudioHost.stopIfBrainMovedAway();
                return;
            }
            // VEGA subsystem is the LLM service; restart it so an LLM source (local/cloud) change is
            // picked up.
            ServiceHolder brain = services.get(ServiceType.VEGA);
            if (brain == null) return;
            appendToLog("Restarting LLM service...");
            // A restart is how a provider change takes effect; the old provider's record says nothing of the new one.
            AiServiceHealth.getInstance().reset();
            brain.stop();
            matchLocalLlmHostToSettings();
            brain.start();
            appendToLog("LLM service restarted");
            if (sleepNoticeHeldBack) {
                announceSleepModeIfAsleep();
            }
            Timer checkTimer = new Timer(2000, e -> connectionCheck());
            checkTimer.setRepeats(false);
            checkTimer.start();
        }
    }

    @Subscribe
    void onLanguageChangedEvent(LanguageChangedEvent event) {
        // The new language's command phrases are all unembedded; embed them before its first order.
        SemanticCatalogWarmer.warmInBackground();
        new Thread(this::restartEarsService, "EarsRestart-Lang-Thread").start();
        // Delay so the language-change announcement can finish playing before TTS rebuilds
        new Thread(() -> {
            try {
                Thread.sleep(5_000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
            restartMouthService();
        }, "MouthRestart-Lang-Thread").start();
    }

    @Subscribe
    void onRestartMouthEvent(RestartMouthEvent event) {
        new Thread(this::restartMouthService, "MouthRestart-Thread").start();
    }

    @Subscribe
    void onRestartEarsEvent(RestartEarsEvent event) {
        new Thread(this::restartEarsService, "EarsRestart-Thread").start();
    }

    private void restartEarsService() {
        synchronized (lifecycleLock) {
            if (!isServiceRunning()) return;
            ServiceHolder ears = services.get(ServiceType.EARS);
            if (ears == null) return;
            appendToLog("Restarting STT service...");
            ears.stop();
            try {
                ears.start();
                appendToLog("STT service restarted");
            } catch (Exception e) {
                log.error("Failed to restart STT service", e);
                appendToLog(StringUtls.localizedSpeech("log.sttRestartFailed", String.valueOf(e.getMessage())));
            }
        }
    }

    private void restartMouthService() {
        synchronized (lifecycleLock) {
            if (!isServiceRunning()) return;
            ServiceHolder mouth = services.get(ServiceType.MOUTH);
            if (mouth == null) return;
            appendToLog("Restarting TTS service...");

            // A dedicated radio engine is needed only when the main mouth is not itself the radio engine.
            // The main mouth can change with what this restart reacts to (the TTS provider), and every
            // engine is a singleton shared with the main mouth, so the radio engine is always retired BEFORE
            // the main mouth restarts: starting a main mouth while the same singleton still holds the RADIO
            // role would silence all narration.
            TtsProvider mainMouth = ApiFactory.getInstance().getActiveTtsProvider();
            TtsProvider radioMouth = RadioVoicing.engine();
            boolean needRadio = radioMouth != mainMouth;

            ServiceHolder radio = services.get(ServiceType.RADIO_MOUTH);
            if (radio != null) radio.stop();
            if (!needRadio) services.remove(ServiceType.RADIO_MOUTH);

            mouth.stop();
            mouth.start();

            if (needRadio) {
                ServiceHolder fresh = new ServiceHolder(() -> radioEngine(radioMouth));
                services.put(ServiceType.RADIO_MOUTH, fresh);
                fresh.start();
            }
            appendToLog("TTS service restarted");
        }
    }

    private void appendToLog(String data) {
        UiBus.publish(new AppLogEvent(data));
    }

    private void startServices() {
        synchronized (lifecycleLock) {
            if (serviceState != ServicesStateEvent.State.STOPPED) {
                log.info("Ignoring service start request while lifecycle state is {}", serviceState);
                return;
            }
            transitionTo(ServicesStateEvent.State.STARTING);

            try {
                checkForUpdates();
                UiBus.publish(new ClearChatEvent());
                // Marks the restart in the kept system log, so a bundle shows where one session ends.
                appendToLog(StringUtls.localizedSpeech("log.servicesStarting"));
                AiServiceHealth.getInstance().reset();
                initServices();

                for (ServiceHolder service : services.values()) {
                    service.start();
                }

                transitionTo(ServicesStateEvent.State.RUNNING);
                // Load the embedding model and embed the command catalog now, so the commander's first order
                // does not pay ~4 s for it before the LLM is even asked.
                SemanticCatalogWarmer.warmInBackground();

                // WHY no "connecting" line: the check answers within a second or two, and its result is the only
                // part worth saying - on a fresh install not even that, since SetupCheck has already said why.
                Timer connectionCheckTimer = new Timer(2000, e -> connectionCheck());
                connectionCheckTimer.setRepeats(false);
                connectionCheckTimer.start();

                // Setup first: it speaks about what is missing entirely, and the checks below assume a
                // configured app (KeyBindCheck reads a bindings profile; LocalLlmModelCheck judges a model).
                SetupCheck.getInstance().check();
                KeyBindCheck.getInstance().check();
                // WHY after KeyBindCheck: the binding warnings are said first and BindForge's notice after, in a fixed
                // order (Storage S14c). On its own thread - startup never waits on the disk for a hint.
                StartupNotice.stored().runInBackground(AppController::sayStartupNotice);
                CustomCommandLoadAnnouncement.getInstance().announce();
                LocalLlmModelCheck.getInstance().check();
                GameEditionCheck.getInstance().check();
                announceSleepModeIfAsleep();
            } catch (RuntimeException | Error e) {
                log.error("Service startup failed while lifecycle was STARTING", e);
                stopServiceRegistry();
                transitionTo(ServicesStateEvent.State.STOPPED);
                throw e;
            }
        }
    }

    /**
     * One line of BindForge's notice at Elite-Intel start: said once, straight to TTS as {@code SetupCheck} says its
     * warnings, and to the app log (Storage S14c).
     */
    private static void sayStartupNotice(String line) {
        GameEventBus.publish(new VocalisationRequestEvent(line, MissionCriticalAnnouncementEvent.class, false));
        UiBus.publish(new AppLogEvent(line));
    }

    /**
     * Says out loud that the microphone gate is shut, when the services come up with Sleep/Wake still asleep
     * from a previous session. Spoken straight to TTS rather than through VEGA, for the same reason
     * {@link SetupCheck} does it: an app that silently ignores everything the commander says is
     * indistinguishable from a broken one, so the warning must not depend on the path it is warning about.
     * <p>
     * Silent while push-to-talk is on, where the mapped button already gates the microphone and the stored
     * sleep flag is not consulted at all. Held back while no model is set up, since the phrase it names would only
     * be answered with what is missing, and said when one is ({@link #restartBrainService}): a new install starts
     * asleep, so a commander who has just set up a model would otherwise be ignored with no word why.
     */
    private void announceSleepModeIfAsleep() {
        if (systemSession.isPushToTalkEnabled() || !systemSession.isSleeping()) {
            return;
        }
        sleepNoticeHeldBack = SetupCheck.llmGapSpeechKey().isPresent();
        if (sleepNoticeHeldBack) {
            return;
        }
        VoiceGateWords words = VoiceGateWords.current();
        GameEventBus.publish(new MissionCriticalAnnouncementEvent(words.hasCustomWake()
                ? StringUtls.localizedSpeech("speech.sleepModeStartupNoticeCustom", words.wake())
                : StringUtls.localizedSpeech("speech.sleepModeStartupNotice")));
        appendToLog("Starting in sleep mode: voice input is ignored until a wake phrase or the WAKE UP button.");
    }

    @Subscribe
    public void onLlmConnectionStatus(LlmConnectionStatusEvent event) {
        suppressConnectionFailSpeech = !event.connected() && retryAttemptNumber > 0;
        SwingUtilities.invokeLater(() -> {
            if (event.connected()) {
                stopRetryTimer();
            } else if (isServiceRunning()) {
                startRetryTimer();
            }
        });
    }

    private void connectionCheck() {
        bgExecutor.submit(() -> {
            try {
                // Probes the command model VEGA runs on. Publishing LlmConnectionStatusEvent drives the UI +
                // retry timer; the spoken result is silenced during silent retries via suppressConnectionFailSpeech.
                AiServiceVerdict verdict = AiServiceCheck.live().run();
                UiBus.publish(new LlmConnectionStatusEvent(verdict.connected()));
                if (verdict.isSetupGap()) {
                    // SetupCheck has already said what is missing; saying it again right after adds nothing.
                    return;
                }
                if (!suppressConnectionFailSpeech) {
                    String line = verdict.connected()
                            ? StringUtls.localizedResponse("speech.connectionSuccessful")
                            : AiServiceReport.spoken(verdict);
                    GameEventBus.publish(new AiVoxResponseEvent(line));
                }
            } catch (Exception e) {
                log.warn("Connection check failed", e);
            }
        });
    }

    private void startRetryTimer() {
        if (retryConnectionTimer != null && retryConnectionTimer.isRunning()) return;
        retryConnectionTimer = new Timer(30_000, e -> {
            retryAttemptNumber++;
            connectionCheck();
        });
        retryConnectionTimer.setRepeats(true);
        retryConnectionTimer.start();
        log.info("LLM connection retry timer started (30s interval)");
    }

    private void stopRetryTimer() {
        retryAttemptNumber = 0;
        if (retryConnectionTimer != null) {
            retryConnectionTimer.stop();
            retryConnectionTimer = null;
        }
    }

    private void stopServices() {
        synchronized (lifecycleLock) {
            if (serviceState == ServicesStateEvent.State.STOPPED
                    || serviceState == ServicesStateEvent.State.STOPPING) {
                return;
            }
            transitionTo(ServicesStateEvent.State.STOPPING);
            stopRetryTimer();
            stopServiceRegistry();
            transitionTo(ServicesStateEvent.State.STOPPED);
            UiBus.publish(new AppLogEvent("All services are stopped\n\n"));
        }
    }

    private void initServices() {
        this.services.clear();
        this.services.putAll(buildServices(
                ApiFactory.getInstance().getActiveTtsProvider(), RadioVoicing.engine()));
    }

    private void stopServiceRegistry() {
        List<ServiceType> reverseOrder = new ArrayList<>(services.keySet());
        Collections.reverse(reverseOrder);
        for (ServiceType type : reverseOrder) {
            ServiceHolder holder = services.get(type);
            if (holder != null) {
                holder.stop();
            }
        }
        services.clear();
    }

    private boolean isServiceRunning() {
        return serviceState == ServicesStateEvent.State.RUNNING;
    }

    // WHY: transitions are published while lifecycleLock is held so a state change and the work it guards
    // cannot interleave with another lifecycle call. UiBus delivery is synchronous, so ServicesStateEvent
    // subscribers must not block or synchronously re-enter a lifecycle method; current ones only
    // invokeLater or spawn their own threads.
    private void transitionTo(ServicesStateEvent.State target) {
        serviceState = target;
        UiBus.publish(new ServicesStateEvent(target));
    }

    /**
     * Builds the ordered service registry. Static and side-effect-free (it only wires lazy suppliers,
     * nothing is started here) so the registration can be verified in tests without standing up the
     * controller. Order matters: audio and command execution come up first, then the VEGA subsystem
     * (the sole LLM service since the legacy command pipeline was removed). Live game-file monitors start
     * last so journal/status subscriber cascades cannot publish into a half-started speech/VEGA layer.
     * <p>
     * Radio transmissions are voiced by the engine {@link RadioVoicing} names for the game client's language,
     * never by the main mouth as such. When that engine is also the main mouth it handles radio through its
     * own queue and no extra service is needed; otherwise a dedicated {@link ServiceType#RADIO_MOUTH} runs it
     * in its radio role alongside the main mouth - which may be the other local engine.
     *
     * @param mainMouth the engine the main mouth will actually be (see {@code ApiFactory#getActiveTtsProvider})
     * @param radioMouth the engine that voices radio (see {@link RadioVoicing#engine()})
     */
    static LinkedHashMap<ServiceType, ServiceHolder> buildServices(TtsProvider mainMouth, TtsProvider radioMouth) {
        LinkedHashMap<ServiceType, ServiceHolder> services = new LinkedHashMap<>();
        // Diagnostics swaps in a no-op EARS: the microphone/STT is never used (input comes from the file), and
        // skipping the heavy STT model load is a large startup win with no effect on the run. TTS is NOT
        // suppressed - the DiagnosticsSpeechGateway (wired below) delegates to the real speech path, so the
        // VEGA voice stays audible and the chat panel shows replies, matching a live session.
        boolean diagnostics = DiagnosticsMode.isEnabled();
        services.put(ServiceType.MOUTH, new ServiceHolder(ApiFactory.getInstance()::getMouthImpl));
        if (radioMouth != mainMouth) {
            services.put(ServiceType.RADIO_MOUTH, new ServiceHolder(() -> radioEngine(radioMouth)));
        }
        services.put(ServiceType.EARS, new ServiceHolder(
                diagnostics ? DiagnosticsEars::new : ApiFactory.getInstance()::getEarsImpl));
        services.put(ServiceType.HANDS, new ServiceHolder(HandsService::new));
        services.put(ServiceType.DEVICE, new ServiceHolder(() -> new ManagedService() {
            public void start() {
                DeviceService.getInstance().start();
            }

            public void stop() {
                DeviceService.getInstance().stop();
            }
        }));
        // After DEVICE, whose poll loop feeds it the button transitions, and after EARS, because the gate it
        // arms is the microphone's and there must be a microphone to gate.
        services.put(ServiceType.PUSH_TO_TALK, new ServiceHolder(PushToTalkService::getInstance));
        // VEGA subsystem is the LLM service (the legacy command pipeline was removed). In diagnostics
        // mode it is wired with a recording execution gateway (file-fed phrases exercise the real routing path
        // without pressing keys into the game or calling third-party REST APIs) and a speech gateway that
        // delegates to the real TTS path (audible voice + chat-panel replies, indistinguishable from normal).
        // Before VEGA, so the brain finds the app's own LM Studio answering, and stopped after it. Not started at all
        // (a null instance) unless the app installed LM Studio and the brain runs on it.
        services.put(ServiceType.LOCAL_LLM_HOST, new ServiceHolder(LmStudioHost::forOwnedInstall));
        services.put(ServiceType.VEGA, new ServiceHolder(diagnostics
                ? () -> new VegaSubsystemGate(null, new DiagnosticsExecutionGateway(), new DiagnosticsSpeechGateway())
                : VegaSubsystemGate::new));
        services.put(ServiceType.NOTIFICATION_MONITOR, new ServiceHolder(DeferredNotificationMonitor::getInstance));
        services.put(ServiceType.MISSING_MISSION_MONITOR, new ServiceHolder(MissingMissionMonitor::getInstance));
        services.put(ServiceType.WEB_SOCKET, new ServiceHolder(IntegrationSocket::getInstance));
        // The phone HUD listens only while the services run (if its switch is on), so a phone shows Elite Intel as not
        // running while they are stopped. Before the game-file monitors, which stay last.
        services.put(ServiceType.MOBILE_HUD, new ServiceHolder(() -> new ManagedService() {
            public void start() {
                MobileHudServer.getInstance().servicesStarted();
            }

            public void stop() {
                MobileHudServer.getInstance().servicesStopped();
            }
        }));
        // Diagnostics also stubs the live game-file monitors: AuxiliaryFilesMonitor re-reads the game's stale
        // Status.json every 120 ms and JournalParser tails the real journal, both of which would overwrite the
        // Status/session the harness sets via @visible/@status/@event - defeating deterministic context control
        // and silently dropping any command gated on isVisibleForLLM. The harness owns game state instead.
        // Before the journal parser: it may change the folder the parser reads, the moment the game starts in another
        // installation (linux-several-installations.md, rule 3).
        services.put(ServiceType.PLAYED_INSTALLATION, new ServiceHolder(
                diagnostics ? NoOpService::new : PlayedInstallationFollower::new));
        services.put(ServiceType.JOURNAL_PARSER, new ServiceHolder(
                diagnostics ? NoOpService::new : JournalParser::new));
        services.put(ServiceType.AUXILIARY_FILES_MONITOR, new ServiceHolder(
                diagnostics ? NoOpService::new : AuxiliaryFilesMonitor::new));
        return services;
    }

    /**
     * The engine that voices radio, in its radio role. The cloud engines are deliberately absent: Google is
     * the paid main mouth, and radio chatter is not worth a commander's per-character bill, while a local
     * engine can read every script (see {@link RadioVoicing}).
     */
    private static ManagedService radioEngine(TtsProvider provider) {
        return switch (provider) {
            case SUPERTONIC -> radioLocal(SupertonicTTS.getInstance());
            case GOOGLE -> throw new IllegalArgumentException(provider + " never voices radio transmissions");
        };
    }

    private static SherpaOnnxTTS radioLocal(SherpaOnnxTTS engine) {
        engine.setRole(SherpaOnnxTTS.Role.RADIO);
        return engine;
    }

    static class ServiceHolder {
        private final Supplier<? extends ManagedService> creator;
        private ManagedService instance;

        ServiceHolder(Supplier<? extends ManagedService> creator) {
            this.creator = Objects.requireNonNull(creator);
        }

        synchronized void start() {
            if (instance != null) return;
            ManagedService created = creator.get();
            if (created == null) return;
            instance = created;
            try {
                created.start();
            } catch (RuntimeException | Error e) {
                instance = null;
                try {
                    created.stop();
                } catch (RuntimeException | Error stopFailure) {
                    e.addSuppressed(stopFailure);
                }
                throw e;
            }
        }

        /**
         * Whether a service is running in this holder. False after a start whose creator declined with {@code null}.
         */
        synchronized boolean isStarted() {
            return instance != null;
        }

        synchronized void stop() {
            if (instance != null) {
                instance.stop();
                instance = null;
            }
        }

        @SuppressWarnings("unchecked")
        <T extends ManagedService> T get() {
            return (T) instance;
        }
    }

    enum ServiceType {
        MOUTH, RADIO_MOUTH, EARS, HANDS, DEVICE, PUSH_TO_TALK,
        LOCAL_LLM_HOST, VEGA, NOTIFICATION_MONITOR, MISSING_MISSION_MONITOR, WEB_SOCKET, MOBILE_HUD,
        PLAYED_INSTALLATION, JOURNAL_PARSER, AUXILIARY_FILES_MONITOR
    }
}
