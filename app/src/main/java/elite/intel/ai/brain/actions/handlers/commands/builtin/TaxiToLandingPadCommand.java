package elite.intel.ai.brain.actions.handlers.commands.builtin;

import elite.intel.ai.brain.actions.handlers.commands.RegisterCommand;
import elite.intel.ai.brain.actions.handlers.commands.SimpleTapCommand;
import elite.intel.ai.hands.Bindings;
import elite.intel.crew.CrewStation;
import elite.intel.session.Status;

@RegisterCommand(station = CrewStation.NAVIGATION)
public final class TaxiToLandingPadCommand extends SimpleTapCommand {
    public static final String ID = "taxi_to_landing_pad";

    @Override
    public String llmDescription() {
        return "Engage the docking computer to automatically taxi/dock the ship to the assigned landing pad.";
    }

    public TaxiToLandingPadCommand() {
        super(ID, Bindings.GameCommand.BINDING_SET_SPEED_ZERO.getGameBinding());
    }

    /** Docking computer control is available only while the main ship is flying in normal space. */
    @Override
    public boolean isVisibleForLLM(Status status) {
        return status.isInMainShip()
                && !status.isDocked()
                && !status.isLanded()
                && !status.isInSupercruise();
    }
}
