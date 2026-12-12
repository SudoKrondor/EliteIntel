package elite.intel.ai.brain.actions.handlers.commands.custom;

import java.util.*;

/**
 * Decides what becomes of each entry of a file that is the commander's own commands rather than a pack shared with
 * them: the commands file older versions kept, moved into the database once ({@link LegacyCustomCommandMove}), and a
 * backup restored from the commands tab.
 * <p>
 * Unlike an import ({@link CustomCommandExportImportService#classify}), which turns away anything that clashes, this
 * keeps every entry that can be stored, because each one is a command the commander had and used. A clash is shown
 * instead: an entry whose action key cannot be used is kept <em>parked</em> (no key, never runs) until the commander
 * gives it one, and what still runs with a problem is flagged in the tab ({@link CustomCommandAttention}).
 * <ul>
 *   <li>An entry missing its name, phrases or steps, or with a step missing what its type needs, is
 *       {@linkplain LeftOut left out}. Older versions never loaded these either.</li>
 *   <li>An entry identical to an earlier one in everything but its id is stored once.</li>
 *   <li>An entry with no action key, a key that is not a valid key or is a built-in command's id, or a key an earlier
 *       entry or a stored command holds, is stored parked.</li>
 * </ul>
 */
public final class CustomCommandIntake {

    private CustomCommandIntake() {
    }

    /**
     * Plans the intake of {@code entries}, in their order.
     *
     * @param entries   the file's entries; a {@code null} element is left out
     * @param takenKeys action keys already held by stored commands that stay
     */
    public static Plan plan(List<CustomCommandDefinition> entries, Collection<String> takenKeys) {
        return plan(entries, takenKeys, CustomCommandValidator.builtIns());
    }

    static Plan plan(List<CustomCommandDefinition> entries, Collection<String> takenKeys,
                     CustomCommandValidator.BuiltIns builtIns) {
        Set<String> taken = new HashSet<>();
        takenKeys.forEach(key -> taken.add(CustomCommandValidator.normalize(key)));
        List<CustomCommandDefinition> kept = new ArrayList<>();
        List<CustomCommandDefinition> keptAsWritten = new ArrayList<>();
        List<LeftOut> leftOut = new ArrayList<>();
        int merged = 0;
        for (CustomCommandDefinition entry : entries) {
            Optional<String> structuralError = structuralError(entry);
            if (structuralError.isPresent()) {
                leftOut.add(new LeftOut(entry, structuralError.get()));
                continue;
            }
            if (keptAsWritten.stream().anyMatch(entry::sameContentAs)) {
                merged++;
                continue;
            }
            keptAsWritten.add(entry);
            CustomCommandDefinition stored = usableKey(entry, taken, builtIns) ? entry : entry.parked();
            if (!stored.isParked()) {
                taken.add(CustomCommandValidator.normalize(stored.getActionKey()));
            }
            kept.add(stored);
        }
        return new Plan(kept, leftOut, merged);
    }

    private static Optional<String> structuralError(CustomCommandDefinition entry) {
        if (entry == null) {
            return Optional.of("Entry is null");
        }
        try {
            entry.validate();
            return Optional.empty();
        } catch (IllegalArgumentException e) {
            return Optional.of(e.getMessage());
        }
    }

    private static boolean usableKey(CustomCommandDefinition entry, Set<String> taken,
                                     CustomCommandValidator.BuiltIns builtIns) {
        String key = entry.getActionKey();
        return key != null
                && CustomCommandValidator.keyErrors(key, builtIns).isEmpty()
                && !taken.contains(CustomCommandValidator.normalize(key));
    }

    /**
     * What an intake stores and what it cannot.
     *
     * @param commands the commands to store, in the file's order, some of them parked
     * @param leftOut  the entries that cannot be stored, with why
     * @param merged   how many entries repeated an earlier one and were stored once
     */
    public record Plan(List<CustomCommandDefinition> commands, List<LeftOut> leftOut, int merged) {
        public Plan {
            commands = List.copyOf(commands);
            leftOut = List.copyOf(leftOut);
        }

        public long parkedCount() {
            return commands.stream().filter(CustomCommandDefinition::isParked).count();
        }
    }

    /**
     * An entry that cannot be stored.
     *
     * @param entry  the entry, or {@code null} when the file held a JSON {@code null}
     * @param reason why, in English, for the log and the restore message
     */
    public record LeftOut(CustomCommandDefinition entry, String reason) {
        /** The entry's name, or its key, for naming it to the commander. */
        public String label() {
            if (entry == null) return "(empty entry)";
            if (entry.getName() != null && !entry.getName().isBlank()) return entry.getName();
            return entry.getActionKey() != null ? entry.getActionKey() : "(unnamed)";
        }
    }
}
