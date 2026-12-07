package elite.intel.gameapi.weapons;

import elite.intel.gameapi.journal.events.dto.shiploadout.EngineeringDto;
import elite.intel.gameapi.journal.events.dto.shiploadout.ModifierDto;
import elite.intel.gameapi.journal.events.dto.shiploadout.ModuleDto;
import elite.intel.gameapi.journal.events.dto.shiploadout.ShipLoadOutDto;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * The raw damage per second of the ship being flown: every fitted weapon firing at once, before the target's
 * resistances - the "DPS" Coriolis, EDSY and FrameShift Command show. See docs/SHIP_DPS.md.
 * <p>
 * Ported from FrameShift's {@code weaponDps} so a build gives the same figure in both apps, with one difference: a
 * mining tool counts as zero. Its damage figure in the data measures mining, not combat: in the game no mining tool
 * damages a ship (an abrasion blaster only breaks off surface deposits, a charge must sit in an asteroid's fissure).
 * Coriolis and FrameShift count that figure. The Mining Lance, the Powerplay laser that also fights, counts as the
 * beam it is.
 */
public final class ShipDps {

    /** Where a weapon's figure came from. */
    public enum Source {
        /** The journal's own {@code DamagePerSecond}, after engineering changed it. */
        JOURNAL,
        /** Worked out from the stock figures in {@link WeaponStats}. */
        STOCK,
        /** A mining tool: it does no damage to ships, so it counts as zero. */
        NO_SHIP_DAMAGE,
        /** Cannot be told from the build. */
        UNKNOWN
    }

    /** One counted weapon: its slot and item as stored, and its DPS, null when {@link Source#UNKNOWN}. */
    public record WeaponDps(String slot, String item, Double dps, Source source) {
    }

    /**
     * Every counted weapon, and the sum of the known ones. {@code complete} is false when any is unknown; the total
     * then leaves those out.
     */
    public record Result(List<WeaponDps> weapons, double total, boolean complete) {

        /** The weapons whose DPS could not be told. */
        public List<WeaponDps> unknown() {
            return weapons.stream().filter(w -> w.source() == Source.UNKNOWN).toList();
        }
    }

    private static final Pattern HARDPOINT = Pattern.compile("^(small|medium|large|huge)hardpoint.*");

    /*
     * Modifier labels, in the stored spelling with separators removed. A journal that lists damage or rate of fire
     * without DamagePerSecond breaks what the 2017-2026 journals always did; the stock figure is then wrong, so the
     * weapon is unknown.
     */
    private static final String DPS_LABEL = "damagepersecond";
    private static final List<String> RATE_LABELS = List.of("damage", "rateoffire", "burstrateoffire");

    private ShipDps() {
    }

    public static Result of(ShipLoadOutDto loadout) {
        List<WeaponDps> weapons = new ArrayList<>();
        if (loadout != null && loadout.getModules() != null) {
            for (ModuleDto module : loadout.getModules()) {
                if (counts(module)) {
                    weapons.add(weapon(module));
                }
            }
        }
        double total = 0;
        boolean complete = true;
        for (WeaponDps weapon : weapons) {
            if (weapon.dps() == null) {
                complete = false;
            } else {
                total += weapon.dps();
            }
        }
        return new Result(List.copyOf(weapons), total, complete);
    }

    /**
     * A module in a weapon hardpoint, switched on and not destroyed. Utility mounts sit in "Tinyhardpoint" slots
     * and never count.
     */
    private static boolean counts(ModuleDto module) {
        if (module.getSlot() == null || module.getItem() == null || module.getItem().isBlank()) {
            return false;
        }
        String slot = key(module.getSlot());
        return HARDPOINT.matcher(slot).matches() && module.isOn() && module.getHealthPercentage() > 0f;
    }

    private static WeaponDps weapon(ModuleDto module) {
        if (isMiningTool(module.getItem())) {
            return new WeaponDps(module.getSlot(), module.getItem(), 0.0, Source.NO_SHIP_DAMAGE);
        }
        EngineeringDto engineering = module.getEngineering();
        if (engineering != null) {
            List<ModifierDto> modifiers = engineering.getModifiers();
            if (modifiers == null) {
                return unknown(module);
            }
            List<ModifierDto> dps = modifiers.stream().filter(m -> DPS_LABEL.equals(key(m.getLabel()))).toList();
            if (dps.size() > 1 || (dps.size() == 1 && !usable(dps.getFirst().getValue()))) {
                return unknown(module);
            }
            if (dps.size() == 1) {
                return new WeaponDps(module.getSlot(), module.getItem(), (double) dps.getFirst().getValue(), Source.JOURNAL);
            }
            if (modifiers.stream().anyMatch(m -> RATE_LABELS.contains(key(m.getLabel())))) {
                return unknown(module);
            }
            // The journal lists only what the blueprint changes: an experimental effect that changes damage or rate
            // of fire on a blueprint that does not (Inertial Impact on Long Range) leaves no DamagePerSecond behind.
            // A loadout stored before the effect's code was kept has only its name, so it cannot be told either.
            String effect = engineering.getExperimentalEffect();
            boolean effectUnreadable = effect == null && engineering.getExperimentalEffectLocalised() != null
                    && !engineering.getExperimentalEffectLocalised().isBlank();
            if (effectUnreadable || WeaponStats.changesDps(effect)) {
                return unknown(module);
            }
        }
        Double stock = WeaponStats.of(module.getItem()).map(ShipDps::stockDps).orElse(null);
        return stock == null ? unknown(module) : new WeaponDps(module.getSlot(), module.getItem(), stock, Source.STOCK);
    }

    /**
     * FrameShift's formula: a beam deals its damage figure every second; any other weapon deals
     * {@code damage x rounds x burst} every {@code fireint + charge + burstGap} seconds. Null when a figure it needs
     * is missing or out of range.
     */
    static Double stockDps(WeaponStats.Stats stats) {
        if (!usable(stats.damage())) {
            return null;
        }
        if (stats.continuous()) {
            return stats.damage();
        }
        if (stats.fireint() == null || !usable(stats.fireint()) || stats.fireint() <= 0) {
            return null;
        }
        int burst = stats.burst() == null ? 1 : stats.burst();
        int rounds = stats.roundspershot() == null ? 1 : stats.roundspershot();
        double charge = stats.charge() == null ? 0 : stats.charge();
        if (burst < 1 || rounds < 1 || !usable(charge)) {
            return null;
        }
        double burstGap = 0;
        if (burst > 1) {
            // A burst weapon without a burst rate cannot be modelled.
            if (stats.burstrof() == null || !usable(stats.burstrof()) || stats.burstrof() <= 0) {
                return null;
            }
            burstGap = (burst - 1) / stats.burstrof();
        }
        return stats.damage() * rounds * burst / (stats.fireint() + charge + burstGap);
    }

    /**
     * A mining tool - mining laser, abrasion blaster, seismic charge launcher, sub-surface displacement missile,
     * mining volley repeater - which does no damage to ships however it is engineered. Every one's code starts
     * "hpt_mining". Not the Mining Lance ({@code hpt_mininglaser_fixed_small_advanced}), which does.
     */
    static boolean isMiningTool(String item) {
        String key = key(item);
        return key.startsWith("hptmining") && !key.equals("hptmininglaserfixedsmalladvanced");
    }

    private static boolean usable(double value) {
        return Double.isFinite(value) && value >= 0;
    }

    private static WeaponDps unknown(ModuleDto module) {
        return new WeaponDps(module.getSlot(), module.getItem(), null, Source.UNKNOWN);
    }

    /** A slot or label in any spelling: "LargeHardpoint1", "Largehardpoint1", "Damage Per Second". */
    private static String key(String value) {
        return value == null ? "" : value.toLowerCase(Locale.ROOT).replaceAll("[\\s_]", "");
    }
}
