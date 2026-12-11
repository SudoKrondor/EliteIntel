package elite.intel.ai.brain.actions.handlers.commands.custom;

import java.util.*;

/**
 * Whether two action keys name the same command in all but spelling.
 * <p>
 * An action key is the LLM's tool name for a custom command. Two tools named {@code deploy_landing_gear} and
 * {@code deploy_the_landing_gear} cannot be told apart by the model, and neither can clear the reflex's runner-up gap
 * against the other, so the commander gets whichever the model guesses. Two keys are therefore treated as one when
 * their word sets match after dropping filler words and ignoring order, or when one is the other plus a single
 * number - the {@code _2} keys V1.1 made for a taken key.
 * <p>
 * WHY a fixed word rule and not similarity of meaning: it never flags {@code lights_on} beside {@code lights_off}, a
 * pair any measure of meaning scores as near-identical, and its answer is the same on every machine.
 */
public final class ActionKeySimilarity {

    /**
     * Words that change nothing about what a command does. Keys are English (see {@code CustomCommandKeyGenerator}),
     * so the list is English too.
     * <p>
     * WHY not "a": in this game a letter names things (fire group A, B, C), so {@code select_fire_group_a} is not
     * {@code select_fire_group}. A key that keeps the article ({@code show_a_map}) is then told apart from one that
     * drops it, which costs nothing worse than a second, harmless key.
     */
    private static final Set<String> FILLER_WORDS = Set.of("an", "the", "my", "our", "your", "me");

    private ActionKeySimilarity() {
    }

    /**
     * True when {@code left} and {@code right} name the same command. A blank key is like no other key.
     */
    public static boolean nearlySame(String left, String right) {
        Words leftWords = Words.of(left);
        Words rightWords = Words.of(right);
        if (leftWords.isEmpty() || rightWords.isEmpty()) {
            return false;
        }
        if (leftWords.equals(rightWords)) {
            return true;
        }
        return leftWords.isOtherPlusOneNumber(rightWords) || rightWords.isOtherPlusOneNumber(leftWords);
    }

    /**
     * The first of {@code keys} that is {@link #nearlySame} as {@code key}, if any.
     */
    public static Optional<String> firstNearlySame(String key, Collection<String> keys) {
        return keys.stream().filter(other -> nearlySame(key, other)).findFirst();
    }

    /**
     * A key's meaningful words, without order: the plain words and the numbers kept apart, so "one more number" can be
     * asked of them.
     */
    private record Words(Set<String> plain, List<String> numbers) {

        static Words of(String key) {
            Set<String> plain = new HashSet<>();
            List<String> numbers = new ArrayList<>();
            if (key == null) {
                return new Words(plain, numbers);
            }
            for (String word : key.trim().toLowerCase(Locale.ROOT).split("_+")) {
                if (word.isEmpty() || FILLER_WORDS.contains(word)) {
                    continue;
                }
                if (word.chars().allMatch(Character::isDigit)) {
                    numbers.add(word);
                } else {
                    plain.add(word);
                }
            }
            numbers.sort(Comparator.naturalOrder());
            return new Words(plain, numbers);
        }

        boolean isEmpty() {
            return plain.isEmpty() && numbers.isEmpty();
        }

        /**
         * True when this is {@code other} with exactly one number added: {@code deploy_landing_gear_2} against
         * {@code deploy_landing_gear}, but not {@code select_fire_group_2} against {@code select_fire_group_3}.
         */
        boolean isOtherPlusOneNumber(Words other) {
            if (!plain.equals(other.plain) || numbers.size() != other.numbers.size() + 1) {
                return false;
            }
            List<String> remaining = new ArrayList<>(numbers);
            for (String number : other.numbers) {
                if (!remaining.remove(number)) {
                    return false;
                }
            }
            return true;
        }
    }
}
