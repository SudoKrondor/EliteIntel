package elite.intel.ui.widget;

import org.junit.jupiter.api.Test;

import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Dimension;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * A label whose text grows a pixel wider on the new screen gets the room it now needs, rather than keeping the width
 * its row worked out on the old screen and being cut short.
 */
class ScreenChangeRelayoutTest {

    /** Stands in for a label whose text measures differently on another screen, without telling its parents. */
    private static final class ScreenSensitiveLabel extends JLabel {
        int width = 40;

        ScreenSensitiveLabel() {
            super("CMDR");
        }

        @Override
        public Dimension getPreferredSize() {
            return new Dimension(width, 20);
        }

        @Override
        public Dimension getMinimumSize() {
            return getPreferredSize();
        }

        @Override
        public Dimension getMaximumSize() {
            return getPreferredSize();
        }
    }

    /** A window stand-in that can announce a screen change, as AWT does for a real one. */
    private static final class MovableWindow extends JPanel {
        MovableWindow() {
            super(new BorderLayout());
        }

        void moveToScreen(Object from, Object to) {
            firePropertyChange("graphicsConfiguration", from, to);
        }

        /** Lays the tree out as a showing window's validate() would; a headless panel has no peer, so validate() skips it. */
        void layOut() {
            doLayout();
            for (java.awt.Component c : getComponents()) ((java.awt.Container) c).doLayout();
        }
    }

    @Test
    void aMoveToAnotherScreenGivesEveryLabelItsNewWidth() throws Exception {
        ScreenSensitiveLabel label = new ScreenSensitiveLabel();
        JPanel row = new JPanel();
        row.setLayout(new BoxLayout(row, BoxLayout.X_AXIS));
        row.add(label);
        MovableWindow window = new MovableWindow();
        window.add(row, BorderLayout.EAST);
        window.setSize(800, 44);
        window.layOut();
        assertEquals(40, label.getWidth(), "laid out on the first screen");

        ScreenChangeRelayout.install(window);
        label.width = 42;
        window.moveToScreen(new Object(), new Object());
        javax.swing.SwingUtilities.invokeAndWait(() -> { });
        window.layOut();

        assertEquals(42, label.getWidth(), "the row made room for the wider text");
    }

    @Test
    void theFirstShowingLeavesTheLayoutAlone() throws Exception {
        ScreenSensitiveLabel label = new ScreenSensitiveLabel();
        MovableWindow window = new MovableWindow();
        JPanel row = new JPanel();
        row.setLayout(new BoxLayout(row, BoxLayout.X_AXIS));
        row.add(label);
        window.add(row, BorderLayout.EAST);
        window.setSize(800, 44);
        window.layOut();

        ScreenChangeRelayout.install(window);
        label.width = 42;
        window.moveToScreen(null, new Object());
        javax.swing.SwingUtilities.invokeAndWait(() -> { });
        window.layOut();

        assertEquals(40, label.getWidth(), "nothing was laid out for another screen yet");
    }
}
