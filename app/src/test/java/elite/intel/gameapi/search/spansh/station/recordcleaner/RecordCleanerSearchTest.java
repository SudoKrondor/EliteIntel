package elite.intel.gameapi.search.spansh.station.recordcleaner;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The pad requirement has to reach Spansh, and it has to reach it in the shape the stations endpoint accepts.
 *
 * <p>Spansh exposes no boolean "large pad required" on {@code /api/stations/search}: the pad constraint is a
 * range over the station's large-pad count, so "requires a large pad" is the range {@code [1, MANY]}. Asserted
 * on the serialized body rather than the object because the wire shape is the whole point - a filter Gson
 * emits under a different key, or with the wrong comparison, is silently ignored by the API and the commander
 * gets sent to an outpost their Cutter cannot dock at.
 */
class RecordCleanerSearchTest {

    @Test
    void aLargeShipAsksForStationsWithALargePad() {
        JsonObject filters = filtersOf(RecordCleanerSearch.buildCriteria(1, 2, 3, 100, 6000, true));

        assertTrue(filters.has("large_pads"), () -> "pad filter missing from " + filters);
        JsonObject largePads = filters.getAsJsonObject("large_pads");
        assertEquals("<=>", largePads.get("comparison").getAsString());
        assertEquals(1, largePads.getAsJsonArray("value").get(0).getAsInt(),
                "at least one large pad");
        assertTrue(largePads.getAsJsonArray("value").get(1).getAsInt() > 1,
                "upper bound must not exclude stations with several large pads");
    }

    @Test
    void aSmallShipLeavesThePadSizeUnconstrained() {
        JsonObject filters = filtersOf(RecordCleanerSearch.buildCriteria(1, 2, 3, 100, 6000, false));

        assertFalse(filters.has("large_pads"),
                () -> "a medium or small ship must still see outposts: " + filters);
    }

    @Test
    void thePadFilterDoesNotDisplaceTheServiceFilter() {
        JsonObject filters = filtersOf(RecordCleanerSearch.buildCriteria(1, 2, 3, 100, 6000, true));

        assertEquals(RecordCleanerSearch.RECORD_CLEANER,
                filters.getAsJsonArray("services").get(0).getAsJsonObject()
                        .getAsJsonArray("name").get(0).getAsString());
        assertTrue(filters.has("distance"));
        assertTrue(filters.has("distance_to_arrival"));
    }

    /**
     * The page is five results. Unsorted, Spansh fills it with any five matches in the radius, so "nearest" was
     * really "somewhere within 100 ly" - measured live from Sol, 76/96/72 ly while the nearest was 48.
     */
    @Test
    void theSearchAsksForTheNearestFirst() {
        JsonObject body = JsonParser.parseString(
                RecordCleanerSearch.buildCriteria(1, 2, 3, 100, 6000, false).toJson()).getAsJsonObject();

        JsonObject sort = body.getAsJsonArray("sort").get(0).getAsJsonObject();
        assertEquals("asc", sort.getAsJsonObject("distance").get("direction").getAsString());
    }

    private static JsonObject filtersOf(RecordCleanerSearchCriteria criteria) {
        return JsonParser.parseString(criteria.toJson()).getAsJsonObject().getAsJsonObject("filters");
    }
}
