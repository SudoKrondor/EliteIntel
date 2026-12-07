package elite.intel.ui.overlay;

import elite.intel.i18n.Language;
import elite.intel.integration.FrameShiftLink.ShipBuild;
import elite.intel.session.SystemSession;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;

/** The FrameShift ship builds, numbered the way "get parts for build N" reads them. */
class ShipBuildsCardTest {

    private final AtomicLong clock = new AtomicLong();
    private final ShipBuildsCard card = new ShipBuildsCard(new TemporaryHudCard(clock::get));

    @BeforeEach
    void english() {
        SystemSession.getInstance().setLanguage(Language.EN);
    }

    private static List<ShipBuild> builds(int count) {
        return IntStream.rangeClosed(1, count)
                .mapToObj(i -> new ShipBuild("b" + i, "Build " + i, "cobra_mk_iii", null))
                .toList();
    }

    @Test
    void eachRowIsTheNumberTheNameAndTheHull() {
        HudObjective objective = HudPage.overlayView(ShipBuildsCard.card(builds(2), 0).orElseThrow());

        assertEquals("SHIP BUILDS", objective.title());
        assertEquals("PAGE 1 OF 1", objective.subtitle());
        assertEquals("1", objective.rows().getFirst().label());
        assertEquals("Build 1  COBRA MK III", objective.rows().getFirst().value());
    }

    @Test
    void theSecondPageCarriesOnTheNumberingAndPagesStopAtBothEnds() {
        assertEquals("9", HudPage.overlayView(ShipBuildsCard.card(builds(10), 1).orElseThrow()).rows().getFirst().label());
        card.show(builds(10));
        assertFalse(card.previousPage());
        assertTrue(card.nextPage());
        assertFalse(card.nextPage());
    }

    @Test
    void closingKeepsTheNumbersAndAnEmptyListShowsNothing() {
        card.show(builds(3));
        assertTrue(card.isOpen());
        card.close();
        assertFalse(card.isOpen());
        assertEquals("b3", card.byNumber(3).orElseThrow().id());
        assertTrue(card.byNumber(4).isEmpty());
        assertTrue(card.byNumber(0).isEmpty());

        card.show(List.of());
        assertFalse(card.isOpen());
        assertFalse(card.hasBuilds());
        assertTrue(ShipBuildsCard.card(List.of(), 0).isEmpty());
    }
}
