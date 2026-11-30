package elite.intel.ui.overlay;

import elite.intel.integration.FrameShiftLink.ShipBuild;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * The commander's FrameShift ship builds, numbered, a page at a time, as a {@link TemporaryHudCard}. The number is
 * the one "get parts for build N" takes: build names are the commander's own text, often alike ("Anaconda core
 * mining", "Anaconda laser mining") and hard for the speech engine, so a build is picked by number, as a bookmark is.
 * <p>
 * The list is held in memory until the next one replaces it. Closing the card keeps it, so the numbers still work.
 */
public final class ShipBuildsCard implements HudObjectiveSource {

    /** A row per slot the renderer has - {@code MAX_ROWS} in {@code overlay/src/hud.h}. */
    public static final int PAGE_SIZE = 8;

    private static final ShipBuildsCard INSTANCE = new ShipBuildsCard(TemporaryHudCard.getInstance());

    private final TemporaryHudCard slot;
    private volatile List<ShipBuild> builds = List.of();
    private volatile int page;

    /** Seam for tests. */
    ShipBuildsCard(TemporaryHudCard slot) {
        this.slot = slot;
    }

    public static ShipBuildsCard getInstance() {
        return INSTANCE;
    }

    /** Holds a new list, replacing the last, and shows its first page when it has any build. */
    public void show(List<ShipBuild> listed) {
        builds = List.copyOf(listed);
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

    public boolean hasBuilds() {
        return !builds.isEmpty();
    }

    /** The build with this number on the list, counting from 1. */
    public Optional<ShipBuild> byNumber(int number) {
        List<ShipBuild> held = builds;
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
        int wanted = Math.clamp(page + step, 0, pageCount(builds.size()) - 1);
        if (wanted == page) return false;
        page = wanted;
        return true;
    }

    @Override
    public Optional<HudObjective> currentObjective() {
        return card(builds, page);
    }

    /** The card for one page of the list. Pure, so it can be tested without the overlay. */
    static Optional<HudObjective> card(List<ShipBuild> builds, int page) {
        if (builds.isEmpty()) return Optional.empty();
        int pages = pageCount(builds.size());
        int shown = Math.clamp(page, 0, pages - 1);
        int from = shown * PAGE_SIZE;
        List<HudRow> rows = new ArrayList<>();
        for (int i = from; i < Math.min(from + PAGE_SIZE, builds.size()); i++) {
            ShipBuild build = builds.get(i);
            rows.add(HudRow.of(HudText.count(i + 1), build.name() + "  " + hullLabel(build.hull())));
        }
        String subtitle = HudText.get("overlay.card.subtitle.bookmarkPage", String.valueOf(shown + 1), String.valueOf(pages));
        return Optional.of(new HudObjective("shipBuilds", HudText.get("overlay.card.title.shipBuilds"),
                subtitle, rows, HudObjective.PRIORITY_ACTIVE));
    }

    /** FrameShift's hull key as the card shows it: {@code cobra_mk_iii} reads {@code COBRA MK III}. */
    static String hullLabel(String hull) {
        return hull.replace('_', ' ').toUpperCase(Locale.ROOT);
    }

    private static int pageCount(int count) {
        return Math.max(1, (count + PAGE_SIZE - 1) / PAGE_SIZE);
    }
}
