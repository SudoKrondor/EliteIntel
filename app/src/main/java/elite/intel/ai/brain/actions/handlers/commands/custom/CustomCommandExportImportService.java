package elite.intel.ai.brain.actions.handlers.commands.custom;

import com.google.gson.*;
import com.google.gson.reflect.TypeToken;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.lang.reflect.Type;
import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * The custom commands file format - exports, imports, the backups taken before an import or a restore, and the
 * commands file older versions kept - and the rules an import is held to.
 * <p>
 * <b>A file never carries identity.</b> A command's id is its database row's and never leaves the database. An
 * {@code id} read from a file is ignored, except as the action key of an entry so old it has none (early V1.1). An
 * export writes a new random {@code id} on each command only because V1.2 refuses an entry without one, so V1.2
 * commanders can still import a V2.0 pack; V2.0 never reads it back.
 * <p>
 * Import is two steps: {@link #parse} reads a JSON string into its entries, and {@link #classify} marks each entry
 * accepted or rejected relative to the user's current commands. Importing only ever <em>adds</em>: a command that
 * would change or shadow one the user already has is rejected, never merged over it.
 */
public final class CustomCommandExportImportService {

    private static final Logger log = LogManager.getLogger(CustomCommandExportImportService.class);
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Type ENTRIES = new TypeToken<List<FileEntry>>() {}.getType();
    /**
     * A {@code ${name}} reference, as the withdrawn parameter feature wrote them into SPEAK text.
     */
    private static final Pattern PARAM_PLACEHOLDER = Pattern.compile("\\$\\{[^}]*}");
    /**
     * A {@code {name:type}} (or bare {@code ${name}}) placeholder, as it appeared in trigger phrases.
     */
    private static final Pattern PHRASE_PLACEHOLDER = Pattern.compile("\\$?\\{[^{}]*}");

    private CustomCommandExportImportService() {}

    /**
     * Serializes {@code commands} to a pretty-printed JSON string suitable for writing to an export file.
     * A parked command is written without an action key and without an id, so restoring it parks it again.
     */
    public static String toJson(List<CustomCommandDefinition> commands) {
        List<FileEntry> entries = commands.stream()
                .map(command -> new FileEntry(
                        command.isParked() ? null : UUID.randomUUID().toString(),
                        command.getActionKey(),
                        command.getName(),
                        command.getDescription(),
                        command.getPhrases(),
                        command.getSteps()))
                .toList();
        return GSON.toJson(entries);
    }

    /**
     * Parses a custom commands file into its definitions, unvalidated and with no id. An element that is JSON
     * {@code null} stays in the list as {@code null} so {@link #classify} can report it. What the withdrawn
     * parameter feature left in files of older versions is removed first (see {@link #dropLegacyParameterUsage}).
     *
     * @throws IllegalArgumentException if the JSON is malformed or its top-level is not an array
     */
    public static List<CustomCommandDefinition> parse(String json) {
        List<FileEntry> entries;
        try {
            JsonElement tree = JsonParser.parseString(json);
            if (!tree.isJsonArray()) {
                throw new IllegalArgumentException("File does not contain a JSON array");
            }
            dropLegacyParameterUsage(tree.getAsJsonArray());
            entries = GSON.fromJson(tree, ENTRIES);
        } catch (JsonParseException e) {
            log.warn("Failed to parse custom commands JSON: {}", e.getMessage());
            throw new IllegalArgumentException("Invalid JSON: " + e.getMessage(), e);
        }
        List<CustomCommandDefinition> definitions = new ArrayList<>(entries.size());
        for (FileEntry entry : entries) {
            definitions.add(entry == null ? null : entry.toDefinition());
        }
        return definitions;
    }

    /**
     * Classifies {@code incoming} against every one of {@code existing}, and each entry against the entries
     * before it that were accepted. An entry is rejected when it:
     * <ul>
     *   <li>is an existing command: the same action key ({@link AlreadyExists});</li>
     *   <li>fails structural or format validation, including a collision with a built-in command or a built-in
     *       alias ({@link Invalid});</li>
     *   <li>has an action key almost the same as an existing command's, or an earlier accepted entry's
     *       ({@link SimilarKey}, see {@link ActionKeySimilarity});</li>
     *   <li>shares a trigger phrase with an existing command ({@link PhraseInUse});</li>
     *   <li>is the same command as (same action key), or shares a phrase with, an earlier accepted entry of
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
        List<FileEntryAccepted> acceptedEarlier = new ArrayList<>();
        List<ImportCandidate> candidates = new ArrayList<>(incoming.size());
        for (int i = 0; i < incoming.size(); i++) {
            CustomCommandDefinition definition = incoming.get(i);
            Rejection rejection = rejectionFor(definition, safeExisting, acceptedEarlier, builtIns);
            candidates.add(new ImportCandidate(definition, rejection));
            if (rejection == null) {
                acceptedEarlier.add(new FileEntryAccepted(i + 1, definition));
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
            List<FileEntryAccepted> acceptedEarlier,
            CustomCommandValidator.BuiltIns builtIns
    ) {
        if (definition == null) {
            return new Invalid(List.of("Entry is null"));
        }
        Optional<CustomCommandDefinition> sameCommand = findSameKey(definition, existing);
        if (sameCommand.isPresent()) {
            return new AlreadyExists(sameCommand.get());
        }
        List<String> errors = validationErrors(definition, builtIns);
        if (!errors.isEmpty()) {
            return new Invalid(errors);
        }
        Optional<CustomCommandDefinition> similar = findSimilarKey(definition, existing);
        if (similar.isPresent()) {
            return new SimilarKey(similar.get());
        }
        Optional<CustomCommandValidator.PhraseCollision> phraseInUse =
                CustomCommandValidator.findPhraseCollision(definition, existing);
        if (phraseInUse.isPresent()) {
            return new PhraseInUse(phraseInUse.get().phrase(), phraseInUse.get().owner());
        }
        return rejectionWithinFile(definition, acceptedEarlier);
    }

    private static Rejection rejectionWithinFile(CustomCommandDefinition definition,
                                                 List<FileEntryAccepted> acceptedEarlier) {
        for (FileEntryAccepted earlier : acceptedEarlier) {
            if (sameKey(earlier.definition(), definition)) {
                return new DuplicateInFile(earlier.number(), earlier.definition());
            }
            if (ActionKeySimilarity.nearlySame(earlier.definition().getActionKey(), definition.getActionKey())) {
                return new SimilarKey(earlier.definition());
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
        return CustomCommandValidator.validate(definition, List.of(), builtIns);
    }

    private static Optional<CustomCommandDefinition> findSameKey(
            CustomCommandDefinition definition, List<CustomCommandDefinition> others) {
        return others.stream().filter(other -> sameKey(other, definition)).findFirst();
    }

    private static Optional<CustomCommandDefinition> findSimilarKey(
            CustomCommandDefinition definition, List<CustomCommandDefinition> others) {
        return others.stream()
                .filter(other -> ActionKeySimilarity.nearlySame(other.getActionKey(), definition.getActionKey()))
                .findFirst();
    }

    /**
     * Whether the two are the same command: the same action key, compared as the editor compares them
     * ({@link CustomCommandValidator#normalize}). A missing key matches nothing.
     */
    private static boolean sameKey(CustomCommandDefinition left, CustomCommandDefinition right) {
        String normalizedLeft = CustomCommandValidator.normalize(left.getActionKey());
        return !normalizedLeft.isEmpty()
                && normalizedLeft.equals(CustomCommandValidator.normalize(right.getActionKey()));
    }

    /**
     * Strips every trace of the withdrawn custom-command parameter feature from definitions written by
     * older versions, so their files still load.
     * <p>
     * Custom commands are keystroke sequences now and take no arguments. Parameters reached the stored
     * file in four places, and all four are handled here: {@code RUN_COMMAND} steps, {@code ${param}}
     * references in SPEAK text, {@code {name:type}} placeholders in trigger phrases, and the declared
     * {@code parameters} array. Each is removed and logged, so an upgrading player can see what changed
     * rather than finding it silently gone.
     */
    private static void dropLegacyParameterUsage(JsonArray customCommands) {
        for (JsonElement element : customCommands) {
            if (!element.isJsonObject()) continue;
            JsonObject def = element.getAsJsonObject();
            dropDelegationSteps(def);
            stripPhrasePlaceholders(def);
            dropDeclaredParameters(def);
        }
    }

    /**
     * Drops {@code RUN_COMMAND} steps, which used to delegate to a built-in handler and pass it arguments.
     * A delegating step has no keystroke equivalent, and the built-in it targeted is directly addressable
     * by voice on its own. Left in place the step would deserialize to a null step type and take the whole
     * custom command down with it. A custom command left with no steps at all fails validation downstream
     * and is reported.
     */
    private static void dropDelegationSteps(JsonObject def) {
        JsonElement steps = def.get("steps");
        if (steps == null || !steps.isJsonArray()) return;

        JsonArray kept = new JsonArray();
        int dropped = 0;
        for (JsonElement stepElement : steps.getAsJsonArray()) {
            if (isDelegationStep(stepElement)) {
                dropped++;
                continue;
            }
            stripParamReferences(stepElement);
            kept.add(stepElement);
        }
        def.add("steps", kept);
        if (dropped > 0) {
            log.warn("Custom command '{}': dropped {} RUN_COMMAND step(s) - custom commands no longer delegate to"
                    + " built-in handlers. Speak the built-in command directly instead.", nameOf(def), dropped);
        }
    }

    private static boolean isDelegationStep(JsonElement stepElement) {
        if (!stepElement.isJsonObject()) return false;
        JsonElement type = stepElement.getAsJsonObject().get("type");
        return type != null && type.isJsonPrimitive() && "RUN_COMMAND".equalsIgnoreCase(type.getAsString());
    }

    /**
     * Strips now-unresolvable {@code ${param}} tokens from a SPEAK step's text. Text without one is left
     * untouched. WHY: other step types carry text whose whitespace is the point (a TYPE_TEXT {@code "@VEGA "} keeps
     * its trailing space so the cursor is ready for the commander's words).
     */
    private static void stripParamReferences(JsonElement stepElement) {
        if (!stepElement.isJsonObject()) return;
        JsonObject step = stepElement.getAsJsonObject();
        JsonElement type = step.get("type");
        if (type == null || !type.isJsonPrimitive() || !"SPEAK".equalsIgnoreCase(type.getAsString())) return;
        JsonElement text = step.get("text");
        if (text == null || !text.isJsonPrimitive()) return;

        String original = text.getAsString();
        if (!PARAM_PLACEHOLDER.matcher(original).find()) return;
        String stripped = collapseWhitespace(PARAM_PLACEHOLDER.matcher(original).replaceAll(""));
        log.warn("Custom command SPEAK text contained parameter references that can no longer be resolved -"
                + " speaking \"{}\" instead of \"{}\"", stripped, original);
        step.addProperty("text", stripped);
    }

    /**
     * Strips {@code {name:type}} placeholders from trigger phrases, where they used to hint the LLM at the
     * values to extract. Nothing extracts values now, so a surviving placeholder would reach the model
     * verbatim inside the tool description. A phrase that was nothing but a placeholder is dropped from
     * the group rather than left as an empty trigger.
     */
    private static void stripPhrasePlaceholders(JsonObject def) {
        JsonElement phrases = def.get("phrases");
        if (phrases == null || !phrases.isJsonPrimitive()) return;

        String original = phrases.getAsString();
        String stripped = Arrays.stream(PHRASE_PLACEHOLDER.matcher(original).replaceAll("").split(","))
                .map(CustomCommandExportImportService::collapseWhitespace)
                .filter(phrase -> !phrase.isBlank())
                .collect(Collectors.joining(", "));
        if (!stripped.equals(original)) {
            log.warn("Custom command '{}': trigger phrases contained parameter placeholders that no longer mean"
                    + " anything - using \"{}\" instead of \"{}\"", nameOf(def), stripped, original);
            def.addProperty("phrases", stripped);
        }
    }

    /**
     * Removes the declared {@code parameters} array. Gson would ignore the unknown field anyway, but
     * removing it explicitly is what makes the warning possible - a silently dropped contract is exactly
     * what an upgrading player needs told.
     */
    private static void dropDeclaredParameters(JsonObject def) {
        JsonElement parameters = def.get("parameters");
        if (parameters == null || !parameters.isJsonArray() || parameters.getAsJsonArray().isEmpty()) {
            def.remove("parameters");
            return;
        }
        log.warn("Custom command '{}': dropped {} declared parameter(s) - custom commands are keystroke"
                + " sequences and take no arguments.", nameOf(def), parameters.getAsJsonArray().size());
        def.remove("parameters");
    }

    private static String collapseWhitespace(String value) {
        return value.replaceAll("\\s{2,}", " ").trim();
    }

    private static String nameOf(JsonObject def) {
        JsonElement name = def.get("name");
        return name != null && name.isJsonPrimitive() ? name.getAsString() : "(unnamed)";
    }

    /**
     * One command as a file holds it. Field names are the file format: {@code id}, {@code actionKey}, {@code name},
     * {@code description}, {@code phrases}, {@code steps}.
     */
    private record FileEntry(String id, String actionKey, String name, String description, String phrases,
                             List<CustomCommandStep> steps) {

        /**
         * The entry as a command with no id. WHY the file's {@code id} stands in for a missing action key: the
         * earliest V1.1 files had no {@code actionKey}, and V1.1 and V1.2 routed those under their id.
         */
        CustomCommandDefinition toDefinition() {
            String key = actionKey != null && !actionKey.isBlank() ? actionKey : id;
            return new CustomCommandDefinition(null, key, name, description, phrases, steps);
        }
    }

    /** An entry already accepted from the same import, with its 1-based position in the file. */
    private record FileEntryAccepted(int number, CustomCommandDefinition definition) {}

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
            permits AlreadyExists, PhraseInUse, Invalid, SimilarKey, DuplicateInFile, PhraseInFile {}

    /** A command with the same action key (case-insensitive) is already in the user's set. */
    public record AlreadyExists(CustomCommandDefinition existing) implements Rejection {}

    /** {@code phrase} is already a trigger phrase of the user's {@code owner} command. */
    public record PhraseInUse(String phrase, CustomCommandDefinition owner) implements Rejection {}

    /** The entry fails structural or format validation, or collides with a built-in command or alias. */
    public record Invalid(List<String> errors) implements Rejection {
        public Invalid {
            errors = List.copyOf(errors);
        }
    }

    /**
     * The entry's action key is almost the same as {@code other}'s ({@link ActionKeySimilarity}): a command the user
     * has, or an earlier entry of the same import.
     */
    public record SimilarKey(CustomCommandDefinition other) implements Rejection {}

    /** Entry {@code entryNumber} of the same import, already accepted, has the same action key. */
    public record DuplicateInFile(int entryNumber, CustomCommandDefinition other) implements Rejection {}

    /** Entry {@code entryNumber} of the same import, already accepted, also uses {@code phrase}. */
    public record PhraseInFile(String phrase, int entryNumber, CustomCommandDefinition other) implements Rejection {}
}
