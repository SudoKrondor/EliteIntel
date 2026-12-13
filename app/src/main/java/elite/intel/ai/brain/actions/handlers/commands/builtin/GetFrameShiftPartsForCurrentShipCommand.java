package elite.intel.ai.brain.actions.handlers.commands.builtin;

import com.google.gson.JsonObject;
import elite.intel.ai.brain.actions.handlers.commands.IntelCommand;
import elite.intel.ai.brain.actions.handlers.commands.RegisterCommand;
import elite.intel.crew.CrewStation;
import elite.intel.integration.FrameShiftLink;
import elite.intel.integration.FrameShiftLink.BuildsResult;
import elite.intel.integration.FrameShiftLink.ShipBuild;
import elite.intel.session.Status;
import elite.intel.ui.overlay.ShipBuildsCard;
import elite.intel.util.StringUtls;

import java.util.List;
import java.util.Objects;
import java.util.function.Function;

/**
 * "Use FrameShift to get parts for this ship" - shops for the build of the ship being flown without a list first.
 * The build made from this very ship wins; otherwise a single build of this hull is used. Several go on the
 * numbered list, and none sends the commander to FrameShift's Build Planner to make one.
 * <p>
 * The hull is sent as the journal names it and FrameShift matches it to its own catalogue, since the two name some
 * hulls differently ({@code type9} and {@code type_9_heavy}).
 */
@RegisterCommand(station = CrewStation.LOGISTICS)
public final class GetFrameShiftPartsForCurrentShipCommand implements IntelCommand {

    public static final String ID = "get_frameshift_parts_for_current_ship";
    static final String BUILD_PLANNER = "ships-builds" + FrameShiftLink.TAB_SEPARATOR + "build-planner";

    @Override
    public String id() {
        return ID;
    }

    @Override
    public String llmDescription() {
        return "Use the FrameShift Command companion app to find where to buy the parts still missing for the ship build of the ship the commander is flying now.";
    }

    @Override
    public boolean isVisibleForLLM(Status status) {
        return FrameShiftLink.getInstance().offersShipBuilds();
    }

    @Override
    public String execute(JsonObject params, String responseText) {
        String hull = FrameShiftBuildShopping.currentHull();
        if (hull == null) return StringUtls.localizedResponse("handler.frameshift.builds.shipUnknown");
        FrameShiftLink link = FrameShiftLink.getInstance();
        return switch (link.listBuilds(hull)) {
            case BuildsResult.Listed listed when FrameShiftBuildShopping.otherCommander(listed.fid()) ->
                    StringUtls.localizedResponse("handler.frameshift.builds.otherCommander");
            case BuildsResult.Listed listed -> forThisShip(link, listed.builds(), FrameShiftBuildShopping.currentShipId(),
                    build -> FrameShiftBuildShopping.shop(link, build), "handler.frameshift.builds.severalForShip");
            case BuildsResult.Refused refused -> FrameShiftBuildShopping.refused(refused.code());
            case BuildsResult.Offline ignored -> StringUtls.localizedResponse("handler.frameshift.offline");
            case BuildsResult.TimedOut ignored -> StringUtls.localizedResponse("handler.frameshift.timedOut");
        };
    }

    /**
     * Uses the build of the ship being flown: the one made from this ShipID, else the only build of the hull. Several
     * go on the numbered list, and none sends the commander to FrameShift's Build Planner.
     *
     * @param use        what to do with the build chosen; returns the line to speak
     * @param severalKey the line saying the builds are on screen and what to say next
     */
    static String forThisShip(FrameShiftLink link, List<ShipBuild> builds, Integer shipId,
                              Function<ShipBuild, String> use, String severalKey) {
        List<ShipBuild> fromThisShip = builds.stream().filter(b -> Objects.equals(b.shipId(), shipId)).toList();
        if (fromThisShip.size() == 1) return use.apply(fromThisShip.getFirst());
        if (builds.size() == 1) return use.apply(builds.getFirst());
        if (builds.isEmpty()) {
            link.openPage(BUILD_PLANNER);
            return StringUtls.localizedResponse("handler.frameshift.builds.noneForShip");
        }
        ShipBuildsCard.getInstance().show(ShowFrameShiftShipBuildsCommand.thisShipFirst(builds, shipId));
        return StringUtls.localizedResponse(severalKey, String.valueOf(builds.size()));
    }
}
