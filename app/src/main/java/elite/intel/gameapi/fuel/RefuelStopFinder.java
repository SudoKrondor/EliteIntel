package elite.intel.gameapi.fuel;

import elite.intel.gameapi.search.spansh.station.refuel.RefuelStation;
import elite.intel.gameapi.search.spansh.station.refuel.RefuelStationSearch;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Finds where a ship without a fuel scoop should refuel on its route, in this order:
 * <ol>
 *     <li>a station on the route where the tank will be between half and a fifth full, the latest one;</li>
 *     <li>a station one jump off the route from there;</li>
 *     <li>a station anywhere else on the route the ship reaches;</li>
 *     <li>a station one jump from where the ship is now;</li>
 *     <li>nothing: the ship runs dry, and the commander is told before setting out.</li>
 * </ol>
 * <p>
 * WHY the searches are capped: every Spansh station result carries the station's whole market, about 65 KB
 * each. The route searches are one request per pad filter whatever the route's length (Spansh takes a list of
 * system names), so only the detours, one search around one system each, are counted.
 */
public final class RefuelStopFinder {

    /**
     * Fuel the ship must still have after a detour jump, as a share of the tank.
     */
    static final double DETOUR_FLOOR = 0.10;

    /**
     * Searches around single systems, at most, for one plan.
     */
    static final int MAX_DETOUR_SEARCHES = 4;

    /**
     * The searches the finder makes, as a seam the tests stand in for.
     */
    public interface StationSearch {
        /**
         * The stations in these systems the ship can refuel at, best first, distances measured from the reference.
         */
        List<RefuelStation> inSystems(List<String> systemNames, RouteStop reference, String padSize);

        /**
         * The stations within this radius the ship can refuel at, best first, distances measured from the centre.
         */
        List<RefuelStation> within(RouteStop centre, int radiusLy, String padSize);
    }

    /**
     * Spansh, through {@link RefuelStationSearch}.
     */
    public static final StationSearch SPANSH = new StationSearch() {
        @Override
        public List<RefuelStation> inSystems(List<String> systemNames, RouteStop reference, String padSize) {
            return RefuelStationSearch.inSystems(systemNames, reference.x(), reference.y(), reference.z(), padSize);
        }

        @Override
        public List<RefuelStation> within(RouteStop centre, int radiusLy, String padSize) {
            return RefuelStationSearch.within(centre.x(), centre.y(), centre.z(), radiusLy, padSize);
        }
    };

    private final StationSearch search;

    public RefuelStopFinder(StationSearch search) {
        this.search = search;
    }

    /**
     * The plan for this route.
     *
     * @param padSize the pad the ship needs, as {@code ShipPadSizes.getPadSize} spells it
     */
    public RefuelPlan plan(RoutePrediction prediction, FuelModel model, String padSize) {
        if (!prediction.needsStop()) return new RefuelPlan.NoStop();

        List<RoutePrediction.Position> window = prediction.window();
        Optional<RefuelPlan> found = onRoute(window, prediction, padSize);
        if (found.isEmpty()) found = detour(window, prediction, model, padSize);
        if (found.isEmpty()) found = onRoute(prediction.outsideWindow(), prediction, padSize);
        if (found.isEmpty() && !window.contains(prediction.here())) {
            found = detour(List.of(prediction.here()), prediction, model, padSize);
        }
        if (found.isPresent()) return found.get();

        return prediction.reachesDestination()
                ? new RefuelPlan.NoStop()
                : new RefuelPlan.Unreachable(prediction.jumpsPossible(), prediction.totalJumps());
    }

    /**
     * A station in one of these systems, the first system in the given order that has one.
     */
    private Optional<RefuelPlan> onRoute(List<RoutePrediction.Position> preferred, RoutePrediction prediction,
                                         String padSize) {
        if (preferred.isEmpty()) return Optional.empty();
        List<String> names = new ArrayList<>();
        for (RoutePrediction.Position position : preferred) names.add(position.system().systemName());
        List<RefuelStation> stations = search.inSystems(names, preferred.getFirst().system(), padSize);

        for (RoutePrediction.Position position : preferred) {
            for (RefuelStation station : stations) {
                if (station.starSystem().equalsIgnoreCase(position.system().systemName())) {
                    return Optional.of(new RefuelPlan.OnRoute(station, position.jump(), prediction.totalJumps()));
                }
            }
        }
        return Optional.empty();
    }

    /**
     * A station one jump from one of these systems, that the ship can reach with fuel to spare.
     */
    private Optional<RefuelPlan> detour(List<RoutePrediction.Position> from, RoutePrediction prediction,
                                        FuelModel model, String padSize) {
        int searches = 0;
        for (RoutePrediction.Position position : from) {
            if (searches++ >= MAX_DETOUR_SEARCHES) break;
            int radius = (int) Math.floor(model.maxRangeLy(position.massT()));
            if (radius < 1) continue;
            for (RefuelStation station : search.within(position.system(), radius, padSize)) {
                double cost = model.fuelForJumpT(station.distanceLy(), position.massT());
                if (cost > model.maxFuelT()) continue;
                if (position.fuelT() - cost < DETOUR_FLOOR * prediction.tankT()) continue;
                // WHY: a radius around one route system also takes in the route's own systems, and a stop the
                // route passes through needs no detour and no re-plot.
                Optional<RoutePrediction.Position> onTheRoute = prediction.positions().stream()
                        .filter(p -> p.system().systemName().equalsIgnoreCase(station.starSystem()))
                        .findFirst();
                if (onTheRoute.isPresent()) {
                    return Optional.of(new RefuelPlan.OnRoute(station, onTheRoute.get().jump(), prediction.totalJumps()));
                }
                return Optional.of(new RefuelPlan.Detour(station, position.jump(),
                        position.system().systemName(), prediction.totalJumps()));
            }
        }
        return Optional.empty();
    }
}
