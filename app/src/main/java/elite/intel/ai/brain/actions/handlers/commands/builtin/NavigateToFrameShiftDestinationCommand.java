package elite.intel.ai.brain.actions.handlers.commands.builtin;

import com.google.gson.JsonObject;
import elite.intel.ai.brain.actions.handlers.commands.IntelCommand;
import elite.intel.ai.brain.actions.handlers.commands.RegisterCommand;
import elite.intel.crew.CrewStation;
import elite.intel.gameapi.inputs.RoutePlotter;
import elite.intel.integration.FrameShiftLink;
import elite.intel.integration.FrameShiftLink.AlertDestination;
import elite.intel.session.PlayerSession;
import elite.intel.session.Status;
import elite.intel.util.StringUtls;

import java.util.Optional;

/**
 * "Take me there" after a FrameShift market alert - plots a route to the system the alert's station is in. The game
 * plots only to a system, so the commander picks the station on the left panel once there; nothing here can.
 * <p>
 * Offered while FrameShift's last alert, under two minutes old, was for the commander playing and points to a
 * system the ship is not in. Plotting forgets it, so "take me there" is not held after it has been answered.
 */
@RegisterCommand(station = CrewStation.NAVIGATION)
public final class NavigateToFrameShiftDestinationCommand implements IntelCommand {
    public static final String ID = "navigate_to_frameshift_destination";

    private final FrameShiftLink link;

    public NavigateToFrameShiftDestinationCommand() {
        this(FrameShiftLink.getInstance());
    }

    NavigateToFrameShiftDestinationCommand(FrameShiftLink link) {
        this.link = link;
    }

    @Override
    public String id() {
        return ID;
    }

    @Override
    public String llmDescription() {
        return "Plot a route to the star system of the market FrameShift's alert just reported.";
    }

    @Override
    public boolean isVisibleForLLM(Status status) {
        return destination().isPresent();
    }

    @Override
    public String execute(JsonObject params, String responseText) {
        Optional<AlertDestination> found = destination();
        if (found.isEmpty()) return StringUtls.localizedResponse("handler.frameshift.destination.none");
        String system = found.get().system();
        link.forgetAlertDestination();
        return new RoutePlotter().plotRouteAnd(
                StringUtls.localizedResponse("handler.frameshift.destination.routeTo", system), system);
    }

    /** The alert's system while it is this commander's and somewhere else; the ship being there settles it. */
    private Optional<AlertDestination> destination() {
        PlayerSession session = PlayerSession.getInstance();
        return link.alertDestination()
                .filter(d -> !FrameShiftBuildShopping.otherCommander(d.fid()))
                .filter(d -> !alreadyThere(d, session.currentSystemAddress(), session.currentStarSystem()));
    }

    /** True when the ship is in the destination: by address, or by name before any address is known. */
    static boolean alreadyThere(AlertDestination destination, long hereAddress, String hereName) {
        if (hereAddress != 0) return destination.address() == hereAddress;
        return destination.system().equalsIgnoreCase(hereName);
    }
}
