package elite.intel.ai.mouth.subscribers;

import com.google.common.eventbus.Subscribe;
import elite.intel.ai.ears.IsSpeakingEvent;
import elite.intel.ai.mouth.subscribers.events.AiVoxDemoEvent;
import elite.intel.ai.mouth.subscribers.events.AiVoxResponseEvent;
import elite.intel.ai.mouth.subscribers.events.LocalVoiceAuditionEvent;
import elite.intel.ai.mouth.subscribers.events.MissionCriticalAnnouncementEvent;
import elite.intel.ai.mouth.subscribers.events.RadioTransmissionEvent;
import elite.intel.ai.mouth.subscribers.events.VocalisationRequestEvent;
import elite.intel.crew.CrewStation;
import elite.intel.eventbus.GameEventBus;
import elite.intel.i18n.Language;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Guards routing into the Mouth-owned handle instead of producer-owned speaking-state events. */
class VocalisationRouterTest {

    private final List<Object> registered = new ArrayList<>();
    private final VocalisationRouter router = new VocalisationRouter();

    @AfterEach
    void unregister() {
        registered.forEach(GameEventBus::unregister);
    }

    @Test
    void activeMouthClaimsAndOwnsTheSpeakingLifecycle() {
        FakeMouth mouth = register(new FakeMouth());
        SpeakingRecorder speaking = register(new SpeakingRecorder());

        router.onAiVoxResponseEvent(new AiVoxResponseEvent("course plotted"));

        assertNotNull(mouth.request);
        assertEquals(List.of(true), speaking.states);
        mouth.request.handle().complete();
        assertEquals(List.of(true, false), speaking.states);
    }

    @Test
    void reentrantRoutingWaitsForTheMouthBeforeCheckingForAnUnclaimedRequest() {
        FakeMouth mouth = register(new FakeMouth());
        register(router);

        GameEventBus.publish(new AiVoxResponseEvent("startup greeting"));

        assertNotNull(mouth.request);
        assertTrue(mouth.request.handle().isHandled());
        assertFalse(mouth.request.handle().isDone(),
                "the post-dispatch no-Mouth check must not reject a request the Mouth claimed");
        mouth.request.handle().complete();
    }

    @Test
    void callerFutureFailsWhenNoMouthAcceptsTheRequest() {
        CompletableFuture<Void> completion = new CompletableFuture<>();

        router.onAiVoxResponseEvent(new AiVoxResponseEvent("course plotted", completion));

        assertTrue(completion.isCompletedExceptionally());
    }

    @Test
    void fleetVoiceAuditionsKeepTheirShipAndCarrierRoutes() {
        FakeMouth mouth = register(new FakeMouth());

        router.onVoiceDemoEvent(new AiVoxDemoEvent("Ship check", "af_heart", false));
        VocalisationRequestEvent ship = mouth.request;
        assertEquals(AiVoxDemoEvent.class, ship.getOriginType());
        assertEquals("af_heart", ship.getVoiceName());
        assertFalse(ship.isRadio());
        ship.handle().complete();

        router.onVoiceDemoEvent(new AiVoxDemoEvent("Carrier check", "af_bella", true));
        VocalisationRequestEvent carrier = mouth.request;
        assertEquals(AiVoxDemoEvent.class, carrier.getOriginType());
        assertEquals("af_bella", carrier.getVoiceName());
        assertTrue(carrier.isRadio());
        carrier.handle().complete();
    }

    /**
     * A docking grant is our Italian on an English client: the mouth must be told the language the publisher
     * wrote it in, or Supertonic reads it with an English accent and English numbers.
     */
    @Test
    void aTransmissionCarriesTheLanguageItsPublisherWroteItIn() {
        VocalisationRequestEvent request = VocalisationRequestEvent.transmission(new RadioTransmissionEvent(
                "Controllo del traffico di Jameson. Procedere al pad di atterraggio 12.", Language.IT,
                "Controllo del traffico di Jameson", null, Set.of()));

        assertEquals(Language.IT, request.getTextLanguage());
        assertTrue(request.isRadio());
        assertEquals(RadioTransmissionEvent.class, request.getOriginType());
    }

    /**
     * The pronunciation dialog plays a word from another language's list in that language, so a Russian entry is
     * heard as the Russian radio will say it whatever language the app is in.
     */
    @Test
    void aLocalVoiceAuditionCarriesTheLanguageItWasAskedIn() {
        FakeMouth mouth = register(new FakeMouth());

        router.onLocalVoiceAuditionEvent(new LocalVoiceAuditionEvent("Лаве", "F1", Language.RU));

        assertEquals(Language.RU, mouth.request.getTextLanguage());
        assertEquals("F1", mouth.request.getVoiceName());
        assertTrue(mouth.request.isLocalVoiceAudition());
        assertFalse(mouth.request.isRadio());
        mouth.request.handle().complete();

        router.onLocalVoiceAuditionEvent(new LocalVoiceAuditionEvent("Voice test", "F1"));

        assertNull(mouth.request.getTextLanguage(), "the voice tuning test reads in the commander's language");
        mouth.request.handle().complete();
    }

    /** A game-event callout is VEGA's speech, heard over the away effect; a system response is not. */
    @Test
    void aGameEventCalloutIsVegaSpeechAndASystemResponseIsNot() {
        FakeMouth mouth = register(new FakeMouth());

        router.onAiVoxResponseEvent(new AiVoxResponseEvent("Welcome back, commander.", CrewStation.VEGA));
        assertTrue(mouth.request.isVegaSpeech());
        assertTrue(mouth.request.canBeInterrupted());
        assertEquals(AiVoxResponseEvent.class, mouth.request.getOriginType());
        assertEquals(CrewStation.VEGA, mouth.request.getStation());
        mouth.request.handle().complete();

        router.onAiVoxResponseEvent(new AiVoxResponseEvent("Bindings file not found."));
        assertFalse(mouth.request.isVegaSpeech(), "a system response stays dry wherever the commander is");
        mouth.request.handle().complete();
    }

    @Test
    void speechWeWroteStatesNoLanguageAndSoReadsInTheCommanders() {
        assertNull(new VocalisationRequestEvent("course plotted", AiVoxResponseEvent.class, true).getTextLanguage());
    }

    @Test
    void anotherProgramsLineCarriesTheLanguageItWasWrittenIn() {
        VocalisationRequestEvent ordinary = VocalisationRequestEvent.systemSpeech("Signale erkannt.", Language.DE);
        assertEquals(Language.DE, ordinary.getTextLanguage());
        assertTrue(ordinary.canBeInterrupted());
        assertTrue(ordinary.handle().interruptible());
        assertEquals(AiVoxResponseEvent.class, ordinary.getOriginType());
        assertTrue(ordinary.isVegaSpeech(), "said in the ship's voice, like VEGA's own speech");

        VocalisationRequestEvent critical = VocalisationRequestEvent.missionCritical("Corps critique.", Language.FR);
        assertEquals(Language.FR, critical.getTextLanguage());
        assertFalse(critical.canBeInterrupted());
        assertFalse(critical.handle().interruptible());
        assertEquals(MissionCriticalAnnouncementEvent.class, critical.getOriginType());
        assertTrue(critical.isVegaSpeech(), "the same as Elite Intel's own mission-critical callouts");
    }

    private <T> T register(T subscriber) {
        GameEventBus.register(subscriber);
        registered.add(subscriber);
        return subscriber;
    }

    private static final class FakeMouth {
        private VocalisationRequestEvent request;

        @Subscribe
        public void onRequest(VocalisationRequestEvent event) {
            event.handle().claimForPlayback();
            request = event;
        }
    }

    private static final class SpeakingRecorder {
        private final List<Boolean> states = new ArrayList<>();

        @Subscribe
        public void onSpeaking(IsSpeakingEvent event) {
            states.add(event.isSpeaking());
        }
    }
}
