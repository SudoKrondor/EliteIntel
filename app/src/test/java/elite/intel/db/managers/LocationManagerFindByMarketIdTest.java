package elite.intel.db.managers;

import elite.intel.db.util.Database;
import elite.intel.gameapi.journal.events.dto.LocationDto;
import elite.intel.util.Cypher;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static elite.intel.gameapi.journal.events.dto.LocationDto.LocationType.MOON;
import static elite.intel.gameapi.journal.events.dto.LocationDto.LocationType.STATION;
import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Several rows may carry one MarketID: bodies stamped with the market of a station docked at there, and a
 * station under a name it no longer has. The station's own record is the one found.
 */
class LocationManagerFindByMarketIdTest {

    private final LocationManager locations = LocationManager.getInstance();

    @BeforeAll
    static void boot() throws Exception {
        Cypher.initializeKey();
        Database.init().close();
    }

    @Test
    void ofTwoNamesOnFileTheOneFiledLaterIsTheStation() {
        long system = 3200000000001L;
        long market = 4399402301L;
        store(system, null, "Bliss Prospect", market, STATION);
        store(system, null, "Phil Uranus", market, STATION);

        assertEquals("Phil Uranus", locations.findByMarketId(market).getStationName());
    }

    @Test
    void aStationsOwnRecordComesBeforeABodyStampedWithItsMarket() {
        long system = 3200000000002L;
        long market = 128667802L;
        store(system, null, "Jaques Station", market, STATION);
        store(system, "Colonia 3", "Jaques Station", market, MOON);

        LocationDto found = locations.findByMarketId(market);
        assertEquals(STATION, found.getLocationType());
        assertEquals(market, found.getBodyId(), "the station's own record is filed under its MarketID");
    }

    /**
     * A colonisation ship's record holds the decorated name and is filed under the plain one. Compared with the
     * decorated name, its own record did not look like its own, and a newer row filed under a body's name won.
     */
    @Test
    void aColonisationShipIsFoundUnderItsOwnRecord() {
        long system = 3200000000003L;
        long market = 3957011712L;
        String decorated = "$EXT_PANEL_ColonisationShip; Schroter's Progress";
        store(system, null, decorated, market, STATION);
        store(system, "Colonisation Test 1 a", decorated, market, STATION);

        LocationDto found = locations.findByMarketId(market);
        assertEquals("Schroter's Progress", found.getStationName());
        assertEquals(market, found.getBodyId(), "the ship's own record, not the one filed under the body");
    }

    @Test
    void noRowGivesAnEmptyRecord() {
        assertEquals(-1L, locations.findByMarketId(1L).getSystemAddress());
    }

    private static void store(long system, String planetName, String stationName, long marketId,
                              LocationDto.LocationType type) {
        LocationDto record = new LocationDto(planetName == null ? marketId : 3L, system);
        record.setStarName("Market Test " + system);
        if (planetName != null) record.setPlanetName(planetName);
        record.setStationName(stationName);
        record.setMarketID(marketId);
        record.setLocationType(type);
        LocationFixtures.store(record);
    }
}
