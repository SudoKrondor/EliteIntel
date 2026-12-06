package elite.intel.ai.mouth;

import elite.intel.i18n.Language;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PronunciationListTest {

    @Test
    void aWordIsFoundWhateverItsCapitals() {
        PronunciationList list = listOf("Gray", "Grey");

        assertEquals("Landing at Grey.", list.respell("Landing at GRAY."));
        assertEquals("Grey, you are cleared.", list.respell("Gray, you are cleared."));
        assertEquals("a grey area", list.respell("a gray area"));
    }

    @Test
    void onlyAWholeWordIsReplaced() {
        PronunciationList list = listOf("Gray", "Grey");

        assertEquals("Grayson and Mcgray", list.respell("Grayson and Mcgray"));
    }

    @Test
    void anApostropheEndsTheWord() {
        assertEquals("Grey's hangar", listOf("Gray", "Grey").respell("Gray's hangar"));
    }

    @Test
    void capitalsInARespellingNeverReachTheVoice() {
        PronunciationList list = listOf("Achenar", "ak-EN-ar");

        assertEquals("Jump to Ak-en-ar.", list.respell("Jump to Achenar."));
    }

    @Test
    void aWordWrittenInCapitalsComesOutAsAWord() {
        assertEquals("Nasa said so", listOf("NASA", "nasa").respell("NASA said so"));
    }

    @Test
    void aHyphenAndASpaceAreTheSameBetweenTheWordsOfAnEntry() {
        PronunciationList list = listOf("Lave-Two", "lave too");

        assertEquals("At Lave too now", list.respell("At Lave Two now"));
        assertEquals("At Lave too now", list.respell("At Lave-Two now"));
        assertEquals("At Lave too now", list.respell("At Lave  Two now"));
    }

    @Test
    void aCurlyApostropheInTheTextMatchesAStraightOne() {
        PronunciationList list = listOf("Schroter's", "shrow ters");

        assertEquals("To Shrow ters world", list.respell("To Schroter’s world"));
    }

    @Test
    void theLongestEntryWinsWhereTwoStartAtTheSameWord() {
        PronunciationList list = new PronunciationList(List.of(
                Pronunciation.of(Language.EN, "Wolf", "woolf"),
                Pronunciation.of(Language.EN, "Lone Wolf", "loan wolf")));

        assertEquals("Loan wolf and a woolf", list.respell("Lone Wolf and a wolf"));
    }

    @Test
    void aRespellingIsNeverSearchedAgain() {
        PronunciationList list = new PronunciationList(List.of(
                Pronunciation.of(Language.EN, "Gray", "Grey"),
                Pronunciation.of(Language.EN, "Grey", "Gray")));

        assertEquals("Grey and Gray", list.respell("Gray and Grey"));
    }

    @Test
    void anEmoteTagIsLeftAlone() {
        PronunciationList list = listOf("laugh", "laff");

        assertEquals("<laugh> <laugh> <laugh> I laff", list.respell("<laugh> <laugh> <laugh> I laugh"));
    }

    @Test
    void anEmptyListChangesNothing() {
        assertEquals("Landing at GRAY.", PronunciationList.EMPTY.respell("Landing at GRAY."));
    }

    @Test
    void twoEntriesForTheSameWordAreRefused() {
        List<Pronunciation> twice = List.of(
                Pronunciation.of(Language.EN, "Gray", "Grey"),
                Pronunciation.of(Language.EN, "GRAY", "Gree"));

        assertThrows(IllegalArgumentException.class, () -> new PronunciationList(twice));
    }

    @Test
    void theEntriesAreListedByWordIgnoringCapitals() {
        PronunciationList list = new PronunciationList(List.of(
                Pronunciation.of(Language.EN, "lave", "x"),
                Pronunciation.of(Language.EN, "Achenar", "x"),
                Pronunciation.of(Language.EN, "Gray", "x")));

        assertEquals(List.of("Achenar", "Gray", "lave"),
                list.entries().stream().map(Pronunciation::written).toList());
    }

    @Test
    void aRespellingNamesEachWordItChanged() {
        PronunciationList list = new PronunciationList(List.of(
                Pronunciation.of(Language.EN, "Gray", "Grey"),
                Pronunciation.of(Language.EN, "Achenar", "ack en ar")));

        PronunciationList.Respelling respelling = list.respelling("GRAY to Achenar, gray.");

        assertEquals("Grey to Ack en ar, grey.", respelling.text());
        assertEquals(List.of(new PronunciationList.Change("GRAY", "Grey"),
                        new PronunciationList.Change("Achenar", "Ack en ar"),
                        new PronunciationList.Change("gray", "grey")),
                respelling.changes());
    }

    @Test
    void aTextWithNoListedWordIsUnchanged() {
        PronunciationList.Respelling respelling = listOf("Gray", "Grey").respelling("Landing at Lave.");

        assertEquals("Landing at Lave.", respelling.text());
        assertFalse(respelling.changed());
        assertFalse(PronunciationList.EMPTY.respelling("Gray").changed());
    }

    private static PronunciationList listOf(String written, String spoken) {
        return new PronunciationList(List.of(Pronunciation.of(Language.EN, written, spoken)));
    }
}
