package elite.intel.ai.brain.actions.handlers.commands.builtin;

import elite.intel.ai.brain.actions.handlers.commands.RegisterCommand;
import elite.intel.ai.brain.actions.handlers.commands.SimpleTapCommand;
import elite.intel.ai.hands.Bindings;
import elite.intel.crew.CrewStation;
import elite.intel.session.Status;

@RegisterCommand(station = CrewStation.TACTICAL)
public final class TargetWingman2Command extends SimpleTapCommand {
    public static final String ID = "target_wingman_2";

    @Override
    public String llmDescription() {
        return "Target wing-mate 2 (Bravo).";
    }

    public TargetWingman2Command() {
        super(ID, Bindings.GameCommand.BINDING_TARGET_WINGMAN1.getGameBinding());
    }

    /** Wingman targeting only makes sense while in a wing. */
    @Override
    public boolean isVisibleForLLM(Status status) {
        return status.isInWing();
    }
}
