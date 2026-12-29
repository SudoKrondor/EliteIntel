package elite.intel.ai.brain.vega.mind;

import elite.intel.i18n.Language;
import elite.intel.ui.i18n.DisplayNumerals;
import elite.intel.util.NumberWords;

import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * Whether a model's rewording of an announcement still carries what the commander acts on: the same figures, the same
 * names, and no story around them.
 * <p>
 * WHY checked and not only asked for: a small local model swaps two digits, translates a ship's name or invents a
 * deadline now and then however firmly the prompt forbids it. What a sentence means is beyond this check; only the
 * prompt guards that.
 */
final class RewordingCheck {

    /** How much longer than the line a rewording may be, in words: room for one remark, not for a second subject. */
    private static final int EXTRA_WORDS = 25;

    /** A thousands separator: between digits, with exactly three digits after it. */
    private static final Pattern GROUPING = Pattern.compile("(?<=\\d)[., \\u00A0\\u202F'\\u2019](?=\\d{3}(?!\\d))");
    /** A decimal separator, which a translation turns from a point into a comma or back. */
    private static final Pattern DECIMAL = Pattern.compile("(?<=\\d)[.,](?=\\d)");
    private static final Pattern FIGURE = Pattern.compile("\\d+");

    /** {@link DisplayNumerals} reads everything from a hundred up; below that a number may be a digit or a word. */
    private static final int SMALLEST_READ_ELSEWHERE = 100;
    private static final Map<Language, SmallNumbers> SMALL_NUMBERS = new ConcurrentHashMap<>();

    private final String line;
    private final List<String> names;
    private final Language language;

    /**
     * @param names proper names; those that are in {@code line} must come back letter for letter
     */
    RewordingCheck(String line, List<String> names, Language language) {
        this.line = DisplayNumerals.digits(line, language);
        this.names = names.stream().filter(name -> containsIgnoringCase(this.line, name)).toList();
        this.language = language;
    }

    /**
     * The line as the model is to be given it, its large figures in digits. WHY: a model copies "287,000" and
     * recalculates "zweihundertsiebenundachtzigtausend", often wrongly.
     */
    String lineForModel() {
        return line;
    }

    /** What is wrong with {@code reworded}, or empty when it may be spoken. */
    Optional<String> problemWith(String reworded) {
        for (String name : names) {
            if (!containsIgnoringCase(reworded, name)) return Optional.of("name lost: " + name);
        }
        Figures before = figuresOf(line);
        Figures after = figuresOf(DisplayNumerals.digits(reworded, language));
        if (!after.mayHold(before)) return Optional.of("figure lost");
        if (!before.mayHold(after)) return Optional.of("figure added");
        if (reworded.indexOf('[') >= 0 && line.indexOf('[') < 0) return Optional.of("placeholder");
        if (words(reworded) > 2 * words(line) + EXTRA_WORDS) return Optional.of("too long");
        return Optional.empty();
    }

    private static boolean containsIgnoringCase(String text, String name) {
        return text.toLowerCase(Locale.ROOT).contains(name.toLowerCase(Locale.ROOT));
    }

    private static int words(String text) {
        return text.strip().split("\\s+").length;
    }

    /**
     * The figures of a text.
     *
     * @param certain  written in digits, or in a word that can only be a number
     * @param possible those, and the numbers whose word also means something else
     */
    private record Figures(Set<String> certain, Set<String> possible) {
        boolean mayHold(Figures other) {
            return possible.containsAll(other.certain);
        }
    }

    private Figures figuresOf(String text) {
        String rest = text;
        // Longest first, so a system's name inside a body's does not leave the body's tail behind.
        for (String name : names.stream().sorted(Comparator.comparingInt(String::length).reversed()).toList()) {
            rest = Pattern.compile(Pattern.quote(name), Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE)
                    .matcher(rest).replaceAll(" ");
        }
        Set<String> certain = new HashSet<>();
        Set<String> ambiguous = new HashSet<>();
        Matcher digits = FIGURE.matcher(DECIMAL.matcher(GROUPING.matcher(rest).replaceAll("")).replaceAll(""));
        while (digits.find()) certain.add(digits.group());
        SMALL_NUMBERS.computeIfAbsent(language, SmallNumbers::of).collect(rest, certain, ambiguous);
        Set<String> possible = new HashSet<>(certain);
        possible.addAll(ambiguous);
        return new Figures(certain, possible);
    }

    /** The spelled numbers below {@value #SMALLEST_READ_ELSEWHERE} of one language, in every case and gender. */
    private record SmallNumbers(Map<String, Integer> values, Pattern anyOfThem, Set<Integer> ambiguous) {

        static SmallNumbers of(Language language) {
            Map<String, Integer> values = new HashMap<>();
            for (int number = 1; number < SMALLEST_READ_ELSEWHERE; number++) {
                for (String spelling : NumberWords.spellings(number, language)) {
                    values.putIfAbsent(plain(spelling), number);
                }
            }
            // Longest first, so "thirty-two" is not read as "thirty".
            String alternatives = values.keySet().stream()
                    .sorted(Comparator.comparingInt(String::length).reversed())
                    .map(Pattern::quote)
                    .collect(Collectors.joining("|"));
            return new SmallNumbers(Map.copyOf(values),
                    Pattern.compile("(?<![\\p{L}\\d])(?:" + alternatives + ")(?![\\p{L}\\d])"),
                    alsoOrdinaryWords(language));
        }

        /** "One" is an article in most of our languages, "sei" is Italian for "you are" and "neuf" French for "new". */
        private static Set<Integer> alsoOrdinaryWords(Language language) {
            return switch (language) {
                case IT -> Set.of(1, 6);
                case FR -> Set.of(1, 9);
                default -> Set.of(1);
            };
        }

        void collect(String text, Set<String> certain, Set<String> maybe) {
            Matcher spelled = anyOfThem.matcher(plain(text));
            while (spelled.find()) {
                int number = values.get(spelled.group());
                (ambiguous.contains(number) ? maybe : certain).add(String.valueOf(number));
            }
        }

        /** Lower case, with one kind of apostrophe and spaces for hyphens: "п'ять" is written with three of them. */
        private static String plain(String text) {
            return text.toLowerCase(Locale.ROOT).replaceAll("[\\u02BC\\u2019]", "'").replaceAll("[-\\u2010\\u2011]", " ");
        }
    }
}
