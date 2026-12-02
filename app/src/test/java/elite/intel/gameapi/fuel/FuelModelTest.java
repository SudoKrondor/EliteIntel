package elite.intel.gameapi.fuel;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.OptionalDouble;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FuelModelTest {

    /**
     * Real jumps from Alan's journal archive: each ship's longest, a middling one and its shortest.
     *
     * @param engineeredMaxFuel the drive's own MaxFuelPerJump when the blueprint lists one, else NaN
     * @param fuelBeforeT       FuelLevel + FuelUsed: the main tank before the jump
     */
    record Jump(String ship, String drive, String booster, double engineeredMaxFuel, double maxJumpRange,
                double unladen, double cargo, double fuelBeforeT, double distanceLy, double fuelUsedT) {

        double mass() {
            return unladen + cargo + fuelBeforeT;
        }

        JumpDrive jumpDrive() {
            double maxFuel = Double.isNaN(engineeredMaxFuel)
                    ? FsdConstants.stockMaxFuel(drive).orElseThrow() : engineeredMaxFuel;
            return new JumpDrive(FsdConstants.powerConstant(drive).orElseThrow(), maxJumpRange, unladen,
                    booster == null ? 0 : FsdConstants.boosterBonusLy(booster), OptionalDouble.of(maxFuel));
        }
    }

    private static final double NONE = Double.NaN;

    static final List<Jump> JUMPS = List.of(
            // Asp Explorer, 5A long range, size 5 booster
            new Jump("asp", "int_hyperdrive_size5_class5", "int_guardianfsdbooster_size5", NONE, 39.136833, 450.299988, 0, 32.0, 37.527, 4.997595),
            new Jump("asp", "int_hyperdrive_size5_class5", "int_guardianfsdbooster_size5", NONE, 39.136833, 450.299988, 0, 25.190488, 35.56, 4.271573),
            new Jump("asp", "int_hyperdrive_size5_class5", "int_guardianfsdbooster_size5", NONE, 39.136833, 450.299988, 0, 30.740002, 0.513, 0.000134),
            // Mandalay, SCO 5A, size 5 booster
            new Jump("mandalay", "int_hyperdrive_overcharge_size5_class5", "int_guardianfsdbooster_size5", NONE, 75.358536, 331.700012, 0, 31.999999, 70.057, 5.106275),
            new Jump("mandalay", "int_hyperdrive_overcharge_size5_class5", "int_guardianfsdbooster_size5", NONE, 75.358536, 331.700012, 0, 21.572251, 68.989, 4.627337),
            new Jump("mandalay", "int_hyperdrive_overcharge_size5_class5", "int_guardianfsdbooster_size5", NONE, 75.358536, 331.700012, 0, 31.5, 3.659, 0.003679),
            // Type-11 Prospector, SCO size 8 Mk II, size 5 booster
            new Jump("explorer_nx", "int_hyperdrive_overcharge_size8_class5_overchargebooster_mkii", "int_guardianfsdbooster_size5", NONE, 84.950394, 1311.900024, 0, 127.999997, 78.598, 6.781384),
            new Jump("explorer_nx", "int_hyperdrive_overcharge_size8_class5_overchargebooster_mkii", "int_guardianfsdbooster_size5", NONE, 84.950394, 1311.900024, 0, 128.000001, 73.808, 5.794061),
            new Jump("explorer_nx", "int_hyperdrive_overcharge_size8_class5_overchargebooster_mkii", "int_guardianfsdbooster_size5", NONE, 84.950394, 1311.900024, 0, 128.000001, 2.265, 0.000947),
            // Type-9, 6A, no booster, with cargo
            new Jump("type9", "int_hyperdrive_size6_class5", null, NONE, 22.706371, 1296.900024, 0, 55.704823, 21.68, 7.785859),
            new Jump("type9", "int_hyperdrive_size6_class5", null, NONE, 22.706375, 1296.899902, 512, 47.835807, 15.06, 6.881084),
            new Jump("type9", "int_hyperdrive_size6_class5", null, NONE, 22.706375, 1296.899902, 406, 59.762997, 3.391, 0.124565),
            // Python, 5A, size 3 booster, with cargo
            new Jump("python", "int_hyperdrive_size5_class5", "int_guardianfsdbooster_size3", NONE, 31.917746, 683.0, 0, 31.999999, 30.933, 4.971618),
            new Jump("python", "int_hyperdrive_size5_class5", "int_guardianfsdbooster_size3", NONE, 31.917746, 683.0, 64, 32.000001, 17.632, 1.465701),
            new Jump("python", "int_hyperdrive_size5_class5", "int_guardianfsdbooster_size3", NONE, 31.917746, 683.0, 48, 31.949923, 4.512, 0.050072),
            // Mamba, 4A engineered with its own MaxFuelPerJump
            new Jump("mamba", "int_hyperdrive_size4_class5", null, 3.3, 20.866503, 439.5, 0, 8.0, 20.598, 3.2818),
            new Jump("mamba", "int_hyperdrive_size4_class5", null, 3.3, 20.866503, 439.5, 0, 8.0, 13.53, 1.248244),
            new Jump("mamba", "int_hyperdrive_size4_class5", null, 3.3, 20.866503, 439.5, 0, 6.0, 4.102, 0.079384),
            // Imperial Cutter, SCO 7A
            new Jump("cutter", "int_hyperdrive_overcharge_size7_class5", null, NONE, 16.676085, 2210.959961, 0, 63.999999, 16.282, 13.054633),
            new Jump("cutter", "int_hyperdrive_overcharge_size7_class5", null, NONE, 16.676085, 2210.959961, 0, 64.0, 13.208, 7.341908),
            new Jump("cutter", "int_hyperdrive_overcharge_size7_class5", null, NONE, 16.718178, 2205.360107, 0, 64.000002, 1.512, 0.01882));

    /**
     * The journal records FuelUsed to the sixth decimal place: on the shortest hops that rounding, not the
     * model, is the error.
     */
    private static void assertPredicts(Jump jump, double predicted) {
        double tolerance = Math.max(jump.fuelUsedT() * 0.001, 0.00001);
        assertEquals(jump.fuelUsedT(), predicted, tolerance, jump.ship() + " " + jump.distanceLy() + " ly");
    }

    @Test
    void predictsRealJumpsFromTheLoadoutAlone() {
        for (Jump jump : JUMPS) {
            FuelModel model = jump.jumpDrive().model().orElseThrow();
            assertPredicts(jump, model.fuelForJumpT(jump.distanceLy(), jump.mass()));
        }
    }

    @Test
    void theBoosterIsNeededOnTheLongJumps() {
        Jump asp = JUMPS.getFirst();
        JumpDrive withBooster = asp.jumpDrive();
        JumpDrive boosterIgnored = new JumpDrive(withBooster.powerConstant(), withBooster.maxJumpRangeLy(),
                withBooster.unladenMassT(), 0, withBooster.knownMaxFuelT());
        double wrong = boosterIgnored.model().orElseThrow().fuelForJumpT(asp.distanceLy(), asp.mass());
        assertTrue(Math.abs(wrong / asp.fuelUsedT() - 1) > 0.01, "ignoring the booster should miss by more than 1%");
    }

    @Test
    void solvesTheFuelPerJumpBackFromOneJump() {
        for (Jump jump : JUMPS) {
            if (jump.fuelUsedT() < 1) continue;
            FuelModel solved = jump.jumpDrive().solvedFrom(jump.distanceLy(), jump.mass(), jump.fuelUsedT());
            double expected = jump.jumpDrive().knownMaxFuelT().getAsDouble();
            assertEquals(expected, solved.maxFuelT(), 0.01, jump.ship());
        }
    }

    @Test
    void maximumRangeAtTheLoadoutsReferenceMassIsTheLoadoutsRange() {
        Jump python = JUMPS.get(12);
        FuelModel model = python.jumpDrive().model().orElseThrow();
        double referenceMass = python.unladen() + model.maxFuelT();
        assertEquals(python.maxJumpRange(), model.maxRangeLy(referenceMass), 1e-9);
        assertEquals(model.maxFuelT(), model.fuelForJumpT(python.maxJumpRange(), referenceMass), 1e-9);
    }
}
