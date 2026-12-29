package elite.intel.ai.mouth.supertonic;

import com.ibm.icu.text.PluralRules;
import com.ibm.icu.util.ULocale;
import elite.intel.i18n.Language;
import elite.intel.util.NumberWords;
import elite.intel.util.NumberWords.Gender;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * The abbreviations a figure is written with, said as words: a scale ("6,7 млн", "6.7M", "500k") and a unit of
 * length ("300 m", "12 km", "1,234 Ls", "3.4 ly"). Supertonic reads an abbreviation letter by letter, so "млн" was
 * heard as "эм эл эн" and "m" as "em" (Krondor, 2026-12-22).
 * <p>
 * WHY a scale is multiplied out: "6,7 млн" said as a fraction is "шесть целых семь десятых", and the scale noun after
 * it changes with the number in Russian and Ukrainian. As the whole number 6700000, the number pass says it as
 * "шесть миллионов семьсот тысяч", which is how a person says it and which ICU inflects right in every language.
 * <p>
 * Runs while the figures are still digits, before the normalizer's number passes.
 */
final class SpokenAbbreviations {

    private static final String NUMBER = "(?<![\\p{L}\\p{N}.,])([-−]?)(\\d+(?:[.,]\\d+)*)";
    private static final String WORD_END = "(?![\\p{L}\\p{N}_])";
    // WHY a credit word decides it: "m" after a number is a metre, and "K" a kelvin, unless credits follow.
    private static final String CREDITS = "(?:(?iu:cr|кр)(?![\\p{L}])|(?iu:credit|crédit|kredit|kredyt|кредит))";
    private static final Pattern CREDITS_FOLLOW = Pattern.compile("^\\s*" + CREDITS);
    // WHY consumed only before a lower case word or credits: "Mio. Credits" and "млн. кредитов" continue the
    // sentence, and a dot at the end of one is the full stop.
    private static final Pattern DOT_CONTINUES = Pattern.compile("^\\s+(?:\\p{Ll}|" + CREDITS + ")");
    // The abbreviations written with a dot, which must not end a sentence. See SupertonicTTS.SENTENCE_BOUNDARY.
    static final String DOTTED_SCALES = "тыс|тис|млн|млрд|tys|tsd|mio|mrd|mill|mln|mld|md|mds";
    static final String SCALE_DOT_CONTINUES = "(?<=(?<![\\p{L}])(?iu:" + DOTTED_SCALES + ")\\.)\\s+(?:\\p{Ll}|"
            + CREDITS + ")";
    // WHY: "3h 20m" is a duration (MissionFactSource writes them), and its "m" is minutes, not metres.
    private static final Pattern HOURS_BEFORE = Pattern.compile("\\d\\s?h\\s*$");

    private static final long THOUSAND = 1_000L;
    private static final long MILLION = 1_000_000L;
    private static final long BILLION = 1_000_000_000L;

    // WHY case matters for a single letter only: "M" is a million and "m" a metre, while "Mio" and "mio" are both a
    // million. Every scale here is case-insensitive except these.
    private static final Map<String, Long> SINGLE_LETTER_SCALES = Map.of(
            "k", THOUSAND, "K", THOUSAND, "M", MILLION, "m", MILLION, "B", BILLION);
    private static final Map<Language, Map<String, Long>> SCALES = new EnumMap<>(Language.class);
    private static final Map<Language, Pattern> SCALE_PATTERNS = new EnumMap<>(Language.class);
    private static final Map<Language, Map<Unit, UnitWords>> UNIT_WORDS = new EnumMap<>(Language.class);
    private static final Map<Language, PluralRules> PLURALS = new EnumMap<>(Language.class);
    private static final Pattern UNIT = Pattern.compile(
            NUMBER + "\\s?(km|км|m|м|Ls|LS|ls|ly|LY|Ly)(?![\\p{L}\\p{N}_/])");

    static {
        SCALES.put(Language.EN, scales(
                "thousand", THOUSAND, "million", MILLION, "millions", MILLION, "billion", BILLION,
                "billions", BILLION));
        SCALES.put(Language.DE, scales(
                "tsd", THOUSAND, "tausend", THOUSAND, "mio", MILLION, "million", MILLION, "millionen", MILLION,
                "mrd", BILLION, "milliarde", BILLION, "milliarden", BILLION));
        SCALES.put(Language.FR, scales(
                "mille", THOUSAND, "million", MILLION, "millions", MILLION, "md", BILLION, "mds", BILLION,
                "milliard", BILLION, "milliards", BILLION));
        SCALES.put(Language.ES, scales(
                "mil", THOUSAND, "mill", MILLION, "millón", MILLION, "millon", MILLION, "millones", MILLION,
                "mil millones", BILLION, "millardo", BILLION, "millardos", BILLION));
        SCALES.put(Language.IT, scales(
                "mila", THOUSAND, "mille", THOUSAND, "mln", MILLION, "milione", MILLION, "milioni", MILLION,
                "mld", BILLION, "mrd", BILLION, "miliardo", BILLION, "miliardi", BILLION));
        // WHY no "bilião" in Portugal: it is a million millions there, and nobody counts credits in those.
        SCALES.put(Language.PT, scales(
                "mil", THOUSAND, "milhão", MILLION, "milhões", MILLION, "mil milhões", BILLION));
        SCALES.put(Language.PTBZ, scales(
                "mil", THOUSAND, "mi", MILLION, "milhão", MILLION, "milhões", MILLION, "bi", BILLION,
                "bilhão", BILLION, "bilhões", BILLION));
        SCALES.put(Language.RU, scales(
                "тыс", THOUSAND, "тысяча", THOUSAND, "тысячи", THOUSAND, "тысяч", THOUSAND,
                "млн", MILLION, "миллион", MILLION, "миллиона", MILLION, "миллионов", MILLION,
                "млрд", BILLION, "миллиард", BILLION, "миллиарда", BILLION, "миллиардов", BILLION));
        SCALES.put(Language.UK, scales(
                "тис", THOUSAND, "тисяча", THOUSAND, "тисячі", THOUSAND, "тисяч", THOUSAND,
                "млн", MILLION, "мільйон", MILLION, "мільйона", MILLION, "мільйонів", MILLION,
                "млрд", BILLION, "мільярд", BILLION, "мільярда", BILLION, "мільярдів", BILLION));
        SCALES.put(Language.PL, scales(
                "tys", THOUSAND, "tysiąc", THOUSAND, "tysiące", THOUSAND, "tysiąca", THOUSAND, "tysięcy", THOUSAND,
                "mln", MILLION, "milion", MILLION, "miliony", MILLION, "miliona", MILLION, "milionów", MILLION,
                "mld", BILLION, "miliard", BILLION, "miliardy", BILLION, "miliarda", BILLION, "miliardów", BILLION));
        for (Language language : Language.values()) {
            // WHY longest first: "mil millones" must win over "mil", and "milioni" over "mil".
            String words = SCALES.get(language).keySet().stream()
                    .sorted(Comparator.comparingInt(String::length).reversed())
                    .map(SpokenAbbreviations::spaced)
                    .collect(Collectors.joining("|"));
            SCALE_PATTERNS.put(language, Pattern.compile(NUMBER + "(\\s?)((?iu:" + words + ")|[kKMmB])(\\.?)"
                    + WORD_END));
            PLURALS.put(language, PluralRules.forLocale(ULocale.forLanguageTag(pluralTag(language))));
        }

        UNIT_WORDS.put(Language.EN, Map.of(
                Unit.METRE, UnitWords.of(Gender.MASCULINE, "meter", "meters"),
                Unit.KILOMETRE, UnitWords.of(Gender.MASCULINE, "kilometer", "kilometers"),
                Unit.LIGHT_SECOND, UnitWords.of(Gender.MASCULINE, "light second", "light seconds"),
                Unit.LIGHT_YEAR, UnitWords.of(Gender.MASCULINE, "light year", "light years")));
        // WHY masculine for "Lichtjahr": German's neuter says "ein" too, which is all the gender changes here.
        UNIT_WORDS.put(Language.DE, Map.of(
                Unit.METRE, UnitWords.of(Gender.MASCULINE, "Meter", "Meter"),
                Unit.KILOMETRE, UnitWords.of(Gender.MASCULINE, "Kilometer", "Kilometer"),
                Unit.LIGHT_SECOND, UnitWords.of(Gender.FEMININE, "Lichtsekunde", "Lichtsekunden"),
                Unit.LIGHT_YEAR, UnitWords.of(Gender.MASCULINE, "Lichtjahr", "Lichtjahre")));
        // WHY no hyphen in "seconde lumière": the normalizer resolves hyphens before this runs, and one left here
        // could be read as "minus".
        UNIT_WORDS.put(Language.FR, Map.of(
                Unit.METRE, UnitWords.of(Gender.MASCULINE, "mètre", "mètres"),
                Unit.KILOMETRE, UnitWords.of(Gender.MASCULINE, "kilomètre", "kilomètres"),
                Unit.LIGHT_SECOND, UnitWords.of(Gender.FEMININE, "seconde lumière", "secondes lumière"),
                Unit.LIGHT_YEAR, UnitWords.of(Gender.FEMININE, "année lumière", "années lumière")));
        UNIT_WORDS.put(Language.ES, Map.of(
                Unit.METRE, UnitWords.of(Gender.MASCULINE, "metro", "metros"),
                Unit.KILOMETRE, UnitWords.of(Gender.MASCULINE, "kilómetro", "kilómetros"),
                Unit.LIGHT_SECOND, UnitWords.of(Gender.MASCULINE, "segundo luz", "segundos luz"),
                Unit.LIGHT_YEAR, UnitWords.of(Gender.MASCULINE, "año luz", "años luz")));
        UNIT_WORDS.put(Language.IT, Map.of(
                Unit.METRE, UnitWords.of(Gender.MASCULINE, "metro", "metri"),
                Unit.KILOMETRE, UnitWords.of(Gender.MASCULINE, "chilometro", "chilometri"),
                Unit.LIGHT_SECOND, UnitWords.of(Gender.MASCULINE, "secondo luce", "secondi luce"),
                Unit.LIGHT_YEAR, UnitWords.of(Gender.MASCULINE, "anno luce", "anni luce")));
        UNIT_WORDS.put(Language.PT, Map.of(
                Unit.METRE, UnitWords.of(Gender.MASCULINE, "metro", "metros"),
                Unit.KILOMETRE, UnitWords.of(Gender.MASCULINE, "quilómetro", "quilómetros"),
                Unit.LIGHT_SECOND, UnitWords.of(Gender.MASCULINE, "segundo luz", "segundos luz"),
                Unit.LIGHT_YEAR, UnitWords.of(Gender.MASCULINE, "ano luz", "anos luz")));
        UNIT_WORDS.put(Language.PTBZ, Map.of(
                Unit.METRE, UnitWords.of(Gender.MASCULINE, "metro", "metros"),
                Unit.KILOMETRE, UnitWords.of(Gender.MASCULINE, "quilômetro", "quilômetros"),
                Unit.LIGHT_SECOND, UnitWords.of(Gender.MASCULINE, "segundo luz", "segundos luz"),
                Unit.LIGHT_YEAR, UnitWords.of(Gender.MASCULINE, "ano luz", "anos luz")));
        // Russian, Ukrainian and Polish: after one, after two to four, after five and up, and after a fraction.
        UNIT_WORDS.put(Language.RU, Map.of(
                Unit.METRE, new UnitWords(Gender.MASCULINE, "метр", "метра", "метров", "метра"),
                Unit.KILOMETRE, new UnitWords(Gender.MASCULINE, "километр", "километра", "километров",
                        "километра"),
                Unit.LIGHT_SECOND, new UnitWords(Gender.FEMININE, "световая секунда", "световые секунды",
                        "световых секунд", "световой секунды"),
                Unit.LIGHT_YEAR, new UnitWords(Gender.MASCULINE, "световой год", "световых года", "световых лет",
                        "светового года")));
        UNIT_WORDS.put(Language.UK, Map.of(
                Unit.METRE, new UnitWords(Gender.MASCULINE, "метр", "метри", "метрів", "метра"),
                Unit.KILOMETRE, new UnitWords(Gender.MASCULINE, "кілометр", "кілометри", "кілометрів",
                        "кілометра"),
                Unit.LIGHT_SECOND, new UnitWords(Gender.FEMININE, "світлова секунда", "світлові секунди",
                        "світлових секунд", "світлової секунди"),
                Unit.LIGHT_YEAR, new UnitWords(Gender.MASCULINE, "світловий рік", "світлові роки", "світлових років",
                        "світлового року")));
        UNIT_WORDS.put(Language.PL, Map.of(
                Unit.METRE, new UnitWords(Gender.MASCULINE, "metr", "metry", "metrów", "metra"),
                Unit.KILOMETRE, new UnitWords(Gender.MASCULINE, "kilometr", "kilometry", "kilometrów",
                        "kilometra"),
                Unit.LIGHT_SECOND, new UnitWords(Gender.FEMININE, "sekunda świetlna", "sekundy świetlne",
                        "sekund świetlnych", "sekundy świetlnej"),
                Unit.LIGHT_YEAR, new UnitWords(Gender.MASCULINE, "rok świetlny", "lata świetlne", "lat świetlnych",
                        "roku świetlnego")));
    }

    private SpokenAbbreviations() {
    }

    /**
     * Scales first: "6.7m credits" is millions, and only then is a bare "m" a metre.
     */
    static String inWords(String text, Language language) {
        return unitsInWords(scaledAmountsAsWholeNumbers(text, language), language);
    }

    private static String scaledAmountsAsWholeNumbers(String text, Language language) {
        Matcher matcher = SCALE_PATTERNS.get(language).matcher(text);
        StringBuilder result = new StringBuilder();
        while (matcher.find()) {
            String after = text.substring(matcher.end());
            Long scale = scaleOf(matcher.group(4), matcher.group(3).isEmpty(), after, language);
            BigDecimal value = scale == null ? null : writtenValue(matcher.group(2), language);
            if (value == null) {
                matcher.appendReplacement(result, Matcher.quoteReplacement(matcher.group()));
                continue;
            }
            String whole = value.multiply(BigDecimal.valueOf(scale)).setScale(0, RoundingMode.HALF_UP)
                    .toPlainString();
            boolean dotEndsSentence = !matcher.group(5).isEmpty() && !DOT_CONTINUES.matcher(after).find();
            matcher.appendReplacement(result, Matcher.quoteReplacement(
                    matcher.group(1) + whole + (dotEndsSentence ? "." : "")));
        }
        matcher.appendTail(result);
        return result.toString();
    }

    /**
     * The multiplier the written scale names, or null where it is not one. WHY a single letter needs more: "2 B" is
     * a star, "5778 K" a temperature and "300 m" a distance, so a letter is a scale only run into its number ("6.7M",
     * "500k") or before credits, and "m" and "K" only before credits.
     */
    private static Long scaleOf(String written, boolean attached, String after, Language language) {
        Long single = SINGLE_LETTER_SCALES.get(written);
        if (single == null) {
            return SCALES.get(language).get(written.toLowerCase(Locale.ROOT).replaceAll("\\s+", " "));
        }
        boolean creditsFollow = CREDITS_FOLLOW.matcher(after).find();
        boolean creditsOnly = written.equals("m") || written.equals("K");
        return creditsFollow || (attached && !creditsOnly) ? single : null;
    }

    private static String unitsInWords(String text, Language language) {
        Matcher matcher = UNIT.matcher(text);
        StringBuilder result = new StringBuilder();
        while (matcher.find()) {
            String symbol = matcher.group(3);
            BigDecimal value = writtenValue(matcher.group(2), language);
            boolean minutes = (symbol.equals("m") || symbol.equals("м"))
                    && HOURS_BEFORE.matcher(text.substring(Math.max(0, matcher.start() - 8), matcher.start())).find();
            if (value == null || minutes) {
                matcher.appendReplacement(result, Matcher.quoteReplacement(matcher.group()));
                continue;
            }
            UnitWords words = UNIT_WORDS.get(language).get(Unit.of(symbol));
            matcher.appendReplacement(result, Matcher.quoteReplacement(
                    spokenMeasurement(matcher.group(1), matcher.group(2), value, words, language)));
        }
        matcher.appendTail(result);
        return result.toString();
    }

    /**
     * A whole count is spelled here, agreeing with its unit ("одна световая секунда", "un kilómetro"). A signed or
     * fractional one is left as digits for the number passes, which say the sign and the point.
     */
    private static String spokenMeasurement(String sign, String written, BigDecimal value, UnitWords words,
                                            Language language) {
        boolean whole = value.scale() <= 0;
        String form = words.form(PLURALS.get(language).select(value.doubleValue()));
        if (!sign.isEmpty() || !whole) {
            return sign + written + " " + form;
        }
        long count = value.longValueExact();
        String spelled = language == Language.IT
                ? NumberWords.ofCountWithItalianComponentSpaces(count, language, words.gender())
                : NumberWords.ofCount(count, language, words.gender());
        return spelled + " " + form;
    }

    /**
     * The value of a figure written with separators, or null if it is too long to be one. A separator is a thousands
     * group where nothing else explains it, as in {@code SupertonicTextNormalizer.groupedNumbersInWords}: two kinds
     * (the last is the point), one kind more than once, or a lone one before three digits that the language never
     * writes a point with (a comma in English, a dot in every other language).
     */
    static BigDecimal writtenValue(String written, Language language) {
        if (written.length() > 15) {
            return null;
        }
        int lastDot = written.lastIndexOf('.');
        int lastComma = written.lastIndexOf(',');
        String plain;
        if (lastDot >= 0 && lastComma >= 0) {
            int point = Math.max(lastDot, lastComma);
            plain = written.substring(0, point).replaceAll("[.,]", "") + "." + written.substring(point + 1);
        } else if (lastDot < 0 && lastComma < 0) {
            plain = written;
        } else {
            char separator = lastDot >= 0 ? '.' : ',';
            int at = Math.max(lastDot, lastComma);
            boolean once = written.indexOf(separator) == at;
            boolean groupSeparator = language == Language.EN ? separator == ',' : separator == '.';
            boolean grouping = !once
                    || (groupSeparator && written.length() - at - 1 == 3 && !written.startsWith("0"));
            plain = grouping
                    ? written.replace(String.valueOf(separator), "")
                    : written.replace(separator, '.');
        }
        return new BigDecimal(plain);
    }

    /**
     * A language's scale words, and "bn", which English writes and every language reads.
     */
    private static Map<String, Long> scales(Object... wordsAndValues) {
        Map<String, Long> scales = new LinkedHashMap<>();
        scales.put("bn", BILLION);
        for (int i = 0; i < wordsAndValues.length; i += 2) {
            scales.put((String) wordsAndValues[i], (Long) wordsAndValues[i + 1]);
        }
        return Map.copyOf(scales);
    }

    private static String spaced(String word) {
        return Pattern.quote(word).replace(" ", "\\E\\s+\\Q");
    }

    private static String pluralTag(Language language) {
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

    private enum Unit {
        METRE, KILOMETRE, LIGHT_SECOND, LIGHT_YEAR;

        static Unit of(String symbol) {
            return switch (symbol) {
                case "m", "м" -> METRE;
                case "km", "км" -> KILOMETRE;
                case "Ls", "LS", "ls" -> LIGHT_SECOND;
                default -> LIGHT_YEAR;
            };
        }
    }

    /**
     * A unit's word after one, after a few, after many, and after a fraction. Only Russian, Ukrainian and
     * Polish tell the last three apart.
     */
    private record UnitWords(Gender gender, String one, String few, String many, String fraction) {

        static UnitWords of(Gender gender, String one, String other) {
            return new UnitWords(gender, one, other, other, other);
        }

        String form(String pluralCategory) {
            return switch (pluralCategory) {
                case PluralRules.KEYWORD_ONE -> one;
                case PluralRules.KEYWORD_FEW -> few;
                case PluralRules.KEYWORD_MANY -> many;
                default -> fraction;
            };
        }
    }
}
