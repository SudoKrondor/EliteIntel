package elite.intel.ui.widget;

import elite.intel.ui.motion.HudMotion;
import elite.intel.ui.theme.HudPalette;

import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JRootPane;
import javax.swing.SwingUtilities;
import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.Window;
import java.awt.event.HierarchyEvent;
import java.awt.event.MouseAdapter;

/**
 * The scaffold's window frame (§10.1), which opens and closes the dialog like a sci-fi panel (§14). Opening: a bright
 * line draws outward from the centre, then the panel unfolds up and down from it. Closing ({@link HudDialog#dispose})
 * runs the same backwards, a little faster. It is drawn inside the window, so the window manager's own open and close
 * effect, if any, plays on top of it.
 * <p>
 * It plays only while the {@link HudMotion} clock is live; otherwise the dialog opens and closes at once, as before.
 */
final class HudModalFrame extends JPanel implements HudMotion.Animation {

    static final long UNFOLD_MS = 450;
    static final long FOLD_MS = 300;
    /** The share of the timeline the line takes to draw out, before the panel starts to unfold. */
    static final double LINE_SHARE = 0.35;

    private enum State { OPEN, UNFOLDING, FOLDING }

    private State state = State.OPEN;
    private long startedMs;
    private Runnable afterFold;

    HudModalFrame(LayoutManager layout) {
        super(layout);
        addHierarchyListener(e -> {
            if ((e.getChangeFlags() & HierarchyEvent.SHOWING_CHANGED) != 0 && isShowing()) unfold();
        });
    }

    /**
     * Folds the panel away, then runs {@code dispose}. Returns false when it cannot play - not on screen, or the clock
     * is not live - and the caller disposes at once. A second request while folding is swallowed.
     */
    boolean fold(Runnable dispose) {
        if (state == State.FOLDING) return true;
        if (!isShowing() || !HudMotion.shared().isLive()) return false;
        blockInput();
        double openness = openness();
        HudMotion.shared().add(this);
        // WHY start part way: a close during the unfold folds from where the panel has got to, not from fully open.
        startedMs = HudMotion.shared().frameMs() - Math.round((1 - openness) * FOLD_MS);
        afterFold = dispose;
        state = State.FOLDING;
        repaint();
        return true;
    }

    @Override
    public void tick() {
        if (state == State.OPEN) return;
        boolean done = !HudMotion.shared().isLive() || elapsedMs() >= (state == State.UNFOLDING ? UNFOLD_MS : FOLD_MS);
        if (!done) {
            repaint();
            return;
        }
        HudMotion.shared().remove(this);
        boolean folded = state == State.FOLDING;
        state = State.OPEN;
        if (folded) {
            afterFold.run();
        } else {
            repaint();
        }
    }

    @Override
    public void paint(Graphics g) {
        if (state == State.OPEN) {
            super.paint(g);
            return;
        }
        paintPartlyOpen((Graphics2D) g, openness());
    }

    /** How far the line has drawn out, 0 to 1 of the width, at {@code openness} 0 (closed) to 1 (open). */
    static double lineReach(double openness) {
        return easeOut(clamp(openness / LINE_SHARE));
    }

    /** How far the panel has unfolded, 0 to 1 of its height, at {@code openness} 0 (closed) to 1 (open). */
    static double bandReach(double openness) {
        return easeOut(clamp((openness - LINE_SHARE) / (1 - LINE_SHARE)));
    }

    private void unfold() {
        if (!HudMotion.shared().isLive()) return;
        HudMotion.shared().add(this);
        startedMs = HudMotion.shared().frameMs();
        state = State.UNFOLDING;
    }

    private double openness() {
        if (state == State.OPEN) return 1;
        double t = clamp((double) elapsedMs() / (state == State.UNFOLDING ? UNFOLD_MS : FOLD_MS));
        return state == State.UNFOLDING ? t : 1 - t;
    }

    private void paintPartlyOpen(Graphics2D g, double openness) {
        int width = getWidth();
        int height = getHeight();
        int middle = height / 2;
        int halfBand = (int) Math.round(bandReach(openness) * height / 2);
        int line = HudPalette.HUD_BORDER_THICKNESS_ACCENT;
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            clearOutsideTheBand(g2, width, height);
            if (halfBand > 0) {
                Graphics2D band = (Graphics2D) g.create();
                band.clipRect(0, middle - halfBand, width, halfBand * 2);
                super.paint(band);
                band.dispose();
            }
            Color accent = HudPalette.HUD_COLOR_ROLE_PRIMARY_ACTION;
            g2.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue()));
            if (halfBand == 0) {
                int lineWidth = (int) Math.round(lineReach(openness) * width);
                g2.fillRect((width - lineWidth) / 2, middle - line / 2, lineWidth, line);
                return;
            }
            // WHY fade the edges as the band opens: once open, the frame's own line takes their place.
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, (float) (1 - bandReach(openness))));
            g2.fillRect(0, middle - halfBand, width, line);
            g2.fillRect(0, middle + halfBand - line, width, line);
        } finally {
            g2.dispose();
        }
    }

    /** Wipes the whole panel to see-through where the window allows it (see {@link HudDialog}), else to the dark background. */
    private void clearOutsideTheBand(Graphics2D g2, int width, int height) {
        Window window = SwingUtilities.getWindowAncestor(this);
        boolean seeThrough = window != null && window.getBackground() != null && window.getBackground().getAlpha() == 0;
        if (seeThrough) {
            g2.setComposite(AlphaComposite.Clear);
            g2.fillRect(0, 0, width, height);
            g2.setComposite(AlphaComposite.SrcOver);
            return;
        }
        g2.setColor(HudPalette.HUD_COLOR_ROLE_APPLICATION_BACKGROUND);
        g2.fillRect(0, 0, width, height);
    }

    /**
     * WHY: the dialog stays open while it folds, so a second click on OK, or Enter on the default button, would run
     * the action again. A glass pane takes the mouse, and the default button is let go.
     */
    private void blockInput() {
        JRootPane root = getRootPane();
        if (root == null) return;
        root.setDefaultButton(null);
        JComponent blocker = new JPanel();
        blocker.setOpaque(false);
        blocker.addMouseListener(new MouseAdapter() { });
        blocker.addMouseMotionListener(new MouseAdapter() { });
        root.setGlassPane(blocker);
        blocker.setVisible(true);
    }

    private long elapsedMs() {
        return HudMotion.shared().frameMs() - startedMs;
    }

    private static double clamp(double value) {
        return Math.max(0, Math.min(1, value));
    }

    private static double easeOut(double t) {
        return 1 - Math.pow(1 - t, 3);
    }
}
