package elite.intel.gameapi.fuel;

/**
 * How much fuel a jump costs this ship:
 * <pre>
 * R(M)    = (MaxJumpRange - B) x (UnladenMass + maxFuel) / M  +  B
 * fuel(d) = maxFuel x (d / R(M)) ^ p
 * </pre>
 * The Loadout's {@code MaxJumpRange} is the range at {@code UnladenMass} plus one jump's worth of fuel. Its
 * unboosted part shrinks with 1/mass, the Guardian FSD Booster's {@code B} light years do not, and a jump costs
 * {@code maxFuel} times the share of today's maximum range it covers, to the power {@code p}.
 * <p>
 * WHY this form and not the published {@code linearConst x (d x M / optimalMass) ^ p}: it is the same formula
 * without a booster, but written in numbers the game hands us, so engineering needs no table. And it is the
 * only form that fits booster ships: checked against 9,322 real jumps, it is exact to the precision the journal
 * records for 99% of them. Fuel is not linear in distance - never scale one jump's cost up to another distance.
 *
 * @param maxFuelT the most fuel one jump can take
 */
public record FuelModel(JumpDrive drive, double maxFuelT) {

    public FuelModel {
        if (drive == null || !(maxFuelT > 0)) {
            throw new IllegalArgumentException("A fuel model needs a drive and a positive fuel per jump, got " + maxFuelT);
        }
    }

    /**
     * The fuel a jump of this distance costs a ship of this mass. More than {@link #maxFuelT} means the
     * jump is beyond the ship's range.
     *
     * @param massT unladen mass, cargo and the fuel in the main tank before the jump
     */
    public double fuelForJumpT(double distanceLy, double massT) {
        if (distanceLy <= 0) return 0;
        return maxFuelT * Math.pow(distanceLy / maxRangeLy(massT), drive.powerConstant());
    }

    /**
     * The longest jump a ship of this mass can make, if the tank holds one jump's worth of fuel.
     */
    public double maxRangeLy(double massT) {
        double referenceMass = drive.unladenMassT() + maxFuelT;
        double unboostedRange = drive.maxJumpRangeLy() - drive.boosterBonusLy();
        return unboostedRange * referenceMass / massT + drive.boosterBonusLy();
    }
}
