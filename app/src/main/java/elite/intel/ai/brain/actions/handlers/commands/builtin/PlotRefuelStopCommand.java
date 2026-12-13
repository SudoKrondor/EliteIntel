package elite.intel.ai.brain.actions.handlers.commands.builtin;

import com.google.gson.JsonObject;
import elite.intel.ai.brain.actions.handlers.commands.IntelCommand;
import elite.intel.ai.brain.actions.handlers.commands.RegisterCommand;
import elite.intel.crew.CrewStation;
import elite.intel.db.managers.ShipRouteManager;
import elite.intel.gameapi.fuel.RefuelPlan;
import elite.intel.gameapi.fuel.RefuelPlanState;
import elite.intel.gameapi.inputs.RoutePlotter;
import elite.intel.session.Status;
import elite.intel.util.StringUtls;

import java.util.Optional;

/**
 * "Plot the refuel stop" - flies a ship without a fuel scoop to the station VEGA found one jump off its route.
 * <p>
 * The galaxy map holds one destination, so plotting the stop replaces the route. The route's destination is
 * remembered for {@link ReplotRouteCommand}; nothing plots back to it on its own.
 */
@RegisterCommand(station = CrewStation.NAVIGATION)
public final class PlotRefuelStopCommand implements IntelCommand {
    public static final String ID = "plot_refuel_stop";

    private final RefuelPlanState state = RefuelPlanState.getInstance();

    @Override
    public String llmDescription() {
        return "Plot a route to the refuel stop VEGA found one jump off the route, for a ship with no fuel scoop. "
                + "Remembers the route's destination so the route can be re-plotted after refuelling.";
    }

    @Override
    public String id() {
        return ID;
    }

    /**
     * Only while the plan is a detour: a stop on the route needs no plotting.
     */
    @Override
    public boolean isVisibleForLLM(Status status) {
        return detour().isPresent();
    }

    @Override
    public String execute(JsonObject params, String responseText) {
        Optional<RefuelPlan.Detour> detour = detour();
        if (detour.isEmpty()) return StringUtls.localizedResponse("handler.refuelStop.none");

        String stopSystem = detour.get().station().starSystem();
        String destination = ShipRouteManager.getInstance().getDestination();
        if (destination != null && !destination.equalsIgnoreCase(stopSystem)) {
            state.startDetour(destination, stopSystem);
        }
        String answer = StringUtls.localizedResponse("handler.refuelStop.plotted",
                detour.get().station().stationName(), stopSystem);
        return new RoutePlotter().plotRouteAnd(answer, stopSystem);
    }

    private Optional<RefuelPlan.Detour> detour() {
        return state.plan()
                .filter(RefuelPlan.Detour.class::isInstance)
                .map(RefuelPlan.Detour.class::cast);
    }
}
