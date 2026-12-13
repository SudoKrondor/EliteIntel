package elite.intel.ai.brain.actions.handlers.commands.builtin;

import com.google.gson.JsonObject;
import elite.intel.ai.brain.actions.handlers.commands.IntelCommand;
import elite.intel.ai.brain.actions.handlers.commands.RegisterCommand;
import elite.intel.ai.hands.events.GameInputSequenceEvent;
import elite.intel.ai.hands.events.GameInputStep;
import elite.intel.crew.CrewStation;
import elite.intel.eventbus.GameControllerBus;
import elite.intel.session.Status;

import static elite.intel.ai.hands.Bindings.GameCommand.BINDING_ACTIVATE_ANALYSIS_MODE;
import static elite.intel.ai.hands.Bindings.GameCommand.BINDING_ACTIVATE_ANALYSIS_MODE_BUGGY;

/**
 * Stage-4b self-describing command for "switch to analysis mode".
 */
@RegisterCommand(station = CrewStation.SCIENCE)
public final class SwitchToAnalysisModeCommand implements IntelCommand {
    public static final String ID = "switch_to_analysis_mode";

    @Override
    public String llmDescription() {
        return "Switch the ship/SRV HUD to analysis (exploration) mode, enabling scanners.";
    }


    @Override
    public String id() {
        return ID;
    }

    @Override
    public boolean isVisibleForLLM(Status status) {
        return status.isInMainShip() || status.isInSrv();
    }

    @Override
    public String execute(JsonObject params, String responseText) {
        Status status = Status.getInstance();
        if (!status.isAnalysisMode()) {
            if (status.isInMainShip()) {
                GameControllerBus.publish(GameInputSequenceEvent.single(GameInputStep.bindingTap(BINDING_ACTIVATE_ANALYSIS_MODE.getGameBinding())));
            }

            if (status.isInSrv()) {
                GameControllerBus.publish(GameInputSequenceEvent.single(GameInputStep.bindingTap(BINDING_ACTIVATE_ANALYSIS_MODE_BUGGY.getGameBinding())));
            }
        }
        return null;
    }
}
