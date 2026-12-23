package elite.intel.ai.brain.actions.handlers.commands.builtin;

import com.google.gson.JsonObject;
import elite.intel.ai.brain.actions.ActionParameterSpec;
import elite.intel.ai.brain.actions.handlers.commands.IntelCommand;
import elite.intel.ai.brain.actions.handlers.commands.RegisterCommand;
import elite.intel.integration.FrameShiftLink;
import elite.intel.integration.FrameShiftLink.ScrollDirection;
import elite.intel.session.Status;
import elite.intel.ui.overlay.NumberedCards;
import elite.intel.util.StringUtls;

import java.util.List;
import java.util.Optional;

/**
 * "Scroll down" with FrameShift not named. A numbered list on the overlay or a connected phone owns it and turns its
 * page; without one, the page FrameShift Command has open is scrolled. "Scroll the list to the bottom" is this
 * command's too: {@link NextListPageCommand} turns a single page.
 * <p>
 * WHY one command that decides, and not the phrase on both: a phrase belongs to one action, or the reflex gives it up
 * and a local model has to guess. "Navigate to number 3" is decided the same way ({@link NavigateToListNumberCommand}).
 * <p>
 * Offered only for a sentence that says "scroll" ({@code ai_action_cues}): "up" and "down" alone belong to nobody.
 */
@RegisterCommand
public final class ScrollListOrFrameShiftPageCommand implements IntelCommand {

    public static final String ID = "scroll_list_or_frameshift_page";

    private final FrameShiftLink link;

    public ScrollListOrFrameShiftPageCommand() {
        this(FrameShiftLink.getInstance());
    }

    ScrollListOrFrameShiftPageCommand(FrameShiftLink link) {
        this.link = link;
    }

    @Override
    public String id() {
        return ID;
    }

    @Override
    public String llmDescription() {
        return "Scroll what the commander is looking at down, up, or all the way to the top or bottom, the numbered list "
                + "included. Not when they name FrameShift.";
    }

    @Override
    public boolean isVisibleForLLM(Status status) {
        return link.offersScroll() || NumberedCards.onDisplay();
    }

    @Override
    public List<ActionParameterSpec> parameters() {
        return ScrollFrameShiftPageCommand.directionParameter();
    }

    @Override
    public String execute(JsonObject params, String responseText) {
        Optional<ScrollDirection> direction = ScrollFrameShiftPageCommand.direction(params);
        return direction.isEmpty() ? ScrollFrameShiftPageCommand.whichWay() : scroll(direction.get());
    }

    private String scroll(ScrollDirection direction) {
        if (!NumberedCards.onDisplay()) return ScrollFrameShiftPageCommand.spoken(direction, link.scroll(direction));
        boolean forward = direction.isForward();
        NumberedCards.Turn turn = switch (direction) {
            case UP, DOWN -> NumberedCards.turn(forward);
            case TOP, BOTTOM -> NumberedCards.turnToEnd(forward);
        };
        return switch (turn) {
            case MOVED -> null;
            case AT_END -> StringUtls.localizedResponse(forward ? "handler.list.lastPage" : "handler.list.firstPage");
            case NO_LIST -> StringUtls.localizedResponse("handler.list.notOpen");
        };
    }
}
