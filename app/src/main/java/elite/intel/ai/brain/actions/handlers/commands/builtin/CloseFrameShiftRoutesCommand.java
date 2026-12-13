package elite.intel.ai.brain.actions.handlers.commands.builtin;

import com.google.gson.JsonObject;
import elite.intel.ai.brain.actions.handlers.commands.IntelCommand;
import elite.intel.ai.brain.actions.handlers.commands.RegisterCommand;
import elite.intel.crew.CrewStation;
import elite.intel.session.Status;
import elite.intel.ui.overlay.FrameShiftRoutesCard;

/**
 * "Close the routes list" - takes the FrameShift routes card off the overlay. The list is kept, so its numbers still
 * work.
 */
@RegisterCommand(station = CrewStation.NAVIGATION)
public final class CloseFrameShiftRoutesCommand implements IntelCommand {
    public static final String ID = "close_frameshift_routes";

    @Override
    public String llmDescription() {
        return "Close the FrameShift routes list on the overlay.";
    }

    @Override
    public String id() {
        return ID;
    }

    /** Only while the routes card is on screen. */
    @Override
    public boolean isVisibleForLLM(Status status) {
        return FrameShiftRoutesCard.getInstance().isOpen();
    }

    @Override
    public String execute(JsonObject params, String responseText) {
        FrameShiftRoutesCard.getInstance().close();
        return null;
    }
}
