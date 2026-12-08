package elite.intel.ui.overlay;

import elite.intel.i18n.Language;
import elite.intel.integration.FrameShiftLink.HgeSearch;
import elite.intel.integration.FrameShiftLink.HgeSystem;
import elite.intel.session.SystemSession;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The FrameShift HGE list, a page at a time, numbered the way "navigate to HGE candidate N" reads it.
 */
class HgeCandidatesCardTest {

    private final AtomicLong clock = new AtomicLong();
    private final HgeCandidatesCard card = new HgeCandidatesCard(new TemporaryHudCard(clock::get));

    @BeforeEach
    void english() {
        SystemSession.getInstance().setLanguage(Language.EN);
    }

    @AfterEach
    void restore() {
        SystemSession.getInstance().setLanguage(Language.EN);
    }

    @Test
    void eachRowIsTheNumberTheSystemAndItsDistance() {
        HudObjective objective = HudPage.overlayView(HgeCandidatesCard.card(search(2), 0).orElseThrow());

        assertEquals("HGE CANDIDATES", objective.title());
        assertEquals("PHARMACEUTICAL ISOLATORS - PAGE 1 OF 1", objective.subtitle());
        assertEquals("1", objective.rows().getFirst().label());
        assertEquals("System 1  10.5 LY", objective.rows().getFirst().value());
    }

    @Test
    void theSecondPageCarriesOnTheNumbering() {
        HudObjective objective = HudPage.overlayView(HgeCandidatesCard.card(search(12), 1).orElseThrow());

        assertEquals(4, objective.rows().size());
        assertEquals("9", objective.rows().getFirst().label());
        assertEquals("PHARMACEUTICAL ISOLATORS - PAGE 2 OF 2", objective.subtitle());
    }

    @Test
    void pagesStopAtBothEnds() {
        card.show(search(10));

        assertFalse(card.previousPage());
        assertTrue(card.nextPage());
        assertFalse(card.nextPage());
    }

    @Test
    void numbersPickFromTheWholeListNotThePageOnScreen() {
        card.show(search(10));

        assertEquals("System 10", card.byNumber(10).orElseThrow().name());
        assertTrue(card.byNumber(0).isEmpty());
        assertTrue(card.byNumber(11).isEmpty());
    }

    @Test
    void closingKeepsTheListSoItsNumbersStillWork() {
        card.show(search(3));
        card.close();

        assertFalse(card.isOpen());
        assertTrue(card.hasCandidates());
        assertTrue(card.byNumber(2).isPresent());
        assertTrue(card.reopen());
        assertTrue(card.isOpen());
    }

    @Test
    void anEmptySearchShowsNothingAndCannotBeReopened() {
        card.show(search(3));
        card.show(search(0));

        assertFalse(card.isOpen());
        assertFalse(card.hasCandidates());
        assertFalse(card.reopen());
    }

    @Test
    void distancesFollowTheAppLanguage() {
        SystemSession.getInstance().setLanguage(Language.DE);

        assertEquals("16,1 Lj", HgeCandidatesCard.lightYears(16.1));
    }

    @Test
    void theMaterialIsNamedAsTheGameClientNamesIt() {
        HgeSearch german = new HgeSearch("Pharmaceutical Isolators", "Pharmazeutische Isolatoren", 200,
                search(1).systems());

        assertTrue(HgeCandidatesCard.card(german, 0).orElseThrow().subtitle().startsWith("PHARMAZEUTISCHE ISOLATOREN"));
    }

    private static HgeSearch search(int count) {
        List<HgeSystem> systems = IntStream.rangeClosed(1, count)
                .mapToObj(i -> new HgeSystem("System " + i, 10.5 + i - 1))
                .toList();
        return new HgeSearch("Pharmaceutical Isolators", "Pharmaceutical Isolators", 200, systems);
    }
}
