package elite.intel.junit.gameapi.journal.subscribers;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import elite.intel.db.managers.LocationFixtures;
import elite.intel.db.managers.LocationManager;
import elite.intel.gameapi.journal.events.ApproachSettlementEvent;
import elite.intel.gameapi.journal.events.DockedEvent;
import elite.intel.gameapi.journal.events.dto.LocationDto;
import elite.intel.gameapi.journal.subscribers.DockedStationRecord;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * A settlement is a place, not a property of the moon it stands on. Its market, services and faction used to
 * be written onto the body the ship dropped at - the same record a landing and a scan write to - which is how
 * a moon came to carry a market.
 */
class DockedStationRecordTest {

    private static final AtomicInteger RUN = new AtomicInteger();

    private final LocationManager locations = LocationManager.getInstance();

    @Test
    void aSettlementIsFiledUnderItsOwnName() {
        int run = RUN.incrementAndGet();
        long sysAddr = 3_618_249_902_451L + run;
        long marketId = 128_680_583L + run;
        long bodyId = 7L;
        String star = "Settlement Test " + run;
        String moon = star + " 1 a";
        String settlement = "Trophy Camp " + run;

        LocationDto body = new LocationDto(bodyId, sysAddr);
        body.setStarName(star);
        body.setPlanetName(moon);
        body.setLocationType(LocationDto.LocationType.MOON);
        LocationFixtures.store(body);

        DockedStationRecord.of(approachSettlement(settlement, marketId, sysAddr, bodyId, "Alliance"), star).store();

        LocationDto stored = locations.findByMarketId(marketId);
        assertEquals(settlement, stored.getStationName());
        assertEquals(star, stored.getStarName());
        assertEquals(LocationDto.LocationType.STATION, stored.getLocationType());
        assertEquals("Alliance", stored.getStationAllegiance());
        assertEquals(marketId, stored.getBodyId(), "a settlement has no BodyID of its own to be filed under");
        assertEquals("body", stored.getParentBodyName(), "the body it stands on is what counts it towards a planet");

        LocationDto stillTheMoon = locations.findBySystemAddress(sysAddr, moon);
        assertEquals(LocationDto.LocationType.MOON, stillTheMoon.getLocationType());
        assertNull(stillTheMoon.getStationName());
        assertEquals(0L, stillTheMoon.getMarketID(), "the settlement's market does not belong to the moon");
    }

    @Test
    void anEventThatNamesNoAllegianceDoesNotEraseTheOneWeHave() {
        int run = RUN.incrementAndGet();
        long sysAddr = 3_618_249_902_451L + run;
        long marketId = 128_680_583L + run;
        String star = "Settlement Test " + run;
        String settlement = "Trophy Camp " + run;

        // Two thirds of these events leave StationAllegiance out rather than reporting it empty.
        DockedStationRecord.of(approachSettlement(settlement, marketId, sysAddr, 7L, "Alliance"), star).store();
        DockedStationRecord.of(dockedAt(settlement, marketId, sysAddr, star)).store();

        LocationDto stored = locations.findByMarketId(marketId);
        assertEquals("Alliance", stored.getStationAllegiance());
        assertEquals("CraterOutpost", stored.getStationType(), "the docking is what learns the station's type");
    }

    /**
     * A commander renames a station they built; the MarketID stays. Each name used to get a record, and the
     * station was found by MarketID under whichever SQLite returned first - the old name.
     */
    @Test
    void aRenamedStationIsFiledUnderTheNameItHasNow() {
        int run = RUN.incrementAndGet();
        long sysAddr = 3_618_249_902_451L + run;
        long marketId = 4_399_402_243L + run;
        String star = "Rename Test " + run;

        DockedStationRecord.of(approachSettlement("Bliss Prospect " + run, marketId, sysAddr, 7L, "Alliance"), star).store();
        DockedStationRecord.of(dockedAt("Phil Uranus " + run, marketId, sysAddr, star)).store();

        LocationDto stored = locations.findByMarketId(marketId);
        assertEquals("Phil Uranus " + run, stored.getStationName());
        assertEquals("Alliance", stored.getStationAllegiance(), "what the old name's visits learned is kept");
        assertEquals(List.of("Phil Uranus " + run), stationNames(sysAddr), "the old name is not listed beside the new one");
    }

    /**
     * A database written before renames were folded holds both names. The next docking leaves one.
     */
    @Test
    void aDockingDropsTheOldNameWhenBothAreOnFile() {
        int run = RUN.incrementAndGet();
        long sysAddr = 3_618_249_902_451L + run;
        long marketId = 4_397_565_955L + run;
        String star = "Rename Test " + run;
        storeStation("Mrkos Point " + run, marketId, sysAddr, star, LocationDto.LocationType.STATION, true);
        storeStation("Krondors Rest " + run, marketId, sysAddr, star, LocationDto.LocationType.STATION, false);

        DockedStationRecord.of(dockedAt("Krondors Rest " + run, marketId, sysAddr, star)).store();

        assertEquals("Krondors Rest " + run, locations.findByMarketId(marketId).getStationName());
        assertEquals(List.of("Krondors Rest " + run), stationNames(sysAddr));
    }

    @Test
    void theCommandersOwnFieldsMoveWithTheName() {
        int run = RUN.incrementAndGet();
        long sysAddr = 3_618_249_902_451L + run;
        long marketId = 4_387_518_211L + run;
        String star = "Rename Test " + run;
        storeStation("Planetary Construction Site: Bassett " + run, marketId, sysAddr, star, LocationDto.LocationType.STATION, true);

        DockedStationRecord.of(dockedAt("Bassett " + run, marketId, sysAddr, star)).store();

        LocationDto stored = locations.findByMarketId(marketId);
        assertEquals("Bassett " + run, stored.getStationName());
        assertTrue(stored.isHomeSystem());
    }

    /**
     * Older databases hold bodies stamped with the market of a station docked at there. The body is not the
     * station's old record and must survive the docking.
     */
    @Test
    void aBodyCarryingTheMarketIsLeftAlone() {
        int run = RUN.incrementAndGet();
        long sysAddr = 3_618_249_902_451L + run;
        long marketId = 128_667_761L + run;
        String star = "Rename Test " + run;
        LocationDto body = new LocationDto(3L, sysAddr);
        body.setStarName(star);
        body.setPlanetName(star + " 3");
        body.setStationName("Jaques Station " + run);
        body.setMarketID(marketId);
        body.setLocationType(LocationDto.LocationType.MOON);
        LocationFixtures.store(body);

        DockedStationRecord.of(dockedAt("Jaques Station " + run, marketId, sysAddr, star)).store();

        assertEquals(LocationDto.LocationType.MOON, locations.findBySystemAddress(sysAddr, star + " 3").getLocationType());
        assertEquals(LocationDto.LocationType.STATION, locations.findByMarketId(marketId).getLocationType(),
                "the station's own record is found before a body carrying its market");
    }

    /**
     * A carrier moves, so its record under its old callsign may be in another system. What that record learned
     * comes along: it is refiled in the system of the docking, or the write after it would start afresh.
     */
    @Test
    void aCarriersOldCallsignIsFoldedWhereverItWasLeft() {
        int run = RUN.incrementAndGet();
        long oldSystem = 3_618_249_902_451L + run;
        long newSystem = oldSystem + 1_000_000L;
        long marketId = 3_701_463_296L + run;
        LocationDto carrier = new LocationDto(marketId, oldSystem);
        carrier.setStarName("Borann " + run);
        carrier.setStationName("V27-X8B" + run);
        carrier.setMarketID(marketId);
        carrier.setLocationType(LocationDto.LocationType.FLEET_CARRIER);
        carrier.setStationAllegiance("Independent");
        LocationFixtures.store(carrier);

        DockedStationRecord.of(dockedAt("JZY-4XL" + run, marketId, newSystem, "GCRV " + run, "FleetCarrier")).store();

        assertTrue(locations.findAllBySystemAddress(oldSystem).isEmpty(), "the old callsign's record is gone");
        LocationDto stored = locations.findByMarketId(marketId);
        assertEquals("JZY-4XL" + run, stored.getStationName());
        assertEquals(newSystem, stored.getSystemAddress());
        assertEquals("Independent", stored.getStationAllegiance(), "a docking carries no allegiance, so this came from the old record");
    }

    /**
     * Names are unique per system only. A station renamed to a name a station elsewhere has is still this
     * station: its old record is refiled, not dropped as though the namesake were it.
     */
    @Test
    void aStationRenamedToANameUsedElsewhereKeepsWhatItLearned() {
        int run = RUN.incrementAndGet();
        long sysAddr = 3_618_249_902_451L + run;
        long marketId = 4_401_112_067L + run;
        String star = "Rename Test " + run;
        storeStation("Smith Port " + run, marketId + 1, sysAddr + 1, "Elsewhere " + run, LocationDto.LocationType.STATION, false);
        storeStation("Bliss Prospect " + run, marketId, sysAddr, star, LocationDto.LocationType.STATION, true);

        DockedStationRecord.of(dockedAt("Smith Port " + run, marketId, sysAddr, star)).store();

        LocationDto stored = locations.findByMarketId(marketId);
        assertEquals("Smith Port " + run, stored.getStationName());
        assertEquals(sysAddr, stored.getSystemAddress());
        assertTrue(stored.isHomeSystem(), "the commander's field came with the record");
        assertEquals(List.of("Smith Port " + run), stationNames(sysAddr));
    }

    /**
     * An approach says a settlement is there but not what kind of port it is. Unknown is not a carrier: the
     * settlement is one of the system's stations from the approach on, landed at or not.
     */
    @Test
    void aSettlementOnlyApproachedIsAmongTheStations() {
        int run = RUN.incrementAndGet();
        long sysAddr = 3_618_249_902_451L + run;
        long marketId = 128_690_311L + run;
        String star = "Approach Test " + run;

        DockedStationRecord.of(approachSettlement("Ochoa Hold " + run, marketId, sysAddr, 4L, null), star).store();

        List<LocationDto> stations = locations.findStationsInSystem(sysAddr);
        assertEquals(List.of("Ochoa Hold " + run), stations.stream().map(LocationDto::getStationName).toList());
        assertNull(stations.getFirst().getRecordedStationType(), "the approach did not invent a type");
        assertEquals("body", stations.getFirst().getParentBodyName());
    }

    /**
     * A station's MarketID is unique, but its old record is never in another system: one there is not folded.
     */
    @Test
    void aStationRecordInAnotherSystemIsNotFolded() {
        int run = RUN.incrementAndGet();
        long sysAddr = 3_618_249_902_451L + run;
        long marketId = 4_234_480_899L + run;
        storeStation("Pinto Vision " + run, marketId, sysAddr + 1, "Elsewhere " + run, LocationDto.LocationType.STATION, false);

        DockedStationRecord.of(dockedAt("Pinto Hub " + run, marketId, sysAddr, "Here " + run)).store();

        assertEquals(List.of("Pinto Vision " + run), stationNames(sysAddr + 1));
    }

    private List<String> stationNames(long systemAddress) {
        return locations.findStationsInCurrentStarSystem(systemAddress).stream().map(LocationDto::getStationName).toList();
    }

    private static void storeStation(String name, long marketId, long systemAddress, String star,
                                     LocationDto.LocationType type, boolean home) {
        LocationDto station = new LocationDto(marketId, systemAddress);
        station.setStarName(star);
        station.setStationName(name);
        station.setMarketID(marketId);
        station.setLocationType(type);
        station.setHomeSystem(home);
        LocationFixtures.store(station);
    }

    private static ApproachSettlementEvent approachSettlement(String name, long marketId, long systemAddress,
                                                              long bodyId, String allegiance) {
        JsonObject j = new JsonObject();
        j.addProperty("timestamp", Instant.now().toString());
        j.addProperty("event", "ApproachSettlement");
        j.addProperty("Name", name);
        j.addProperty("MarketID", marketId);
        j.addProperty("SystemAddress", systemAddress);
        j.addProperty("BodyID", bodyId);
        j.addProperty("BodyName", "body");
        j.addProperty("Latitude", 1.0);
        j.addProperty("Longitude", 2.0);
        if (allegiance != null) j.addProperty("StationAllegiance", allegiance);
        j.addProperty("StationGovernment", "$government_Engineer;");
        j.addProperty("StationGovernment_Localised", "Workshop");
        j.addProperty("StationEconomy", "$economy_Colony;");
        j.addProperty("StationEconomy_Localised", "Colony");
        j.add("StationFaction", JsonParser.parseString("{\"Name\":\"Tod 'The Blaster' McQuinn\"}"));
        JsonArray services = new JsonArray();
        services.add("dock");
        services.add("refuel");
        j.add("StationServices", services);
        return new ApproachSettlementEvent(j);
    }

    /**
     * The docking that follows: it carries the station type, and never a StationAllegiance.
     */
    private static DockedEvent dockedAt(String name, long marketId, long systemAddress, String starSystem) {
        return dockedAt(name, marketId, systemAddress, starSystem, "CraterOutpost");
    }

    private static DockedEvent dockedAt(String name, long marketId, long systemAddress, String starSystem, String type) {
        JsonObject j = new JsonObject();
        j.addProperty("timestamp", Instant.now().toString());
        j.addProperty("event", "Docked");
        j.addProperty("StationName", name);
        j.addProperty("StationType", type);
        j.addProperty("StarSystem", starSystem);
        j.addProperty("SystemAddress", systemAddress);
        j.addProperty("MarketID", marketId);
        j.addProperty("StationGovernment", "$government_Engineer;");
        j.addProperty("StationGovernment_Localised", "Workshop");
        j.addProperty("StationEconomy", "$economy_Colony;");
        j.addProperty("StationEconomy_Localised", "Colony");
        j.add("StationFaction", JsonParser.parseString("{\"Name\":\"Tod 'The Blaster' McQuinn\"}"));
        JsonArray services = new JsonArray();
        services.add("dock");
        j.add("StationServices", services);
        j.addProperty("DistFromStarLS", 100.0);
        return new DockedEvent(j);
    }
}
