package elite.intel.ai.mouth.supertonic;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ChunkSilenceTrimmerTest {

    @Test
    void trimsLongQuietEdgesButKeepsPaddingAndSpeech() {
        int sampleRate = 1000;
        float[] samples = new float[sampleRate];
        for (int i = 200; i < 800; i++) {
            samples[i] = 0.1f;
        }

        float[] trimmed = ChunkSilenceTrimmer.trimEdges(samples, sampleRate, false);

        assertEquals(630, trimmed.length);
        assertEquals(0.0f, trimmed[14]);
        assertEquals(0.1f, trimmed[trimmed.length - 16]);
    }

    @Test
    void leavesTheOnsetOfSpeechAtFullLevel() {
        int sampleRate = 1000;
        float[] samples = new float[sampleRate];
        for (int i = 200; i < 800; i++) {
            samples[i] = 0.1f;
        }

        float[] trimmed = ChunkSilenceTrimmer.trimEdges(samples, sampleRate, false);

        assertEquals(0.1f, trimmed[15], "the first sample of speech must not be faded");
    }

    @Test
    void preservesShortQuietEdges() {
        float[] samples = new float[600];
        for (int i = 50; i < 550; i++) {
            samples[i] = 0.1f;
        }

        assertSame(samples, ChunkSilenceTrimmer.trimEdges(samples, 1000, false));
    }

    @Test
    void preservesFullySilentAudio() {
        float[] samples = new float[1000];

        assertSame(samples, ChunkSilenceTrimmer.trimEdges(samples, 1000, false));
    }

    @Test
    void fadesAContinuationIntoItsSpeech() {
        int sampleRate = 1000;
        float[] samples = new float[sampleRate];
        for (int i = 200; i < 800; i++) {
            samples[i] = 0.1f;
        }

        float[] trimmed = ChunkSilenceTrimmer.trimEdges(samples, sampleRate, true);

        assertEquals(630, trimmed.length);
        assertTrue(trimmed[15] < 0.05f, "the first sample of speech must be faded");
        assertEquals(0.1f, trimmed[45], 1e-6f, "the fade must end 30 ms into the speech");
    }

    @Test
    void fadesAContinuationEvenWhenNoEdgeIsTrimmed() {
        float[] samples = new float[600];
        for (int i = 50; i < 550; i++) {
            samples[i] = 0.1f;
        }

        float[] faded = ChunkSilenceTrimmer.trimEdges(samples, 1000, true);

        assertEquals(600, faded.length);
        assertTrue(faded[50] < 0.05f, "the first sample of speech must be faded");
        assertEquals(0.1f, faded[80], 1e-6f);
        assertEquals(0.1f, samples[50], "the input must be left untouched");
    }
}
