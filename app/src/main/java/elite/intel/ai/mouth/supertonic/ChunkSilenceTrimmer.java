package elite.intel.ai.mouth.supertonic;

import java.util.Arrays;

/**
 * Cuts the long near-silence off both ends of one piece of Supertonic audio, as sherpa streams it.
 * <p>
 * WHY: sherpa renders a long sentence in pieces, and each piece comes with the model's own lead-in and tail of
 * near-silence. Played back to back they would put a dead gap mid-sentence, and the tail of a sentence's last
 * piece adds to the pipeline's own gap between sentences. A short edge pad is kept, so the piece still starts and
 * ends in silence: that is what lets the pipeline restart its filters there without a click.
 */
final class ChunkSilenceTrimmer {

    /** The unit the edges are judged in. */
    private static final int FRAME_MILLIS = 10;
    /** A quiet edge shorter than this is a natural pause and is left alone. */
    private static final int MIN_SILENCE_MILLIS = 100;
    /** What is kept of a trimmed edge, so the piece starts and ends in silence. */
    private static final int PRESERVED_SILENCE_MILLIS = 15;
    /** The fade at a trimmed end, inside the kept pad, so the cut is not heard as a click. */
    private static final int FADE_OUT_MILLIS = 5;
    // A frame is silent only below both: about -46 dBFS RMS and -36 dBFS peak, tuned by ear on Supertonic.
    private static final float RMS_THRESHOLD = 0.005f;
    private static final float PEAK_THRESHOLD = 0.015f;

    private ChunkSilenceTrimmer() {
    }

    static float[] trimEdges(float[] samples, int sampleRate) {
        if (sampleRate <= 0) {
            throw new IllegalArgumentException("Sample rate must be positive");
        }
        int frameSize = Math.max(1, sampleRate * FRAME_MILLIS / 1000);
        int frameCount = samples.length / frameSize;
        if (frameCount < MIN_SILENCE_MILLIS / FRAME_MILLIS) {
            return samples;
        }

        int firstActiveFrame = 0;
        while (firstActiveFrame < frameCount && isSilentFrame(samples, firstActiveFrame * frameSize, frameSize)) {
            firstActiveFrame++;
        }
        if (firstActiveFrame == frameCount) {
            return samples;
        }

        int lastActiveFrame = frameCount - 1;
        while (lastActiveFrame > firstActiveFrame
                && isSilentFrame(samples, lastActiveFrame * frameSize, frameSize)) {
            lastActiveFrame--;
        }

        int leadingSilence = firstActiveFrame * frameSize;
        int trailingSilence = samples.length - (lastActiveFrame + 1) * frameSize;
        int minimumSilenceSamples = sampleRate * MIN_SILENCE_MILLIS / 1000;
        int preservedSilenceSamples = sampleRate * PRESERVED_SILENCE_MILLIS / 1000;
        int start = leadingSilence >= minimumSilenceSamples
                ? Math.max(0, leadingSilence - preservedSilenceSamples)
                : 0;
        int end = trailingSilence >= minimumSilenceSamples
                ? Math.min(samples.length, (lastActiveFrame + 1) * frameSize + preservedSilenceSamples)
                : samples.length;
        if (start == 0 && end == samples.length || end <= start) {
            return samples;
        }

        float[] trimmed = Arrays.copyOfRange(samples, start, end);
        if (start > 0) {
            // WHY over the kept pad only: a fade that reaches into the speech softens its first consonant.
            fadeIn(trimmed, leadingSilence - start);
        }
        if (end < samples.length) {
            int fadeOutSamples = Math.min(trimmed.length, sampleRate * FADE_OUT_MILLIS / 1000);
            fadeOut(trimmed, fadeOutSamples);
        }
        return trimmed;
    }

    private static boolean isSilentFrame(float[] samples, int offset, int frameSize) {
        double energy = 0;
        float peak = 0;
        for (int i = offset; i < offset + frameSize; i++) {
            float magnitude = Math.abs(samples[i]);
            energy += magnitude * magnitude;
            peak = Math.max(peak, magnitude);
        }
        double rms = Math.sqrt(energy / frameSize);
        return rms <= RMS_THRESHOLD && peak <= PEAK_THRESHOLD;
    }

    private static void fadeIn(float[] samples, int fadeSamples) {
        for (int i = 0; i < fadeSamples; i++) {
            double progress = (i + 1.0) / fadeSamples;
            samples[i] *= (float) ((1 - Math.cos(Math.PI * progress)) / 2);
        }
    }

    private static void fadeOut(float[] samples, int fadeSamples) {
        int start = samples.length - fadeSamples;
        for (int i = 0; i < fadeSamples; i++) {
            samples[start + i] *= (fadeSamples - 1 - i) / (float) fadeSamples;
        }
    }
}
