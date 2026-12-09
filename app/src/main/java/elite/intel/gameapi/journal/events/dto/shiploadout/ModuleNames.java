package elite.intel.gameapi.journal.events.dto.shiploadout;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static java.util.Map.entry;

/**
 * The English name a commander knows a fitted module by, from the game's module code: "Fuel Scoop 4A" for
 * {@code int_fuelscoop_size4_class5}, "Beam Laser (gimballed, large)" for {@code hpt_beamlaser_gimbal_large}.
 * <p>
 * WHY: the {@code Loadout} event names modules only by code, and the title-cased code ("Int Fuelscoop Size4 Class5")
 * was handed to the model, which read it out as it stood. This is for what the model is given and what is spoken; the
 * stored item keeps the code's spelling, because other checks match on it ({@code FuelScoop}, the loadout query's
 * module search).
 * <p>
 * Takes the code in either spelling, raw ({@code int_fuelscoop_size4_class5}) or as stored ({@code Int Fuelscoop Size4
 * Class5}). A module this table does not know keeps its title-cased code words, without the {@code Int}/{@code Hpt}
 * prefix, rather than being given a name it may not have.
 * <p>
 * The names are the outfitting screen's full ones. The journal's own {@code _Localised} names, checked against
 * 2017-2026 journals, are the HUD's short labels ("FSD", "ECM", "AFM Unit") - worse to hear - but they settled
 * which module each newer code is.
 */
public final class ModuleNames {

    private static final Pattern SIZE = Pattern.compile("size(\\d+)");
    private static final Pattern CLASS = Pattern.compile("class(\\d+)");
    private static final Pattern ARMOUR_GRADE = Pattern.compile("grade(\\d)");

    /**
     * Words of the code that never change what the module is. Not "v2": on the AX weapons and the neutraliser it
     * names a different module (Enhanced AX Missile Rack, Thargoid Pulse Neutraliser).
     */
    private static final List<String> NOISE = List.of("free");

    private static final Map<String, String> MOUNTS = Map.of(
            "fixed", "fixed",
            "gimbal", "gimballed",
            "turret", "turreted");

    private static final List<String> HARDPOINT_SIZES = List.of("tiny", "small", "medium", "large", "huge");

    /** Rating letters by class number: class 5 is A, class 1 is E. */
    private static final String RATINGS = "EDCBA";

    private static final List<String> CABIN_CLASSES = List.of("Economy", "Business", "First", "Luxury");

    private static final List<String> ARMOUR_GRADES = List.of(
            "Lightweight Alloy", "Reinforced Alloy", "Military Grade Composite");

    /** Module kind (the code without prefix, mount, size and class) to its in-game name. */
    private static final Map<String, String> KINDS = Map.ofEntries(
            // Core internals
            entry("powerplant", "Power Plant"),
            entry("engine", "Thrusters"),
            entry("mkiiagileboost_engine", "Thrusters"),
            entry("hyperdrive", "Frame Shift Drive"),
            entry("hyperdrive_overcharge", "Frame Shift Drive (SCO)"),
            entry("lifesupport", "Life Support"),
            entry("powerdistributor", "Power Distributor"),
            entry("sensors", "Sensors"),
            entry("fueltank", "Fuel Tank"),
            entry("modularcargobaydoor", "Cargo Hatch"),
            entry("modularcargobaydoorfdl", "Cargo Hatch"),
            entry("planetapproachsuite", "Planetary Approach Suite"),
            entry("planetapproachsuite_advanced", "Advanced Planetary Approach Suite"),
            // Optional internals
            entry("fuelscoop", "Fuel Scoop"),
            entry("cargorack", "Cargo Rack"),
            entry("largecargorack", "Mk II Cargo Rack"),
            entry("corrosionproofcargorack", "Corrosion Resistant Cargo Rack"),
            entry("refinery", "Refinery"),
            entry("repairer", "Auto Field-Maintenance Unit"),
            entry("detailedsurfacescanner", "Detailed Surface Scanner"),
            entry("stellarbodydiscoveryscanner_standard", "Basic Discovery Scanner"),
            entry("stellarbodydiscoveryscanner_advanced", "Advanced Discovery Scanner"),
            entry("dockingcomputer_standard", "Standard Docking Computer"),
            entry("dockingcomputer_advanced", "Advanced Docking Computer"),
            entry("supercruiseassist", "Supercruise Assist"),
            entry("shieldgenerator", "Shield Generator"),
            entry("shieldgenerator_fast", "Bi-Weave Shield Generator"),
            entry("shieldgenerator_strong", "Prismatic Shield Generator"),
            entry("shieldcellbank", "Shield Cell Bank"),
            entry("hullreinforcement", "Hull Reinforcement Package"),
            entry("metaalloyhullreinforcement", "Meta Alloy Hull Reinforcement"),
            entry("modulereinforcement", "Module Reinforcement Package"),
            entry("guardianhullreinforcement", "Guardian Hull Reinforcement"),
            entry("guardianmodulereinforcement", "Guardian Module Reinforcement"),
            entry("guardianshieldreinforcement", "Guardian Shield Reinforcement"),
            entry("guardianfsdbooster", "Guardian FSD Booster"),
            entry("guardianpowerdistributor", "Guardian Hybrid Power Distributor"),
            entry("guardianpowerplant", "Guardian Hybrid Power Plant"),
            entry("fsdinterdictor", "Frame Shift Drive Interdictor"),
            entry("buggybay", "Planetary Vehicle Hangar"),
            entry("mkiilargebuggybay", "Mk II Large Planetary Vehicle Hangar"),
            entry("fighterbay", "Fighter Hangar"),
            entry("fighterbaymk2", "Fighter Hangar"),
            entry("passengercabin", "Passenger Cabin"),
            entry("mkii_passengercabin", "Mk II Passenger Cabin"),
            entry("expmodulestabiliser", "Experimental Weapon Stabiliser"),
            entry("dronecontrol_collection", "Collector Limpet Controller"),
            entry("dronecontrol_decontamination", "Decontamination Limpet Controller"),
            entry("dronecontrol_fueltransfer", "Fuel Transfer Limpet Controller"),
            entry("dronecontrol_prospector", "Prospector Limpet Controller"),
            entry("dronecontrol_recon", "Recon Limpet Controller"),
            entry("dronecontrol_repair", "Repair Limpet Controller"),
            entry("dronecontrol_resourcesiphon", "Hatch Breaker Limpet Controller"),
            entry("dronecontrol_unkvesselresearch", "Research Limpet Controller"),
            entry("multidronecontrol_mining", "Mining Multi-Limpet Controller"),
            entry("multidronecontrol_operations", "Operations Multi-Limpet Controller"),
            entry("multidronecontrol_rescue", "Rescue Multi-Limpet Controller"),
            entry("multidronecontrol_xeno", "Xeno Multi-Limpet Controller"),
            entry("multidronecontrol_universal", "Universal Multi-Limpet Controller"),
            // Weapons
            entry("beamlaser", "Beam Laser"),
            entry("pulselaser", "Pulse Laser"),
            entry("pulselaserburst", "Burst Laser"),
            entry("multicannon", "Multi-Cannon"),
            entry("multicannon_advanced", "Advanced Multi-Cannon"),
            entry("cannon", "Cannon"),
            entry("slugshot", "Fragment Cannon"),
            entry("railgun", "Rail Gun"),
            entry("plasmaaccelerator", "Plasma Accelerator"),
            entry("plasmaaccelerator_advanced", "Advanced Plasma Accelerator"),
            entry("plasmashockcannon", "Shock Cannon"),
            entry("mkiiplasmashockautocannon", "Mk II Plasma Shock Accelerator"),
            entry("plasmarepeater", "Plasma Repeater"),
            entry("dumbfiremissilerack", "Missile Rack"),
            entry("dumbfiremissilerack_advanced", "Advanced Missile Rack"),
            entry("dumbfiremissilerack_lasso", "Rocket Propelled FSD Disruptor"),
            entry("basicmissilerack", "Seeker Missile Rack"),
            entry("causticmissile", "Enzyme Missile Rack"),
            entry("torpedopylon", "Torpedo Pylon"),
            entry("advancedtorppylon", "Torpedo Pylon"),
            entry("human_extraction", "Extraction Missile"),
            entry("minelauncher", "Mine Launcher"),
            entry("minelauncher_impulse", "Shock Mine Launcher"),
            entry("flakmortar", "Remote Release Flak Launcher"),
            entry("atdumbfiremissile", "AX Missile Rack"),
            entry("atdumbfiremissile_v2", "Enhanced AX Missile Rack"),
            entry("atmulticannon", "AX Multi-Cannon"),
            entry("atmulticannon_v2", "Enhanced AX Multi-Cannon"),
            entry("atventdisruptorpylon", "Guardian Nanite Torpedo Pylon"),
            entry("guardian_gausscannon", "Guardian Gauss Cannon"),
            entry("guardian_plasmalauncher", "Guardian Plasma Charger"),
            entry("guardian_shardcannon", "Guardian Shard Cannon"),
            // Mining tools
            entry("mininglaser", "Mining Laser"),
            // The Powerplay laser that mines and also damages ships.
            entry("mininglaser_advanced", "Mining Lance"),
            entry("miningtoolv2", "Mining Volley Repeater"),
            entry("mining_abrblstr", "Abrasion Blaster"),
            entry("mining_seismchrgwarhd", "Seismic Charge Launcher"),
            entry("mining_subsurfdispmisle", "Sub-Surface Displacement Missile"),
            // Utilities
            entry("shieldbooster", "Shield Booster"),
            entry("heatsinklauncher", "Heat Sink Launcher"),
            entry("chafflauncher", "Chaff Launcher"),
            entry("electroniccountermeasure", "Electronic Countermeasure"),
            entry("plasmapointdefence", "Point Defence"),
            entry("causticsinklauncher", "Caustic Sink Launcher"),
            entry("antiunknownshutdown", "Shutdown Field Neutraliser"),
            entry("antiunknownshutdown_v2", "Thargoid Pulse Neutraliser"),
            entry("shipdatalinkscanner", "Data Link Scanner"),
            entry("cargoscanner", "Manifest Scanner"),
            entry("crimescanner", "Kill Warrant Scanner"),
            entry("cloudscanner", "Frame Shift Wake Scanner"),
            entry("mrascanner", "Pulse Wave Analyser"),
            entry("xenoscanner_basic", "Xeno Scanner"),
            entry("xenoscanner_advanced", "Pulse Wave Xeno Scanner"),
            entry("xenoscannermk2_basic", "Enhanced Xeno Scanner"));

    private ModuleNames() {
    }

    /**
     * The module's name, with its rating ("4A") or its mount and size ("gimballed, large") when the code gives
     * them; an empty string for a blank code.
     */
    public static String readable(String item) {
        if (item == null || item.isBlank()) {
            return "";
        }
        List<String> words = new ArrayList<>(List.of(item.strip().toLowerCase(Locale.ROOT).split("[_\\s]+")));
        if (words.contains("armour")) {
            return armour(words);
        }
        if (words.size() > 1 && (words.getFirst().equals("int") || words.getFirst().equals("hpt"))) {
            words.removeFirst();
        }

        Integer size = null;
        Integer moduleClass = null;
        String mount = null;
        String hardpointSize = null;
        List<String> kind = new ArrayList<>();
        for (String word : words) {
            Matcher sizeMatch = SIZE.matcher(word);
            Matcher classMatch = CLASS.matcher(word);
            if (sizeMatch.matches()) {
                size = Integer.parseInt(sizeMatch.group(1));
            } else if (classMatch.matches()) {
                moduleClass = Integer.parseInt(classMatch.group(1));
            } else if (MOUNTS.containsKey(word)) {
                mount = MOUNTS.get(word);
            } else if (HARDPOINT_SIZES.contains(word)) {
                hardpointSize = word;
            } else if (!NOISE.contains(word)) {
                kind.add(word);
            }
        }

        String name = name(kind);
        if (name.endsWith("Passenger Cabin") && moduleClass != null && moduleClass >= 1 && moduleClass <= CABIN_CLASSES.size()) {
            String mark = name.startsWith("Mk II") ? "Mk II " : "";
            return mark + CABIN_CLASSES.get(moduleClass - 1) + " Class Passenger Cabin" + (size == null ? "" : ", size " + size);
        }
        if (size != null && moduleClass != null && moduleClass >= 1 && moduleClass <= RATINGS.length()) {
            return name + " " + size + RATINGS.charAt(moduleClass - 1);
        }
        // A utility mount is always tiny, and the game's "turret" on a heat sink or point defence says nothing a
        // commander would say, so a tiny module is named alone.
        if ("tiny".equals(hardpointSize)) {
            return name;
        }
        if (mount != null && hardpointSize != null) {
            return name + " (" + mount + ", " + hardpointSize + ")";
        }
        return mount != null ? name + " (" + mount + ")" : name;
    }

    /**
     * The module's kind alone, without its rating, mount or size: "Frame Shift Drive" for
     * {@code int_hyperdrive_size5_class5}, "Beam Laser" for {@code hpt_beamlaser_gimbal_large}. An empty string for a
     * blank code. For matching what a commander calls a fitted module, where the rating is noise.
     */
    public static String kind(String item) {
        if (item == null || item.isBlank()) {
            return "";
        }
        List<String> words = new ArrayList<>(List.of(item.strip().toLowerCase(Locale.ROOT).split("[_\\s]+")));
        if (words.contains("armour")) {
            return armour(words);
        }
        if (words.size() > 1 && (words.getFirst().equals("int") || words.getFirst().equals("hpt"))) {
            words.removeFirst();
        }
        List<String> kind = words.stream()
                .filter(word -> !SIZE.matcher(word).matches() && !CLASS.matcher(word).matches()
                        && !MOUNTS.containsKey(word) && !HARDPOINT_SIZES.contains(word) && !NOISE.contains(word))
                .toList();
        return name(kind);
    }

    /**
     * The longest known kind the code's words start with, so a qualifier this table does not know
     * ("hyperdrive overcharge overchargebooster mkii") still names the module it qualifies.
     */
    private static String name(List<String> kind) {
        for (int end = kind.size(); end > 0; end--) {
            String known = KINDS.get(String.join("_", kind.subList(0, end)));
            if (known != null) {
                return known;
            }
        }
        StringBuilder fallback = new StringBuilder();
        for (String word : kind) {
            if (!fallback.isEmpty()) {
                fallback.append(' ');
            }
            fallback.append(Character.toUpperCase(word.charAt(0))).append(word.substring(1));
        }
        return fallback.toString();
    }

    /** "federation_corvette_armour_grade3" names the hull's bulkheads by grade, not a module kind. */
    private static String armour(List<String> words) {
        if (words.contains("mirrored")) {
            return "Mirrored Surface Composite";
        }
        if (words.contains("reactive")) {
            return "Reactive Surface Composite";
        }
        for (String word : words) {
            Matcher grade = ARMOUR_GRADE.matcher(word);
            if (grade.matches()) {
                int g = Integer.parseInt(grade.group(1));
                if (g >= 1 && g <= ARMOUR_GRADES.size()) {
                    return ARMOUR_GRADES.get(g - 1);
                }
            }
        }
        return "Bulkheads";
    }
}
