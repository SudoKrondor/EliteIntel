package elite.intel.ui.overlay;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * One display drawing from the HUD feed for one test, as a connected phone does with the overlay closed. The feed has
 * no cards, so its poll never reads the database under the test; {@link #close()} disconnects the display and puts the
 * app's feed back.
 */
public final class DisplayOnFeed implements AutoCloseable {

    private final HudFeed feed = new HudFeed(List.of(), Optional::empty, () -> "CMDR", () -> "Nomad", Map::of);
    private final HudFeed replaced = HudFeed.replaceInstance(feed);
    private final HudFeed.Listener display = new HudFeed.Listener() {
        @Override
        public void cardsChanged(HudDeck cards) {
        }

        @Override
        public void lineSaid(HudLine line) {
        }
    };

    private DisplayOnFeed() {
        feed.subscribe(display);
    }

    public static DisplayOnFeed connect() {
        return new DisplayOnFeed();
    }

    @Override
    public void close() {
        feed.unsubscribe(display);
        HudFeed.replaceInstance(replaced);
    }
}
