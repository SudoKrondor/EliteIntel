package elite.intel.ai.brain.actions.handlers.commands.builtin;

import com.google.gson.JsonObject;
import elite.intel.ai.brain.actions.handlers.commands.IntelCommand;
import elite.intel.ai.brain.actions.handlers.commands.RegisterCommand;
import elite.intel.ai.hands.events.GameInputSequenceEvent;
import elite.intel.ai.hands.events.GameInputStep;
import elite.intel.crew.CrewStation;
import elite.intel.eventbus.GameControllerBus;
import elite.intel.session.Status;

import static elite.intel.ai.hands.Bindings.GameCommand.BINDING_SET_SPEED75;

/**
 * Stage-4b self-describing command for "set optimal speed".
 */
@RegisterCommand(station = CrewStation.NAVIGATION)
public final class SetOptimalSpeedCommand implements IntelCommand {
    public static final String ID = "set_optimal_speed";

    @Override
    public String llmDescription() {
        return "Set the throttle to 75%, the optimal approach speed (the supercruise 'blue zone' sweet spot for decelerating on approach).";
    }


    @Override
    public String id() {
        return ID;
    }

    /**
     * Ship throttle keys: main ship, fighter or Nomad (a wheeled SRV ignores them), and not while stationary.
     */
    @Override
    public boolean isVisibleForLLM(Status status) {
        return (status.isInMainShip() || status.isInNomad() || status.isInFighter()) && (!status.isDocked() && !status.isLanded());
    }

    @Override
    public String execute(JsonObject params, String responseText) {
        GameControllerBus.publish(GameInputSequenceEvent.single(GameInputStep.bindingTap(BINDING_SET_SPEED75.getGameBinding()))); /// Sets to 75%
        return null;
    }
}
