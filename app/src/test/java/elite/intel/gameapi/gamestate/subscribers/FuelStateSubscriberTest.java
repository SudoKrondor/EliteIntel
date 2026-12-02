package elite.intel.gameapi.gamestate.subscribers;

import elite.intel.gameapi.fuel.RefuelPlan;
import elite.intel.gameapi.i18n.EventsTextProvider;
import elite.intel.gameapi.search.spansh.station.refuel.RefuelStation;
import elite.intel.i18n.Language;
import elite.intel.session.SystemSession;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class FuelStateSubscriberTest {

    private static final RefuelStation JAMESON =
            new RefuelStation("Shinrarta Dezhra", "Jameson Memorial", "Orbis Starport", 0, 350);
    private static final RefuelStation HUTTON =
            new RefuelStation("Alpha Centauri", "Hutton Orbital", "Outpost", 12, 6_700_000);

    @AfterEach
    void restoreLanguage() {
        SystemSession.getInstance().setLanguage(Language.EN);
    }

    @Test
    void withNoPlanTheWarningIsAsBefore() {
        SystemSession.getInstance().setLanguage(Language.EN);
        assertEquals("Fuel warning: 24.5% remaining.", FuelStateSubscriber.warning(24.5, Optional.empty()));
        assertEquals("Fuel warning: 24.5% remaining.",
                FuelStateSubscriber.warning(24.5, Optional.of(new RefuelPlan.NoStop())));
    }

    @Test
    void thePlannedStopIsNamed() {
        SystemSession.getInstance().setLanguage(Language.EN);
        assertEquals("Fuel warning: 24.5% remaining. Refuel at Jameson Memorial in Shinrarta Dezhra.",
                FuelStateSubscriber.warning(24.5, Optional.of(new RefuelPlan.OnRoute(JAMESON, 3, 9))));
        assertEquals("Fuel warning: 24.5% remaining. Refuel here at Jameson Memorial.",
                FuelStateSubscriber.warning(24.5, Optional.of(new RefuelPlan.OnRoute(JAMESON, 0, 9))));
        assertEquals("Fuel warning: 24.5% remaining. Refuel at Hutton Orbital in Alpha Centauri.",
                FuelStateSubscriber.warning(24.5, Optional.of(new RefuelPlan.Detour(HUTTON, 2, "Sol", 9))));
    }

    /**
     * An unreachable route has a warning of its own; the quarter-tank one does not repeat it.
     */
    @Test
    void anUnreachableRouteAddsNothing() {
        SystemSession.getInstance().setLanguage(Language.EN);
        assertEquals("Fuel warning: 24.5% remaining.",
                FuelStateSubscriber.warning(24.5, Optional.of(new RefuelPlan.Unreachable(2, 9))));
    }

    @Test
    void theStopRendersInEveryLanguage() {
        for (Language language : Language.values()) {
            String here = EventsTextProvider.getText(language, "event.fuel.refuelHere", "Jameson Memorial");
            String at = EventsTextProvider.getText(language, "event.fuel.refuelAt", "Jameson Memorial", "Shinrarta Dezhra");
            assertFalse(here.contains("{") || here.equals("event.fuel.refuelHere"), language + ": " + here);
            assertFalse(at.contains("{") || at.equals("event.fuel.refuelAt"), language + ": " + at);
        }
    }
}
