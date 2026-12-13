package elite.intel.ai.brain.actions.handlers.commands.builtin;

import com.google.gson.JsonObject;
import elite.intel.ai.brain.actions.handlers.commands.IntelCommand;
import elite.intel.ai.brain.actions.handlers.commands.RegisterCommand;
import elite.intel.crew.CrewStation;
import elite.intel.session.Status;
import elite.intel.ui.overlay.EngineersCard;

/**
 * "Close the engineer list" - takes the card down; the list is kept, so a number still navigates.
 */
@RegisterCommand(station = CrewStation.LOGISTICS)
public final class CloseEngineersListCommand implements IntelCommand {
    public static final String ID = "close_engineers_list";

    @Override
    public String llmDescription() {
        return "Close the engineer list on the overlay.";
    }

    @Override
    public String id() {
        return ID;
    }

    /** Only while the engineer card is on screen. */
    @Override
    public boolean isVisibleForLLM(Status status) {
        return EngineersCard.getInstance().isOpen();
    }

    @Override
    public String execute(JsonObject params, String responseText) {
        EngineersCard.getInstance().close();
        return null;
    }
}
