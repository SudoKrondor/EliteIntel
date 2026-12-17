package elite.intel.ai.brain.actions.handlers.queries;

import com.google.gson.JsonObject;
import elite.intel.ai.brain.actions.handlers.queries.struct.AiDataStruct;
import elite.intel.crew.CrewStation;
import elite.intel.db.managers.LocationManager;
import elite.intel.gameapi.SignalName;
import elite.intel.gameapi.StationName;
import elite.intel.gameapi.journal.events.FSSBodySignalsEvent;
import elite.intel.gameapi.journal.events.SAASignalsFoundEvent;
import elite.intel.gameapi.journal.events.dto.FssSignalDto;
import elite.intel.gameapi.journal.events.dto.LocationDto;
import elite.intel.gameapi.signals.SystemSignals;
import elite.intel.session.PlayerSession;
import elite.intel.util.StringUtls;
import elite.intel.util.yaml.ToYamlConvertable;
import elite.intel.util.yaml.YamlFactory;

import java.util.*;

@RegisterQuery(station = CrewStation.SCIENCE)
public class AnalyzeStellarSignalsQuery extends BaseQueryAnalyzer implements IntelQuery {
    public static final String ID = "query_signals_in_star_system";

    @Override
    public String llmDescription() {
        return "Report notable signal sources and points of interest in the current system: resource extraction sites, conflict zones, mining hotspots, and surface bio/geo signal counts.";
    }


    @Override public String id() { return ID; }


    private final PlayerSession playerSession = PlayerSession.getInstance();
    private final LocationManager locationManager = LocationManager.getInstance();

    @Override
    public JsonObject handle(String action, JsonObject params, String originalUserInput) throws Exception {
        String instructions = """
                Give the commander a briefing based on the question asked.
                Structure the answer in this order, skipping any section with no data, or not relevant to the question:
                
                1. SYSTEM OVERVIEW  one sentence covering allegiance, security level, and population.
                   If controllingPower is set, add who holds powerplay control.
                   Mention government type and primary economy.
                
                2. STATIONS & OUTPOSTS  list each entry from the stations field.
                   Include its type and controlling faction. If stations is empty, say none are on record.
                
                3. POINTS OF INTEREST  from discoveredSignals:
                   - Resource Extraction Sites (Low, Medium, High, Hazardous) are bounty hunting grounds,
                     not materials sites. Describe them as such.
                   - Conflict Zones are active combat areas for mercenary work.
                   - Other named POIs (megaships, nav beacons, tourist beacons) get a brief mention.
                   - Fleet carriers: state the count only, individual names are not useful.
                
                4. EXPLORATION DATA  from stellarObjectSignals:
                   - Biological signals: name the bodies and counts.
                   - Geological signals: name the bodies and counts.
                   - Mining hotspots: name the ring and hotspot types with counts.
                
                Data fields:
                - systemInfo:
                  - starSystem: system name
                  - allegiance: political allegiance (Federation / Empire / Alliance / Independent)
                  - government: government type
                  - security: security level
                  - economy: primary economy
                  - population: inhabitants (0 = uninhabited)
                  - controllingPower: powerplay faction holding this system (null if none)
                - stations: docking locations with known details (commander visited or started here)
                  - name: station or outpost name
                  - type: station type (Orbis, Coriolis, Outpost, PlanetaryPort, MegaShip, etc.)
                  - controllingFaction: local faction that controls this station (null if unknown)
                  - economy: station economy type (null if unknown)
                - discoveredSignals: scanned points of interest (FSS / nav scan)
                  - locationName: body where detected (null = system-wide or unknown body)
                  - signalName: name or label
                  - signalType: type classification
                - stellarObjectSignals: surface and ring signal counts per body
                  - bodyName: planet or moon (null for rings)
                  - ringName: ring name (null for planets/moons)
                  - signalType: signal category
                  - hotspotsAndSignals: map of signal subtype to count
                
                
                DO NOT EMIT DATA THAT IS NOT RELEVANT TO THE QUESTION ASK.
                EXAMPLE IF COMMANDER ASKS FOR MINING SITES COMMANDER DOES NOT CARE ABOUT STATIONS OR POLITICAL ALLEGIANCE
                """;

        long systemAddress = playerSession.currentSystemAddress();
        Collection<LocationDto> locations = locationManager.findAllBySystemAddress(systemAddress);
        List<LocationDto> stations = locationManager.findStationsInSystem(systemAddress);

        return process(
                new AiDataStruct(
                        instructions,
                        new DataDto(
                                extractSystemInfo(locations),
                                extractStations(stations),
                                aggregateSignals(locations),
                                toDiscoveredSignals(locations, stationNames(stations))
                        )
                ),
                originalUserInput
        );
    }

    private SystemInfoDto extractSystemInfo(Collection<LocationDto> locations) {
        LocationDto best = null;
        for (LocationDto loc : locations) {
            if (loc.getLocationType() == LocationDto.LocationType.PRIMARY_STAR) {
                best = loc;
                break;
            }
        }
        if (best == null) {
            for (LocationDto loc : locations) {
                if (loc.getAllegiance() != null || loc.getGovernment() != null) {
                    best = loc;
                    break;
                }
            }
        }
        if (best == null) return null;
        return new SystemInfoDto(
                best.getStarName(),
                best.getAllegiance(),
                best.getGovernment(),
                best.getSecurity(),
                best.getEconomy(),
                best.getPopulation(),
                best.getControllingPower()
        );
    }

    /**
     * WHY from {@link LocationManager#findStationsInSystem} rather than from the system's rows: the rows hold
     * a station under every name it had, and older ones hold bodies stamped with the station docked at there,
     * so reading every row with a station name listed one station twice.
     */
    static List<ToYamlConvertable> extractStations(List<LocationDto> stations) {
        List<ToYamlConvertable> result = new ArrayList<>();
        for (LocationDto loc : stations) {
            String name = StationName.display(loc.getStationName());
            if (name == null || name.isBlank()) continue;
            result.add(new StationEntry(
                    name,
                    loc.getStationType(),
                    loc.getStationFaction(),
                    loc.getStationEconomy()
            ));
        }
        return result;
    }

    private List<ToYamlConvertable> aggregateSignals(Collection<LocationDto> locations) {
        List<ToYamlConvertable> result = new ArrayList<>();
        // body → ringId → type → count
        Map<String, Map<String, Map<String, Integer>>> grouping = new LinkedHashMap<>();
        for (LocationDto location : locations) {
            String body = location.getPlanetShortName();
            if (body == null || body.isBlank()) continue;

            String ringName = location.getPlanetShortName();
            Map<String, Map<String, Integer>> bodyMap = grouping.computeIfAbsent(body, k -> new LinkedHashMap<>());
            Map<String, Integer> hotspots = bodyMap.computeIfAbsent(ringName, k -> new LinkedHashMap<>());

            List<SAASignalsFoundEvent.Signal> saa = location.getSaaSignals();
            if (saa != null) {
                for (SAASignalsFoundEvent.Signal s : saa) {
                    String type = StringUtls.humanizeBindingName(s.getType());
                    if (!type.isBlank()) hotspots.merge(type, s.getCount(), Integer::sum);
                }
            }

            List<FSSBodySignalsEvent.Signal> fss = location.getFssSignals();
            if (fss != null) {
                for (FSSBodySignalsEvent.Signal s : fss) {
                    String type = SignalName.display(s.getTypeLocalised(), s.getType());
                    if (type != null && !type.isBlank()) hotspots.merge(type, s.getCount(), Integer::sum);
                }
            }
        }

        for (Map.Entry<String, Map<String, Map<String, Integer>>> bodyEntry : grouping.entrySet()) {
            String body = bodyEntry.getKey();
            for (Map.Entry<String, Map<String, Integer>> entry : bodyEntry.getValue().entrySet()) {
                Map<String, Integer> signals = entry.getValue();
                if (signals.isEmpty()) continue;
                String ringName = body.contains("Ring") ? body : null;
                String planetName = body.contains("Ring") ? null : body;
                result.add(new SignalEntry(planetName, entry.getKey(), ringName, signals));
            }
        }
        return result;
    }

    static Set<String> stationNames(List<LocationDto> stations) {
        Set<String> names = new HashSet<>();
        for (LocationDto station : stations) {
            String key = StationName.matchKey(station.getStationName());
            if (key != null && !key.isBlank()) names.add(key);
        }
        return names;
    }

    /**
     * The FSS's signals, a station already listed under stations left out: the FSS reports every port by name,
     * and the model given both lists named the station twice ("Bridges Depot" in each). A finished station the
     * FSS still calls a construction site is the same station (see {@link StationName#matchKey}). A port the
     * commander has never docked at is only here, so it stays.
     */
    static List<ToYamlConvertable> toDiscoveredSignals(Collection<LocationDto> locations, Set<String> listedStations) {
        List<ToYamlConvertable> named = new ArrayList<>();
        Map<String, Integer> typeCounts = new LinkedHashMap<>();
        Set<String> gameCodeSeen = new LinkedHashSet<>();

        // Through SystemSignals so a signal filed against two body records counts once: the carrier line is a
        // bare number, and a system holding one carrier was reporting two. See SystemSignals for why the rows
        // disagree in the first place.
        for (SystemSignals.Sighting sighting : SystemSignals.distinct(locations)) {
            FssSignalDto signal = sighting.signal();
            String type = signal.getSignalType();
            String rawName = signal.getSignalName();
            String localised = signal.getSignalNameLocalised();
            String displayName = (localised != null && !localised.isBlank()) ? localised : rawName;

            boolean isCarrier = "FleetCarrier".equalsIgnoreCase(type) || "SquadronCarrier".equalsIgnoreCase(type);
            boolean isGameCode = rawName != null && rawName.startsWith("$");

            boolean listedAsStation = displayName != null
                    && listedStations.contains(StationName.matchKey(displayName));

            if (isCarrier) {
                typeCounts.merge(type, 1, Integer::sum);
            } else if (listedAsStation) {
                // already under stations
            } else if (isGameCode) {
                if (displayName != null && !displayName.isBlank()) gameCodeSeen.add(displayName);
            } else if (displayName != null && !displayName.isBlank()) {
                named.add(new DiscoveredSignal(sighting.recordedAgainst(), displayName, type));
            }
        }

        gameCodeSeen.forEach(label -> named.add(new DiscoveredSignal(null, label, label)));
        typeCounts.forEach((label, count) -> named.add(new DiscoveredSignal(null, count + " " + label, label)));
        return named;
    }

    private record SystemInfoDto(
            String starSystem,
            String allegiance,
            String government,
            String security,
            String economy,
            long population,
            String controllingPower
    ) implements ToYamlConvertable {
        @Override
        public String toYaml() {
            return YamlFactory.toYaml(this);
        }
    }

    private record StationEntry(
            String name,
            String type,
            String controllingFaction,
            String economy
    ) implements ToYamlConvertable {
        @Override
        public String toYaml() {
            return YamlFactory.toYaml(this);
        }
    }

    private record DiscoveredSignal(
            String locationName,
            String signalName,
            String signalType
    ) implements ToYamlConvertable {
        @Override
        public String toYaml() {
            return YamlFactory.toYaml(this);
        }
    }

    private record SignalEntry(
            String bodyName,
            String signalType,
            String ringName,
            Map<String, Integer> hotspotsAndSignals
    ) implements ToYamlConvertable {
        @Override
        public String toYaml() {
            return YamlFactory.toYaml(this);
        }
    }

    private record DataDto(
            SystemInfoDto systemInfo,
            List<ToYamlConvertable> stations,
            List<ToYamlConvertable> stellarObjectSignals,
            List<ToYamlConvertable> discoveredSignals
    ) implements ToYamlConvertable {
        @Override
        public String toYaml() {
            return YamlFactory.toYaml(this);
        }
    }
}
