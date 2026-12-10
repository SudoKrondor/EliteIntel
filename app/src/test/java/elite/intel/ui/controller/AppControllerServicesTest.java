package elite.intel.ui.controller;

import elite.intel.ai.mouth.TtsProvider;
import elite.intel.ui.controller.AppController.ServiceType;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Guards the service registry against a registration silently going missing (e.g. dropped by a bad
 * merge, as happened to MOUTH/EARS - which left the app with no audio in or out). Verifies the audio
 * services are always wired and that the VEGA subsystem (the sole LLM service) is registered.
 */
class AppControllerServicesTest {

    @Test
    void audioServicesAreAlwaysRegistered() {
        for (TtsProvider mainMouth : TtsProvider.values()) {
            Set<ServiceType> types = AppController.buildServices(mainMouth, TtsProvider.SUPERTONIC).keySet();
            assertTrue(types.contains(ServiceType.MOUTH), "MOUTH (TTS) must be registered, mouth=" + mainMouth);
            assertTrue(types.contains(ServiceType.EARS), "EARS (STT) must be registered, mouth=" + mainMouth);
        }
    }

    @Test
    void radioMouthOnlyRegisteredWhenTheMainMouthIsNotTheRadioEngine() {
        // Cloud main mouth: radio is voiced by a dedicated always-on Supertonic engine.
        assertTrue(AppController.buildServices(TtsProvider.GOOGLE, TtsProvider.SUPERTONIC)
                .containsKey(ServiceType.RADIO_MOUTH));
        // The main mouth IS the radio engine: it voices radio through its own queue, no extra engine. A second
        // holder would hand the same singleton the RADIO role and silence all narration.
        assertFalse(AppController.buildServices(TtsProvider.SUPERTONIC, TtsProvider.SUPERTONIC)
                .containsKey(ServiceType.RADIO_MOUTH));
    }

    @Test
    void vegaSubsystemIsRegistered() {
        assertTrue(AppController.buildServices(TtsProvider.GOOGLE, TtsProvider.SUPERTONIC)
                .containsKey(ServiceType.VEGA));
    }

    /**
     * The app's own LM Studio must be answering before the brain starts, so its connection check finds it, and it
     * must go after the brain on the way down (docs/LM_STUDIO_INSTALL_ASSISTANCE.md, "Starting and stopping").
     */
    @Test
    void theAppsOwnLmStudioComesUpBeforeVega() {
        List<ServiceType> order =
                List.copyOf(AppController.buildServices(TtsProvider.GOOGLE, TtsProvider.SUPERTONIC).keySet());
        assertTrue(order.indexOf(ServiceType.LOCAL_LLM_HOST) >= 0);
        assertEquals(order.indexOf(ServiceType.VEGA) - 1, order.indexOf(ServiceType.LOCAL_LLM_HOST));
    }

    /**
     * Push-to-talk used to run off a Swing settings panel, so it worked only because that tab is built at
     * startup. As a service it needs the registry entry, and it needs the device poll loop feeding it and a
     * microphone to put to sleep before it arms.
     */
    @Test
    void pushToTalkComesUpAfterTheDevicesAndTheMicrophone() {
        for (TtsProvider mainMouth : TtsProvider.values()) {
            List<ServiceType> order =
                    List.copyOf(AppController.buildServices(mainMouth, TtsProvider.SUPERTONIC).keySet());
            assertTrue(order.contains(ServiceType.PUSH_TO_TALK),
                    "the controller button must work without opening settings, mouth=" + mainMouth);
            assertTrue(order.indexOf(ServiceType.DEVICE) < order.indexOf(ServiceType.PUSH_TO_TALK));
            assertTrue(order.indexOf(ServiceType.EARS) < order.indexOf(ServiceType.PUSH_TO_TALK));
        }
    }

    /** Storage S2b (Alan, 2026-10-25): nothing writes a .buttonMap at startup any more - APPLY does, from S4. */
    @Test
    void noServiceWritesButtonMapsAtStartup() {
        List<String> names = AppController.buildServices(TtsProvider.GOOGLE, TtsProvider.SUPERTONIC).keySet().stream()
                .map(Enum::name).toList();
        assertFalse(names.contains("BUTTON_MAP_STARTUP"));
    }

    /**
     * BindForge does not watch the device files, nor announce an installation that missed a write: the check runs at
     * three moments instead, and APPLY leaves an installation that differs for it (Storage S4a; overview.md,
     * <em>External change detection</em>).
     */
    @Test
    void noServiceWatchesTheDeviceFilesOrAnnouncesAMissedWrite() {
        List<String> names = AppController.buildServices(TtsProvider.GOOGLE, TtsProvider.SUPERTONIC).keySet().stream()
                .map(Enum::name).toList();
        assertFalse(names.contains("DEVICE_FILES_MONITOR"));
        assertFalse(names.contains("CATCH_UP_ANNOUNCEMENT"));
    }

    @Test
    void audioComesUpBeforeVegaAndJournal() {
        List<ServiceType> order =
                List.copyOf(AppController.buildServices(TtsProvider.GOOGLE, TtsProvider.SUPERTONIC).keySet());
        // c5651efb intent: start Mouth and Ears before the journal/aux monitors and the LLM subsystem.
        assertTrue(order.indexOf(ServiceType.MOUTH) < order.indexOf(ServiceType.JOURNAL_PARSER));
        assertTrue(order.indexOf(ServiceType.EARS) < order.indexOf(ServiceType.JOURNAL_PARSER));
        assertTrue(order.indexOf(ServiceType.EARS) < order.indexOf(ServiceType.VEGA));
    }

    @Test
    void liveGameFileMonitorsStartAfterVegaAndEventConsumers() {
        for (TtsProvider mainMouth : TtsProvider.values()) {
            List<ServiceType> order =
                    List.copyOf(AppController.buildServices(mainMouth, TtsProvider.SUPERTONIC).keySet());
            assertTrue(order.indexOf(ServiceType.VEGA) < order.indexOf(ServiceType.JOURNAL_PARSER));
            assertTrue(order.indexOf(ServiceType.WEB_SOCKET) < order.indexOf(ServiceType.JOURNAL_PARSER));
            assertTrue(order.indexOf(ServiceType.MISSING_MISSION_MONITOR) < order.indexOf(ServiceType.JOURNAL_PARSER));
            assertEquals(
                    List.of(ServiceType.JOURNAL_PARSER, ServiceType.AUXILIARY_FILES_MONITOR),
                    order.subList(order.size() - 2, order.size()));
        }
    }

    /** The phone HUD starts and stops with the services, so a phone shows Elite Intel as not running while they are off. */
    @Test
    void thePhoneHudIsAService() {
        for (TtsProvider mainMouth : TtsProvider.values()) {
            assertTrue(AppController.buildServices(mainMouth, TtsProvider.SUPERTONIC)
                    .containsKey(ServiceType.MOBILE_HUD), "mouth=" + mainMouth);
        }
    }

    /**
     * The brain restart asks this to decide whether the app's own LM Studio must be started or stopped, and a creator
     * that declines - no LM Studio of the app's own - leaves nothing running.
     */
    @Test
    void serviceHolderSaysWhetherAServiceIsRunning() {
        AppController.ServiceHolder declined = new AppController.ServiceHolder(() -> null);
        declined.start();
        assertFalse(declined.isStarted());

        AppController.ServiceHolder holder = new AppController.ServiceHolder(() -> new ManagedService() {
            @Override
            public void start() {
            }

            @Override
            public void stop() {
            }
        });
        holder.start();
        assertTrue(holder.isStarted());
        holder.stop();
        assertFalse(holder.isStarted());
    }

    @Test
    void serviceHolderStartIsIdempotentUntilStopped() {
        AtomicInteger starts = new AtomicInteger();
        AtomicInteger stops = new AtomicInteger();
        AppController.ServiceHolder holder = new AppController.ServiceHolder(() -> new ManagedService() {
            @Override
            public void start() {
                starts.incrementAndGet();
            }

            @Override
            public void stop() {
                stops.incrementAndGet();
            }
        });

        holder.start();
        holder.start();
        assertEquals(1, starts.get());

        holder.stop();
        holder.stop();
        assertEquals(1, stops.get());

        // Idempotent "until stopped": a fresh start after a stop creates a new instance and starts again.
        holder.start();
        assertEquals(2, starts.get());
    }
}
