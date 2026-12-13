package elite.intel.ai.brain.actions.handlers.commands.builtin;

import elite.intel.ai.brain.actions.handlers.commands.RegisterCommand;
import elite.intel.ai.brain.actions.handlers.commands.SimpleTapCommand;
import elite.intel.ai.hands.Bindings;
import elite.intel.crew.CrewStation;
import elite.intel.session.Status;

@RegisterCommand(station = CrewStation.NAVIGATION)
public final class SetSpeed25Command extends SimpleTapCommand {
    public static final String ID = "set_speed_25";

    @Override
    public String llmDescription() {
        return "Set the throttle to 25%.";
    }

    public SetSpeed25Command() {
        super(ID, Bindings.GameCommand.BINDING_SET_SPEED25.getGameBinding());
    }

    /// in vehicle only
    @Override
    public boolean isVisibleForLLM(Status status) {
        return (status.isInMainShip() || status.isInNomad() || status.isInFighter()) && (!status.isDocked() && !status.isLanded());
    }
}
