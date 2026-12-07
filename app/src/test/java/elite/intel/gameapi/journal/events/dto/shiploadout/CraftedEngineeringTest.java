package elite.intel.gameapi.journal.events.dto.shiploadout;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import elite.intel.db.managers.ShipLoadoutManager;
import elite.intel.gameapi.journal.events.EngineerCraftEvent;
import elite.intel.gameapi.journal.events.LoadoutEvent;
import elite.intel.gameapi.journal.subscribers.EngineerCraftEventSubscriber;
import elite.intel.gameapi.journal.subscribers.SilentPersistenceSubscriber;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** An engineering craft brings the stored loadout's module up to date, and only the module it was made on. */
class CraftedEngineeringTest {

    /** A Corvette with a stock large beam laser and an engineered shield booster. */
    private static final String LOADOUT = """
            { "timestamp":"2026-12-06T04:47:28Z", "event":"Loadout", "Ship":"federation_corvette", "ShipID":37,
              "ShipName":"grayKillZ", "ShipIdent":"GK-01", "HullValue":1, "ModulesValue":1, "HullHealth":1.0,
              "UnladenMass":1000.0, "CargoCapacity":16, "MaxJumpRange":30.26,
              "FuelCapacity":{ "Main":32.0, "Reserve":1.13 }, "Rebuy":1,
              "Modules":[
                { "Slot":"LargeHardpoint1", "Item":"hpt_beamlaser_gimbal_large", "On":true, "Priority":0,
                  "Health":1.0, "Value":1 },
                { "Slot":"TinyHardpoint1", "Item":"hpt_shieldbooster_size0_class5", "On":true, "Priority":0,
                  "Health":1.0, "Value":1,
                  "Engineering":{ "Engineer":"Felicity Farseer", "EngineerID":300100, "BlueprintID":1,
                    "BlueprintName":"ShieldBooster_HeavyDuty", "Level":1, "Quality":1.0,
                    "Modifiers":[ { "Label":"Mass", "Value":7.0, "OriginalValue":3.5, "LessIsGood":1 } ] } } ] }
            """;

    /** Broo Tarquin's grade 5 long range on the beam laser, with Oversized. */
    private static final String CRAFT = """
            { "timestamp":"2026-12-06T05:00:00Z", "event":"EngineerCraft", "Slot":"LargeHardpoint1",
              "Module":"hpt_beamlaser_gimbal_large", "Ingredients":[],
              "Engineer":"Broo Tarquin", "EngineerID":300030, "BlueprintID":128673493,
              "BlueprintName":"Weapon_LongRange", "Level":5, "Quality":1.0,
              "ExperimentalEffect":"special_weapon_damage", "ExperimentalEffect_Localised":"Oversized",
              "Modifiers":[
                { "Label":"DamagePerSecond", "Value":20.89, "OriginalValue":20.28, "LessIsGood":0 },
                { "Label":"DamageFalloffRange", "Value":6000.0, "OriginalValue":600.0, "LessIsGood":0 },
                { "Label":"DamageType", "ValueStr":"$Thermic;", "ValueStr_Localised":"Thermal" } ] }
            """;

    private ShipLoadOutDto savedLoadout;

    @BeforeEach
    void startFromTheLoadout() {
        savedLoadout = ShipLoadoutManager.getInstance().get();
        ShipLoadoutManager.getInstance().save(LoadoutConverter.toShipLoadOutDto(loadoutEvent()));
    }

    @AfterEach
    void restore() {
        ShipLoadoutManager.getInstance().clear();
        if (savedLoadout != null) {
            ShipLoadoutManager.getInstance().save(savedLoadout);
        }
    }

    @Test
    void theCraftedModuleTakesTheCraftsEngineering() {
        ShipLoadOutDto loadout = LoadoutConverter.toShipLoadOutDto(loadoutEvent());

        assertTrue(CraftedEngineering.apply(loadout, craft(CRAFT)));

        EngineeringDto engineering = loadout.getModules().get(0).getEngineering();
        assertEquals("Long Range Weapon", BlueprintNames.readable(engineering.getBlueprintName()));
        assertEquals(5, engineering.getLevel());
        assertEquals("Broo Tarquin", engineering.getEngineer());
        assertEquals("Oversized", engineering.getExperimentalEffectLocalised());
        assertEquals("Damage Per Second 20.89 (+3%)", BlueprintNames.modifierWithValue(engineering.getModifiers().get(0)));
        assertEquals("Damage Type Thermal", BlueprintNames.modifierWithValue(engineering.getModifiers().get(2)));
    }

    @Test
    void storesTheCraftExactlyAsTheNextLoadoutWould() {
        // The Loadout the game would write after the craft: the module carries the craft's engineering fields.
        JsonObject after = JsonParser.parseString(LOADOUT).getAsJsonObject();
        JsonObject craft = JsonParser.parseString(CRAFT).getAsJsonObject();
        JsonObject engineering = new JsonObject();
        for (String field : new String[]{"Engineer", "EngineerID", "BlueprintID", "BlueprintName", "Level", "Quality",
                "ExperimentalEffect", "ExperimentalEffect_Localised", "Modifiers"}) {
            engineering.add(field, craft.get(field));
        }
        after.getAsJsonArray("Modules").get(0).getAsJsonObject().add("Engineering", engineering);

        ShipLoadOutDto crafted = LoadoutConverter.toShipLoadOutDto(loadoutEvent());
        CraftedEngineering.apply(crafted, craft(CRAFT));
        ShipLoadOutDto loaded = LoadoutConverter.toShipLoadOutDto(new LoadoutEvent(after));

        assertEquals(loaded.toJson(), crafted.toJson());
    }

    @Test
    void leavesTheOtherModulesAlone() {
        ShipLoadOutDto loadout = LoadoutConverter.toShipLoadOutDto(loadoutEvent());
        String boosterBefore = loadout.getModules().get(1).getEngineering().toJson();

        CraftedEngineering.apply(loadout, craft(CRAFT));

        assertEquals(boosterBefore, loadout.getModules().get(1).getEngineering().toJson());
    }

    @Test
    void changesNothingWhenTheSlotHoldsAnotherModule() {
        // The stored loadout is another ship's, or the module was swapped: same slot, different item.
        ShipLoadOutDto loadout = LoadoutConverter.toShipLoadOutDto(loadoutEvent());
        String craftOnOtherModule = CRAFT.replace("hpt_beamlaser_gimbal_large", "hpt_multicannon_gimbal_large");

        assertFalse(CraftedEngineering.apply(loadout, craft(craftOnOtherModule)));
        assertNull(loadout.getModules().get(0).getEngineering());
    }

    @Test
    void changesNothingForACraftWithNoSlot() {
        ShipLoadOutDto loadout = LoadoutConverter.toShipLoadOutDto(loadoutEvent());
        String noSlot = CRAFT.replace("\"Slot\":\"LargeHardpoint1\",", "");

        assertFalse(CraftedEngineering.apply(loadout, craft(noSlot)));
        assertFalse(CraftedEngineering.apply(null, craft(CRAFT)));
    }

    @Test
    void theStoredLoadoutIsUpdatedAndANewLoadoutReplacesIt() {
        ShipLoadoutManager.getInstance().update(loadout -> CraftedEngineering.apply(loadout, craft(CRAFT)));
        assertEquals(5, ShipLoadoutManager.getInstance().get().getModules().get(0).getEngineering().getLevel());

        ShipLoadoutManager.getInstance().save(LoadoutConverter.toShipLoadOutDto(loadoutEvent()));
        assertNull(ShipLoadoutManager.getInstance().get().getModules().get(0).getEngineering());
    }

    /**
     * The live subscriber patches the loadout before it returns, on the bus thread, so rolls on one module read in
     * the same journal poll land in journal order rather than racing on threads of their own.
     */
    @Test
    void theLiveCraftIsAppliedBeforeTheSubscriberReturns() {
        new EngineerCraftEventSubscriber().onEngineerCraftEvent(craft(CRAFT));
        new EngineerCraftEventSubscriber().onEngineerCraftEvent(craft(CRAFT.replace("\"Level\":5", "\"Level\":4")));

        assertEquals(4, ShipLoadoutManager.getInstance().get().getModules().get(0).getEngineering().getLevel());
    }

    @Test
    void preScanReplaysTheCraftOntoTheLoadoutBeforeIt() {
        new SilentPersistenceSubscriber().onEngineerCraft(craft(CRAFT));

        EngineeringDto engineering = ShipLoadoutManager.getInstance().get().getModules().get(0).getEngineering();
        assertEquals("Oversized", engineering.getExperimentalEffectLocalised());
    }

    private static LoadoutEvent loadoutEvent() {
        return new LoadoutEvent(JsonParser.parseString(LOADOUT).getAsJsonObject());
    }

    private static EngineerCraftEvent craft(String json) {
        return new EngineerCraftEvent(JsonParser.parseString(json).getAsJsonObject());
    }
}
