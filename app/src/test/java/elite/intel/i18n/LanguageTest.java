package elite.intel.i18n;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.Arrays;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * The operating system's language picks the first-run wizard's starting language (docs/FIRST_RUN_WIZARD.md,
 * screen 1).
 */
class LanguageTest {

    @ParameterizedTest(name = "{0} -> {1}")
    @CsvSource({
            "en-US, EN",
            "en-GB, EN",
            "de-DE, DE",
            "de-AT, DE",
            "fr-CA, FR",
            "es-MX, ES",
            "it-IT, IT",
            "ru-RU, RU",
            "uk-UA, UK",
            "pt-PT, PT",
            "pt-BR, PTBZ",
            "pt, PT",
            "pl-PL, EN",
            "ja-JP, EN"
    })
    void theSystemLanguageMapsToTheAppLanguage(String tag, Language expected) {
        assertEquals(expected, Language.of(Locale.forLanguageTag(tag)));
    }

    /** Each button must be told apart by a reader of that language alone. */
    @Test
    void everyLanguageHasItsOwnNativeName() {
        long distinct = Arrays.stream(Language.values()).map(Language::nativeName).distinct().count();
        assertEquals(Language.values().length, distinct);
    }
}
