package elite.intel.ai.brain.actions.handlers.commands.custom;

import elite.intel.ai.brain.i18n.AiActionLocalizations;

import java.util.*;

/**
 * Why a stored custom command needs the commander: the flags the commands tab and the editor show.
 * <p>
 * Worked out from the commands and the built-ins each time it is asked, never stored, so it cannot go stale - not
 * after an edit, and not after a change of app language, which changes the built-in aliases. The rules mirror what
 * the running app does: a phrase a built-in already has, or an earlier command has, is skipped when the action map
 * is built ({@link CustomCommandRegistry#contributeToActionMap}), so the command still runs, without that phrase.
 * <p>
 * Only commands moved from an old file or restored from a backup can be flagged: the editor and an import refuse
 * every one of these problems.
 */
public final class CustomCommandAttention {

    private CustomCommandAttention() {
    }

    /**
     * The reasons each command of {@code commands} needs attention, by command id. A command with none is absent.
     *
     * @param commands every stored command, in the registry's order
     */
    public static Map<Long, List<Reason>> of(List<CustomCommandDefinition> commands) {
        return of(commands, CustomCommandValidator.builtIns());
    }

    static Map<Long, List<Reason>> of(List<CustomCommandDefinition> commands,
                                      CustomCommandValidator.BuiltIns builtIns) {
        Map<String, CustomCommandDefinition> phraseOwners = phraseOwners(commands, builtIns);
        Map<Long, List<Reason>> byId = new HashMap<>();
        for (CustomCommandDefinition command : commands) {
            List<Reason> reasons = reasons(command, commands, phraseOwners, builtIns);
            if (!reasons.isEmpty()) {
                byId.put(command.getId(), List.copyOf(reasons));
            }
        }
        return byId;
    }

    /**
     * Which running command each phrase reaches: the first one to have it, as the action map is built. A built-in
     * phrase reaches no custom command.
     */
    private static Map<String, CustomCommandDefinition> phraseOwners(List<CustomCommandDefinition> commands,
                                                                     CustomCommandValidator.BuiltIns builtIns) {
        Map<String, CustomCommandDefinition> owners = new HashMap<>();
        for (CustomCommandDefinition command : commands) {
            if (command.isParked()) continue;
            for (String phrase : AiActionLocalizations.splitPhraseGroup(command.getPhrases())) {
                String normalized = CustomCommandValidator.normalize(phrase);
                if (!builtIns.phrases().contains(normalized)) {
                    owners.putIfAbsent(normalized, command);
                }
            }
        }
        return owners;
    }

    private static List<Reason> reasons(CustomCommandDefinition command, List<CustomCommandDefinition> commands,
                                        Map<String, CustomCommandDefinition> phraseOwners,
                                        CustomCommandValidator.BuiltIns builtIns) {
        List<Reason> reasons = new ArrayList<>();
        if (command.isParked()) {
            reasons.add(new Parked());
        }
        for (String phrase : AiActionLocalizations.splitPhraseGroup(command.getPhrases())) {
            String normalized = CustomCommandValidator.normalize(phrase);
            CustomCommandDefinition owner = phraseOwners.get(normalized);
            if (builtIns.phrases().contains(normalized)) {
                reasons.add(new PhraseIsBuiltIn(phrase.trim()));
            } else if (owner != null && !Objects.equals(owner.getId(), command.getId())) {
                reasons.add(new PhraseTaken(phrase.trim(), owner.getName()));
            }
        }
        similarKeyOwner(command, commands, builtIns).ifPresent(other -> reasons.add(new KeyLike(other)));
        return reasons;
    }

    /**
     * The name of the other command, or the id of the built-in one, whose key is almost the same as this command's.
     */
    private static Optional<String> similarKeyOwner(CustomCommandDefinition command,
                                                    List<CustomCommandDefinition> commands,
                                                    CustomCommandValidator.BuiltIns builtIns) {
        if (command.isParked()) {
            return Optional.empty();
        }
        Optional<String> custom = commands.stream()
                .filter(other -> !Objects.equals(other.getId(), command.getId()))
                .filter(other -> ActionKeySimilarity.nearlySame(other.getActionKey(), command.getActionKey()))
                .map(CustomCommandDefinition::getName)
                .findFirst();
        if (custom.isPresent()) {
            return custom;
        }
        return ActionKeySimilarity.firstNearlySame(command.getActionKey(), builtIns.commandIds());
    }

    /** Why a command needs attention. */
    public sealed interface Reason permits Parked, PhraseIsBuiltIn, PhraseTaken, KeyLike {
    }

    /** The command has no action key, so it never runs until it is given one. */
    public record Parked() implements Reason {
    }

    /** {@code phrase} is a built-in command's phrase, so it never reaches this command. */
    public record PhraseIsBuiltIn(String phrase) implements Reason {
    }

    /** {@code phrase} reaches {@code ownerName}, an earlier command, so it never reaches this one. */
    public record PhraseTaken(String phrase, String ownerName) implements Reason {
    }

    /** This command's key is almost the same as {@code otherName}'s: another command's name, or a built-in's id. */
    public record KeyLike(String otherName) implements Reason {
    }
}
