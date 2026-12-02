package elite.intel.ai.brain.actions.handlers.commands.builtin;

import com.google.gson.JsonObject;
import elite.intel.ai.brain.actions.handlers.commands.IntelCommand;
import elite.intel.ai.brain.actions.handlers.commands.RegisterCommand;
import elite.intel.ai.brain.vega.VegaRuntime;
import elite.intel.db.FuzzySearch;
import elite.intel.db.managers.MonetizeRouteManager;
import elite.intel.db.managers.ReminderManager;
import elite.intel.db.managers.ShipManager;
import elite.intel.db.managers.ShipRouteManager;
import elite.intel.gameapi.search.edsm.monetize.MonetizeRoute;
import elite.intel.session.Status;
import elite.intel.util.StringUtls;

/**
 * Owns its own execution: body migrated 1:1 from the legacy MonetizeRouteHandler,
 * routed through CommandRegistry via the self-describing model.
 */
@RegisterCommand
public final class MonetizeRouteCommand implements IntelCommand {
    public static final String ID = "monetize_route";

    @Override
    public String llmDescription() {
        return "Find a profitable buy/sell commodity pair along the currently plotted route and save it as a reminder, to earn credits while travelling.";
    }


    private final MonetizeRouteManager monetizeRouteManager = MonetizeRouteManager.getInstance();
    private final ReminderManager reminderManager = ReminderManager.getInstance();

    @Override
    public String id() {
        return ID;
    }

    /** Touches only the app, so it is still offered with the game closed or at its main menu. */
    @Override
    public boolean needsGameLoaded() {
        return false;
    }

    /** App-side trade optimization (no game input); executable in any location. */
    @Override
    public boolean isVisibleForLLM(Status status) {
        return true;
    }

    @Override
    public String execute(JsonObject params, String responseText) {
        ShipManager shipManager = ShipManager.getInstance();
        if (shipManager.getShip() == null || shipManager.getShip().getCargoCapacity() < 1) {
            return StringUtls.localizedResponse("handler.tradeRoute.shipNoCapacity");
        }
        if (ShipRouteManager.getInstance().getOrderedRoute().isEmpty()) {
            return StringUtls.localizedResponse("handler.tradeRoute.noRoutePlotted");
        }
        VegaRuntime.narrator().filler(StringUtls.localizedResponse("handler.tradeRoute.searchingMarkets"), false);

        MonetizeRoute.TradeTransaction tradeTuple = monetizeRouteManager.monetizeRoute();

        if (tradeTuple == null) {
            return StringUtls.localizedResponse("handler.tradeRoute.noTradeFound");
        } else {
            // WHY: EDSM names goods in English only. The commander needs the word their market board shows.
            String commodity = FuzzySearch.localizedCommodityName(tradeTuple.getSource().getCommodity());
            String reminder = StringUtls.localizedResponse("handler.tradeRoute.tradeReminder",
                    tradeTuple.getSource().getStarSystem(),
                    tradeTuple.getSource().getStationName(),
                    commodity,
                    tradeTuple.getDestination().getStarSystem(),
                    tradeTuple.getDestination().getStationName());

            // The reminder is for arrival at the source system, so it starts at the port, not the system.
            reminderManager.setReminder(StringUtls.localizedResponse("handler.tradeRoute.reminder",
                            tradeTuple.getSource().getStationName(),
                            commodity,
                            tradeTuple.getDestination().getStarSystem(),
                            tradeTuple.getDestination().getStationName()),
                    tradeTuple.getSource().getStarSystem());

            return StringUtls.localizedResponse("handler.tradeRoute.tradeFound", reminder);
        }
    }
}
