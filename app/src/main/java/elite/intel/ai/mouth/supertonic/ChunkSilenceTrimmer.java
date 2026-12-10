package elite.intel.ai.mouth.supertonic;

import java.util.Arrays;

/**
 * Cuts the long near-silence off both ends of one piece of Supertonic audio, as sherpa streams it.
 * <p>
 * WHY: sherpa renders a long sentence in pieces, and each piece comes with the model's own lead-in and tail of
 * near-silence. Played back to back they would put a dead gap mid-sentence, and the tail of a sentence's last
 * piece adds to the pipeline's own gap between sentences. A short edge pad is kept, so the piece still starts and
 * ends in silence: that is what lets the pipeline restart its filters there without a click.
 * <p>
 * A piece after the first is faded in through the start of its speech as well. WHY: sherpa cuts a long sentence
 * where its length runs out, often mid-phrase, and the model starts the next piece without the context before it,
 * so its first sound comes out too high (heard in Italian). The first piece of a sentence starts at a
 * real beginning and keeps its first consonant whole.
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
    /** How far into the speech a piece after the first is faded in. */
    private static final int CONTINUATION_FADE_IN_MILLIS = 30;
    // A frame is silent only below both: about -46 dBFS RMS and -36 dBFS peak, tuned by ear on Supertonic.
    private static final float RMS_THRESHOLD = 0.005f;
    private static final float PEAK_THRESHOLD = 0.015f;

    private ChunkSilenceTrimmer() {
    }

    /**
     * @param continuation true for every piece of a sentence after the first, which is faded into its speech
     */
    static float[] trimEdges(float[] samples, int sampleRate, boolean continuation) {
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
        boolean trimsAnEdge = start > 0 || end < samples.length;
        if (!trimsAnEdge && !continuation || end <= start) {
            return samples;
        }

        float[] trimmed = Arrays.copyOfRange(samples, start, end);
        int speechOnset = leadingSilence - start;
        // WHY over the kept pad only on a first piece: a fade that reaches into the speech softens its first
        // consonant. A continuation is faded into its speech on purpose, see the class doc.
        // A continuation's fade starts at most one kept pad before its speech, however long its quiet lead-in.
        int fadeInStart = continuation ? Math.max(0, speechOnset - preservedSilenceSamples) : 0;
        int fadeInEnd = continuation
                ? speechOnset + sampleRate * CONTINUATION_FADE_IN_MILLIS / 1000
                : start > 0 ? speechOnset : 0;
        fadeIn(trimmed, fadeInStart, Math.min(trimmed.length, fadeInEnd) - fadeInStart);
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

    private static void fadeIn(float[] samples, int offset, int fadeSamples) {
        for (int i = 0; i < fadeSamples; i++) {
            double progress = (i + 1.0) / fadeSamples;
            samples[offset + i] *= (float) ((1 - Math.cos(Math.PI * progress)) / 2);
        }
    }

    private static void fadeOut(float[] samples, int fadeSamples) {
        int start = samples.length - fadeSamples;
        for (int i = 0; i < fadeSamples; i++) {
            samples[start + i] *= (fadeSamples - 1 - i) / (float) fadeSamples;
        }
    }
}
