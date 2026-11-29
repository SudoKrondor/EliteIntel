package elite.intel.ui.overlay;

import elite.intel.integration.FrameShiftLink.HgeSearch;
import elite.intel.integration.FrameShiftLink.HgeSystem;
import elite.intel.ui.i18n.LocalizedNumbers;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * The systems FrameShift Command found for a High Grade Emissions search, a page at a time, as a
 * {@link TemporaryHudCard}. Each row is the system's number - the one "navigate to HGE candidate N" takes - with
 * the system and its distance.
 * <p>
 * The last search is held in memory only, until the next one replaces it: faction states change daily, so a list
 * from an earlier session is no list at all. Closing the card keeps it, so the commander can still navigate by the
 * number they read, or bring the card back.
 * <p>
 * Never read aloud, for the same reason as the bookmark card: a run of catalogue names is noise.
 */
public final class HgeCandidatesCard implements HudObjectiveSource {

    /** A row per slot the renderer has - {@code MAX_ROWS} in {@code overlay/src/hud.h}. */
    public static final int PAGE_SIZE = 8;

    private static final HgeCandidatesCard INSTANCE = new HgeCandidatesCard(TemporaryHudCard.getInstance());

    private final TemporaryHudCard slot;
    private volatile HgeSearch search;
    private volatile int page;

    /** Seam for tests. */
    HgeCandidatesCard(TemporaryHudCard slot) {
        this.slot = slot;
    }

    public static HgeCandidatesCard getInstance() {
        return INSTANCE;
    }

    /** Holds a new search, replacing the last, and shows its first page when it found any system. */
    public void show(HgeSearch found) {
        search = found;
        page = 0;
        if (found.systems().isEmpty()) slot.close(this);
        else slot.open(this);
    }

    /** Shows the held search again from its first page; false when there is none, or it found nothing. */
    public boolean reopen() {
        if (!hasCandidates()) return false;
        page = 0;
        slot.open(this);
        return true;
    }

    public void close() {
        slot.close(this);
    }

    public boolean isOpen() {
        return slot.isShowing(this);
    }

    public boolean hasCandidates() {
        HgeSearch held = search;
        return held != null && !held.systems().isEmpty();
    }

    /** The system with this number on the list, counting from 1. */
    public Optional<HgeSystem> byNumber(int number) {
        HgeSearch held = search;
        if (held == null || number < 1 || number > held.systems().size()) return Optional.empty();
        return Optional.of(held.systems().get(number - 1));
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
        HgeSearch held = search;
        if (held == null) return false;
        int wanted = Math.clamp(page + step, 0, pageCount(held.systems().size()) - 1);
        if (wanted == page) return false;
        page = wanted;
        return true;
    }

    @Override
    public Optional<HudObjective> currentObjective() {
        HgeSearch held = search;
        return held == null ? Optional.empty() : card(held, page);
    }

    /** The card for one page of a search. Pure, so it can be tested without the overlay. */
    static Optional<HudObjective> card(HgeSearch found, int page) {
        List<HgeSystem> systems = found.systems();
        if (systems.isEmpty()) return Optional.empty();
        int pages = pageCount(systems.size());
        int shown = Math.clamp(page, 0, pages - 1);
        int from = shown * PAGE_SIZE;
        List<HudRow> rows = new ArrayList<>();
        for (int i = from; i < Math.min(from + PAGE_SIZE, systems.size()); i++) {
            HgeSystem system = systems.get(i);
            rows.add(HudRow.of(HudText.count(i + 1), system.name() + "  " + lightYears(system.distanceLy())));
        }
        String subtitle = HudText.get("overlay.card.subtitle.hgePage", found.material().toUpperCase(Locale.ROOT),
                String.valueOf(shown + 1), String.valueOf(pages));
        return Optional.of(new HudObjective("hgeCandidates", HudText.get("overlay.card.title.hgeCandidates"),
                subtitle, rows, HudObjective.PRIORITY_ACTIVE));
    }

    /** A distance the way FrameShift shows one: a single decimal place, in the app language's digits. */
    static String lightYears(double distance) {
        NumberFormat format = NumberFormat.getNumberInstance(LocalizedNumbers.locale());
        format.setMinimumFractionDigits(1);
        format.setMaximumFractionDigits(1);
        return format.format(distance) + " " + HudText.get("overlay.card.unit.lightYears");
    }

    private static int pageCount(int systemCount) {
        return Math.max(1, (systemCount + PAGE_SIZE - 1) / PAGE_SIZE);
    }
}
