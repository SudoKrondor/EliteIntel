package elite.intel.ui.overlay;

import java.util.List;
import java.util.Optional;
import java.util.function.BooleanSupplier;

/**
 * The overlay's numbered lists: bookmarks, HGE candidates, ship builds, engineers, Powerplay targets and saved routes.
 * They share the {@link TemporaryHudCard} slot, so at most one is on screen, and "next page" turns that one, whichever
 * it is: a commander says it of any numbered list and expects it to work.
 * <p>
 * Four of them have a "navigate to ... N" of their own (bookmarks, HGE candidates, engineers, Powerplay targets). The
 * list on screen owns "navigate to number N" ({@link #navigableOnScreen()}), so each of those commands steps aside while
 * another of the four is on screen.
 */
public final class NumberedCards {

    /** How a page turn went. */
    public enum Turn {
        MOVED,
        /** The list on screen is already on its last page going forward, or its first going back. */
        AT_END,
        NO_LIST
    }

    /** The numbered lists with a "navigate to ... N" of their own. */
    public enum Navigable {
        BOOKMARKS,
        HGE_CANDIDATES,
        ENGINEERS,
        POWER_TARGETS
    }

    private record Paged(BooleanSupplier open, BooleanSupplier next, BooleanSupplier previous) {
    }

    private record NavigableCard(Navigable kind, Object card, BooleanSupplier open) {
    }

    private NumberedCards() {
    }

    /** Whether a list with a "navigate to ... N" of its own, other than {@code card}, is on screen. */
    public static boolean anotherOpen(Object card) {
        return navigable().stream().anyMatch(c -> c.card() != card && c.open().getAsBoolean());
    }

    /** The list with a "navigate to ... N" of its own that is on screen, which "navigate to number N" goes to. */
    public static Optional<Navigable> navigableOnScreen() {
        return navigable().stream().filter(c -> c.open().getAsBoolean()).map(NavigableCard::kind).findFirst();
    }

    /** Whether any numbered list is open, whether or not a display is there to show it. */
    private static boolean anyOpen() {
        return paged().stream().anyMatch(p -> p.open().getAsBoolean());
    }

    /**
     * Whether a numbered list is on a display the commander can see: the overlay while it runs, desktop or VR, or a
     * phone while it is connected. A phone that is only paired shows nothing and does not count. The phone has the
     * whole list on one page, and scrolls to the rows of the page turned to.
     */
    public static boolean onDisplay() {
        return HudFeed.anyDisplayShowing() && anyOpen();
    }

    /** Turns the numbered list on screen a page forward or back. */
    public static Turn turn(boolean forward) {
        for (Paged paged : paged()) {
            if (!paged.open().getAsBoolean()) continue;
            boolean moved = (forward ? paged.next() : paged.previous()).getAsBoolean();
            return moved ? Turn.MOVED : Turn.AT_END;
        }
        return Turn.NO_LIST;
    }

    /** Turns the numbered list on screen to its last page, or back to its first. */
    public static Turn turnToEnd(boolean forward) {
        Turn first = turn(forward);
        if (first != Turn.MOVED) return first;
        while (turn(forward) == Turn.MOVED) {
            // Each turn is one page; it stops at the end.
        }
        return Turn.MOVED;
    }

    private static List<NavigableCard> navigable() {
        LocationBookmarkCard bookmarks = LocationBookmarkCard.getInstance();
        HgeCandidatesCard hge = HgeCandidatesCard.getInstance();
        EngineersCard engineers = EngineersCard.getInstance();
        PowerTargetsCard targets = PowerTargetsCard.getInstance();
        return List.of(new NavigableCard(Navigable.BOOKMARKS, bookmarks, bookmarks::isOpen),
                new NavigableCard(Navigable.HGE_CANDIDATES, hge, hge::isOpen),
                new NavigableCard(Navigable.ENGINEERS, engineers, engineers::isOpen),
                new NavigableCard(Navigable.POWER_TARGETS, targets, targets::isOpen));
    }

    private static List<Paged> paged() {
        LocationBookmarkCard bookmarks = LocationBookmarkCard.getInstance();
        HgeCandidatesCard hge = HgeCandidatesCard.getInstance();
        ShipBuildsCard builds = ShipBuildsCard.getInstance();
        EngineersCard engineers = EngineersCard.getInstance();
        PowerTargetsCard targets = PowerTargetsCard.getInstance();
        FrameShiftRoutesCard routes = FrameShiftRoutesCard.getInstance();
        return List.of(
                new Paged(bookmarks::isOpen, () -> bookmarks.nextPage() == LocationBookmarkCard.Turn.MOVED,
                        () -> bookmarks.previousPage() == LocationBookmarkCard.Turn.MOVED),
                new Paged(hge::isOpen, hge::nextPage, hge::previousPage),
                new Paged(builds::isOpen, builds::nextPage, builds::previousPage),
                new Paged(engineers::isOpen, engineers::nextPage, engineers::previousPage),
                new Paged(targets::isOpen, targets::nextPage, targets::previousPage),
                new Paged(routes::isOpen, routes::nextPage, routes::previousPage));
    }
}
