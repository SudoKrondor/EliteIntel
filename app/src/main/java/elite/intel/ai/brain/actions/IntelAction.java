package elite.intel.ai.brain.actions;

import com.google.gson.JsonObject;
import elite.intel.ai.brain.actions.handlers.commands.RegisterCommand;
import elite.intel.ai.brain.actions.handlers.queries.RegisterQuery;
import elite.intel.crew.CrewStation;
import elite.intel.session.Status;
import java.util.List;

/**
 * Self-describing, invokable action shared by IntelCommand and IntelQuery.
 * Carries both the metadata the LLM action-map generator needs (stable id,
 * context visibility, parameter schema) and the runtime dispatch contract
 * {@link #handle}. Built-in commands/queries and runtime executors (e.g.
 * {@code CustomCommandHandler}) implement this single contract, so the
 * command/query handler maps are keyed on IntelAction.
 */
public interface IntelAction {
    String id();

    /** Whether this action may be exposed or delegated through the given invocation surface. */
    default boolean isAvailableIn(IntelActionContext context) {
        return true;
    }

    default boolean isVisibleForLLM(Status status) {
        return true;
    }

    /**
     * Whether this action is offered only while the commander is in the game (see {@link Status#isInGame()})
     * and the game's window has the focus. True for every command and query: one rule the commander can count
     * on beats a list of exceptions they cannot guess (2026-12-03). Only VEGA's own controls - wake, sleep,
     * interrupt - override it with false, because a fresh install starts asleep at the main menu.
     * <p>
     * An action that needs the game is not offered at all while it is closed, at its main menu or behind
     * another window, whatever {@link #isVisibleForLLM} says; a turn left with nothing to offer is told to
     * switch to the game. Only the developer's switch {@link elite.intel.session.window.WithoutGame} lifts this.
     */
    default boolean needsGameInFocus() {
        return true;
    }

    /**
     * Selects which commander text is passed to {@link #handle}. Most handlers need the original utterance;
     * commands that validate model-visible wording may opt into the canonical match text.
     */
    default String executionInput(String originalInput, String matchInput) {
        return originalInput;
    }

    /**
     * The crew station that speaks this action's outcome, as its {@code @RegisterCommand} or {@code @RegisterQuery}
     * declares it. VEGA for anything not declared there: a custom command, a VEGA system function.
     */
    default CrewStation crewStation() {
        RegisterCommand command = getClass().getAnnotation(RegisterCommand.class);
        if (command != null) return command.station();
        RegisterQuery query = getClass().getAnnotation(RegisterQuery.class);
        return query != null ? query.station() : CrewStation.VEGA;
    }

    default List<ActionParameterSpec> parameters() {
        return List.of();
    }

    /**
     * Short English, provider-facing purpose of this action for tool-calling: what it does and what it
     * returns or affects. Authored in English on purpose (single cache prefix, English VEGA prompt);
     * distinct from the localized, UI-facing description behind {@code descriptionKey()}. Empty by default:
     * an unauthored action then falls back to its example phrases in the rendered tool description.
     */
    default String llmDescription() {
        return "";
    }

    /**
     * Executes this action. For commands the returned value is ignored
     * (side-effect only); for queries it carries the response payload as JSON.
     *
     * @param action the invoked action id
     * @param params invocation parameters extracted by the LLM
     * @param text   the command response text, or the original user input for queries
     * @return query response payload, or {@code null} for side-effect-only commands
     */
    JsonObject handle(String action, JsonObject params, String text) throws Exception;
}
