package elite.intel.ui.overlay;

import elite.intel.db.managers.ShipRouteManager;
import elite.intel.integration.FrameShiftLink.MaterialKind;
import elite.intel.session.PlayerSession;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Supplier;

/**
 * The engineering plan for a FrameShift ship build: each engineer to visit and the modules to engineer there, the
 * modules no engineer can do, the materials short, and the trades that cover some. A module comes off as the journal
 * reports it crafted to its grade - silently, as the other ledgers fill.
 * <p>
 * <b>It stays until the commander closes it.</b> Finishing one engineer leaves the rest of the plan on the card: the
 * commander decides when to go on, and may first have materials to gather. It ranks
 * {@link HudObjective#PRIORITY_STANDING} on the trip to an engineer with work left (the plotted route ends at one, or
 * the ship is in one's system), and {@link HudObjective#PRIORITY_BACKGROUND} otherwise, so between engineers it never
 * hides the mining, exobiology or combat card of what the commander is doing meanwhile.
 * <p>
 * Held in memory only, until the next plan replaces it or the commander closes it: what a build still needs is
 * FrameShift's to say, and asking again gives a fresh plan. The materials and trades on the card are as FrameShift
 * counted them then; they are not recounted as crafts spend materials. Each module's own cost is kept, so the next
 * engineer's materials can be checked against what the journal says is held now.
 */
public final class BuildEngineeringCard implements HudObjectiveSource {

    private static final Logger log = LogManager.getLogger(BuildEngineeringCard.class);

    /** Rows the renderer has - {@code MAX_ROWS} in {@code overlay/src/hud.h}. */
    static final int MAX_ROWS = 8;

    private static final BuildEngineeringCard INSTANCE = new BuildEngineeringCard(
            () -> ShipRouteManager.getInstance().getDestination(),
            () -> PlayerSession.getInstance().currentStarSystem());

    /**
     * A module to engineer: what a craft is matched on, how the card shows it, and what it costs.
     *
     * @param journalSlot  the slot as the journal names it, lower case, or null to match on the module symbol
     * @param experimental the experimental effect still to apply, or null
     * @param materials    what its engineering still costs, material symbol to count; empty when FrameShift did not
     *                     say (a FrameShift older than the per-module costs)
     */
    public record Module(String journalSlot, String symbol, String blueprint, int grade, String experimental,
                         String label, Map<String, Integer> materials) {
        public Module {
            materials = Map.copyOf(materials);
        }

        /** A module whose cost FrameShift did not say. */
        public Module(String journalSlot, String symbol, String blueprint, int grade, String experimental,
                      String label) {
            this(journalSlot, symbol, blueprint, grade, experimental, label, Map.of());
        }
    }

    /** An engineer to visit, and the modules to engineer there. */
    public record Stop(String engineer, String starSystem, String station, boolean unlocked, List<Module> modules) {
        public Stop {
            modules = List.copyOf(modules);
        }
    }

    /** A suggested trade, and the kind of trader it is made at. */
    public record Trade(MaterialKind kind, String label) {
    }

    /**
     * @param shipId     the ShipID the build was compared with; crafts on another ship are not this build's. Null
     *                   when it was compared with none
     * @param noEngineer modules no engineer FrameShift knows of can do
     * @param materials  the short materials, each as the card shows it
     */
    public record Plan(String buildName, Integer shipId, List<Stop> stops, List<Module> noEngineer,
                       List<String> materials, List<Trade> trades) {
        public Plan {
            stops = List.copyOf(stops);
            noEngineer = List.copyOf(noEngineer);
            materials = List.copyOf(materials);
            trades = List.copyOf(trades);
        }

        boolean isEmpty() {
            return noEngineer.isEmpty() && stops.stream().allMatch(s -> s.modules().isEmpty());
        }
    }

    /**
     * What one engineer's modules cost, summed, material symbol to count, in the order the modules list them.
     * Empty when FrameShift said no module's cost.
     */
    public static Map<String, Integer> materialsFor(Stop stop) {
        Map<String, Integer> total = new LinkedHashMap<>();
        for (Module module : stop.modules()) {
            module.materials().forEach((symbol, count) -> total.merge(symbol, count, Integer::sum));
        }
        return total;
    }

    private final Supplier<String> destination;
    private final Supplier<String> currentSystem;
    private volatile Plan plan;

    /** Seam for tests; the app uses {@link #getInstance()}. */
    BuildEngineeringCard(Supplier<String> destination, Supplier<String> currentSystem) {
        this.destination = destination;
        this.currentSystem = currentSystem;
    }

    public static BuildEngineeringCard getInstance() {
        return INSTANCE;
    }

    /** Holds a new plan, replacing the last. */
    public void show(Plan engineering) {
        plan = engineering;
    }

    public void close() {
        plan = null;
    }

    /** Whether any module is left to engineer on the plan. */
    public boolean isShowing() {
        Plan held = plan;
        return held != null && !held.isEmpty();
    }

    /** The plan held, while it has modules left. */
    public Optional<Plan> plan() {
        Plan held = plan;
        return held == null || held.isEmpty() ? Optional.empty() : Optional.of(held);
    }

    /**
     * The engineer to go to next: the first unlocked stop with modules left, in the plan's order (nearest first when
     * it was made), that is not in {@code currentSystem} - the commander asking for the next engineer is done with,
     * or leaving, the one they are at. Empty when none is left.
     */
    public Optional<Stop> nextStop(String currentSystem) {
        Plan held = plan;
        if (held == null) return Optional.empty();
        String here = currentSystem == null ? "" : currentSystem.strip();
        return held.stops().stream()
                .filter(stop -> stop.unlocked() && !stop.modules().isEmpty())
                .filter(stop -> !stop.starSystem().equalsIgnoreCase(here))
                .findFirst();
    }

    /** The plan's suggested trades while it has modules left; empty otherwise. */
    public List<Trade> trades() {
        Plan held = plan;
        return held == null || held.isEmpty() ? List.of() : held.trades();
    }

    /**
     * Ticks a module off when a craft meets it: on the plan's ship, in its slot (or of its module, when the plan has
     * no slot), of its blueprint, at its grade or above, with its experimental effect when one is asked. The first
     * such module goes, at the stops in order, then among those no engineer can do.
     *
     * @param shipId the ShipID being flown, or null when unknown
     * @return true when a module came off
     */
    public synchronized boolean crafted(Integer shipId, String slot, String module, String blueprint, int level,
                                        String experimental) {
        Plan held = plan;
        if (held == null) {
            log.info("EngineerCraft {} {} G{}: no engineering plan held", slot, blueprint, level);
            return false;
        }
        if (blueprint == null) return false;
        if (held.shipId() != null && !Objects.equals(held.shipId(), shipId)) {
            log.info("EngineerCraft {} {} G{} on ship {}: the engineering plan is for ship {}", slot, blueprint, level,
                    shipId, held.shipId());
            return false;
        }
        List<Stop> stops = new ArrayList<>();
        boolean found = false;
        for (Stop stop : held.stops()) {
            List<Module> modules = new ArrayList<>(stop.modules());
            if (!found) found = removeFirst(modules, slot, module, blueprint, level, experimental);
            stops.add(new Stop(stop.engineer(), stop.starSystem(), stop.station(), stop.unlocked(), modules));
        }
        List<Module> noEngineer = new ArrayList<>(held.noEngineer());
        if (!found) found = removeFirst(noEngineer, slot, module, blueprint, level, experimental);
        if (found) plan = new Plan(held.buildName(), held.shipId(), stops, noEngineer, held.materials(), held.trades());
        log.info("EngineerCraft {} {} G{}{}: {}", slot, blueprint, level,
                experimental == null || experimental.isBlank() ? "" : " + " + experimental,
                found ? "ticked off the engineering plan" : "matched nothing left on the engineering plan");
        return found;
    }

    private static boolean removeFirst(List<Module> modules, String slot, String module, String blueprint, int level,
                                       String experimental) {
        for (int i = 0; i < modules.size(); i++) {
            if (meets(modules.get(i), slot, module, blueprint, level, experimental)) {
                modules.remove(i);
                return true;
            }
        }
        return false;
    }

    private static boolean meets(Module wanted, String slot, String module, String blueprint, int level,
                                 String experimental) {
        boolean sameSlot = wanted.journalSlot() != null
                ? wanted.journalSlot().equalsIgnoreCase(slot == null ? "" : slot)
                : wanted.symbol().equalsIgnoreCase(module == null ? "" : module);
        return sameSlot
                && wanted.blueprint().equalsIgnoreCase(blueprint)
                && level >= wanted.grade()
                && (wanted.experimental() == null || wanted.experimental().equalsIgnoreCase(
                experimental == null ? "" : experimental));
    }

    @Override
    public Optional<HudObjective> currentObjective() {
        Plan held = plan;
        if (held == null) return Optional.empty();
        return card(held, onTheTrip(held) ? HudObjective.PRIORITY_STANDING : HudObjective.PRIORITY_BACKGROUND);
    }

    /** Whether the route ends at a stop with modules left, or the ship is in such a stop's system. */
    private boolean onTheTrip(Plan held) {
        String plotted = destination.get();
        String here = currentSystem.get();
        return held.stops().stream()
                .filter(stop -> !stop.modules().isEmpty())
                .anyMatch(stop -> stop.starSystem().equalsIgnoreCase(plotted == null ? "" : plotted.strip())
                        || stop.starSystem().equalsIgnoreCase(here == null ? "" : here.strip()));
    }

    /**
     * The card: a heading row per stop with modules left and its modules under it, then the modules no engineer
     * can do, the short materials and the trades. The last row says how many more there are when they do not fit.
     * Pure, so it can be tested.
     */
    static Optional<HudObjective> card(Plan engineering, int priority) {
        if (engineering.isEmpty()) return Optional.empty();
        List<HudRow> all = new ArrayList<>();
        for (Stop stop : engineering.stops()) {
            if (stop.modules().isEmpty()) continue;
            all.add(HudRow.of(HudText.get(stop.unlocked()
                            ? "overlay.card.row.engineerStop" : "overlay.card.row.engineerLocked"),
                    stop.engineer() + " · " + stop.starSystem(),
                    stop.unlocked() ? HudRow.State.BLUE : HudRow.State.WARN));
            stop.modules().forEach(module -> all.add(HudRow.of("", module.label())));
        }
        if (!engineering.noEngineer().isEmpty()) {
            all.add(HudRow.of(HudText.get("overlay.card.row.noEngineer"), "", HudRow.State.WARN));
            engineering.noEngineer().forEach(module -> all.add(HudRow.of("", module.label())));
        }
        if (!engineering.materials().isEmpty()) {
            all.add(HudRow.of(HudText.get("overlay.card.row.materialsShort"), "", HudRow.State.WARN));
            engineering.materials().forEach(material -> all.add(HudRow.of("", material)));
        }
        if (!engineering.trades().isEmpty()) {
            all.add(HudRow.of(HudText.get("overlay.card.row.trades"), ""));
            engineering.trades().forEach(trade -> all.add(HudRow.of("", trade.label())));
        }
        List<HudRow> rows = all;
        if (all.size() > MAX_ROWS) {
            rows = new ArrayList<>(all.subList(0, MAX_ROWS - 1));
            long hidden = all.subList(MAX_ROWS - 1, all.size()).stream().filter(r -> r.label().isEmpty()).count();
            rows.add(HudRow.of("", HudText.get("overlay.card.row.partsMore", String.valueOf(hidden))));
        }
        return Optional.of(new HudObjective("buildEngineering", HudText.get("overlay.card.title.buildEngineering"),
                engineering.buildName().toUpperCase(Locale.ROOT), rows, priority));
    }
}
