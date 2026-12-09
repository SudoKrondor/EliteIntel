package elite.intel.ui.overlay;

import elite.intel.integration.FrameShiftLink.PowerTarget;
import elite.intel.integration.FrameShiftLink.PowerTargets;
import elite.intel.integration.FrameShiftLink.TargetPriority;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * The commander's saved Powerplay targets in FrameShift Command, a page at a time, as a {@link TemporaryHudCard}.
 * Each row is the target's number - the one "navigate to power target N" takes - with its system, a high or low
 * priority, what it was saved for and its distance.
 * <p>
 * Held in memory until the next listing replaces it. Closing the card keeps it, so a number read off it still works.
 */
public final class PowerTargetsCard implements HudObjectiveSource {

    private static final PowerTargetsCard INSTANCE = new PowerTargetsCard(TemporaryHudCard.getInstance());

    private final TemporaryHudCard slot;
    private volatile Listed listed;
    private volatile int page;

    /**
     * What the card holds.
     *
     * @param power the power the commander is pledged to, its subtitle
     */
    public record Listed(PowerTargets targets, String power) {
    }

    /** Seam for tests. */
    PowerTargetsCard(TemporaryHudCard slot) {
        this.slot = slot;
    }

    public static PowerTargetsCard getInstance() {
        return INSTANCE;
    }

    /** Holds a new list, replacing the last, and shows its first page when it has any target. */
    public void show(Listed found) {
        listed = found;
        page = 0;
        if (found.targets().targets().isEmpty()) slot.close(this);
        else slot.open(this);
    }

    public void close() {
        slot.close(this);
    }

    public boolean isOpen() {
        return slot.isShowing(this);
    }

    public boolean hasTargets() {
        Listed held = listed;
        return held != null && !held.targets().targets().isEmpty();
    }

    /** The target with this number on the list, counting from 1. */
    public Optional<PowerTarget> byNumber(int number) {
        Listed held = listed;
        if (held == null) return Optional.empty();
        List<PowerTarget> targets = held.targets().targets();
        if (number < 1 || number > targets.size()) return Optional.empty();
        return Optional.of(targets.get(number - 1));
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
        int wanted = Math.clamp(page + step, 0, HudPage.count(held.targets().targets().size()) - 1);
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
     * The card: every target listed, under the power pledged to, and the page the commander turned to (see
     * {@link HudPage}). A normal priority is not marked. Pure, so it can be tested without the overlay.
     */
    static Optional<HudObjective> card(Listed held, int page) {
        List<PowerTarget> targets = held.targets().targets();
        if (targets.isEmpty()) return Optional.empty();
        List<HudRow> rows = new ArrayList<>();
        for (int i = 0; i < targets.size(); i++) {
            PowerTarget target = targets.get(i);
            StringBuilder value = new StringBuilder(target.system());
            if (target.priority() != TargetPriority.NORMAL)
                value.append("  ").append(HudText.get("overlay.card.row.priority"
                        + (target.priority() == TargetPriority.HIGH ? "High" : "Low")));
            if (target.type() != null)
                value.append("  ").append(HudText.get("overlay.card.row.target." + target.type().name()
                        .toLowerCase(Locale.ROOT)));
            if (target.distance() != null)
                value.append("  ").append(HgeCandidatesCard.lightYears(target.distance()));
            rows.add(HudRow.of(HudText.count(i + 1), value.toString()));
        }
        String subtitle = held.power() == null ? "" : held.power().toUpperCase(Locale.ROOT);
        return Optional.of(new HudObjective("power-targets", HudText.get("overlay.card.title.powerTargets"), subtitle,
                rows, HudObjective.PRIORITY_ACTIVE, new HudPage(page)));
    }
}
