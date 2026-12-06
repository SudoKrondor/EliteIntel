package elite.intel.ai.brain.actions.handlers.commands.custom;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonSyntaxException;
import com.google.gson.reflect.TypeToken;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Stateless utilities for exporting and importing custom command definitions to/from JSON.
 * <p>
 * Export serializes a caller-supplied subset of commands to a pretty-printed JSON string.
 * Import is two steps: {@link #parse} reads a JSON string into its entries, and {@link #classify} marks each
 * entry accepted or rejected relative to the user's current commands. Importing only ever <em>adds</em>: a command that would change or shadow
 * one the user already has is rejected, never merged over it.
 */
public final class CustomCommandExportImportService {

    private static final Logger log = LogManager.getLogger(CustomCommandExportImportService.class);
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Type LIST_TYPE = new TypeToken<List<CustomCommandDefinition>>() {}.getType();

    private CustomCommandExportImportService() {}

    /**
     * Serializes {@code commands} to a pretty-printed JSON string suitable for writing to an export file.
     */
    public static String toJson(List<CustomCommandDefinition> commands) {
        return GSON.toJson(commands);
    }

    /**
     * Parses a JSON export string into its definitions, unvalidated. An element that is JSON {@code null}
     * stays in the list as {@code null} so {@link #classify} can report it.
     *
     * @throws IllegalArgumentException if the JSON is malformed or its top-level is not an array
     */
    public static List<CustomCommandDefinition> parse(String json) {
        List<CustomCommandDefinition> parsed;
        try {
            parsed = GSON.fromJson(json, LIST_TYPE);
        } catch (JsonSyntaxException e) {
            log.warn("Failed to parse custom command import JSON: {}", e.getMessage());
            throw new IllegalArgumentException("Invalid JSON: " + e.getMessage(), e);
        }
        if (parsed == null) {
            throw new IllegalArgumentException("File does not contain a JSON array");
        }
        return parsed;
    }

    /**
     * Classifies {@code incoming} against every one of {@code existing}, and each entry against the entries
     * before it that were accepted. An entry is rejected when it:
     * <ul>
     *   <li>is an existing command: the same action key, or the same storage id ({@link AlreadyExists});</li>
     *   <li>fails structural or format validation, including a collision with a built-in command or a built-in
     *       alias ({@link Invalid});</li>
     *   <li>shares a trigger phrase with an existing command ({@link PhraseInUse});</li>
     *   <li>is the same command as (same action key or id), or shares a phrase with, an earlier accepted entry of
     *       the same import ({@link DuplicateInFile}, {@link PhraseInFile}).</li>
     * </ul>
     * The validation rules are {@link CustomCommandValidator}'s, so an import accepts exactly what the editor
     * would let the user save. Also used to re-check a selection just before it is saved, in case the user's
     * commands changed while the review dialog was open.
     *
     * @return one candidate per entry of {@code incoming}, in the same order
     */
    public static List<ImportCandidate> classify(
            List<CustomCommandDefinition> incoming,
            List<CustomCommandDefinition> existing
    ) {
        List<CustomCommandDefinition> safeExisting = existing == null ? List.of() : existing;
        // WHY once here: reading the built-ins walks every built-in action and its aliases, too much per entry.
        CustomCommandValidator.BuiltIns builtIns = CustomCommandValidator.builtIns();
        List<FileEntry> acceptedEarlier = new ArrayList<>();
        List<ImportCandidate> candidates = new ArrayList<>(incoming.size());
        for (int i = 0; i < incoming.size(); i++) {
            CustomCommandDefinition definition = incoming.get(i);
            Rejection rejection = rejectionFor(definition, safeExisting, acceptedEarlier, builtIns);
            candidates.add(new ImportCandidate(definition, rejection));
            if (rejection == null) {
                acceptedEarlier.add(new FileEntry(i + 1, definition));
            }
        }
        return candidates;
    }

    /**
     * Returns why {@code definition} cannot be imported, or {@code null} when it can.
     * "Already exists" is checked before validation so re-importing an exported command says so plainly,
     * even when the user's own copy no longer passes a rule added since.
     */
    private static Rejection rejectionFor(
            CustomCommandDefinition definition,
            List<CustomCommandDefinition> existing,
            List<FileEntry> acceptedEarlier,
            CustomCommandValidator.BuiltIns builtIns
    ) {
        if (definition == null) {
            return new Invalid(List.of("Entry is null"));
        }
        Optional<CustomCommandDefinition> sameCommand = findSameCommand(definition, existing);
        if (sameCommand.isPresent()) {
            return new AlreadyExists(sameCommand.get());
        }
        List<String> errors = validationErrors(definition, builtIns);
        if (!errors.isEmpty()) {
            return new Invalid(errors);
        }
        Optional<CustomCommandValidator.PhraseCollision> phraseInUse =
                CustomCommandValidator.findPhraseCollision(definition, existing);
        if (phraseInUse.isPresent()) {
            return new PhraseInUse(phraseInUse.get().phrase(), phraseInUse.get().owner());
        }
        return rejectionWithinFile(definition, acceptedEarlier);
    }

    private static Rejection rejectionWithinFile(CustomCommandDefinition definition, List<FileEntry> acceptedEarlier) {
        for (FileEntry earlier : acceptedEarlier) {
            if (sameCommand(earlier.definition(), definition)) {
                return new DuplicateInFile(earlier.number(), earlier.definition());
            }
            Optional<CustomCommandValidator.PhraseCollision> collision =
                    CustomCommandValidator.findPhraseCollision(definition, List.of(earlier.definition()));
            if (collision.isPresent()) {
                return new PhraseInFile(collision.get().phrase(), earlier.number(), earlier.definition());
            }
        }
        return null;
    }

    /**
     * Structural checks ({@link CustomCommandDefinition#validate()}), then the editor's own rules
     * ({@link CustomCommandValidator#validate} with no other commands - cross-command conflicts are
     * classified separately so they can be named).
     * <p>
     * WHY the editor's rules only once the structure holds: they restate a blank name, phrase list or step list
     * in their own words, so running both would give the user every such reason twice.
     */
    private static List<String> validationErrors(CustomCommandDefinition definition,
                                                 CustomCommandValidator.BuiltIns builtIns) {
        try {
            definition.validate();
        } catch (IllegalArgumentException e) {
            return List.of(e.getMessage());
        }
        return CustomCommandValidator.validate(definition, List.of(), null, builtIns);
    }

    private static Optional<CustomCommandDefinition> findSameCommand(
            CustomCommandDefinition definition, List<CustomCommandDefinition> others) {
        return others.stream().filter(other -> sameCommand(other, definition)).findFirst();
    }

    /**
     * Whether the two are the same command: the same action key, or the same storage id.
     * <p>
     * WHY the id too: the commands tab edits and deletes by id, so two commands sharing one would be edited and
     * deleted together. An exported command whose phrases and key were changed since keeps its id, and re-importing
     * the export would otherwise add it a second time.
     */
    private static boolean sameCommand(CustomCommandDefinition left, CustomCommandDefinition right) {
        return sameNonBlank(left.getActionKey(), right.getActionKey()) || sameNonBlank(left.getId(), right.getId());
    }

    /** Compared as the editor compares them ({@link CustomCommandValidator#normalize}); a blank value matches nothing. */
    private static boolean sameNonBlank(String left, String right) {
        String normalizedLeft = CustomCommandValidator.normalize(left);
        return !normalizedLeft.isEmpty() && normalizedLeft.equals(CustomCommandValidator.normalize(right));
    }

    /** An entry already accepted from the same import, with its 1-based position in the file. */
    private record FileEntry(int number, CustomCommandDefinition definition) {}

    /**
     * A parsed candidate from an import file, classified for display in the import dialog.
     *
     * @param definition the parsed definition; may be null if the source entry was null
     * @param rejection  why the entry cannot be imported, or {@code null} when it can
     */
    public record ImportCandidate(CustomCommandDefinition definition, Rejection rejection) {
        /** True when the entry conflicts with nothing and may be selected for import. */
        public boolean isAccepted() {
            return rejection == null;
        }
    }

    /** Why an import entry was rejected. Every case names what it conflicts with, so the user can be told. */
    public sealed interface Rejection
            permits AlreadyExists, PhraseInUse, Invalid, DuplicateInFile, PhraseInFile {}

    /** A command with the same action key or the same id (case-insensitive) is already in the user's set. */
    public record AlreadyExists(CustomCommandDefinition existing) implements Rejection {}

    /** {@code phrase} is already a trigger phrase of the user's {@code owner} command. */
    public record PhraseInUse(String phrase, CustomCommandDefinition owner) implements Rejection {}

    /** The entry fails structural or format validation, or collides with a built-in command or alias. */
    public record Invalid(List<String> errors) implements Rejection {
        public Invalid {
            errors = List.copyOf(errors);
        }
    }

    /** Entry {@code entryNumber} of the same import, already accepted, has the same action key or the same id. */
    public record DuplicateInFile(int entryNumber, CustomCommandDefinition other) implements Rejection {}

    /** Entry {@code entryNumber} of the same import, already accepted, also uses {@code phrase}. */
    public record PhraseInFile(String phrase, int entryNumber, CustomCommandDefinition other) implements Rejection {}
}
