package elite.intel.gameapi.weapons;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import elite.intel.gameapi.journal.events.LoadoutEvent;
import elite.intel.gameapi.journal.events.dto.shiploadout.LoadoutConverter;
import elite.intel.gameapi.journal.events.dto.shiploadout.ShipLoadOutDto;
import org.junit.jupiter.api.Test;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Objects;

import static org.junit.jupiter.api.Assertions.*;

class ShipDpsTest {

    /** A Loadout holding only these hardpoint modules, each a JSON object. */
    private static ShipLoadOutDto loadout(String... modules) {
        JsonObject event = JsonParser.parseString(
                "{\"timestamp\":\"2026-12-07T00:00:00Z\",\"event\":\"Loadout\",\"Ship\":\"krait_mkii\",\"Modules\":[" + String.join(",", modules) + "]}")
                .getAsJsonObject();
        return LoadoutConverter.toShipLoadOutDto(new LoadoutEvent(event));
    }

    private static String weapon(String slot, String item) {
        return "{\"Slot\":\"" + slot + "\",\"Item\":\"" + item + "\",\"On\":true,\"Health\":1.0}";
    }

    private static String engineered(String slot, String item, String blueprint, String effect, String modifiers) {
        String effectJson = effect == null ? "" : ",\"ExperimentalEffect\":\"" + effect + "\",\"ExperimentalEffect_Localised\":\"x\"";
        return "{\"Slot\":\"" + slot + "\",\"Item\":\"" + item + "\",\"On\":true,\"Health\":1.0,\"Engineering\":{"
                + "\"BlueprintName\":\"" + blueprint + "\",\"Level\":5" + effectJson + ",\"Modifiers\":[" + modifiers + "]}}";
    }

    /**
     * Every build in the fixture was read from the 2017-2026 journals and run through FrameShift Command's own
     * {@code shipReadings}; together they fit every weapon the journals show, stock and engineered. Elite-Intel must
     * give each the same total.
     */
    @Test
    void matchesFrameShiftOnEveryWeaponInTheJournals() throws Exception {
        try (BufferedReader in = new BufferedReader(new InputStreamReader(Objects.requireNonNull(
                getClass().getResourceAsStream("/ship-dps/frameshift-parity.jsonl")), StandardCharsets.UTF_8))) {
            List<String> lines = in.lines().filter(l -> !l.isBlank()).toList();
            assertEquals(46, lines.size());
            for (String line : lines) {
                JsonObject row = JsonParser.parseString(line).getAsJsonObject();
                ShipDps.Result result = ShipDps.of(LoadoutConverter.toShipLoadOutDto(
                        new LoadoutEvent(row.getAsJsonObject("loadout"))));
                assertTrue(result.complete(), () -> "unknown weapon in " + line);
                // FrameShift counts a mining tool's mining figure, which Elite-Intel counts as zero. The fixture's
                // mining tools are all stock, so add back the stock figure FrameShift used for each.
                double miningFigures = result.weapons().stream()
                        .filter(w -> w.source() == ShipDps.Source.NO_SHIP_DAMAGE)
                        .mapToDouble(w -> WeaponStats.of(w.item()).map(ShipDps::stockDps).orElseThrow())
                        .sum();
                // The journal's figures are floats; FrameShift reads them as doubles.
                assertEquals(row.get("frameshiftDps").getAsDouble(), result.total() + miningFigures, 0.05, line);
            }
        }
    }

    @Test
    void stockWeaponsComeFromTheTable() {
        ShipDps.Result result = ShipDps.of(loadout(
                weapon("SmallHardpoint3", "hpt_multicannon_fixed_small"),
                weapon("SmallHardpoint1", "hpt_beamlaser_fixed_small")));

        assertTrue(result.complete());
        assertEquals(2, result.weapons().size());
        assertTrue(result.weapons().stream().allMatch(w -> w.source() == ShipDps.Source.STOCK));
        // Multi-cannon 1.12 every 0.13 s; small fixed beam 9.8 per second.
        double multicannon = 1.12 / 0.13;
        assertEquals(multicannon + 9.8, result.total(), 0.01);
    }

    @Test
    void anEngineeredWeaponUsesTheJournalsDamagePerSecond() {
        ShipDps.Result result = ShipDps.of(loadout(engineered("LargeHardpoint1", "hpt_pulselaser_turret_large",
                "Weapon_Overcharged", null,
                "{\"Label\":\"DamagePerSecond\",\"Value\":20.5,\"OriginalValue\":13.6},"
                        + "{\"Label\":\"Damage\",\"Value\":5.1,\"OriginalValue\":3.4}")));

        assertEquals(ShipDps.Source.JOURNAL, result.weapons().getFirst().source());
        assertEquals(20.5, result.total(), 0.001);
    }

    @Test
    void engineeringThatLeavesDamageAloneKeepsTheStockFigure() {
        ShipDps.Result result = ShipDps.of(loadout(engineered("SmallHardpoint3", "hpt_multicannon_fixed_small",
                "Weapon_LongRange", "special_thermal_vent",
                "{\"Label\":\"MaximumRange\",\"Value\":5000,\"OriginalValue\":3000}")));

        assertTrue(result.complete());
        assertEquals(ShipDps.Source.STOCK, result.weapons().getFirst().source());
        assertEquals(1.12 / 0.13, result.total(), 0.01);
    }

    /** Inertial Impact adds half again to damage, but on Long Range the journal lists no new damage figures. */
    @Test
    void anEffectThatChangesDamageUnseenMakesTheWeaponUnknown() {
        ShipDps.Result result = ShipDps.of(loadout(
                engineered("LargeHardpoint1", "hpt_pulselaserburst_turret_large", "Weapon_LongRange",
                        "special_distortion_field", "{\"Label\":\"MaximumRange\",\"Value\":5988,\"OriginalValue\":3000}"),
                weapon("SmallHardpoint1", "hpt_beamlaser_fixed_small")));

        assertFalse(result.complete());
        assertEquals(1, result.unknown().size());
        assertEquals(9.8, result.total(), 0.01, "the known weapons still add up");
    }

    /** A loadout stored before the effect's code was kept names the effect only; it cannot be checked. */
    @Test
    void anEffectStoredByNameOnlyMakesTheWeaponUnknown() {
        ShipLoadOutDto stored = loadout(engineered("SmallHardpoint3", "hpt_multicannon_fixed_small",
                "Weapon_LongRange", "special_thermal_vent", "{\"Label\":\"MaximumRange\",\"Value\":5000,\"OriginalValue\":3000}"));
        stored.getModules().getFirst().getEngineering().setExperimentalEffect(null);

        assertFalse(ShipDps.of(stored).complete());
    }

    @Test
    void damageChangedWithoutDamagePerSecondIsUnknown() {
        ShipDps.Result result = ShipDps.of(loadout(engineered("LargeHardpoint1", "hpt_pulselaser_turret_large",
                "Weapon_Overcharged", null, "{\"Label\":\"Damage\",\"Value\":5.1,\"OriginalValue\":3.4}")));

        assertFalse(result.complete());
    }

    /** No mining tool damages a ship; FrameShift gives a ship with a mining laser no total at all. */
    @Test
    void miningToolsDoNoDamageToShips() {
        ShipDps.Result result = ShipDps.of(loadout(
                weapon("SmallHardpoint1", "hpt_mininglaser_fixed_small"),
                weapon("SmallHardpoint3", "hpt_mining_abrblstr_turret_small"),
                weapon("MediumHardpoint2", "hpt_mining_seismchrgwarhd_fixed_medium"),
                weapon("MediumHardpoint3", "Hpt_Mining_SubSurfDispMisle_Turret_Medium"),
                weapon("LargeHardpoint1", "hpt_miningtoolv2_fixed_large"),
                engineered("MediumHardpoint1", "Hpt_MiningLaser_Turret_Medium", "Weapon_Overcharged", null,
                        "{\"Label\":\"DamagePerSecond\",\"Value\":6.0,\"OriginalValue\":4.0}"),
                weapon("SmallHardpoint2", "hpt_beamlaser_fixed_small")));

        assertTrue(result.complete());
        assertEquals(9.8, result.total(), 0.01);
        assertEquals(6, result.weapons().stream().filter(w -> w.source() == ShipDps.Source.NO_SHIP_DAMAGE).count());
    }

    /** The Powerplay Mining Lance mines and fights: it counts as a beam. */
    @Test
    void theMiningLanceIsABeam() {
        ShipDps.Result result = ShipDps.of(loadout(weapon("SmallHardpoint1", "hpt_mininglaser_fixed_small_advanced")));

        assertEquals(ShipDps.Source.STOCK, result.weapons().getFirst().source());
        assertEquals(8.0, result.total(), 0.001);
    }

    @Test
    void utilitiesOffAndDestroyedWeaponsDoNotCount() {
        ShipDps.Result result = ShipDps.of(loadout(
                "{\"Slot\":\"TinyHardpoint1\",\"Item\":\"hpt_shieldbooster_size0_class5\",\"On\":true,\"Health\":1.0}",
                "{\"Slot\":\"SmallHardpoint1\",\"Item\":\"hpt_beamlaser_fixed_small\",\"On\":false,\"Health\":1.0}",
                "{\"Slot\":\"SmallHardpoint2\",\"Item\":\"hpt_beamlaser_fixed_small\",\"On\":true,\"Health\":0.0}",
                "{\"Slot\":\"Armour\",\"Item\":\"krait_mkii_armour_grade1\",\"On\":true,\"Health\":1.0}"));

        assertTrue(result.weapons().isEmpty());
        assertTrue(result.complete());
        assertEquals(0, result.total());
    }

    @Test
    void anUnknownWeaponCodeIsUnknown() {
        ShipDps.Result result = ShipDps.of(loadout(weapon("SmallHardpoint1", "hpt_not_a_weapon_small")));

        assertFalse(result.complete());
        assertEquals(ShipDps.Source.UNKNOWN, result.weapons().getFirst().source());
    }

    @Test
    void noLoadoutIsNoWeapons() {
        ShipDps.Result result = ShipDps.of(null);

        assertTrue(result.weapons().isEmpty());
        assertTrue(result.complete());
    }

    @Test
    void burstAndRoundsEnterTheFormula() {
        WeaponStats.Stats burst = new WeaponStats.Stats("x", 2.0, 0.5, 3, 15.0, 2, null, false);
        // 2 damage x 2 rounds x 3 shots every 0.5 + 2/15 seconds.
        assertEquals(12.0 / (0.5 + 2.0 / 15), ShipDps.stockDps(burst), 1e-9);

        WeaponStats.Stats rail = new WeaponStats.Stats("y", 23.0, 0.6, null, null, null, 1.0, false);
        assertEquals(23.0 / 1.6, ShipDps.stockDps(rail), 1e-9);

        WeaponStats.Stats noBurstRate = new WeaponStats.Stats("z", 2.0, 0.5, 3, null, null, null, false);
        assertNull(ShipDps.stockDps(noBurstRate));
    }

    @Test
    void knowsWhichEffectsChangeDamage() {
        assertTrue(WeaponStats.changesDps("special_distortion_field"));
        assertTrue(WeaponStats.changesDps("Special_Weapon_Damage"));
        assertFalse(WeaponStats.changesDps("special_thermal_vent"));
        assertFalse(WeaponStats.changesDps(null));
    }
}
