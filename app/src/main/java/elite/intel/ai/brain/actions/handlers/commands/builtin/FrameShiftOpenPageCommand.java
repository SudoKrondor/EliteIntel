package elite.intel.ai.brain.actions.handlers.commands.builtin;

import com.google.gson.JsonObject;
import elite.intel.ai.brain.actions.ActionParameterSpec;
import elite.intel.ai.brain.actions.handlers.commands.IntelCommand;
import elite.intel.ai.brain.actions.handlers.commands.RegisterCommand;
import elite.intel.integration.FrameShiftLink;
import elite.intel.integration.FrameShiftLink.Destination;
import elite.intel.integration.FrameShiftLink.OpenResult;
import elite.intel.session.Status;
import elite.intel.util.StringUtls;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Opens a page in FrameShift Command, the companion app that registers itself on the integration socket. One
 * tool serves every page and tab: FrameShift sends its page list, with each page's tabs, when it connects, and that
 * list is the parameter's allowed values - {@code materials}, or {@code materials/manufactured} for one tab. One
 * value rather than a page and a tab, so the model cannot pair a tab with the wrong page. Offered only while FrameShift is connected, so a commander without it never sees the tool.
 * <p>
 * The answer is spoken from FrameShift's reply, not narrated by a second LLM round: opened, refused, gone, or
 * silent past the timeout.
 */
@RegisterCommand
public final class FrameShiftOpenPageCommand implements IntelCommand {

    public static final String ID = "frameshift_open_page";
    static final String PARAM_PAGE = "page";

    private final FrameShiftLink link;

    public FrameShiftOpenPageCommand() {
        this(FrameShiftLink.getInstance());
    }

    FrameShiftOpenPageCommand(FrameShiftLink link) {
        this.link = link;
    }

    @Override
    public String id() {
        return ID;
    }

    @Override
    public String llmDescription() {
        return "Open a page or tab in the FrameShift Command companion app: anything the commander asks to open or see in FrameShift (not a game panel).";
    }

    @Override
    public boolean isVisibleForLLM(Status status) {
        return link.isConnected();
    }

    /**
     * The destinations whose name says nothing their id says, so the model is told it ({@code navigation =
     * Routenplaner}). Every other id is left to the model: the labels are in FrameShift's display language, and a
     * pair for each of them would cost every turn (decided 2026-12-08). A destination joins this list only when
     * the routing diagnostic shows the model missing it (German runs 2026-12-08: Route Planner, Mining, Commodities,
     * System &amp; Bodies, and the Materials trade planner, which the model filed under Commodities).
     */
    static final List<String> NAMED =
            List.of("navigation", "mining", "commodities", "explorer/system-bodies", "materials/trade-planner");

    /**
     * Read per turn: the allowed values are whatever pages and tabs FrameShift registered last, as ids, with the
     * name of each {@link #NAMED} one FrameShift registered, in the language it shows.
     */
    @Override
    public List<ActionParameterSpec> parameters() {
        List<Destination> destinations = link.destinations();
        String named = destinations.stream()
                .filter(d -> NAMED.contains(d.id()))
                .map(d -> d.id() + " = " + d.label())
                .collect(Collectors.joining(", "));
        return List.of(new ActionParameterSpec(
                PARAM_PAGE,
                "string",
                true,
                "FrameShift page to open, or page/tab for one tab of it."
                        + (named.isEmpty() ? "" : " Named: " + named + "."),
                List.of(),
                "Match what the commander names, in any language, to its id. Use page/tab only when they name the tab.",
                destinations.stream().map(Destination::id).toList()));
    }

    @Override
    public String execute(JsonObject params, String responseText) {
        String pageId = params != null && params.has(PARAM_PAGE) && params.get(PARAM_PAGE).isJsonPrimitive()
                ? params.get(PARAM_PAGE).getAsString().strip() : "";
        return switch (link.openPage(pageId)) {
            case OpenResult.Opened opened -> StringUtls.localizedResponse("handler.frameshift.opened", opened.destination().label());
            case OpenResult.Refused refused -> StringUtls.localizedResponse("handler.frameshift.refused", refused.destination().label());
            case OpenResult.Offline ignored -> StringUtls.localizedResponse("handler.frameshift.offline");
            case OpenResult.TimedOut ignored -> StringUtls.localizedResponse("handler.frameshift.timedOut");
            case OpenResult.UnknownPage ignored -> StringUtls.localizedResponse("handler.frameshift.unknownPage");
        };
    }
}
