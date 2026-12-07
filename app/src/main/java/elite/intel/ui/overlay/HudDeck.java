package elite.intel.ui.overlay;

import java.util.List;
import java.util.Optional;

/**
 * Every card that has something to show, live card first.
 * <p>
 * The live card is the one the overlay shows: a card the commander called up by voice, if one is open, else the
 * highest-ranked. After it come the other cards, highest rank first, so a display with room for more than one card
 * shows them in the order they matter.
 *
 * @param cards the cards in that order; empty when nothing has anything to show
 */
public record HudDeck(List<HudObjective> cards) {

    public static final HudDeck NONE = new HudDeck(List.of());

    public HudDeck {
        cards = cards == null ? List.of() : List.copyOf(cards);
    }

    /**
     * The card the overlay shows, or empty when there is none.
     */
    public Optional<HudObjective> live() {
        return cards.isEmpty() ? Optional.empty() : Optional.of(cards.getFirst());
    }
}
