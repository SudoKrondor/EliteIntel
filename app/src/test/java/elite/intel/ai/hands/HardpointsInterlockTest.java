package elite.intel.ai.hands;

import elite.intel.ai.hands.events.GameInputStep;
import org.junit.jupiter.api.Test;

import static elite.intel.ai.hands.Bindings.GameCommand.BINDING_HARDPOINTS_TOGGLE;
import static elite.intel.ai.hands.Bindings.GameCommand.BINDING_LANDING_GEAR_TOGGLE;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The hardpoints toggle is never sent with the hardpoints stowed inside a station's no-fire zone, whoever
 * asked for it: a commander who wanted the landing gear got the hardpoints there and station security
 * destroyed the ship.
 */
class HardpointsInterlockTest {

    private static final String HARDPOINTS = BINDING_HARDPOINTS_TOGGLE.getGameBinding();

    @Test
    void everyWayOfPressingTheToggleIsRefusedInsideTheZone() {
        assertTrue(HardpointsInterlock.blocks(GameInputStep.bindingTap(HARDPOINTS), false, true));
        assertTrue(HardpointsInterlock.blocks(GameInputStep.bindingForcedTap(HARDPOINTS), false, true),
                "a custom command presses with a forced tap");
        assertTrue(HardpointsInterlock.blocks(GameInputStep.bindingHold(HARDPOINTS, 500), false, true));
        assertTrue(HardpointsInterlock.blocks(GameInputStep.bindingDown(HARDPOINTS), false, true));
    }

    @Test
    void stowingThemInsideTheZoneIsAllowed() {
        assertFalse(HardpointsInterlock.blocks(GameInputStep.bindingTap(HARDPOINTS), true, true),
                "with the hardpoints out the toggle retracts them, which is what the station wants");
    }

    @Test
    void outsideTheZoneTheToggleIsFree() {
        assertFalse(HardpointsInterlock.blocks(GameInputStep.bindingTap(HARDPOINTS), false, false));
    }

    @Test
    void otherKeysAndReleasesPass() {
        assertFalse(HardpointsInterlock.blocks(
                GameInputStep.bindingTap(BINDING_LANDING_GEAR_TOGGLE.getGameBinding()), false, true));
        assertFalse(HardpointsInterlock.blocks(GameInputStep.bindingUp(HARDPOINTS), false, true),
                "a held key must always be let go");
    }
}
