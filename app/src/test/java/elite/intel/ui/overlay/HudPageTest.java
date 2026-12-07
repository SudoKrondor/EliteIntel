package elite.intel.ui.overlay;

import elite.intel.i18n.Language;
import elite.intel.integration.FrameShiftLink.ShipBuild;
import elite.intel.session.SystemSession;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;

/**
 * A long card carries every row, and the overlay shows one page of it: exactly the page the card used to cut out
 * itself, so the overlay looks the same as before the cards gave their whole list.
 */
class HudPageTest {

    @BeforeEach
    void english() {
        SystemSession.getInstance().setLanguage(Language.EN);
    }

    @AfterEach
    void restore() {
        SystemSession.getInstance().setLanguage(Language.EN);
    }

    @Test
    void theOverlayShowsTheRowsOfThePageTheCommanderTurnedTo() {
        HudObjective shown = HudPage.overlayView(paged(null, 20, 1));

        assertEquals(HudPage.ROWS, shown.rows().size());
        assertEquals("9", shown.rows().getFirst().label());
        assertEquals("16", shown.rows().getLast().label());
        assertEquals("PAGE 2 OF 3", shown.subtitle());
    }

    @Test
    void theLastPageHoldsWhatIsLeft() {
        HudObjective shown = HudPage.overlayView(paged(null, 20, 2));

        assertEquals(4, shown.rows().size());
        assertEquals("17", shown.rows().getFirst().label());
    }

    @Test
    void aPagePastTheEndOfAListThatShrankShowsTheLastPage() {
        HudObjective shown = HudPage.overlayView(paged(null, 3, 4));

        assertEquals(3, shown.rows().size());
        assertEquals("PAGE 1 OF 1", shown.subtitle());
    }

    @Test
    void theCardsOwnSubtitleComesBeforeThePageNumber() {
        assertEquals("PHARMACEUTICAL ISOLATORS - PAGE 1 OF 2",
                HudPage.overlayView(paged("PHARMACEUTICAL ISOLATORS", 12, 0)).subtitle());
    }

    @Test
    void aCardWithNoPagesIsShownAsItIs() {
        HudObjective card = new HudObjective("mission", "MISSION", "LHS 1234", rows(20), HudObjective.PRIORITY_STANDING);

        assertSame(card, HudPage.overlayView(card));
    }

    @Test
    void whatTheOverlayShowsHasNoPagesLeft() {
        assertNull(HudPage.overlayView(paged(null, 20, 1)).page(),
                "a view that kept its page would be cut again, and differ from the same view made a second later");
    }

    @Test
    void anEmptyListIsStillOnePage() {
        assertEquals(1, HudPage.count(0));
        assertEquals(1, HudPage.count(HudPage.ROWS));
        assertEquals(2, HudPage.count(HudPage.ROWS + 1));
    }

    @Test
    void everyPagedCardGivesItsWholeList() {
        HudObjective builds = ShipBuildsCard.card(IntStream.rangeClosed(1, 20)
                .mapToObj(i -> new ShipBuild("b" + i, "Build " + i, "cobra_mk_iii", null))
                .toList(), 1).orElseThrow();

        assertEquals(20, builds.rows().size(), "the phone scrolls the whole list");
        assertEquals(new HudPage(1), builds.page(), "and is told which page the commander turned to");
    }

    private static HudObjective paged(String subtitle, int rowCount, int page) {
        return new HudObjective("list", "LIST", subtitle, rows(rowCount), HudObjective.PRIORITY_ACTIVE,
                new HudPage(page));
    }

    private static List<HudRow> rows(int count) {
        return IntStream.rangeClosed(1, count).mapToObj(i -> HudRow.of(String.valueOf(i), "Row " + i)).toList();
    }
}
