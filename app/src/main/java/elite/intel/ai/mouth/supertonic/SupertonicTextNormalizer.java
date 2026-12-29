package elite.intel.ai.mouth.supertonic;

import elite.intel.i18n.Language;
import elite.intel.util.NumberWords;
import elite.intel.util.SignedAndDecimalNumbers;
import elite.intel.util.StringUtls;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.LongStream;

/**
 * Makes text unambiguous for Supertonic's multilingual tokenizer.
 */
final class SupertonicTextNormalizer {

    // Long uppercase words are emphasis, not acronyms: "RIATTIVA" must stay one word.
    private static final Pattern UPPERCASE_ACRONYM = Pattern.compile("(?<![\\p{L}])([A-Z]{2,4})(?![\\p{L}])");
    // WHY only punctuation that ends a token: an apostrophe or hyphen joins the letter to a word ("I'm", "L'FSD",
    // "C'est", "A-rated"), and spelling it there breaks the word.
    private static final Pattern SINGLE_UPPERCASE_LETTER_BEFORE_PUNCTUATION =
            Pattern.compile("(?<![\\p{L}\\p{M}\\p{N}_])([A-Z])(?=[,.;:!?](?:\\s|$))");
    private static final Pattern ITALIAN_SINGLE_LETTER_WITHOUT_PUNCTUATION =
            Pattern.compile("(?<![-'’\\p{L}\\p{M}\\p{N}_])([A-Za-z])(?=\\s|$)");
    // A body's moon letters after its planet number, "6 a" or "2 c a", read once the number is words. WHY only
    // before a clause end: mid-sentence a lone letter after a number is as often a word ("cinque e mezzo",
    // "five a side"), and Supertonic swallows a lower case "a" that ends a sentence.
    private static final Pattern BODY_LETTERS_AFTER_NUMBER = Pattern.compile(
            "(?<![\\p{L}\\p{M}\\p{N}_])([\\p{L}\\p{M}-]+)((?:\\s+[a-z])+)(?=[,.;:!?](?:\\s|$)|$)");
    // Body numbers are small. The last word is the one that touches the letter ("vingt et un" ends in "un").
    private static final int LARGEST_BODY_NUMBER = 99;
    private static final Map<Language, Set<String>> NUMBER_WORDS = new ConcurrentHashMap<>();
    private static final String WORD_START = "(?<![\\p{L}\\p{M}\\p{N}_])";
    private static final String WORD_END = "(?![\\p{L}\\p{M}\\p{N}_])";
    private static final String ROMAN_II_TO_V = "III|IV|II|V";
    // WHY the written-out "mark" takes no I and an upper case numeral only: "mark I" and "mark v" are ordinary text.
    private static final Pattern MARK_NUMBER = Pattern.compile(WORD_START + "(?:"
            + "(?iu:(?:mk|мк)[.-]?\\s*(" + ROMAN_II_TO_V + "|I))"
            + "|(?iu:mark|марк)\\s+(" + ROMAN_II_TO_V + "))" + WORD_END);
    // WHY I needs no lower case word after it: "you are Elite I can help" is the pronoun, not the rank.
    private static final Pattern ELITE_RANK_NUMBER = Pattern.compile(
            WORD_START + "((?iu:elite|élite|elita|элита|еліта)\\s+)"
                    + "(" + ROMAN_II_TO_V + "|I(?!\\s+\\p{Ll}))" + WORD_END);
    // "°C", or "ºC" (the ordinal sign Spanish and Portuguese keyboards offer for it), with or without a space.
    private static final Pattern DEGREES_CELSIUS = Pattern.compile("\\s?[°º]\\s?C(?![\\p{L}\\p{N}])");
    private static final Pattern DEGREE_SIGN_BEFORE_WORD = Pattern.compile("°(?=[\\p{L}\\p{N}])");
    // A dash with space on both sides, which the model writes as a pause ("Surface temperature - 150").
    private static final Pattern DASH_AS_PAUSE = Pattern.compile("\\s+-+(?=\\s)");
    private static final Pattern REPEATED_COMMA = Pattern.compile(",(?:\\s*,)+");
    // A count before a unit symbol the voice would spell ("5 h" as "cinque acca"), with or without the space. WHY
    // matched while the count is still digits: one takes the singular ("un chilometro"), and only digits say it
    // was one. WHY lower case only: an upper case letter after a number is a code or a body, not a unit.
    // Lengths are said in every language, by SpokenAbbreviations.
    private static final Pattern ITALIAN_UNIT_AFTER_COUNT = Pattern.compile(
            "(?<![\\p{L}\\p{N}.,])([-−]?\\d+(?:[.,]\\d+)*)\\s?(h|min|s)(?![\\p{L}\\p{M}\\p{N}_])");
    // Each unit as {singular after "un", plural}. WHY "un'ora": "ora" is feminine and elides, as it is written.
    private static final Map<String, String[]> ITALIAN_UNIT_WORDS = Map.of(
            "h", new String[]{"un'ora", "ore"},
            "min", new String[]{"un minuto", "minuti"},
            "s", new String[]{"un secondo", "secondi"});
    private static final Map<String, String> ITALIAN_SPOKEN_REPLACEMENTS = Map.ofEntries(
            // WHY split: Supertonic misreads a verb with its pronoun attached. Apart, each keeps its own sound.
            Map.entry("riattivati", "riattiva ti"),
            Map.entry("svegliati", "sveglia ti"),
            Map.entry("ascoltami", "ascolta mi"),
            Map.entry("scegline", "scegli ne"),
            Map.entry("prenderti", "prender ti"),
            Map.entry("fermati", "ferma ti"),
            Map.entry("attivala", "attiva la"),
            Map.entry("lasciami", "lascia mi"),
            Map.entry("preparati", "prepara ti"),
            Map.entry("dimenticalo", "dimentica lo"),
            // WHY the accent: it marks the stress, which Supertonic otherwise puts on the wrong syllable.
            Map.entry("anomalie", "anomalìe"),
            Map.entry("nostalgia", "nostalgìa"),
            // WHY split: Supertonic stresses these on the wrong syllable. Cut where it falls, the stress lands right.
            Map.entry("bussola", "busso la"),
            Map.entry("trattino", "tra ttino"),
            Map.entry("transito", "transi to"),
            // WHY respelled: English words, which an Italian voice reads with Italian vowels.
            Map.entry("binding", "bai nding"),
            Map.entry("bindforge", "baindforge"),
            Map.entry("elite", "e lit"),
            Map.entry("princess", "prin ses"),
            // WHY expanded: an abbreviation the voice would otherwise spell or mumble.
            Map.entry("km", "chilometri"));
    // WHY: a wake word that ends the text gets a full stop, so it does not run into the next utterance. Inside a
    // sentence one would cut it in two, since SupertonicTTS splits on sentence-ending punctuation.
    private static final Set<String> ITALIAN_WAKE_WORDS = Set.of("riattivati", "svegliati", "ascoltami");
    private static final Pattern ITALIAN_SPOKEN_FIXES = Pattern.compile(
            "(?iu)(?<![\\p{L}\\p{M}])("
                    + ITALIAN_SPOKEN_REPLACEMENTS.keySet().stream()
                            .map(Pattern::quote)
                            .collect(Collectors.joining("|"))
                    + ")([,.!?;:]?)(?![\\p{L}\\p{M}])");
    private static final Pattern DECIMAL_WITH_UNIT = Pattern.compile(
            "(?<![\\p{L}\\p{N}])([-−]?\\d+[.,]\\d+)([A-Z])([,.;:!?])?(?![\\p{L}])");
    private static final Pattern COMMA_DECIMAL =
            Pattern.compile("(?<![\\p{L}\\p{N}.])([-−]?\\d+),(\\d+)(?![\\p{L}\\p{N}]|[.,]\\d)");
    // WHY: the model writes thousands either way round whatever the language ("1,234,567 crediti"), and
    // read as a decimal that is a thousand times too small. See groupedNumbersInWords for which are grouping.
    private static final Pattern GROUPED_NUMBER = Pattern.compile(
            "(?<![\\p{L}\\p{N}.,])([-−]?\\d{1,3})((?:([.,])\\d{3})(?:\\3\\d{3})*)(?:(?!\\3)[.,](\\d+))?"
                    + "(?![\\p{L}\\p{N}]|[.,]\\d)");
    // The space French, Russian, Ukrainian and Polish group thousands with, as MessageFormat writes it. An ordinary
    // space is left alone: two numbers may stand side by side.
    private static final Pattern GROUPING_SPACE = Pattern.compile("(?<=\\d)[\\u00A0\\u202F](?=\\d{3}(?!\\d))");
    // An Elite procedural name's tail, "XO-R b19-3" or "AA-A h0": spelled whole, so no letter is left bare.
    private static final Pattern SECTOR_CODE = Pattern.compile(
            "(?<![\\p{L}\\p{N}])([A-Z]{2})-([A-Z])\\s+([a-h])(\\d+)((?:-\\d+)?)(?![\\p{L}\\p{N}])");
    private static final Pattern LETTER_HYPHENATED_NUMBER =
            Pattern.compile("(?<![\\p{L}\\p{N}])([A-Za-z])(\\d+(?:-\\d+)+)(?![\\p{L}\\p{N}])");
    // A code of letters run into a number, "SRV1", "NG65", "d65", spelled letter by letter, in every language. WHY at
    // most four letters, as the acronym rule: a longer run ("version2") is a word, not a code.
    private static final Pattern LETTERS_NUMBER_CODE =
            Pattern.compile("(?<![\\p{L}\\p{N}])((?:[A-Z]{1,4}|[a-z]{1,4}))(\\d+)(?![\\p{L}\\p{N}])");
    private static final Map<Language, List<String>> LETTER_NAMES = Map.of(
            Language.EN, List.of("ay", "bee", "see", "dee", "ee", "eff", "gee", "aitch", "eye", "jay", "kay",
                    "ell", "em", "en", "oh", "pee", "cue", "ar", "ess", "tee", "you", "vee", "double you",
                    "ex", "why", "zee"),
            Language.DE, List.of("ah", "beh", "tseh", "deh", "eh", "eff", "geh", "hah", "ee", "jott", "kah",
                    "ell", "emm", "enn", "oh", "peh", "kuh", "err", "ess", "teh", "uh", "fau", "weh", "iks",
                    "ypsilon", "zett"),
            Language.FR, List.of("a", "bé", "cé", "dé", "e", "effe", "gé", "ache", "i", "ji", "ka", "elle",
                    "emme", "enne", "o", "pé", "ku", "erre", "esse", "té", "u", "vé", "double vé", "ixe",
                    "i grec", "zède"),
            Language.ES, List.of("a", "be", "ce", "de", "e", "efe", "ge", "hache", "i", "jota", "ka", "ele",
                    "eme", "ene", "o", "pe", "cu", "erre", "ese", "te", "u", "uve", "doble uve", "equis",
                    "ye", "zeta"),
            Language.IT, List.of("a", "bi", "ci", "di", "e", "effe", "gi", "acca", "i", "i lunga", "cappa",
                    "elle", "emme", "enne", "o", "pi", "cu", "erre", "esse", "ti", "u", "vi", "doppia vu",
                    // WHY "ix" and not "ics", the letter's written name: Supertonic reads "ics" as "isc", and "ix"
                    // comes out as the "ics" an Italian says.
                    "ix", "ipsilon", "zeta"),
            Language.PT, List.of("á", "bê", "cê", "dê", "é", "efe", "guê", "agá", "i", "jota", "capa", "ele",
                    "eme", "ene", "ó", "pê", "quê", "erre", "esse", "tê", "u", "vê", "duplo vê", "xis",
                    "i grego", "zê"),
            Language.PTBZ, List.of("á", "bê", "cê", "dê", "é", "efe", "gê", "agá", "i", "jota", "cá", "ele",
                    "eme", "ene", "ó", "pê", "quê", "erre", "esse", "tê", "u", "vê", "dáblio", "xis",
                    "ípsilon", "zê"),
            // Latin letters as a Russian or Ukrainian speaker names them when reading a code aloud.
            Language.RU, List.of("а", "бэ", "цэ", "дэ", "е", "эф", "гэ", "ха", "и", "йот", "ка", "эль",
                    "эм", "эн", "о", "пэ", "ку", "эр", "эс", "тэ", "у", "вэ", "дубль-вэ", "икс", "игрек", "зэт"),
            Language.UK, List.of("а", "бе", "це", "де", "е", "еф", "ге", "ха", "і", "йот", "ка", "ель",
                    "ем", "ен", "о", "пе", "ку", "ер", "ес", "те", "у", "ве", "дубль-ве", "ікс", "ігрек", "зет"),
            Language.PL, List.of("a", "be", "ce", "de", "e", "ef", "gie", "ha", "i", "jot", "ka", "el",
                    "em", "en", "o", "pe", "ku", "er", "es", "te", "u", "fał", "wu", "iks", "igrek", "zet"));

    private SupertonicTextNormalizer() {
    }

    static String normalize(String text, Language language) {
        // WHY before everything: "1 234 ls" was read as "one, two hundred thirty-four light seconds".
        String withWholeNumbers = GROUPING_SPACE.matcher(text).replaceAll("");
        String withDegrees = degreesInWords(withWholeNumbers, language);
        String withUnits = language == Language.IT ? italianUnitsInWords(withDegrees) : withDegrees;
        // WHY first: left as Roman numerals the acronym pass spells them ("eye eye eye"). As digits, the
        // whole-number pass below says them in the voice's language.
        String withMarkNumbers = markNumbersToSpokenForm(withUnits, language);
        String withEliteRanks = eliteRankNumeralsToDigits(withMarkNumbers);
        String withSectorCodes = sectorCodesInWords(withEliteRanks, language);
        String withSpokenCodes = letterHyphenatedNumbersInWords(withSectorCodes, language);
        // WHY here: Supertonic can read a hyphen as "minus". The codes above have said their dashes as words, the
        // number passes below say a sign as "minus", and a hyphen joining two words or numbers, or standing as a
        // pause, is gone before they run.
        String withHyphensResolved = StringUtls.joiningHyphensAsSpaces(dashPausesAsCommas(withSpokenCodes));
        // WHY after the hyphens: the number words it writes keep ICU's hyphens ("vingt-et-un"), as the passes below do.
        String withAbbreviations = SpokenAbbreviations.inWords(withHyphensResolved, language);
        String withLettersNumberCodes = lettersNumberCodesInWords(withAbbreviations, language);
        String withGroupedNumbers = groupedNumbersInWords(withLettersNumberCodes, language);
        String withDecimalUnits = decimalUnitsInWords(withGroupedNumbers, language);
        String spoken = numbersInWords(
                commaDecimalsInWords(withDecimalUnits, language),
                language, true);
        String withAcronyms = acronymsInWords(spoken, language);
        String withItalianFixes = language == Language.IT
                ? italianSpokenFixes(withAcronyms)
                : withAcronyms;
        String withBodyLetters = bodyLettersAfterNumbers(withItalianFixes, language);
        String withItalianSingleLetters = italianSingleLettersInWords(withBodyLetters, language);
        return singleUppercaseLettersBeforePunctuation(withItalianSingleLetters, language);
    }

    private static String numbersInWords(String text, Language language, boolean includeWholeNumbers) {
        if (language == Language.IT) {
            return includeWholeNumbers
                    ? SignedAndDecimalNumbers.inWordsIncludingWholeNumbersWithItalianComponentSpaces(text, language)
                    : SignedAndDecimalNumbers.inWordsWithItalianComponentSpaces(text, language);
        }
        return includeWholeNumbers
                ? SignedAndDecimalNumbers.inWordsIncludingWholeNumbers(text, language)
                : SignedAndDecimalNumbers.inWords(text, language);
    }

    /**
     * "°C" said in the voice's language, and any other degree sign dropped, as the sanitizer used to drop them all.
     */
    private static String degreesInWords(String text, Language language) {
        String withCelsius = DEGREES_CELSIUS.matcher(text).replaceAll(Matcher.quoteReplacement(" " + celsius(language)));
        return DEGREE_SIGN_BEFORE_WORD.matcher(withCelsius).replaceAll(" ").replace("°", "");
    }

    /**
     * WHY these words: each is said the same whatever the number. Russian, Ukrainian and Polish name the scale ("по
     * Цельсию") because their word for degrees changes with the number before it.
     */
    private static String celsius(Language language) {
        return switch (language) {
            case EN -> "degrees Celsius";
            case DE -> "Grad Celsius";
            case FR -> "degrés Celsius";
            case ES -> "grados Celsius";
            case IT -> "gradi Celsius";
            case PT, PTBZ -> "graus Celsius";
            case RU -> "по Цельсию";
            case UK -> "за Цельсієм";
            case PL -> "w skali Celsjusza";
        };
    }

    private static String dashPausesAsCommas(String text) {
        return REPEATED_COMMA.matcher(DASH_AS_PAUSE.matcher(text).replaceAll(",")).replaceAll(",");
    }

    private static String bodyLettersAfterNumbers(String text, Language language) {
        Matcher matcher = BODY_LETTERS_AFTER_NUMBER.matcher(text);
        StringBuffer result = new StringBuffer();
        Set<String> numberWords = numberWords(language);
        while (matcher.find()) {
            if (!numberWords.contains(matcher.group(1).toLowerCase(Locale.ROOT))) {
                matcher.appendReplacement(result, Matcher.quoteReplacement(matcher.group()));
                continue;
            }
            StringBuilder spoken = new StringBuilder(matcher.group(1));
            for (String letter : matcher.group(2).trim().split("\\s+")) {
                spoken.append(' ').append(letterName(Character.toUpperCase(letter.charAt(0)), language));
            }
            matcher.appendReplacement(result, Matcher.quoteReplacement(spoken.toString()));
        }
        matcher.appendTail(result);
        return result.toString();
    }

    private static Set<String> numberWords(Language language) {
        return NUMBER_WORDS.computeIfAbsent(language, lang -> LongStream.rangeClosed(0, LARGEST_BODY_NUMBER)
                .mapToObj(n -> NumberWords.of(n, lang).toLowerCase(Locale.ROOT))
                .map(spelled -> spelled.substring(spelled.lastIndexOf(' ') + 1))
                .collect(Collectors.toUnmodifiableSet()));
    }

    private static String acronymsInWords(String text, Language language) {
        Matcher matcher = UPPERCASE_ACRONYM.matcher(text);
        StringBuffer result = new StringBuffer();
        while (matcher.find()) {
            matcher.appendReplacement(result, Matcher.quoteReplacement(spokenLetters(matcher.group(1), language)));
        }
        matcher.appendTail(result);
        return result.toString();
    }

    /**
     * "5 h" as "5 ore" and "1 km" as "un chilometro", so the number pass says the count and the voice says the unit
     * as a word rather than spelling its symbol.
     */
    private static String italianUnitsInWords(String text) {
        Matcher matcher = ITALIAN_UNIT_AFTER_COUNT.matcher(text);
        StringBuffer result = new StringBuffer();
        while (matcher.find()) {
            String count = matcher.group(1);
            String[] words = ITALIAN_UNIT_WORDS.get(matcher.group(2));
            String spoken = count.equals("1") ? words[0] : count + " " + words[1];
            matcher.appendReplacement(result, Matcher.quoteReplacement(spoken));
        }
        matcher.appendTail(result);
        return result.toString();
    }

    private static String italianSpokenFixes(String text) {
        Matcher matcher = ITALIAN_SPOKEN_FIXES.matcher(text);
        StringBuffer result = new StringBuffer();
        while (matcher.find()) {
            String written = matcher.group(1);
            String word = written.toLowerCase(Locale.ROOT);
            String spelling = ITALIAN_SPOKEN_REPLACEMENTS.get(word);
            if (Character.isUpperCase(written.charAt(0))) {
                spelling = Character.toUpperCase(spelling.charAt(0)) + spelling.substring(1);
            }
            String punctuation = matcher.group(2);
            boolean endsText = text.substring(matcher.end()).isBlank();
            if (punctuation.isEmpty() && endsText && ITALIAN_WAKE_WORDS.contains(word)) {
                punctuation = ".";
            }
            matcher.appendReplacement(result, Matcher.quoteReplacement(spelling + punctuation));
        }
        matcher.appendTail(result);
        return result.toString();
    }

    private static String italianSingleLettersInWords(String text, Language language) {
        if (language != Language.IT) {
            return text;
        }
        Matcher matcher = ITALIAN_SINGLE_LETTER_WITHOUT_PUNCTUATION.matcher(text);
        StringBuffer result = new StringBuffer();
        while (matcher.find()) {
            matcher.appendReplacement(result, Matcher.quoteReplacement(
                    letterName(Character.toUpperCase(matcher.group(1).charAt(0)), Language.IT)));
        }
        matcher.appendTail(result);
        return result.toString();
    }

    private static String singleUppercaseLettersBeforePunctuation(String text, Language language) {
        Matcher matcher = SINGLE_UPPERCASE_LETTER_BEFORE_PUNCTUATION.matcher(text);
        StringBuffer result = new StringBuffer();
        while (matcher.find()) {
            matcher.appendReplacement(result, Matcher.quoteReplacement(
                    letterName(matcher.group(1).charAt(0), language)));
        }
        matcher.appendTail(result);
        return result.toString();
    }

    private static String markNumbersToSpokenForm(String text, Language language) {
        Matcher matcher = MARK_NUMBER.matcher(text);
        StringBuffer result = new StringBuffer();
        while (matcher.find()) {
            String numeral = matcher.group(1) != null ? matcher.group(1) : matcher.group(2);
            matcher.appendReplacement(result, Matcher.quoteReplacement(
                    markWord(language) + " " + romanNumeralToDigit(numeral)));
        }
        matcher.appendTail(result);
        return result.toString();
    }

    private static String eliteRankNumeralsToDigits(String text) {
        Matcher matcher = ELITE_RANK_NUMBER.matcher(text);
        StringBuffer result = new StringBuffer();
        while (matcher.find()) {
            matcher.appendReplacement(result, Matcher.quoteReplacement(matcher.group(1) + romanNumeralToDigit(matcher.group(2))));
        }
        matcher.appendTail(result);
        return result.toString();
    }

    private static String romanNumeralToDigit(String roman) {
        return switch (roman.toUpperCase(Locale.ROOT)) {
            case "I" -> "1";
            case "II" -> "2";
            case "III" -> "3";
            case "IV" -> "4";
            case "V" -> "5";
            default -> throw new IllegalStateException("Unexpected Roman numeral: " + roman);
        };
    }

    private static String markWord(Language language) {
        return switch (language) {
            case EN, FR, ES, IT, PT, PTBZ, PL -> "mark";
            case DE -> "Mark";
            case RU, UK -> "марк";
        };
    }

    private static String commaDecimalsInWords(String text, Language language) {
        if (language == Language.EN) {
            return text;
        }
        Matcher matcher = COMMA_DECIMAL.matcher(text);
        StringBuffer result = new StringBuffer();
        while (matcher.find()) {
            String decimal = matcher.group(1).replace(".", "") + "." + matcher.group(2);
            matcher.appendReplacement(result, Matcher.quoteReplacement(
                    numbersInWords(decimal, language, true)));
        }
        matcher.appendTail(result);
        return result.toString();
    }

    /**
     * Thousands groups, read as one whole number. A separator is grouping when nothing else can explain it:
     * two or more groups ("1.234.567"), a fraction after the other separator ("1,234.5", "1.234,56"), or the
     * separator the language never writes a decimal with: a comma in English, a dot in every other language
     * ("1.000 crediti" is a thousand, not "uno"; Italian tester, 2026-12-14). Every other language here writes a
     * decimal comma. A lone group after a zero ("0.001") cannot be thousands and is left to the decimal passes,
     * and so is a lone comma group outside English ("135,234").
     */
    private static String groupedNumbersInWords(String text, Language language) {
        Matcher matcher = GROUPED_NUMBER.matcher(text);
        StringBuffer result = new StringBuffer();
        while (matcher.find()) {
            String separator = matcher.group(3);
            String groups = matcher.group(2);
            String fraction = matcher.group(4);
            int groupCount = groups.length() / ",234".length();
            boolean grouping = groupCount > 1 || fraction != null
                    || (language == Language.EN && separator.equals(","))
                    || (language != Language.EN && separator.equals(".") && !matcher.group(1).matches("[-−]?0"));
            if (!grouping) {
                matcher.appendReplacement(result, Matcher.quoteReplacement(matcher.group()));
                continue;
            }
            String whole = matcher.group(1) + groups.replace(separator, "");
            String number = fraction == null ? whole : whole + "." + fraction;
            matcher.appendReplacement(result, Matcher.quoteReplacement(
                    numbersInWords(number, language, true)));
        }
        matcher.appendTail(result);
        return result.toString();
    }

    private static String sectorCodesInWords(String text, Language language) {
        Matcher matcher = SECTOR_CODE.matcher(text);
        StringBuffer result = new StringBuffer();
        String hyphenName = hyphenName(language);
        while (matcher.find()) {
            StringBuilder spokenCode = new StringBuilder()
                    .append(spokenLetters(matcher.group(1), language))
                    .append(' ').append(hyphenName).append(' ')
                    .append(spokenLetters(matcher.group(2), language))
                    .append(' ').append(letterName(Character.toUpperCase(matcher.group(3).charAt(0)), language))
                    .append(' ').append(numbersInWords(matcher.group(4), language, true));
            if (!matcher.group(5).isEmpty()) {
                spokenCode.append(' ').append(hyphenName).append(' ')
                        .append(numbersInWords(matcher.group(5).substring(1), language, true));
            }
            matcher.appendReplacement(result, Matcher.quoteReplacement(spokenCode.toString()));
        }
        matcher.appendTail(result);
        return result.toString();
    }

    private static String spokenLetters(String letters, Language language) {
        StringBuilder spoken = new StringBuilder();
        for (int i = 0; i < letters.length(); i++) {
            if (i > 0) {
                spoken.append(' ');
            }
            spoken.append(letterName(letters.charAt(i), language));
        }
        return spoken.toString();
    }

    private static String letterHyphenatedNumbersInWords(String text, Language language) {
        Matcher matcher = LETTER_HYPHENATED_NUMBER.matcher(text);
        StringBuffer result = new StringBuffer();
        String hyphenName = hyphenName(language);
        while (matcher.find()) {
            StringBuilder spokenCode = new StringBuilder()
                    .append(letterName(Character.toUpperCase(matcher.group(1).charAt(0)), language));
            String[] numberGroups = matcher.group(2).split("-");
            for (int i = 0; i < numberGroups.length; i++) {
                spokenCode.append(' ');
                if (i > 0) {
                    spokenCode.append(hyphenName).append(' ');
                }
                spokenCode.append(numbersInWords(numberGroups[i], language, true));
            }
            matcher.appendReplacement(result, Matcher.quoteReplacement(spokenCode.toString()));
        }
        matcher.appendTail(result);
        return result.toString();
    }

    private static String lettersNumberCodesInWords(String text, Language language) {
        Matcher matcher = LETTERS_NUMBER_CODE.matcher(text);
        StringBuffer result = new StringBuffer();
        while (matcher.find()) {
            String letters = matcher.group(1).toUpperCase(Locale.ROOT);
            String spokenCode = spokenLetters(letters, language)
                    + " " + codeNumberInWords(matcher.group(2), language);
            matcher.appendReplacement(result, Matcher.quoteReplacement(spokenCode));
        }
        matcher.appendTail(result);
        return result.toString();
    }

    private static String codeNumberInWords(String number, Language language) {
        return numbersInWords(number, language, true);
    }

    private static String hyphenName(Language language) {
        return switch (language) {
            case EN -> "dash";
            case DE -> "Bindestrich";
            case FR -> "tiret";
            case ES -> "guion";
            case IT -> "trattino";
            case PT, PTBZ -> "hífen";
            case RU -> "дефис";
            case UK -> "дефіс";
            case PL -> "kreska";
        };
    }

    private static String decimalUnitsInWords(String text, Language language) {
        Matcher matcher = DECIMAL_WITH_UNIT.matcher(text);
        StringBuffer result = new StringBuffer();
        while (matcher.find()) {
            String number = spokenMeasurement(matcher.group(1), language);
            String punctuation = matcher.group(3) == null ? "" : matcher.group(3);
            matcher.appendReplacement(result, Matcher.quoteReplacement(
                    number + " " + letterName(matcher.group(2).charAt(0), language) + punctuation));
        }
        matcher.appendTail(result);
        return result.toString();
    }

    private static String spokenMeasurement(String value, Language language) {
        String normalizedValue = value.replace(',', '.');
        return numbersInWords(normalizedValue, language, false);
    }

    private static String letterName(char letter, Language language) {
        List<String> names = LETTER_NAMES.get(language);
        int index = letter - 'A';
        return names == null || index < 0 || index >= names.size()
                ? String.valueOf(letter)
                : names.get(index);
    }
}
