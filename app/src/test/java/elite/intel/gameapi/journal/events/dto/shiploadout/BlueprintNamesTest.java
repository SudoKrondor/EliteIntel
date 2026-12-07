package elite.intel.gameapi.journal.events.dto.shiploadout;

import elite.intel.util.StringUtls;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BlueprintNamesTest {

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
            "Weapon_LongRange                  | Long Range Weapon",
            "Weapon_RapidFire                  | Rapid Fire Modification",
            "FSD_LongRange                     | Increased FSD Range",
            "Engine_Dirty                      | Dirty Drive Tuning",
            "PowerDistributor_HighFrequency    | Charge Enhanced Distributor",
            "ShieldGenerator_Optimised         | Enhanced Low Power Shields",
            "ShieldBooster_HeavyDuty           | Heavy Duty Shield Booster",
            "Armour_Advanced                   | Lightweight Armour",
            "Misc_HeatSinkCapacity             | Ammo Capacity",
            "Sensor_Expanded                   | Expanded Probe Scanning Radius",
    })
    void namesTheBlueprintAsTheEngineersScreenShowsIt(String code, String name) {
        assertEquals(name, BlueprintNames.readable(code));
    }

    @Test
    void readsTheStoredTitleCasedSpellingTheSame() {
        String stored = StringUtls.toReadableModuleName("Weapon_LongRange");
        assertEquals("Weapon Longrange", stored);
        assertEquals("Long Range Weapon", BlueprintNames.readable(stored));
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
            "DamagePerSecond                   | Damage Per Second",
            "Damagepersecond                   | Damage Per Second",
            "MaxFuelPerJump                    | Max Fuel Per Jump",
            "DSS_PatchRadius                   | Probe Radius",
            "Dss Patchradius                   | Probe Radius",
            "DefenceModifierShieldMultiplier   | Shield Boost",
            "ThermicResistance                 | Thermal Resistance",
            "$Kinetic;                         | Kinetic",
    })
    void namesTheModifierAsTheOutfittingScreenShowsIt(String label, String name) {
        assertEquals(name, BlueprintNames.modifier(label));
    }

    /** Every modifier label in 2017-2026 journals, in the stored spelling the loadout query reads. */
    @Test
    void namesEveryModifierTheJournalsHoldFromItsStoredSpelling() {
        for (String label : List.of(
            "$Kinetic;",
            "$Thermic;",
            "AmmoClipSize",
            "AmmoMaximum",
            "ArmourPenetration",
            "BootTime",
            "BrokenRegenRate",
            "CargoCapacity",
            "DSS_PatchRadius",
            "Damage",
            "DamageFalloffRange",
            "DamagePerSecond",
            "DamageType",
            "DefenceModifierHealthAddition",
            "DefenceModifierHealthMultiplier",
            "DefenceModifierShieldMultiplier",
            "DistributorDraw",
            "EnergyPerRegen",
            "EngineHeatRate",
            "EngineOptPerformance",
            "EngineOptimalMass",
            "EnginesCapacity",
            "EnginesRecharge",
            "ExplosiveResistance",
            "FSDHeatRate",
            "FSDInterdictorFacingLimit",
            "FSDInterdictorRange",
            "FSDOptimalMass",
            "HeatEfficiency",
            "Integrity",
            "Jitter",
            "KineticResistance",
            "Mass",
            "MaxFuelPerJump",
            "MaximumRange",
            "PowerCapacity",
            "PowerDraw",
            "Range",
            "RateOfFire",
            "RegenRate",
            "ReloadTime",
            "SensorTargetScanAngle",
            "ShieldBankHeat",
            "ShieldBankReinforcement",
            "ShieldBankSpinUp",
            "ShieldGenOptimalMass",
            "ShieldGenStrength",
            "ShotSpeed",
            "SystemsCapacity",
            "SystemsRecharge",
            "ThermalLoad",
            "ThermicResistance",
            "WeaponsCapacity",
            "WeaponsRecharge")) {
            String stored = StringUtls.toReadableModuleName(label);
            assertTrue(BlueprintNames.knowsModifier(stored), label + " has no name");
        }
    }

    @Test
    void givesTheValueAndItsChangeFromStock() {
        assertEquals("Damage Per Second 32.1 (+21%)", BlueprintNames.modifierWithValue(modifier("Damagepersecond", 32.1f, 26.5f, null)));
        assertEquals("Mass 1.2 (-70%)", BlueprintNames.modifierWithValue(modifier("Mass", 1.2f, 4f, null)));
        assertEquals("Max Fuel Per Jump 8", BlueprintNames.modifierWithValue(modifier("Maxfuelperjump", 8f, null, null)));
        assertEquals("Kinetic 50", BlueprintNames.modifierWithValue(modifier("$kinetic;", 50f, 0f, null)));
        assertEquals("Damage Type Kinetic", BlueprintNames.modifierWithValue(modifier("Damagetype", 0f, 0f, "Kinetic")));
    }

    private static ModifierDto modifier(String label, float value, Float stock, String text) {
        ModifierDto dto = new ModifierDto();
        dto.setLabel(label);
        dto.setValue(value);
        dto.setOriginalValue(stock);
        dto.setValueText(text);
        return dto;
    }

    @Test
    void keepsAnUnknownModifierAsItCame() {
        assertEquals("Somethingnew", BlueprintNames.modifier("Somethingnew"));
        assertEquals("", BlueprintNames.modifier(null));
    }

    @Test
    void keepsAnUnknownBlueprintsOwnWords() {
        assertEquals("Decorative Green", BlueprintNames.readable("Decorative_Green"));
        assertEquals("", BlueprintNames.readable(null));
    }
}
