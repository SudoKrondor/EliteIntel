package elite.intel.ui.overlay;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Puts a showing overlay in place of the app's own for one test, without starting its process, and has it draw from the
 * feed as a real one does; {@link #close()} puts the app's back.
 */
public final class OverlayOnScreen implements AutoCloseable {

    private final DisplayOnFeed display = DisplayOnFeed.connect();
    private final HudOverlayPresence replaced;
    private final List<HudScreenSection> moves = new ArrayList<>();

    private OverlayOnScreen(HudDisplayMode mode) {
        replaced = HudOverlayPresence.replaceInstance(new HudOverlayPresence(
                new NativeHudOverlay(() -> Path.of("/nonexistent/elite-intel-overlay")) {
                    @Override
                    public synchronized boolean isRunning() {
                        return true;
                    }

                    @Override
                    public HudDisplayMode getDisplayMode() {
                        return mode;
                    }

                    @Override
                    public synchronized void moveTo(HudScreenSection section) {
                        moves.add(section);
                    }
                }));
    }

    public static OverlayOnScreen show() {
        return show(HudDisplayMode.DESKTOP);
    }

    public static OverlayOnScreen show(HudDisplayMode mode) {
        return new OverlayOnScreen(mode);
    }

    /** Where the card was sent, oldest first. */
    public List<HudScreenSection> moves() {
        return List.copyOf(moves);
    }

    @Override
    public void close() {
        HudOverlayPresence.replaceInstance(replaced);
        display.close();
    }
}
