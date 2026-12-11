package elite.intel.ai.brain.actions.handlers.commands.custom;

import elite.intel.ai.brain.actions.IntelAction;
import elite.intel.ai.brain.actions.handlers.commands.CommandRegistry;
import elite.intel.ai.brain.actions.handlers.commands.builtin.IgnoreNonsensicalInputCommand;
import elite.intel.ai.brain.actions.handlers.queries.GeneralConversationQuery;
import elite.intel.ai.brain.actions.handlers.queries.QueryRegistry;
import elite.intel.ai.brain.i18n.AiActionAliasTextProvider;
import elite.intel.ai.brain.i18n.AiActionLocalizations;
import elite.intel.i18n.Language;
import elite.intel.session.SystemSession;

import java.util.*;
import java.util.regex.Pattern;

/**
 * Validates custom-command identity, aliases, and steps.
 * <p>
 * Custom commands sit alongside the built-in actions rather than replacing them, so an action key or
 * trigger phrase that collides with a built-in is rejected outright - the classifier must never have to
 * choose between a built-in and a user-authored twin of it.
 */
public final class CustomCommandValidator {

    /**
     * Routing-safe key: lowercase letters and decimal digits of <em>any</em> script, plus underscore.
     * {@code \p{Ll}} keeps cased lowercase letters (Latin {@code a-z}, Cyrillic {@code а-я}, ...),
     * {@code \p{Lo}} keeps caseless scripts (CJK, Arabic, ...), {@code \p{Nd}} keeps decimal digits.
     * Uppercase letters, whitespace, colons, dots and hyphens are all excluded, so a key can never
     * break the {@code "  <key>:\n"} prompt block or carry a script the routing LLM can't echo.
     * Keys are generated from the phrases in the editor ({@code CustomCommandKeyGenerator}), never hand-typed.
     */
    static final Pattern SAFE_ID = Pattern.compile("[\\p{Ll}\\p{Lo}\\p{Nd}_]+");
    static final int MIN_ACTION_KEY_LENGTH = 3;
    static final int MAX_ACTION_KEY_LENGTH = 60;

    private CustomCommandValidator() {
    }

    /**
     * Everything the editor checks before a command may be saved: its action key (present, well formed, and
     * neither the same nor {@linkplain ActionKeySimilarity almost the same} as a built-in command's or another custom
     * command's), its name, its phrases (none repeated, none a built-in alias, none another command's) and its steps.
     *
     * @param otherCustomCommands the commander's other commands: all of them, less the one being edited
     */
    public static List<String> validate(
            CustomCommandDefinition candidate,
            List<CustomCommandDefinition> otherCustomCommands
    ) {
        return validate(candidate, otherCustomCommands, builtIns());
    }

    /**
     * As {@link #validate(CustomCommandDefinition, List)}, against built-ins the caller read once with
     * {@link #builtIns()} - for validating many commands in a row, such as every entry of an import.
     */
    static List<String> validate(
            CustomCommandDefinition candidate,
            List<CustomCommandDefinition> otherCustomCommands,
            BuiltIns builtIns
    ) {
        List<String> errors = new ArrayList<>();
        if (candidate == null) {
            return List.of("CustomCommand is missing.");
        }
        validateIdentity(candidate, otherCustomCommands, builtIns, errors);
        validatePhrases(candidate, otherCustomCommands, builtIns, errors);
        validateSteps(candidate, errors);
        return List.copyOf(errors);
    }

    /**
     * The action keys a new key must keep clear of: those of {@code otherCustomCommands} that have one, and every
     * built-in command's id.
     */
    public static List<String> keysTakenBy(List<CustomCommandDefinition> otherCustomCommands) {
        List<String> taken = new ArrayList<>(builtInCommandIds());
        safeCustomCommands(otherCustomCommands).stream()
                .map(CustomCommandDefinition::getActionKey)
                .filter(Objects::nonNull)
                .forEach(taken::add);
        return taken;
    }

    /**
     * What is wrong with {@code actionKey} as a key at all, before any other command is looked at: its characters,
     * its length, and a built-in command with the same id. Empty when it could be a key. A command moved from an old
     * file with such a key is parked rather than left behind ({@link CustomCommandIntake}).
     */
    static List<String> keyErrors(String actionKey, BuiltIns builtIns) {
        List<String> errors = new ArrayList<>();
        appendActionKeyFormatErrors(actionKey, errors);
        if (builtIns.commandIds().contains(normalize(actionKey))) {
            errors.add("Action key collides with a built-in command.");
        }
        return errors;
    }

    /**
     * The built-in command ids and alias phrases (in the current language) a custom command must not reuse,
     * normalized. Reading them walks every built-in action and its aliases.
     */
    static BuiltIns builtIns() {
        return new BuiltIns(builtInCommandIds(), builtInPhrases());
    }

    /**
     * What {@link #builtIns()} read: normalized built-in command ids and alias phrases.
     */
    record BuiltIns(Set<String> commandIds, Set<String> phrases) {
        BuiltIns {
            commandIds = Set.copyOf(commandIds);
            phrases = Set.copyOf(phrases);
        }
    }

    private static void validateIdentity(
            CustomCommandDefinition candidate,
            List<CustomCommandDefinition> otherCustomCommands,
            BuiltIns builtIns,
            List<String> errors
    ) {
        String actionKey = candidate.getActionKey();
        if (actionKey == null || actionKey.isBlank()) {
            errors.add("Action key is required.");
        } else {
            errors.addAll(keyErrors(actionKey, builtIns));
            ActionKeySimilarity.firstNearlySame(actionKey, builtIns.commandIds())
                    .filter(builtIn -> !builtIn.equals(normalize(actionKey)))
                    .ifPresent(builtIn -> errors.add(
                            "Action key is almost the same as the built-in command " + builtIn + "."));
            for (CustomCommandDefinition customCommand : safeCustomCommands(otherCustomCommands)) {
                if (ActionKeySimilarity.nearlySame(customCommand.getActionKey(), actionKey)) {
                    errors.add("Action key is the same or almost the same as the key of '" + customCommand.getName()
                            + "' (" + customCommand.getActionKey() + ").");
                    break;
                }
            }
        }

        if (candidate.getName() == null || candidate.getName().isBlank()) {
            errors.add("Name is required.");
        }
    }

    /**
     * Appends pattern and length errors for {@code actionKey}.
     * Length is checked only when the pattern passes so both errors never appear together.
     */
    private static void appendActionKeyFormatErrors(String actionKey, List<String> errors) {
        if (!SAFE_ID.matcher(actionKey).matches()) {
            errors.add("Action key must use lowercase letters, numbers, and underscores only.");
        } else if (actionKey.length() < MIN_ACTION_KEY_LENGTH) {
            errors.add("Action key must be at least " + MIN_ACTION_KEY_LENGTH + " characters.");
        } else if (actionKey.length() > MAX_ACTION_KEY_LENGTH) {
            errors.add("Action key must not exceed " + MAX_ACTION_KEY_LENGTH + " characters.");
        }
    }

    private static void validatePhrases(
            CustomCommandDefinition candidate,
            List<CustomCommandDefinition> otherCustomCommands,
            BuiltIns builtIns,
            List<String> errors
    ) {
        List<String> phrases = AiActionLocalizations.splitPhraseGroup(candidate.getPhrases());
        if (phrases.isEmpty()) {
            errors.add("At least one phrase is required.");
            return;
        }

        Set<String> builtInPhrases = builtIns.phrases();
        Set<String> seen = new HashSet<>();
        for (String phrase : phrases) {
            String normalized = normalize(phrase);
            if (!seen.add(normalized)) {
                errors.add("Duplicate phrase: " + phrase);
            }
            if (builtInPhrases.contains(normalized)) {
                errors.add("Phrase collides with a built-in action alias: " + phrase);
            }
        }

        for (CustomCommandDefinition customCommand : safeCustomCommands(otherCustomCommands)) {
            for (String phrase : phrasesUsedBy(phrases, customCommand)) {
                errors.add("Phrase collides with another custom command: " + phrase);
            }
        }
    }

    /**
     * Finds the first trigger phrase of {@code candidate} that one of {@code others} already uses, compared the
     * same way {@link #validate} compares phrases (trimmed, case-insensitive). Unlike {@code validate}, which
     * only reports that a collision exists, this names the phrase and the command that owns it, so an import
     * can tell the user exactly why a command was rejected.
     */
    public static Optional<PhraseCollision> findPhraseCollision(
            CustomCommandDefinition candidate,
            List<CustomCommandDefinition> others
    ) {
        if (candidate == null) {
            return Optional.empty();
        }
        List<String> phrases = AiActionLocalizations.splitPhraseGroup(candidate.getPhrases());
        for (CustomCommandDefinition other : safeCustomCommands(others)) {
            List<String> used = phrasesUsedBy(phrases, other);
            if (!used.isEmpty()) {
                return Optional.of(new PhraseCollision(used.getFirst().trim(), other));
            }
        }
        return Optional.empty();
    }

    /**
     * The phrases of {@code phrases}, as written, that {@code other} also uses: the one phrase comparison
     * (trimmed, case-insensitive) behind both {@link #validate} and {@link #findPhraseCollision}.
     */
    private static List<String> phrasesUsedBy(List<String> phrases, CustomCommandDefinition other) {
        Set<String> otherPhrases = normalizedPhrases(other);
        return phrases.stream().filter(phrase -> otherPhrases.contains(normalize(phrase))).toList();
    }

    /**
     * A trigger phrase that {@code owner} already uses.
     */
    public record PhraseCollision(String phrase, CustomCommandDefinition owner) {
    }

    private static void validateSteps(CustomCommandDefinition candidate, List<String> errors) {
        List<CustomCommandStep> steps = candidate.getSteps();
        if (steps.isEmpty()) {
            errors.add("At least one step is required.");
            return;
        }

        for (int i = 0; i < steps.size(); i++) {
            CustomCommandStep step = steps.get(i);
            String prefix = "Step " + (i + 1) + ": ";
            if (step == null || step.getType() == null) {
                errors.add(prefix + "type is required.");
                continue;
            }
            switch (step.getType()) {
                case SPEAK, TYPE_TEXT -> requireText(step.getText(), prefix + "text is required.", errors);
                case BINDING_TAP -> requireText(step.getBindingId(), prefix + "bindingId is required.", errors);
                case BINDING_HOLD -> {
                    requireText(step.getBindingId(), prefix + "bindingId is required.", errors);
                    requirePositive(step.getDurationMs(), prefix + "durationMs must be positive.", errors);
                }
                case DELAY -> requirePositive(step.getDurationMs(), prefix + "durationMs must be positive.", errors);
                case RAW_KEY -> requireText(step.getRawKey(), prefix + "rawKey is required.", errors);
            }
        }
    }

    private static void requireText(String value, String message, List<String> errors) {
        if (value == null || value.isBlank()) {
            errors.add(message);
        }
    }

    private static void requirePositive(int value, String message, List<String> errors) {
        if (value <= 0) {
            errors.add(message);
        }
    }

    static Set<String> builtInCommandIds() {
        Set<String> ids = new HashSet<>();
        for (String id : CommandRegistry.getInstance().byId().keySet()) {
            ids.add(normalize(id));
        }
        return ids;
    }

    /** Built-in phrases, normalized, in the session language. */
    static Set<String> builtInPhrases() {
        Set<String> floating = Set.of(
                GeneralConversationQuery.ID,
                IgnoreNonsensicalInputCommand.ID);
        Language language = SystemSession.getInstance().getLanguage();
        Set<String> phrases = new HashSet<>();
        List<IntelAction> builtIns = new ArrayList<>();
        builtIns.addAll(CommandRegistry.getInstance().byId().values());
        builtIns.addAll(QueryRegistry.getInstance().byId().values());
        for (IntelAction action : builtIns) {
            if (!floating.contains(action.id()) && AiActionAliasTextProvider.hasKey(language, action.id())) {
                AiActionLocalizations.splitPhraseGroup(
                                AiActionAliasTextProvider.getText(language, action.id()))
                        .forEach(phrase -> phrases.add(normalize(phrase)));
            }
        }
        return phrases;
    }

    private static Set<String> normalizedPhrases(CustomCommandDefinition customCommand) {
        Set<String> phrases = new HashSet<>();
        AiActionLocalizations.splitPhraseGroup(customCommand.getPhrases()).forEach(phrase -> phrases.add(normalize(phrase)));
        return phrases;
    }

    private static List<CustomCommandDefinition> safeCustomCommands(List<CustomCommandDefinition> customCommands) {
        return customCommands == null ? List.of() : customCommands;
    }

    /**
     * How action keys and phrases are compared: trimmed and lower-cased with {@link Locale#ROOT}.
     * Package-private so the import's "same command" check compares exactly as the editor does.
     */
    static String normalize(String value) {
        return value == null ? "" : value.trim().toLowerCase(Locale.ROOT);
    }
}
