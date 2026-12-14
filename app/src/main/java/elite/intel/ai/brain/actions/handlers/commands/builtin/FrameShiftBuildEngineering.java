package elite.intel.ai.brain.actions.handlers.commands.builtin;

import elite.intel.ai.brain.vega.VegaRuntime;
import elite.intel.db.FuzzySearch;
import elite.intel.db.dao.MaterialNameDao;
import elite.intel.db.managers.MaterialManager;
import elite.intel.db.managers.ReminderManager;
import elite.intel.gameapi.inputs.RoutePlotter;
import elite.intel.integration.FrameShiftLink;
import elite.intel.integration.FrameShiftLink.BuildEngineering;
import elite.intel.integration.FrameShiftLink.Engineer;
import elite.intel.integration.FrameShiftLink.EngineeringModule;
import elite.intel.integration.FrameShiftLink.EngineeringResult;
import elite.intel.integration.FrameShiftLink.MaterialTrade;
import elite.intel.integration.FrameShiftLink.ShipBuild;
import elite.intel.integration.FrameShiftLink.ShortMaterial;
import elite.intel.session.PlayerSession;
import elite.intel.ui.overlay.BuildEngineeringCard;
import elite.intel.util.StringUtls;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Engineering a FrameShift ship build, shared by "engineer build 3" and "what engineering is left on this ship":
 * FrameShift says what is left and who can do it, and this speaks the plan, leaves it on the overlay, sets a reminder
 * at the first engineer and plots the route there. "Take me to the next engineer" goes on from the plan held, when
 * the commander chooses to: nothing moves on by itself, since they may have materials to gather first.
 * <p>
 * The build is compared with the ship it was made from when FrameShift knows it, otherwise with the ship being flown,
 * as {@link FrameShiftBuildShopping} does. FrameShift refuses a ship of another hull, and then every engineered
 * module of the build is listed.
 */
final class FrameShiftBuildEngineering {

    private FrameShiftBuildEngineering() {
    }

    /** Asks FrameShift about one build's engineering; returns the line to speak. */
    static String engineer(FrameShiftLink link, ShipBuild build) {
        VegaRuntime.narrator().filler(StringUtls.localizedResponse("handler.frameshift.engineering.asking"), false);
        Integer ship = build.shipId() != null ? build.shipId() : FrameShiftBuildShopping.currentShipId();
        EngineeringResult result = link.buildEngineering(build.id(), ship);
        // A build linked to a ship since sold, or a ship of another hull: list the build's engineering on its own.
        if (result instanceof EngineeringResult.Refused refused && ship != null
                && ("hull_mismatch".equals(refused.code()) || "unknown_ship".equals(refused.code()))) {
            ship = null;
            result = link.buildEngineering(build.id(), null);
        }
        return switch (result) {
            case EngineeringResult.Found found when FrameShiftBuildShopping.otherCommander(found.fid()) ->
                    StringUtls.localizedResponse("handler.frameshift.builds.otherCommander");
            case EngineeringResult.Found found -> plan(found.engineering(), ship);
            case EngineeringResult.Refused refused -> FrameShiftBuildShopping.refused(refused.code());
            case EngineeringResult.Offline ignored -> StringUtls.localizedResponse("handler.frameshift.offline");
            case EngineeringResult.TimedOut ignored -> StringUtls.localizedResponse("handler.frameshift.timedOut");
        };
    }

    private static String plan(BuildEngineering engineering, Integer shipId) {
        BuildEngineeringCard card = BuildEngineeringCard.getInstance();
        if (engineering.modules().isEmpty()) {
            card.close();
            return StringUtls.localizedResponse("handler.frameshift.engineering.nothingLeft", engineering.buildName());
        }
        BuildEngineeringCard.Plan plan = cardPlan(engineering, shipId);
        card.show(plan);
        String spoken = spoken(engineering, plan);
        BuildEngineeringCard.Stop first = firstStop(plan);
        if (first == null) return spoken;
        return remindAndRoute(engineering.buildName(), first, spoken);
    }

    /**
     * "Take me to the next engineer": the next unlocked engineer on the plan held with work left, other than the one
     * the commander is at. Says whether the materials for that engineer's modules are held, sets the reminder and
     * plots the route.
     */
    static String nextEngineer() {
        BuildEngineeringCard card = BuildEngineeringCard.getInstance();
        Optional<BuildEngineeringCard.Plan> plan = card.plan();
        Optional<BuildEngineeringCard.Stop> next = card.nextStop(PlayerSession.getInstance().currentStarSystem());
        if (plan.isEmpty() || next.isEmpty())
            return StringUtls.localizedResponse("handler.frameshift.engineering.noNextEngineer");
        BuildEngineeringCard.Stop stop = next.get();
        String spoken = StringUtls.localizedResponse("handler.frameshift.engineering.nextStop", stop.engineer(),
                stop.station().isEmpty() ? stop.starSystem() : stop.station(), stop.starSystem(),
                String.valueOf(stop.modules().size()));
        String materials = materialsLine(stop, FrameShiftBuildEngineering::held,
                FuzzySearch::localizedMaterialName);
        return remindAndRoute(plan.get().buildName(), stop, materials.isEmpty() ? spoken : spoken + " " + materials);
    }

    /** Sets the reminder at {@code stop}'s base naming its blueprints, and plots the route unless the ship is there. */
    private static String remindAndRoute(String buildName, BuildEngineeringCard.Stop stop, String spoken) {
        ReminderManager.getInstance().setReminder(
                StringUtls.localizedResponse("handler.frameshift.engineering.reminder", buildName,
                        stop.engineer(), blueprints(stop)),
                stop.starSystem(), stop.station().isEmpty() ? null : stop.station(), null);
        if (stop.starSystem().equalsIgnoreCase(PlayerSession.getInstance().currentStarSystem())) return spoken;
        return new RoutePlotter().plotRouteAnd(spoken, stop.starSystem());
    }

    /** What the journal says the commander holds of a material now. */
    private static int held(String symbol) {
        MaterialNameDao.Material material = MaterialManager.getInstance().find(symbol);
        return material == null ? 0 : material.getAmount();
    }

    /** Short materials named in one line, the rest counted. */
    static final int NAMED_SHORT_MATERIALS = 3;

    /**
     * Whether the commander holds what {@code stop}'s modules cost: that they do, or what is short, the first few
     * named with what is held and needed. Empty when FrameShift did not say the cost. Package-private and pure, the
     * holdings and names given, so it can be tested.
     */
    static String materialsLine(BuildEngineeringCard.Stop stop, Function<String, Integer> held,
                                Function<String, String> name) {
        Map<String, Integer> needed = BuildEngineeringCard.materialsFor(stop);
        if (needed.isEmpty()) return "";
        List<String> shortOf = new ArrayList<>();
        needed.forEach((symbol, count) -> {
            int have = held.apply(symbol);
            if (have < count) shortOf.add(StringUtls.localizedResponse("handler.frameshift.engineering.materialHeld",
                    name.apply(symbol), String.valueOf(have), String.valueOf(count)));
        });
        if (shortOf.isEmpty())
            return StringUtls.localizedResponse("handler.frameshift.engineering.materialsReady", stop.engineer());
        String named = String.join(", ", shortOf.subList(0, Math.min(NAMED_SHORT_MATERIALS, shortOf.size())));
        if (shortOf.size() > NAMED_SHORT_MATERIALS) {
            named += " " + StringUtls.localizedResponse("handler.frameshift.engineering.materialsShortMore",
                    String.valueOf(shortOf.size() - NAMED_SHORT_MATERIALS));
        }
        return StringUtls.localizedResponse("handler.frameshift.engineering.materialsShortFor", stop.engineer(),
                String.valueOf(shortOf.size()), named);
    }

    /** The nearest unlocked engineer with work: the plan's stops are in that order. Null when none is unlocked. */
    static BuildEngineeringCard.Stop firstStop(BuildEngineeringCard.Plan plan) {
        return plan.stops().stream().filter(BuildEngineeringCard.Stop::unlocked).findFirst().orElse(null);
    }

    /**
     * The overlay's plan: a stop per engineer, unlocked ones first and each group nearest first, then the modules no
     * engineer can do, the short materials and the trades. Package-private and pure so it can be tested.
     */
    static BuildEngineeringCard.Plan cardPlan(BuildEngineering engineering, Integer shipId) {
        Map<String, Engineer> engineers = new LinkedHashMap<>();
        Map<String, List<BuildEngineeringCard.Module>> byEngineer = new LinkedHashMap<>();
        List<BuildEngineeringCard.Module> noEngineer = new ArrayList<>();
        for (EngineeringModule module : engineering.modules()) {
            BuildEngineeringCard.Module item = new BuildEngineeringCard.Module(module.journalSlot(), module.symbol(),
                    module.blueprint(), module.grade(), module.experimental(), label(module), module.materials());
            Engineer engineer = module.engineer();
            if (engineer == null) {
                noEngineer.add(item);
                continue;
            }
            engineers.putIfAbsent(engineer.name(), engineer);
            byEngineer.computeIfAbsent(engineer.name(), name -> new ArrayList<>()).add(item);
        }
        List<BuildEngineeringCard.Stop> stops = engineers.values().stream()
                .sorted(Comparator.comparing((Engineer e) -> !e.isUnlocked())
                        .thenComparing(e -> e.distanceLy() == null ? Double.MAX_VALUE : e.distanceLy()))
                .map(e -> new BuildEngineeringCard.Stop(e.name(), e.system(), e.station(), e.isUnlocked(),
                        byEngineer.get(e.name())))
                .toList();
        List<String> materials = engineering.materials().stream().map(FrameShiftBuildEngineering::label).toList();
        List<BuildEngineeringCard.Trade> trades = engineering.trades().stream()
                .map(t -> new BuildEngineeringCard.Trade(t.kind(), label(t)))
                .toList();
        return new BuildEngineeringCard.Plan(engineering.buildName(), shipId, stops, noEngineer, materials, trades);
    }

    /**
     * What the commander hears: how much is left at how many engineers, the first stop, the engineers still locked,
     * what no engineer can do, and the materials short. Package-private and pure so it can be tested.
     */
    static String spoken(BuildEngineering engineering, BuildEngineeringCard.Plan plan) {
        List<String> lines = new ArrayList<>();
        lines.add(StringUtls.localizedResponse("handler.frameshift.engineering.summary", engineering.buildName(),
                String.valueOf(engineering.modules().size()), String.valueOf(plan.stops().size())));
        BuildEngineeringCard.Stop first = firstStop(plan);
        if (first != null) {
            lines.add(StringUtls.localizedResponse("handler.frameshift.engineering.firstStop", first.engineer(),
                    first.station().isEmpty() ? first.starSystem() : first.station(), first.starSystem(),
                    String.valueOf(first.modules().size())));
        }
        long locked = plan.stops().stream().filter(s -> !s.unlocked()).count();
        if (locked > 0 && first == null) {
            lines.add(StringUtls.localizedResponse("handler.frameshift.engineering.noneUnlocked"));
        } else if (locked > 0) {
            lines.add(StringUtls.localizedResponse("handler.frameshift.engineering.locked", String.valueOf(locked)));
        }
        List<EngineeringModule> nobody = engineering.modules().stream().filter(m -> m.engineer() == null).toList();
        if (!nobody.isEmpty()) {
            EngineeringModule module = nobody.getFirst();
            lines.add(StringUtls.localizedResponse("handler.frameshift.engineering.noEngineer", module.name(),
                    String.valueOf(module.grade())));
            if (nobody.size() > 1) {
                lines.add(StringUtls.localizedResponse("handler.frameshift.engineering.noEngineerMore",
                        String.valueOf(nobody.size() - 1)));
            }
        }
        // FrameShift lists only the materials that are short, or that it cannot count.
        if (!engineering.materials().isEmpty()) {
            lines.add(StringUtls.localizedResponse("handler.frameshift.engineering.materialsShort",
                    String.valueOf(engineering.materials().size())));
        }
        if (!engineering.trades().isEmpty()) {
            lines.add(StringUtls.localizedResponse("handler.frameshift.engineering.trades",
                    String.valueOf(engineering.trades().size())));
        }
        return String.join(" ", lines);
    }

    /**
     * What the reminder at {@code stop} names, in the plan's order: each blueprint once, and the same blueprint on
     * several modules counted - "4 Beam Laser modules: Efficient G5 + Thermal Vent" - rather than said four times.
     * Package-private and pure so it can be tested.
     */
    static String blueprints(BuildEngineeringCard.Stop stop) {
        Map<String, Integer> counts = new LinkedHashMap<>();
        stop.modules().forEach(module -> counts.merge(module.label(), 1, Integer::sum));
        return counts.entrySet().stream()
                .map(entry -> entry.getValue() == 1 ? entry.getKey() : counted(entry.getKey(), entry.getValue()))
                .collect(Collectors.joining(", "));
    }

    /** {@code count} modules sharing {@code label}, the module's name and its work apart as {@link #label} joins them. */
    private static String counted(String label, int count) {
        int split = label.indexOf(LABEL_SEPARATOR);
        if (split < 0) return label;
        return StringUtls.localizedResponse("handler.frameshift.engineering.sameBlueprint", String.valueOf(count),
                label.substring(0, split), label.substring(split + LABEL_SEPARATOR.length()));
    }

    /** Between a module's name and its work in {@link #label}; {@link #counted} splits on it. */
    private static final String LABEL_SEPARATOR = ": ";

    /** "Frame Shift Drive: Increased range G5 + Mass Manager". */
    static String label(EngineeringModule module) {
        StringBuilder label = new StringBuilder(module.name()).append(LABEL_SEPARATOR).append(module.blueprintName())
                .append(" G").append(module.grade());
        if (module.experimentalName() != null) label.append(" + ").append(module.experimentalName());
        return label.toString();
    }

    /** "Datamined Wake Exceptions 4/9", or "... ×9" when FrameShift cannot count what is held. */
    static String label(ShortMaterial material) {
        return material.owned() == null
                ? material.name() + " ×" + material.required()
                : material.name() + " " + material.owned() + "/" + material.required();
    }

    /** "216 Classified Scan Databanks → 1 Datamined Wake Exceptions". */
    static String label(MaterialTrade trade) {
        return trade.give() + " " + trade.fromName() + " → " + trade.get() + " " + trade.toName();
    }
}
