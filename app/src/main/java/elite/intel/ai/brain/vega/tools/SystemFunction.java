package elite.intel.ai.brain.vega.tools;

import elite.intel.ai.brain.actions.IntelAction;
import elite.intel.ai.brain.vega.model.ThoughtSource;

import elite.intel.ai.brain.actions.ActionParameterSpec;
import java.util.List;
import java.util.Set;

/**
 * Self-describing VEGA system function (speak or request_input), modeled on
 * {@code IntelCommand} and - like every other invokable tool -
 * an {@link IntelAction}: it owns its metadata (id, parameter schema via {@link IntelAction#parameters()},
 * the sources that may use it, an English model-facing {@link IntelAction#llmDescription()}) and its
 * execution via {@link IntelAction#handle}. It is auto-discovered by {@link SystemFunctionRegistry}.
 * <p>
 * Because system functions are {@code IntelAction}s, the {@code ExecutionGateway} runs them through the
 * exact same {@code handle} path as commands/queries/macros and stays agnostic to the tool kind. A
 * function reaches the gateways/state it needs statically via {@code VegaRuntime}.
 */
public interface SystemFunction extends IntelAction {

    /** Thought sources allowed to use this function (COMMANDER and/or EVENT). */
    Set<ThoughtSource> sources();

    /** The model-facing description for a thought of the given source; the same for both unless overridden. */
    default String llmDescription(ThoughtSource source) {
        return llmDescription();
    }

    /** The parameters as described to a thought of the given source; the same for both unless overridden. */
    default List<ActionParameterSpec> parameters(ThoughtSource source) {
        return parameters();
    }

    /** Whether this function is offered to a thought of the given source. */
    default boolean availableFor(ThoughtSource source) {
        return sources().contains(source);
    }
}
