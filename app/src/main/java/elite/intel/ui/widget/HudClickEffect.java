package elite.intel.ui.widget;

import elite.intel.ui.motion.HudMotion;

import javax.swing.JComponent;
import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;

/**
 * The flourish a {@link HudButton} plays when it is pressed (§14): a ring rippling out from the button's centre. It
 * starts on the press, from the mouse or the keyboard alike, which is why it comes from the centre rather than from
 * the pointer. (A quick double flash was tried beside it and the ripple chosen, 2026-12-11.)
 */
final class HudClickEffect implements HudMotion.Animation {

    static final long RIPPLE_MS = 840;

    private final JComponent button;
    private long startedMs = -1;

    HudClickEffect(JComponent button) {
        this.button = button;
    }

    /**
     * Plays the effect from the beginning, even if the last one has not finished. WHY only on screen and while the
     * clock is live: a button shown pressed off screen - the theme editor's preview sample is one - is a picture,
     * not a click, and must paint the same every time.
     */
    void start() {
        if (!button.isShowing() || !HudMotion.shared().isLive()) return;
        HudMotion.shared().add(this);
        startedMs = HudMotion.shared().frameMs();
    }

    @Override
    public void tick() {
        if (startedMs >= 0 && (!HudMotion.shared().isLive() || elapsedMs() >= RIPPLE_MS)) {
            startedMs = -1;
            HudMotion.shared().remove(this);
        }
        button.repaint();
    }

    /** Paints the effect over the button's fill and frame, under its label; nothing when it is not playing. */
    void paint(Graphics2D g, int width, int height, Color color) {
        if (startedMs < 0) return;
        long elapsed = elapsedMs();
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            g2.clipRect(0, 0, width, height);
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            paintRipple(g2, width, height, color, elapsed);
        } finally {
            g2.dispose();
        }
    }

    /** How far the ripple has reached, 0 to 1 of the way to the button's corners: fast out, slowing at the end. */
    static double rippleReach(long elapsedMs) {
        double t = Math.min(1.0, (double) elapsedMs / RIPPLE_MS);
        return 1 - Math.pow(1 - t, 3);
    }

    private void paintRipple(Graphics2D g2, int width, int height, Color color, long elapsed) {
        double fade = 1 - Math.min(1.0, (double) elapsed / RIPPLE_MS);
        double radius = rippleReach(elapsed) * Math.hypot(width / 2.0, height / 2.0);
        Ellipse2D circle = new Ellipse2D.Double(width / 2.0 - radius, height / 2.0 - radius, radius * 2, radius * 2);
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, (float) (0.22 * fade)));
        g2.setColor(color);
        g2.fill(circle);
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, (float) (0.9 * fade)));
        g2.setStroke(new BasicStroke(1.5f));
        g2.draw(circle);
    }

    private long elapsedMs() {
        return HudMotion.shared().frameMs() - startedMs;
    }
}
