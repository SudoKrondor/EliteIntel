package elite.intel.ui.screen;

import java.awt.GraphicsConfiguration;
import java.awt.GraphicsDevice;
import java.awt.GraphicsEnvironment;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.Toolkit;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Where the main window goes back to at startup. WHY: Windows does not put a Java app's window back where it was
 * closed, so it opened centred on the main screen every time, and a commander who keeps it on a second screen had to
 * drag it over on every start (Andrea, 2026-12-12).
 */
final class WindowPlacement {

    private WindowPlacement() {
    }

    /**
     * The bounds to put the window back at, or empty when it should open in its default place: it was never placed,
     * or the screen it was on is gone. The window goes back to the screen holding most of it, and is moved and, if
     * need be, shrunk to lie wholly inside that screen's usable area, so its title bar can always be reached.
     *
     * @param saved   the bounds it was left at; a width or height of 0 means it was never placed
     * @param screens each screen's usable area: the screen less its taskbars and panels
     */
    static Optional<Rectangle> restore(Rectangle saved, List<Rectangle> screens) {
        if (saved.width <= 0 || saved.height <= 0) return Optional.empty();
        Rectangle best = null;
        long bestArea = 0;
        for (Rectangle screen : screens) {
            Rectangle overlap = screen.intersection(saved);
            long area = overlap.isEmpty() ? 0 : (long) overlap.width * overlap.height;
            if (area > bestArea) {
                best = screen;
                bestArea = area;
            }
        }
        if (best == null) return Optional.empty();
        int width = Math.min(saved.width, best.width);
        int height = Math.min(saved.height, best.height);
        int x = Math.max(best.x, Math.min(saved.x, best.x + best.width - width));
        int y = Math.max(best.y, Math.min(saved.y, best.y + best.height - height));
        return Optional.of(new Rectangle(x, y, width, height));
    }

    /** Each screen's usable area, in desktop coordinates. */
    static List<Rectangle> usableScreens() {
        List<Rectangle> screens = new ArrayList<>();
        Toolkit toolkit = Toolkit.getDefaultToolkit();
        for (GraphicsDevice device : GraphicsEnvironment.getLocalGraphicsEnvironment().getScreenDevices()) {
            GraphicsConfiguration config = device.getDefaultConfiguration();
            Rectangle bounds = config.getBounds();
            Insets insets = toolkit.getScreenInsets(config);
            screens.add(new Rectangle(bounds.x + insets.left, bounds.y + insets.top,
                    bounds.width - insets.left - insets.right, bounds.height - insets.top - insets.bottom));
        }
        return screens;
    }
}
