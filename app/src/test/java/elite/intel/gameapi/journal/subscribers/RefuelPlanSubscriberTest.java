package elite.intel.gameapi.journal.subscribers;

import elite.intel.ai.brain.i18n.ResponseTextProvider;
import elite.intel.gameapi.fuel.RefuelPlan;
import elite.intel.gameapi.fuel.RouteStop;
import elite.intel.gameapi.i18n.EventsTextProvider;
import elite.intel.gameapi.search.spansh.station.refuel.RefuelStation;
import elite.intel.i18n.Language;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RefuelPlanSubscriberTest {

    private static final RefuelStation JAMESON =
            new RefuelStation("Shinrarta Dezhra", "Jameson Memorial", "Orbis Starport", 0, 350);
    private static final RefuelStation HUTTON =
            new RefuelStation("Alpha Centauri", "Hutton Orbital", "Outpost", 12, 6_700_000);

    @Test
    void theSameStopAgainIsNotNewsHoweverManyJumpsNearerItIs() {
        RefuelPlan before = new RefuelPlan.OnRoute(JAMESON, 6, 14);
        RefuelPlan after = new RefuelPlan.OnRoute(JAMESON, 5, 13);
        assertFalse(RefuelPlanSubscriber.isNews(before, after, true));
        assertTrue(RefuelPlanSubscriber.isNews(null, after, false));
        assertTrue(RefuelPlanSubscriber.isNews(before, new RefuelPlan.Detour(HUTTON, 5, "Sol", 13), true));
    }

    @Test
    void noStopIsNeverNews() {
        assertFalse(RefuelPlanSubscriber.isNews(new RefuelPlan.OnRoute(JAMESON, 6, 14), new RefuelPlan.NoStop(), true));
    }

    @Test
    void anImpossibleRouteIsSaidAgainBeforeTheLastJumpTheShipCanMake() {
        RefuelPlan earlier = new RefuelPlan.Unreachable(5, 14);
        assertTrue(RefuelPlanSubscriber.isNews(new RefuelPlan.OnRoute(JAMESON, 6, 14), earlier, false));
        assertFalse(RefuelPlanSubscriber.isNews(earlier, new RefuelPlan.Unreachable(4, 13), true));
        assertTrue(RefuelPlanSubscriber.isNews(earlier, new RefuelPlan.Unreachable(1, 10), true));
        assertFalse(RefuelPlanSubscriber.isNews(earlier, new RefuelPlan.Unreachable(1, 10), false));
    }

    @Test
    void arrivingPutsEveryLegUpToThatSystemBehindTheShip() {
        List<RouteStop> route = List.of(new RouteStop("A", 0, 0, 0), new RouteStop("B", 1, 0, 0), new RouteStop("C", 2, 0, 0));
        assertEquals(List.of(route.get(2)), RefuelPlanSubscriber.remainingAfter(route, "b"));
        assertEquals(route, RefuelPlanSubscriber.remainingAfter(route, "Elsewhere"));
        assertTrue(RefuelPlanSubscriber.remainingAfter(route, "C").isEmpty());
    }

    /**
     * Every language renders every line whole: no placeholder left unfilled (the MessageFormat apostrophe trap
     * eats the rest of a line after a single quote), and French keeps its elisions.
     */
    @Test
    void everyLineRendersInEveryLanguage() {
        Map<String, Object[]> events = Map.of(
                "event.refuel.stopHere", new Object[]{"Jameson Memorial"},
                "event.refuel.stopOnRoute", new Object[]{"Jameson Memorial", "Shinrarta Dezhra", 6, 14},
                "event.refuel.detourFromHere", new Object[]{"Hutton Orbital", "Alpha Centauri"},
                "event.refuel.detour", new Object[]{"Hutton Orbital", "Alpha Centauri", 6},
                "event.refuel.unreachableNow", new Object[]{},
                "event.refuel.unreachable", new Object[]{9},
                "event.refuel.arrivedAtStop", new Object[]{"Jameson Memorial", 350},
                "event.refuel.replotReminder", new Object[]{"Colonia"});
        Map<String, Object[]> responses = Map.of(
                "handler.refuelStop.none", new Object[]{},
                "handler.refuelStop.plotted", new Object[]{"Hutton Orbital", "Alpha Centauri"},
                "handler.replotRoute.none", new Object[]{},
                "handler.replotRoute.plotted", new Object[]{"Colonia"});

        for (Language language : Language.values()) {
            events.forEach((key, args) -> assertWhole(language, key, EventsTextProvider.getText(language, key, args)));
            responses.forEach((key, args) -> assertWhole(language, key, ResponseTextProvider.getText(language, key, args)));
        }
        assertTrue(EventsTextProvider.getText(Language.FR, "event.refuel.detour", "H", "A", 6).contains("l'itinéraire"));
        assertTrue(EventsTextProvider.getText(Language.IT, "event.refuel.replotReminder", "Colonia").contains("Di'"));
    }

    private static void assertWhole(Language language, String key, String text) {
        assertFalse(text == null || text.isBlank() || text.equals(key), language + " " + key + " is missing");
        assertFalse(text.contains("{") || text.contains("''"), language + " " + key + " rendered as: " + text);
    }
}
