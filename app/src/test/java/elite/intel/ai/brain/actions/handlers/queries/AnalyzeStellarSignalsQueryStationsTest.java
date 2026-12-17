package elite.intel.ai.brain.actions.handlers.queries;

import elite.intel.gameapi.journal.events.dto.FssSignalDto;
import elite.intel.gameapi.journal.events.dto.LocationDto;
import elite.intel.util.yaml.ToYamlConvertable;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The FSS reports every port by name, and the stations list names the ones on record: given both, the model
 * said "five locations" and named Bridges Depot twice. A station appears once, under stations.
 */
class AnalyzeStellarSignalsQueryStationsTest {

    private static final long SYSTEM = 3200000000001L;

    @Test
    void aListedStationIsNotRepeatedAmongTheSignals() {
        List<LocationDto> stations = List.of(station("Bridges Depot"));
        LocationDto body = new LocationDto(1L, SYSTEM);
        body.setPlanetName("Test 1");
        body.addDetectedSignal(signal("Bridges Depot", "Outpost"));
        body.addDetectedSignal(signal("bridges depot", "Outpost"));
        body.addDetectedSignal(signal("Baynes Vision", "Installation"));

        String signals = yaml(AnalyzeStellarSignalsQuery.toDiscoveredSignals(List.of(body),
                AnalyzeStellarSignalsQuery.stationNames(stations)));
        String listed = yaml(AnalyzeStellarSignalsQuery.extractStations(stations));

        assertFalse(signals.toLowerCase().contains("bridges depot"), signals);
        assertTrue(signals.contains("Baynes Vision"), "a port never docked at is only known from the FSS: " + signals);
        assertEquals(1, listed.split("Bridges Depot", -1).length - 1, listed);
    }

    @Test
    void aColonisationShipIsMatchedUnderItsDisplayName() {
        List<LocationDto> stations = List.of(station("$EXT_PANEL_ColonisationShip; Schroter's Progress"));
        LocationDto body = new LocationDto(1L, SYSTEM);
        body.setPlanetName("Test 1");
        body.addDetectedSignal(signal("$EXT_PANEL_ColonisationShip; Schroter's Progress", "Installation"));

        String signals = yaml(AnalyzeStellarSignalsQuery.toDiscoveredSignals(List.of(body),
                AnalyzeStellarSignalsQuery.stationNames(stations)));
        String listed = yaml(AnalyzeStellarSignalsQuery.extractStations(stations));

        assertFalse(signals.contains("Schroter"), signals);
        assertTrue(listed.contains("Schroter's Progress") && !listed.contains("EXT_PANEL"), listed);
    }

    /**
     * The FSS goes on calling a finished station a construction site for weeks; it is the station listed.
     */
    @Test
    void aFinishedStationTheFssStillCallsAConstructionSiteIsListedOnce() {
        List<LocationDto> stations = List.of(station("Fra Industrial Foundry"));
        LocationDto body = new LocationDto(1L, SYSTEM);
        body.setPlanetName("Test 1");
        body.addDetectedSignal(signal("Planetary Construction Site: Fra Industrial Foundry", "Installation"));
        body.addDetectedSignal(signal("Orbital Construction Site: Nakano's Folly", "Installation"));

        String signals = yaml(AnalyzeStellarSignalsQuery.toDiscoveredSignals(List.of(body),
                AnalyzeStellarSignalsQuery.stationNames(stations)));

        assertFalse(signals.contains("Fra Industrial Foundry"), signals);
        assertTrue(signals.contains("Nakano's Folly"), "a site we know nothing else of stays: " + signals);
    }

    private static LocationDto station(String name) {
        LocationDto station = new LocationDto(99L, SYSTEM);
        station.setStationName(name);
        station.setStationType("Outpost");
        station.setLocationType(LocationDto.LocationType.STATION);
        return station;
    }

    private static FssSignalDto signal(String name, String type) {
        FssSignalDto signal = new FssSignalDto();
        signal.setSystemAddress(SYSTEM);
        signal.setSignalName(name);
        signal.setSignalType(type);
        return signal;
    }

    private static String yaml(List<ToYamlConvertable> entries) {
        return entries.stream().map(ToYamlConvertable::toYaml).collect(Collectors.joining("\n"));
    }
}
