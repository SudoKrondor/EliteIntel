package elite.intel.ai.brain.actions.handlers.commands.builtin;

import com.google.gson.JsonObject;
import elite.intel.ai.brain.actions.handlers.commands.IntelCommand;
import elite.intel.ai.brain.actions.handlers.commands.RegisterCommand;
import elite.intel.crew.CrewStation;
import elite.intel.session.Status;
import elite.intel.ui.overlay.ShipBuildsCard;

/**
 * "Close the builds list" - takes the ship builds card off the overlay. The list is kept, so its numbers still work.
 */
@RegisterCommand(station = CrewStation.LOGISTICS)
public final class CloseShipBuildsCommand implements IntelCommand {
    public static final String ID = "close_ship_builds";

    @Override
    public String llmDescription() {
        return "Close the FrameShift ship builds list on the overlay.";
    }

    @Override
    public String id() {
        return ID;
    }

    /** Only while the ship builds card is on screen. */
    @Override
    public boolean isVisibleForLLM(Status status) {
        return ShipBuildsCard.getInstance().isOpen();
    }

    @Override
    public String execute(JsonObject params, String responseText) {
        ShipBuildsCard.getInstance().close();
        return null;
    }
}
