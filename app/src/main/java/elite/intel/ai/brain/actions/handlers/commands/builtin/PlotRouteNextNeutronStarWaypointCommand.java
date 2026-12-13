package elite.intel.ai.brain.actions.handlers.commands.builtin;

import com.google.gson.JsonObject;
import elite.intel.ai.brain.actions.handlers.commands.IntelCommand;
import elite.intel.ai.brain.actions.handlers.commands.RegisterCommand;
import elite.intel.ai.brain.vega.VegaRuntime;
import elite.intel.crew.CrewStation;
import elite.intel.db.dao.NeutronStarRouteDao;
import elite.intel.db.managers.NeutronStarRouteManager;
import elite.intel.gameapi.inputs.RoutePlotter;
import elite.intel.session.Status;
import elite.intel.util.StringUtls;

/**
 * Owns its own execution: body migrated 1:1 from the legacy PlotRouteToNextNeutronStarHandler,
 * routed through CommandRegistry via the self-describing model.
 */
@RegisterCommand(station = CrewStation.NAVIGATION)
public final class PlotRouteNextNeutronStarWaypointCommand implements IntelCommand {
    public static final String ID = "plot_route_next_neutron_star_waypoint";

    @Override
    public String llmDescription() {
        return "Plot a route to the next waypoint on the previously calculated neutron-star route.";
    }


    private final NeutronStarRouteManager neutronStarRouteManager = NeutronStarRouteManager.getInstance();

    @Override
    public String id() {
        return ID;
    }

    /**
     * Route plotting is available anywhere in the game, so the command is offered everywhere.
     */
    @Override
    public boolean isVisibleForLLM(Status status) {
        return true;
    }

    @Override
    public String execute(JsonObject params, String responseText) {
        NeutronStarRouteDao.Route route = neutronStarRouteManager.getNeutronStarRoute();
        if (route == null || route.getLegs().isEmpty() || route.getLegs().getFirst() == null) {
            return StringUtls.localizedResponse("handler.neutronRoute.notFound");
        }

        String systemName = route.getLegs().getFirst().getSystemName();
        VegaRuntime.narrator().filler(StringUtls.localizedResponse("handler.neutronRoute.plotting", systemName), false);
        RoutePlotter plotter = new RoutePlotter();
        return plotter.plotRoute(systemName);
    }
}
