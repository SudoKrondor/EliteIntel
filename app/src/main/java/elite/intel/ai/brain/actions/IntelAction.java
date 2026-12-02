package elite.intel.ai.brain.actions;

import com.google.gson.JsonObject;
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
     * Whether this action works only while the commander is in the game (see {@link Status#isInGame()}).
     * Such an action is not offered at all while the game is closed or at its main menu, whatever
     * {@link #isVisibleForLLM} says. Queries read what the app has stored, so by default they are offered
     * either way.
     */
    default boolean needsGameLoaded() {
        return false;
    }

    /**
     * Selects which commander text is passed to {@link #handle}. Most handlers need the original utterance;
     * commands that validate model-visible wording may opt into the canonical match text.
     */
    default String executionInput(String originalInput, String matchInput) {
        return originalInput;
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
