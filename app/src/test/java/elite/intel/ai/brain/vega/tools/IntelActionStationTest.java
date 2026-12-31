package elite.intel.ai.brain.vega.tools;

import elite.intel.ai.brain.actions.handlers.commands.builtin.OpenFssScanSystemCommand;
import elite.intel.ai.brain.actions.handlers.commands.builtin.SleepCommand;
import elite.intel.ai.brain.actions.handlers.queries.AnalyzeLocalOutfittingQuery;
import elite.intel.crew.CrewStation;
import elite.intel.ai.brain.actions.handlers.commands.CommandRegistry;
import elite.intel.ai.brain.actions.handlers.queries.QueryRegistry;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * A tool's spoken result is voiced by the station its action is registered to ({@code @RegisterCommand(station =
 * ...)}), decided in code from the registries and never by the LLM. An action that names none, a system function,
 * and a name the registries do not know are all VEGA's.
 */
class IntelActionStationTest {

    private final IntelActionTypeResolver resolver = new IntelActionTypeResolver();

    /** Without this the test passed only when an earlier one in the same JVM had loaded them. */
    @BeforeAll
    static void loadRegistries() {
        CommandRegistry.getInstance().load();
        QueryRegistry.getInstance().load();
    }

    @Test
    void anActionIsVoicedByTheStationItIsRegisteredTo() {
        assertEquals(CrewStation.SCIENCE, resolver.stationOf(new OpenFssScanSystemCommand().id()));
        assertEquals(CrewStation.LOGISTICS, resolver.stationOf(AnalyzeLocalOutfittingQuery.ID));
    }

    @Test
    void everythingElseIsVegas() {
        assertEquals(CrewStation.VEGA, resolver.stationOf(new SleepCommand().id()), "VEGA's own controls");
        assertEquals(CrewStation.VEGA, resolver.stationOf("speak"), "a system function");
        assertEquals(CrewStation.VEGA, resolver.stationOf("no_such_tool"));
    }
}
