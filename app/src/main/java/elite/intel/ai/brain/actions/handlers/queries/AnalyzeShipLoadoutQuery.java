package elite.intel.ai.brain.actions.handlers.queries;

import com.google.gson.JsonObject;
import elite.intel.ai.brain.actions.handlers.queries.struct.AiDataStruct;
import elite.intel.crew.CrewStation;
import elite.intel.db.managers.ShipMakeManager;
import elite.intel.gameapi.journal.events.dto.shiploadout.BlueprintNames;
import elite.intel.gameapi.journal.events.dto.shiploadout.EngineeringDto;
import elite.intel.gameapi.journal.events.dto.shiploadout.ModuleDto;
import elite.intel.gameapi.journal.events.dto.shiploadout.ModuleNames;
import elite.intel.gameapi.journal.events.dto.shiploadout.ShipLoadOutDto;
import elite.intel.gameapi.weapons.ShipDps;
import elite.intel.session.PlayerSession;
import elite.intel.util.SpokenName;
import elite.intel.util.StringUtls;
import elite.intel.util.yaml.ToYamlConvertable;
import elite.intel.util.yaml.YamlFactory;

import java.util.*;

import static java.util.Map.entry;
import static java.util.Map.ofEntries;

@RegisterQuery(station = CrewStation.LOGISTICS)
public class AnalyzeShipLoadoutQuery extends BaseQueryAnalyzer implements IntelQuery {
    public static final String ID = "query_ship_loadout";

    @Override
    public String llmDescription() {
        return "Report the current ship's installed modules, weapons and equipment, its damage per second (DPS), or whether a specific module (refinery, fuel scoop, shield generator, etc.) is on board.";
    }


    @Override public String id() { return ID; }


    @Override public JsonObject handle(String action, JsonObject params, String originalUserInput) throws Exception {
        PlayerSession playerSession = PlayerSession.getInstance();
        ShipLoadOutDto shipLoadout = playerSession.getShipLoadout();
        if (shipLoadout == null) return process(StringUtls.localizedResponse("query.noData"));

        Map<String, Object> facts = ShipFactsExtractor.extractFacts(shipLoadout);

        Map<String, Float> damagedModules = new HashMap<>();
        boolean hasEngineeredModules = false;
        List<ModuleDto> modules = shipLoadout.getModules() != null ? shipLoadout.getModules() : java.util.Collections.emptyList();
        // The module search matches the stored codes; the model is given each module's in-game name.
        List<String> installedModuleCodes = new ArrayList<>();
        for (ModuleDto module : modules) {
            if (module.getHealthPercentage() < 100.0f) {
                damagedModules.put(module.getSlot(), module.getHealthPercentage());
            }
            if (module.getEngineering() != null) {
                hasEngineeredModules = true;
            }
            if (module.getItem() != null && !ShipFactsExtractor.isCosmeticSlot(module.getSlot())) {
                installedModuleCodes.add(module.getItem());
            }
        }
        List<String> installedModuleNames = installedModuleCodes.stream().map(ModuleNames::readable).toList();

        // Pre-compute module presence so the LLM cannot hallucinate yes/no answers
        String modulePresence = computeModulePresence(originalUserInput, installedModuleCodes);

        String instructions = """
                Answer the user's question about ship loadout, health, or capabilities.

                modulePresence contains pre-computed Java search results - these are facts, not suggestions.
                For any yes/no module question, read modulePresence and report it exactly. Do not reason further.
                
                Data fields:
                - modulePresence: pre-computed search result for what the user asked about. AUTHORITATIVE.
                - installedModules: flat list of every module item name fitted on this ship.
                - data: map of ship modules by slot (moduleName, moduleHealthPercentage, engineering, and dps on each weapon)
                  - shipName: the ship's own name. shipMake: its hull type (e.g. Krait Phantom). NOT the classification.
                  - totalDps: raw damage per second of every weapon firing at once, before the target's resistances.
                    dpsUnknownFor: weapons totalDps leaves out because the build cannot tell their DPS - then say "about totalDps, not counting" them.
                    Mining tools do no damage to ships; their dps is 0.
                  - maxJumpRange: jump range in light years
                  - cargoCapacity: cargo in tonnes
                - damagedModules: pre-computed map of slots with health below 100 percent (slot -> healthPercentage)
                - hasEngineeredModules: true if any module has engineering modifications

                IMPORTANT: shipMake is the hull type, not the role classification.
                Derive classification by evaluating the installed modules against the priority rules below.

                Ship classification - evaluate in this exact priority order, stop at first match:

                1. PASSENGER: any moduleName contains "Passenger Cabin" → Passenger. Stop.

                2. MINING: a "Refinery" AND a mining tool (Mining Laser, Mining Volley Repeater, Abrasion
                   Blaster, Seismic Charge Launcher, Sub-Surface Displacement Missile) → Mining. Stop. (Cargo racks on a mining ship store ore, not trade goods.)

                3. DISCOVERY: moduleName contains "Detailed Surface Scanner" AND fuel scoop present
                   AND maxJumpRange >= 65 → Discovery.
                   Discovery ships may carry weapons for deep-space self-defence - weapons do NOT disqualify.
                   Mining lasers on a discovery ship are for surface material sampling, not mining classification.
                   Stop.
                
                4. COMBAT: weapons present in hardpoints (non-mining, non-point-defence hardpoints)
                   AND no cargo racks (no moduleName contains "Cargo Rack") → Combat. Stop.
                
                5. TRADE: moduleName contains "Cargo Rack" and cargo racks dominate the internal slots
                   → Trade. Defensive weapons are acceptable on a trade ship. Stop.
                
                6. HOPPER: no cargo, no DSS, no refinery, no passenger cabins, no dominant weapons.
                   Small light ship focused on range and speed. Stop.
                
                Jump range tiers: high = 65+ ly, mid = 30-64 ly, low = below 30 ly.
                
                Response patterns - apply the FIRST match only:
                1. If the question names a specific module (e.g. fuel scoop, refinery, shield): answer YES or NO first.
                   Then add the module name and class only if fitted.
                2. General loadout / classification question (no specific module asked): summarise key modules.
                3. Damage output question (DPS, firepower, how much damage we deal): give totalDps. Name single weapons' dps only if asked.
                4. Question about damage taken or module health: use damagedModules. If empty, say no damage detected.
                """;

        return process(new AiDataStruct(instructions, new DataDto(modulePresence, facts, installedModuleNames, damagedModules, hasEngineeredModules)), originalUserInput);
    }

    record DataDto(String modulePresence, Map<String, Object> data, List<String> installedModules,
                   Map<String, Float> damagedModules, boolean hasEngineeredModules) implements ToYamlConvertable {
        @Override public String toYaml() {
            return YamlFactory.toYaml(this);
        }
    }

    // Maps common spoken words to the substring found in raw module item names
    private static final Map<String, String> MODULE_KEYWORDS = ofEntries(
            entry("fuel scoop", "fuelscoop"),
            entry("refinery", "refinery"),
            entry("shield", "shieldgenerator"),
            entry("dss", "detailedsurfacescanner"),
            entry("detailed surface scanner", "detailedsurfacescanner"),
            entry("cargo rack", "cargorack"),
            entry("hull reinforcement", "hullreinforcement"),
            entry("frame shift drive", "hyperdrive"),
            entry("fsd", "hyperdrive"),
            entry("thrusters", "engine"),
            entry("life support", "lifesupport"),
            entry("power plant", "powerplant"),
            entry("power distributor", "powerdistributor"),
            entry("sensors", "sensors")
    );

    private static String computeModulePresence(String userInput, List<String> installedModules) {
        if (userInput == null || userInput.isBlank()) return "no query";
        String inputLower = userInput.toLowerCase();
        for (java.util.Map.Entry<String, String> entry : MODULE_KEYWORDS.entrySet()) {
            if (inputLower.contains(entry.getKey())) {
                String keyword = entry.getValue();
                Optional<String> match = installedModules.stream()
                        .filter(m -> m.toLowerCase().contains(keyword))
                        .findFirst();
                return match.map(s -> entry.getKey() +
                        ": INSTALLED (" + ModuleNames.readable(s) + ")").orElseGet(
                        () -> entry.getKey() + ": NOT INSTALLED"
                );
            }
        }
        return "no specific module detected in query";
    }

    public static class ShipFactsExtractor {
        public static boolean isCosmeticSlot(String slot) {
            if (slot == null) return false;
            String s = slot.toLowerCase();
            return s.startsWith("decal")
                    || s.startsWith("shipid")
                    || s.startsWith("shipname")
                    || s.startsWith("shipkit")
                    || s.startsWith("paintjob")
                    || s.startsWith("enginecolour")
                    || s.startsWith("weaponcolour")
                    || s.startsWith("vesselvoice")
                    || s.startsWith("shipcockpit")
                    || s.equals("fueltank");
        }

        public static Map<String, Object> extractFacts(ShipLoadOutDto loadout) {
            Map<String, Object> facts = new HashMap<>();
            if (loadout == null) {
                return facts;
            }

            // The readable hull, never the journal code; an unknown make is left out (ShipMakeManager.getDisplayName).
            String shipMake = ShipMakeManager.getInstance().getDisplayName(loadout.getShipMake());
            if (shipMake != null) {
                facts.put("shipMake", shipMake);
            }
            facts.put("shipName", SpokenName.of(loadout.getShipName()));
            facts.put("shipIdent", loadout.getShipIdent());
            facts.put("maxJumpRange", loadout.getMaxJumpRange());
            facts.put("cargoCapacity", loadout.getCargoCapacity());
            facts.put("unladenMass", loadout.getUnladenMass());

            // Raw DPS per weapon slot (docs/SHIP_DPS.md), handed over as text so "unknown" and the mining zero read
            // plainly. Left out entirely on a ship with no weapons.
            ShipDps.Result dps = ShipDps.of(loadout);
            Map<String, String> weaponDps = new HashMap<>();
            for (ShipDps.WeaponDps weapon : dps.weapons()) {
                weaponDps.put(weapon.slot(), dpsText(weapon));
            }
            if (!dps.weapons().isEmpty()) {
                facts.put("totalDps", oneDecimal(dps.total()));
                if (!dps.complete()) {
                    facts.put("dpsUnknownFor", dps.unknown().stream().map(w -> ModuleNames.readable(w.item())).toList());
                }
            }

            if (loadout.getModules() != null) {
                for (ModuleDto module : loadout.getModules()) {
                    if (isCosmeticSlot(module.getSlot())) continue;
                    StringBuilder sb = new StringBuilder();
                    EngineeringDto engineering = module.getEngineering();
                    if (engineering != null) {
                        sb.append("Engineering: ").append(BlueprintNames.readable(engineering.getBlueprintName()));
                        if (engineering.getLevel() != null) {
                            sb.append(", grade ").append(engineering.getLevel());
                        }
                        String experimental = engineering.getExperimentalEffectLocalised();
                        if (experimental != null && !experimental.isBlank()) {
                            sb.append(", experimental effect ").append(experimental);
                        }
                        sb.append(". ");
                        if (engineering.getModifiers() != null) {
                            sb.append(" Modifiers: ");
                            engineering.getModifiers().forEach(data -> {
                                sb.append(BlueprintNames.modifierWithValue(data)).append(", ");
                            });
                        }
                    }
                    facts.put(module.getSlot(), new ShipModule(ModuleNames.readable(module.getItem()), module.getHealthPercentage(),
                            sb.toString(), weaponDps.get(module.getSlot())));
                }
            }
            return facts;
        }

        private static String dpsText(ShipDps.WeaponDps weapon) {
            return switch (weapon.source()) {
                case UNKNOWN -> "unknown";
                case NO_SHIP_DAMAGE -> "0 (mining tool)";
                case JOURNAL, STOCK -> oneDecimal(weapon.dps());
            };
        }

        private static String oneDecimal(double value) {
            return String.format(Locale.ROOT, "%.1f", value);
        }
    }

    /** {@code dps} is null for a module that is not a counted weapon, so it is left out of the model's data. */
    record ShipModule(String moduleName, double moduleHealthPercentage, String engineering, String dps) implements ToYamlConvertable {

        @Override public String toYaml() {
            return YamlFactory.toYaml(this);
        }
    }
}
