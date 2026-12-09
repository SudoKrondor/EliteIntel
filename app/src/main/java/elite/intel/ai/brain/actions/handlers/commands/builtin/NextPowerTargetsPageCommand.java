package elite.intel.ai.brain.actions.handlers.commands.builtin;

import com.google.gson.JsonObject;
import elite.intel.ai.brain.actions.handlers.commands.IntelCommand;
import elite.intel.ai.brain.actions.handlers.commands.RegisterCommand;
import elite.intel.session.Status;
import elite.intel.ui.overlay.PowerTargetsCard;
import elite.intel.util.StringUtls;

/**
 * "Next page" on the Powerplay target list. Silent when the page turns - the card is the answer.
 */
@RegisterCommand
public final class NextPowerTargetsPageCommand implements IntelCommand {
    public static final String ID = "next_power_targets_page";

    @Override
    public String llmDescription() {
        return "Show the next page of the Powerplay target list on the overlay.";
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
        PowerTargetsCard card = PowerTargetsCard.getInstance();
        if (!card.isOpen()) return StringUtls.localizedResponse("handler.frameshift.powerTargets.notOpen");
        return card.nextPage() ? null : StringUtls.localizedResponse("handler.hge.lastPage");
    }
}
