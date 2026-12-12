package elite.intel.ai.mouth;

/**
 * Holds down a voice's top band, where Supertonic puts a buzzing resonance on its "s" sounds, on mono PCM-16 LE.
 * <p>
 * Every voice of the cast carries a narrow peak somewhere from 7.9 to 8.4 kHz on its sibilants, 6 to 14 dB over the
 * spectrum around it (Alice's at about 8.2 kHz): a "z"-like buzz riding on the "s", sharper than a human voice. It
 * is the model's own, there before the pipeline resamples. The settings are the ones that tamed it by ear in REAPER's
 * stock de-esser (Liteon's, high-pass mode) on Supertonic output at the level this sees: a split at 8 kHz, a
 * threshold of {@link #THRESHOLD_DBFS}, and a reduction that turns into a limiter as the band rises. On Alice that
 * comes to about 6 dB on average while she speaks, 9 dB at the peaks.
 * <p>
 * The split is the plugin's: a Linkwitz-Riley crossover (second order, a low-pass and an inverted high-pass sharing
 * one denominator), and the output is the low band plus the high band at its gain. Below the split nothing is turned
 * down, so the body of the "s" and the voice keep their level, only the top is held. At full gain the two bands sum
 * to the input's level at every frequency, only its phase turned around the split, which is not heard.
 * <p>
 * WHY not the input minus the reduced part of a high-pass, which would leave an idle de-esser bit for bit: the
 * remainder of a second-order high-pass is not a low-pass. It passes 10 kHz at full level, so even fully reduced the
 * top would come down by little more than 5 dB.
 * <p>
 * WHY an absolute threshold: it runs before the volume, the radio effects and the boost, on the model's output at the
 * level the setting was tuned on, so the commander's sliders do not move it. Each call starts fresh, like
 * {@link VoiceEqualizer}: the streamed pieces it runs on are cut where the voice is near silent.
 */
public final class DeEsser {

    /** Where the high band starts: just under the resonance, which sits from 7.9 to 8.4 kHz across the cast. */
    static final double SPLIT_HZ = 8_000;
    /** The band's peak level over which it is held down. Low enough to act through nearly all of the speech. */
    static final double THRESHOLD_DBFS = -37.5;
    /**
     * How hard, as Liteon's ratio slider (1 to 20, the commander's setting 12): the band is divided by
     * {@code 1 + k * (level / threshold - 1)}, with {@code k} running from 0 at 1 to 1 at 20, where it becomes a
     * limiter.
     */
    static final double RATIO = 12;
    /** How quickly the band comes back after an "s": the setting's release, as the plugin actually runs it. */
    static final double RELEASE_MS = 70;

    private DeEsser() {
    }

    /**
     * @param pcm        mono PCM-16 LE, changed in place
     * @param sampleRate its rate; must leave {@link #SPLIT_HZ} below Nyquist
     */
    public static void apply(byte[] pcm, int sampleRate) {
        if (sampleRate <= 2 * SPLIT_HZ) {
            throw new IllegalArgumentException("Sample rate " + sampleRate + " is too low to de-ess at " + SPLIT_HZ + " Hz");
        }
        int samples = pcm.length / 2;
        double threshold = Math.pow(10, THRESHOLD_DBFS / 20);
        double release = Math.exp(-1.0 / (sampleRate * RELEASE_MS / 1000));

        // Linkwitz-Riley, second order: two first-order Butterworth sections, prewarped bilinear transform.
        double wc = 2 * Math.PI * SPLIT_HZ;
        double k = wc / Math.tan(Math.PI * SPLIT_HZ / sampleRate);
        double norm = (k + wc) * (k + wc);
        double lowA0 = wc * wc / norm, lowA1 = 2 * wc * wc / norm;
        double highA0 = k * k / norm, highA1 = -2 * k * k / norm;
        double b1 = (2 * wc * wc - 2 * k * k) / norm;
        double b2 = (k * k + wc * wc - 2 * wc * k) / norm;
        double low1 = 0, low2 = 0, high1 = 0, high2 = 0;

        double envelope = 0;
        for (int i = 0; i < samples; i++) {
            double x = (short) ((pcm[2 * i + 1] << 8) | (pcm[2 * i] & 0xFF)) / 32768.0;
            // Transposed direct form II, as the plugin runs it.
            double low = lowA0 * x + low1;
            low1 = lowA1 * x - b1 * low + low2;
            low2 = lowA0 * x - b2 * low;
            double highPassed = highA0 * x + high1;
            high1 = highA1 * x - b1 * highPassed + high2;
            high2 = highA0 * x - b2 * highPassed;
            // WHY inverted: a second-order Linkwitz-Riley pair sums flat only with one band's sign turned over.
            double high = -highPassed;

            // Peak follower: up at once, so the first cycle of an "s" is already caught, down at the release.
            double level = Math.abs(high);
            envelope = level > envelope ? level : level + release * (envelope - level);

            long sample = Math.round((low + high * gain(envelope, threshold)) * 32768.0);
            if (sample > Short.MAX_VALUE) sample = Short.MAX_VALUE;
            else if (sample < Short.MIN_VALUE) sample = Short.MIN_VALUE;
            pcm[2 * i] = (byte) sample;
            pcm[2 * i + 1] = (byte) (sample >>> 8);
        }
    }

    /**
     * The high band's gain at a band level: 1 up to the threshold, then 1 / (1 + k * (level / threshold - 1)).
     */
    static double gain(double bandLevel, double threshold) {
        if (bandLevel <= threshold) return 1;
        double k = (RATIO - 1) / 19;
        return 1 / (1 + k * (bandLevel / threshold - 1));
    }
}
