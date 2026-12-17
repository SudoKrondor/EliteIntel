package elite.intel.db.managers;

import elite.intel.db.util.Database;
import elite.intel.gameapi.journal.events.dto.LocationDto;
import elite.intel.util.Cypher;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.List;

import static elite.intel.gameapi.journal.events.dto.LocationDto.LocationType.FLEET_CARRIER;
import static elite.intel.gameapi.journal.events.dto.LocationDto.LocationType.MOON;
import static elite.intel.gameapi.journal.events.dto.LocationDto.LocationType.PRIMARY_STAR;
import static elite.intel.gameapi.journal.events.dto.LocationDto.LocationType.STATION;
import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * "The stations here" names each station once. A database holds a station under every name it had until the
 * next docking folds them, and older ones hold bodies stamped with the station docked at there: a reader that
 * took every row with a station name listed one station twice.
 */
class LocationManagerStationsInSystemTest {

    private final LocationManager locations = LocationManager.getInstance();

    @BeforeAll
    static void boot() throws Exception {
        Cypher.initializeKey();
        Database.init().close();
    }

    @Test
    void aStationOnFileUnderTwoNamesIsListedOnce() {
        long system = 3100000000001L;
        store(system, null, "Bliss Prospect", 4399402243L, STATION, "Coriolis");
        store(system, null, "Phil Uranus", 4399402243L, STATION, "Coriolis");
        store(system, null, "Bridges Depot", 4399402244L, STATION, "Outpost");

        assertEquals(List.of("Phil Uranus", "Bridges Depot"), names(system),
                "one per MarketID, the newer row winning a tie");
    }

    @Test
    void aBodyStampedWithAStationGivesWayToTheStationsOwnRecord() {
        long system = 3100000000002L;
        store(system, "Colonia", "Jaques Station", 128667761L, PRIMARY_STAR, "Orbis");
        store(system, null, "Jaques Station", 128667761L, STATION, "Orbis");

        List<LocationDto> stations = locations.findStationsInSystem(system);
        assertEquals(List.of("Jaques Station"), stations.stream().map(LocationDto::getStationName).toList());
        assertEquals(STATION, stations.getFirst().getLocationType());
    }

    @Test
    void aStationKnownOnlyFromAStampedBodyIsStillListed() {
        long system = 3100000000003L;
        store(system, "Leesti 1 a", "Vatermann LLC", 128673927L, MOON, "SurfaceStation");

        assertEquals(List.of("Vatermann LLC"), names(system));
    }

    /**
     * The construction site is on file under its own name until the station it built is docked at: one station.
     */
    @Test
    void aConstructionSiteAndTheStationItBecameAreListedOnce() {
        long system = 3100000000005L;
        store(system, null, "Orbital Construction Site: Nakano's Folly", 3956419328L, STATION, "SpaceConstructionDepot");
        store(system, null, "Nakano's Folly", 3956419329L, STATION, "Coriolis");

        assertEquals(List.of("Nakano's Folly"), names(system), "the station, filed later, wins");
    }

    @Test
    void carriersAreNotStations() {
        long system = 3100000000004L;
        store(system, null, "GHY-L8X", 3712500736L, FLEET_CARRIER, "FleetCarrier");
        store(system, "Sawait 4", "GHY-L8X", 3712500736L, MOON, "FleetCarrier");
        store(system, null, "Witt Hub", 3712500737L, STATION, "Coriolis");

        assertEquals(List.of("Witt Hub"), names(system));
    }

    private List<String> names(long system) {
        return locations.findStationsInSystem(system).stream().map(LocationDto::getStationName).toList();
    }

    private static void store(long system, String planetName, String stationName, long marketId,
                              LocationDto.LocationType type, String stationType) {
        LocationDto record = new LocationDto(planetName == null ? marketId : 1L, system);
        record.setStarName("Stations Test " + system);
        if (planetName != null) record.setPlanetName(planetName);
        record.setStationName(stationName);
        record.setStationType(stationType);
        record.setMarketID(marketId);
        record.setLocationType(type);
        LocationFixtures.store(record);
    }
}
