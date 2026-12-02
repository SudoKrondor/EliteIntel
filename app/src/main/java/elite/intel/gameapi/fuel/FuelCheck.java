package elite.intel.gameapi.fuel;

import java.util.Optional;

/**
 * The fuel model of the ship being flown, checked against every jump it makes.
 * <p>
 * The formula is exact while the Loadout is current. It is not always: an FSD engineered at a remote workshop
 * changes the drive with no new Loadout written (journal 2020-12-25: 57 {@code EngineerCraft}, then jumps 9%
 * cheaper than the last Loadout predicts). So each jump is predicted and compared, and a jump that disagrees by
 * more than {@link #TOLERANCE} replaces {@code maxFuel} until the next Loadout. A drive the tables do not know
 * gets its first model the same way.
 * <p>
 * Not thread-safe: one owner feeds it events in order.
 */
public final class FuelCheck {

    /**
     * How far a prediction may miss before the model is re-solved. The formula lands within 0.02% for 95% of
     * jumps, so 2% is a model that has stopped describing this ship.
     */
    static final double TOLERANCE = 0.02;

    /**
     * Below this, {@code FuelUsed} is mostly the journal's rounding and says nothing about the drive.
     */
    private static final double MIN_FUEL_TO_SOLVE_T = 0.05;

    private JumpDrive drive;
    private FuelModel model;
    private boolean boostTaken;

    /**
     * A new Loadout: the drive is read again and anything solved from jumps is forgotten.
     *
     * @param drive the drive the Loadout describes, or null when it does not describe one
     */
    public void onLoadout(JumpDrive drive) {
        this.drive = drive;
        this.model = drive == null ? null : drive.model().orElse(null);
        this.boostTaken = false;
    }

    /**
     * A neutron or white dwarf cone boost, or an FSD injection: the next jump goes further than its fuel says,
     * so it is not checked.
     */
    public void onBoost() {
        boostTaken = true;
    }

    /**
     * A jump was made.
     *
     * @param massBeforeT the ship's mass before the jump: unladen, cargo and the main tank's fuel then
     * @return true when the model changed
     */
    public boolean onJump(double distanceLy, double fuelUsedT, double massBeforeT) {
        boolean boosted = boostTaken;
        boostTaken = false;
        if (drive == null || boosted) return false;
        // WHY: an unboosted jump cannot be longer than MaxJumpRange, so a longer one was boosted in a way the
        // journal did not announce, and its fuel does not belong to its distance.
        if (distanceLy > drive.maxJumpRangeLy() * 1.01) return false;
        if (fuelUsedT < MIN_FUEL_TO_SOLVE_T) return false;

        if (model != null) {
            double predicted = model.fuelForJumpT(distanceLy, massBeforeT);
            if (Math.abs(predicted / fuelUsedT - 1) <= TOLERANCE) return false;
        }
        model = drive.solvedFrom(distanceLy, massBeforeT, fuelUsedT);
        return true;
    }

    /**
     * The model to plan with, or empty before there is one: no Loadout yet, or a drive the tables do not know
     * that has not jumped yet.
     */
    public Optional<FuelModel> model() {
        return Optional.ofNullable(model);
    }
}
