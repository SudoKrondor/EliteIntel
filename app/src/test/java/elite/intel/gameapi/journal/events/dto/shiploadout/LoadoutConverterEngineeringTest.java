package elite.intel.gameapi.journal.events.dto.shiploadout;

import com.google.gson.JsonParser;
import elite.intel.gameapi.journal.events.LoadoutEvent;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** The engineering a journal Loadout carries survives into the stored loadout: grade, stock values, text values. */
class LoadoutConverterEngineeringTest {

    private static final String LOADOUT = """
            { "timestamp":"2026-12-06T04:47:28Z", "event":"Loadout", "Ship":"federation_corvette", "ShipID":37,
              "ShipName":"grayKillZ", "ShipIdent":"GK-01", "HullValue":1, "ModulesValue":1, "HullHealth":1.0,
              "UnladenMass":1000.0, "CargoCapacity":16, "MaxJumpRange":30.259192,
              "FuelCapacity":{ "Main":32.0, "Reserve":1.13 }, "Rebuy":1,
              "Modules":[ { "Slot":"LargeHardpoint1", "Item":"hpt_beamlaser_gimbal_large", "On":true, "Priority":0,
                "Health":1.0, "Value":1,
                "Engineering":{ "Engineer":"Broo Tarquin", "EngineerID":300030, "BlueprintID":128673493,
                  "BlueprintName":"Weapon_LongRange", "Level":5, "Quality":1.0,
                  "ExperimentalEffect":"special_weapon_damage", "ExperimentalEffect_Localised":"Oversized",
                  "Modifiers":[
                    { "Label":"DamageFalloffRange", "Value":6000.0, "OriginalValue":3000.0, "LessIsGood":0 },
                    { "Label":"DamageType", "ValueStr":"$Kinetic;", "ValueStr_Localised":"Kinetic" } ] } } ] }
            """;

    @Test
    void keepsGradeStockValueAndTextValue() {
        LoadoutEvent event = new LoadoutEvent(JsonParser.parseString(LOADOUT).getAsJsonObject());
        EngineeringDto engineering = LoadoutConverter.toShipLoadOutDto(event).getModules().getFirst().getEngineering();

        assertEquals(5, engineering.getLevel());
        assertEquals("Long Range Weapon", BlueprintNames.readable(engineering.getBlueprintName()));
        ModifierDto range = engineering.getModifiers().get(0);
        assertEquals("Damage Falloff Start 6000 (+100%)", BlueprintNames.modifierWithValue(range));
        ModifierDto type = engineering.getModifiers().get(1);
        assertEquals("Damage Type Kinetic", BlueprintNames.modifierWithValue(type));
    }
}
