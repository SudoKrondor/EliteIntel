package elite.intel.gameapi.fuel;

import elite.intel.gameapi.search.spansh.station.refuel.RefuelStation;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.OptionalDouble;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RefuelStopFinderTest {

    /**
     * An Asp-like ship: 5A drive, 40 ly range, 32 t tank. A 30 ly jump costs it about 2.8 t, so a full tank
     * lasts about eleven jumps.
     */
    private static final FuelModel MODEL =
            new FuelModel(new JumpDrive(2.45, 40, 450, 0, OptionalDouble.of(5.0)), 5.0);
    private static final double TANK = 32;
    private static final double UNLADEN = 450;
    private static final String LARGE = "L";

    /**
     * Systems 30 ly apart in a straight line: "S0" is where the ship is, "S1".."Sn" the route.
     */
    private static RoutePrediction route(int jumps, double fuel) {
        List<RouteStop> legs = new ArrayList<>();
        for (int i = 1; i <= jumps; i++) legs.add(stop(i));
        return RoutePrediction.of(stop(0), legs, fuel, TANK, UNLADEN, MODEL);
    }

    private static RouteStop stop(int i) {
        return new RouteStop("S" + i, i * 30.0, 0, 0);
    }

    private static RefuelStation station(String system, double distanceLy) {
        return new RefuelStation(system, "Port " + system, "Coriolis Starport", distanceLy, 500);
    }

    /**
     * Stations by system for the route searches, and by centre for the radius searches; records every call.
     */
    private static final class FakeSearch implements RefuelStopFinder.StationSearch {
        final Map<String, RefuelStation> bySystem = new HashMap<>();
        final Map<String, List<RefuelStation>> around = new HashMap<>();
        final List<String> calls = new ArrayList<>();

        @Override
        public List<RefuelStation> inSystems(List<String> systemNames, RouteStop reference, String padSize) {
            calls.add("inSystems " + systemNames);
            return systemNames.stream().filter(bySystem::containsKey).map(bySystem::get).toList();
        }

        @Override
        public List<RefuelStation> within(RouteStop centre, int radiusLy, String padSize) {
            calls.add("within " + centre.systemName());
            return around.getOrDefault(centre.systemName(), List.of());
        }
    }

    @Test
    void aRouteTheTankCoversNeedsNoStopAndNoSearch() {
        FakeSearch search = new FakeSearch();
        RefuelPlan plan = new RefuelStopFinder(search).plan(route(3, TANK), MODEL, LARGE);
        assertInstanceOf(RefuelPlan.NoStop.class, plan);
        assertTrue(search.calls.isEmpty());
    }

    @Test
    void theLatestStationInTheWindowIsChosen() {
        RoutePrediction prediction = route(15, TANK);
        List<RoutePrediction.Position> window = prediction.window();
        assertTrue(window.size() >= 2, "the test route needs a window of two systems or more");

        FakeSearch search = new FakeSearch();
        String latest = window.get(0).system().systemName();
        String earlier = window.get(1).system().systemName();
        search.bySystem.put(earlier, station(earlier, 0));
        search.bySystem.put(latest, station(latest, 0));

        RefuelPlan.OnRoute plan = assertInstanceOf(RefuelPlan.OnRoute.class,
                new RefuelStopFinder(search).plan(prediction, MODEL, LARGE));
        assertEquals(latest, plan.station().starSystem());
        assertEquals(window.get(0).jump(), plan.jump());
        assertEquals(15, plan.totalJumps());
        assertEquals(1, search.calls.size(), "the whole window is one search");
    }

    @Test
    void withNoStationOnTheWindowAStationOneJumpOffIsADetour() {
        RoutePrediction prediction = route(15, TANK);
        String latest = prediction.window().getFirst().system().systemName();
        FakeSearch search = new FakeSearch();
        search.around.put(latest, List.of(station("Side", 12)));

        RefuelPlan.Detour plan = assertInstanceOf(RefuelPlan.Detour.class,
                new RefuelStopFinder(search).plan(prediction, MODEL, LARGE));
        assertEquals("Side", plan.station().starSystem());
        assertEquals(latest, plan.fromSystem());
        assertEquals(prediction.window().getFirst().jump(), plan.afterJump());
    }

    @Test
    void aDetourFurtherThanTheShipCanJumpIsNotTaken() {
        RoutePrediction prediction = route(15, TANK);
        String latest = prediction.window().getFirst().system().systemName();
        FakeSearch search = new FakeSearch();
        search.around.put(latest, List.of(station("TooFar", 60)));
        assertInstanceOf(RefuelPlan.Unreachable.class, new RefuelStopFinder(search).plan(prediction, MODEL, LARGE));
    }

    @Test
    void aStationTheRadiusFindsOnTheRouteItselfIsNoDetour() {
        RoutePrediction prediction = route(15, TANK);
        RoutePrediction.Position latest = prediction.window().getFirst();
        String next = "S" + (latest.jump() + 1);
        FakeSearch search = new FakeSearch();
        search.around.put(latest.system().systemName(), List.of(station(next, 30)));

        RefuelPlan.OnRoute plan = assertInstanceOf(RefuelPlan.OnRoute.class,
                new RefuelStopFinder(search).plan(prediction, MODEL, LARGE));
        assertEquals(latest.jump() + 1, plan.jump());
    }

    @Test
    void anEarlierStopIsBetterThanNone() {
        FakeSearch search = new FakeSearch();
        search.bySystem.put("S2", station("S2", 0));
        RefuelPlan.OnRoute plan = assertInstanceOf(RefuelPlan.OnRoute.class,
                new RefuelStopFinder(search).plan(route(15, TANK), MODEL, LARGE));
        assertEquals(2, plan.jump());
    }

    @Test
    void withNowhereToRefuelTheCommanderIsToldWhereTheFuelRunsOut() {
        RoutePrediction prediction = route(15, TANK);
        RefuelPlan.Unreachable plan = assertInstanceOf(RefuelPlan.Unreachable.class,
                new RefuelStopFinder(new FakeSearch()).plan(prediction, MODEL, LARGE));
        assertEquals(prediction.jumpsPossible(), plan.jumpsPossible());
        assertTrue(plan.jumpsPossible() < 15);
    }

    @Test
    void aShipThatArrivesLowButArrivesIsNotToldItIsStranded() {
        // Enough for the route, but under a fifth of the tank on arrival, and no station anywhere.
        RoutePrediction prediction = route(3, 9);
        assertTrue(prediction.reachesDestination());
        assertTrue(prediction.needsStop());
        assertInstanceOf(RefuelPlan.NoStop.class, new RefuelStopFinder(new FakeSearch()).plan(prediction, MODEL, LARGE));
    }

    @Test
    void theDetourSearchesAreCapped() {
        FakeSearch search = new FakeSearch();
        new RefuelStopFinder(search).plan(route(40, TANK), MODEL, LARGE);
        long radiusSearches = search.calls.stream().filter(c -> c.startsWith("within")).count();
        assertTrue(radiusSearches <= RefuelStopFinder.MAX_DETOUR_SEARCHES + 1, "searches: " + search.calls);
    }
}
