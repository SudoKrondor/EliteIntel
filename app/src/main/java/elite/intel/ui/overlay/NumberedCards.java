package elite.intel.ui.overlay;

import java.util.List;
import java.util.function.BooleanSupplier;

/**
 * The overlay's numbered lists - bookmarks, HGE candidates, engineers, Powerplay targets - each with its own
 * "navigate to ... N". A list on screen owns "navigate to number N", so each list's command steps aside while
 * another one is on screen.
 */
public final class NumberedCards {

    private record Card(Object card, BooleanSupplier open) {
    }

    private NumberedCards() {
    }

    /** Whether a numbered list other than {@code card} is on screen. */
    public static boolean anotherOpen(Object card) {
        return cards().stream().anyMatch(c -> c.card() != card && c.open().getAsBoolean());
    }

    private static List<Card> cards() {
        LocationBookmarkCard bookmarks = LocationBookmarkCard.getInstance();
        HgeCandidatesCard hge = HgeCandidatesCard.getInstance();
        EngineersCard engineers = EngineersCard.getInstance();
        PowerTargetsCard targets = PowerTargetsCard.getInstance();
        return List.of(new Card(bookmarks, bookmarks::isOpen), new Card(hge, hge::isOpen),
                new Card(engineers, engineers::isOpen), new Card(targets, targets::isOpen));
    }
}
