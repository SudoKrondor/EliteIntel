package elite.intel.ai.brain.actions.handlers.commands.builtin;

import com.google.gson.JsonObject;
import elite.intel.ai.brain.actions.handlers.commands.IntelCommand;
import elite.intel.ai.brain.actions.handlers.commands.RegisterCommand;
import elite.intel.crew.CrewStation;
import elite.intel.integration.FrameShiftLink;
import elite.intel.session.Status;

/**
 * "Show my Powerplay targets" - numbers the targets the commander saved in FrameShift on the overlay, highest
 * priority first, then nearest (see {@link FrameShiftPowerTargets}).
 * <p>
 * Offered while FrameShift declares its Powerplay targets tool and the commander is pledged to a power.
 */
@RegisterCommand(station = CrewStation.TACTICAL)
public final class ShowFrameShiftPowerTargetsCommand implements IntelCommand {
    public static final String ID = "show_frameshift_power_targets";

    private final FrameShiftLink link;

    public ShowFrameShiftPowerTargetsCommand() {
        this(FrameShiftLink.getInstance());
    }

    ShowFrameShiftPowerTargetsCommand(FrameShiftLink link) {
        this.link = link;
    }

    @Override
    public String id() {
        return ID;
    }

    @Override
    public String llmDescription() {
        return "Show the Powerplay target systems the commander saved in FrameShift, numbered on the overlay.";
    }

    @Override
    public boolean isVisibleForLLM(Status status) {
        return link.offersPowerTargets() && FrameShiftPowerTargets.pledgedPower() != null;
    }

    @Override
    public String execute(JsonObject params, String responseText) {
        return FrameShiftPowerTargets.show(link, FrameShiftPowerTargets.pledgedPower());
    }
}
