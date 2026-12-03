package elite.intel.integration;

import com.google.common.eventbus.Subscribe;
import elite.intel.ai.mouth.VocalisationHandle;
import elite.intel.ai.mouth.subscribers.events.AiVoxResponseEvent;
import elite.intel.ai.mouth.subscribers.events.MissionCriticalAnnouncementEvent;
import elite.intel.ai.mouth.subscribers.events.TTSInterruptEvent;
import elite.intel.ai.mouth.subscribers.events.VocalisationRequestEvent;
import elite.intel.eventbus.GameEventBus;
import elite.intel.i18n.Language;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import static org.junit.jupiter.api.Assertions.*;

/** FrameShift's announcements as the Mouth receives them. */
class MouthSpeechTest {

    private final MouthSpeech speech = new MouthSpeech();
    private final FakeMouth mouth = new FakeMouth();

    @BeforeEach
    void register() {
        GameEventBus.register(mouth);
    }

    @AfterEach
    void unregister() {
        GameEventBus.unregister(mouth);
        mouth.events.stream()
                .filter(VocalisationRequestEvent.class::isInstance)
                .forEach(e -> ((VocalisationRequestEvent) e).handle().complete());
    }

    @Test
    void anOrdinaryLineIsInterruptibleSystemSpeechInItsLanguage() {
        VocalisationHandle line = speech.speak("Biological signals detected.", Language.DE, false);

        assertEquals(1, mouth.events.size(), "an ordinary line interrupts nothing");
        VocalisationRequestEvent request = (VocalisationRequestEvent) mouth.events.getFirst();
        assertSame(request.handle(), line);
        assertTrue(request.canBeInterrupted());
        assertEquals(AiVoxResponseEvent.class, request.getOriginType());
        assertEquals(Language.DE, request.getTextLanguage());
        assertFalse(line.isDone(), "the claimed line stays open until the Mouth settles it");
    }

    @Test
    void aCriticalLineInterruptsFirstAndCannotItselfBeInterrupted() {
        VocalisationHandle line = speech.speak("Hull critical.", null, true);

        assertEquals(2, mouth.events.size());
        TTSInterruptEvent interrupt = assertInstanceOf(TTSInterruptEvent.class, mouth.events.getFirst());
        assertNull(interrupt.requestId(), "the same global interrupt as the commander's voice");
        VocalisationRequestEvent request = (VocalisationRequestEvent) mouth.events.get(1);
        assertSame(request.handle(), line);
        assertFalse(request.canBeInterrupted());
        assertEquals(MissionCriticalAnnouncementEvent.class, request.getOriginType());
        assertNull(request.getTextLanguage(), "no language stated reads in the commander's");
    }

    @Test
    void cancellingTargetsTheOneLine() {
        VocalisationHandle line = speech.speak("Biological signals detected.", Language.EN, false);
        speech.cancel(line);

        TTSInterruptEvent interrupt = assertInstanceOf(TTSInterruptEvent.class, mouth.events.getLast());
        assertEquals(line.requestId(), interrupt.requestId());
    }

    /** Claims every request, as the active Mouth does, and records the interrupts. */
    private static final class FakeMouth {
        final List<Object> events = new CopyOnWriteArrayList<>();

        @Subscribe
        public void onRequest(VocalisationRequestEvent event) {
            event.handle().claimForPlayback();
            events.add(event);
        }

        @Subscribe
        public void onInterrupt(TTSInterruptEvent event) {
            events.add(event);
        }
    }
}
