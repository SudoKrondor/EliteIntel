package elite.intel.gameapi.bookmarks;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class LocationBookmarkTest {

    @Test
    void askingTwiceWithoutMovingIsTheSameSpot() {
        LocationBookmark first = LocationBookmark.surface("Sol", "Moon", 10.00001, 20.00001);
        LocationBookmark again = LocationBookmark.surface("sol", "MOON", 10.0002, 20.0002).withId(7);

        assertTrue(first.samePlaceAs(again));
    }

    @Test
    void anotherSpotOnTheSameMoonIsAnotherBookmark() {
        LocationBookmark camp = LocationBookmark.surface("Sol", "Moon", 10.0, 20.0);
        LocationBookmark crater = LocationBookmark.surface("Sol", "Moon", 10.5, 20.0);

        assertFalse(camp.samePlaceAs(crater));
    }

    @Test
    void theSameNamesAtDifferentPrecisionsAreDifferentPlaces() {
        assertFalse(LocationBookmark.system("Sol").samePlaceAs(LocationBookmark.planet("Sol", "Earth")));
    }

    @Test
    void vegaSaysTheCommandersNameOnlyWhenTheyGaveOne() {
        LocationBookmark camp = LocationBookmark.surface("Sol", "Moon", 10.0, 20.0);

        assertEquals("Moon", camp.spokenName(), "the place, never the coordinates");
        assertEquals("Brain trees", camp.withDisplayName("  Brain trees ").spokenName());
    }

    @Test
    void aBlankNameTakesTheRenameBack() {
        LocationBookmark renamed = LocationBookmark.system("Sol").withDisplayName("Home");

        assertFalse(renamed.withDisplayName("   ").isRenamed());
        assertFalse(renamed.withDisplayName(null).isRenamed());
    }

    @Test
    void theNameIsNotPartOfThePlace() {
        assertTrue(LocationBookmark.system("Sol").samePlaceAs(LocationBookmark.system("Sol").withDisplayName("Home")));
    }

    @Test
    void theCategoryIsNotPartOfThePlace() {
        assertTrue(LocationBookmark.station("Shinrarta Dezhra", "Jameson Memorial").withCategory("Engineers")
                .samePlaceAs(LocationBookmark.station("Shinrarta Dezhra", "Jameson Memorial").withCategory("Pilots")));
    }

    @Test
    void aCategoryIsKeptTrimmedAndABlankOneIsNone() {
        assertEquals("Exobiology", LocationBookmark.system("Sol").withCategory("  Exobiology ").category());
        assertNull(LocationBookmark.system("Sol").withCategory("Trade").withCategory("   ").category());
        assertNull(LocationBookmark.storedCategory(null));
    }

    @Test
    void spacesInsideACategoryAreMadeOne() {
        assertEquals("Guardian sites", LocationBookmark.storedCategory(" Guardian   sites\t"));
    }

    @Test
    void aCategoryTakesTheSpellingInUseWhateverItsCase() {
        assertEquals("Engineers", LocationBookmark.spelledAs("engineers", List.of("Trade", "Engineers")));
        assertEquals("Mining", LocationBookmark.spelledAs("Mining", List.of("Trade")));
        assertNull(LocationBookmark.spelledAs(null, List.of("Trade")));
    }

    @Test
    void aCategoryLongerThanTheLimitIsCut() {
        String kept = LocationBookmark.storedCategory("x".repeat(LocationBookmark.MAX_CATEGORY_LENGTH + 10));

        assertEquals(LocationBookmark.MAX_CATEGORY_LENGTH, kept.length());
    }

    @Test
    void theCutNeverLeavesHalfAnEmoji() {
        // An emoji is two chars in Java but one character to the user; the limit counts what the user sees.
        String rocket = "\uD83D\uDE80";
        String kept = LocationBookmark.storedCategory(rocket.repeat(LocationBookmark.MAX_CATEGORY_LENGTH + 1));

        assertEquals(LocationBookmark.MAX_CATEGORY_LENGTH, kept.codePointCount(0, kept.length()));
        assertEquals(rocket.repeat(LocationBookmark.MAX_CATEGORY_LENGTH), kept);
    }
}
