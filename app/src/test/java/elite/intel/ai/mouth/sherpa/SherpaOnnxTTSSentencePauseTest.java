package elite.intel.ai.mouth.sherpa;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * The pause between two sentences, in one reply or across two: the next one waits out what is left of it.
 */
class SherpaOnnxTTSSentencePauseTest {

    @Test
    void aSentenceReadyAtOnceWaitsTheWholePause() {
        assertEquals(SherpaOnnxTTS.SENTENCE_PAUSE_MILLIS, SherpaOnnxTTS.leadInMillis(0));
    }

    @Test
    void aSentenceRenderedLateWaitsOnlyWhatIsLeft() {
        assertEquals(SherpaOnnxTTS.SENTENCE_PAUSE_MILLIS - 150, SherpaOnnxTTS.leadInMillis(150));
    }

    @Test
    void aSentenceAfterAQuietStartsWithTheLineStartOnly() {
        assertEquals(30, SherpaOnnxTTS.leadInMillis(SherpaOnnxTTS.SENTENCE_PAUSE_MILLIS));
        assertEquals(30, SherpaOnnxTTS.leadInMillis(Long.MAX_VALUE));
    }
}
