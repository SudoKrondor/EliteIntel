package elite.intel.ai.brain.actions.handlers.commands.builtin;

import elite.intel.gameapi.search.spansh.station.outfitting.BuildPartsShops;
import elite.intel.i18n.Language;
import elite.intel.integration.FrameShiftLink;
import elite.intel.integration.FrameShiftLink.BuildPart;
import elite.intel.integration.FrameShiftLink.BuildParts;
import elite.intel.integration.FrameShiftLink.PartKind;
import elite.intel.integration.FrameShiftLink.ShipBuild;
import elite.intel.integration.FrameShiftLinkAccess;
import elite.intel.session.SystemSession;
import elite.intel.ui.overlay.BuildPartsCard;
import elite.intel.ui.overlay.ShipBuildsCard;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** The FrameShift ship-build commands: when they are offered, and what the commander hears. */
class FrameShiftShipBuildsTest {

    private static final String REGISTER_BUILDS = """
            {"version":1,"type":"integration.register","client":"frameshift-command",
             "pages":[{"id":"ships-builds","label":"Ships & Builds"}],
             "tools":[{"name":"frameshift_list_builds"},{"name":"frameshift_build_parts"}]}""";

    private final FrameShiftLink link = FrameShiftLinkAccess.newLink();

    private static final BuildPart FSD = new BuildPart("Int_Hyperdrive_Size5_Class5", "frame shift drive", 5, "A",
            null, 5_103_953, PartKind.STANDARD);
    private static final BuildPart LASER = new BuildPart("Hpt_BeamLaser_Fixed_Small_Heat", "beam laser", 1, "E",
            "F", 56_000, PartKind.POWERPLAY);
    private static final BuildPart GUARDIAN = new BuildPart("Int_GuardianPowerplant_Size6", "Guardian power plant",
            6, "A", null, 1_000_000, PartKind.GUARDIAN);

    @BeforeEach
    void english() {
        SystemSession.getInstance().setLanguage(Language.EN);
    }

    @Test
    void theListIsOfferedOnlyWhileFrameShiftDeclaresItsBuilds() {
        ShowFrameShiftShipBuildsCommand show = new ShowFrameShiftShipBuildsCommand(link,
                ShipBuildsCard.getInstance(), () -> true, () -> 7);
        assertFalse(show.isVisibleForLLM(null));
        link.onMessage(text -> { }, REGISTER_BUILDS);
        assertTrue(show.isVisibleForLLM(null));
    }

    @Test
    void offlineIsSaidRatherThanAnEmptyList() {
        ShowFrameShiftShipBuildsCommand show = new ShowFrameShiftShipBuildsCommand(link,
                ShipBuildsCard.getInstance(), () -> true, () -> 7);
        assertEquals("FrameShift is not connected.", show.execute(null, ""));
    }

    @Test
    void buildsFromTheShipBeingFlownComeFirst() {
        List<ShipBuild> builds = List.of(new ShipBuild("a", "Old", "anaconda", 3),
                new ShipBuild("b", "Empty hull", "anaconda", null), new ShipBuild("c", "This one", "anaconda", 7));

        assertEquals(List.of("c", "a", "b"),
                ShowFrameShiftShipBuildsCommand.thisShipFirst(builds, 7).stream().map(ShipBuild::id).toList());
        assertEquals(List.of("a", "b", "c"),
                ShowFrameShiftShipBuildsCommand.thisShipFirst(builds, null).stream().map(ShipBuild::id).toList());
    }

    @Test
    void thePlanIsSpokenWithTheFirstStopAndWhatIsSoldUnderConditions() {
        BuildParts parts = new BuildParts("b", "Core mining", "anaconda", false, List.of(FSD, LASER, GUARDIAN),
                List.of(new FrameShiftLink.StoredPart("Int_Refinery_Size4_Class5", "Refinery", "Borann")), 2);
        BuildPartsShops.Plan plan = new BuildPartsShops.Plan(List.of(
                new BuildPartsShops.Stop(BuildPartsShops.StopKind.STRONGHOLD_CARRIER, "Sirius", "Stronghold Carrier",
                        "Planetary Outpost", 9, List.of(wanted(FSD), wanted(LASER), wanted(GUARDIAN)))), List.of());

        String spoken = FrameShiftBuildShopping.spoken(parts, plan, true, 1_000_000);

        assertTrue(spoken.startsWith("Parts to buy for Core mining: 3, "), spoken);
        assertTrue(spoken.contains("Your balance is "), spoken);
        assertTrue(spoken.contains("The stronghold carrier in Sirius stocks 3 of them."), spoken);
        assertTrue(spoken.contains("Guardian Technology Broker"), spoken);
        assertTrue(spoken.contains("Powerplay rank"), spoken);
        assertTrue(spoken.contains("Already in storage: 1."), spoken);
        assertTrue(spoken.contains("only engineering: 2."), spoken);
        assertTrue(spoken.contains("Buy the ship at a shipyard first."), spoken);
    }

    @Test
    void anUnpledgedCommanderHearsWhereOnlyPowerplayModulesAreSold() {
        BuildParts parts = new BuildParts("b", "Laser", "anaconda", true, List.of(LASER), List.of(), 0);
        BuildPartsShops.Plan plan = new BuildPartsShops.Plan(List.of(), List.of(wanted(LASER)));

        String spoken = FrameShiftBuildShopping.spoken(parts, plan, false, 0);

        assertTrue(spoken.contains("No shop nearby stocks them."), spoken);
        assertTrue(spoken.contains("sold only to pledged commanders"), spoken);
        assertFalse(spoken.contains("Your balance"), "an unknown balance is not read out as zero");
    }

    @Test
    void theShoppingListNamesEachPartWithItsDesignation() {
        BuildParts parts = new BuildParts("b", "Core mining", "anaconda", true, List.of(FSD, LASER), List.of(), 0);
        BuildPartsShops.Plan plan = new BuildPartsShops.Plan(List.of(
                new BuildPartsShops.Stop(BuildPartsShops.StopKind.NEARBY, "Wolf 359", "Big Shop", "Coriolis Starport", 8,
                        List.of(wanted(FSD)))), List.of(wanted(LASER)));

        BuildPartsCard.ShoppingList list = FrameShiftBuildShopping.shoppingList(parts, plan);

        assertEquals("Frame shift drive 5A", list.stops().getFirst().items().getFirst().label());
        assertEquals("Beam laser 1E F", list.elsewhere().getFirst().label());
    }

    @Test
    void refusalsTheCommanderCanFixGetTheirOwnLine() {
        assertEquals("FrameShift has no recorded loadout for this ship yet.", FrameShiftBuildShopping.refused("loadout_unknown"));
        assertEquals("FrameShift is showing simulated data.", FrameShiftBuildShopping.refused("simulated"));
        assertEquals("FrameShift could not read its ship builds.", FrameShiftBuildShopping.refused("anything_else"));
        assertEquals("FrameShift could not read its ship builds.", FrameShiftBuildShopping.refused(null));
    }

    private static BuildPartsShops.WantedPart wanted(BuildPart part) {
        return new BuildPartsShops.WantedPart(part.symbol(), part.kind() == PartKind.GUARDIAN, part.kind() == PartKind.POWERPLAY);
    }
}
