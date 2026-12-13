package elite.intel.ai.brain.actions.handlers.commands.builtin;

import com.google.gson.JsonObject;
import elite.intel.ai.brain.actions.handlers.commands.IntelCommand;
import elite.intel.ai.brain.actions.handlers.commands.RegisterCommand;
import elite.intel.crew.CrewStation;
import elite.intel.integration.FrameShiftLink;
import elite.intel.integration.FrameShiftLink.BuildsResult;
import elite.intel.integration.FrameShiftLink.ShipBuild;
import elite.intel.session.Status;
import elite.intel.ui.overlay.HudFeed;
import elite.intel.ui.overlay.ShipBuildsCard;
import elite.intel.util.StringUtls;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;

/**
 * "Show my ship builds" - the commander's saved builds in FrameShift Command, numbered on the overlay for
 * {@link GetPartsForFrameShiftBuildCommand}. A build made from the ship being flown comes first. FrameShift shows its
 * Saved Builds page meanwhile.
 * <p>
 * Offered only while FrameShift is connected and declares its ship builds.
 */
@RegisterCommand(station = CrewStation.LOGISTICS)
public final class ShowFrameShiftShipBuildsCommand implements IntelCommand {

    public static final String ID = "show_frameshift_ship_builds";

    private final FrameShiftLink link;
    private final ShipBuildsCard card;
    private final BooleanSupplier hudShowing;
    private final Supplier<Integer> currentShipId;

    public ShowFrameShiftShipBuildsCommand() {
        this(FrameShiftLink.getInstance(), ShipBuildsCard.getInstance(), HudFeed::anyDisplayShowing,
                FrameShiftBuildShopping::currentShipId);
    }

    ShowFrameShiftShipBuildsCommand(FrameShiftLink link, ShipBuildsCard card, BooleanSupplier hudShowing,
                                    Supplier<Integer> currentShipId) {
        this.link = link;
        this.card = card;
        this.hudShowing = hudShowing;
        this.currentShipId = currentShipId;
    }

    @Override
    public String id() {
        return ID;
    }

    @Override
    public String llmDescription() {
        return "List the commander's saved ship builds from the FrameShift Command companion app, numbered on the overlay, to pick one. To open or show a FrameShift page or tab, use frameshift_open_page.";
    }

    @Override
    public boolean isVisibleForLLM(Status status) {
        return link.offersShipBuilds();
    }

    @Override
    public String execute(JsonObject params, String responseText) {
        return switch (link.listBuilds(null)) {
            case BuildsResult.Listed listed when FrameShiftBuildShopping.otherCommander(listed.fid()) ->
                    StringUtls.localizedResponse("handler.frameshift.builds.otherCommander");
            case BuildsResult.Listed listed -> listed(listed.builds());
            case BuildsResult.Refused refused -> FrameShiftBuildShopping.refused(refused.code());
            case BuildsResult.Offline ignored -> StringUtls.localizedResponse("handler.frameshift.offline");
            case BuildsResult.TimedOut ignored -> StringUtls.localizedResponse("handler.frameshift.timedOut");
        };
    }

    private String listed(List<ShipBuild> builds) {
        card.show(thisShipFirst(builds, currentShipId.get()));
        if (builds.isEmpty()) return StringUtls.localizedResponse("handler.frameshift.builds.none");
        String count = String.valueOf(builds.size());
        return hudShowing.getAsBoolean()
                ? StringUtls.localizedResponse("handler.frameshift.builds.listed", count)
                : StringUtls.localizedResponse("handler.frameshift.builds.listedOverlayOff", count);
    }

    /** The builds made from the ship being flown first, otherwise in FrameShift's order (newest first). */
    static List<ShipBuild> thisShipFirst(List<ShipBuild> builds, Integer shipId) {
        List<ShipBuild> sorted = new ArrayList<>(builds);
        if (shipId != null) sorted.sort(Comparator.comparing(b -> !Objects.equals(b.shipId(), shipId)));
        return sorted;
    }
}
