package elite.intel.ai.brain.vega.tools;

import elite.intel.ai.brain.actions.IntelAction;
import elite.intel.ai.brain.actions.handlers.commands.CommandRegistry;
import elite.intel.ai.brain.actions.handlers.commands.custom.CustomCommandRegistry;
import elite.intel.ai.brain.actions.handlers.queries.QueryRegistry;
import elite.intel.crew.CrewStation;

import java.util.function.Function;

/**
 * Resolves a tool-call id to its {@link IntelActionType}, so a {@code Thought} can tell what kind of thing
 * the LLM invoked. Commands and queries have handler-owned outcomes, macros narrate their own steps, and system
 * functions apply their individual interaction policy.
 * <p>
 * The resolution is a registry lookup; it is injected (a test seam) so unit tests need not load the
 * command/query/macro/system-function registries.
 */
public final class IntelActionTypeResolver {

    /** The kind of action behind a tool-call id. */
    public enum IntelActionType {
        /** Built-in command ({@code IntelCommand}): a side effect with a handler-owned spoken outcome. */
        COMMAND,
        /** Read-only query ({@code IntelQuery}): a handler-owned spoken answer. */
        QUERY,
        /** User-defined macro (custom command). */
        MACRO,
        /**
         * VEGA system function such as {@code speak} or {@code request_input}.
         */
        SYSTEM,
        /** Id not found in any registry. */
        UNKNOWN;

        /**
         * Whether this is a game action the LLM invoked - a command, query or macro - as opposed to a VEGA
         * system function or an unknown id. Queries receive a tool-call id for completed-record replay, and every
         * game action is reported as the turn's execution outcome. The single owner of that grouping.
         */
        public boolean isGameAction() {
            return this == COMMAND || this == QUERY || this == MACRO;
        }
    }

    private final Function<String, IntelActionType> resolver;
    private final Function<String, CrewStation> stations;

    /** Production: resolve against the live registries. */
    public IntelActionTypeResolver() {
        this(IntelActionTypeResolver::resolveFromRegistries);
    }

    /**
     * Seam for tests/advanced wiring: supply the id-to-{@link IntelActionType} resolver directly. Stations are read
     * from the live registries, which a test that never loads them sees as VEGA for every id.
     */
    public IntelActionTypeResolver(Function<String, IntelActionType> resolver) {
        this(resolver, IntelActionTypeResolver::stationFromRegistries);
    }

    /** Seam for tests: supply both the type and the crew station of each id. */
    public IntelActionTypeResolver(Function<String, IntelActionType> resolver, Function<String, CrewStation> stations) {
        this.resolver = resolver;
        this.stations = stations;
    }

    public IntelActionType resolve(String actionId) {
        return resolver.apply(actionId);
    }

    /**
     * The crew station that speaks the outcome of the command or query behind {@code actionId}; VEGA for anything
     * else - a macro, a system function, an unknown id.
     */
    public CrewStation stationOf(String actionId) {
        return stations.apply(actionId);
    }

    private static CrewStation stationFromRegistries(String actionId) {
        IntelAction action = CommandRegistry.getInstance().byId().get(actionId);
        if (action == null) {
            action = QueryRegistry.getInstance().byId().get(actionId);
        }
        return action == null ? CrewStation.VEGA : action.crewStation();
    }

    private static IntelActionType resolveFromRegistries(String actionId) {
        if (CommandRegistry.getInstance().byId().containsKey(actionId)) {
            return IntelActionType.COMMAND;
        }
        if (QueryRegistry.getInstance().byId().containsKey(actionId)) {
            return IntelActionType.QUERY;
        }
        if (SystemFunctionRegistry.getInstance().byId().containsKey(actionId)) {
            return IntelActionType.SYSTEM;
        }
        if (isMacro(actionId)) {
            return IntelActionType.MACRO;
        }
        return IntelActionType.UNKNOWN;
    }

    private static boolean isMacro(String actionId) {
        return CustomCommandRegistry.getInstance().routable().stream()
                .anyMatch(macro -> actionId.equals(macro.getActionKey()));
    }
}
