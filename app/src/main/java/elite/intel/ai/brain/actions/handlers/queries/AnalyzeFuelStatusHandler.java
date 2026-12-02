package elite.intel.ai.brain.actions.handlers.queries;

import com.google.gson.JsonObject;
import elite.intel.ai.brain.actions.handlers.queries.struct.AiDataStruct;
import elite.intel.gameapi.fuel.RefuelPlan;
import elite.intel.gameapi.fuel.RefuelPlanState;
import elite.intel.gameapi.gamestate.dtos.GameEvents;
import elite.intel.gameapi.journal.events.dto.shiploadout.ShipLoadOutDto;
import elite.intel.session.PlayerSession;
import elite.intel.session.Status;
import elite.intel.util.StringUtls;
import elite.intel.util.yaml.ToYamlConvertable;
import elite.intel.util.yaml.YamlFactory;

public class AnalyzeFuelStatusHandler extends BaseQueryAnalyzer implements IntelQuery {

    @Override public String id() { return "analyze_fuel_status_handler"; }

    @Override public JsonObject handle(String action, JsonObject params, String originalUserInput) throws Exception {
        //GameEventBus.publish(new AiVoxResponseEvent("Analyzing ship's data. Stand by."));
        //TODO: Convert info in to dtos, and write logic to figure out how much fuel is used per maximum range jump.
        PlayerSession playerSession = PlayerSession.getInstance();
        Status status = Status.getInstance();
        GameEvents.StatusEvent fuelStatus =status.getStatus();
        ShipLoadOutDto loadout = playerSession.getShipLoadout();

        if (loadout == null) {
            return process(StringUtls.localizedResponse("query.noData"));
        }

        Double currentFuel = null;
        Double currentReserve = null;
        if (fuelStatus != null && fuelStatus.getFuel() != null) {
            currentFuel = fuelStatus.getFuel().getFuelMain();
            currentReserve = fuelStatus.getFuel().getFuelReservoir();
        }

        Double mainTankCapacity = loadout.getFuelCapacity() != null ? loadout.getFuelCapacity().getMainTank() : null;
        Double reserveTankCapacity = loadout.getFuelCapacity() != null ? loadout.getFuelCapacity().getReserveTank() : null;

        String instructions = """
                Answer the user's question about ship fuel status.
                
                Data fields:
                - currentFuel: current fuel in main tank in tons
                - currentReserve: current fuel in reserve tank in tons
                - mainTankCapacity: maximum main tank capacity in tons
                - reserveTankCapacity: maximum reserve tank capacity in tons
                - maxJumpRange: maximum single jump range in light years
                - refuelPlan: for a ship with no fuel scoop on a plotted route, where to refuel, or null

                Rules:
                - Answer only the specific value the user asked about.
                - If a value is null, say it is not available.
                """;

        return process(new AiDataStruct(instructions, new DataDto(currentFuel, currentReserve, mainTankCapacity, reserveTankCapacity, loadout.getMaxJumpRange(),
                RefuelPlanState.getInstance().plan().map(AnalyzeFuelStatusHandler::describe).orElse(null))), originalUserInput);
    }


    /**
     * The refuel plan in one English sentence for the model, or null when there is nothing to say.
     */
    static String describe(RefuelPlan plan) {
        return switch (plan) {
            case RefuelPlan.NoStop ignored -> "No refuel stop needed on this route.";
            case RefuelPlan.OnRoute stop -> "Refuel at " + stop.station().stationName() + " in "
                    + stop.station().starSystem() + ", jump " + stop.jump() + " of " + stop.totalJumps() + ".";
            case RefuelPlan.Detour detour -> "Refuel at " + detour.station().stationName() + " in "
                    + detour.station().starSystem() + ", one jump off the route after jump " + detour.afterJump() + ".";
            case RefuelPlan.Unreachable unreachable -> "The route runs out of fuel after jump "
                    + unreachable.jumpsPossible() + " and no station to refuel was found within reach.";
        };
    }

    record DataDto(Double currentFuel, Double currentReserve, Double mainTankCapacity, Double reserveTankCapacity,
                   double maxJumpRange, String refuelPlan) implements ToYamlConvertable {
        @Override public String toYaml() {
            return YamlFactory.toYaml(this);
        }
    }
}
