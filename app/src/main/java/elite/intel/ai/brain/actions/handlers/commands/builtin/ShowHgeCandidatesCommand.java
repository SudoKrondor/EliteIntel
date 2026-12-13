package elite.intel.ai.brain.actions.handlers.commands.builtin;

import com.google.gson.JsonObject;
import elite.intel.ai.brain.actions.handlers.commands.IntelCommand;
import elite.intel.ai.brain.actions.handlers.commands.RegisterCommand;
import elite.intel.crew.CrewStation;
import elite.intel.session.Status;
import elite.intel.ui.overlay.HgeCandidatesCard;
import elite.intel.ui.overlay.HudFeed;
import elite.intel.util.StringUtls;

/**
 * "Show the HGE candidates" - brings the last FrameShift HGE list back onto the overlay after it was closed or
 * timed out.
 */
@RegisterCommand(station = CrewStation.SCIENCE)
public final class ShowHgeCandidatesCommand implements IntelCommand {
    public static final String ID = "show_hge_candidates";

    @Override
    public String llmDescription() {
        return "Show the last High Grade Emissions candidate list from FrameShift on the HUD overlay again.";
    }

    @Override
    public String id() {
        return ID;
    }

    /** Only while a list is held and not already on screen. */
    @Override
    public boolean isVisibleForLLM(Status status) {
        HgeCandidatesCard card = HgeCandidatesCard.getInstance();
        return card.hasCandidates() && !card.isOpen();
    }

    @Override
    public String execute(JsonObject params, String responseText) {
        if (!HudFeed.anyDisplayShowing()) return StringUtls.localizedResponse("handler.hge.overlayOff");
        return HgeCandidatesCard.getInstance().reopen()
                ? StringUtls.localizedResponse("handler.hge.showing")
                : StringUtls.localizedResponse("handler.hge.none");
    }
}
