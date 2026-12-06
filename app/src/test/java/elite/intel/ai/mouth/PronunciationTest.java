package elite.intel.ai.mouth;

import elite.intel.i18n.Language;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PronunciationTest {

    @Test
    void cleaningKeepsOnlyWhatCanBeTypedAndTidiesTheSpaces() {
        assertEquals("Gray", Pronunciation.clean("  Gray. "));
        assertEquals("Lave Two", Pronunciation.clean("Lave\t\tTwo"));
        assertEquals("laugh", Pronunciation.clean("<laugh>"));
        assertEquals("Sol Lave", Pronunciation.clean("Sol,Lave"));
        assertEquals("Col 285 Sector XO-R", Pronunciation.clean("Col 285 Sector XO-R"));
        assertEquals("", Pronunciation.clean(null));
    }

    @Test
    void aCurlyApostropheIsStraightened() {
        assertEquals("Schroter's", Pronunciation.clean("Schroter’s"));
    }

    /**
     * A hyphen with a space on one side only is the one form the normalizer leaves for the voice, which can read it
     * as "minus". One inside a respelling joins two words and is read as a space.
     */
    @Test
    void aHyphenAtEitherEndIsDropped() {
        assertEquals("ar", Pronunciation.clean("-ar"));
        assertEquals("grey", Pronunciation.clean("grey-"));
        assertEquals("Gray", Pronunciation.clean(" - Gray -- "));
        assertEquals("ak-en-ar", Pronunciation.clean("ak-en-ar"));
        assertEquals("'til", Pronunciation.clean("'til"));
        assertEquals("ar", Pronunciation.of(Language.EN, "Achenar", "-ar").spoken());
    }

    @Test
    void aDecomposedAccentIsComposed() {
        assertEquals("élite", Pronunciation.clean("élite"));
    }

    @Test
    void lettersDigitsMarksApostrophesHyphensAndSpacesCanBeTyped() {
        for (int codePoint : "Aяé7'’- ́".codePoints().toArray()) {
            assertTrue(Pronunciation.isTypable(codePoint), "should be typable: " + Character.toString(codePoint));
        }
    }

    @Test
    void whatThePipelineActsOnCannotBeTyped() {
        for (int codePoint : ".!?:;,\"*_~[]`<>&{}/\\\t".codePoints().toArray()) {
            assertFalse(Pronunciation.isTypable(codePoint), "should not be typable: " + Character.toString(codePoint));
        }
    }

    @Test
    void aWordOrRespellingWithNoLetterIsAProblem() {
        assertEquals(Optional.of(Pronunciation.Problem.NO_LETTER_IN_WORD), Pronunciation.problemWith("42", "forty two"));
        assertEquals(Optional.of(Pronunciation.Problem.NO_LETTER_IN_RESPELLING), Pronunciation.problemWith("Gray", "!!"));
        assertEquals(Optional.empty(), Pronunciation.problemWith("Gray", "Grey"));
    }

    @Test
    void aTextHasALetterOnlyIfOneSurvivesCleaning() {
        assertTrue(Pronunciation.hasLetter(" Gray. "));
        assertTrue(Pronunciation.hasLetter("Лаве 2"));
        assertFalse(Pronunciation.hasLetter("42 - 7"));
        assertFalse(Pronunciation.hasLetter(null));
    }

    @Test
    void aRespellingMayBeTheWordItself() {
        assertEquals(Optional.empty(), Pronunciation.problemWith("NASA", "nasa"));
    }

    @Test
    void ofCleansBothTexts() {
        Pronunciation entry = Pronunciation.of(Language.EN, " Gray ", "Grey!");

        assertEquals("Gray", entry.written());
        assertEquals("Grey", entry.spoken());
    }

    @Test
    void anEntryCannotHoldTextThatWasNotCleaned() {
        assertThrows(IllegalArgumentException.class, () -> new Pronunciation(Language.EN, "Gray.", "Grey"));
        assertThrows(IllegalArgumentException.class, () -> new Pronunciation(Language.EN, "Gray", " Grey"));
    }

    @Test
    void anEntryCannotHoldTextWithNoLetter() {
        assertThrows(IllegalArgumentException.class, () -> Pronunciation.of(Language.EN, "42", "forty two"));
    }

    @Test
    void anEntryCannotBeLongerThanItsLimits() {
        String longWord = "a".repeat(Pronunciation.MAX_WORD_LENGTH + 1);
        String longRespelling = "a".repeat(Pronunciation.MAX_RESPELLING_LENGTH + 1);

        assertThrows(IllegalArgumentException.class, () -> Pronunciation.of(Language.EN, longWord, "x"));
        assertThrows(IllegalArgumentException.class, () -> Pronunciation.of(Language.EN, "x", longRespelling));
    }

    @Test
    void theKeyIgnoresCapitalsAndTreatsAHyphenAsASpace() {
        assertEquals("lave two", Pronunciation.of(Language.EN, "Lave-Two", "x").key());
        assertEquals("lave two", Pronunciation.of(Language.EN, "LAVE two", "x").key());
    }

    @Test
    void theRespellingIsSpokenInLowerCaseRaisedOnlyWhereTheWordWasCapitalised() {
        Pronunciation entry = Pronunciation.of(Language.EN, "Achenar", "ak-EN-ar");

        assertEquals("Ak-en-ar", entry.spokenAs("Achenar"));
        assertEquals("Ak-en-ar", entry.spokenAs("ACHENAR"));
        assertEquals("ak-en-ar", entry.spokenAs("achenar"));
    }
}
