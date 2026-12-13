package elite.intel.ai.brain.actions.handlers.commands.builtin;

import com.google.gson.JsonObject;
import elite.intel.ai.brain.actions.handlers.commands.IntelCommand;
import elite.intel.ai.brain.actions.handlers.commands.RegisterCommand;
import elite.intel.crew.CrewStation;
import elite.intel.session.Status;
import elite.intel.ui.overlay.HgeCandidatesCard;

/**
 * "Close the HGE list" - takes the card down; the list is kept, so a number still navigates.
 */
@RegisterCommand(station = CrewStation.SCIENCE)
public final class CloseHgeCandidatesCommand implements IntelCommand {
    public static final String ID = "close_hge_candidates";

    @Override
    public String llmDescription() {
        return "Close the High Grade Emissions candidate list on the overlay.";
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
        HgeCandidatesCard.getInstance().close();
        return null;
    }
}
