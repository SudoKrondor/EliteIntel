package elite.intel.ai.brain.actions.handlers.commands.builtin;

import com.google.gson.JsonObject;
import elite.intel.ai.brain.actions.handlers.commands.IntelCommand;
import elite.intel.ai.brain.actions.handlers.commands.RegisterCommand;
import elite.intel.crew.CrewStation;
import elite.intel.session.Status;
import elite.intel.ui.overlay.PowerTargetsCard;

/**
 * "Close the Powerplay target list" - takes the card down; the list is kept, so a number still navigates.
 */
@RegisterCommand(station = CrewStation.TACTICAL)
public final class ClosePowerTargetsListCommand implements IntelCommand {
    public static final String ID = "close_power_targets_list";

    @Override
    public String llmDescription() {
        return "Close the Powerplay target list on the overlay.";
    }

    @Override
    public String id() {
        return ID;
    }

    /** Only while the Powerplay target card is on screen. */
    @Override
    public boolean isVisibleForLLM(Status status) {
        return PowerTargetsCard.getInstance().isOpen();
    }

    @Override
    public String execute(JsonObject params, String responseText) {
        PowerTargetsCard.getInstance().close();
        return null;
    }
}
