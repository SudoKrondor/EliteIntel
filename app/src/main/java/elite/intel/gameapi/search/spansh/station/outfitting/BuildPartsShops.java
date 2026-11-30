package elite.intel.gameapi.search.spansh.station.outfitting;

import elite.intel.gameapi.search.PermitLockedSystems;
import elite.intel.gameapi.search.spansh.station.StationSearchClient;
import elite.intel.gameapi.search.spansh.station.marketstation.TradeStationSearchCriteria;
import elite.intel.gameapi.search.spansh.station.marketstation.TradeStationSearchResultDto;
import elite.intel.gameapi.search.spansh.station.marketstation.TradeStationSearchResultDto.StationResult;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;

/**
 * Where to buy the parts a ship build still needs: as few stops as possible, the cheap ones first.
 * <p>
 * A commander pledged to a power shops first at that power's stronghold carrier, and one who is Elite in any career
 * at Jameson Memorial, because both sell at a discount - but only when it is within {@link #MAX_JUMPS} jumps of the
 * ship being flown, since nobody saves credits by crossing the bubble. Whatever those do not stock is bought at the
 * nearby stations that stock the most of it.
 * <p>
 * Parts are matched on the game's own module symbol, which Spansh lists for every module as {@code ed_symbol}, so no
 * name is ever guessed. Two exceptions come from the game itself:
 * <ul>
 *     <li>Guardian modules never appear in Spansh's listings: they are unlocked once at a Guardian Technology
 *     Broker, then sold at stronghold carriers, Jameson Memorial and stations with a Guardian broker. They count as
 *     stocked at the first two, and are otherwise left for the commander to find.</li>
 *     <li>Powerplay modules are sold only at stronghold carriers, to a pledged commander with enough merits.</li>
 * </ul>
 * The modules are bought where they are found and stored there if the ship is elsewhere, so the stops are chosen for
 * the ship being flown: its pad size and its jump range.
 */
public final class BuildPartsShops {

    /** How far a discount is worth flying, in jumps of the ship being flown. */
    public static final int MAX_JUMPS = 6;
    /** Every Powerplay stronghold carrier goes by this name in Spansh, whatever system it is in. */
    static final String STRONGHOLD_CARRIER = "Stronghold Carrier";
    static final String JAMESON_SYSTEM = "Shinrarta Dezhra";
    static final String JAMESON_MEMORIAL = "Jameson Memorial";
    /** Stronghold carriers to weigh: the nearest of the commander's power is almost always among them. */
    static final int STRONGHOLD_CANDIDATES = 25;
    /**
     * Nearby stations to weigh. Each carries its full outfitting list (about 70 kB measured), so a page of 40 is a
     * few megabytes - one request rather than one per part.
     */
    static final int NEARBY_CANDIDATES = 40;
    static final int NEARBY_RADIUS_LY = 500;
    /** Stops in one plan. A build that needs more than three shops is asked for again after the first. */
    static final int MAX_STOPS = 3;
    private static final int PADS_MANY = 100;

    private static final Logger log = LogManager.getLogger(BuildPartsShops.class);

    private BuildPartsShops() {
    }

    /** A module to buy, by its symbol, and whether it is sold under conditions of its own. */
    public record WantedPart(String symbol, boolean guardian, boolean powerplay) {
        String key() {
            return symbol.toLowerCase(Locale.ROOT);
        }
    }

    public enum StopKind {
        STRONGHOLD_CARRIER, JAMESON_MEMORIAL, NEARBY
    }

    /** A station to buy some of the parts at, and which. */
    public record Stop(StopKind kind, String starSystem, String stationName, String stationType, double distanceLy,
                       List<WantedPart> parts) {
        public Stop {
            parts = List.copyOf(parts);
        }
    }

    /** The stops, in the order to fly them, and the parts no stop stocks. */
    public record Plan(List<Stop> stops, List<WantedPart> notFound) {
        public Plan {
            stops = List.copyOf(stops);
            notFound = List.copyOf(notFound);
        }
    }

    /**
     * Who is shopping, and in what.
     *
     * @param currentSystem the system the ship is in; a nearby station there is never a stop - see
     *                      {@code CurrentSystemFilter}
     * @param jumpRangeLy   the ship's maximum jump range; 0 when unknown, which rules out every discount stop
     * @param pledgedPower  the power the commander is pledged to, or null
     * @param elite         Elite in at least one career, which is what Shinrarta Dezhra's permit asks
     */
    public record Shopper(double x, double y, double z, String currentSystem, boolean largePad, double jumpRangeLy,
                          String pledgedPower, boolean elite) {
        boolean withinReach(double distanceLy) {
            return jumpRangeLy > 0 && distanceLy <= MAX_JUMPS * jumpRangeLy;
        }
    }

    /** Plans the shopping on Spansh's live data. */
    public static Plan plan(List<WantedPart> parts, Shopper shopper) {
        StationSearchClient client = StationSearchClient.getInstance();
        return plan(parts, shopper, client::searchStations, PermitLockedSystems::isReachable);
    }

    /**
     * @param search    one Spansh station search; null for a failed request
     * @param reachable whether the commander may be sent to a system (permits, their own exclusions)
     */
    static Plan plan(List<WantedPart> parts, Shopper shopper,
                     Function<TradeStationSearchCriteria, TradeStationSearchResultDto> search,
                     Function<String, Boolean> reachable) {
        List<WantedPart> remaining = new ArrayList<>(parts);
        List<Stop> stops = new ArrayList<>();
        if (remaining.isEmpty()) return new Plan(stops, remaining);

        if (shopper.pledgedPower() != null) {
            strongholdCarrier(shopper, search).ifPresent(station ->
                    addStop(stops, remaining, StopKind.STRONGHOLD_CARRIER, station, true));
        }
        if (shopper.elite() && !remaining.isEmpty() && reachable.apply(JAMESON_SYSTEM)) {
            jamesonMemorial(shopper, search).ifPresent(station ->
                    addStop(stops, remaining, StopKind.JAMESON_MEMORIAL, station, true));
        }
        // Powerplay modules are sold nowhere else, so the nearby search is not asked for them.
        if (remaining.stream().anyMatch(p -> !p.powerplay() && !p.guardian())) {
            List<StationResult> nearby = results(search.apply(nearbyCriteria(shopper))).stream()
                    .filter(s -> usableNearby(s, shopper, reachable))
                    .toList();
            while (stops.size() < MAX_STOPS && !remaining.isEmpty()) {
                Optional<StationResult> best = nearby.stream()
                        .filter(s -> !covered(s, remaining, false).isEmpty())
                        .max(Comparator.comparingInt((StationResult s) -> covered(s, remaining, false).size())
                                .thenComparing(s -> -distance(s)));
                if (best.isEmpty()) break;
                addStop(stops, remaining, StopKind.NEARBY, best.get(), false);
            }
        }
        return new Plan(stops, remaining);
    }

    private static void addStop(List<Stop> stops, List<WantedPart> remaining, StopKind kind, StationResult station,
                                boolean sellsGuardian) {
        List<WantedPart> here = covered(station, remaining, sellsGuardian);
        if (here.isEmpty()) return;
        remaining.removeAll(here);
        stops.add(new Stop(kind, station.getSystemName(), station.getName(), station.getType(), distance(station), here));
    }

    /**
     * The parts {@code station} stocks. Powerplay parts count only at a stronghold carrier, and Guardian ones only
     * where {@code sellsGuardian} says they are sold, since Spansh never lists them.
     */
    static List<WantedPart> covered(StationResult station, List<WantedPart> wanted, boolean sellsGuardian) {
        Set<String> stocked = new HashSet<>();
        if (station.getModules() != null) {
            for (TradeStationSearchResultDto.StationResult.Module module : station.getModules()) {
                if (module.getEdSymbol() != null) stocked.add(module.getEdSymbol().toLowerCase(Locale.ROOT));
            }
        }
        boolean strongholdCarrier = STRONGHOLD_CARRIER.equalsIgnoreCase(station.getName());
        List<WantedPart> here = new ArrayList<>();
        // A symbol a build wants twice is stocked for both: an outfitting shelf does not run out.
        for (WantedPart part : wanted) {
            if (part.powerplay() && !strongholdCarrier) continue;
            if (part.guardian() ? sellsGuardian : stocked.contains(part.key())) here.add(part);
        }
        return here;
    }

    private static Optional<StationResult> strongholdCarrier(Shopper shopper,
                                                             Function<TradeStationSearchCriteria, TradeStationSearchResultDto> search) {
        TradeStationSearchCriteria.Filters filters = new TradeStationSearchCriteria.Filters();
        filters.setStationName(new TradeStationSearchCriteria.StationName(STRONGHOLD_CARRIER));
        // WHY no freshness window: a stronghold carrier's shelf is the same everywhere and rarely re-uploaded, and
        // listings months old were measured - the 7-day window would hide most of them.
        TradeStationSearchCriteria criteria = criteria(filters, shopper, STRONGHOLD_CANDIDATES);
        // Spansh's power filter matched nothing when tried, so the power is checked here.
        return results(search.apply(criteria)).stream()
                .filter(s -> shopper.pledgedPower().equalsIgnoreCase(s.getSystemControllingPower()))
                .filter(s -> hasPad(s, shopper))
                .filter(s -> shopper.withinReach(distance(s)))
                .min(Comparator.comparingDouble(BuildPartsShops::distance));
    }

    private static Optional<StationResult> jamesonMemorial(Shopper shopper,
                                                           Function<TradeStationSearchCriteria, TradeStationSearchResultDto> search) {
        TradeStationSearchCriteria.SystemName system = new TradeStationSearchCriteria.SystemName();
        system.setSystemName(JAMESON_SYSTEM);
        TradeStationSearchCriteria.Filters filters = new TradeStationSearchCriteria.Filters();
        filters.setSystemName(system);
        filters.setStationName(new TradeStationSearchCriteria.StationName(JAMESON_MEMORIAL));
        return results(search.apply(criteria(filters, shopper, 1))).stream()
                .filter(s -> JAMESON_MEMORIAL.equalsIgnoreCase(s.getName()))
                .filter(s -> shopper.withinReach(distance(s)))
                .findFirst();
    }

    static TradeStationSearchCriteria nearbyCriteria(Shopper shopper) {
        TradeStationSearchCriteria.StationType types = new TradeStationSearchCriteria.StationType();
        // Carriers left out for the reason OutfittingSearch gives: one may have jumped by the time we arrive.
        types.setTypes(TradeStationSearchCriteria.StationType.EVERY_STATIC_TRADE_TYPE);
        TradeStationSearchCriteria.Distance distance = new TradeStationSearchCriteria.Distance();
        distance.setMin(0);
        distance.setMax(NEARBY_RADIUS_LY);
        TradeStationSearchCriteria.UpdatedAt seen = new TradeStationSearchCriteria.UpdatedAt();
        seen.setComparison("<=>");
        seen.setValue(List.of(OutfittingSearch.FRESHNESS_WINDOW, "now"));

        TradeStationSearchCriteria.Filters filters = new TradeStationSearchCriteria.Filters();
        filters.setStationType(types);
        filters.setDistanceToStarSystem(distance);
        filters.setDistanceToArrival(new TradeStationSearchCriteria.RangeFilter(0, OutfittingSearch.MAX_ARRIVAL_LS));
        filters.setUpdatedAt(seen);
        if (shopper.largePad()) filters.setLargePads(new TradeStationSearchCriteria.RangeFilter(1, PADS_MANY));
        return criteria(filters, shopper, NEARBY_CANDIDATES);
    }

    private static TradeStationSearchCriteria criteria(TradeStationSearchCriteria.Filters filters, Shopper shopper,
                                                       int size) {
        TradeStationSearchCriteria criteria = new TradeStationSearchCriteria();
        criteria.setFilters(filters);
        criteria.setReferenceCoords(new TradeStationSearchCriteria.ReferenceCoords(shopper.x(), shopper.y(), shopper.z()));
        criteria.setSort(List.of(new TradeStationSearchCriteria.DistanceSort()));
        criteria.setSize(size);
        criteria.setPage(0);
        return criteria;
    }

    /**
     * A nearby station worth a stop: named, in another system the commander may enter, with a pad for the ship.
     * Another power's stronghold carrier is no shop for this commander, and their own is weighed like any other.
     */
    private static boolean usableNearby(StationResult station, Shopper shopper, Function<String, Boolean> reachable) {
        if (station.getName() == null || station.getSystemName() == null || station.getModules() == null) return false;
        if (distance(station) <= 0 || station.getSystemName().equalsIgnoreCase(shopper.currentSystem())) return false;
        if (!hasPad(station, shopper) || !reachable.apply(station.getSystemName())) return false;
        return !STRONGHOLD_CARRIER.equalsIgnoreCase(station.getName())
                || (shopper.pledgedPower() != null && shopper.pledgedPower().equalsIgnoreCase(station.getSystemControllingPower()));
    }

    private static boolean hasPad(StationResult station, Shopper shopper) {
        return !shopper.largePad() || (station.getLargePads() != null && station.getLargePads() > 0);
    }

    private static double distance(StationResult station) {
        return station.getDistance() == null ? 0 : station.getDistance();
    }

    private static List<StationResult> results(TradeStationSearchResultDto response) {
        if (response == null || response.getResults() == null) {
            log.debug("Build parts station search came back empty");
            return List.of();
        }
        return response.getResults().stream()
                .filter(s -> s.getName() != null && s.getSystemName() != null)
                .toList();
    }
}
