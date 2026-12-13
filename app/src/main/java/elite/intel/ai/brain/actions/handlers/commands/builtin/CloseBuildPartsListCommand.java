package elite.intel.ai.brain.actions.handlers.commands.builtin;

import com.google.gson.JsonObject;
import elite.intel.ai.brain.actions.handlers.commands.IntelCommand;
import elite.intel.ai.brain.actions.handlers.commands.RegisterCommand;
import elite.intel.crew.CrewStation;
import elite.intel.session.Status;
import elite.intel.ui.overlay.BuildPartsCard;

/**
 * "Clear the shopping list" - takes the ship-build shopping list off the overlay before every part is bought. Asking
 * FrameShift for the build's parts again makes a fresh one.
 */
@RegisterCommand(station = CrewStation.LOGISTICS)
public final class CloseBuildPartsListCommand implements IntelCommand {
    public static final String ID = "close_build_parts_list";

    @Override
    public String llmDescription() {
        return "Clear the ship build shopping list from the overlay.";
    }

    @Override
    public String id() {
        return ID;
    }

    /** Only while the shopping list has something on it. */
    @Override
    public boolean isVisibleForLLM(Status status) {
        return BuildPartsCard.getInstance().isShowing();
    }

    @Override
    public String execute(JsonObject params, String responseText) {
        BuildPartsCard.getInstance().close();
        return null;
    }
}
