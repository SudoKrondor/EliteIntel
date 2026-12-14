package elite.intel.ai.mouth.supertonic;

import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The seams between the pieces sherpa renders one long sentence in are shortened to a word gap; the sentence's own
 * start and end, and every sound, are left as the model made them.
 */
class PieceSeamsTest {

    private static final int RATE = 44_100;
    private static final int SEAM = RATE * PieceSeams.SEAM_MILLIS / 1000;

    @Test
    void aSentenceInOnePieceIsPlayedWhole() {
        float[] piece = piece(450, 1000, 500);
        PieceSeams seams = new PieceSeams(RATE);

        float[] played = concat(seams.next(piece), seams.finish());

        assertEquals(piece.length, played.length);
        assertArrayEquals(Arrays.copyOfRange(piece, 0, millis(1450)), Arrays.copyOfRange(played, 0, millis(1450)));
    }

    @Test
    void aLongSeamBetweenTwoPiecesShrinksToAWordGap() {
        PieceSeams seams = new PieceSeams(RATE);

        float[] played = concat(seams.next(piece(450, 1000, 500)), seams.next(piece(450, 800, 500)), seams.finish());

        assertEquals(millis(450), leadingSilence(played));
        assertEquals(millis(450 + 1000) + SEAM + millis(800 + 500), played.length);
        assertEquals(SEAM, longestSilenceAfter(played, millis(450)));
    }

    @Test
    void aSeamAlreadyShortIsLeftAsMade() {
        PieceSeams seams = new PieceSeams(RATE);

        float[] played = concat(seams.next(piece(450, 1000, 30)), seams.next(piece(40, 800, 500)), seams.finish());

        assertEquals(millis(450 + 1000 + 30 + 40 + 800 + 500), played.length);
    }

    @Test
    void theSentencesClosingSilenceIsKeptWhole() {
        PieceSeams seams = new PieceSeams(RATE);

        float[] played = concat(seams.next(piece(450, 1000, 500)), seams.next(piece(450, 800, 540)), seams.finish());

        assertEquals(millis(540), played.length - lastSound(played) - 1, millis(1));
    }

    @Test
    void everySoundSurvives() {
        PieceSeams seams = new PieceSeams(RATE);
        float[] first = piece(450, 1000, 500);
        float[] second = piece(450, 800, 500);

        float[] played = concat(seams.next(first), seams.next(second), seams.finish());

        assertArrayEquals(Arrays.copyOfRange(first, millis(450), millis(1450)),
                Arrays.copyOfRange(played, millis(450), millis(1450)));
        int secondSpeech = millis(1450) + SEAM;
        assertArrayEquals(Arrays.copyOfRange(second, millis(450), millis(1250)),
                Arrays.copyOfRange(played, secondSpeech, secondSpeech + millis(800)));
    }

    @Test
    void aSilentPieceMidSentenceIsPartOfTheSeam() {
        PieceSeams seams = new PieceSeams(RATE);

        float[] played = concat(seams.next(piece(450, 1000, 500)), seams.next(new float[millis(300)]),
                seams.next(piece(450, 800, 500)), seams.finish());

        assertEquals(millis(450 + 1000) + SEAM + millis(800 + 500), played.length);
    }

    @Test
    void eachChunkEndsAndStartsInSilence() {
        PieceSeams seams = new PieceSeams(RATE);

        float[] first = seams.next(piece(450, 1000, 500));
        float[] second = seams.next(piece(450, 800, 500));

        assertEquals(0f, first[first.length - 1]);
        assertEquals(0f, second[0]);
        assertTrue(Math.abs(second[second.length / 2]) > 0, "the speech is still there");
    }

    // -- helpers ---------------------------------------------------------------

    /** Silence, a steady tone standing in for speech, then silence. */
    private static float[] piece(int leadMillis, int speechMillis, int tailMillis) {
        float[] samples = new float[millis(leadMillis + speechMillis + tailMillis)];
        int start = millis(leadMillis);
        for (int i = 0; i < millis(speechMillis); i++) {
            samples[start + i] = 0.5f + 0.2f * (float) Math.sin(2 * Math.PI * 220 * i / RATE);
        }
        return samples;
    }

    private static int millis(int millis) {
        return RATE * millis / 1000;
    }

    private static int leadingSilence(float[] samples) {
        int i = 0;
        while (i < samples.length && Math.abs(samples[i]) < 0.01f) i++;
        return i;
    }

    private static int lastSound(float[] samples) {
        int i = samples.length - 1;
        while (i >= 0 && Math.abs(samples[i]) < 0.01f) i--;
        return i;
    }

    private static int longestSilenceAfter(float[] samples, int from) {
        int longest = 0;
        int run = 0;
        for (int i = from; i <= lastSound(samples); i++) {
            run = Math.abs(samples[i]) < 0.01f ? run + 1 : 0;
            longest = Math.max(longest, run);
        }
        return longest;
    }

    private static float[] concat(float[]... parts) {
        int length = Arrays.stream(parts).mapToInt(part -> part.length).sum();
        float[] joined = new float[length];
        int at = 0;
        for (float[] part : parts) {
            System.arraycopy(part, 0, joined, at, part.length);
            at += part.length;
        }
        return joined;
    }
}
