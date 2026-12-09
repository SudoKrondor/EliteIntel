package elite.intel.ai.brain.actions.handlers.commands.builtin;

import elite.intel.ai.brain.actions.handlers.queries.AnalyzeShipLoadoutQuery.ShipFactsExtractor;
import elite.intel.gameapi.journal.events.dto.shiploadout.ModuleDto;
import elite.intel.gameapi.journal.events.dto.shiploadout.ModuleNames;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.UnaryOperator;

/**
 * Which fitted module a commander means by "my FSD" or "the shields": the module named is compared with the kind of
 * each module on the ship ({@link ModuleNames#kind}), so the game's own journal symbol can be sent on.
 * <p>
 * Every word said must be in the module's name - a plural, or a word cut short ("gen"), still counts - and of the
 * modules that pass, the one whose name the words cover best wins: "shields" is the Shield Generator (one word of
 * two), not the Shield Cell Bank (one of three). A tie goes to the first on the ship. Short forms the HUD and
 * players use are spelled out on both sides first, so "FSD" is the Frame Shift Drive and "FSD booster" the Guardian
 * FSD Booster.
 */
final class FittedModuleMatch {

    /** A module on the ship: its slot, its journal symbol, and its kind in English. */
    record Fitted(String slot, String symbol, String kind) {
    }

    private static final Map<String, String> SHORT_FORMS = Map.of(
            "fsd", "frame shift drive",
            "afmu", "auto field maintenance unit",
            "afm", "auto field maintenance unit",
            "scb", "shield cell bank",
            "hrp", "hull reinforcement package",
            "mrp", "module reinforcement package",
            "dss", "detailed surface scanner",
            "pd", "power distributor",
            "distro", "power distributor",
            "frameshift", "frame shift");

    /**
     * A whole name that on its own means one module, though its words are in others too: "shields" is the shield
     * generator, which a Bi-Weave's four-word name would otherwise lose to the Shield Cell Bank's three.
     */
    private static final Map<String, String> WHOLE_NAMES = Map.of(
            "shield", "shield generator",
            "shields", "shield generator");

    /** Words a module name carries no meaning in, should the model pass them on. */
    private static final Set<String> FILLER = Set.of("my", "the", "a", "an", "our", "ship", "module", "fitted");

    private FittedModuleMatch() {
    }

    /** The ship's modules that can be engineered or named: cosmetic slots and empty ones left out. */
    static List<Fitted> of(List<ModuleDto> modules) {
        if (modules == null) return List.of();
        List<Fitted> fitted = new ArrayList<>();
        for (ModuleDto module : modules) {
            String item = module.getItem();
            if (item == null || item.isBlank() || ShipFactsExtractor.isCosmeticSlot(module.getSlot())) continue;
            String kind = ModuleNames.kind(item);
            if (kind.isEmpty()) continue;
            fitted.add(new Fitted(module.getSlot(), item.strip().replaceAll("\\s+", "_"), kind));
        }
        return fitted;
    }

    /**
     * The fitted module meant, or empty when none is.
     *
     * @param catalogue the module catalogue's English name for a spoken name the ship's own names do not match (a
     *                  name in another language, a word the transcript bent), or null when it knows none
     */
    static Optional<Fitted> match(String spoken, List<Fitted> fitted, UnaryOperator<String> catalogue) {
        if (spoken == null || spoken.isBlank()) return Optional.empty();
        Optional<Fitted> found = best(words(spoken), fitted);
        if (found.isPresent()) return found;
        String english = catalogue.apply(spoken);
        return english == null || english.isBlank() ? Optional.empty() : best(words(english), fitted);
    }

    private static Optional<Fitted> best(List<String> said, List<Fitted> fitted) {
        if (said.isEmpty()) return Optional.empty();
        Fitted best = null;
        double bestScore = 0;
        for (Fitted module : fitted) {
            double score = coverage(said, words(module.kind()));
            if (score > bestScore) {
                best = module;
                bestScore = score;
            }
        }
        return Optional.ofNullable(best);
    }

    /** The share of the name's words said, or 0 when a word said is not in the name. */
    private static double coverage(List<String> said, List<String> name) {
        if (name.isEmpty()) return 0;
        Set<String> covered = new java.util.HashSet<>();
        for (String word : said) {
            String hit = name.stream().filter(n -> n.equals(word) || word.length() >= 3 && n.startsWith(word))
                    .findFirst().orElse(null);
            if (hit == null) return 0;
            covered.add(hit);
        }
        return (double) covered.size() / name.size();
    }

    /** Lower case, filler dropped, whole names and short forms spelled out, each word without a plural s. */
    static List<String> words(String text) {
        List<String> said = Arrays.stream(text.toLowerCase(Locale.ROOT).split("[^\\p{L}\\p{N}]+"))
                .filter(word -> !word.isEmpty() && !FILLER.contains(word))
                .toList();
        if (said.size() == 1 && WHOLE_NAMES.containsKey(said.getFirst())) {
            said = List.of(WHOLE_NAMES.get(said.getFirst()).split(" "));
        }
        List<String> words = new ArrayList<>();
        for (String word : said) {
            String spelled = SHORT_FORMS.getOrDefault(word, word);
            Arrays.stream(spelled.split(" ")).map(FittedModuleMatch::singular).forEach(words::add);
        }
        return words;
    }

    private static String singular(String word) {
        return word.length() > 3 && word.endsWith("s") && !word.endsWith("ss")
                ? word.substring(0, word.length() - 1) : word;
    }
}
