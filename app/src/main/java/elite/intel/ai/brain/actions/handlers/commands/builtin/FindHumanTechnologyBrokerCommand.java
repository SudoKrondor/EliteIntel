package elite.intel.ai.brain.actions.handlers.commands.builtin;

import com.google.gson.JsonObject;
import elite.intel.ai.brain.actions.handlers.commands.IntelCommand;
import elite.intel.ai.brain.actions.handlers.commands.RegisterCommand;
import elite.intel.ai.brain.vega.VegaRuntime;
import elite.intel.crew.CrewStation;
import elite.intel.gameapi.inputs.RoutePlotter;
import elite.intel.gameapi.search.spansh.station.TradersAndBrokersSearch;
import elite.intel.gameapi.search.spansh.station.traderandbroker.BrokerType;
import elite.intel.session.Status;
import elite.intel.util.StringUtls;
import elite.intel.util.json.GetNumberFromParam;

/**
 * Self-describing "find human technology broker" command.
 * Owns its own execution: body migrated 1:1 from the legacy FindHumanTechnologyBrokerHandler,
 * routed through CommandRegistry via the self-describing model.
 */
@RegisterCommand(station = CrewStation.LOGISTICS)
public final class FindHumanTechnologyBrokerCommand implements IntelCommand {
    public static final String ID = "find_human_technology_broker";

    @Override
    public String llmDescription() {
        return "Find and plot a route to the nearest Human technology broker (unlocks tech-broker modules).";
    }


    private static final int DEFAULT_RANGE = 250;

    @Override
    public String id() {
        return ID;
    }

    /// Route plotting available anywhere in the game
    @Override
    public boolean isVisibleForLLM(Status status) {
        return true;
    }

    @Override
    public String execute(JsonObject params, String responseText) {
        Number range = GetNumberFromParam.extractRangeParameter(params, DEFAULT_RANGE);
        VegaRuntime.narrator().filler(StringUtls.localizedResponse("handler.broker.searching", BrokerType.HUMAN.getType()), false);
        TradersAndBrokersSearch search = TradersAndBrokersSearch.getInstance();
        RoutePlotter routePlotter = new RoutePlotter();
        String location = search.location(null, BrokerType.HUMAN, range);
        if (location == null) {
            return StringUtls.localizedResponse("handler.broker.noHuman");
        }

        return routePlotter.plotRoute(location);
    }
}
