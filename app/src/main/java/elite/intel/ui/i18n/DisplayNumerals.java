package elite.intel.ui.i18n;

import com.ibm.icu.text.RuleBasedNumberFormat;
import com.ibm.icu.util.ULocale;
import elite.intel.i18n.Language;
import elite.intel.session.SystemSession;

import elite.intel.util.NumberWords;

import java.text.ParsePosition;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Puts the digits back into a line the commander <em>reads</em>, after it was spelled out for the voice.
 * <p>
 * Every figure the app speaks is spelled out in words before it reaches the TTS engine, because a number
 * handed over as digits is read through the engine's own locale and a group separator comes out as a decimal
 * point (see {@link elite.intel.util.NumberWords}). The chat log and the HUD overlay show that same sentence,
 * where the reverse is true: "one thousand two hundred twenty-four tonnes" is harder to take in at a glance
 * than "1,224 tonnes", and the commander asked for the figure they can read.
 * <p>
 * <b>Reading the words back.</b> The same CLDR rules that spell a number out will parse it back in, so this
 * needs no word list of its own and holds in all nine languages, including the forms a hand-written table
 * would miss: the compounds German and Italian run together, the twenties French counts in, the conjunctions
 * Portuguese puts between the parts, and the colloquial "twelve hundred twenty-four" the model may write
 * instead of the "one thousand two hundred twenty-four" it was given.
 * <p>
 * <b>What is left alone.</b> Spelled numbers are ordinary words as well as figures, so only a span that is
 * unambiguously a figure is converted:
 * <ul>
 *   <li>Values below {@value #SMALLEST_CONVERTED} stay words. "one of the systems", "no one answered" and
 *       "the second station" all parse as numbers and none of them is one; a threshold costs nothing but the
 *       small counts, which read perfectly well as words anyway - "four hours ago" is not improved by "4".</li>
 *   <li>A span that ends inside a word is dropped: "onerous" begins with "one" and "often" contains "ten".</li>
 *   <li>A run of digits is never touched, so a system name keeps its shape - Elite is full of them
 *       ("Col 285 Sector XY-Z c12-34"), and grouping the numbers inside one would corrupt it.</li>
 * </ul>
 * A fractional value is always converted whatever its size, because "one point zero two billion" is a figure
 * in any context, and it is how every large credit amount is spoken.
 * <p>
 * Display only. Nothing here reaches a TTS engine: the spoken text keeps its words.
 */
public final class DisplayNumerals {

    /**
     * Below this, a spelled number stays spelled. See the class notes: this is what keeps ordinary prose out
     * of the conversion.
     */
    static final int SMALLEST_CONVERTED = 100;

    /**
     * Parsing a rule set is not free, so one reader per language is built and shared.
     * {@link RuleBasedNumberFormat} is not thread safe and lines arrive on whatever thread the mouth is
     * running, so every read holds the instance's own lock.
     */
    private static final Map<Language, RuleBasedNumberFormat> READERS = new ConcurrentHashMap<>();

    /**
     * How many leading letters of a word are enough to tell it might begin a number. Three, so that the
     * languages that run a number into one word are still caught: German's "eintausendzweihundert..." has to
     * be recognised from "ein" even though the word for 1 on its own is "eins".
     */
    private static final int STEM = 3;

    /**
     * The stems any spelled number can begin with, per language, learned from the speller rather than listed
     * by hand. This is a filter, not a reader: it only decides whether a word is worth handing to ICU, and
     * a word that gets through and turns out to be prose is rejected there. Without it every word of every
     * line goes through a full parse, which on a long line costs seconds.
     */
    private static final Map<Language, Set<String>> NUMBER_STEMS = new ConcurrentHashMap<>();

    /**
     * Values whose spelling covers every word a number can start with: the units and teens, the tens, each
     * scale word, and a negative for languages that lead with their word for minus.
     */
    /**
     * The rule sets whose spellings a stem is learned from: every case and gender of the cardinal numbers.
     */
    private static final String CARDINAL_RULE_SETS = "%spellout-cardinal";

    private static final String ITALIAN_ELIDED = "centottant";
    private static final String ITALIAN_FULL = "centoottant";

    private static final Pattern PERCENT = Pattern.compile("(?i)(?:per|pour|por) c(?:i?ento|ent)(?!\\p{L})");

    /** The scale word that ends a text, in any case: "miliona" and "milionów" in "jeden przecinek trzy milionów". */
    private static final Pattern POLISH_SCALE_AT_END =
            Pattern.compile("(?iu)\\s+(?:tysiąc|tysięc|milion|miliard)\\p{L}*$");
    /** The "one" of "jeden milion": the reader knows the scale only on its own, as the speller writes it. */
    private static final Pattern POLISH_ONE_BEFORE_SCALE =
            Pattern.compile("(?iu)^jeden\\s+(?=(?:tysiąc|milion|miliard)(?!\\p{L}))");

    private static final long[] STEM_SEEDS = {
            -1, 0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16, 17, 18, 19,
            20, 30, 40, 50, 60, 70, 80, 90, 100, 101,
            200, 300, 400, 500, 600, 700, 800, 900, 1_000, 1_000_000, 1_000_000_000L};

    private DisplayNumerals() {
    }

    /**
     * The line as the commander should read it, in the language it was composed in: the session's.
     */
    public static String digits(String text) {
        return digits(text, SystemSession.getInstance().getLanguage());
    }

    /** The same for a line composed in {@code language}. */
    public static String digits(String text, Language language) {
        if (text == null || text.length() < 3) return text;
        RuleBasedNumberFormat reader = readerFor(language);
        String readable = withSpellersApostrophe(text, language);
        StringBuilder out = new StringBuilder(text.length());
        int index = 0;
        while (index < text.length()) {
            Figure figure = startsAWord(readable, index) && couldBeANumber(readable, index, language)
                    && !isPercentWord(readable, index)
                    ? readFigureAt(readable, index, reader)
                    : null;
            if (figure == null) {
                out.append(text.charAt(index++));
                continue;
            }
            out.append(figure.isScale() && endsWithDigitAndSpace(out)
                    ? text.substring(index, figure.end())
                    : figure.formatted(language));
            index = figure.end();
        }
        return out.toString();
    }

    /**
     * A spelled number found in the text: what it is worth, and where the words that spell it end.
     */
    private record Figure(Number value, int end) {

        /** A thousand, a million or a billion and nothing more. */
        boolean isScale() {
            double number = value.doubleValue();
            return number == 1e3 || number == 1e6 || number == 1e9;
        }

        String formatted(Language language) {
            double number = value.doubleValue();
            return number == Math.rint(number)
                    ? LocalizedNumbers.grouped((long) number, language)
                    : LocalizedNumbers.decimal(number, language);
        }
    }

    /**
     * Whether the line so far ends in a figure, which a scale word then belongs to: "1,3 miliona" and "5 mil" are one
     * amount each, and must not become "1,3 1 000 000" and "5 1.000".
     */
    private static boolean endsWithDigitAndSpace(StringBuilder line) {
        int last = line.length() - 1;
        while (last >= 0 && Character.isWhitespace(line.charAt(last))) last--;
        return last >= 0 && last < line.length() - 1 && Character.isDigit(line.charAt(last));
    }

    private static boolean startsAWord(String text, int index) {
        return Character.isLetter(text.charAt(index))            // digits keep whatever shape they came in
                && (index == 0 || !Character.isLetter(text.charAt(index - 1)));
    }

    /**
     * The text with the apostrophe the Ukrainian speller writes ("пʼять"), one character for one so positions still
     * match: people and models type either of the other two, and the reader knows neither.
     */
    private static String withSpellersApostrophe(String text, Language language) {
        return language == Language.UK ? text.replace('\'', '\u02BC').replace('\u2019', '\u02BC') : text;
    }

    /** "Cento" in "42 per cento" and "cent" in "42 pour cent" are half of the word for percent, not a hundred. */
    private static boolean isPercentWord(String text, int start) {
        int lead = text.lastIndexOf(' ', Math.max(0, start - 2)) + 1;
        return lead < start && PERCENT.matcher(text).region(lead, text.length()).lookingAt();
    }

    /**
     * Whether the word at this position is worth a parse. Cheap and deliberately generous: it lets through
     * "one" in "onerous" and "ten" in "tenders", which the parse then rejects.
     */
    private static boolean couldBeANumber(String text, int start, Language language) {
        int end = start;
        while (end < text.length() && end - start < STEM && Character.isLetter(text.charAt(end))) end++;
        return numberStems(language).contains(text.substring(start, end).toLowerCase(Locale.ROOT));
    }

    /**
     * WHY every cardinal rule set and not only the plain one: a number takes the case of the sentence in Russian
     * and Ukrainian, and the model writes "около ста шестидесяти трех миллионов". ICU parses that genitive, but a
     * stem learned from "сто" alone turned "ста" away, and the line read "ста 63 000 000" (Krondor, 2026-12-22).
     */
    private static Set<String> numberStems(Language language) {
        return NUMBER_STEMS.computeIfAbsent(language, key -> {
            Set<String> stems = new HashSet<>();
            for (long seed : STEM_SEEDS) {
                addStem(stems, NumberWords.of(seed, key));
            }
            RuleBasedNumberFormat reader = readerFor(key);
            synchronized (reader) {
                for (String ruleSet : reader.getRuleSetNames()) {
                    if (!ruleSet.startsWith(CARDINAL_RULE_SETS)) continue;
                    for (long seed : STEM_SEEDS) {
                        addStem(stems, reader.format(seed, ruleSet));
                    }
                }
            }
            return Set.copyOf(stems);
        });
    }

    private static void addStem(Set<String> stems, String spelledNumber) {
        String spelled = spelledNumber.toLowerCase(Locale.ROOT);
        int end = 0;
        while (end < spelled.length() && end < STEM && Character.isLetter(spelled.charAt(end))) end++;
        if (end > 0) stems.add(spelled.substring(0, end));
    }

    /**
     * The number starting at {@code start}, or null. One that runs on into the next word is read again up to that
     * word: "двадцять одиниць" (twenty units) is first taken for twenty-one, because "одиниць" begins like "один".
     */
    private static Figure readFigureAt(String text, int start, RuleBasedNumberFormat reader) {
        // WHY never past a digit: ICU reads "for 45.1" as forty and 45.1 more, and the line said 85.1 million.
        String readable = text.substring(0, nextDigit(text, start));
        while (true) {
            // WHY: Italian drops a vowel in 180 to 189 ("centottanta"), and the reader knows only the full form.
            String fromStart = readable.substring(start).replace(ITALIAN_ELIDED, ITALIAN_FULL);
            Matcher one = POLISH_ONE_BEFORE_SCALE.matcher(fromStart);
            int skipped = one.find() ? one.end() : 0;
            fromStart = fromStart.substring(skipped);
            ParsePosition position = new ParsePosition(0);
            Number value;
            synchronized (reader) {
                value = reader.parse(fromStart, position);
            }
            int end = start + skipped + fromStart.substring(0, position.getIndex()).replace(ITALIAN_FULL, ITALIAN_ELIDED).length();
            // ICU eats the space after the last word it read ("one point zero two " before "billion").
            while (end > start && Character.isWhitespace(text.charAt(end - 1))) end--;
            if (value == null || end <= start + skipped) return null;
            if (end < readable.length() && Character.isLetter(readable.charAt(end))) {
                int word = end;
                while (word > start && Character.isLetter(text.charAt(word - 1))) word--;
                if (word == start) return null; // "onerous", "often"
                readable = text.substring(0, word);
                continue;
            }

            double number = value.doubleValue();
            boolean whole = number == Math.rint(number);
            if (whole && Math.abs(number) < SMALLEST_CONVERTED) return null;
            if (!whole) {
                // WHY: ICU takes "milionów" in after a Polish decimal without counting it, and the line said 1.3
                // credits for 1.3 million.
                Matcher scale = POLISH_SCALE_AT_END.matcher(text.substring(start, end));
                if (scale.find()) end = start + scale.start();
            }

            return new Figure(value, end);
        }
    }

    private static int nextDigit(String text, int from) {
        int index = from;
        while (index < text.length() && !Character.isDigit(text.charAt(index))) index++;
        return index;
    }

    private static RuleBasedNumberFormat readerFor(Language language) {
        return READERS.computeIfAbsent(language, key -> {
            RuleBasedNumberFormat reader = new RuleBasedNumberFormat(
                    new ULocale(LocalizedNumbers.locale(key).toLanguageTag()), RuleBasedNumberFormat.SPELLOUT);
            // Lenient mode is not optional, however much it costs: strict parsing reads back only one value in
            // seven in German and two in seven in Italian, because it will not walk into a compound - it takes
            // "ein" out of "einhundert" and stops. It matches through a collator, which is why a word costs
            // about a millisecond and why nothing reaches it that the stem filter can rule out first.
            reader.setLenientParseMode(true);
            return reader;
        });
    }
}
