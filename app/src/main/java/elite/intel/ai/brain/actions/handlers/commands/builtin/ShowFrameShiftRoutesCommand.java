package elite.intel.ai.brain.actions.handlers.commands.builtin;

import com.google.gson.JsonObject;
import elite.intel.ai.brain.actions.handlers.commands.IntelCommand;
import elite.intel.ai.brain.actions.handlers.commands.RegisterCommand;
import elite.intel.crew.CrewStation;
import elite.intel.integration.FrameShiftLink;
import elite.intel.integration.FrameShiftLink.RoutesResult;
import elite.intel.integration.FrameShiftLink.SavedRoute;
import elite.intel.session.Status;
import elite.intel.ui.overlay.FrameShiftRoutesCard;
import elite.intel.ui.overlay.HudFeed;
import elite.intel.util.StringUtls;

import java.util.List;
import java.util.function.BooleanSupplier;

/**
 * "List FrameShift routes" - the carrier and neutron routes the commander saved in FrameShift Command, numbered on
 * the overlay in FrameShift's own order for {@link UseFrameShiftRouteCommand}. FrameShift shows its Route Planner
 * meanwhile.
 * <p>
 * Offered only while FrameShift is connected and declares its routes.
 */
@RegisterCommand(station = CrewStation.NAVIGATION)
public final class ShowFrameShiftRoutesCommand implements IntelCommand {

    public static final String ID = "show_frameshift_routes";

    private final FrameShiftLink link;
    private final FrameShiftRoutesCard card;
    private final BooleanSupplier hudShowing;

    public ShowFrameShiftRoutesCommand() {
        this(FrameShiftLink.getInstance(), FrameShiftRoutesCard.getInstance(), HudFeed::anyDisplayShowing);
    }

    ShowFrameShiftRoutesCommand(FrameShiftLink link, FrameShiftRoutesCard card, BooleanSupplier hudShowing) {
        this.link = link;
        this.card = card;
        this.hudShowing = hudShowing;
    }

    @Override
    public String id() {
        return ID;
    }

    @Override
    public String llmDescription() {
        return "List the commander's saved carrier and neutron routes from the FrameShift Command companion app, numbered on the overlay, to pick one to fly. To open or show a FrameShift page or tab (the carrier, its jump history, cargo), use frameshift_open_page.";
    }

    @Override
    public boolean isVisibleForLLM(Status status) {
        return link.offersRoutes();
    }

    @Override
    public String execute(JsonObject params, String responseText) {
        return switch (link.listRoutes()) {
            case RoutesResult.Listed listed when FrameShiftBuildShopping.otherCommander(listed.fid()) ->
                    StringUtls.localizedResponse("handler.frameshift.builds.otherCommander");
            case RoutesResult.Listed listed -> listed(listed.routes());
            case RoutesResult.Refused refused -> FrameShiftRouteFlight.refused(refused.code());
            case RoutesResult.Offline ignored -> StringUtls.localizedResponse("handler.frameshift.offline");
            case RoutesResult.TimedOut ignored -> StringUtls.localizedResponse("handler.frameshift.timedOut");
        };
    }

    private String listed(List<SavedRoute> routes) {
        card.show(routes);
        if (routes.isEmpty()) return StringUtls.localizedResponse("handler.frameshift.routes.none");
        String count = String.valueOf(routes.size());
        return hudShowing.getAsBoolean()
                ? StringUtls.localizedResponse("handler.frameshift.routes.listed", count)
                : StringUtls.localizedResponse("handler.frameshift.routes.listedOverlayOff", count);
    }
}
