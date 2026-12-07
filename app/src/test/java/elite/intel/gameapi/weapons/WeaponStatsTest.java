package elite.intel.gameapi.weapons;

import elite.intel.util.StringUtls;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class WeaponStatsTest {

    /** Every weapon the 2017-2026 journal archive's Loadout events show in a hardpoint slot. */
    private static final List<String> ARCHIVE_WEAPONS = List.of(
            "hpt_atdumbfiremissile_fixed_large", "hpt_atdumbfiremissile_fixed_large_v2",
            "hpt_atdumbfiremissile_fixed_medium_v2", "hpt_atdumbfiremissile_turret_large",
            "hpt_atdumbfiremissile_turret_large_v2", "hpt_atmulticannon_fixed_medium",
            "hpt_atmulticannon_gimbal_large", "hpt_atmulticannon_gimbal_medium",
            "hpt_atmulticannon_turret_large_v2", "hpt_atmulticannon_turret_medium",
            "hpt_atmulticannon_turret_medium_v2", "hpt_basicmissilerack_fixed_large",
            "hpt_basicmissilerack_fixed_medium", "hpt_basicmissilerack_fixed_small",
            "hpt_beamlaser_fixed_huge", "hpt_beamlaser_fixed_large",
            "hpt_beamlaser_fixed_medium", "hpt_beamlaser_fixed_small",
            "hpt_beamlaser_gimbal_huge", "hpt_beamlaser_gimbal_large",
            "hpt_beamlaser_gimbal_medium", "hpt_beamlaser_gimbal_small",
            "hpt_beamlaser_turret_large", "hpt_beamlaser_turret_medium",
            "hpt_beamlaser_turret_small", "hpt_cannon_gimbal_large",
            "hpt_cannon_gimbal_medium", "hpt_cannon_turret_small",
            "hpt_dumbfiremissilerack_fixed_large", "hpt_dumbfiremissilerack_fixed_medium",
            "hpt_dumbfiremissilerack_fixed_medium_advanced", "hpt_dumbfiremissilerack_fixed_small",
            "hpt_dumbfiremissilerack_fixed_small_advanced", "hpt_flakmortar_fixed_medium",
            "hpt_flakmortar_turret_medium", "hpt_guardian_gausscannon_fixed_medium",
            "hpt_guardian_gausscannon_fixed_small", "hpt_guardian_plasmalauncher_fixed_large",
            "hpt_guardian_plasmalauncher_turret_small", "hpt_guardian_shardcannon_fixed_large",
            "hpt_guardian_shardcannon_fixed_medium", "hpt_guardian_shardcannon_turret_small",
            "hpt_minelauncher_fixed_medium", "hpt_minelauncher_fixed_small_impulse",
            "hpt_mining_abrblstr_fixed_small", "hpt_mining_abrblstr_turret_small",
            "hpt_mining_seismchrgwarhd_fixed_medium", "hpt_mining_seismchrgwarhd_turret_medium",
            "hpt_mining_subsurfdispmisle_fixed_medium", "hpt_mining_subsurfdispmisle_fixed_small",
            "hpt_mining_subsurfdispmisle_turret_medium", "hpt_mining_subsurfdispmisle_turret_small",
            "hpt_mininglaser_fixed_medium", "hpt_mininglaser_fixed_small",
            "hpt_mininglaser_turret_medium", "hpt_mininglaser_turret_small",
            "hpt_mkiiplasmashockautocannon_fixed_large", "hpt_multicannon_fixed_medium_advanced",
            "hpt_multicannon_fixed_small", "hpt_multicannon_gimbal_huge",
            "hpt_multicannon_gimbal_large", "hpt_multicannon_gimbal_medium",
            "hpt_multicannon_gimbal_small", "hpt_multicannon_turret_large",
            "hpt_multicannon_turret_medium", "hpt_multicannon_turret_small",
            "hpt_pulselaser_fixed_huge", "hpt_pulselaser_fixed_large",
            "hpt_pulselaser_fixed_small", "hpt_pulselaser_gimbal_large",
            "hpt_pulselaser_gimbal_medium", "hpt_pulselaser_gimbal_small",
            "hpt_pulselaser_turret_large", "hpt_pulselaser_turret_medium",
            "hpt_pulselaser_turret_small", "hpt_pulselaserburst_fixed_huge",
            "hpt_pulselaserburst_fixed_large", "hpt_pulselaserburst_fixed_medium",
            "hpt_pulselaserburst_fixed_small", "hpt_pulselaserburst_gimbal_huge",
            "hpt_pulselaserburst_gimbal_large", "hpt_pulselaserburst_gimbal_medium",
            "hpt_pulselaserburst_gimbal_small", "hpt_pulselaserburst_turret_large",
            "hpt_pulselaserburst_turret_medium", "hpt_pulselaserburst_turret_small",
            "hpt_railgun_fixed_small", "hpt_slugshot_fixed_medium",
            "hpt_slugshot_turret_small");

    @Test
    void knowsEveryWeaponTheJournalsHold() {
        for (String code : ARCHIVE_WEAPONS) {
            assertTrue(WeaponStats.of(code).isPresent(), code + " is not in the table");
        }
    }

    @Test
    void readsTheStoredTitleCasedSpellingTheSame() {
        String stored = StringUtls.toReadableModuleName("Hpt_BeamLaser_Gimbal_Large");
        assertEquals("Hpt Beamlaser Gimbal Large", stored);
        assertEquals(WeaponStats.of("hpt_beamlaser_gimbal_large"), WeaponStats.of(stored));
    }

    @Test
    void carriesTheFiguresEachKindOfWeaponNeeds() {
        WeaponStats.Stats beam = WeaponStats.of("hpt_beamlaser_gimbal_large").orElseThrow();
        assertTrue(beam.continuous());
        assertEquals(20.28, beam.damage());
        assertNull(beam.fireint());

        WeaponStats.Stats miningLaser = WeaponStats.of("hpt_mininglaser_fixed_small").orElseThrow();
        assertTrue(miningLaser.continuous(), "a mining laser is a beam too");

        WeaponStats.Stats burst = WeaponStats.of("hpt_pulselaserburst_fixed_small").orElseThrow();
        assertEquals(3, burst.burst());
        assertEquals(15.0, burst.burstrof());

        assertEquals(1.2, WeaponStats.of("hpt_railgun_fixed_small").orElseThrow().charge());
        assertEquals(12, WeaponStats.of("hpt_slugshot_fixed_small").orElseThrow().roundspershot());
        assertFalse(WeaponStats.of("hpt_slugshot_fixed_small").orElseThrow().continuous());
    }

    @Test
    void aJournalCodeNamesTheStockWeaponNotAPreEngineeredOne() {
        // coriolis-data also lists a pre-engineered Community Goal multi-cannon under this code.
        WeaponStats.Stats multiCannon = WeaponStats.of("hpt_multicannon_fixed_medium").orElseThrow();
        assertEquals(2.19, multiCannon.damage());
        assertEquals(0.14, multiCannon.fireint());
    }

    @Test
    void holdsOnlyWeaponsThatDoDamage() {
        assertEquals(160, WeaponStats.size());
        assertTrue(WeaponStats.of("hpt_shieldbooster_size0_class5").isEmpty());
        assertTrue(WeaponStats.of("hpt_not_a_weapon").isEmpty());
        assertTrue(WeaponStats.of(null).isEmpty());
    }
}
