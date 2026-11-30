package elite.intel.ui.overlay;

import elite.intel.integration.FrameShiftLink.RouteKind;
import elite.intel.integration.FrameShiftLink.SavedRoute;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * The commander's saved FrameShift routes, numbered, a page at a time, as a {@link TemporaryHudCard}. The number is
 * the one "use FrameShift route N" takes, and it is FrameShift's own order, so route 3 here is route 3 on its
 * Navigation screen.
 * <p>
 * The list is held in memory until the next one replaces it. Closing the card keeps it, so the numbers still work.
 */
public final class FrameShiftRoutesCard implements HudObjectiveSource {

    /** A row per slot the renderer has - {@code MAX_ROWS} in {@code overlay/src/hud.h}. */
    public static final int PAGE_SIZE = 8;

    private static final FrameShiftRoutesCard INSTANCE = new FrameShiftRoutesCard(TemporaryHudCard.getInstance());

    private final TemporaryHudCard slot;
    private volatile List<SavedRoute> routes = List.of();
    private volatile int page;

    /** Seam for tests. */
    FrameShiftRoutesCard(TemporaryHudCard slot) {
        this.slot = slot;
    }

    public static FrameShiftRoutesCard getInstance() {
        return INSTANCE;
    }

    /** Holds a new list, replacing the last, and shows its first page when it has any route. */
    public void show(List<SavedRoute> listed) {
        routes = List.copyOf(listed);
        page = 0;
        if (listed.isEmpty()) slot.close(this);
        else slot.open(this);
    }

    public void close() {
        slot.close(this);
    }

    public boolean isOpen() {
        return slot.isShowing(this);
    }

    public boolean hasRoutes() {
        return !routes.isEmpty();
    }

    /** The route with this number on the list, counting from 1. */
    public Optional<SavedRoute> byNumber(int number) {
        List<SavedRoute> held = routes;
        if (number < 1 || number > held.size()) return Optional.empty();
        return Optional.of(held.get(number - 1));
    }

    /** Turns to the next page; false when this is already the last. */
    public boolean nextPage() {
        return turn(1);
    }

    /** Turns to the previous page; false when this is already the first. */
    public boolean previousPage() {
        return turn(-1);
    }

    private boolean turn(int step) {
        slot.touch();
        int wanted = Math.clamp(page + step, 0, pageCount(routes.size()) - 1);
        if (wanted == page) return false;
        page = wanted;
        return true;
    }

    @Override
    public Optional<HudObjective> currentObjective() {
        return card(routes, page);
    }

    /** The card for one page of the list. Pure, so it can be tested without the overlay. */
    static Optional<HudObjective> card(List<SavedRoute> routes, int page) {
        if (routes.isEmpty()) return Optional.empty();
        int pages = pageCount(routes.size());
        int shown = Math.clamp(page, 0, pages - 1);
        int from = shown * PAGE_SIZE;
        List<HudRow> rows = new ArrayList<>();
        for (int i = from; i < Math.min(from + PAGE_SIZE, routes.size()); i++) {
            SavedRoute route = routes.get(i);
            rows.add(HudRow.of(HudText.count(i + 1), route.name() + "  " + kindLabel(route.kind())));
        }
        String subtitle = HudText.get("overlay.card.subtitle.bookmarkPage", String.valueOf(shown + 1), String.valueOf(pages));
        return Optional.of(new HudObjective("frameShiftRoutes", HudText.get("overlay.card.title.frameShiftRoutes"),
                subtitle, rows, HudObjective.PRIORITY_ACTIVE));
    }

    private static String kindLabel(RouteKind kind) {
        return HudText.get(kind == RouteKind.CARRIER ? "overlay.card.row.routeCarrier" : "overlay.card.row.routeNeutron");
    }

    private static int pageCount(int count) {
        return Math.max(1, (count + PAGE_SIZE - 1) / PAGE_SIZE);
    }
}
