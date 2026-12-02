package elite.intel.gameapi.fuel;

import elite.intel.gameapi.journal.events.dto.shiploadout.ModifierDto;
import elite.intel.gameapi.journal.events.dto.shiploadout.ModuleDto;
import elite.intel.gameapi.journal.events.dto.shiploadout.ShipLoadOutDto;

import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.OptionalDouble;

/**
 * The ship's frame shift drive as the jump fuel formula sees it: everything the Loadout tells us, and the
 * most fuel one jump can take when the Loadout or the tables know it.
 *
 * @param powerConstant   the drive's power constant, by size ({@link FsdConstants#powerConstant})
 * @param maxJumpRangeLy  the Loadout's {@code MaxJumpRange}: booster and engineering included, measured at
 *                        {@code UnladenMass} plus one jump's worth of fuel
 * @param unladenMassT    the Loadout's {@code UnladenMass}: no fuel, no cargo
 * @param boosterBonusLy  what a Guardian FSD Booster adds, zero without one
 * @param knownMaxFuelT   an engineered drive's own {@code MaxFuelPerJump}, else the stock value, else empty;
 *                        an empty one is solved from the first jump ({@link #solvedFrom})
 */
public record JumpDrive(double powerConstant, double maxJumpRangeLy, double unladenMassT, double boosterBonusLy,
                        OptionalDouble knownMaxFuelT) {

    private static final String MAX_FUEL_PER_JUMP = "maxfuelperjump";

    /**
     * Fixed-point steps that solve {@code maxFuel} from one jump. It appears in the reference mass too, but
     * weighs a few tons against hundreds, so a handful of steps settles it far below what the journal records.
     */
    private static final int SOLVE_STEPS = 20;

    public JumpDrive {
        if (powerConstant <= 0 || maxJumpRangeLy <= 0 || unladenMassT <= 0 || boosterBonusLy < 0
                || boosterBonusLy >= maxJumpRangeLy) {
            throw new IllegalArgumentException("Not a usable drive: power " + powerConstant + ", range "
                    + maxJumpRangeLy + " ly, unladen " + unladenMassT + " t, booster " + boosterBonusLy + " ly");
        }
    }

    /**
     * The drive of the ship in this Loadout, or empty when the Loadout does not say enough: no drive fitted
     * that the tables know the size of, or no range or mass (a Loadout of an old journal, or a ship in transit).
     */
    public static Optional<JumpDrive> of(ShipLoadOutDto loadout) {
        if (loadout == null || loadout.getModules() == null) return Optional.empty();
        if (loadout.getMaxJumpRange() <= 0 || loadout.getUnladenMass() <= 0) return Optional.empty();

        ModuleDto drive = null;
        double boosterBonus = 0;
        for (ModuleDto module : loadout.getModules()) {
            if (FsdConstants.isFrameShiftDrive(module.getItem())) drive = module;
            if (FsdConstants.isGuardianBooster(module.getItem())) {
                boosterBonus = FsdConstants.boosterBonusLy(module.getItem());
            }
        }
        if (drive == null) return Optional.empty();
        OptionalDouble power = FsdConstants.powerConstant(drive.getItem());
        if (power.isEmpty()) return Optional.empty();

        return Optional.of(new JumpDrive(power.getAsDouble(), loadout.getMaxJumpRange(), loadout.getUnladenMass(),
                boosterBonus, maxFuel(drive)));
    }

    /**
     * The model of this drive, when its jump fuel is known without having seen a jump.
     */
    public Optional<FuelModel> model() {
        return knownMaxFuelT.isPresent()
                ? Optional.of(new FuelModel(this, knownMaxFuelT.getAsDouble()))
                : Optional.empty();
    }

    /**
     * The model that explains one observed jump exactly: {@code maxFuel} solved from the fuel it used.
     *
     * @param massT the ship's mass before the jump: unladen, cargo and the fuel in the main tank
     */
    public FuelModel solvedFrom(double distanceLy, double massT, double fuelUsedT) {
        if (distanceLy <= 0 || massT <= 0 || fuelUsedT <= 0) {
            throw new IllegalArgumentException("Cannot solve from a jump of " + distanceLy + " ly, "
                    + massT + " t, " + fuelUsedT + " t used");
        }
        double maxFuel = fuelUsedT;
        for (int step = 0; step < SOLVE_STEPS; step++) {
            double range = new FuelModel(this, maxFuel).maxRangeLy(massT);
            maxFuel = fuelUsedT / Math.pow(distanceLy / range, powerConstant);
        }
        return new FuelModel(this, maxFuel);
    }

    /**
     * An engineered drive lists its own fuel per jump among the blueprint's modifiers; otherwise the stock
     * value for the drive.
     */
    private static OptionalDouble maxFuel(ModuleDto drive) {
        if (drive.getEngineering() != null) {
            List<ModifierDto> modifiers = drive.getEngineering().getModifiers();
            if (modifiers != null) {
                for (ModifierDto modifier : modifiers) {
                    String label = modifier.getLabel() == null ? "" : modifier.getLabel().toLowerCase(Locale.ROOT).replace(" ", "");
                    if (MAX_FUEL_PER_JUMP.equals(label) && modifier.getValue() > 0) {
                        return OptionalDouble.of(modifier.getValue());
                    }
                }
            }
        }
        return FsdConstants.stockMaxFuel(drive.getItem());
    }
}
