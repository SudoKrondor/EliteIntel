package elite.intel.ai.brain.actions.handlers.commands.builtin;

import com.google.gson.JsonObject;
import elite.intel.ai.brain.actions.handlers.commands.IntelCommand;
import elite.intel.ai.brain.actions.handlers.commands.RegisterCommand;
import elite.intel.session.Status;
import elite.intel.ui.overlay.NumberedCards;
import elite.intel.util.StringUtls;

/**
 * "Next page" - turns whichever numbered list is on the overlay (see {@link NumberedCards}). Silent when the page
 * turns: the card is the answer.
 */
@RegisterCommand
public final class NextListPageCommand implements IntelCommand {
    public static final String ID = "next_list_page";

    @Override
    public String llmDescription() {
        return "Show the next page of the numbered list on the overlay (bookmarks, HGE candidates, builds, engineers, Powerplay targets or routes).";
    }

    @Override
    public String id() {
        return ID;
    }

    /** Only while the overlay or a connected phone shows a numbered list: there is no page to turn otherwise. */
    @Override
    public boolean isVisibleForLLM(Status status) {
        return NumberedCards.onDisplay();
    }

    @Override
    public String execute(JsonObject params, String responseText) {
        return switch (NumberedCards.turn(true)) {
            case MOVED -> null;
            case AT_END -> StringUtls.localizedResponse("handler.list.lastPage");
            case NO_LIST -> StringUtls.localizedResponse("handler.list.notOpen");
        };
    }
}
