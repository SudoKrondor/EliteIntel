package elite.intel.ai.brain.actions.handlers.commands.builtin;

import com.google.gson.JsonObject;
import elite.intel.ai.brain.actions.handlers.commands.IntelCommand;
import elite.intel.ai.brain.actions.handlers.commands.RegisterCommand;
import elite.intel.ai.hands.events.GameInputSequenceEvent;
import elite.intel.ai.hands.events.GameInputStep;
import elite.intel.crew.CrewStation;
import elite.intel.eventbus.GameControllerBus;
import elite.intel.session.Status;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import static elite.intel.ai.hands.Bindings.GameCommand.*;

/**
 * Self-describing "transfer power to engines" command.
 * Owns its own execution: body migrated 1:1 from the legacy SetPowerToEnginesHandler,
 * routed through CommandRegistry via the self-describing model.
 */
@RegisterCommand(station = CrewStation.TACTICAL)
public final class TransferPowerToEnginesCommand implements IntelCommand {
    public static final String ID = "transfer_power_to_engines";

    @Override
    public String llmDescription() {
        return "Divert maximum power pips to engines (ENG) for speed and boost.";
    }


    private static final Logger log = LogManager.getLogger(TransferPowerToEnginesCommand.class);

    @Override
    public String id() {
        return ID;
    }

    /// Never block pips when in a vehicle (any vehicle)
    @Override
    public boolean isVisibleForLLM(Status status) {
        return !status.isOnFoot();
    }

    @Override
    public String execute(JsonObject params, String responseText) {
        Status status = Status.getInstance();
        if (status.isInMainShip()) {
            powerToEnginesShip();
        }

        if (status.isInSrv()) {
            powerToEnginesSRV();
        }
        return null;
    }

    private void powerToEnginesSRV() {
        String resetPowerDistribution = BINDING_RESET_POWER_DISTRIBUTION_BUGGY.getGameBinding();
        String increaseEnginePower = BINDING_INCREASE_ENGINES_POWER_BUGGY.getGameBinding();
        String increaseSystemPower = BINDING_INCREASE_SYSTEMS_POWER_BUGGY.getGameBinding();

        performAction(resetPowerDistribution, increaseEnginePower, increaseSystemPower);

    }

    private void powerToEnginesShip() {
        String resetPowerDistribution = BINDING_RESET_POWER_DISTRIBUTION.getGameBinding();
        String increaseEnginePower = BINDING_INCREASE_ENGINES_POWER.getGameBinding();
        String increaseSystemPower = BINDING_INCREASE_SYSTEMS_POWER.getGameBinding();

        performAction(resetPowerDistribution, increaseEnginePower, increaseSystemPower);
    }

    private void performAction(String resetPowerDistribution, String increaseEnginePower, String increaseSystemPower) {
        GameControllerBus.publish(GameInputSequenceEvent.of(
                GameInputStep.bindingTap(resetPowerDistribution),
                GameInputStep.bindingTap(increaseEnginePower),
                GameInputStep.bindingTap(increaseEnginePower)
        ));
        log.info("Diverting power to engines");
    }
}
