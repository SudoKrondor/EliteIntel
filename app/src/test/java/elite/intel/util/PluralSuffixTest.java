package elite.intel.util;

import elite.intel.i18n.Language;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * The form a counted noun takes. Polish shares its three forms with Russian and Ukrainian but not the rule:
 * only 1 itself is singular, so 21 and 101 part the two.
 */
class PluralSuffixTest {

    @ParameterizedTest(name = "{0}: PL {1}, RU {2}, EN {3}")
    @CsvSource({
            "0, .many, .many, .many",
            "1, .one, .one, .one",
            "2, .few, .few, .many",
            "4, .few, .few, .many",
            "5, .many, .many, .many",
            "11, .many, .many, .many",
            "12, .many, .many, .many",
            "14, .many, .many, .many",
            "21, .many, .one, .many",
            "22, .few, .few, .many",
            "101, .many, .one, .many",
            "112, .many, .many, .many",
            "122, .few, .few, .many"
    })
    void aCountTakesItsLanguagesForm(int count, String polish, String russian, String english) {
        assertEquals(polish, StringUtls.pluralSuffix(Language.PL, count));
        assertEquals(russian, StringUtls.pluralSuffix(Language.RU, count));
        assertEquals(russian, StringUtls.pluralSuffix(Language.UK, count));
        assertEquals(english, StringUtls.pluralSuffix(Language.EN, count));
    }
}
