package elite.intel.ui.overlay;

import elite.intel.i18n.Language;
import elite.intel.integration.FrameShiftLink.MaterialKind;
import elite.intel.session.SystemSession;
import elite.intel.ui.overlay.BuildEngineeringCard.Module;
import elite.intel.ui.overlay.BuildEngineeringCard.Plan;
import elite.intel.ui.overlay.BuildEngineeringCard.Stop;
import elite.intel.ui.overlay.BuildEngineeringCard.Trade;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;

/** The build-engineering plan: engineer stops, their modules, and modules ticked off as the journal reports crafts. */
class BuildEngineeringCardTest {

    private String destination = "Deciat";
    private String here = "Sol";
    private final BuildEngineeringCard card = new BuildEngineeringCard(() -> destination, () -> here);

    @BeforeEach
    void english() {
        SystemSession.getInstance().setLanguage(Language.EN);
    }

    private static final Module FSD = new Module("frameshiftdrive", "Int_Hyperdrive_Size5_Class5", "FSD_LongRange",
            5, "special_fsd_heavy", "Frame Shift Drive: Increased range G5 + Mass Manager",
            Map.of("dataminedwake", 9, "chemicalmanipulators", 3));
    private static final Module THRUSTERS = new Module("mainengines", "Int_Engine_Size5_Class5",
            "Engine_Dirty", 5, null, "Thrusters: Dirty drive tuning G5",
            Map.of("chemicalmanipulators", 2, "pharmaceuticalisolators", 1));
    private static final Module SHIELDS = new Module(null, "Int_ShieldGenerator_Size5_Class5",
            "ShieldGenerator_Reinforced", 5, null, "Shield Generator: Reinforced G5");

    private static Plan plan(Integer shipId) {
        return new Plan("Explorer", shipId,
                List.of(new Stop("Felicity Farseer", "Deciat", "Farseer Inc", true, List.of(FSD, THRUSTERS)),
                        new Stop("Lei Cheung", "Laksak", "Trader's Rest", false, List.of(SHIELDS))),
                List.of(), List.of("Datamined Wake Exceptions 4/9"),
                List.of(new Trade(MaterialKind.ENCODED, "6 Core Dynamics Composites → 1 Datamined Wake Exceptions")));
    }

    @Test
    void eachEngineerHeadsItsModulesAndALockedOneIsMarked() {
        HudObjective objective = BuildEngineeringCard.card(plan(7), HudObjective.PRIORITY_STANDING).orElseThrow();

        assertEquals("BUILD ENGINEERING", objective.title());
        assertEquals("EXPLORER", objective.subtitle());
        assertEquals(List.of("ENGINEER", "", "", "LOCKED", "", "SHORT", "", ""),
                objective.rows().stream().map(HudRow::label).toList());
        assertEquals("+1 MORE", objective.rows().getLast().value(), "the trades do not fit");
        assertEquals("Felicity Farseer · Deciat", objective.rows().getFirst().value());
        assertEquals(HudRow.State.WARN, objective.rows().get(3).state());
    }

    @Test
    void aCraftAtTheGradeWithItsEffectTicksTheModuleOff() {
        card.show(plan(7));

        assertFalse(card.crafted(7, "FrameShiftDrive", FSD.symbol(), "FSD_LongRange", 4, null), "below the grade");
        assertFalse(card.crafted(7, "FrameShiftDrive", FSD.symbol(), "FSD_LongRange", 5, null),
                "the experimental effect is still to apply");
        assertFalse(card.crafted(9, "FrameShiftDrive", FSD.symbol(), "FSD_LongRange", 5, "special_fsd_heavy"),
                "a craft on another ship is not this build's");
        assertTrue(card.crafted(7, "FrameShiftDrive", FSD.symbol(), "fsd_longrange", 5, "special_fsd_heavy"));
        assertTrue(card.crafted(7, "MainEngines", THRUSTERS.symbol(), "Engine_Dirty", 5, null));
        assertEquals(HudObjective.PRIORITY_BACKGROUND, card.currentObjective().orElseThrow().priority(),
                "the first engineer is done: the plan stays, behind whatever the commander does next");

        assertTrue(card.isShowing(), "the locked engineer's module is still to do");
        assertTrue(card.crafted(7, "Slot02_Size5", "int_shieldgenerator_size5_class5", "ShieldGenerator_Reinforced",
                5, null), "with no slot, the module symbol matches");
        assertFalse(card.isShowing());
        assertTrue(card.trades().isEmpty(), "no trades are offered once nothing is left to engineer");
    }

    @Test
    void aPlanComparedWithNoShipTakesACraftOnAny() {
        card.show(plan(null));
        assertTrue(card.crafted(42, "MainEngines", THRUSTERS.symbol(), "Engine_Dirty", 5, null));
    }

    @Test
    void itStaysUntilClosedAndRanksStandingOnlyOnTheTripToAnEngineerWithWorkLeft() {
        card.show(plan(7));
        assertEquals(HudObjective.PRIORITY_STANDING, card.currentObjective().orElseThrow().priority(),
                "the route ends at Felicity's system");
        destination = "Sirius";
        assertEquals(HudObjective.PRIORITY_BACKGROUND, card.currentObjective().orElseThrow().priority(),
                "between engineers the plan stays, behind every other card");
        here = "laksak";
        assertEquals(HudObjective.PRIORITY_STANDING, card.currentObjective().orElseThrow().priority(),
                "in a stop's system, whatever the case");
        card.close();
        assertTrue(card.currentObjective().isEmpty());
    }

    @Test
    void theNextEngineerIsTheFirstUnlockedOneWithWorkLeftThatTheShipIsNotAt() {
        card.show(plan(7));
        assertEquals("Felicity Farseer", card.nextStop("Sol").orElseThrow().engineer());
        assertTrue(card.nextStop("deciat").isEmpty(),
                "at Felicity's, the only other engineer is locked, so there is no next one");

        Stop tod = new Stop("Tod McQuinn", "Wolf 397", "Trophy Camp", true, List.of(SHIELDS));
        card.show(new Plan("Explorer", 7, List.of(tod, plan(7).stops().getFirst()), List.of(), List.of(), List.of()));
        assertEquals("Felicity Farseer", card.nextStop("Wolf 397").orElseThrow().engineer());
        assertTrue(card.crafted(7, "Slot02_Size5", SHIELDS.symbol(), "ShieldGenerator_Reinforced", 5, null));
        assertEquals("Felicity Farseer", card.nextStop("Sol").orElseThrow().engineer(),
                "Tod is finished, so he is skipped wherever the ship is");
        card.close();
        assertTrue(card.nextStop("Sol").isEmpty());
    }

    @Test
    void anEngineersMaterialsAreItsModulesCostsAddedUp() {
        Stop felicity = plan(7).stops().getFirst();
        assertEquals(Map.of("dataminedwake", 9, "chemicalmanipulators", 5, "pharmaceuticalisolators", 1),
                BuildEngineeringCard.materialsFor(felicity));
        assertTrue(BuildEngineeringCard.materialsFor(plan(7).stops().get(1)).isEmpty(),
                "a module whose cost FrameShift did not say adds nothing");
    }

    @Test
    void aLongPlanSaysHowManyModulesDoNotFit() {
        List<Module> many = IntStream.range(0, 12)
                .mapToObj(i -> new Module("slot" + i, "Int_" + i, "Blueprint", 5, null, "Module " + i))
                .toList();
        Plan plan = new Plan("Big", 7, List.of(new Stop("Felicity Farseer", "Deciat", "Farseer Inc", true, many)),
                List.of(), List.of(), List.of());
        List<HudRow> rows = BuildEngineeringCard.card(plan, HudObjective.PRIORITY_STANDING).orElseThrow().rows();
        assertEquals(BuildEngineeringCard.MAX_ROWS, rows.size());
        assertEquals("+6 MORE", rows.getLast().value());
    }
}
