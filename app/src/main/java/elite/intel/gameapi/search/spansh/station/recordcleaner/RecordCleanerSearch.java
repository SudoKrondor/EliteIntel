package elite.intel.gameapi.search.spansh.station.recordcleaner;

import elite.intel.gameapi.search.spansh.station.StationSearchClient;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.List;

/**
 * The nearest ports with a Record Cleaner, the contact that clears high bounties and notoriety.
 *
 * <p>The Law &amp; Disorder update (game 4.5.0.0, 2026-12-09) removed Interstellar Factors: fines and low bounties are
 * now paid at any port's Administrative Contact, and only the heavy ones need a Record Cleaner, found in
 * low-security systems. Spansh lists it as its own station service, {@value #RECORD_CLEANER}.
 */
public class RecordCleanerSearch {

    /** Spansh's name for the service. */
    public static final String RECORD_CLEANER = "Record Cleaner";
    private static final Logger log = LogManager.getLogger(RecordCleanerSearch.class);

    /**
     * The nearest stations with a Record Cleaner, nearest first, or null when the search failed.
     *
     * @param requiresLargePad when true, only stations with a large pad are returned. The commander's ship
     *                         decides this, exactly as it does for a trade route: sending a Cutter to an
     *                         outpost it cannot dock at is a wasted trip, and the bounty stays unpaid.
     */
    public static List<RecordCleanerResultDto.Result> findNearestRecordCleaners(
            double x, double y, double z, int maxDistanceLy, int maxDistanceToArrivalLs, boolean requiresLargePad
    ) {

        try {
            RecordCleanerSearchCriteria criteria =
                    buildCriteria(x, y, z, maxDistanceLy, maxDistanceToArrivalLs, requiresLargePad);
            StationSearchClient client = StationSearchClient.getInstance();
            RecordCleanerResultDto dto = client.searchRecordCleaners(criteria);
            if (dto == null) return null;
            return dto.getResults();
        } catch (Exception e) {
            log.error("Failed to find a Record Cleaner", e);
        }
        return null;
    }

    /**
     * Test seam: package-private so the request body can be asserted without a live Spansh call.
     */
    static RecordCleanerSearchCriteria buildCriteria(
            double x, double y, double z, int maxDistanceLy, int maxDistanceToArrivalLs, boolean requiresLargePad) {

        RecordCleanerSearchCriteria.Distance distance =
                new RecordCleanerSearchCriteria.Distance("0.00", String.format("%.2f", (double) maxDistanceLy));

        RecordCleanerSearchCriteria.DistanceToArrival distanceToArrival =
                new RecordCleanerSearchCriteria.DistanceToArrival("<=>", 0, maxDistanceToArrivalLs);

        RecordCleanerSearchCriteria.Service service =
                new RecordCleanerSearchCriteria.Service(List.of(RECORD_CLEANER));

        RecordCleanerSearchCriteria.Filters filters = new RecordCleanerSearchCriteria.Filters();
        filters.setDistance(distance);
        filters.setDistanceToArrival(distanceToArrival);
        filters.setServices(List.of(service));
        if (requiresLargePad) {
            filters.setLargePads(RecordCleanerSearchCriteria.LargePads.atLeastOne());
        }

        RecordCleanerSearchCriteria criteria = new RecordCleanerSearchCriteria();
        criteria.setFilters(filters);
        criteria.setReferenceCoords(new RecordCleanerSearchCriteria.ReferenceCoords(x, y, z));
        // WHY a server-side sort: the page is five results, and without a sort Spansh returns five ARBITRARY
        // matches from the whole radius. Measured live from Sol on 2026-12-16: unsorted, the page held ports
        // at 76, 96 and 72 ly while the nearest was at 48. Sorting the page afterwards cannot recover that.
        criteria.setSort(List.of(new RecordCleanerSearchCriteria.DistanceSort()));
        return criteria;
    }
}
