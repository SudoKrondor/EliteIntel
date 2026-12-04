package elite.intel.ui.firstrun;

import elite.intel.ai.brain.i18n.AiActionAliasTextProvider;
import elite.intel.i18n.Language;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Locale;

import static elite.intel.ui.i18n.MultiLingualTextProvider.getText;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The Ready screen tells the commander what to say. The sleep phrase must be one VEGA knows in that language. (The
 * wake phrase is held to the sleep notice's in {@code FreshInstallWakePhraseTest}, which also proves it wakes VEGA.)
 */
class ReadyPagePhrasesTest {

    @Test
    void theSleepPhraseIsOneOfTheSleepAliasesInEveryLanguage() {
        for (Language language : Language.values()) {
            String phrase = getText(language, "wizard.ready.sleepPhrase").toLowerCase(Locale.ROOT);
            boolean known = Arrays.stream(AiActionAliasTextProvider.getText(language, "sleep_ignore_do_not_monitor")
                            .split(","))
                    .map(alias -> alias.trim().toLowerCase(Locale.ROOT))
                    .anyMatch(phrase::equals);
            assertTrue(known, language + ": \"" + phrase + "\" is not a sleep alias");
        }
    }

    /** Both phrases go into one sentence through MessageFormat: none may be lost to an apostrophe. */
    @Test
    void theTalkLineNamesBothPhrasesInEveryLanguage() {
        for (Language language : Language.values()) {
            String wake = getText(language, "wizard.ready.wakePhrase");
            String sleep = getText(language, "wizard.ready.sleepPhrase");
            String line = getText(language, "wizard.ready.talk", wake, sleep);
            assertTrue(line.contains(wake) && line.contains(sleep), language + ": " + line);
            assertFalse(line.contains("{"), language + ": " + line);
        }
    }

    /** The lines that name a place or a service go through MessageFormat: none may lose its words to an apostrophe. */
    @Test
    void theLinesThatNameSomethingNameItInEveryLanguage() {
        for (Language language : Language.values()) {
            for (String key : new String[]{"wizard.ready.noAi", "wizard.ready.heardIt"}) {
                String line = getText(language, key, "PLACE", "TAB");
                assertTrue(line.contains("PLACE") && line.contains("TAB"), language + " " + key + ": " + line);
                assertFalse(line.contains("{") || line.contains("''"), language + " " + key + ": " + line);
            }
            String cloud = getText(language, "wizard.ready.cloud", "SERVICE");
            assertTrue(cloud.contains("SERVICE"), language + ": " + cloud);
        }
    }
}
