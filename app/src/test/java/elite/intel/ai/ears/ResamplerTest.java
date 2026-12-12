package elite.intel.ai.ears;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

class ResamplerTest {

    @Test
    void aCallThatKeepsASampleBackDoesNotOverrunTheNext() {
        // 44.1 kHz in 4,410-sample reads, as a microphone that only offers 44.1 kHz delivers them: the first read
        // keeps its last sample back, and the second used to write one past the end of its buffer.
        Resampler resampler = new Resampler(44_100, 16_000, 1);
        byte[] read = pcm(tone(4_410 * 3, 44_100));

        assertDoesNotThrow(() -> {
            for (int offset = 0; offset < read.length; offset += 4_410 * 2) {
                resampler.resample(Arrays.copyOfRange(read, offset, offset + 4_410 * 2), 4_410 * 2);
            }
        });
    }

    @Test
    void piecesResampledInTurnMatchTheWholeResampledAtOnce() {
        // The speech engine's case: one resampler per sentence, handed the streamed pieces one after another.
        byte[] whole = pcm(tone(70_413 + 3_001 + 51_207, 44_100));
        int[] pieces = {70_413, 3_001, 51_207};

        short[] atOnce = samples(new Resampler(44_100, 24_000, 1).resample(whole, whole.length));
        Resampler inTurn = new Resampler(44_100, 24_000, 1);
        ByteArrayOutputStream joined = new ByteArrayOutputStream();
        int offset = 0;
        for (int piece : pieces) {
            joined.writeBytes(inTurn.resample(Arrays.copyOfRange(whole, offset, offset + piece * 2), piece * 2));
            offset += piece * 2;
        }
        short[] piecewise = samples(joined.toByteArray());

        assertTrue(Math.abs(atOnce.length - piecewise.length) <= 1,
                "the pieces lose or gain no time: " + atOnce.length + " vs " + piecewise.length);
        int compared = Math.min(atOnce.length, piecewise.length);
        for (int i = 0; i < compared; i++) {
            // Within one step: the split recomputes the position from its fraction, so a rounding may land a hair apart.
            assertTrue(Math.abs(atOnce[i] - piecewise[i]) <= 1, "sample " + i + ": " + atOnce[i] + " vs " + piecewise[i]);
        }
    }

    private static double[] tone(int samples, int rate) {
        double[] out = new double[samples];
        for (int i = 0; i < samples; i++) {
            out[i] = 0.5 * Math.sin(2 * Math.PI * 440 * i / rate) + 0.2 * Math.sin(2 * Math.PI * 3_100 * i / rate);
        }
        return out;
    }

    private static byte[] pcm(double[] signal) {
        byte[] pcm = new byte[signal.length * 2];
        for (int i = 0; i < signal.length; i++) {
            int sample = (int) Math.round(signal[i] * 32767);
            pcm[2 * i] = (byte) sample;
            pcm[2 * i + 1] = (byte) (sample >>> 8);
        }
        return pcm;
    }

    private static short[] samples(byte[] pcm) {
        short[] out = new short[pcm.length / 2];
        for (int i = 0; i < out.length; i++) {
            out[i] = (short) ((pcm[2 * i + 1] << 8) | (pcm[2 * i] & 0xFF));
        }
        return out;
    }
}
