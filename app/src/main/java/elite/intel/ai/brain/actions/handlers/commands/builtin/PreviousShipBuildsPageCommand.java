package elite.intel.ai.brain.actions.handlers.commands.builtin;

import com.google.gson.JsonObject;
import elite.intel.ai.brain.actions.handlers.commands.IntelCommand;
import elite.intel.ai.brain.actions.handlers.commands.RegisterCommand;
import elite.intel.session.Status;
import elite.intel.ui.overlay.ShipBuildsCard;
import elite.intel.util.StringUtls;

/**
 * "Previous page" on the FrameShift ship builds list. Silent when the page turns - the card is the answer.
 */
@RegisterCommand
public final class PreviousShipBuildsPageCommand implements IntelCommand {
    public static final String ID = "previous_ship_builds_page";

    @Override
    public String llmDescription() {
        return "Show the previous page of the FrameShift ship builds list on the overlay.";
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
        ShipBuildsCard card = ShipBuildsCard.getInstance();
        if (!card.isOpen()) return StringUtls.localizedResponse("handler.frameshift.builds.notOpen");
        return card.previousPage() ? null : StringUtls.localizedResponse("handler.hge.firstPage");
    }
}
