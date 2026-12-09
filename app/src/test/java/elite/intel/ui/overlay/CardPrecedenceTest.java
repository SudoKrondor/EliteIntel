package elite.intel.ui.overlay;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * One card fits, so what the commander sees is decided by which sources have something to say and in what
 * order they lose. The ladder, as specified:
 * <ol>
 *   <li>a mission,</li>
 *   <li>a trade route,</li>
 *   <li>a calculated destination — a route plotted to a material trader, broker or interstellar factors,</li>
 *   <li>otherwise the plotted route.</li>
 * </ol>
 * With mining as a corner case above the last two: a mining target on a ship with a refinery, while not in
 * supercruise.
 * <p>
 * These assert against the real registration order rather than a copy of it, so re-ordering
 * {@code NativeHudOverlay} without meaning to shows up here.
 */
class CardPrecedenceTest {

    @Test
    void aMissionOutranksEverythingBelowIt() {
        assertEquals("mission", winnerOf("mission", "trade-route", "ship-route", "mining"));
    }

    @Test
    void aTradeRouteOutranksTheStandingErrandAndThePlottedRoute() {
        assertEquals("trade-route", winnerOf("trade-route", "ship-route", "mining"));
    }

    @Test
    void withNothingElseThePlottedRouteIsTheCard() {
        assertEquals("ship-route", winnerOf("ship-route"));
    }

    @Test
    void miningOutranksBothOfTheDestinationCards() {
        assertEquals("mining", winnerOf("mining", "ship-route"));
    }

    /**
     * Both colonisation cards sit at STANDING, so they lose to nothing above them and beat the plotted
     * route - and between themselves the tie goes to the build, which says more than one leg of the
     * shopping for it. Ties are broken by registration order, so this pins that order too.
     */
    @Test
    void theConstructionSiteOutranksTheCommoditySearchItSentTheCommanderOn() {
        assertEquals("construction-site", winnerOf("construction-site", "commodity-search", "ship-route"));
    }

    @Test
    void aCommoditySearchOutranksThePlottedRouteItPlotted() {
        assertEquals("commodity-search", winnerOf("commodity-search", "ship-route"));
    }

    /**
     * The ship-build shopping list is an errand like the commodity search, and loses ties to it and to the
     * colonisation build for the same reason: registered after both.
     */
    @Test
    void theShoppingListOutranksThePlottedRouteToItsShopAndLosesToMissions() {
        assertEquals("build-parts", winnerOf("build-parts", "ship-route", "mining", "exobiology"));
        assertEquals("mission", winnerOf("mission", "build-parts"));
        assertEquals("commodity-search", winnerOf("commodity-search", "build-parts"));
    }

    /** The build's engineering plan is the same kind of errand, after the shopping list: parts are bought first. */
    @Test
    void theEngineeringPlanOutranksThePlottedRouteAndLosesToTheShoppingList() {
        assertEquals("build-engineering", winnerOf("build-engineering", "ship-route", "mining", "exobiology"));
        assertEquals("mission", winnerOf("mission", "build-engineering"));
        assertEquals("build-parts", winnerOf("build-parts", "build-engineering"));
    }

    @Test
    void aMissionStillOutranksBothColonisationCards() {
        assertEquals("mission", winnerOf("mission", "construction-site", "commodity-search"));
    }

    /**
     * A hunt is real work, but the commander volunteered for it. The one card it has to beat is the
     * plotted route, which during a hunt is usually the route back to the station to cash the vouchers
     * in - part of the hunt rather than a reason to stop showing it.
     */
    @Test
    void aBountyHuntOnlyOutranksThePlottedRoute() {
        assertEquals("bounty-hunt", winnerOf("bounty-hunt", "ship-route"));
        assertEquals("mission", winnerOf("mission", "bounty-hunt"));
        assertEquals("trade-route", winnerOf("trade-route", "bounty-hunt"));
        assertEquals("construction-site", winnerOf("construction-site", "bounty-hunt"));
        assertEquals("massacre-stack", winnerOf("massacre-stack", "bounty-hunt"));
    }

    /**
     * The same standing as the bounty hunt, for the same reason, and the two never both speak: a
     * ship is in a resource site or in a war zone, not both.
     */
    @Test
    void aConflictZoneFightOnlyOutranksThePlottedRoute() {
        assertEquals("conflict-zone", winnerOf("conflict-zone", "ship-route"));
        assertEquals("mission", winnerOf("mission", "conflict-zone"));
        assertEquals("trade-route", winnerOf("trade-route", "conflict-zone"));
        assertEquals("construction-site", winnerOf("construction-site", "conflict-zone"));
        assertEquals("massacre-stack", winnerOf("massacre-stack", "conflict-zone"));
    }

    /**
     * The explorer's card is volunteered, not accepted: a mission or a colonisation run keeps the card.
     */
    @Test
    void missionsAndColonisationOutrankTheDiscoveryCard() {
        assertEquals("mission", winnerOf("mission", "discovery"));
        assertEquals("massacre-stack", winnerOf("massacre-stack", "discovery"));
        assertEquals("construction-site", winnerOf("construction-site", "discovery"));
        assertEquals("commodity-search", winnerOf("commodity-search", "discovery"));
    }

    /**
     * Equal rank, so registration decides: in supercruise the survey of the whole system is the card. At a
     * body with sampling to do the discovery source falls silent by itself and exobiology has the card.
     */
    @Test
    void theDiscoveryCardOutranksExobiologyAndThePlottedRoute() {
        assertEquals("discovery", winnerOf("discovery", "exobiology", "ship-route"));
        assertEquals("exobiology", winnerOf("exobiology", "ship-route"));
    }

    @Test
    void aQuietHudShowsNothing() {
        assertTrue(HudFeed.highestPriority(List.of()).isEmpty());
    }

    /**
     * Runs the real source list with only {@code speaking} having anything to say, and returns the id of the
     * card that wins. Sources not named stay silent, which is how a real quiet source behaves.
     */
    private static String winnerOf(String... speaking) {
        List<String> talkative = List.of(speaking);
        List<HudObjectiveSource> sources = new ArrayList<>();
        for (HudObjectiveSource real : HudFeed.defaultSources()) {
            String id = idOf(real);
            sources.add(talkative.contains(id)
                    ? () -> Optional.of(new HudObjective(id, id, null, List.of(), priorityOf(id)))
                    : Optional::empty);
        }
        return HudFeed.highestPriority(sources).orElseThrow().id();
    }

    /**
     * The card id each source produces. A silent source cannot be asked, so the mapping is stated here; the
     * *order* still comes from the overlay itself, which is the part that decides ties.
     */
    private static String idOf(HudObjectiveSource source) {
        return switch (source.getClass().getSimpleName()) {
            case "MassacreObjectiveSource" -> "massacre-stack";
            case "MissionObjectiveSource" -> "mission";
            case "TradeRouteObjectiveSource" -> "trade-route";
            case "MonetizedRouteObjectiveSource" -> "monetized-route";
            case "MiningObjectiveSource" -> "mining";
            case "ConstructionSiteObjectiveSource" -> "construction-site";
            case "CommoditySearchObjectiveSource" -> "commodity-search";
            case "BuildPartsCard" -> "build-parts";
            case "BuildEngineeringCard" -> "build-engineering";
            case "DiscoveryObjectiveSource" -> "discovery";
            case "ExobiologyObjectiveSource" -> "exobiology";
            case "BountyHuntObjectiveSource" -> "bounty-hunt";
            case "ConflictZoneObjectiveSource" -> "conflict-zone";
            case "ShipRouteObjectiveSource" -> "ship-route";
            default -> throw new AssertionError(
                    "unmapped overlay source " + source.getClass().getSimpleName()
                            + " - add it to the ladder this test pins");
        };
    }

    /**
     * The priority each source declares, mirrored here so the ladder is asserted end to end.
     */
    private static int priorityOf(String id) {
        return switch (id) {
            case "massacre-stack" -> HudObjective.PRIORITY_SPECIALISED;
            case "mission", "trade-route", "monetized-route", "construction-site", "commodity-search", "build-parts",
                 "build-engineering" ->
                    HudObjective.PRIORITY_STANDING;
            default -> HudObjective.PRIORITY_AMBIENT;
        };
    }
}
