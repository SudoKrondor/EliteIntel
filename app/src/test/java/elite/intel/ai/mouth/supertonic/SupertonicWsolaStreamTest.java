package elite.intel.ai.mouth.supertonic;

import org.junit.jupiter.api.Test;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.jupiter.api.Assertions.assertTrue;

class SupertonicWsolaStreamTest {

    @Test
    void emitsFasterAndSlowerChunksBeforeTheInputStreamIsFinished() throws Exception {
        assertTempo(0.9f);
        assertTempo(1.2f);
    }

    private static void assertTempo(float tempo) throws Exception {
        int sampleRate = 44_100;
        float[] input = new float[sampleRate];
        for (int i = 0; i < input.length; i++) {
            input[i] = (float) (0.3 * Math.sin(2 * Math.PI * 180 * i / sampleRate));
        }

        CountDownLatch firstChunk = new CountDownLatch(1);
        AtomicLong outputSamples = new AtomicLong();
        try (SupertonicWsolaStream stream = new SupertonicWsolaStream(
                tempo, sampleRate, chunk -> {
                    outputSamples.addAndGet(chunk.length);
                    firstChunk.countDown();
                })) {
            stream.write(input);
            assertTrue(firstChunk.await(5, TimeUnit.SECONDS),
                    "WSOLA should emit audio before its input stream is closed");
        }

        long expectedSamples = Math.round(input.length / tempo);
        long toleranceSamples = sampleRate / 4L;
        assertTrue(outputSamples.get() >= expectedSamples - toleranceSamples,
                "WSOLA output is shorter than the requested tempo: " + outputSamples.get());
        assertTrue(outputSamples.get() <= expectedSamples + toleranceSamples,
                "WSOLA output is longer than the requested tempo: " + outputSamples.get());
    }
}
