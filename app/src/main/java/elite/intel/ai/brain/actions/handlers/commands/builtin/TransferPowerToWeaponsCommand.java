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
 * Self-describing "transfer power to weapons" command.
 * Owns its own execution: body migrated 1:1 from the legacy SetPowerToWeaponsHandler,
 * routed through CommandRegistry via the self-describing model.
 */
@RegisterCommand(station = CrewStation.TACTICAL)
public final class TransferPowerToWeaponsCommand implements IntelCommand {
    public static final String ID = "transfer_power_to_weapons";

    @Override
    public String llmDescription() {
        return "Divert maximum power pips to weapons (WEP).";
    }


    private static final Logger log = LogManager.getLogger(TransferPowerToWeaponsCommand.class);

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
            powerToWeaponsShip();
        }

        if (status.isInSrv()) {
            powerToWeaponsSRV();
        }
        return null;
    }

    private void powerToWeaponsSRV() {
        String resetPowerDistribution = BINDING_RESET_POWER_DISTRIBUTION_BUGGY.getGameBinding();
        String increaseWeaponsPower = BINDING_INCREASE_WEAPONS_POWER_BUGGY.getGameBinding();
        String increaseEnginesPower = BINDING_INCREASE_ENGINES_POWER_BUGGY.getGameBinding();

        performAction(resetPowerDistribution, increaseWeaponsPower, increaseEnginesPower);
    }

    private void powerToWeaponsShip() {
        String resetPowerDistribution = BINDING_RESET_POWER_DISTRIBUTION.getGameBinding();
        String increaseWeaponsPower = BINDING_INCREASE_WEAPONS_POWER.getGameBinding();
        String increaseEnginesPower = BINDING_INCREASE_ENGINES_POWER.getGameBinding();

        performAction(resetPowerDistribution, increaseWeaponsPower, increaseEnginesPower);
    }

    private void performAction(String resetPowerDistribution, String increaseWeaponsPower, String increaseEnginesPower) {
        GameControllerBus.publish(GameInputSequenceEvent.of(
                GameInputStep.bindingTap(resetPowerDistribution),
                GameInputStep.bindingTap(increaseWeaponsPower),
                GameInputStep.bindingTap(increaseWeaponsPower)
        ));
        log.info("Diverting power to weapons");
    }
}
