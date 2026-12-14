package elite.intel.ui.overlay;

import elite.intel.db.managers.ShipRouteManager;
import elite.intel.session.PlayerSession;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.function.Supplier;

/**
 * The shopping list for a FrameShift ship build: each stop, and the parts to buy there. Each part comes off as the
 * journal reports it bought - silently, as the other ledgers fill.
 * <p>
 * <b>It stays until the commander closes it.</b> As {@link BuildEngineeringCard}: it ranks
 * {@link HudObjective#PRIORITY_STANDING} on the trip to a stop with parts left (the plotted route ends at one, or the
 * ship is in a stop's system - the rule {@link CommoditySearchObjectiveSource} follows), and
 * {@link HudObjective#PRIORITY_BACKGROUND} between stops, so it never hides the mining, exobiology or combat card of
 * what the commander is doing meanwhile.
 * <p>
 * Held in memory only, until the next list replaces it or the commander closes it: what a build still needs is
 * FrameShift's to say, and asking again gives a fresh list.
 * <p>
 * Part names are FrameShift's English catalogue names, the only names its reply carries.
 */
public final class BuildPartsCard implements HudObjectiveSource {

    /** Rows the renderer has - {@code MAX_ROWS} in {@code overlay/src/hud.h}. */
    static final int MAX_ROWS = 8;

    private static final BuildPartsCard INSTANCE = new BuildPartsCard(
            () -> ShipRouteManager.getInstance().getDestination(),
            () -> PlayerSession.getInstance().currentStarSystem());

    /** A part on the list: its module symbol, which a purchase is matched on, and how the card shows it. */
    public record Item(String symbol, String label) {
    }

    /** A station to shop at, and what to buy there. */
    public record Stop(String stationName, String starSystem, List<Item> items) {
        public Stop {
            items = List.copyOf(items);
        }
    }

    /**
     * @param elsewhere parts no stop stocks, which the commander has to find another way
     */
    public record ShoppingList(String buildName, List<Stop> stops, List<Item> elsewhere) {
        public ShoppingList {
            stops = List.copyOf(stops);
            elsewhere = List.copyOf(elsewhere);
        }

        boolean isEmpty() {
            return elsewhere.isEmpty() && stops.stream().allMatch(s -> s.items().isEmpty());
        }
    }

    private final Supplier<String> destination;
    private final Supplier<String> currentSystem;
    private volatile ShoppingList list;

    /** Seam for tests; the app uses {@link #getInstance()}. */
    BuildPartsCard(Supplier<String> destination, Supplier<String> currentSystem) {
        this.destination = destination;
        this.currentSystem = currentSystem;
    }

    public static BuildPartsCard getInstance() {
        return INSTANCE;
    }

    /** Holds a new list, replacing the last. */
    public void show(ShoppingList shopping) {
        list = shopping;
    }

    public void close() {
        list = null;
    }

    /** Whether anything is left to buy on the list. */
    public boolean isShowing() {
        ShoppingList held = list;
        return held != null && !held.isEmpty();
    }

    /**
     * Ticks one part off the list: the first with this module symbol, at the stops in order, then elsewhere.
     *
     * @return true when a part was on the list
     */
    public synchronized boolean bought(String symbol) {
        ShoppingList held = list;
        if (held == null || symbol == null) return false;
        String key = symbol.toLowerCase(Locale.ROOT);
        List<Stop> stops = new ArrayList<>();
        boolean found = false;
        for (Stop stop : held.stops()) {
            List<Item> items = new ArrayList<>(stop.items());
            if (!found) found = removeFirst(items, key);
            stops.add(new Stop(stop.stationName(), stop.starSystem(), items));
        }
        List<Item> elsewhere = new ArrayList<>(held.elsewhere());
        if (!found) found = removeFirst(elsewhere, key);
        if (found) list = new ShoppingList(held.buildName(), stops, elsewhere);
        return found;
    }

    private static boolean removeFirst(List<Item> items, String key) {
        for (int i = 0; i < items.size(); i++) {
            if (items.get(i).symbol().toLowerCase(Locale.ROOT).equals(key)) {
                items.remove(i);
                return true;
            }
        }
        return false;
    }

    @Override
    public Optional<HudObjective> currentObjective() {
        ShoppingList held = list;
        if (held == null) return Optional.empty();
        return card(held, onTheTrip(held) ? HudObjective.PRIORITY_STANDING : HudObjective.PRIORITY_BACKGROUND);
    }

    /** Whether the route ends at a stop with parts left, or the ship is in such a stop's system. */
    private boolean onTheTrip(ShoppingList held) {
        String plotted = destination.get();
        String here = currentSystem.get();
        return held.stops().stream()
                .filter(stop -> !stop.items().isEmpty())
                .anyMatch(stop -> stop.starSystem().equalsIgnoreCase(plotted == null ? "" : plotted.strip())
                        || stop.starSystem().equalsIgnoreCase(here == null ? "" : here.strip()));
    }

    /**
     * The card: a heading row per stop that still has parts, its parts under it, then the parts sold elsewhere.
     * The last row says how many more there are when they do not fit. Pure, so it can be tested.
     */
    static Optional<HudObjective> card(ShoppingList shopping, int priority) {
        if (shopping.isEmpty()) return Optional.empty();
        List<HudRow> all = new ArrayList<>();
        int number = 0;
        for (Stop stop : shopping.stops()) {
            number++;
            if (stop.items().isEmpty()) continue;
            all.add(HudRow.of(HudText.get("overlay.card.row.partsStop", String.valueOf(number)),
                    stop.stationName() + " · " + stop.starSystem(), HudRow.State.BLUE));
            stop.items().forEach(item -> all.add(HudRow.of("", item.label())));
        }
        if (!shopping.elsewhere().isEmpty()) {
            all.add(HudRow.of(HudText.get("overlay.card.row.partsElsewhere"), "", HudRow.State.WARN));
            shopping.elsewhere().forEach(item -> all.add(HudRow.of("", item.label())));
        }
        List<HudRow> rows = all;
        if (all.size() > MAX_ROWS) {
            rows = new ArrayList<>(all.subList(0, MAX_ROWS - 1));
            long hidden = all.subList(MAX_ROWS - 1, all.size()).stream().filter(r -> r.label().isEmpty()).count();
            rows.add(HudRow.of("", HudText.get("overlay.card.row.partsMore", String.valueOf(hidden))));
        }
        return Optional.of(new HudObjective("buildParts", HudText.get("overlay.card.title.buildParts"),
                shopping.buildName().toUpperCase(Locale.ROOT), rows, priority));
    }
}
