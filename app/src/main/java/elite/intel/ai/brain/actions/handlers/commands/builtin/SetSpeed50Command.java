package elite.intel.ai.brain.actions.handlers.commands.builtin;

import elite.intel.ai.brain.actions.handlers.commands.RegisterCommand;
import elite.intel.ai.brain.actions.handlers.commands.SimpleTapCommand;
import elite.intel.ai.hands.Bindings;
import elite.intel.crew.CrewStation;
import elite.intel.session.Status;

@RegisterCommand(station = CrewStation.NAVIGATION)
public final class SetSpeed50Command extends SimpleTapCommand {
    public static final String ID = "set_speed_50";

    @Override
    public String llmDescription() {
        return "Set the throttle to 50%.";
    }

    public SetSpeed50Command() {
        super(ID, Bindings.GameCommand.BINDING_SET_SPEED50.getGameBinding());
    }

    /// ship throttle keys: the main ship, a fighter or the Nomad - a wheeled SRV has no throttle notches and ignores them
    @Override
    public boolean isVisibleForLLM(Status status) {
        return (status.isInMainShip() || status.isInNomad() || status.isInFighter()) && (!status.isDocked() && !status.isLanded());
    }
}
