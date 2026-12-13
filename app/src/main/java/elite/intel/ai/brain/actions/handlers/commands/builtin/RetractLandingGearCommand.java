package elite.intel.ai.brain.actions.handlers.commands.builtin;

import com.google.gson.JsonObject;
import elite.intel.ai.brain.actions.handlers.commands.IntelCommand;
import elite.intel.ai.brain.actions.handlers.commands.RegisterCommand;
import elite.intel.ai.hands.events.GameInputSequenceEvent;
import elite.intel.ai.hands.events.GameInputStep;
import elite.intel.crew.CrewStation;
import elite.intel.eventbus.GameControllerBus;
import elite.intel.session.Status;
import elite.intel.util.StringUtls;

import static elite.intel.ai.hands.Bindings.GameCommand.BINDING_LANDING_GEAR_TOGGLE;

/**
 * Stage-4b self-describing command for "retract landing gear".
 */
@RegisterCommand(station = CrewStation.NAVIGATION)
public final class RetractLandingGearCommand implements IntelCommand {
    public static final String ID = "retract_landing_gear";

    @Override
    public String llmDescription() {
        return "Fold, raise, or retract the landing gear after take-off.";
    }


    @Override
    public String id() {
        return ID;
    }

    /// due to bug in FDev impl of the Status.json we can't rely on the status
    /// ALWAYS RETURN TRUE HERE
    @Override
    public boolean isVisibleForLLM(Status status) {
        return true;
    }

    @Override
    public String execute(JsonObject params, String responseText) {
        Status status = Status.getInstance();

        if (status.isDocked() || status.isLanded() || status.isOnFoot() || status.isInFighter()) {
            return StringUtls.localizedResponse("handler.landingGear.cantDoThat");
        }

        if (status.isLandingGearDown()) {
            GameControllerBus.publish(GameInputSequenceEvent.single(GameInputStep.bindingTap(BINDING_LANDING_GEAR_TOGGLE.getGameBinding())));
        } else {
            return StringUtls.localizedResponse("handler.landingGear.alreadyRetracted");
        }
        return null;
    }
}
