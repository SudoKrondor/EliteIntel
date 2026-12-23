package elite.intel.ai.brain.actions.handlers.commands.builtin;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import elite.intel.ai.brain.actions.ActionParameterSpec;
import elite.intel.ai.brain.actions.handlers.commands.IntelCommand;
import elite.intel.ai.brain.actions.handlers.commands.RegisterCommand;
import elite.intel.integration.FrameShiftLink;
import elite.intel.integration.FrameShiftLink.ScrollDirection;
import elite.intel.integration.FrameShiftLink.ScrollResult;
import elite.intel.session.Status;
import elite.intel.util.StringUtls;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

/**
 * "Scroll FrameShift down" - moves the page FrameShift Command has open. FrameShift does it itself: no key is pressed.
 * Silent when the page moves: the commander is looking at it.
 * <p>
 * Always FrameShift's page, whatever is on the overlay, and so offered only for a sentence that names FrameShift
 * ({@code ai_action_cues}). A plain "scroll down" is {@link ScrollListOrFrameShiftPageCommand}'s.
 */
@RegisterCommand
public final class ScrollFrameShiftPageCommand implements IntelCommand {

    public static final String ID = "scroll_frameshift_page";
    static final String PARAM_DIRECTION = "direction";

    private final FrameShiftLink link;

    public ScrollFrameShiftPageCommand() {
        this(FrameShiftLink.getInstance());
    }

    ScrollFrameShiftPageCommand(FrameShiftLink link) {
        this.link = link;
    }

    @Override
    public String id() {
        return ID;
    }

    @Override
    public String llmDescription() {
        return "Scroll the page the FrameShift Command companion app has open, when the commander names FrameShift.";
    }

    @Override
    public boolean isVisibleForLLM(Status status) {
        return link.offersScroll();
    }

    @Override
    public List<ActionParameterSpec> parameters() {
        return directionParameter();
    }

    @Override
    public String execute(JsonObject params, String responseText) {
        // WHY not map: a page that moved says nothing, which map would take for a missing direction.
        Optional<ScrollDirection> direction = direction(params);
        return direction.isEmpty() ? whichWay() : spoken(direction.get(), link.scroll(direction.get()));
    }

    static List<ActionParameterSpec> directionParameter() {
        return List.of(new ActionParameterSpec(
                PARAM_DIRECTION, "string", true,
                "Which way to scroll. 'top' and 'bottom' go all the way.", List.of(),
                "Match what the commander asks for, in any language, to one of the allowed values.",
                Arrays.stream(ScrollDirection.values()).map(ScrollDirection::wire).toList()));
    }

    static Optional<ScrollDirection> direction(JsonObject params) {
        JsonElement value = params == null ? null : params.get(PARAM_DIRECTION);
        return value != null && value.isJsonPrimitive() ? ScrollDirection.fromWire(value.getAsString()) : Optional.empty();
    }

    /** What the commander hears: nothing when the page moved, else why it did not. */
    static String spoken(ScrollDirection direction, ScrollResult result) {
        return switch (result) {
            case ScrollResult.Done done when done.moved() -> null;
            case ScrollResult.Done ignored -> line(direction.isForward() ? "atEnd" : "atTop");
            case ScrollResult.Refused ignored -> line("failed");
            case ScrollResult.Offline ignored -> StringUtls.localizedResponse("handler.frameshift.offline");
            case ScrollResult.TimedOut ignored -> StringUtls.localizedResponse("handler.frameshift.timedOut");
        };
    }

    static String whichWay() {
        return line("whichWay");
    }

    private static String line(String key) {
        return StringUtls.localizedResponse("handler.frameshift.scroll." + key);
    }
}
