package elite.intel.ai.brain.actions.handlers.commands.custom;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * A user-defined customCommand: a named sequence of keystroke steps triggered by voice phrases.
 * <p>
 * Custom commands take no arguments. They are the VoiceAttack-style layer sitting alongside the
 * built-in actions - a key sequence the game has no single binding for - so there is nothing for a
 * spoken value to act on and the LLM is never asked to extract one.
 * <p>
 * Identity model:
 * <ul>
 *   <li>{@code id} – the database row's id, assigned by SQLite when the command is first saved and {@code null}
 *       until then. It never leaves the database: files carry no id this app reads (see
 *       {@link CustomCommandExportImportService}), so no file can make two commands share one.</li>
 *   <li>{@code actionKey} – the routing token used by the LLM, handler map, and logs; generated from the phrases in
 *       the editor. {@code null} means the command is <em>parked</em>: it is kept and shown, and never runs, until the
 *       commander gives it a key of its own.</li>
 * </ul>
 */
public final class CustomCommandDefinition {

    private final Long id;
    /** LLM-facing action token; unique among custom commands, or {@code null} while the command is parked. */
    private final String actionKey;
    private final String name;
    private final String description;
    /**
     * Comma-separated trigger phrases in the same format as alias provider keys,
     * e.g. {@code "deploy for landing, landing configuration"}.
     */
    private final String phrases;
    private final List<CustomCommandStep> steps;

    /**
     * @param id        the database row's id, or {@code null} for a command not saved yet
     * @param actionKey the routing token, or {@code null} (or blank) for a parked command
     */
    public CustomCommandDefinition(Long id, String actionKey, String name, String description, String phrases,
                                   List<CustomCommandStep> steps) {
        this.id = id;
        this.actionKey = actionKey == null || actionKey.isBlank() ? null : actionKey;
        this.name = name;
        this.description = description == null ? "" : description;
        this.phrases = phrases;
        this.steps = steps == null
                ? Collections.emptyList()
                : Collections.unmodifiableList(new ArrayList<>(steps));
    }

    /**
     * Checks what every stored command must have: a name, at least one phrase, and steps that each carry what their
     * type needs. The action key is not checked here: a command without one is parked, not broken.
     *
     * @throws IllegalArgumentException naming the first thing missing
     */
    public void validate() {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("CustomCommand " + label() + ": name is blank");
        }
        if (phrases == null || phrases.isBlank()) {
            throw new IllegalArgumentException("CustomCommand " + label() + ": phrases is blank");
        }
        if (steps.isEmpty()) {
            throw new IllegalArgumentException("CustomCommand " + label() + ": steps list is empty");
        }
        for (int i = 0; i < steps.size(); i++) {
            if (steps.get(i) == null) {
                throw new IllegalArgumentException("CustomCommand " + label() + ": step " + i + " is null");
            }
            steps.get(i).validate(i);
        }
    }

    /** True when the command has no action key: it is shown, and never runs. */
    public boolean isParked() {
        return actionKey == null;
    }

    /** This command as saved under the database's {@code id}. */
    public CustomCommandDefinition withId(long id) {
        return new CustomCommandDefinition(id, actionKey, name, description, phrases, steps);
    }

    /** This command without its action key: parked. */
    public CustomCommandDefinition parked() {
        return new CustomCommandDefinition(id, null, name, description, phrases, steps);
    }

    /**
     * True when {@code other} is this command in everything but its id.
     */
    public boolean sameContentAs(CustomCommandDefinition other) {
        return other != null
                && Objects.equals(actionKey, other.actionKey)
                && Objects.equals(name, other.name)
                && Objects.equals(description, other.description)
                && Objects.equals(phrases, other.phrases)
                && steps.equals(other.steps);
    }

    /**
     * Returns the ordered list of distinct binding IDs used by {@link CustomCommandStep.Type#BINDING_TAP}
     * and {@link CustomCommandStep.Type#BINDING_HOLD} steps. Every other step type is excluded.
     * Duplicate binding IDs appear only once, in
     * first-occurrence order.
     */
    public List<String> distinctBindingIds() {
        return steps.stream()
                .filter(s -> s.getType() == CustomCommandStep.Type.BINDING_TAP
                          || s.getType() == CustomCommandStep.Type.BINDING_HOLD)
                .map(CustomCommandStep::getBindingId)
                .filter(bid -> bid != null && !bid.isBlank())
                .distinct()
                .toList();
    }

    private String label() {
        return name != null && !name.isBlank() ? "'" + name + "'" : actionKey != null ? actionKey : "(unnamed)";
    }

    /** The database row's id, or {@code null} for a command not saved yet. */
    public Long getId() { return id; }
    /** The routing token, or {@code null} while the command is parked. */
    public String getActionKey() { return actionKey; }
    public String getName() { return name; }
    /** Returns description or empty string if not set. */
    public String getDescription() { return description; }
    public String getPhrases() { return phrases; }
    public List<CustomCommandStep> getSteps() { return steps; }
}
