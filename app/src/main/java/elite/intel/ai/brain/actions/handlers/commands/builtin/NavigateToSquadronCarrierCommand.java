package elite.intel.ai.brain.actions.handlers.commands.builtin;

import com.google.gson.JsonObject;
import elite.intel.ai.brain.actions.handlers.commands.IntelCommand;
import elite.intel.ai.brain.actions.handlers.commands.RegisterCommand;
import elite.intel.crew.CrewStation;
import elite.intel.gameapi.inputs.RoutePlotter;
import elite.intel.gameapi.journal.events.dto.CarrierDataDto;
import elite.intel.session.PlayerSession;
import elite.intel.session.Status;
import elite.intel.util.StringUtls;

/**
 * Self-describing "navigate to squadron carrier" command.
 * Owns its own execution: body migrated 1:1 from the legacy NavigateToMySquadronCarrier,
 * routed through CommandRegistry via the self-describing model.
 */
@RegisterCommand(station = CrewStation.NAVIGATION)
public final class NavigateToSquadronCarrierCommand implements IntelCommand {
    public static final String ID = "navigate_to_squadron_carrier";

    @Override
    public String llmDescription() {
        return "Plot a route to the squadron's fleet carrier (not the commander's personal carrier).";
    }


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
        PlayerSession playerSession = PlayerSession.getInstance();
        CarrierDataDto squadronCarrier = playerSession.getSquadronCarrierData();

        if (squadronCarrier == null || squadronCarrier.getStarName() == null || squadronCarrier.getStarName().isEmpty()) {
            return StringUtls.localizedResponse("handler.navigate.squadronCarrierNotAvailable");
        }

        RoutePlotter plotter = new RoutePlotter();
        return plotter.plotRoute(squadronCarrier.getStarName());
    }
}
