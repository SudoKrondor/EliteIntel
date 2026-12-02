package elite.intel.gameapi.fuel;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RefuelPlanStateTest {

    private final RefuelPlanState state = RefuelPlanState.getInstance();

    @AfterEach
    void forgetTheDetour() {
        state.onRoutePlotted("somewhere else entirely");
        state.setPlan(null);
    }

    @Test
    void theRouteToTheStopIsTheDetourItself() {
        state.startDetour("Colonia", "Alpha Centauri");
        state.onRoutePlotted("Alpha Centauri");
        assertEquals("Colonia", state.rememberedDestination().orElseThrow());
    }

    @Test
    void rePlottingToTheDestinationEndsTheDetour() {
        state.startDetour("Colonia", "Alpha Centauri");
        state.onRoutePlotted("Colonia");
        assertTrue(state.rememberedDestination().isEmpty());
        assertTrue(state.detourSystem().isEmpty());
    }

    @Test
    void aRouteSomewhereNewEndsTheDetour() {
        state.startDetour("Colonia", "Alpha Centauri");
        state.onRoutePlotted("Sol");
        assertTrue(state.rememberedDestination().isEmpty());
    }

    @Test
    void arrivingAtTheDestinationEndsTheDetourHoweverTheShipGotThere() {
        state.startDetour("Colonia", "Alpha Centauri");
        state.onArrived("Alpha Centauri");
        assertEquals("Colonia", state.rememberedDestination().orElseThrow());
        state.onArrived("colonia");
        assertTrue(state.rememberedDestination().isEmpty());
    }
}
