package elite.intel.gameapi.fuel;

import java.util.Optional;

/**
 * The refuel plan for the route being flown, and the destination a detour to a refuel stop left behind.
 * <p>
 * Read by the commands and the fuel status answer, written by {@code RefuelPlanSubscriber}.
 * <p>
 * WHY the destination is remembered at all: plotting a detour replaces the game's route, which can only hold
 * one destination. Nothing ever plots back to it on its own (Krondor, 2026-12-01): "re-plot the route" is the
 * commander's decision, and the game picks the jumps from wherever the ship is then.
 * <p>
 * WHY in memory and not in the database: it lives for one detour, minutes long, and an app restart in the
 * middle of one costs the commander saying the destination again.
 */
public final class RefuelPlanState {

    private static final RefuelPlanState INSTANCE = new RefuelPlanState();

    private RefuelPlan plan;
    private String rememberedDestination;
    private String detourSystem;

    private RefuelPlanState() {
    }

    public static RefuelPlanState getInstance() {
        return INSTANCE;
    }

    /**
     * The plan for the current route, or empty when there is none: no route, a ship with a scoop, or a fuel
     * model not known yet.
     */
    public synchronized Optional<RefuelPlan> plan() {
        return Optional.ofNullable(plan);
    }

    public synchronized void setPlan(RefuelPlan plan) {
        this.plan = plan;
    }

    /**
     * The destination to re-plot to after a detour, or empty when no detour is under way.
     */
    public synchronized Optional<String> rememberedDestination() {
        return Optional.ofNullable(rememberedDestination);
    }

    /**
     * The system a detour is plotted to, or empty when no detour is under way.
     */
    public synchronized Optional<String> detourSystem() {
        return Optional.ofNullable(detourSystem);
    }

    /**
     * A detour is being plotted: remember where the route was going.
     */
    public synchronized void startDetour(String destination, String stopSystem) {
        this.rememberedDestination = destination;
        this.detourSystem = stopSystem;
    }

    /**
     * The game plotted a route. A route to the detour's stop is the detour itself; any other route - back to
     * the remembered destination, or somewhere new - ends the detour.
     */
    public synchronized void onRoutePlotted(String destination) {
        if (detourSystem != null && detourSystem.equalsIgnoreCase(destination)) return;
        endDetour();
    }

    /**
     * The ship arrived somewhere. Arriving at the remembered destination ends the detour, however it got there.
     */
    public synchronized void onArrived(String system) {
        if (rememberedDestination != null && rememberedDestination.equalsIgnoreCase(system)) endDetour();
    }

    private void endDetour() {
        rememberedDestination = null;
        detourSystem = null;
    }
}
