package elite.intel.gameapi.search.spansh.station.marketstation;

import com.google.gson.annotations.SerializedName;
import elite.intel.gameapi.gamestate.dtos.BaseJsonDto;
import elite.intel.util.json.ToJsonConvertible;

import java.util.Collections;
import java.util.List;
import java.util.stream.Stream;

public class TradeStationSearchCriteria extends BaseJsonDto implements ToJsonConvertible {

    /**
     * Spansh's exact name for the commodity-market service, as served by
     * {@code /api/stations/field_values/services}. There is no boolean "has a market" on the stations
     * endpoint - the market requirement is expressed as a service filter.
     */
    public static final String MARKET_SERVICE = "Market";

    @SerializedName("filters")
    private Filters filters = new Filters();

    @SerializedName("reference_coords")
    private ReferenceCoords referenceCoords;

    /**
     * The system distances are measured from, by name, as the alternative to {@link #referenceCoords}.
     * Only one of the two is ever sent: coordinates when we know where the ship is in the galaxy, a name
     * when all we have is the star we are parked at. Spansh answers a request carrying neither with
     * distances measured from Sol, which is nobody's idea of "nearest".
     */
    @SerializedName("reference_system")
    private String referenceSystem;


    @SerializedName("sort")
    private List<Object> sort = Collections.emptyList();

    @SerializedName("size")
    private int size = 10;

    @SerializedName("page")
    private int page = 0;

    @SerializedName("distance")
    private Distance distance;


    // === Setters for builder-style usage ===


    public Distance getDistance() {
        return distance;
    }

    public void setDistance(Distance distance) {
        this.distance = distance;
    }

    public void setReferenceCoords(ReferenceCoords referenceCoords) {
        this.referenceCoords = referenceCoords;
    }

    public void setReferenceSystem(String referenceSystem) {
        this.referenceSystem = referenceSystem;
    }

    public void setFilters(Filters filters) {
        this.filters = filters;
    }

    public void setSort(List<Object> sort) {
        this.sort = sort != null ? sort : Collections.emptyList();
    }

    public void setSize(int size) {
        this.size = size;
    }

    public void setPage(int page) {
        this.page = page;
    }

    // === Nested classes ===
    /**
     * The systems a station must be in: {@code {"system_name": {"value": ["Sol", "Achenar"]}}}.
     * <p>
     * WHY always a list, even for one system: Spansh matches a list exactly, name by name, but matches a single
     * string on its words - {@code "Alpha Centauri"} returned stations in 41 systems (V857 Centauri, Alpha
     * Fornacis, ...), measured live 2026-12-01. A name that does not exist matches nothing without an error.
     */
    public static class SystemName {
        @SerializedName("value")
        private List<String> systemNames;

        public List<String> getSystemNames() {
            return systemNames;
        }

        public void setSystemName(String systemName) {
            this.systemNames = List.of(systemName);
        }

        public void setSystemNames(List<String> systemNames) {
            this.systemNames = List.copyOf(systemNames);
        }
    }

    /**
     * A station's exact name, as Spansh files it: {@code {"name": {"value": "Stronghold Carrier"}}}. Every Powerplay
     * stronghold carrier goes by that one name, which is how they are found at all - Spansh files their type wrongly.
     */
    public static class StationName {
        @SerializedName("value")
        private final String name;

        public StationName(String name) {
            this.name = name;
        }
    }

    /**
     * Station types, in Spansh's own vocabulary from {@code /api/stations/field_values/type}. The names are
     * matched exactly and case-sensitively: a value Spansh does not know simply matches no station, so a
     * misspelling here silently narrows the search instead of failing it.
     */
    public static class StationType {

        /**
         * Orbital types that can hold a commodity market. Construction depots are left out - they are
         * colonisation build sites, not trade stops.
         */
        public static final List<String> ORBITAL_TRADE_TYPES = List.of(
                "Asteroid base", "Coriolis Starport", "Dodec Starport", "Mega ship",
                "Ocellus Starport", "Orbis Starport", "Outpost"
        );

        /**
         * Surface types, offered only when the trade profile allows planetary ports. Odyssey settlements
         * are left out: they are numerous enough to crowd out real ports, and the ones that trade at all
         * deal in on-foot goods rather than the ship cargo a trade route moves.
         */
        public static final List<String> PLANETARY_TRADE_TYPES = List.of(
                "Planetary Outpost", "Planetary Port"
        );

        /**
         * Odyssey surface settlements, which are dockable and do carry a ship commodity market
         * ({@code Dock}, {@code Autodock}, {@code Market}, and pads, in Spansh's own service list).
         * <p>
         * Kept out of {@link #PLANETARY_TRADE_TYPES} - and so out of a trade route - because there are
         * 312,000 of them against 80,000 ports, and most of what they trade is on-foot goods rather than
         * the ship cargo a route moves. They belong in a commodity search all the same: measured live,
         * "Micro-weave Cooling Hoses" is stocked by 2,661 settlements and by no starport at all.
         */
        public static final List<String> SETTLEMENT_TRADE_TYPES = List.of("Settlement");

        /**
         * Player-owned, so offered only when the trade profile allows fleet carriers.
         * <p>
         * Deliberately NOT part of {@link #EVERY_STATIC_TRADE_TYPE}: a carrier jumps, and its owner may
         * move it 500 ly the hour after Spansh last saw it, so it is no answer at all to "where can I buy
         * this" - the commander flies to the system and finds empty space. A trade route is different only
         * in that the commander opted into carriers there, knowing they wander.
         */
        public static final List<String> CARRIER_TRADE_TYPES = List.of("Drake-Class Carrier");

        /**
         * Every type that can hold a ship commodity market and STAYS WHERE IT IS - fleet carriers excepted,
         * see {@link #CARRIER_TRADE_TYPES}.
         * <p>
         * For the search that answers "where does this good exist", which is a different question from
         * "where would I run a trade route". The profile's surface rules shape a route the commander will
         * fly repeatedly; a commander who asks where to buy 72 units of mission cargo has not asked about
         * any of that, and would never guess that a trade route setting is why the answer came back empty.
         * Measured live, 140 of the 440 goods in our commodities table are on sale at no starport anywhere
         * in the galaxy, so narrowing that search by profile makes them unobtainable.
         */
        public static final List<String> EVERY_STATIC_TRADE_TYPE = Stream.of(
                        ORBITAL_TRADE_TYPES, PLANETARY_TRADE_TYPES, SETTLEMENT_TRADE_TYPES)
                .flatMap(List::stream).toList();

        @SerializedName("value")
        List<String> types = ORBITAL_TRADE_TYPES;

        public void setTypes(List<String> types) {
            this.types = types;
        }
    }

    /**
     * Sorts the page nearest-first. Spansh returns results in index order when {@code sort} is empty, which
     * is not distance order, so without this "the nearest station" is whichever row happened to come back
     * first - hundreds of light years out while a neighbour sits on the same page.
     * <p>
     * WHY no direction setter: descending is never what a "nearest station" search wants.
     */
    public static class DistanceSort {

        @SerializedName("distance")
        private final Ascending distance = new Ascending();

        private static class Ascending {
            @SerializedName("direction")
            private final String direction = "asc";
        }
    }

    /**
     * A required station service, as {@code {"name": ["Market"]}}.
     */
    public static class Service {

        @SerializedName("name")
        private final List<String> name;

        public Service(List<String> name) {
            this.name = name;
        }
    }

    public static class Distance {
        @SerializedName("min")
        private String min; // sure it makes sense to use int, but API wants this as String...
        @SerializedName("max")
        private String max; // sure it makes sense to use int, but API wants this as String...

        public void setMin(int min) {
            //API wants this as String...
            this.min = String.valueOf(min);
        }

        public void setMax(int max) {
            //API wants this as String...
            this.max = String.valueOf(max);
        }
    }

    public static class Filters {

        @SerializedName("updated_at")
        private UpdatedAt updatedAt;

        /**
         * When the station's MARKET was last uploaded - not {@link #updatedAt}, which moves whenever anything
         * about the station record does. Measured live, {@code updated_at} within a week let through a market
         * last priced 13 days earlier.
         */
        @SerializedName("market_updated_at")
        private UpdatedAt marketUpdatedAt;

        @SerializedName("distance_to_arrival")
        private RangeFilter distanceToArrival;

        @SerializedName("system_name")
        private SystemName systemName;

        @SerializedName("name")
        private StationName stationName;

        @SerializedName("distance")
        private Distance distance;

        @SerializedName("type")
        private StationType stationType;

        @SerializedName("services")
        private List<Service> services;

        @SerializedName("small_pads")
        private RangeFilter smallPads;

        @SerializedName("medium_pads")
        private RangeFilter mediumPads;

        @SerializedName("large_pads")
        private RangeFilter largePads;

        @SerializedName("marketplace")
        private List<Marketplace> marketplace;

        @SerializedName("modules")
        private List<OutfittingModule> modules;

        @SerializedName("ships")
        private Ships ships;

        /**
         * When the station's SHIPYARD was last uploaded, for the reason {@link #marketUpdatedAt} gives.
         */
        @SerializedName("shipyard_updated_at")
        private UpdatedAt shipyardUpdatedAt;


        public UpdatedAt getUpdatedAt() {
            return updatedAt;
        }

        public void setUpdatedAt(UpdatedAt updatedAt) {
            this.updatedAt = updatedAt;
        }

        public void setMarketUpdatedAt(UpdatedAt marketUpdatedAt) {
            this.marketUpdatedAt = marketUpdatedAt;
        }

        public SystemName getSystemName() {
            return systemName;
        }

        public void setSystemName(SystemName systemName) {
            this.systemName = systemName;
        }

        public void setStationName(StationName stationName) {
            this.stationName = stationName;
        }

        public void setStationType(StationType stationType) {
            this.stationType = stationType;
        }

        /**
         * Services the station must offer; see {@link #MARKET_SERVICE}.
         */
        public void setServices(List<Service> services) {
            this.services = services;
        }

        // Setters
        public void setDistanceToArrival(RangeFilter distanceToArrival) {
            this.distanceToArrival = distanceToArrival;
        }

        public void setSmallPads(RangeFilter smallPads) {
            this.smallPads = smallPads;
        }

        public void setMediumPads(RangeFilter mediumPads) {
            this.mediumPads = mediumPads;
        }

        public void setLargePads(RangeFilter largePads) {
            this.largePads = largePads;
        }

        /**
         * Goods the station's market must actually carry; see {@link Marketplace}.
         */
        public void setMarketplace(List<Marketplace> marketplace) {
            this.marketplace = marketplace;
        }

        public void setDistanceToStarSystem(Distance distanceToStarSystem) {
            this.distance = distanceToStarSystem;
        }

        /**
         * Modules the station's outfitting must stock; see {@link OutfittingModule}.
         */
        public void setModules(List<OutfittingModule> modules) {
            this.modules = modules;
        }

        /**
         * Hulls the station's shipyard must sell; see {@link Ships}.
         */
        public void setShips(Ships ships) {
            this.ships = ships;
        }

        public void setShipyardUpdatedAt(UpdatedAt shipyardUpdatedAt) {
            this.shipyardUpdatedAt = shipyardUpdatedAt;
        }
    }

    /**
     * Hulls the station's shipyard must sell, as {@code {"value": ["Cobra MkIII"]}}: any one of them admits the
     * station. Names are Spansh's English ones, matched exactly - measured live, a name it does not know matches
     * no station at all rather than failing the search.
     */
    public static class Ships {

        @SerializedName("value")
        private final List<String> value;

        public Ships(List<String> names) {
            this.value = List.copyOf(names);
        }
    }

    /**
     * A module the station's outfitting must stock, as one nested question about a SINGLE listing: "a Fuel
     * Scoop, of size 6, rated B" is one {@code OutfittingModule}, not three filters, so the size and the
     * rating are read against the same module and not anywhere in the shop.
     * <p>
     * Spansh's names for the two halves of a module's designation are the other way round from the
     * commander's: what a pilot calls the SIZE (1 to 8, the slot it fits) Spansh calls {@code class}, and
     * what a pilot calls the CLASS (A to E, A being best) Spansh calls {@code rating}. Every value is sent
     * inside a {@code {"value": [...]}} wrapper, which is the shape the site's own search form posts.
     */
    public static class OutfittingModule {

        @SerializedName("name")
        private final Values<String> name;

        @SerializedName("class")
        private Values<Integer> size;

        @SerializedName("rating")
        private Values<String> rating;

        /**
         * @param names the module's name in Spansh's vocabulary, in every spelling it might be filed under;
         *              matched exactly, so a name Spansh does not know matches no station
         */
        public OutfittingModule(List<String> names) {
            this.name = new Values<>(names);
        }

        /**
         * The slot size, 1 to 8. Null leaves it unconstrained.
         */
        public void setSize(Integer size) {
            this.size = size == null ? null : new Values<>(List.of(size));
        }

        /**
         * The quality letter, A to E. Null leaves it unconstrained.
         */
        public void setRating(String rating) {
            this.rating = rating == null ? null : new Values<>(List.of(rating));
        }

        private static class Values<T> {

            @SerializedName("value")
            private final List<T> value;

            private Values(List<T> value) {
                this.value = value;
            }
        }
    }


    /**
     * A commodity the station's market must carry, and the terms it must carry it on.
     * <p>
     * The whole filter is one nested question about a SINGLE market entry, so supply and price are read
     * against the same commodity rather than anywhere in the market: "has Gold, with at least a hold's
     * worth in stock, at a price above zero" is one {@code Marketplace}, not three filters.
     * <p>
     * WHY the range fields are {@link RangeFilter}s and never a bare minimum: the endpoint accepts
     * {@code {"comparison": ">=", "value": [500]}} without complaint and then matches NOTHING - measured
     * against the live search, where the same query as a {@code <=>} range returned 550 stations. Every
     * bound here is a range with both ends.
     * <p>
     * WHY there is no market filter without one of these: asked for a commodity alone, Spansh returns
     * every station whose market lists it, stock or no stock - and a market listing Gold at supply 0 is
     * a station the commander would fly to and buy nothing at.
     */
    public static class Marketplace {

        /**
         * Commodity names in Spansh's own vocabulary, from {@code /api/stations/field_values/marketplace}.
         * Matched exactly: a name Spansh does not know matches no station rather than failing the search.
         */
        @SerializedName("commodity")
        private final List<String> commodity;

        @SerializedName("supply")
        private RangeFilter supply;

        @SerializedName("demand")
        private RangeFilter demand;

        @SerializedName("buy_price")
        private RangeFilter buyPrice;

        @SerializedName("sell_price")
        private RangeFilter sellPrice;

        public Marketplace(List<String> commodity) {
            this.commodity = commodity;
        }

        /**
         * Units the station must have in stock - what the commander buys.
         */
        public void setSupply(RangeFilter supply) {
            this.supply = supply;
        }

        /**
         * Units the station must be asking for - what the commander sells into.
         */
        public void setDemand(RangeFilter demand) {
            this.demand = demand;
        }

        /**
         * What the commander PAYS. Spansh names its prices from the COMMANDER's side of the counter, the
         * same way the game's own {@code Market.json} does and to the same credit - so {@code buy_price} is
         * the price to buy AT, not the price the station bought at. On an entry trading both ways it is
         * always the higher of the two. See {@link elite.intel.gameapi.search.spansh.commodity.TradeSide}.
         */
        public void setBuyPrice(RangeFilter buyPrice) {
            this.buyPrice = buyPrice;
        }

        /**
         * What the commander RECEIVES; see {@link #setBuyPrice}.
         */
        public void setSellPrice(RangeFilter sellPrice) {
            this.sellPrice = sellPrice;
        }
    }

    public static class UpdatedAt {
        @SerializedName("comparison")
        private String comparison;           // e.g. "<=>"

        @SerializedName("value")
        private List<String> value;          // ISO-8601 strings

        public void setComparison(String comparison) { this.comparison = comparison; }
        public void setValue(List<String> value) { this.value = value; }
    }


    public static class ReferenceCoords {

        @SerializedName("x")
        private double x;

        @SerializedName("y")
        private double y;

        @SerializedName("z")
        private double z;

        public ReferenceCoords() {
        }

        public ReferenceCoords(double x, double y, double z) {
            this.x = x;
            this.y = y;
            this.z = z;
        }

        // Setters
        public void setX(double x) {
            this.x = x;
        }

        public void setY(double y) {
            this.y = y;
        }

        public void setZ(double z) {
            this.z = z;
        }
    }

    public static class RangeFilter {

        @SerializedName("comparison")
        private String comparison = "<=>";  // Spansh uses "<=>" for range

        @SerializedName("value")
        private int[] value = new int[2];

        public RangeFilter() {
        }

        public RangeFilter(int min, int max) {
            this.value[0] = min;
            this.value[1] = max;
        }

        public void setValue(int[] value) {
            this.value = value != null ? value : new int[]{0, 0};
        }

        public void setComparison(String comparison) {
            this.comparison = comparison;
        }
    }
}