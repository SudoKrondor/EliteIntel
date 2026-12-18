package elite.intel.ai.mouth;

import elite.intel.ai.mouth.subscribers.events.AiVoxResponseEvent;
import elite.intel.crew.Crew;
import elite.intel.ai.mouth.subscribers.events.VocalisationRequestEvent;
import elite.intel.gameapi.gamestate.dtos.GameEvents;
import elite.intel.session.Status;
import elite.intel.session.SystemSession;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.concurrent.CompletableFuture;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Which speech gets the optional treatment ({@link TransmissionAudio#forRequest}): radio traffic when that switch
 * is on, VEGA only on foot or in an SRV, and never anything else.
 */
class TransmissionAudioOptionsTest {

    private static final TransmissionAudio.Options ALL = new TransmissionAudio.Options(true, true);

    private final SystemSession settings = SystemSession.getInstance();
    private final Status status = Status.getInstance();
    private GameEvents.StatusEvent originalStatus;

    private final VocalisationRequestEvent radio = new VocalisationRequestEvent(
            "radio", null, AiVoxResponseEvent.class, true, true, null);
    private final VocalisationRequestEvent ordinary = new VocalisationRequestEvent(
            "ordinary", AiVoxResponseEvent.class, true);
    private final VocalisationRequestEvent vega = VocalisationRequestEvent.trackedVega(
            "vega", "vega", Crew.Voice.VEGA, AiVoxResponseEvent.class, true, new CompletableFuture<>());
    private final VocalisationRequestEvent critical = VocalisationRequestEvent.missionCriticalIn("touchdown", Crew.Voice.VEGA);
    private final VocalisationRequestEvent callout = VocalisationRequestEvent.narration("welcome back", Crew.Voice.VEGA);
    private final VocalisationRequestEvent frameShift = VocalisationRequestEvent.systemSpeech("Materials restocked.", null);
    private final VocalisationRequestEvent frameShiftCritical = VocalisationRequestEvent.missionCritical("Hull critical.", null);

    @BeforeEach
    void everyEffectOn() {
        originalStatus = status.getStatus();
        settings.setTransmissionTones(true);
        settings.setEnhancedRadioEffect(true);
        settings.setEffectsOnRadio(true);
        settings.setEffectsOnVegaAway(true);
    }

    @AfterEach
    void restore() {
        status.setStatus(originalStatus);
        settings.setTransmissionTones(false);
        settings.setEnhancedRadioEffect(false);
        settings.setEffectsOnRadio(false);
        settings.setEffectsOnVegaAway(false);
    }

    @Test
    void aboardShipOnlyRadioTrafficIsTreated() {
        status.setStatus(new GameEvents.StatusEvent());

        assertEquals(ALL, TransmissionAudio.forRequest(radio));
        assertEquals(TransmissionAudio.Options.NONE, TransmissionAudio.forRequest(ordinary));
        assertEquals(TransmissionAudio.Options.NONE, TransmissionAudio.forRequest(vega));
    }

    @Test
    void vegaIsTreatedOnFootAndInAnSrv() {
        GameEvents.StatusEvent onFoot = new GameEvents.StatusEvent();
        onFoot.setFlags2(1L);
        status.setStatus(onFoot);
        assertEquals(ALL, TransmissionAudio.forRequest(vega));
        assertEquals(TransmissionAudio.Options.NONE, TransmissionAudio.forRequest(ordinary));

        GameEvents.StatusEvent inSrv = new GameEvents.StatusEvent();
        inSrv.setFlags(1L << 26);
        status.setStatus(inSrv);
        assertEquals(ALL, TransmissionAudio.forRequest(vega));
    }

    /**
     * The Nomad reports as an SRV, and its "touchdown" is a mission-critical callout in VEGA's voice.
     */
    @Test
    void missionCriticalCalloutsAreVegaSpeechAwayFromTheShip() {
        status.setStatus(new GameEvents.StatusEvent());
        assertEquals(TransmissionAudio.Options.NONE, TransmissionAudio.forRequest(critical));

        GameEvents.StatusEvent inSrv = new GameEvents.StatusEvent();
        inSrv.setFlags(1L << 26);
        status.setStatus(inSrv);
        assertEquals(ALL, TransmissionAudio.forRequest(critical));

        settings.setEffectsOnVegaAway(false);
        assertEquals(TransmissionAudio.Options.NONE, TransmissionAudio.forRequest(critical));
    }

    /** An ordinary game-event callout ({@code EventNarrator.say}) is VEGA's voice like a critical one. */
    @Test
    void gameEventCalloutsAreVegaSpeechAwayFromTheShip() {
        status.setStatus(new GameEvents.StatusEvent());
        assertEquals(TransmissionAudio.Options.NONE, TransmissionAudio.forRequest(callout));

        GameEvents.StatusEvent onFoot = new GameEvents.StatusEvent();
        onFoot.setFlags2(1L);
        status.setStatus(onFoot);
        assertEquals(ALL, TransmissionAudio.forRequest(callout));

        GameEvents.StatusEvent inSrv = new GameEvents.StatusEvent();
        inSrv.setFlags(1L << 26);
        status.setStatus(inSrv);
        assertEquals(ALL, TransmissionAudio.forRequest(callout));
    }

    /** A FrameShift Command announcement is said in the ship's voice, so it is heard the way VEGA is. */
    @Test
    void frameShiftAnnouncementsAreTreatedLikeVegaAwayFromTheShip() {
        status.setStatus(new GameEvents.StatusEvent());
        assertEquals(TransmissionAudio.Options.NONE, TransmissionAudio.forRequest(frameShift));
        assertEquals(TransmissionAudio.Options.NONE, TransmissionAudio.forRequest(frameShiftCritical));

        GameEvents.StatusEvent onFoot = new GameEvents.StatusEvent();
        onFoot.setFlags2(1L);
        status.setStatus(onFoot);
        assertEquals(ALL, TransmissionAudio.forRequest(frameShift));
        assertEquals(ALL, TransmissionAudio.forRequest(frameShiftCritical));

        GameEvents.StatusEvent inSrv = new GameEvents.StatusEvent();
        inSrv.setFlags(1L << 26);
        status.setStatus(inSrv);
        assertEquals(ALL, TransmissionAudio.forRequest(frameShift));

        settings.setEffectsOnVegaAway(false);
        assertEquals(TransmissionAudio.Options.NONE, TransmissionAudio.forRequest(frameShift));
    }

    @Test
    void theRadioSwitchOffLeavesRadioTrafficUntreated() {
        settings.setEffectsOnRadio(false);

        assertEquals(TransmissionAudio.Options.NONE, TransmissionAudio.forRequest(radio));
    }
}
