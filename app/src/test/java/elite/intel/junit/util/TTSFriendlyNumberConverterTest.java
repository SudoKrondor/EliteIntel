package elite.intel.junit.util;

import elite.intel.i18n.Language;
import elite.intel.session.SystemSession;
import elite.intel.util.TTSFriendlyNumberConverter;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Spoken-amount formatting resolves all words from the ed_events bundle. Assertions run against the English
 * base bundle unless a test sets another language.
 */
class TTSFriendlyNumberConverterTest {

    @BeforeEach
    void forceEnglishLocale() {
        SystemSession.getInstance().setLanguage(Language.EN);
    }

    /**
     * Several tests set a non-English language on the shared session singleton. Restoring here rather than at
     * the end of each test means a failing assertion cannot leak a foreign locale into another test class.
     */
    @AfterEach
    void restoreEnglishLocale() {
        SystemSession.getInstance().setLanguage(Language.EN);
    }

    @Test
    void zeroOrNegativeIsNoBounty() {
        assertEquals("No bounty", TTSFriendlyNumberConverter.formatBountyForSpeech(0));
        assertEquals("No bounty", TTSFriendlyNumberConverter.formatBountyForSpeech(-50));
    }

    /**
     * A positive bounty carries no rounding of its own any more: it is spoken exactly like every other credit
     * amount, so the app hedges money one way. The specific rounding is covered by the credit tests below;
     * this only pins that the two paths agree, plus one concrete wording so the delegation is anchored.
     */
    @Test
    void positiveBountyUsesTheSharedCreditPolicy() {
        for (int bounty : new int[]{250, 322_540, 4_700_000, 1_900_000_000}) {
            assertEquals(TTSFriendlyNumberConverter.formatCreditsForSpeech(bounty),
                    TTSFriendlyNumberConverter.formatBountyForSpeech(bounty),
                    "bounty " + bounty + " must be spoken by the shared credit policy");
        }
        assertEquals("about four point seven million credits",
                TTSFriendlyNumberConverter.formatBountyForSpeech(4_700_000));
    }

    // --- Spoken credit amounts ---

    @Test
    void amountsUpToTenThousandAreExact() {
        assertEquals("zero credits", TTSFriendlyNumberConverter.formatCreditsForLlm(0));
        assertEquals("four hundred fifty credits", TTSFriendlyNumberConverter.formatCreditsForLlm(450));
        assertEquals("eight thousand four hundred fifty credits",
                TTSFriendlyNumberConverter.formatCreditsForLlm(8_450));
        assertEquals("ten thousand credits", TTSFriendlyNumberConverter.formatCreditsForLlm(10_000));
    }

    @Test
    void amountsUpToAMillionRoundToTheNearestThousand() {
        assertEquals("about ten thousand credits", TTSFriendlyNumberConverter.formatCreditsForLlm(10_001));
        assertEquals("about three hundred forty-three thousand credits",
                TTSFriendlyNumberConverter.formatCreditsForLlm(342_600));
    }

    @Test
    void millionsCarryOneDecimal() {
        assertEquals("about twelve point four million credits",
                TTSFriendlyNumberConverter.formatCreditsForLlm(12_449_000));
        // A whole number of millions drops the decimal rather than saying "point zero".
        assertEquals("about five million credits", TTSFriendlyNumberConverter.formatCreditsForLlm(4_980_000));
    }

    @Test
    void billionsCarryTwoDecimals() {
        assertEquals("about one point zero two billion credits",
                TTSFriendlyNumberConverter.formatCreditsForLlm(1_023_309_245L));
        // Trailing zero of the second decimal is dropped: 1.20 -> "one point two".
        assertEquals("about one point two billion credits",
                TTSFriendlyNumberConverter.formatCreditsForLlm(1_200_000_000L));
        assertEquals("about one billion credits",
                TTSFriendlyNumberConverter.formatCreditsForLlm(1_004_000_000L));
    }

    @Test
    void roundingUpPromotesToTheNextScale() {
        assertEquals("about one million credits", TTSFriendlyNumberConverter.formatCreditsForLlm(999_600));
        assertEquals("about one billion credits", TTSFriendlyNumberConverter.formatCreditsForLlm(999_950_000L));
    }

    @Test
    void negativeAmountsAreSpokenAsLosses() {
        assertEquals("minus about four point two million credits",
                TTSFriendlyNumberConverter.formatCreditsForLlm(-4_200_000L));
    }

    @Test
    void nothingIsRenderedAsDigits() {
        // A TTS engine may voice "1.02" as "one dot zero two", or mangle a locale's decimal mark, so
        // no formatted amount may ever contain a digit.
        for (Language language : Language.values()) {
            SystemSession.getInstance().setLanguage(language);
            for (long amount : new long[]{0, 450, 8_450, 342_600, 12_449_000, 1_023_309_245L, -4_200_000L}) {
                String spoken = TTSFriendlyNumberConverter.formatCreditsForSpeech(amount);
                assertFalse(spoken.matches(".*\\d.*"),
                        "digits leaked into " + language + " rendering of " + amount + ": " + spoken);
            }
        }
    }

    @Test
    void creditAmountsFollowActiveLanguage() {
        SystemSession.getInstance().setLanguage(Language.DE);
        assertEquals("etwa eins Komma null zwei Milliarden Credits",
                TTSFriendlyNumberConverter.formatCreditsForSpeech(1_023_309_245L));

        // The LLM-facing rendering stays English regardless of the commander's language; the model
        // translates it as part of the sentence it composes.
        assertEquals("about one point zero two billion credits",
                TTSFriendlyNumberConverter.formatCreditsForLlm(1_023_309_245L));
    }

    /**
     * Exactly one million or one billion inflects the scale noun and numeral in most languages, so it takes a
     * singular template. A plural "{0} million" template would say "one millions" / "eins Millionen" / "un
     * millions". A decimal or any value above one keeps the plural, which those languages want there.
     */
    @Test
    void exactlyOneMillionOrBillionUsesTheSingularForm() {
        SystemSession.getInstance().setLanguage(Language.DE);
        assertEquals("etwa eine Million Credits", TTSFriendlyNumberConverter.formatCreditsForSpeech(1_000_000L));
        assertEquals("etwa eine Milliarde Credits", TTSFriendlyNumberConverter.formatCreditsForSpeech(1_000_000_000L));
        // Above one keeps the plural noun the language uses there.
        assertEquals("etwa zwei Millionen Credits", TTSFriendlyNumberConverter.formatCreditsForSpeech(2_000_000L));

        SystemSession.getInstance().setLanguage(Language.FR);
        assertEquals("environ un million de crédits", TTSFriendlyNumberConverter.formatCreditsForSpeech(1_000_000L));
        assertEquals("environ un milliard de crédits", TTSFriendlyNumberConverter.formatCreditsForSpeech(1_000_000_000L));

        SystemSession.getInstance().setLanguage(Language.EN);
        assertEquals("about one million credits", TTSFriendlyNumberConverter.formatCreditsForLlm(1_000_000L));
        assertEquals("about one billion credits", TTSFriendlyNumberConverter.formatCreditsForLlm(1_000_000_000L));
    }

    /**
     * The singular template must exist in every bundle: a missing key falls back to the English string, which
     * would splice "about one million credits" into an otherwise non-English sentence.
     */
    @Test
    void everyLanguageHasBothSingularAndPluralScaleForms() {
        for (Language language : Language.values()) {
            SystemSession.getInstance().setLanguage(language);
            String singular = TTSFriendlyNumberConverter.formatCreditsForSpeech(1_000_000L);
            String plural = TTSFriendlyNumberConverter.formatCreditsForSpeech(2_000_000L);
            assertFalse(singular.contains("tts.amount"), language + " has no singular million key: " + singular);
            assertFalse(plural.contains("tts.amount"), language + " has no plural million key: " + plural);
        }
    }

    /** Polish changes the noun with the number, and a fraction takes a form of its own. */
    @Test
    void polishAmountsAgreeWithTheirNumber() {
        SystemSession.getInstance().setLanguage(Language.PL);
        assertSpoken("jeden kredyt", 1);
        assertSpoken("trzy kredyty", 3);
        assertSpoken("dwanaście kredytów", 12);
        assertSpoken("sto dwadzieścia dwa kredyty", 122);
        assertSpoken("pięć tysięcy kredytów", 5_000);
        assertSpoken("mniej więcej jeden milion kredytów", 1_000_000);
        assertSpoken("mniej więcej jeden przecinek trzy miliona kredytów", 1_284_300);
        assertSpoken("mniej więcej dwa miliony kredytów", 2_000_000);
        assertSpoken("mniej więcej pięć milionów kredytów", 5_000_000);
        assertSpoken("mniej więcej dwanaście milionów kredytów", 12_000_000);
        assertSpoken("mniej więcej dwadzieścia dwa miliony kredytów", 22_000_000);
        assertSpoken("mniej więcej czterdzieści pięć przecinek jeden miliona kredytów", 45_132_120);
        assertSpoken("mniej więcej jeden przecinek zero dwa miliarda kredytów", 1_023_309_245L);
        assertSpoken("mniej więcej trzy miliardy kredytów", 3_000_000_000L);
        assertSpoken("mniej więcej pięć miliardów kredytów", 5_000_000_000L);
        assertSpoken("minus mniej więcej dwa miliony kredytów", -2_000_000);
    }

    @Test
    void russianAmountsAgreeWithTheirNumber() {
        SystemSession.getInstance().setLanguage(Language.RU);
        assertSpoken("один кредит", 1);
        assertSpoken("двадцать два кредита", 22);
        assertSpoken("двенадцать кредитов", 12);
        assertSpoken("пять тысяч кредитов", 5_000);
        assertSpoken("примерно триста сорок три тысячи кредитов", 342_600);
        assertSpoken("примерно один миллион кредитов", 1_000_000);
        assertSpoken("примерно одна целая три десятых миллиона кредитов", 1_284_300);
        assertSpoken("примерно два миллиона кредитов", 2_000_000);
        assertSpoken("примерно пять миллионов кредитов", 5_000_000);
        assertSpoken("примерно двадцать один миллион кредитов", 21_000_000);
        assertSpoken("примерно двадцать одна целая три десятых миллиона кредитов", 21_300_000);
        assertSpoken("примерно один миллиард кредитов", 1_000_000_000L);
        assertSpoken("примерно одна целая две сотых миллиарда кредитов", 1_023_309_245L);
        assertSpoken("примерно три миллиарда кредитов", 3_000_000_000L);
    }

    @Test
    void ukrainianAmountsAgreeWithTheirNumber() {
        SystemSession.getInstance().setLanguage(Language.UK);
        assertSpoken("один кредит", 1);
        assertSpoken("двадцять два кредити", 22);
        assertSpoken("дванадцять кредитів", 12);
        assertSpoken("приблизно триста сорок три тисячі кредитів", 342_600);
        assertSpoken("приблизно один мільйон кредитів", 1_000_000);
        assertSpoken("приблизно один кома три мільйона кредитів", 1_284_300);
        assertSpoken("приблизно два мільйони кредитів", 2_000_000);
        assertSpoken("приблизно двадцять один мільйон кредитів", 21_000_000);
        assertSpoken("приблизно двадцять мільйонів кредитів", 20_000_000);
        assertSpoken("приблизно три мільярди кредитів", 3_000_000_000L);
        assertSpoken("приблизно один кома нуль два мільярда кредитів", 1_023_309_245L);
    }

    private static void assertSpoken(String expected, long credits) {
        assertEquals(expected, TTSFriendlyNumberConverter.formatCreditsForSpeech(credits));
    }

    // --- Spoken counts ---

    /**
     * The tonnage that raised this: a carrier hold sold as 1320 tonnes reached the sentence as a number, and
     * MessageFormat grouped it - "1,320" in English, "1.320" in German - which is what the voice stumbled on.
     */
    @Test
    void countsAreSpelledOutRatherThanGrouped() {
        assertEquals("one thousand three hundred twenty", TTSFriendlyNumberConverter.formatCountForSpeech(1320));
        assertEquals("six hundred eighty", TTSFriendlyNumberConverter.formatCountForSpeech(680));
        assertEquals("four", TTSFriendlyNumberConverter.formatCountForSpeech(4));
        assertEquals("zero", TTSFriendlyNumberConverter.formatCountForSpeech(0));
    }

    /**
     * A count is what it is: unlike a credit amount it is never rounded or hedged, because the commander can
     * read the tonnage off his own hold.
     */
    @Test
    void countsAreExactAndCarryNoCurrencyWord() {
        String spoken = TTSFriendlyNumberConverter.formatCountForSpeech(1316);
        assertEquals("one thousand three hundred sixteen", spoken);
        assertFalse(spoken.contains("about"), "a count must not be hedged");
        assertFalse(spoken.contains("credit"), "a count is not an amount of money");
    }

    @Test
    void countsFollowTheActiveLanguage() {
        SystemSession.getInstance().setLanguage(Language.DE);
        assertFalse(TTSFriendlyNumberConverter.formatCountForSpeech(1320).contains("1.320"),
                "the locale separator is exactly what must not reach the voice");
        assertFalse(TTSFriendlyNumberConverter.formatCountForSpeech(1320).matches(".*\\d.*"),
                "a spelled-out count carries no digits at all");
    }

    /**
     * The scale word is not pasted onto the figure: German and Italian join it into the word itself, so a
     * template that appended it produced "dreihundertdreiundvierzig tausend". The rounded magnitude is
     * spelled whole and the language decides where the seam goes.
     */
    @Test
    void theThousandScaleIsJoinedTheWayTheLanguageJoinsIt() {
        SystemSession.getInstance().setLanguage(Language.DE);
        String german = TTSFriendlyNumberConverter.formatCreditsForSpeech(343_218);
        assertTrue(german.contains("dreihundertdreiundvierzigtausend"), german);
        assertFalse(german.contains(" tausend"), "German joins the thousand onto the number: " + german);

        SystemSession.getInstance().setLanguage(Language.IT);
        String italian = TTSFriendlyNumberConverter.formatCreditsForSpeech(343_218);
        assertFalse(italian.contains(" mila"), "Italian joins the thousand onto the number: " + italian);
    }

    /**
     * French and Spanish keep the scale word separate, which is equally the language's business.
     */
    @Test
    void romanceLanguagesThatSeparateTheScaleStillDo() {
        SystemSession.getInstance().setLanguage(Language.FR);
        assertEquals("environ trois cent quarante-trois mille crédits",
                TTSFriendlyNumberConverter.formatCreditsForSpeech(343_218));

        SystemSession.getInstance().setLanguage(Language.ES);
        assertEquals("unos trescientos cuarenta y tres mil créditos",
                TTSFriendlyNumberConverter.formatCreditsForSpeech(343_218));
    }
}
