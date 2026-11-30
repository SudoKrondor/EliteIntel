package elite.intel.ai.brain.actions.handlers.commands.builtin;

import com.google.gson.JsonObject;
import elite.intel.ai.brain.actions.handlers.commands.IntelCommand;
import elite.intel.ai.brain.actions.handlers.commands.RegisterCommand;
import elite.intel.session.Status;
import elite.intel.ui.overlay.FrameShiftRoutesCard;
import elite.intel.util.StringUtls;

/**
 * "Next page" on the FrameShift routes list. Silent when the page turns - the card is the answer.
 */
@RegisterCommand
public final class NextFrameShiftRoutesPageCommand implements IntelCommand {
    public static final String ID = "next_frameshift_routes_page";

    @Override
    public String llmDescription() {
        return "Show the next page of the FrameShift routes list on the overlay.";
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
        FrameShiftRoutesCard card = FrameShiftRoutesCard.getInstance();
        if (!card.isOpen()) return StringUtls.localizedResponse("handler.frameshift.routes.notOpen");
        return card.nextPage() ? null : StringUtls.localizedResponse("handler.hge.lastPage");
    }
}
