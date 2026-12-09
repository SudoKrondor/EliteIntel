package elite.intel.ai.brain.actions.handlers.commands.builtin;

import com.google.gson.JsonObject;
import elite.intel.ai.brain.actions.handlers.commands.IntelCommand;
import elite.intel.ai.brain.actions.handlers.commands.RegisterCommand;
import elite.intel.session.Status;
import elite.intel.ui.overlay.EngineersCard;
import elite.intel.util.StringUtls;

/**
 * "Previous page" on the engineer list. Silent when the page turns - the card is the answer.
 */
@RegisterCommand
public final class PreviousEngineersPageCommand implements IntelCommand {
    public static final String ID = "previous_engineers_page";

    @Override
    public String llmDescription() {
        return "Show the previous page of the engineer list on the overlay.";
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
        EngineersCard card = EngineersCard.getInstance();
        if (!card.isOpen()) return StringUtls.localizedResponse("handler.frameshift.findEngineer.notOpen");
        return card.previousPage() ? null : StringUtls.localizedResponse("handler.hge.firstPage");
    }
}
