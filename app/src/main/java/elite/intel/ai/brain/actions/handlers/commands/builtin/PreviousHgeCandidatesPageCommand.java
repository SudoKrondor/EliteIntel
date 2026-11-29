package elite.intel.ai.brain.actions.handlers.commands.builtin;

import com.google.gson.JsonObject;
import elite.intel.ai.brain.actions.handlers.commands.IntelCommand;
import elite.intel.ai.brain.actions.handlers.commands.RegisterCommand;
import elite.intel.session.Status;
import elite.intel.ui.overlay.HgeCandidatesCard;
import elite.intel.util.StringUtls;

/**
 * "Previous page" on the HGE candidate list. Silent when the page turns - the card is the answer.
 */
@RegisterCommand
public final class PreviousHgeCandidatesPageCommand implements IntelCommand {
    public static final String ID = "previous_hge_candidates_page";

    @Override
    public String llmDescription() {
        return "Show the previous page of the High Grade Emissions candidate list on the overlay.";
    }

    @Override
    public String id() {
        return ID;
    }

    /** Only while the HGE candidate card is on screen. */
    @Override
    public boolean isVisibleForLLM(Status status) {
        return HgeCandidatesCard.getInstance().isOpen();
    }

    @Override
    public String execute(JsonObject params, String responseText) {
        HgeCandidatesCard card = HgeCandidatesCard.getInstance();
        if (!card.isOpen()) return StringUtls.localizedResponse("handler.hge.notOpen");
        return card.previousPage() ? null : StringUtls.localizedResponse("handler.hge.firstPage");
    }
}
