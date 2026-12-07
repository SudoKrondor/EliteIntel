package elite.intel.gameapi.journal.events.dto.shiploadout;

import java.math.BigDecimal;
import java.util.Locale;
import java.util.Map;

import static java.util.Map.entry;

/**
 * The English name the engineers' screen gives a blueprint, from the game's code: "Long Range Weapon" for
 * {@code Weapon_LongRange}, "Increased FSD Range" for {@code FSD_LongRange}.
 * <p>
 * WHY a table: unlike modules and experimental effects, the journal never gives a blueprint a localised name, and the
 * title-cased code ("Weapon Longrange") was handed to the model as it stood. Takes the code raw or as stored (title
 * cased, words split by spaces); a blueprint this table does not know keeps its code's words.
 * <p>
 * Also names a blueprint's modifiers ({@link #modifier}), whose stored labels have lost their word breaks
 * ("Damagepersecond").
 */
public final class BlueprintNames {

    private static final Map<String, String> NAMES = Map.ofEntries(
            // Weapons
            entry("weapon_efficient", "Efficient Weapon"),
            entry("weapon_focused", "Focused Weapon"),
            entry("weapon_highcapacity", "High Capacity Magazine"),
            entry("weapon_lightweight", "Lightweight Mount"),
            entry("weapon_longrange", "Long Range Weapon"),
            entry("weapon_overcharged", "Overcharged Weapon"),
            entry("weapon_rapidfire", "Rapid Fire Modification"),
            entry("weapon_shortrange", "Short Range Blaster"),
            entry("weapon_sturdy", "Sturdy Mount"),
            // Core internals
            entry("armour_advanced", "Lightweight Armour"),
            entry("armour_explosive", "Blast Resistant Armour"),
            entry("armour_heavyduty", "Heavy Duty Armour"),
            entry("armour_kinetic", "Kinetic Resistant Armour"),
            entry("armour_thermic", "Thermal Resistant Armour"),
            entry("powerplant_armoured", "Armoured Power Plant"),
            entry("powerplant_boosted", "Overcharged Power Plant"),
            entry("powerplant_stealth", "Low Emissions Power Plant"),
            entry("engine_dirty", "Dirty Drive Tuning"),
            entry("engine_reinforced", "Drive Strengthening"),
            entry("engine_tuned", "Clean Drive Tuning"),
            entry("fsd_fastboot", "Faster FSD Boot Sequence"),
            entry("fsd_longrange", "Increased FSD Range"),
            entry("fsd_shielded", "Shielded FSD"),
            entry("powerdistributor_highcapacity", "High Capacity Distributor"),
            entry("powerdistributor_highfrequency", "Charge Enhanced Distributor"),
            entry("powerdistributor_priorityengines", "Engine Focused Distributor"),
            entry("powerdistributor_prioritysystems", "System Focused Distributor"),
            entry("powerdistributor_priorityweapons", "Weapon Focused Distributor"),
            entry("powerdistributor_shielded", "Shielded Distributor"),
            entry("lifesupport_lightweight", "Lightweight Life Support"),
            entry("lifesupport_reinforced", "Reinforced Life Support"),
            entry("lifesupport_shielded", "Shielded Life Support"),
            entry("sensor_expanded", "Expanded Probe Scanning Radius"),
            entry("sensor_fastscan", "Fast Scanner"),
            entry("sensor_lightweight", "Lightweight Scanner"),
            entry("sensor_longrange", "Long Range Scanner"),
            entry("sensor_wideangle", "Wide Angle Scanner"),
            // Optional internals
            entry("shieldgenerator_kinetic", "Kinetic Resistant Shields"),
            entry("shieldgenerator_optimised", "Enhanced Low Power Shields"),
            entry("shieldgenerator_reinforced", "Reinforced Shields"),
            entry("shieldgenerator_thermic", "Thermal Resistant Shields"),
            entry("shieldcellbank_rapid", "Rapid Charge Shield Cell Bank"),
            entry("shieldcellbank_specialised", "Specialised Shield Cell Bank"),
            entry("hullreinforcement_advanced", "Lightweight Hull Reinforcement"),
            entry("hullreinforcement_explosive", "Blast Resistant Hull Reinforcement"),
            entry("hullreinforcement_heavyduty", "Heavy Duty Hull Reinforcement"),
            entry("hullreinforcement_kinetic", "Kinetic Resistant Hull Reinforcement"),
            entry("hullreinforcement_thermic", "Thermal Resistant Hull Reinforcement"),
            entry("fsdinterdictor_expanded", "Expanded FSD Interdictor Capture Arc"),
            entry("fsdinterdictor_longrange", "Long Range FSD Interdictor"),
            entry("fuelscoop_shielded", "Shielded Fuel Scoop"),
            entry("refineries_shielded", "Shielded Refinery"),
            entry("cargorack_increasedcapacity", "Increased Capacity Cargo Rack"),
            entry("collectionlimpet_lightweight", "Lightweight Collector Limpet Controller"),
            entry("collectionlimpet_reinforced", "Reinforced Collector Limpet Controller"),
            entry("collectionlimpet_shielded", "Shielded Collector Limpet Controller"),
            entry("fueltransferlimpet_lightweight", "Lightweight Fuel Transfer Limpet Controller"),
            entry("hatchbreakerlimpet_lightweight", "Lightweight Hatch Breaker Limpet Controller"),
            entry("prospectinglimpet_lightweight", "Lightweight Prospector Limpet Controller"),
            entry("prospectinglimpet_longrange", "Long Range Prospector Limpet Controller"),
            // Utilities
            entry("shieldbooster_explosive", "Blast Resistant Shield Booster"),
            entry("shieldbooster_heavyduty", "Heavy Duty Shield Booster"),
            entry("shieldbooster_kinetic", "Kinetic Resistant Shield Booster"),
            entry("shieldbooster_resistive", "Resistance Augmented Shield Booster"),
            entry("shieldbooster_thermic", "Thermal Resistant Shield Booster"),
            entry("misc_chaffcapacity", "Ammo Capacity"),
            entry("misc_heatsinkcapacity", "Ammo Capacity"),
            entry("misc_pointdefensecapacity", "Ammo Capacity"),
            entry("misc_lightweight", "Lightweight"),
            entry("misc_reinforced", "Reinforced"),
            entry("misc_shielded", "Shielded"),
            entry("ecm_lightweight", "Lightweight ECM"),
            entry("ecm_reinforced", "Reinforced ECM"),
            entry("ecm_shielded", "Shielded ECM"),
            entry("heatsinklauncher_lightweight", "Lightweight Heat Sink Launcher"),
            entry("kwscanner_fastscan", "Fast Scanner"),
            entry("kwscanner_longrange", "Long Range Scanner"),
            entry("kwscanner_wideangle", "Wide Angle Scanner"),
            entry("cargoscanner_fastscan", "Fast Scanner"),
            entry("cargoscanner_longrange", "Long Range Scanner"),
            entry("cargoscanner_wideangle", "Wide Angle Scanner"),
            entry("fsdwakescanner_fastscan", "Fast Scanner"),
            entry("fsdwakescanner_longrange", "Long Range Scanner"),
            entry("fsdwakescanner_wideangle", "Wide Angle Scanner"));

    /**
     * Modifier label, lower-cased with every separator removed, to the name the outfitting screen shows. Every label
     * in 2017-2026 journals, plus the mass bounds the shield generator and thrusters also carry.
     */
    private static final Map<String, String> MODIFIERS = Map.ofEntries(
            entry("ammoclipsize", "Ammo Clip Size"),
            entry("ammomaximum", "Ammo Maximum"),
            entry("armourpenetration", "Armour Piercing"),
            entry("boottime", "Boot Time"),
            entry("brokenregenrate", "Broken Regen Rate"),
            entry("cargocapacity", "Cargo Capacity"),
            entry("dsspatchradius", "Probe Radius"),
            entry("damage", "Damage"),
            entry("damagefalloffrange", "Damage Falloff Start"),
            entry("damagepersecond", "Damage Per Second"),
            entry("damagetype", "Damage Type"),
            entry("defencemodifierhealthaddition", "Hull Reinforcement"),
            entry("defencemodifierhealthmultiplier", "Hull Boost"),
            entry("defencemodifiershieldmultiplier", "Shield Boost"),
            entry("distributordraw", "Distributor Draw"),
            entry("energyperregen", "Energy Per Regen"),
            entry("engineheatrate", "Thermal Load"),
            entry("engineoptperformance", "Optimal Multiplier"),
            entry("engineoptimalmass", "Optimal Mass"),
            entry("engineminimummass", "Minimum Mass"),
            entry("enginemaximummass", "Maximum Mass"),
            entry("enginescapacity", "Engines Capacity"),
            entry("enginesrecharge", "Engines Recharge"),
            entry("explosiveresistance", "Explosive Resistance"),
            entry("fsdheatrate", "Thermal Load"),
            entry("fsdinterdictorfacinglimit", "Facing Limit"),
            entry("fsdinterdictorrange", "Range"),
            entry("fsdoptimalmass", "Optimal Mass"),
            entry("heatefficiency", "Heat Efficiency"),
            entry("integrity", "Integrity"),
            entry("jitter", "Jitter"),
            entry("kineticresistance", "Kinetic Resistance"),
            entry("mass", "Mass"),
            entry("maxfuelperjump", "Max Fuel Per Jump"),
            entry("maximumrange", "Maximum Range"),
            entry("powercapacity", "Power Capacity"),
            entry("powerdraw", "Power Draw"),
            entry("range", "Range"),
            entry("rateoffire", "Rate Of Fire"),
            entry("regenrate", "Regen Rate"),
            entry("reloadtime", "Reload Time"),
            entry("sensortargetscanangle", "Scan Angle"),
            entry("shieldbankheat", "Thermal Load"),
            entry("shieldbankreinforcement", "Shield Reinforcement"),
            entry("shieldbankspinup", "Spin-Up Time"),
            entry("shieldgenoptimalmass", "Optimal Mass"),
            entry("shieldgenminimummass", "Minimum Mass"),
            entry("shieldgenmaximummass", "Maximum Mass"),
            entry("shieldgenstrength", "Optimal Strength"),
            entry("shotspeed", "Shot Speed"),
            entry("systemscapacity", "Systems Capacity"),
            entry("systemsrecharge", "Systems Recharge"),
            entry("thermalload", "Thermal Load"),
            entry("thermicresistance", "Thermal Resistance"),
            entry("weaponscapacity", "Weapons Capacity"),
            entry("weaponsrecharge", "Weapons Recharge"),
            // A damage type the game writes as its own localisation key ("$Kinetic;").
            entry("kinetic", "Kinetic"),
            entry("thermic", "Thermal"),
            entry("explosive", "Explosive"),
            entry("absolute", "Absolute"));

    private BlueprintNames() {
    }

    /**
     * A modifier's name ("Damage Per Second" for {@code DamagePerSecond} or the stored {@code Damagepersecond}), or
     * the label as it came for one this table does not know; an empty string for a blank label.
     */
    public static String modifier(String label) {
        if (label == null || label.isBlank()) {
            return "";
        }
        String name = MODIFIERS.get(modifierKey(label));
        return name != null ? name : label.strip();
    }

    /**
     * The modifier with its value, for the model: "Damage Per Second 32.1 (+21%)", the change measured from the
     * stock value; "Damage Type Kinetic" for a text modifier. The change is left out when the stock value is unknown
     * or zero, and the value is rounded to two decimals with trailing zeros dropped.
     */
    public static String modifierWithValue(ModifierDto modifier) {
        String name = modifier(modifier.getLabel());
        if (modifier.getValueText() != null && !modifier.getValueText().isBlank()) {
            return name + " " + modifier.getValueText().strip();
        }
        StringBuilder sb = new StringBuilder(name).append(' ').append(number(modifier.getValue()));
        Float stock = modifier.getOriginalValue();
        if (stock != null && stock != 0f) {
            long change = Math.round((modifier.getValue() - stock) / Math.abs(stock) * 100.0);
            sb.append(" (").append(change >= 0 ? "+" : "").append(change).append("%)");
        }
        return sb.toString();
    }

    private static String number(float value) {
        return BigDecimal.valueOf(Math.round(value * 100.0) / 100.0).stripTrailingZeros().toPlainString();
    }

    /** Whether the table names this modifier label. */
    static boolean knowsModifier(String label) {
        return label != null && MODIFIERS.containsKey(modifierKey(label));
    }

    private static String modifierKey(String label) {
        return label.toLowerCase(Locale.ROOT).replaceAll("[\\s_$;]", "");
    }

    /** The blueprint's name, or an empty string for a blank code. */
    public static String readable(String blueprint) {
        if (blueprint == null || blueprint.isBlank()) {
            return "";
        }
        String key = String.join("_", blueprint.strip().toLowerCase(Locale.ROOT).split("[_\\s]+"));
        String name = NAMES.get(key);
        if (name != null) {
            return name;
        }
        StringBuilder fallback = new StringBuilder();
        for (String word : key.split("_")) {
            if (!fallback.isEmpty()) {
                fallback.append(' ');
            }
            fallback.append(Character.toUpperCase(word.charAt(0))).append(word.substring(1));
        }
        return fallback.toString();
    }
}
