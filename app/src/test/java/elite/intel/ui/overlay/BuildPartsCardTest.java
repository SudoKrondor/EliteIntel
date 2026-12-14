package elite.intel.ui.overlay;

import elite.intel.i18n.Language;
import elite.intel.session.SystemSession;
import elite.intel.ui.overlay.BuildPartsCard.Item;
import elite.intel.ui.overlay.BuildPartsCard.ShoppingList;
import elite.intel.ui.overlay.BuildPartsCard.Stop;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;

/** The ship-build shopping list: stops, their parts, and parts ticked off as the journal reports them bought. */
class BuildPartsCardTest {

    private String destination = "Sirius";
    private String here = "Sol";
    private final BuildPartsCard card = new BuildPartsCard(() -> destination, () -> here);

    @BeforeEach
    void english() {
        SystemSession.getInstance().setLanguage(Language.EN);
    }

    private static final Item FSD = new Item("Int_Hyperdrive_Size5_Class5", "Frame shift drive 5A");
    private static final Item SCOOP = new Item("Int_FuelScoop_Size6_Class5", "Fuel scoop 6A");
    private static final Item GUARDIAN = new Item("Int_GuardianPowerplant_Size6", "Guardian power plant 6A");

    private static ShoppingList list() {
        return new ShoppingList("Core mining",
                List.of(new Stop("Stronghold Carrier", "Sirius", List.of(FSD, SCOOP))), List.of(GUARDIAN));
    }

    @Test
    void eachStopHeadsItsPartsAndTheRestAreElsewhere() {
        HudObjective objective = BuildPartsCard.card(list(), HudObjective.PRIORITY_STANDING).orElseThrow();

        assertEquals("BUILD PARTS", objective.title());
        assertEquals("CORE MINING", objective.subtitle());
        assertEquals(List.of("STOP 1", "", "", "ELSEWHERE", ""),
                objective.rows().stream().map(HudRow::label).toList());
        assertEquals("Stronghold Carrier · Sirius", objective.rows().getFirst().value());
        assertEquals("Fuel scoop 6A", objective.rows().get(2).value());
    }

    @Test
    void aPurchaseTicksOffOnePartAndTheCardGoesWhenNothingIsLeft() {
        card.show(list());
        assertTrue(card.isShowing());

        assertTrue(card.bought("int_hyperdrive_size5_class5"), "the journal's lower-case symbol matches");
        assertFalse(card.bought("Int_Hyperdrive_Size5_Class5"), "one purchase ticks off one part");
        assertTrue(card.bought(SCOOP.symbol()));
        assertEquals(HudObjective.PRIORITY_BACKGROUND, card.currentObjective().orElseThrow().priority(),
                "every stop done: the list stays for what is left elsewhere, behind every other card");
        assertTrue(card.isShowing());
        assertTrue(card.bought(GUARDIAN.symbol()));

        assertFalse(card.isShowing());
        assertTrue(card.currentObjective().isEmpty());
    }

    @Test
    void aStopWithNothingLeftLosesItsHeading() {
        ShoppingList list = new ShoppingList("Core mining", List.of(new Stop("Done Port", "Sol", List.of()),
                new Stop("Stronghold Carrier", "Sirius", List.of(FSD))), List.of());

        assertEquals(List.of("STOP 2", ""),
                BuildPartsCard.card(list, HudObjective.PRIORITY_STANDING).orElseThrow().rows().stream().map(HudRow::label).toList());
    }

    @Test
    void aLongListEndsInHowManyMoreThereAre() {
        List<Item> items = IntStream.range(0, 12).mapToObj(i -> new Item("Sym" + i, "Part " + i)).toList();
        HudObjective objective = BuildPartsCard.card(
                new ShoppingList("Big", List.of(new Stop("Port", "Sol", items)), List.of()),
                HudObjective.PRIORITY_STANDING).orElseThrow();

        assertEquals(BuildPartsCard.MAX_ROWS, objective.rows().size());
        assertEquals("+6 MORE", objective.rows().getLast().value());
    }

    @Test
    void theListStaysUntilClosedAndRanksStandingOnlyOnTheTripToAStopOrAtOne() {
        card.show(list());
        assertEquals(HudObjective.PRIORITY_STANDING, card.currentObjective().orElseThrow().priority());

        destination = "Colonia";
        assertEquals(HudObjective.PRIORITY_BACKGROUND, card.currentObjective().orElseThrow().priority(),
                "off the trip, every other card has the overlay first");
        here = "sirius";
        assertEquals(HudObjective.PRIORITY_STANDING, card.currentObjective().orElseThrow().priority(),
                "docked at a stop, the list is what the commander reads");

        destination = null;
        here = null;
        assertEquals(HudObjective.PRIORITY_BACKGROUND, card.currentObjective().orElseThrow().priority());
        assertTrue(card.bought(FSD.symbol()));
        card.close();
        assertTrue(card.currentObjective().isEmpty());
    }

    @Test
    void closingClearsTheList() {
        card.show(list());
        card.close();
        assertFalse(card.isShowing());
        assertFalse(card.bought(FSD.symbol()));
    }
}
