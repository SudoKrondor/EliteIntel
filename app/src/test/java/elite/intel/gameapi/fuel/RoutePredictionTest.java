package elite.intel.gameapi.fuel;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.OptionalDouble;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RoutePredictionTest {

    private static final FuelModel MODEL =
            new FuelModel(new JumpDrive(2.45, 40, 450, 0, OptionalDouble.of(5.0)), 5.0);

    private static RouteStop at(String name, double x) {
        return new RouteStop(name, x, 0, 0);
    }

    @Test
    void eachJumpCostsWhatTheModelSaysAtTheMassThen() {
        RoutePrediction prediction = RoutePrediction.of(at("A", 0), List.of(at("B", 30), at("C", 60)),
                32, 32, 450, MODEL);

        double first = MODEL.fuelForJumpT(30, 450 + 32);
        double second = MODEL.fuelForJumpT(30, 450 + 32 - first);
        assertEquals(32 - first, prediction.positions().get(1).fuelT(), 1e-9);
        assertEquals(32 - first - second, prediction.positions().get(2).fuelT(), 1e-9);
        assertTrue(second < first, "a lighter ship jumps for less");
        assertTrue(prediction.reachesDestination());
        assertFalse(prediction.needsStop());
    }

    @Test
    void theWalkStopsAtTheFirstJumpTheFuelCannotPayFor() {
        RoutePrediction prediction = RoutePrediction.of(at("A", 0), List.of(at("B", 30), at("C", 60), at("D", 90)),
                3.5, 32, 450, MODEL);
        assertEquals(1, prediction.jumpsPossible());
        assertFalse(prediction.reachesDestination());
        assertTrue(prediction.needsStop());
    }

    @Test
    void aJumpBeyondTheShipsRangeCannotBeMade() {
        RoutePrediction prediction = RoutePrediction.of(at("A", 0), List.of(at("B", 45)), 32, 32, 450, MODEL);
        assertEquals(0, prediction.jumpsPossible());
    }

    @Test
    void theWindowIsHalfToAFifthOfTheTankLatestFirst() {
        RoutePrediction prediction = RoutePrediction.of(at("A", 0),
                List.of(at("B", 30), at("C", 60), at("D", 90), at("E", 120), at("F", 150), at("G", 180),
                        at("H", 210), at("I", 240), at("J", 270), at("K", 300), at("L", 330)),
                32, 32, 450, MODEL);
        List<RoutePrediction.Position> window = prediction.window();
        assertFalse(window.isEmpty());
        for (RoutePrediction.Position position : window) {
            assertTrue(position.fuelT() <= 16 && position.fuelT() >= 6.4);
        }
        for (int i = 1; i < window.size(); i++) {
            assertTrue(window.get(i - 1).jump() > window.get(i).jump());
        }
    }
}
