package elite.intel.ai.brain.actions.handlers.commands.builtin;

import elite.intel.i18n.Language;
import elite.intel.integration.FrameShiftLink;
import elite.intel.integration.FrameShiftLink.BuildEngineering;
import elite.intel.integration.FrameShiftLink.Engineer;
import elite.intel.integration.FrameShiftLink.EngineerAccess;
import elite.intel.integration.FrameShiftLink.EngineeringModule;
import elite.intel.integration.FrameShiftLink.MaterialKind;
import elite.intel.integration.FrameShiftLink.MaterialTrade;
import elite.intel.integration.FrameShiftLink.ShortMaterial;
import elite.intel.integration.FrameShiftLinkAccess;
import elite.intel.session.SystemSession;
import elite.intel.ui.overlay.BuildEngineeringCard;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/** The FrameShift build-engineering commands: the plan's stops, what the commander hears, and when they are offered. */
class FrameShiftBuildEngineeringTest {

    private static final Engineer FARSEER = new Engineer("Felicity Farseer", "Deciat", 6681123623626L, "Farseer Inc",
            EngineerAccess.UNLOCKED, 5, 5, 92.4);
    private static final Engineer MARTUUK = new Engineer("Elvira Martuuk", "Khun", null, "Long Sight Base",
            EngineerAccess.UNLOCKED, 3, 5, 40.0);
    private static final Engineer CHEUNG = new Engineer("Lei Cheung", "Laksak", null, "Trader's Rest",
            EngineerAccess.KNOWN, null, 5, 10.0);

    private static EngineeringModule module(String name, String blueprint, Engineer engineer) {
        return new EngineeringModule(null, "Int_" + name.replace(' ', '_'), name, blueprint, blueprint + " name", 5,
                null, null, null, null, engineer);
    }

    private static BuildEngineering engineering(List<EngineeringModule> modules) {
        return new BuildEngineering("b", "Explorer", "python", modules,
                List.of(new ShortMaterial("dataminedwake", "Datamined Wake Exceptions", MaterialKind.ENCODED, 9, 4, 5)),
                List.of(new MaterialTrade(MaterialKind.ENCODED, "a", "Core Dynamics Composites", 6, "dataminedwake",
                        "Datamined Wake Exceptions", 1)));
    }

    @BeforeEach
    void english() {
        SystemSession.getInstance().setLanguage(Language.EN);
    }

    @Test
    void stopsAreUnlockedEngineersFirstNearestFirstThenLockedOnes() {
        BuildEngineeringCard.Plan plan = FrameShiftBuildEngineering.cardPlan(engineering(List.of(
                module("Frame Shift Drive", "FSD_LongRange", FARSEER),
                module("Thrusters", "Engine_Dirty", MARTUUK),
                module("Shield Generator", "ShieldGenerator_Reinforced", CHEUNG),
                module("Power Plant", "PowerPlant_Boosted", FARSEER),
                module("Guardian Thing", "Guardian_Blueprint", null))), 7);

        assertEquals(List.of("Elvira Martuuk", "Felicity Farseer", "Lei Cheung"),
                plan.stops().stream().map(BuildEngineeringCard.Stop::engineer).toList());
        assertEquals(2, plan.stops().get(1).modules().size(), "one stop per engineer, whatever the order");
        assertEquals(1, plan.noEngineer().size());
        assertEquals(7, plan.shipId());
        assertEquals("Elvira Martuuk", FrameShiftBuildEngineering.firstStop(plan).engineer());
        assertEquals(List.of("Datamined Wake Exceptions 4/9"), plan.materials());
        assertEquals("6 Core Dynamics Composites → 1 Datamined Wake Exceptions", plan.trades().getFirst().label());
    }

    @Test
    void theSummaryNamesTheFirstStopTheLockedEngineersAndWhatNobodyCanDo() {
        BuildEngineering engineering = engineering(List.of(
                module("Frame Shift Drive", "FSD_LongRange", FARSEER),
                module("Shield Generator", "ShieldGenerator_Reinforced", CHEUNG),
                module("Guardian Thing", "Guardian_Blueprint", null)));
        String spoken = FrameShiftBuildEngineering.spoken(engineering,
                FrameShiftBuildEngineering.cardPlan(engineering, 7));

        assertEquals("Modules to engineer on Explorer: 3. Engineers to visit: 2."
                + " First stop: Felicity Farseer at Farseer Inc in Deciat, modules there: 1."
                + " Engineers still to unlock: 1. The unlock tree in FrameShift shows how."
                + " No engineer can take the Guardian Thing to grade 5."
                + " Materials short: 1. They are on screen."
                + " Trades that cover some of them: 1. Say find a trader for my engineering materials.", spoken);
    }

    @Test
    void withNoEngineerUnlockedThereIsNoFirstStop() {
        BuildEngineering engineering = engineering(List.of(module("Shield Generator", "S", CHEUNG)));
        BuildEngineeringCard.Plan plan = FrameShiftBuildEngineering.cardPlan(engineering, null);

        assertNull(FrameShiftBuildEngineering.firstStop(plan));
        assertTrue(FrameShiftBuildEngineering.spoken(engineering, plan)
                .contains("None of the engineers it needs is unlocked yet."));
    }

    @Test
    void aModuleIsLabelledWithItsBlueprintGradeAndEffect() {
        EngineeringModule fsd = new EngineeringModule("frameshiftdrive", "Int_Hyperdrive_Size5_Class5",
                "Frame Shift Drive", "FSD_LongRange", "Increased range", 5, "special_fsd_heavy", "Mass Manager",
                "FSD_LongRange", 3, FARSEER);
        assertEquals("Frame Shift Drive: Increased range G5 + Mass Manager", FrameShiftBuildEngineering.label(fsd));
        assertEquals("Meta-Alloys ×2", FrameShiftBuildEngineering.label(
                new ShortMaterial("metaalloys", "Meta-Alloys", MaterialKind.OTHER, 2, null, null)));
    }

    @Test
    void theReminderCountsTheSameBlueprintOnSeveralModulesRatherThanRepeatingIt() {
        BuildEngineeringCard.Module beam = new BuildEngineeringCard.Module(null, "Hpt_BeamLaser", "Weapon_Efficient",
                5, "special_thermal_vent", "Beam Laser: Efficient G5 + Thermal Vent");
        BuildEngineeringCard.Module booster = new BuildEngineeringCard.Module(null, "Hpt_ShieldBooster",
                "ShieldBooster_HeavyDuty", 5, null, "Shield Booster: Heavy duty G5");
        BuildEngineeringCard.Stop stop = new BuildEngineeringCard.Stop("Broo Tarquin", "Muang", "Broo's Legacy", true,
                List.of(beam, booster, beam, beam, beam));

        assertEquals("4 Beam Laser modules: Efficient G5 + Thermal Vent, Shield Booster: Heavy duty G5",
                FrameShiftBuildEngineering.blueprints(stop));
    }

    @Test
    void theCommandsAreOfferedOnlyWhileFrameShiftDeclaresTheTool() {
        FrameShiftLink link = FrameShiftLinkAccess.newLink();
        link.onMessage(text -> { }, """
                {"version":1,"type":"integration.register","client":"frameshift-command",
                 "pages":[{"id":"ships-builds","label":"Ships & Builds"}],
                 "tools":[{"name":"frameshift_list_builds"},{"name":"frameshift_build_parts"}]}""");
        assertFalse(link.offersBuildEngineering());
        link.onMessage(text -> { }, """
                {"version":1,"type":"integration.register","client":"frameshift-command",
                 "pages":[{"id":"ships-builds","label":"Ships & Builds"}],
                 "tools":[{"name":"frameshift_list_builds"},{"name":"frameshift_build_parts"},
                          {"name":"frameshift_build_engineering"}]}""");
        assertTrue(link.offersBuildEngineering());
    }

    @Test
    void theTraderCommandIsOfferedOnlyWhileThePlanHasTrades() {
        FindTraderForFrameShiftEngineeringCommand trader = new FindTraderForFrameShiftEngineeringCommand();
        CloseBuildEngineeringListCommand close = new CloseBuildEngineeringListCommand();
        BuildEngineeringCard card = BuildEngineeringCard.getInstance();
        card.close();
        assertFalse(trader.isVisibleForLLM(null));
        assertFalse(close.isVisibleForLLM(null));

        BuildEngineering engineering = engineering(List.of(module("Frame Shift Drive", "FSD_LongRange", FARSEER)));
        card.show(FrameShiftBuildEngineering.cardPlan(engineering, 7));
        try {
            assertTrue(trader.isVisibleForLLM(null));
            assertTrue(close.isVisibleForLLM(null));
            assertNull(close.execute(null, ""));
            assertFalse(trader.isVisibleForLLM(null));
        } finally {
            card.close();
        }
        assertEquals(elite.intel.gameapi.search.spansh.station.traderandbroker.TraderType.ENCODED,
                FindTraderForFrameShiftEngineeringCommand.traderType(MaterialKind.ENCODED));
    }

    @Test
    void eachModuleKeepsItsOwnMaterialCostOnThePlan() {
        EngineeringModule fsd = new EngineeringModule("frameshiftdrive", "Int_Hyperdrive_Size5_Class5",
                "Frame Shift Drive", "FSD_LongRange", "Increased range", 5, null, null, null, null, FARSEER,
                Map.of("dataminedwake", 9));
        BuildEngineeringCard.Plan plan = FrameShiftBuildEngineering.cardPlan(engineering(List.of(fsd)), 7);
        assertEquals(Map.of("dataminedwake", 9), plan.stops().getFirst().modules().getFirst().materials());
    }

    private static BuildEngineeringCard.Stop tod(Map<String, Integer> costs) {
        return new BuildEngineeringCard.Stop("Tod McQuinn", "Wolf 397", "Trophy Camp", true, List.of(
                new BuildEngineeringCard.Module("largehardpoint1", "hpt_multicannon_gimbal_large",
                        "Weapon_HighCapacity", 5, null, "Multi-cannon: High capacity G5", costs)));
    }

    @Test
    void theNextEngineerSaysWhetherItsMaterialsAreHeldAndNamesWhatIsShort() {
        Map<String, Integer> held = Map.of("chemicalprocessors", 5, "conductivecomponents", 1);
        java.util.function.Function<String, String> name = symbol -> "Name of " + symbol;

        assertEquals("You have every material Tod McQuinn needs.",
                FrameShiftBuildEngineering.materialsLine(tod(Map.of("chemicalprocessors", 5)),
                        s -> held.getOrDefault(s, 0), name));
        assertEquals("Materials short for Tod McQuinn: 1. 1 of 3 Name of conductivecomponents.",
                FrameShiftBuildEngineering.materialsLine(
                        tod(Map.of("chemicalprocessors", 5, "conductivecomponents", 3)),
                        s -> held.getOrDefault(s, 0), name));
        assertEquals("", FrameShiftBuildEngineering.materialsLine(tod(Map.of()), s -> 0, name),
                "an older FrameShift sends no costs, so nothing is said about materials");
    }

    @Test
    void pastThreeShortMaterialsTheRestAreCounted() {
        String line = FrameShiftBuildEngineering.materialsLine(
                tod(Map.of("a", 1, "b", 1, "c", 1, "d", 1, "e", 1)), s -> 0, symbol -> symbol);
        assertTrue(line.startsWith("Materials short for Tod McQuinn: 5. "), line);
        assertTrue(line.endsWith(" and 2 more."), line);
    }

    @Test
    void theNextEngineerIsOfferedOnlyWhileThePlanHasOneToGoTo() {
        NavigateToNextBuildEngineerCommand next = new NavigateToNextBuildEngineerCommand();
        BuildEngineeringCard card = BuildEngineeringCard.getInstance();
        card.close();
        assertFalse(next.isVisibleForLLM(null));
        card.show(new BuildEngineeringCard.Plan("Explorer", 7, List.of(tod(Map.of())), List.of(), List.of(),
                List.of()));
        try {
            assertTrue(next.isVisibleForLLM(null));
        } finally {
            card.close();
        }
        assertFalse(next.isVisibleForLLM(null));
    }

    @Test
    void engineeringABuildByNumberIsNotOfferedWithoutFrameShift() {
        assertFalse(new EngineerFrameShiftBuildCommand().isVisibleForLLM(null));
    }
}
