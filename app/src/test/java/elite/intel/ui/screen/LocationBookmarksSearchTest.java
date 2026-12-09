package elite.intel.ui.screen;

import elite.intel.gameapi.bookmarks.LocationBookmark;
import elite.intel.i18n.Language;
import elite.intel.session.SystemSession;
import elite.intel.ui.screen.LocationBookmarksTabPanel.BookmarkTableModel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The Bookmarks page's search: every word typed must appear in the bookmark's name, star system, kind or category,
 * and a search narrows what is shown without renumbering it or touching what it hides (docs/LOCATION_BOOKMARKS.md).
 */
class LocationBookmarksSearchTest {

    private static final List<LocationBookmark> BOOKMARKS = List.of(
            LocationBookmark.system("Nut").withId(1),
            LocationBookmark.station("Nut", "Babcock Gateway").withId(2),
            LocationBookmark.station("Dogoneja", "Baker Platform").withId(3),
            LocationBookmark.surface("HIP 74290", "HIP 74290 A 1", 12.5, -40.25).withId(4));

    private final BookmarkTableModel model = new BookmarkTableModel();

    @BeforeEach
    void english() {
        SystemSession.getInstance().setLanguage(Language.EN);
        model.setRows(BOOKMARKS);
    }

    // ── matching ─────────────────────────────────────────────────────────────

    @Test
    void everyWordMustAppearInAnyOrder() {
        assertTrue(BookmarkTableModel.matches("Babcock Gateway Nut Station", "nut babcock"));
        assertFalse(BookmarkTableModel.matches("Babcock Gateway Nut Station", "nut baker"));
    }

    @Test
    void partOfAWordIsEnoughAndCaseIsIgnored() {
        assertTrue(BookmarkTableModel.matches("Baker Platform Dogoneja Station", "  BAK  "));
    }

    @Test
    void aBlankSearchMatchesEveryRow() {
        assertTrue(BookmarkTableModel.matches("Nut Nut Star system", ""));
        assertTrue(BookmarkTableModel.matches("Nut Nut Star system", "   "));
    }

    @Test
    void theKindIsSearchedInTheAppLanguage() {
        model.setSearch("surface hip");

        assertEquals(List.of(4L), shownIds());
    }

    // ── the table while searching ────────────────────────────────────────────

    @Test
    void aShownRowKeepsItsListNumber() {
        model.setSearch("baker");

        assertEquals(1, model.getRowCount());
        assertEquals("3", model.getValueAt(0, BookmarkTableModel.COL_NUMBER),
                "the number is the one \"navigate to bookmark N\" takes");
    }

    @Test
    void ticksOnHiddenRowsAreKeptButNotActedOn() {
        model.setAllSelected(true);
        model.setSearch("nut");

        assertEquals(List.of(1L, 2L), ids(model.selectedBookmarks()), "Export and Delete see only the shown rows");

        model.setSearch("");
        assertEquals(List.of(1L, 2L, 3L, 4L), ids(model.selectedBookmarks()));
    }

    @Test
    void theHeaderTickBoxActsOnShownRowsOnly() {
        model.setSearch("nut");
        model.setAllSelected(true);
        assertTrue(model.areAllSelected());

        model.setSearch("");
        assertFalse(model.areAllSelected());
        assertEquals(List.of(1L, 2L), ids(model.selectedBookmarks()));
    }

    @Test
    void isSearchingOnlyWithWordsInTheBox() {
        assertFalse(model.isSearching());
        model.setSearch("  ");
        assertFalse(model.isSearching());
        model.setSearch("nut");
        assertTrue(model.isSearching());
    }

    @Test
    void theCategoryIsSearchedAndShownInItsColumn() {
        model.setRows(List.of(BOOKMARKS.get(0), BOOKMARKS.get(1).withCategory("Exobiology"), BOOKMARKS.get(2)));
        model.setSearch("exobio");

        assertEquals(List.of(2L), shownIds());
        assertEquals("Exobiology", model.getValueAt(0, BookmarkTableModel.COL_CATEGORY));
    }

    @Test
    void aBookmarkWithNoCategoryShowsAnEmptyCell() {
        assertEquals("", model.getValueAt(0, BookmarkTableModel.COL_CATEGORY));
    }

    private List<Long> shownIds() {
        return IntStream.range(0, model.getRowCount()).mapToObj(r -> model.bookmark(r).id()).toList();
    }

    private static List<Long> ids(List<LocationBookmark> bookmarks) {
        return bookmarks.stream().map(LocationBookmark::id).toList();
    }
}
