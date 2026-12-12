package elite.intel.ui.widget;

import javax.swing.SwingUtilities;
import java.awt.Component;
import java.awt.Container;

/**
 * Lays a window out again when it moves to a screen with another display scale.
 * <p>
 * WHY: Java tells a window it changed screens (its {@code graphicsConfiguration} property) but does not lay it out
 * again, and layouts such as {@code BoxLayout} keep the sizes they worked out on the old screen. Text drawn on a
 * 100% screen is a pixel or two wider than the same text measured on a 125% one, so every label ends up a little too
 * narrow and Swing cuts it to "ELITE INT…", "CM…" - seen on a 2560x1440 125% screen (where the app opens) with a
 * 1920x1080 100% second screen (Andrea, 2026-12-12).
 */
public final class ScreenChangeRelayout {

    private static final String GRAPHICS_CONFIGURATION = "graphicsConfiguration";

    private ScreenChangeRelayout() {
    }

    /** Lays {@code window} out again each time it moves to another screen. */
    public static void install(Component window) {
        window.addPropertyChangeListener(GRAPHICS_CONFIGURATION, e -> {
            if (e.getOldValue() == null) return; // shown for the first time: nothing was laid out for another screen
            SwingUtilities.invokeLater(() -> relayout(window));
        });
    }

    /**
     * Drops every cached size in the tree under {@code root}, then lays it out again. WHY every component: {@code
     * invalidate()} walks up from a component, never down, so invalidating the window alone leaves its children's
     * layouts holding the old sizes.
     */
    static void relayout(Component root) {
        invalidateTree(root);
        root.validate();
        root.repaint();
    }

    private static void invalidateTree(Component component) {
        component.invalidate();
        if (component instanceof Container container) {
            for (Component child : container.getComponents()) invalidateTree(child);
        }
    }
}
