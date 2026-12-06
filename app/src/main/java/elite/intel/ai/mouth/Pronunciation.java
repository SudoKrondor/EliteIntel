package elite.intel.ai.mouth;

import elite.intel.i18n.Language;

import java.text.Normalizer;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.regex.Pattern;

/**
 * One word the commander wants the local voice to say differently, in one voice language: {@code written} as it
 * reaches the voice, {@code spoken} as it should be said. Applied by {@link PronunciationList}; the rules are in
 * {@code docs/PRONUNCIATION.md}.
 * <p>
 * Both texts hold only what {@link #isTypable} allows, cleaned by {@link #clean}, so nothing in them can act on the
 * speech pipeline: no sentence end, no Markdown, no emote tag.
 */
public record Pronunciation(Language language, String written, String spoken) {

    public static final int MAX_WORD_LENGTH = 60;
    public static final int MAX_RESPELLING_LENGTH = 120;

    /**
     * Why a word and its respelling cannot be saved, once cleaned.
     */
    public enum Problem {
        NO_LETTER_IN_WORD, NO_LETTER_IN_RESPELLING
    }

    // WHY these: the characters the wake and sleep words keep (VoiceGateWords), and the curly apostrophes the
    // LLM writes, which clean() straightens.
    private static final String TYPABLE_CHARACTERS = "\\p{L}\\p{N}\\p{M}'‘’ʼ\\- ";
    private static final Pattern TYPABLE = Pattern.compile("[" + TYPABLE_CHARACTERS + "]");
    private static final Pattern NOT_TYPABLE = Pattern.compile("[^" + TYPABLE_CHARACTERS + "]");
    private static final Pattern CURLY_APOSTROPHE = Pattern.compile("[‘’ʼ]");
    private static final Pattern RUNS_OF_SPACE = Pattern.compile(" {2,}");
    // WHY the hyphens: one at either end of a respelling would reach the voice with a space on one side only, the
    // one form of hyphen the normalizer leaves alone, and Supertonic can read a bare hyphen as "minus".
    private static final Pattern SPACES_AND_HYPHENS_AT_THE_ENDS = Pattern.compile("^[ -]+|[ -]+$");
    private static final Pattern WORD_SEPARATOR = Pattern.compile("[\\s-]+");
    private static final Pattern LETTER = Pattern.compile("\\p{L}");

    public Pronunciation {
        Objects.requireNonNull(language, "language");
        requireClean(written, "word");
        requireClean(spoken, "respelling");
        problemWith(written, spoken).ifPresent(problem -> {
            throw new IllegalArgumentException(problem + ": \"" + written + "\" -> \"" + spoken + "\"");
        });
        if (written.length() > MAX_WORD_LENGTH) {
            throw new IllegalArgumentException("Word longer than " + MAX_WORD_LENGTH + ": " + written);
        }
        if (spoken.length() > MAX_RESPELLING_LENGTH) {
            throw new IllegalArgumentException("Respelling longer than " + MAX_RESPELLING_LENGTH + ": " + spoken);
        }
    }

    /**
     * The entry for {@code written} and {@code spoken} as the commander typed them, each {@link #clean cleaned}.
     *
     * @throws IllegalArgumentException when {@link #problemWith} names a problem, or a text is over its limit
     */
    public static Pronunciation of(Language language, String written, String spoken) {
        return new Pronunciation(language, clean(written), clean(spoken));
    }

    /**
     * What stops the two texts, once cleaned, from being an entry - or nothing.
     */
    public static Optional<Problem> problemWith(String written, String spoken) {
        if (!hasLetter(written)) return Optional.of(Problem.NO_LETTER_IN_WORD);
        if (!hasLetter(spoken)) return Optional.of(Problem.NO_LETTER_IN_RESPELLING);
        return Optional.empty();
    }

    /**
     * Whether the text, once {@link #clean cleaned}, holds a letter, as a word and its respelling each must.
     */
    public static boolean hasLetter(String text) {
        return LETTER.matcher(clean(text)).find();
    }

    /**
     * Whether a character may be typed into an entry: a letter, digit or mark, an apostrophe, a hyphen or a space.
     */
    public static boolean isTypable(int codePoint) {
        return TYPABLE.matcher(Character.toString(codePoint)).matches();
    }

    /**
     * The text in Unicode NFC, with its apostrophes straight, every character that cannot be typed turned into a
     * space, runs of spaces made one, and the spaces and hyphens at either end dropped.
     */
    public static String clean(String text) {
        if (text == null) return "";
        String composed = Normalizer.normalize(text, Normalizer.Form.NFC);
        String straight = CURLY_APOSTROPHE.matcher(composed).replaceAll("'");
        String typable = NOT_TYPABLE.matcher(straight).replaceAll(" ");
        String singleSpaced = RUNS_OF_SPACE.matcher(typable).replaceAll(" ");
        return SPACES_AND_HYPHENS_AT_THE_ENDS.matcher(singleSpaced).replaceAll("");
    }

    /**
     * The word as the list tells entries apart: lower case, a hyphen counted as a space.
     */
    public String key() {
        return keyOf(written);
    }

    /**
     * The {@link #key} an entry for {@code written}, as the commander typed it, would have.
     */
    public static String keyOf(String written) {
        return String.join(" ", wordsOf(clean(written).toLowerCase(Locale.ROOT)));
    }

    /**
     * The words of the written form, split where a space or hyphen separates them.
     */
    String[] writtenWords() {
        return wordsOf(written);
    }

    /**
     * What the voice is handed in place of {@code asWritten}, the text this entry was found as: the respelling in
     * lower case, its first letter raised when {@code asWritten} began with a capital.
     * <p>
     * WHY lower case: Supertonic spells out two to four capitals in a row, so a respelling written "ak-EN-ar"
     * would be read "ak ee en ar".
     */
    public String spokenAs(String asWritten) {
        String lower = spoken.toLowerCase(Locale.ROOT);
        if (asWritten.isEmpty() || !Character.isUpperCase(asWritten.codePointAt(0))) return lower;
        int first = lower.codePointAt(0);
        return new StringBuilder(lower.length())
                .appendCodePoint(Character.toUpperCase(first))
                .append(lower, Character.charCount(first), lower.length())
                .toString();
    }

    private static String[] wordsOf(String text) {
        return WORD_SEPARATOR.split(text);
    }

    private static void requireClean(String text, String what) {
        Objects.requireNonNull(text, what);
        if (!text.equals(clean(text))) {
            throw new IllegalArgumentException("The " + what + " was not cleaned: \"" + text + "\"");
        }
    }
}
