package elite.intel.ai.brain.actions.handlers.commands.builtin;

import elite.intel.gameapi.journal.events.dto.shiploadout.ModuleDto;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.UnaryOperator;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Which fitted module "my FSD" or "the shields" means, by the words said against the modules on the ship.
 */
class FittedModuleMatchTest {

    private static final UnaryOperator<String> NO_CATALOGUE = spoken -> null;

    /** As the loadout stores them: slot and item title-cased with spaces. */
    private final List<FittedModuleMatch.Fitted> ship = FittedModuleMatch.of(List.of(
            module("Frame Shift Drive", "Int Hyperdrive Size5 Class5"),
            module("Paintjob", "Paintjob Python Default 01"),
            module("Slot01 Size6", "Int Shieldcellbank Size6 Class5"),
            module("Slot02 Size5", "Int Shieldgenerator Size5 Class5 Fast"),
            module("Slot03 Size3", "Int Fsdinterdictor Size3 Class2"),
            module("Slot04 Size1", "Int Guardianfsdbooster Size1"),
            module("Mainengines", "Int Engine Size6 Class5"),
            module("Mediumhardpoint1", "Hpt Multicannon Gimbal Medium"),
            module("Slot05 Size2", "")));

    @Test
    void readsTheShipsModulesAsJournalSymbolsLeavingOutCosmeticAndEmptySlots() {
        assertEquals(7, ship.size());
        assertEquals(new FittedModuleMatch.Fitted("Frame Shift Drive", "Int_Hyperdrive_Size5_Class5",
                "Frame Shift Drive"), ship.getFirst());
    }

    @Test
    void theNameTheWordsCoverBestWins() {
        assertEquals("Int_Hyperdrive_Size5_Class5", symbol("FSD"), "not the interdictor or the booster");
        assertEquals("Int_Hyperdrive_Size5_Class5", symbol("Frame Shift Drive"));
        assertEquals("Int_Hyperdrive_Size5_Class5", symbol("my frameshift drive"));
        assertEquals("Int_Shieldgenerator_Size5_Class5_Fast", symbol("shields"), "not the shield cell bank");
        assertEquals("Int_Shieldgenerator_Size5_Class5_Fast", symbol("shield"));
        assertEquals("Int_Shieldgenerator_Size5_Class5_Fast", symbol("shield gen"));
        assertEquals("Int_Shieldcellbank_Size6_Class5", symbol("SCB"));
        assertEquals("Int_Guardianfsdbooster_Size1", symbol("FSD booster"));
        assertEquals("Int_Fsdinterdictor_Size3_Class2", symbol("interdictor"));
        assertEquals("Int_Engine_Size6_Class5", symbol("thrusters"));
        assertEquals("Hpt_Multicannon_Gimbal_Medium", symbol("multi-cannons"));
    }

    @Test
    void aModuleNotFittedMatchesNothing() {
        assertTrue(FittedModuleMatch.match("fuel scoop", ship, NO_CATALOGUE).isEmpty());
        assertTrue(FittedModuleMatch.match("frame shift drive extra", ship, NO_CATALOGUE).isEmpty(),
                "every word said must be in the name");
        assertTrue(FittedModuleMatch.match(" ", ship, NO_CATALOGUE).isEmpty());
    }

    @Test
    void aNameTheShipsWordsDoNotMatchIsLookedUpInTheCatalogue() {
        Map<String, String> catalogue = Map.of("Frameshift-Antrieb", "Frame Shift Drive");
        Optional<FittedModuleMatch.Fitted> found = FittedModuleMatch.match("Frameshift-Antrieb", ship, catalogue::get);
        assertEquals("Int_Hyperdrive_Size5_Class5", found.orElseThrow().symbol());
    }

    private String symbol(String spoken) {
        return FittedModuleMatch.match(spoken, ship, NO_CATALOGUE).orElseThrow().symbol();
    }

    private static ModuleDto module(String slot, String item) {
        ModuleDto module = new ModuleDto();
        module.setSlot(slot);
        module.setItem(item);
        return module;
    }
}
