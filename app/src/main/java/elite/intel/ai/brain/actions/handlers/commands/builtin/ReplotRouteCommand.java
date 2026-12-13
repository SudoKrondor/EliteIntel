package elite.intel.ai.brain.actions.handlers.commands.builtin;

import com.google.gson.JsonObject;
import elite.intel.ai.brain.actions.handlers.commands.IntelCommand;
import elite.intel.ai.brain.actions.handlers.commands.RegisterCommand;
import elite.intel.crew.CrewStation;
import elite.intel.gameapi.fuel.RefuelPlanState;
import elite.intel.gameapi.inputs.RoutePlotter;
import elite.intel.session.Status;
import elite.intel.util.StringUtls;

import java.util.Optional;

/**
 * "Re-plot the route" - after a detour to a refuel stop, plots from wherever the ship is to the destination the
 * detour left behind.
 * <p>
 * The game picks the jumps from here: the old route is not rejoined, because only the destination matters.
 */
@RegisterCommand(station = CrewStation.NAVIGATION)
public final class ReplotRouteCommand implements IntelCommand {
    public static final String ID = "replot_route";

    private final RefuelPlanState state = RefuelPlanState.getInstance();

    @Override
    public String llmDescription() {
        return "Re-plot the route to the destination remembered before a detour to a refuel stop, "
                + "from where the ship is now.";
    }

    @Override
    public String id() {
        return ID;
    }

    /**
     * Only while a detour has left a destination to go back to.
     */
    @Override
    public boolean isVisibleForLLM(Status status) {
        return state.rememberedDestination().isPresent();
    }

    @Override
    public String execute(JsonObject params, String responseText) {
        Optional<String> destination = state.rememberedDestination();
        if (destination.isEmpty()) return StringUtls.localizedResponse("handler.replotRoute.none");
        return new RoutePlotter().plotRouteAnd(
                StringUtls.localizedResponse("handler.replotRoute.plotted", destination.get()), destination.get());
    }
}
