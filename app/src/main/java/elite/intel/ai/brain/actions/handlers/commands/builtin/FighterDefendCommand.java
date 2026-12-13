package elite.intel.ai.brain.actions.handlers.commands.builtin;

import elite.intel.ai.brain.actions.handlers.commands.RegisterCommand;
import elite.intel.ai.brain.actions.handlers.commands.SimpleTapCommand;
import elite.intel.ai.hands.Bindings;
import elite.intel.crew.CrewStation;
import elite.intel.session.Status;

@RegisterCommand(station = CrewStation.TACTICAL)
public final class FighterDefendCommand extends SimpleTapCommand {
    public static final String ID = "fighter_defend";

    @Override
    public String llmDescription() {
        return "Order the deployed ship-launched fighter to defend the mother ship.";
    }

    public FighterDefendCommand() {
        super(ID, Bindings.GameCommand.BINDING_REQUEST_DEFENSIVE_BEHAVIOUR.getGameBinding());
    }

    @Override
    public boolean isVisibleForLLM(Status status) {
        return status.isFighterOut();
    }
}
