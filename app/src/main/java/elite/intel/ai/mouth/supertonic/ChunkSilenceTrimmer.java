package elite.intel.ai.mouth.supertonic;

import java.util.Arrays;

final class ChunkSilenceTrimmer {

    private static final int FRAME_MILLIS = 10;
    private static final int MIN_SILENCE_MILLIS = 100;
    private static final int PRESERVED_SILENCE_MILLIS = 15;
    private static final int FADE_IN_MILLIS = 30;
    private static final int FADE_OUT_MILLIS = 5;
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
            int fadeInOffset = leadingSilence - start;
            int fadeInSamples = Math.min(
                    trimmed.length - fadeInOffset, sampleRate * FADE_IN_MILLIS / 1000);
            fadeIn(trimmed, fadeInOffset, fadeInSamples);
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

    private static void fadeIn(float[] samples, int offset, int fadeSamples) {
        for (int i = 0; i < fadeSamples; i++) {
            double progress = (i + 1.0) / fadeSamples;
            float gain = (float) ((1 - Math.cos(Math.PI * progress)) / 2);
            samples[offset + i] *= gain;
        }
    }

    private static void fadeOut(float[] samples, int fadeSamples) {
        int start = samples.length - fadeSamples;
        for (int i = 0; i < fadeSamples; i++) {
            samples[start + i] *= (fadeSamples - 1 - i) / (float) fadeSamples;
        }
    }
}
