package elite.intel.gameapi.search.spansh.station.outfitting;

import elite.intel.gameapi.search.spansh.station.marketstation.TradeStationSearchCriteria;
import elite.intel.gameapi.search.spansh.station.marketstation.TradeStationSearchResultDto;
import elite.intel.gameapi.search.spansh.station.outfitting.BuildPartsShops.Plan;
import elite.intel.gameapi.search.spansh.station.outfitting.BuildPartsShops.Shopper;
import elite.intel.gameapi.search.spansh.station.outfitting.BuildPartsShops.StopKind;
import elite.intel.gameapi.search.spansh.station.outfitting.BuildPartsShops.WantedPart;
import elite.intel.util.json.GsonFactory;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

class BuildPartsShopsTest {

    private static final WantedPart FSD = new WantedPart("Int_Hyperdrive_Size5_Class5", false, false);
    private static final WantedPart SCOOP = new WantedPart("Int_FuelScoop_Size6_Class5", false, false);
    private static final WantedPart REFINERY = new WantedPart("Int_Refinery_Size4_Class5", false, false);
    private static final WantedPart GUARDIAN = new WantedPart("Int_GuardianPowerplant_Size6", true, false);
    private static final WantedPart PRISMATIC = new WantedPart("Int_ShieldGenerator_Size6_Class5_Strong", false, true);

    /** A Spansh station row; symbols are listed in any letter case, as Spansh does. */
    private static String station(String name, String system, double distance, String power, int largePads,
                                  String... symbols) {
        String modules = java.util.Arrays.stream(symbols)
                .map(s -> "{\"ed_symbol\":\"" + s.toLowerCase() + "\",\"name\":\"x\",\"class\":1,\"rating\":\"A\"}")
                .collect(Collectors.joining(","));
        return """
                {"name":"%s","system_name":"%s","distance":%s,"type":"Coriolis Starport","large_pads":%d,
                 "system_controlling_power":%s,"modules":[%s]}"""
                .formatted(name, system, distance, largePads, power == null ? "null" : "\"" + power + "\"", modules);
    }

    private static TradeStationSearchResultDto page(String... stations) {
        return GsonFactory.getGson().fromJson("{\"results\":[" + String.join(",", stations) + "]}",
                TradeStationSearchResultDto.class);
    }

    /** Answers each search by what it asks for: the stronghold carriers, Jameson Memorial, or the nearby stations. */
    private static final class FakeSpansh implements Function<TradeStationSearchCriteria, TradeStationSearchResultDto> {
        TradeStationSearchResultDto strongholds = page();
        TradeStationSearchResultDto jameson = page();
        TradeStationSearchResultDto nearby = page();
        final List<String> asked = new ArrayList<>();

        @Override
        public TradeStationSearchResultDto apply(TradeStationSearchCriteria criteria) {
            String json = criteria.toJson();
            if (json.contains(BuildPartsShops.STRONGHOLD_CARRIER)) {
                asked.add("strongholds");
                return strongholds;
            }
            if (json.contains(BuildPartsShops.JAMESON_MEMORIAL)) {
                asked.add("jameson");
                return jameson;
            }
            asked.add("nearby");
            return nearby;
        }
    }

    private static Shopper shopper(String pledged, boolean elite) {
        return new Shopper(0, 0, 0, "Sol", true, 30, pledged, elite);
    }

    private static Plan plan(FakeSpansh spansh, Shopper shopper, WantedPart... parts) {
        return BuildPartsShops.plan(List.of(parts), shopper, spansh, system -> true);
    }

    private static Set<String> symbols(List<WantedPart> parts) {
        return parts.stream().map(WantedPart::symbol).collect(Collectors.toSet());
    }

    @Test
    void aPledgedCommanderShopsFirstAtTheirOwnPowersStrongholdCarrier() {
        FakeSpansh spansh = new FakeSpansh();
        spansh.strongholds = page(
                station("Stronghold Carrier", "Alpha Centauri", 4, "Aisling Duval", 2, FSD.symbol(), SCOOP.symbol()),
                station("Stronghold Carrier", "Sirius", 9, "Li Yong-Rui", 2, FSD.symbol(), SCOOP.symbol(), REFINERY.symbol()));
        spansh.nearby = page(station("Abraham Lincoln", "Sol", 0, null, 2, REFINERY.symbol()),
                station("Daedalus Hub", "Sirius", 9, null, 2, REFINERY.symbol()));

        Plan plan = plan(spansh, shopper("Li Yong-Rui", false), FSD, SCOOP, REFINERY, PRISMATIC);

        assertEquals(StopKind.STRONGHOLD_CARRIER, plan.stops().getFirst().kind());
        assertEquals("Sirius", plan.stops().getFirst().starSystem());
        assertEquals(Set.of(FSD.symbol(), SCOOP.symbol(), REFINERY.symbol()), symbols(plan.stops().getFirst().parts()));
        assertEquals(List.of(PRISMATIC), plan.notFound(), "Powerplay modules are sold only where Spansh lists them at a stronghold carrier");
    }

    @Test
    void aDiscountStopBeyondSixJumpsIsPassedOver() {
        FakeSpansh spansh = new FakeSpansh();
        spansh.strongholds = page(station("Stronghold Carrier", "Far", 181, "Li Yong-Rui", 2, FSD.symbol()));
        spansh.jameson = page(station("Jameson Memorial", "Shinrarta Dezhra", 200, null, 2, FSD.symbol()));
        spansh.nearby = page(station("Daedalus Hub", "Sirius", 9, null, 2, FSD.symbol()));

        Plan plan = plan(spansh, shopper("Li Yong-Rui", true), FSD);

        assertEquals(List.of(StopKind.NEARBY), plan.stops().stream().map(BuildPartsShops.Stop::kind).toList());
    }

    @Test
    void anEliteCommanderShopsAtJamesonMemorialWhereGuardianModulesAreSoldOnceUnlocked() {
        FakeSpansh spansh = new FakeSpansh();
        spansh.jameson = page(station("Jameson Memorial", "Shinrarta Dezhra", 120, null, 2, FSD.symbol()));
        spansh.nearby = page(station("Daedalus Hub", "Sirius", 9, null, 2, SCOOP.symbol()));

        Plan plan = plan(spansh, shopper(null, true), FSD, GUARDIAN, SCOOP);

        assertEquals(StopKind.JAMESON_MEMORIAL, plan.stops().getFirst().kind());
        assertEquals(Set.of(FSD.symbol(), GUARDIAN.symbol()), symbols(plan.stops().getFirst().parts()));
        assertEquals(Set.of(SCOOP.symbol()), symbols(plan.stops().get(1).parts()));
        assertTrue(plan.notFound().isEmpty());
        assertFalse(spansh.asked.contains("strongholds"), "an unpledged commander is not sent to a stronghold carrier");
    }

    @Test
    void nearbyStopsAreChosenForTheMostPartsThenTheNearest() {
        FakeSpansh spansh = new FakeSpansh();
        spansh.nearby = page(
                station("Here Port", "Sol", 0, null, 2, FSD.symbol(), SCOOP.symbol(), REFINERY.symbol()),
                station("Near One", "Barnard's Star", 6, null, 2, FSD.symbol()),
                station("Big Shop", "Wolf 359", 8, null, 2, FSD.symbol(), SCOOP.symbol()),
                station("Same Size", "Ross 128", 11, null, 2, FSD.symbol(), SCOOP.symbol()),
                station("Outpost", "Luyten", 3, null, 0, REFINERY.symbol()),
                station("Refinery Port", "Lalande", 12, null, 2, REFINERY.symbol()),
                station("Stronghold Carrier", "Other Power", 5, "Yuri Grom", 2, REFINERY.symbol()));

        Plan plan = plan(spansh, shopper(null, false), FSD, SCOOP, REFINERY, GUARDIAN);

        assertEquals(List.of("Big Shop", "Refinery Port"),
                plan.stops().stream().map(BuildPartsShops.Stop::stationName).toList(),
                "the current system, a station with no large pad and another power's carrier are no stops");
        assertEquals(List.of(GUARDIAN), plan.notFound(), "Spansh never lists Guardian modules");
    }

    @Test
    void theNearbyShopsAreNotAskedForWhatOnlyCarriersSell() {
        FakeSpansh spansh = new FakeSpansh();

        Plan plan = plan(spansh, shopper(null, false), GUARDIAN, PRISMATIC);

        assertTrue(plan.stops().isEmpty());
        assertEquals(List.of(GUARDIAN, PRISMATIC), plan.notFound());
        assertTrue(spansh.asked.isEmpty());
    }

    @Test
    void anUnknownJumpRangeRulesOutEveryDiscountStop() {
        FakeSpansh spansh = new FakeSpansh();
        spansh.jameson = page(station("Jameson Memorial", "Shinrarta Dezhra", 10, null, 2, FSD.symbol()));

        Plan plan = BuildPartsShops.plan(List.of(FSD), new Shopper(0, 0, 0, "Sol", false, 0, null, true),
                spansh, system -> true);

        assertTrue(plan.stops().isEmpty());
    }

    @Test
    void theNearbySearchAsksForStaticStationsWithALargePadAndNoCarriers() {
        String json = BuildPartsShops.nearbyCriteria(shopper(null, false)).toJson();

        assertTrue(json.contains("\"large_pads\""));
        assertTrue(json.contains("\"updated_at\""));
        assertFalse(json.contains("Drake-Class Carrier"));
        assertEquals(BuildPartsShops.NEARBY_CANDIDATES,
                com.google.gson.JsonParser.parseString(json).getAsJsonObject().get("size").getAsInt());
    }
}
