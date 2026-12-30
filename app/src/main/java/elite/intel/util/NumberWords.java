package elite.intel.util;

import com.ibm.icu.text.RuleBasedNumberFormat;
import com.ibm.icu.util.ULocale;
import elite.intel.i18n.Language;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Pattern;

/**
 * A number written the way it is said aloud, in one of the languages we ship - 1320 as
 * "one thousand three hundred twenty", "eintausenddreihundertzwanzig", "mil trezentos e vinte".
 *
 * <p><b>Why words at all.</b> Every figure the app speaks goes through a TTS engine, and a number handed
 * over as digits is formatted by the reader's locale first: 45132120 reaches the voice as "45,132,120" in
 * English and "45.132.120" in German, Italian and Portuguese, where the group separator is read as a decimal
 * point. Spelling the number out removes the separator from the problem entirely.
 *
 * <p><b>Why ICU and not our own rules.</b> Spelling is where the languages stop agreeing. German inverts and
 * runs together ("fünfundvierzig"), French counts in twenties ("quatre-vingt-dix-sept"), Italian elides
 * ("ventotto"), Spanish contracts the twenties ("veintidós") and the Iberian and Slavic hundreds are
 * irregular words rather than "three" plus "hundred" ("trescientos", "триста"). The composition templates
 * that used to do this could express none of it, so German heard "vierzig fünf" and Russian
 * "три сотен двадцать". The rules now come from CLDR.
 *
 * <p>The mirror of {@link SpokenNumbers}, which reads a number back out of what the commander said.
 */
public final class NumberWords {

    /**
     * ICU marks the seams inside a compound with a soft hyphen ("fünf­und­vierzig") as a hint to
     * typesetters. It is invisible in print and meaningless to a voice, so it comes straight back out.
     */
    private static final char SOFT_HYPHEN = '­';
    /** A component seam where the word before it ends in a consonant and the next begins with a vowel. */
    private static final Pattern ITALIAN_ELISION =
            Pattern.compile("(?<=[^aeiouàèéìòù\\s])" + SOFT_HYPHEN + "(?=[aeiouàèéìòù])");
    private static final Pattern ITALIAN_FINAL_SEI = Pattern.compile("(?<=[^\\s])sei$");

    /** ICU leaves the Russian "whole" masculine after "one": "одна целый три десятых" for 1.3. */
    private static final String RUSSIAN_ONE_WHOLE_WRONG = "одна целый";
    private static final String RUSSIAN_ONE_WHOLE = "одна целая";

    /**
     * Enough for the one and two decimal places the credit rounding produces, and no more: the point of the
     * rounding is that nobody hears the last digits of a billion.
     */
    private static final int MAX_FRACTION_DIGITS = 2;

    /**
     * Built once per language - parsing a rule set is not free - and shared. {@link RuleBasedNumberFormat} is
     * not thread safe and the app formats from whatever virtual thread the event landed on, so every call
     * holds the instance's own lock while it formats.
     */
    private static final Map<Language, RuleBasedNumberFormat> SPELLERS = new ConcurrentHashMap<>();

    /**
     * Enough for any figure written out in full - a coordinate is given to four decimal places - where
     * every digit the text carries is meant to be heard.
     */
    private static final int MAX_WRITTEN_FRACTION_DIGITS = 6;

    /**
     * Same as {@link #SPELLERS}, but for {@link #ofWritten}: kept apart so the credit rounding stays at two places.
     */
    private static final Map<Language, RuleBasedNumberFormat> WRITTEN_SPELLERS = new ConcurrentHashMap<>();

    private NumberWords() {
    }

    /**
     * A whole number in words, e.g. {@code 1320} as "one thousand three hundred twenty".
     */
    public static String of(long value, Language language) {
        RuleBasedNumberFormat speller = spellerFor(language);
        synchronized (speller) {
            return clean(speller.format(value));
        }
    }

    /**
     * Every way a whole number is spelled in {@code language}: each case and gender its cardinal numbers have.
     */
    public static Set<String> spellings(long value, Language language) {
        RuleBasedNumberFormat speller = spellerFor(language);
        Set<String> spellings = new HashSet<>();
        synchronized (speller) {
            for (String ruleSet : speller.getRuleSetNames()) {
                if (ruleSet.startsWith("%spellout-cardinal")) spellings.add(clean(speller.format(value, ruleSet)));
            }
        }
        spellings.add(of(value, language));
        return spellings;
    }

    /**
     * A number with a fraction in words, e.g. {@code 45.1} as "forty-five point one". Rounded to two decimal
     * places, and the language decides how the point itself is said ("Komma", "virgule", "целых").
     */
    public static String of(double value, Language language) {
        RuleBasedNumberFormat speller = spellerFor(language);
        synchronized (speller) {
            return clean(speller.format(value));
        }
    }

    /**
     * A number exactly as it was written, every fraction digit kept, e.g. {@code -62.123} as
     * "minus sixty-two point one two three".
     */
    public static String ofWritten(BigDecimal value, Language language) {
        return ofWritten(value, language, false);
    }

    /**
     * A number in words with Italian component boundaries and a final "sei" separated for speech synthesis.
     */
    public static String ofWrittenWithItalianComponentSpaces(BigDecimal value, Language language) {
        return ofWritten(value, language, true);
    }

    private static String ofWritten(BigDecimal value, Language language, boolean italianComponentSpaces) {
        RuleBasedNumberFormat speller = WRITTEN_SPELLERS.computeIfAbsent(language,
                lang -> newSpeller(lang, MAX_WRITTEN_FRACTION_DIGITS));
        synchronized (speller) {
            return clean(speller.format(value), italianComponentSpaces && language == Language.IT);
        }
    }

    /**
     * The gender of the noun a count counts, which decides how its number is said in most of our languages.
     */
    public enum Gender {
        MASCULINE, FEMININE
    }

    /**
     * A whole count in words agreeing with the noun after it: "una" and "veintiún" in Spanish, "одна" and "две" in
     * Russian, "eine" in German. {@link #of(long, Language)} says the number on its own ("uno", "eins", "один"),
     * which is wrong before a noun.
     */
    public static String ofCount(long value, Language language, Gender gender) {
        return ofCount(value, language, gender, false);
    }

    /**
     * {@link #ofCount} with Italian component boundaries and a final "sei" separated for speech synthesis.
     */
    public static String ofCountWithItalianComponentSpaces(long value, Language language, Gender gender) {
        return ofCount(value, language, gender, true);
    }

    private static String ofCount(long value, Language language, Gender gender, boolean italianComponentSpaces) {
        // WHY English apart: it has no gendered rule sets, and one form serves every noun.
        String ruleSet = language == Language.EN
                ? "%spellout-cardinal"
                : "%spellout-cardinal-" + gender.name().toLowerCase(Locale.ROOT);
        RuleBasedNumberFormat speller = spellerFor(language);
        synchronized (speller) {
            return clean(speller.format(value, ruleSet), italianComponentSpaces && language == Language.IT);
        }
    }

    private static RuleBasedNumberFormat spellerFor(Language language) {
        return SPELLERS.computeIfAbsent(language, lang -> newSpeller(lang, MAX_FRACTION_DIGITS));
    }

    private static RuleBasedNumberFormat newSpeller(Language language, int maxFractionDigits) {
        RuleBasedNumberFormat speller =
                new RuleBasedNumberFormat(new ULocale(tag(language)), RuleBasedNumberFormat.SPELLOUT);
        speller.setMaximumFractionDigits(maxFractionDigits);
        return speller;
    }

    /**
     * The CLDR locale whose spelling rules a language uses. The two Portuguese variants take their own rules
     * rather than sharing: European Portuguese says "dezasseis" where Brazilian says "dezesseis", which is
     * exactly the distinction the separate bundles exist for.
     */
    private static String tag(Language language) {
        return switch (language) {
            case EN -> "en";
            case DE -> "de";
            case FR -> "fr";
            case ES -> "es";
            case IT -> "it";
            case PT -> "pt-PT";
            case PTBZ -> "pt-BR";
            case RU -> "ru";
            case UK -> "uk";
            case PL -> "pl";
        };
    }

    private static String clean(String spelled) {
        return clean(spelled, false);
    }

    private static String clean(String spelled, boolean italianComponentSpaces) {
        if (!italianComponentSpaces) {
            return spelled.replace(String.valueOf(SOFT_HYPHEN), "").replace(RUSSIAN_ONE_WHOLE_WRONG, RUSSIAN_ONE_WHOLE);
        }
        // WHY an elision stays joined: ICU marks the seam in "vent-uno" and "cent-otto" too, and "vent" or
        // "cent" alone is no word. The tens and the hundred drop their vowel only before a vowel.
        String elisionsJoined = ITALIAN_ELISION.matcher(spelled).replaceAll("");
        String spacedComponents = elisionsJoined.replace(String.valueOf(SOFT_HYPHEN), " ");
        return ITALIAN_FINAL_SEI.matcher(spacedComponents).replaceAll(" sei");
    }
}
