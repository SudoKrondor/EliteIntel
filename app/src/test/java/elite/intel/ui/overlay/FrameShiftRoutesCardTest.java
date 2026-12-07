package elite.intel.ui.overlay;

import elite.intel.i18n.Language;
import elite.intel.integration.FrameShiftLink.RouteKind;
import elite.intel.integration.FrameShiftLink.SavedRoute;
import elite.intel.session.SystemSession;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;

/** The FrameShift saved routes, numbered in FrameShift's own order, the way "use FrameShift route N" reads them. */
class FrameShiftRoutesCardTest {

    private final AtomicLong clock = new AtomicLong();
    private final FrameShiftRoutesCard card = new FrameShiftRoutesCard(new TemporaryHudCard(clock::get));

    @BeforeEach
    void english() {
        SystemSession.getInstance().setLanguage(Language.EN);
    }

    private static List<SavedRoute> routes(int count) {
        return IntStream.rangeClosed(1, count)
                .mapToObj(i -> new SavedRoute("r" + i, "Route " + i, i % 2 == 0 ? RouteKind.NEUTRON : RouteKind.CARRIER,
                        "Sol", "Colonia", 10))
                .toList();
    }

    @Test
    void eachRowIsTheNumberTheNameAndTheKind() {
        HudObjective objective = HudPage.overlayView(FrameShiftRoutesCard.card(routes(2), 0).orElseThrow());

        assertEquals("SAVED ROUTES", objective.title());
        assertEquals("PAGE 1 OF 1", objective.subtitle());
        assertEquals("1", objective.rows().getFirst().label());
        assertEquals("Route 1  CARRIER", objective.rows().getFirst().value());
        assertEquals("Route 2  NEUTRON", objective.rows().get(1).value());
    }

    @Test
    void theThirdPageCarriesOnTheNumberingAndPagesStopAtBothEnds() {
        assertEquals("17", HudPage.overlayView(FrameShiftRoutesCard.card(routes(20), 2).orElseThrow()).rows().getFirst().label());
        card.show(routes(20));
        assertFalse(card.previousPage());
        assertTrue(card.nextPage());
        assertTrue(card.nextPage());
        assertFalse(card.nextPage());
    }

    @Test
    void closingKeepsTheNumbersAndAnEmptyListShowsNothing() {
        card.show(routes(3));
        assertTrue(card.isOpen());
        card.close();
        assertFalse(card.isOpen());
        assertEquals("r3", card.byNumber(3).orElseThrow().id());
        assertTrue(card.byNumber(4).isEmpty());
        card.show(List.of());
        assertFalse(card.isOpen());
        assertFalse(card.hasRoutes());
    }
}
