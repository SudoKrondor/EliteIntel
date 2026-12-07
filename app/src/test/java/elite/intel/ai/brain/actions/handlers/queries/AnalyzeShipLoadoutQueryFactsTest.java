package elite.intel.ai.brain.actions.handlers.queries;

import elite.intel.gameapi.journal.events.dto.shiploadout.EngineeringDto;
import elite.intel.gameapi.journal.events.dto.shiploadout.ModifierDto;
import elite.intel.gameapi.journal.events.dto.shiploadout.ModuleDto;
import elite.intel.gameapi.journal.events.dto.shiploadout.ShipLoadOutDto;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class AnalyzeShipLoadoutQueryFactsTest {

    @Test
    void handsTheModelTheReadableHullNotTheJournalCode() {
        Map<String, Object> facts = AnalyzeShipLoadoutQuery.ShipFactsExtractor.extractFacts(loadout("diamondbackxl", "Graystreak"));

        assertEquals("Diamondback Explorer", facts.get("shipMake"));
        assertEquals("Graystreak", facts.get("shipName"));
    }

    @Test
    void readsTheJournalCodeWhateverItsCase() {
        Map<String, Object> facts = AnalyzeShipLoadoutQuery.ShipFactsExtractor.extractFacts(loadout("Federation_Corvette", "grayKillZ"));

        assertEquals("Federal Corvette", facts.get("shipMake"));
    }

    @Test
    void leavesAnUnknownHullOutRatherThanHandingOverItsCode() {
        Map<String, Object> facts = AnalyzeShipLoadoutQuery.ShipFactsExtractor.extractFacts(loadout("not_a_real_ship", "Grayfarmer"));

        assertFalse(facts.containsKey("shipMake"));
        assertEquals("Grayfarmer", facts.get("shipName"));
    }

    @Test
    void namesEachFittedModuleAsTheGameShowsIt() {
        ShipLoadOutDto dto = loadout("krait_light", "Grayfarmer");
        dto.setModules(List.of(
                module("Slot01 Size6", "Int Fuelscoop Size4 Class5"),
                module("Largehardpoint1", "Hpt Beamlaser Gimbal Large")));

        Map<String, Object> facts = AnalyzeShipLoadoutQuery.ShipFactsExtractor.extractFacts(dto);

        assertEquals("Fuel Scoop 4A", ((AnalyzeShipLoadoutQuery.ShipModule) facts.get("Slot01 Size6")).moduleName());
        assertEquals("Beam Laser (gimballed, large)",
                ((AnalyzeShipLoadoutQuery.ShipModule) facts.get("Largehardpoint1")).moduleName());
    }

    @Test
    void namesTheBlueprintWithItsGradeAndExperimentalEffect() {
        EngineeringDto engineering = new EngineeringDto();
        engineering.setBlueprintName("Weapon Longrange");
        engineering.setLevel(5);
        engineering.setExperimentalEffectLocalised("Oversized");
        ModifierDto range = new ModifierDto();
        range.setLabel("Damagefalloffrange");
        range.setValue(6000f);
        range.setOriginalValue(3000f);
        engineering.setModifiers(List.of(range));
        ModuleDto laser = module("Largehardpoint1", "Hpt Beamlaser Gimbal Large");
        laser.setEngineering(engineering);
        ShipLoadOutDto dto = loadout("krait_light", "Grayfarmer");
        dto.setModules(List.of(laser));

        String described = ((AnalyzeShipLoadoutQuery.ShipModule) AnalyzeShipLoadoutQuery.ShipFactsExtractor
                .extractFacts(dto).get("Largehardpoint1")).engineering();

        assertEquals("Engineering: Long Range Weapon, grade 5, experimental effect Oversized.  Modifiers: Damage Falloff Start 6000 (+100%), ", described);
    }

    @Test
    void givesEachWeaponItsDpsAndTheShipItsTotal() {
        ShipLoadOutDto dto = loadout("krait_light", "Graystreak");
        dto.setModules(List.of(
                weapon("Smallhardpoint1", "Hpt Beamlaser Fixed Small"),
                weapon("Smallhardpoint2", "Hpt Mininglaser Fixed Small"),
                module("Slot01 Size6", "Int Fuelscoop Size4 Class5")));

        Map<String, Object> facts = AnalyzeShipLoadoutQuery.ShipFactsExtractor.extractFacts(dto);

        assertEquals("9.8", facts.get("totalDps"));
        assertFalse(facts.containsKey("dpsUnknownFor"));
        assertEquals("9.8", slot(facts, "Smallhardpoint1").dps());
        assertEquals("0 (mining tool)", slot(facts, "Smallhardpoint2").dps());
        assertNull(slot(facts, "Slot01 Size6").dps(), "not a weapon");
    }

    @Test
    void namesTheWeaponsTheTotalLeavesOut() {
        ShipLoadOutDto dto = loadout("krait_light", "Graystreak");
        dto.setModules(List.of(
                weapon("Smallhardpoint1", "Hpt Beamlaser Fixed Small"),
                weapon("Largehardpoint1", "Hpt Not A Weapon Large")));

        Map<String, Object> facts = AnalyzeShipLoadoutQuery.ShipFactsExtractor.extractFacts(dto);

        assertEquals("9.8", facts.get("totalDps"));
        assertEquals(1, ((List<?>) facts.get("dpsUnknownFor")).size());
        assertEquals("unknown", slot(facts, "Largehardpoint1").dps());
    }

    @Test
    void anUnarmedShipHasNoDpsAtAll() {
        ShipLoadOutDto dto = loadout("krait_light", "Graystreak");
        dto.setModules(List.of(module("Slot01 Size6", "Int Fuelscoop Size4 Class5")));

        Map<String, Object> facts = AnalyzeShipLoadoutQuery.ShipFactsExtractor.extractFacts(dto);

        assertFalse(facts.containsKey("totalDps"));
    }

    private static AnalyzeShipLoadoutQuery.ShipModule slot(Map<String, Object> facts, String slot) {
        return (AnalyzeShipLoadoutQuery.ShipModule) facts.get(slot);
    }

    private static ModuleDto weapon(String slot, String item) {
        ModuleDto module = module(slot, item);
        module.setOn(true);
        return module;
    }

    private static ModuleDto module(String slot, String item) {
        ModuleDto module = new ModuleDto();
        module.setSlot(slot);
        module.setItem(item);
        module.setHealthPercentage(100f);
        return module;
    }

    private static ShipLoadOutDto loadout(String make, String name) {
        ShipLoadOutDto dto = new ShipLoadOutDto();
        dto.setShipId(10);
        dto.setShipMake(make);
        dto.setShipName(name);
        return dto;
    }
}
