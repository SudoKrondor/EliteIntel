package elite.intel.ai.mouth;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class DeEsserTest {

    private static final int RATE = 24_000;

    @Test
    void speechWhoseTopBandStaysUnderTheThresholdKeepsItsLevelEverywhere() {
        byte[] pcm = pcm(concat(vowel(0.3, 0.3), sibilant(0.15, 0.002, 1), vowel(0.3, 0.3)));
        byte[] original = pcm.clone();

        DeEsser.apply(pcm, RATE);

        // The crossover turns the phase around the split, so compare levels, not samples.
        int all = original.length / 2;
        assertEquals(0, db(rms(pcm, 0, all) / rms(original, 0, all)), 0.1, "the whole keeps its level");
        assertEquals(0, db(highBandRms(pcm, 0, all) / highBandRms(original, 0, all)), 0.5, "and so does the top");
    }

    @Test
    void aLoudSibilantHasItsTopHeldDownAndTheVowelBeforeItKeepsItsLevel() {
        int vowelSamples = (int) (0.3 * RATE);
        int sibilantSamples = (int) (0.15 * RATE);
        byte[] pcm = pcm(concat(vowel(0.3, 0.3), sibilant(0.15, 0.3, 2), vowel(0.3, 0.3)));
        byte[] original = pcm.clone();

        DeEsser.apply(pcm, RATE);

        double reductionDb = db(highBandRms(original, vowelSamples, vowelSamples + sibilantSamples)
                / highBandRms(pcm, vowelSamples, vowelSamples + sibilantSamples));
        assertTrue(reductionDb > 6, "the sibilant's top is turned down, by " + reductionDb + " dB");
        assertEquals(0, db(rms(pcm, 0, vowelSamples) / rms(original, 0, vowelSamples)), 0.1,
                "the vowel before it keeps its level");
    }

    @Test
    void silenceAndTinyPiecesAreLeftAlone() {
        byte[] silence = new byte[RATE];
        DeEsser.apply(silence, RATE);
        assertArrayEquals(new byte[RATE], silence);

        assertDoesNotThrow(() -> DeEsser.apply(new byte[0], RATE));
        assertDoesNotThrow(() -> DeEsser.apply(new byte[]{1, 2, 3}, RATE));
    }

    @Test
    void aRateTooLowForTheTopBandIsRefused() {
        assertThrows(IllegalArgumentException.class, () -> DeEsser.apply(new byte[2], 16_000));
    }

    @Test
    void theGainIsOneUpToTheThresholdThenFallsTowardsALimiter() {
        double k = (DeEsser.RATIO - 1) / 19;
        assertEquals(1, DeEsser.gain(0.01, 0.01), 1e-12);
        assertEquals(1 / (1 + k), DeEsser.gain(0.02, 0.01), 1e-12);
        assertTrue(DeEsser.gain(0.1, 0.01) < DeEsser.gain(0.05, 0.01), "the louder the band, the harder it is held");
    }

    /** Harmonics of 180 Hz up to about 3 kHz: the shape of a vowel, with nothing in the high band to speak of. */
    private static double[] vowel(double seconds, double amplitude) {
        double[] out = new double[(int) (seconds * RATE)];
        for (int i = 0; i < out.length; i++) {
            double sum = 0;
            for (int harmonic = 1; harmonic <= 16; harmonic++) {
                sum += Math.sin(2 * Math.PI * 180 * harmonic * i / RATE) / harmonic;
            }
            out[i] = amplitude * sum / 3.4;
        }
        return faded(out);
    }

    /** White noise pushed up the spectrum by a first difference: most of its energy above 5 kHz, like an "s". */
    private static double[] sibilant(double seconds, double amplitude, long seed) {
        Random random = new Random(seed);
        double[] out = new double[Math.max(1, (int) (seconds * RATE))];
        double previous = 0;
        for (int i = 0; i < out.length; i++) {
            double noise = random.nextGaussian() * 0.5;
            out[i] = amplitude * (noise - previous);
            previous = noise;
        }
        return faded(out);
    }

    /** 5 ms in and out, so a part's edges do not click: a click is high band too. */
    private static double[] faded(double[] part) {
        int fade = Math.min(part.length / 2, RATE / 200);
        for (int i = 0; i < fade; i++) {
            double gain = 0.5 - 0.5 * Math.cos(Math.PI * i / fade);
            part[i] *= gain;
            part[part.length - 1 - i] *= gain;
        }
        return part;
    }

    private static double[] concat(double[]... parts) {
        double[] out = new double[Arrays.stream(parts).mapToInt(part -> part.length).sum()];
        int offset = 0;
        for (double[] part : parts) {
            System.arraycopy(part, 0, out, offset, part.length);
            offset += part.length;
        }
        return out;
    }

    private static byte[] pcm(double[] signal) {
        byte[] pcm = new byte[signal.length * 2];
        for (int i = 0; i < signal.length; i++) {
            int sample = (int) Math.round(Math.max(-1, Math.min(1, signal[i])) * 32767);
            pcm[2 * i] = (byte) sample;
            pcm[2 * i + 1] = (byte) (sample >>> 8);
        }
        return pcm;
    }

    /** The RMS above about 9.5 kHz between two sample indices: two cascaded high-passes, steep enough to leave out
     * the body of the "s", which is not the de-esser's to touch. */
    private static double highBandRms(byte[] pcm, int from, int to) {
        double[] signal = new double[pcm.length / 2];
        for (int i = 0; i < signal.length; i++) signal[i] = sample(pcm, i);
        double[] high = highPass(highPass(signal));
        double energy = 0;
        for (int i = from; i < to; i++) energy += high[i] * high[i];
        return Math.sqrt(energy / (to - from));
    }

    private static double[] highPass(double[] x) {
        double w0 = 2 * Math.PI * 9_500 / RATE, alpha = Math.sin(w0) / (2 * Math.sqrt(0.5)), cos = Math.cos(w0);
        double a0 = 1 + alpha, b0 = (1 + cos) / 2 / a0, b1 = -(1 + cos) / a0, a1 = -2 * cos / a0, a2 = (1 - alpha) / a0;
        double[] y = new double[x.length];
        double x1 = 0, x2 = 0, y1 = 0, y2 = 0;
        for (int i = 0; i < x.length; i++) {
            y[i] = b0 * x[i] + b1 * x1 + b0 * x2 - a1 * y1 - a2 * y2;
            x2 = x1;
            x1 = x[i];
            y2 = y1;
            y1 = y[i];
        }
        return y;
    }

    private static double rms(byte[] pcm, int from, int to) {
        double energy = 0;
        for (int i = from; i < to; i++) energy += sample(pcm, i) * sample(pcm, i);
        return Math.sqrt(energy / (to - from));
    }

    private static double db(double ratio) {
        return 20 * Math.log10(ratio);
    }

    private static double sample(byte[] pcm, int index) {
        return (short) ((pcm[2 * index + 1] << 8) | (pcm[2 * index] & 0xFF)) / 32768.0;
    }
}
