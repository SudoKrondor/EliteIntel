package elite.intel.gameapi.journal.events.dto.shiploadout;

import elite.intel.util.StringUtls;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ModuleNamesTest {

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
            "int_fuelscoop_size4_class5                     | Fuel Scoop 4A",
            "int_detailedsurfacescanner_tiny                | Detailed Surface Scanner",
            "int_hyperdrive_size5_class5                    | Frame Shift Drive 5A",
            "int_hyperdrive_overcharge_size8_class5_overchargebooster_mkii | Frame Shift Drive (SCO) 8A",
            "int_engine_size2_class1                        | Thrusters 2E",
            "int_cargorack_size5_class1                     | Cargo Rack 5E",
            "int_shieldgenerator_size6_class3_fast          | Bi-Weave Shield Generator 6C",
            "int_shieldgenerator_size5_class5_strong        | Prismatic Shield Generator 5A",
            "int_dockingcomputer_advanced                   | Advanced Docking Computer",
            "int_guardianfsdbooster_size2                   | Guardian FSD Booster",
            "int_passengercabin_size4_class3                | First Class Passenger Cabin, size 4",
            "int_mkiilargebuggybay_size4_class3_free        | Mk II Large Planetary Vehicle Hangar 4C",
            "hpt_beamlaser_gimbal_large                     | Beam Laser (gimballed, large)",
            "hpt_multicannon_gimbal_huge                    | Multi-Cannon (gimballed, huge)",
            "hpt_multicannon_fixed_medium_advanced          | Advanced Multi-Cannon (fixed, medium)",
            "hpt_mininglaser_fixed_small_advanced           | Mining Lance (fixed, small)",
            "Hpt_MiningLaser_Turret_Medium                  | Mining Laser (turreted, medium)",
            "hpt_atmulticannon_turret_large_v2              | Enhanced AX Multi-Cannon (turreted, large)",
            "hpt_slugshot_gimbal_small                      | Fragment Cannon (gimballed, small)",
            "hpt_mining_abrblstr_fixed_small                | Abrasion Blaster (fixed, small)",
            "hpt_shieldbooster_size0_class5                 | Shield Booster 0A",
            "hpt_miningtoolv2_fixed_large                   | Mining Volley Repeater (fixed, large)",
            "int_largecargorack_size7_class1                | Mk II Cargo Rack 7E",
            "int_mkiiagileboost_engine_size5_class5         | Thrusters 5A",
            "hpt_mkiiplasmashockautocannon_fixed_large      | Mk II Plasma Shock Accelerator (fixed, large)",
            "hpt_xenoscanner_advanced_tiny                  | Pulse Wave Xeno Scanner",
            "hpt_xenoscannermk2_basic_tiny                  | Enhanced Xeno Scanner",
            "hpt_atdumbfiremissile_fixed_large_v2           | Enhanced AX Missile Rack (fixed, large)",
            "hpt_antiunknownshutdown_tiny_v2                | Thargoid Pulse Neutraliser",
            "int_mkii_passengercabin_size3_class1           | Mk II Economy Class Passenger Cabin, size 3",
            "hpt_plasmapointdefence_turret_tiny             | Point Defence",
            "hpt_heatsinklauncher_turret_tiny               | Heat Sink Launcher",
            "federation_corvette_armour_grade3              | Military Grade Composite",
            "krait_light_armour_reactive                    | Reactive Surface Composite",
    })
    void namesTheModuleAsTheGameShowsIt(String code, String name) {
        assertEquals(name, ModuleNames.readable(code));
    }

    @Test
    void readsTheStoredTitleCasedSpellingTheSame() {
        // LoadoutConverter stores items through toReadableModuleName; the name must come out of either form.
        String stored = StringUtls.toReadableModuleName("Int_FuelScoop_Size4_Class5");
        assertEquals("Int Fuelscoop Size4 Class5", stored);
        assertEquals("Fuel Scoop 4A", ModuleNames.readable(stored));
        assertEquals("Detailed Surface Scanner", ModuleNames.readable("Int Detailedsurfacescanner Tiny"));
    }

    @Test
    void keepsAnUnknownModulesOwnWordsWithoutItsPrefix() {
        assertEquals("Somenewmodule 3A", ModuleNames.readable("int_somenewmodule_size3_class5"));
    }

    @Test
    void theKindLeavesOutRatingMountAndSize() {
        assertEquals("Frame Shift Drive", ModuleNames.kind("int_hyperdrive_size5_class5"));
        assertEquals("Beam Laser", ModuleNames.kind("Hpt Beamlaser Gimbal Large"));
        assertEquals("Bi-Weave Shield Generator", ModuleNames.kind("int_shieldgenerator_size5_class5_fast"));
        assertEquals("", ModuleNames.kind(" "));
    }

    @Test
    void anEmptyCodeHasNoName() {
        assertEquals("", ModuleNames.readable(null));
        assertEquals("", ModuleNames.readable("  "));
    }
}
