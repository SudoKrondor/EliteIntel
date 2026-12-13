package elite.intel.ai.brain.actions.handlers.commands.builtin;

import com.google.gson.JsonObject;
import elite.intel.ai.brain.actions.handlers.commands.IntelCommand;
import elite.intel.ai.brain.actions.handlers.commands.RegisterCommand;
import elite.intel.crew.CrewStation;
import elite.intel.integration.FrameShiftLink;
import elite.intel.integration.FrameShiftLink.BuildsResult;
import elite.intel.session.Status;
import elite.intel.util.StringUtls;

/**
 * "What engineering is left on this ship?" - the engineering of the build of the ship being flown, without a list
 * first, the build chosen as {@link GetFrameShiftPartsForCurrentShipCommand} chooses it.
 */
@RegisterCommand(station = CrewStation.LOGISTICS)
public final class GetFrameShiftEngineeringForCurrentShipCommand implements IntelCommand {

    public static final String ID = "get_frameshift_engineering_for_current_ship";

    @Override
    public String id() {
        return ID;
    }

    @Override
    public String llmDescription() {
        return "Use the FrameShift Command companion app to find out what engineering is still left to do on the ship the commander is flying now, which engineers can do it, and plot a route to the first engineer.";
    }

    @Override
    public boolean isVisibleForLLM(Status status) {
        return FrameShiftLink.getInstance().offersBuildEngineering();
    }

    @Override
    public String execute(JsonObject params, String responseText) {
        String hull = FrameShiftBuildShopping.currentHull();
        if (hull == null) return StringUtls.localizedResponse("handler.frameshift.builds.shipUnknown");
        FrameShiftLink link = FrameShiftLink.getInstance();
        return switch (link.listBuilds(hull)) {
            case BuildsResult.Listed listed when FrameShiftBuildShopping.otherCommander(listed.fid()) ->
                    StringUtls.localizedResponse("handler.frameshift.builds.otherCommander");
            case BuildsResult.Listed listed -> GetFrameShiftPartsForCurrentShipCommand.forThisShip(link,
                    listed.builds(), FrameShiftBuildShopping.currentShipId(),
                    build -> FrameShiftBuildEngineering.engineer(link, build),
                    "handler.frameshift.engineering.severalForShip");
            case BuildsResult.Refused refused -> FrameShiftBuildShopping.refused(refused.code());
            case BuildsResult.Offline ignored -> StringUtls.localizedResponse("handler.frameshift.offline");
            case BuildsResult.TimedOut ignored -> StringUtls.localizedResponse("handler.frameshift.timedOut");
        };
    }
}
