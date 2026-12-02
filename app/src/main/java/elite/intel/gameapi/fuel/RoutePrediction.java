package elite.intel.gameapi.fuel;

import java.util.ArrayList;
import java.util.List;

/**
 * The fuel the ship will have on arriving at each system of its route, jump by jump.
 * <p>
 * Jump by jump because fuel is part of the mass: each jump costs a little less than the one before, and the
 * formula is not linear in distance, so no average stands in for the walk.
 *
 * @param positions where the ship can get to: jump 0 is where it is now, then every system it can reach
 * @param totalJumps the jumps the route has
 * @param tankT     the main tank's capacity
 */
public record RoutePrediction(List<Position> positions, int totalJumps, double tankT) {

    /**
     * Fuel on arrival, as a share of the tank, below which the ship should already have refuelled: the margin
     * for the model's error, a cargo pickup or a detour.
     */
    static final double FLOOR = 0.20;

    /**
     * Above this share of the tank a stop wastes fuel the ship could still have used.
     */
    static final double WINDOW_TOP = 0.50;

    /**
     * A system the ship reaches, and what it has left there.
     *
     * @param jump  the jumps made to get here; 0 is where the ship is now
     * @param fuelT the main tank on arrival
     * @param massT the ship's mass on arrival, which is its mass before the next jump
     */
    public record Position(int jump, RouteStop system, double fuelT, double massT) {
    }

    /**
     * Walks the route from where the ship is.
     *
     * @param here  where the ship is now
     * @param route the systems still to reach, in order, the destination last
     * @param fuelT the main tank's fuel now
     * @param massWithoutFuelT unladen mass plus cargo
     */
    public static RoutePrediction of(RouteStop here, List<RouteStop> route, double fuelT, double tankT,
                                     double massWithoutFuelT, FuelModel model) {
        List<Position> positions = new ArrayList<>();
        positions.add(new Position(0, here, fuelT, massWithoutFuelT + fuelT));
        RouteStop from = here;
        double fuel = fuelT;
        for (int i = 0; i < route.size(); i++) {
            RouteStop to = route.get(i);
            double cost = model.fuelForJumpT(from.distanceLy(to), massWithoutFuelT + fuel);
            if (cost > model.maxFuelT() || cost > fuel) break;
            fuel -= cost;
            positions.add(new Position(i + 1, to, fuel, massWithoutFuelT + fuel));
            from = to;
        }
        return new RoutePrediction(List.copyOf(positions), route.size(), tankT);
    }

    public boolean reachesDestination() {
        return jumpsPossible() == totalJumps;
    }

    /**
     * How many of the route's jumps the ship can make on the fuel it has.
     */
    public int jumpsPossible() {
        return positions.size() - 1;
    }

    /**
     * Whether the route needs a stop: the ship runs dry on the way, or arrives under the margin.
     */
    public boolean needsStop() {
        return !reachesDestination() || positions.getLast().fuelT() < FLOOR * tankT;
    }

    /**
     * Where a stop is best made: arriving with between half and a fifth of the tank. The latest first, because
     * it makes the most progress before refuelling.
     */
    public List<Position> window() {
        return positions.stream()
                .filter(p -> p.fuelT() <= WINDOW_TOP * tankT && p.fuelT() >= FLOOR * tankT)
                .sorted((a, b) -> Integer.compare(b.jump(), a.jump()))
                .toList();
    }

    /**
     * Every other system the ship reaches, the next best first: those with more fuel than the window, latest
     * first, then those already under the margin, earliest first. A stop there is worse, never wrong.
     */
    public List<Position> outsideWindow() {
        List<Position> early = positions.stream()
                .filter(p -> p.fuelT() > WINDOW_TOP * tankT)
                .sorted((a, b) -> Integer.compare(b.jump(), a.jump()))
                .toList();
        List<Position> late = positions.stream()
                .filter(p -> p.fuelT() < FLOOR * tankT)
                .toList();
        List<Position> ordered = new ArrayList<>(early);
        ordered.addAll(late);
        return List.copyOf(ordered);
    }

    /**
     * Where the ship is now.
     */
    public Position here() {
        return positions.getFirst();
    }
}
