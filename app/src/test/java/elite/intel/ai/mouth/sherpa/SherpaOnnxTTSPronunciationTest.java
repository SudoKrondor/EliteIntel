package elite.intel.ai.mouth.sherpa;

import elite.intel.ai.mouth.Pronunciation;
import elite.intel.ai.mouth.PronunciationTrail;
import elite.intel.ai.mouth.subscribers.events.AiVoxResponseEvent;
import elite.intel.ai.mouth.subscribers.events.LocalVoiceAuditionEvent;
import elite.intel.ai.mouth.subscribers.events.RadioTransmissionEvent;
import elite.intel.ai.mouth.subscribers.events.VocalisationRequestEvent;
import elite.intel.db.managers.PronunciationManager;
import elite.intel.i18n.Language;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Which lines the voice hands the commander's pronunciation list (docs/PRONUNCIATION.md, "Where it runs").
 * <p>
 * The trail lives as long as the app, so each test reads only what its own lines added to it.
 */
class SherpaOnnxTTSPronunciationTest {

    private final PronunciationManager pronunciations = PronunciationManager.getInstance();

    @BeforeEach
    void listGray() {
        pronunciations.save(Pronunciation.of(Language.EN, "Gray", "Grey"));
    }

    @AfterEach
    void forgetGray() {
        pronunciations.entries(Language.EN).forEach(pronunciations::delete);
    }

    @Test
    void aLineVegaSpeaksIsRespelled() {
        assertEquals("Landing at Grey.", respelledAsVega("Landing at Gray."));
    }

    @Test
    void aRadioTransmissionIsRespelled() {
        VocalisationRequestEvent transmission = new VocalisationRequestEvent(
                "Gray Station, docking granted.", "F1", RadioTransmissionEvent.class, true, true, "Gray Station");

        assertEquals("Grey Station, docking granted.",
                SherpaOnnxTTS.respelledForVoice(transmission, "Gray Station, docking granted.", Language.EN));
    }

    /**
     * The dialog's Hear beside the word plays it as the voice says it without the list, so the commander can compare.
     */
    @Test
    void anAuditionIsPlayedAsWrittenAndNotCounted() {
        VocalisationRequestEvent audition =
                VocalisationRequestEvent.localVoiceAudition(new LocalVoiceAuditionEvent("Gray", "F1", Language.EN));
        int spokenBefore = spoken();

        assertEquals("Gray", SherpaOnnxTTS.respelledForVoice(audition, "Gray", Language.EN));
        assertEquals(spokenBefore, spoken());
    }

    @Test
    void everyLineTheVoiceRespellsIsNotedForTheSupportBundle() {
        int spokenBefore = spoken();
        int changedBefore = PronunciationTrail.getInstance().snapshot().changed().getOrDefault(Language.EN, 0);

        respelledAsVega("Landing at Gray.");
        respelledAsVega("Landing at Lave.");

        PronunciationTrail.Snapshot trail = PronunciationTrail.getInstance().snapshot();
        assertEquals(spokenBefore + 2, trail.spoken().get(Language.EN));
        assertEquals(changedBefore + 1, trail.changed().get(Language.EN));
        assertEquals("Landing at Grey.", trail.newestFirst().getFirst().respelled());
    }

    private static String respelledAsVega(String text) {
        VocalisationRequestEvent line = new VocalisationRequestEvent(text, AiVoxResponseEvent.class, true);
        return SherpaOnnxTTS.respelledForVoice(line, text, Language.EN);
    }

    private static int spoken() {
        return PronunciationTrail.getInstance().snapshot().spoken().getOrDefault(Language.EN, 0);
    }
}
