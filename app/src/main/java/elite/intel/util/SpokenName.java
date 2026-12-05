package elite.intel.util;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * A carrier or ship name as it should reach a voice or an LLM prompt.
 * <p>
 * The game writes every carrier name in capitals ("GRAY", "LONE WOLF"), and a ship name keeps whatever case the
 * commander typed, which is often capitals too ("DAWNMINER"). A voice reads a word in capitals as letters to
 * spell: "GRAY" became "gee ar ay why" (#138). An LLM given the capitals writes them back, and the voice spells
 * them anyway. A name with no lower case letter in it is therefore written in title case: "Gray", "Lone Wolf".
 * <p>
 * WHY only a name with no lower case letter at all: one with any is how the commander chose to write it
 * ("DawnTreader", "HMS Victory"), and an acronym inside it was meant. WHY only words made of letters: a callsign
 * ("JZY-4XL") or a number ("BABYLON 5") is read as letters and digits on purpose, and a carrier's radio
 * transmissions sign with name and callsign together ("DAWNTREADER JZY-4XL").
 * <p>
 * The cost: a carrier named for an acronym ("USS ENTERPRISE") is read as a word, because the game's capitals
 * leave no way to tell.
 */
public final class SpokenName {

    private static final Pattern WORD = Pattern.compile("\\S+");
    private static final Pattern CAPITALS_ONLY = Pattern.compile("\\p{Lu}[\\p{Lu}'’]+");

    private SpokenName() {
    }

    /**
     * The name in title case when it is written entirely in capitals, otherwise unchanged. Null and blank pass
     * through.
     */
    public static String of(String name) {
        if (name == null || name.isBlank() || name.codePoints().anyMatch(Character::isLowerCase)) {
            return name;
        }
        Matcher matcher = WORD.matcher(name);
        StringBuilder result = new StringBuilder();
        while (matcher.find()) {
            String word = matcher.group();
            String spoken = CAPITALS_ONLY.matcher(word).matches()
                    ? word.charAt(0) + word.substring(1).toLowerCase(Locale.ROOT)
                    : word;
            matcher.appendReplacement(result, Matcher.quoteReplacement(spoken));
        }
        matcher.appendTail(result);
        return result.toString();
    }
}
