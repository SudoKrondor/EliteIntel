package elite.intel.ai.mouth;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * One voice language's {@link Pronunciation}s, and the respelling of a text by them. Immutable, so the speech
 * thread can use one while the dialog makes the next.
 * <p>
 * The matching rules are in {@code docs/PRONUNCIATION.md}: whole words, any capitals, a hyphen and a space alike,
 * never inside an emote tag, the longest entry first, one pass.
 */
public final class PronunciationList {

    public static final PronunciationList EMPTY = new PronunciationList(List.of());

    // WHY the angle brackets: a word inside an emote tag ("<laugh>") is an instruction to the voice, not a word.
    private static final String WORD_START = "(?<![\\p{L}\\p{M}\\p{N}_<])";
    private static final String WORD_END = "(?![\\p{L}\\p{M}\\p{N}_>])";
    private static final String SEPARATOR = "[\\s-]+";
    private static final String APOSTROPHE = "['‘’ʼ]";

    private final List<Pronunciation> entries;
    /**
     * The entries in the order the pattern tries them, longest word first: capturing group {@code i + 1} is
     * entry {@code i}.
     */
    private final List<Pronunciation> longestFirst;
    private final Pattern pattern;

    /**
     * @throws IllegalArgumentException when two entries are for the same word
     */
    public PronunciationList(List<Pronunciation> entries) {
        requireOneEntryPerWord(entries);
        this.entries = entries.stream()
                .sorted(Comparator.comparing(Pronunciation::written, String.CASE_INSENSITIVE_ORDER))
                .toList();
        this.longestFirst = entries.stream()
                .sorted(Comparator.comparingInt((Pronunciation entry) -> entry.key().length()).reversed())
                .toList();
        this.pattern = longestFirst.isEmpty() ? null : compile(longestFirst);
    }

    /**
     * The entries, by word, ignoring capitals.
     */
    public List<Pronunciation> entries() {
        return entries;
    }

    /**
     * One word of a text the list matched: as the text had it, and as the voice was given it.
     */
    public record Change(String found, String spoken) {
    }

    /**
     * A text respelled, and the words of it the list matched, in the order they came.
     */
    public record Respelling(String text, List<Change> changes) {

        public Respelling {
            changes = List.copyOf(changes);
        }

        public boolean changed() {
            return !changes.isEmpty();
        }
    }

    /**
     * {@code text} with every word in this list replaced by what the voice should say instead.
     */
    public String respell(String text) {
        return respelling(text).text();
    }

    /**
     * {@link #respell}, with what it changed.
     */
    public Respelling respelling(String text) {
        if (pattern == null) return new Respelling(text, List.of());
        Matcher matcher = pattern.matcher(text);
        StringBuilder respelled = new StringBuilder(text.length());
        List<Change> changes = new ArrayList<>();
        while (matcher.find()) {
            String found = matcher.group();
            String spoken = entryFound(matcher).spokenAs(found);
            changes.add(new Change(found, spoken));
            matcher.appendReplacement(respelled, Matcher.quoteReplacement(spoken));
        }
        matcher.appendTail(respelled);
        return new Respelling(respelled.toString(), changes);
    }

    private Pronunciation entryFound(Matcher matcher) {
        for (int group = 1; group <= matcher.groupCount(); group++) {
            if (matcher.group(group) != null) return longestFirst.get(group - 1);
        }
        throw new IllegalStateException("A match without an entry: " + matcher.group());
    }

    private static Pattern compile(List<Pronunciation> longestFirst) {
        String alternatives = longestFirst.stream()
                .map(entry -> "(" + wordsPattern(entry) + ")")
                .collect(Collectors.joining("|"));
        return Pattern.compile(WORD_START + "(?:" + alternatives + ")" + WORD_END,
                Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);
    }

    private static String wordsPattern(Pronunciation entry) {
        return Arrays.stream(entry.writtenWords())
                .map(PronunciationList::wordPattern)
                .collect(Collectors.joining(SEPARATOR));
    }

    private static String wordPattern(String word) {
        return Arrays.stream(word.split("'", -1))
                .map(part -> part.isEmpty() ? "" : Pattern.quote(part))
                .collect(Collectors.joining(APOSTROPHE));
    }

    private static void requireOneEntryPerWord(List<Pronunciation> entries) {
        Set<String> seen = new HashSet<>();
        for (Pronunciation entry : entries) {
            if (!seen.add(entry.key())) {
                throw new IllegalArgumentException("Two entries for the word \"" + entry.written() + "\"");
            }
        }
    }
}
