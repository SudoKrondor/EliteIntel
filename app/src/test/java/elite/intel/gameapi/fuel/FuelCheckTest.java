package elite.intel.gameapi.fuel;

import org.junit.jupiter.api.Test;

import java.util.OptionalDouble;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FuelCheckTest {

    private static final FuelModelTest.Jump ASP = FuelModelTest.JUMPS.getFirst();

    private static JumpDrive driveWithoutKnownFuel() {
        JumpDrive known = ASP.jumpDrive();
        return new JumpDrive(known.powerConstant(), known.maxJumpRangeLy(), known.unladenMassT(),
                known.boosterBonusLy(), OptionalDouble.empty());
    }

    @Test
    void aJumpTheModelPredictsLeavesItAlone() {
        FuelCheck check = new FuelCheck();
        check.onLoadout(ASP.jumpDrive());
        FuelModel before = check.model().orElseThrow();
        assertFalse(check.onJump(ASP.distanceLy(), ASP.fuelUsedT(), ASP.mass()));
        assertEquals(before, check.model().orElseThrow());
    }

    @Test
    void anUnknownDriveGetsItsModelFromTheFirstJump() {
        FuelCheck check = new FuelCheck();
        check.onLoadout(driveWithoutKnownFuel());
        assertTrue(check.model().isEmpty());
        assertTrue(check.onJump(ASP.distanceLy(), ASP.fuelUsedT(), ASP.mass()));
        assertEquals(5.0, check.model().orElseThrow().maxFuelT(), 0.01);
    }

    @Test
    void aJumpThatDisagreesReplacesTheFuelPerJumpUntilTheNextLoadout() {
        FuelCheck check = new FuelCheck();
        check.onLoadout(ASP.jumpDrive());
        // An FSD re-engineered with no new Loadout: the same jump now costs 9% less.
        assertTrue(check.onJump(ASP.distanceLy(), ASP.fuelUsedT() * 0.91, ASP.mass()));
        assertEquals(5.0 * 0.91, check.model().orElseThrow().maxFuelT(), 0.01);

        check.onLoadout(ASP.jumpDrive());
        assertEquals(5.0, check.model().orElseThrow().maxFuelT(), 1e-9);
    }

    @Test
    void aBoostedJumpIsNotChecked() {
        FuelCheck check = new FuelCheck();
        check.onLoadout(driveWithoutKnownFuel());
        check.onBoost();
        assertFalse(check.onJump(ASP.distanceLy() * 4, ASP.fuelUsedT(), ASP.mass()));
        assertTrue(check.model().isEmpty());
        // The boost covers one jump only.
        assertTrue(check.onJump(ASP.distanceLy(), ASP.fuelUsedT(), ASP.mass()));
    }

    @Test
    void aJumpBeyondTheShipsRangeWasBoostedEvenUnannounced() {
        FuelCheck check = new FuelCheck();
        check.onLoadout(driveWithoutKnownFuel());
        assertFalse(check.onJump(ASP.maxJumpRange() * 2, ASP.fuelUsedT(), ASP.mass()));
        assertTrue(check.model().isEmpty());
    }
}
