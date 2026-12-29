package elite.intel.i18n;

import elite.intel.ai.brain.i18n.ResponseTextProvider;
import elite.intel.gameapi.i18n.EventsTextProvider;
import elite.intel.ui.i18n.MultiLingualTextProvider;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * A number put into a sentence is written the way the sentence's language writes it. Brazilian Portuguese was not:
 * its bundles go by the tag {@code ptbz}, which the JDK has no number rules for, so 1234 became "1,234" and was
 * read aloud as "one point two three four".
 */
class MessageNumberFormatTest {

    @Test
    void brazilianPortugueseGroupsWithDotsInEveryBundle() {
        assertContains("1.234.567", EventsTextProvider.getText(Language.PTBZ, "event.refuel.arrivedAtStop", "Sol", 1234567));
        assertContains("1.234.567", ResponseTextProvider.getText(Language.PTBZ, "handler.refuel.here", "Sol", 1234567));
        assertContains("1.234.567", MultiLingualTextProvider.getText(Language.PTBZ, "bookmarks.export.success", 1234567));
    }

    @Test
    void brazilianPortugueseWritesADecimalComma() {
        assertContains("1.234,5", EventsTextProvider.getText(Language.PTBZ, "event.refuel.arrivedAtStop", "Sol", 1234.5));
    }

    /** European Portuguese keeps the grouping it had: only the Brazilian tag was unknown to the JDK. */
    @Test
    void europeanPortugueseIsUnchanged() {
        String sentence = EventsTextProvider.getText(Language.PT, "event.refuel.arrivedAtStop", "Sol", 1234);
        assertContains("1.234", sentence);
        assertEquals(-1, sentence.indexOf("1,234"));
    }

    private static void assertContains(String expected, String text) {
        assertTrue(text.contains(expected), () -> "expected \"" + expected + "\" in: " + text);
    }
}
