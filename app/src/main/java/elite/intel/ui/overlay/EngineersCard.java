package elite.intel.ui.overlay;

import elite.intel.integration.FrameShiftLink.Engineer;
import elite.intel.integration.FrameShiftLink.FoundEngineers;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * The engineers FrameShift Command found for one fitted module, a page at a time, as a {@link TemporaryHudCard}. Each
 * row is the engineer's number - the one "navigate to engineer N" takes - with the grade they offer for the module,
 * their system and its distance, and whether the commander has yet to unlock them.
 * <p>
 * Held in memory until the next search replaces it. Closing the card keeps it, so a number read off it still works.
 */
public final class EngineersCard implements HudObjectiveSource {

    private static final EngineersCard INSTANCE = new EngineersCard(TemporaryHudCard.getInstance());

    private final TemporaryHudCard slot;
    private volatile Listed listed;
    private volatile int page;

    /**
     * What the card holds.
     *
     * @param grade the grade asked for, or null when none was
     */
    public record Listed(FoundEngineers found, Integer grade) {
    }

    /** Seam for tests. */
    EngineersCard(TemporaryHudCard slot) {
        this.slot = slot;
    }

    public static EngineersCard getInstance() {
        return INSTANCE;
    }

    /** Holds a new list, replacing the last, and shows its first page when it has any engineer. */
    public void show(Listed found) {
        listed = found;
        page = 0;
        if (found.found().engineers().isEmpty()) slot.close(this);
        else slot.open(this);
    }

    public void close() {
        slot.close(this);
    }

    public boolean isOpen() {
        return slot.isShowing(this);
    }

    public boolean hasEngineers() {
        Listed held = listed;
        return held != null && !held.found().engineers().isEmpty();
    }

    /** The held list, or empty when there is none. */
    public Optional<Listed> listed() {
        return Optional.ofNullable(listed);
    }

    /** The engineer with this number on the list, counting from 1. */
    public Optional<Engineer> byNumber(int number) {
        Listed held = listed;
        if (held == null) return Optional.empty();
        List<Engineer> engineers = held.found().engineers();
        if (number < 1 || number > engineers.size()) return Optional.empty();
        return Optional.of(engineers.get(number - 1));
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
        Listed held = listed;
        if (held == null) return false;
        int wanted = Math.clamp(page + step, 0, HudPage.count(held.found().engineers().size()) - 1);
        if (wanted == page) return false;
        page = wanted;
        return true;
    }

    @Override
    public Optional<HudObjective> currentObjective() {
        Listed held = listed;
        return held == null ? Optional.empty() : card(held, page);
    }

    /**
     * The card: every engineer found, under the module as the game client names it and the grade asked for, and the
     * page the commander turned to (see {@link HudPage}). Pure, so it can be tested without the overlay.
     */
    static Optional<HudObjective> card(Listed held, int page) {
        List<Engineer> engineers = held.found().engineers();
        if (engineers.isEmpty()) return Optional.empty();
        List<HudRow> rows = new ArrayList<>();
        for (int i = 0; i < engineers.size(); i++) {
            Engineer engineer = engineers.get(i);
            StringBuilder value = new StringBuilder(engineer.name())
                    .append("  G").append(engineer.maxGrade())
                    .append("  ").append(engineer.system());
            if (engineer.distanceLy() != null)
                value.append("  ").append(HgeCandidatesCard.lightYears(engineer.distanceLy()));
            if (!engineer.isUnlocked())
                value.append("  ").append(HudText.get("overlay.card.row.engineerLocked"));
            rows.add(HudRow.of(HudText.count(i + 1), value.toString()));
        }
        String subtitle = held.found().moduleName().toUpperCase(Locale.ROOT)
                + (held.grade() == null ? "" : " G" + held.grade());
        return Optional.of(new HudObjective("engineers", HudText.get("overlay.card.title.engineers"), subtitle, rows,
                HudObjective.PRIORITY_ACTIVE, new HudPage(page)));
    }
}
