package elite.intel.ai.mouth.supertonic;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

class ChunkSilenceTrimmerTest {

    @Test
    void trimsLongQuietEdgesButKeepsPaddingAndSpeech() {
        int sampleRate = 1000;
        float[] samples = new float[sampleRate];
        for (int i = 200; i < 800; i++) {
            samples[i] = 0.1f;
        }

        float[] trimmed = ChunkSilenceTrimmer.trimEdges(samples, sampleRate);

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

        float[] trimmed = ChunkSilenceTrimmer.trimEdges(samples, sampleRate);

        assertEquals(0.1f, trimmed[15], "the first sample of speech must not be faded");
    }

    @Test
    void preservesShortQuietEdges() {
        float[] samples = new float[600];
        for (int i = 50; i < 550; i++) {
            samples[i] = 0.1f;
        }

        assertSame(samples, ChunkSilenceTrimmer.trimEdges(samples, 1000));
    }

    @Test
    void preservesFullySilentAudio() {
        float[] samples = new float[1000];

        assertSame(samples, ChunkSilenceTrimmer.trimEdges(samples, 1000));
    }
}
