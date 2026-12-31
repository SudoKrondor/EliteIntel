package elite.intel.ai.mouth;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SpeechEmotesTest {

    @Test
    void writesTheLaughInTheCountTheEngineVoices() {
        assertEquals("Target down. <laugh> <laugh> <laugh>", SpeechEmotes.voice("Target down. <laugh>"));
    }

    @Test
    void dropsTheSighAndTheBreathTheEngineReadsOutAsWords() {
        assertEquals("ok keep scanning.", SpeechEmotes.voice("ok <sigh> keep scanning."));
        assertEquals("finally made it.", SpeechEmotes.voice("<breath> <breath> finally made it."));
    }

    @Test
    void collapsesARunToTheRightCountWhateverTheModelWrote() {
        assertEquals("Done. <laugh> <laugh> <laugh>", SpeechEmotes.voice("Done. <laugh><laugh>"));
        assertEquals("<laugh> <laugh> <laugh> go.", SpeechEmotes.voice("<LAUGH> <laugh> <laugh> <laugh> <laugh> go."));
    }

    @Test
    void keepsOnlyTheFirstEmoteOfAReply() {
        assertEquals("<laugh> <laugh> <laugh> long trek through the void. here we go again.",
                SpeechEmotes.voice("<laugh> long trek through the void. <laugh> here we go again."));
    }

    @Test
    void aMixedRunGivesOnlyItsFirstKnownEmote() {
        assertEquals("Ha. <laugh> <laugh> <laugh>", SpeechEmotes.voice("Ha. <giggle> <laugh> <sigh>"));
    }

    @Test
    void dropsTagsTheEngineDoesNotKnow() {
        assertEquals("Scan complete.", SpeechEmotes.voice("Scan complete. <giggle>"));
        assertEquals("Scan complete.", SpeechEmotes.voice("Scan <cough> complete."));
        assertEquals("Fine. <laugh> <laugh> <laugh> whatever.", SpeechEmotes.voice("Fine. <laugh> whatever. </laugh>"));
    }

    @Test
    void stripRemovesEveryTagAndTheGapItLeaves() {
        assertEquals("ok keep scanning!", SpeechEmotes.strip("ok <sigh> keep scanning! <laugh> <laugh> <laugh>"));
        assertEquals("finally made it!", SpeechEmotes.strip("<breath> <breath> finally made it!"));
        assertEquals("Target down.", SpeechEmotes.strip("Target down <laugh>."));
    }

    @Test
    void textWithoutTagsIsLeftExactlyAsItWas() {
        String text = "Ratio 3 : 2 , as  written.";
        assertSame(text, SpeechEmotes.strip(text));
        assertSame(text, SpeechEmotes.voice(text));
        assertSame(text, SpeechEmotes.openingOnly(text));
    }

    @Test
    void readsATagWhoseBracketsTheModelEscaped() {
        assertEquals("Looks like Eurus couldn't handle a Fer de Lance, Your Grace. <laugh> <laugh> <laugh>",
                SpeechEmotes.voice("Looks like Eurus couldn't handle a Fer de Lance, Your Grace.&lt;laugh&gt;"));
        assertEquals("Your Grace.", SpeechEmotes.strip("Your Grace.&LT;laugh&GT;"));
    }

    @Test
    void aComparisonIsNotATag() {
        assertEquals("Hull < 50 and shields > 20.", SpeechEmotes.strip("Hull < 50 and shields > 20."));
    }

    @Test
    void recognisesAFragmentThatIsOnlyItsEmote() {
        assertTrue(SpeechEmotes.isEmoteOnly("<laugh> <laugh> <laugh>"));
        assertTrue(SpeechEmotes.isEmoteOnly("<laugh>."));
        assertFalse(SpeechEmotes.isEmoteOnly("<laugh> here we go."));
        assertFalse(SpeechEmotes.isEmoteOnly("Plain sentence."));
    }

    @Test
    void aLaughThatOpensTheLineIsKeptAsOneBareTag() {
        assertEquals("<laugh> Fair point, Commander.", SpeechEmotes.openingOnly("<laugh> Fair point, Commander."));
        assertEquals("<laugh> Fair point.", SpeechEmotes.openingOnly("&lt;laugh&gt;&lt;laugh&gt; Fair point."));
    }

    @Test
    void aLaughAfterTheSpeakersOwnWordsIsDropped() {
        assertEquals("Fair point, Commander.", SpeechEmotes.openingOnly("Fair point, Commander. <laugh>"));
        assertEquals("Fair point. Try the brakes.", SpeechEmotes.openingOnly("Fair point. <laugh> Try the brakes."));
        assertEquals("<laugh> Fair point. Try the brakes.",
                SpeechEmotes.openingOnly("<laugh> Fair point. <laugh> Try the brakes."));
    }

    @Test
    void anOpeningLaughStaysInTheFirstSentence() {
        assertEquals("<laugh> Fair point.", SpeechEmotes.openingOnly("<laugh>. Fair point."));
        assertEquals("<laugh> \u00A1Buena esa!", SpeechEmotes.openingOnly("<laugh>! \u00A1Buena esa!"));
    }

    @Test
    void aLineThatIsOnlyItsLaughHasNothingToSay() {
        assertEquals("", SpeechEmotes.openingOnly("<laugh>"));
        assertEquals("", SpeechEmotes.openingOnly("<laugh>."));
    }

    @Test
    void anOpeningTagTheEngineDoesNotKnowIsDropped() {
        assertEquals("Fair point.", SpeechEmotes.openingOnly("<giggle> Fair point."));
    }

    @Test
    void nullAndEmptyAreEmpty() {
        assertEquals("", SpeechEmotes.openingOnly(null));
        assertEquals("", SpeechEmotes.voice(null));
        assertEquals("", SpeechEmotes.strip(""));
        assertFalse(SpeechEmotes.isEmoteOnly(null));
    }
}
