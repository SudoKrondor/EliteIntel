package elite.intel.ai.mouth.supertonic;

import java.util.Arrays;

/**
 * Joins the pieces sherpa renders one long sentence in, so the seam between two pieces is a short pause and not a
 * dead gap. One instance per sentence, fed the pieces in the order sherpa streams them.
 * <p>
 * WHY: sherpa cuts a sentence longer than {@code SupertonicTTS.MAX_CHUNK_LENGTH} at the last space before the limit -
 * mid-phrase, not at a comma - and renders each piece as a whole utterance, with the model's own silence before and
 * after it. Played back to back, the end of one piece and the start of the next made a gap of 0.8 to 1.2 s, where
 * the sentence's comma pauses are 0.15 to 0.4 s: Italian testers heard a pause "where there should not be"
 * (2026-12-14, voice F2 at pace 1.2, the same three places on every seed).
 * <p>
 * Only those seams are shortened. The silence the sentence starts and ends with is the model's and is played as it
 * made it, and so is the speech inside a piece: the start of the first word lives there
 * ({@code SupertonicTTS.LEAD_IN}). Each chunk handed back ends inside silence, faded to nothing over
 * {@link #FADE_MILLIS}, and the chunk after it fades in from nothing: the voice's EQ and the time stretch run on each
 * chunk alone, and a cut in silence cannot be heard. The rest of a piece's trailing silence is held until the next
 * piece shows whether it was a seam; {@link #finish()} hands it over whole at the end of the sentence.
 */
final class PieceSeams {

    /**
     * The longest a seam is left, as rendered (the time stretch shortens it further). WHY 120 ms: the seam falls
     * between two words of one phrase, so it should sound like the gap between words, not a breath.
     */
    static final int SEAM_MILLIS = 120;
    /** The unit silence is judged in. */
    private static final int FRAME_MILLIS = 10;
    /** The fade at each chunk's end and start, inside silence. */
    static final int FADE_MILLIS = 5;
    // A frame is silent only below both: about -46 dBFS RMS and -36 dBFS peak, tuned by ear on Supertonic.
    private static final float RMS_THRESHOLD = 0.005f;
    private static final float PEAK_THRESHOLD = 0.015f;
    private static final float[] NOTHING = new float[0];

    private final int frameSize;
    private final int seamSamples;
    private final int fadeSamples;
    private boolean spoke;
    /** How much of the last piece's trailing silence was already handed back, ending its chunk. */
    private int keptTail;
    /** The rest of the last piece's trailing silence, not handed back yet. */
    private float[] heldTail = NOTHING;

    PieceSeams(int sampleRate) {
        if (sampleRate <= 0) throw new IllegalArgumentException("Sample rate must be positive");
        this.frameSize = Math.max(1, sampleRate * FRAME_MILLIS / 1000);
        this.seamSamples = sampleRate * SEAM_MILLIS / 1000;
        this.fadeSamples = Math.max(1, sampleRate * FADE_MILLIS / 1000);
    }

    /**
     * @param piece one piece as sherpa streamed it, left untouched
     * @return the audio to play now, possibly empty: the seam before this piece, shortened when it is too long, then
     * the piece up to a little into its trailing silence
     */
    float[] next(float[] piece) {
        int lead = quietRun(piece, true);
        if (lead == piece.length) {
            if (!spoke) return piece;
            heldTail = concat(heldTail, piece);
            return NOTHING;
        }
        // WHY the max: the two runs are judged on frame grids aligned to opposite ends, so they could overlap.
        int speechEnd = Math.max(lead, piece.length - quietRun(piece, false));
        float[] before;
        if (!spoke) {
            before = Arrays.copyOfRange(piece, 0, lead);
        } else if (keptTail + heldTail.length + lead <= seamSamples) {
            before = fadeIn(concat(heldTail, Arrays.copyOfRange(piece, 0, lead)));
        } else {
            int keepLead = Math.min(lead, Math.max(0, seamSamples - keptTail));
            before = fadeIn(Arrays.copyOfRange(piece, lead - keepLead, lead));
        }
        spoke = true;
        int tail = piece.length - speechEnd;
        keptTail = Math.min(tail, seamSamples / 2);
        heldTail = Arrays.copyOfRange(piece, speechEnd + keptTail, piece.length);
        return concat(before, fadeOut(Arrays.copyOfRange(piece, lead, speechEnd + keptTail), keptTail));
    }

    /** The rest of the sentence's closing silence, as the model made it; empty when there is none. */
    float[] finish() {
        float[] tail = fadeIn(heldTail);
        heldTail = NOTHING;
        keptTail = 0;
        spoke = false;
        return tail;
    }

    /** Fades the last {@code silent} samples' end to nothing; they are silence, so nothing heard is touched. */
    private float[] fadeOut(float[] samples, int silent) {
        int fade = Math.min(fadeSamples, silent);
        for (int i = 0; i < fade; i++) {
            samples[samples.length - 1 - i] *= i / (float) fade;
        }
        return samples;
    }

    /** Fades in from nothing; only ever called on silence. */
    private float[] fadeIn(float[] samples) {
        int fade = Math.min(fadeSamples, samples.length);
        for (int i = 0; i < fade; i++) {
            samples[i] *= i / (float) fade;
        }
        return samples;
    }

    /** How many samples of silence, in whole frames, the piece starts ({@code fromStart}) or ends with. */
    private int quietRun(float[] samples, boolean fromStart) {
        int frames = samples.length / frameSize;
        int quiet = 0;
        while (quiet < frames) {
            int start = fromStart ? quiet * frameSize : samples.length - (quiet + 1) * frameSize;
            if (!isSilent(samples, start)) break;
            quiet++;
        }
        if (quiet == frames) return samples.length;
        return quiet * frameSize;
    }

    private boolean isSilent(float[] samples, int start) {
        double energy = 0;
        float peak = 0;
        for (int i = start; i < start + frameSize; i++) {
            float value = Math.abs(samples[i]);
            energy += value * value;
            peak = Math.max(peak, value);
        }
        return Math.sqrt(energy / frameSize) < RMS_THRESHOLD && peak < PEAK_THRESHOLD;
    }

    private static float[] concat(float[] first, float[] second) {
        float[] joined = Arrays.copyOf(first, first.length + second.length);
        System.arraycopy(second, 0, joined, first.length, second.length);
        return joined;
    }
}
