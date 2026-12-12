package elite.intel.ui.widget;

import elite.intel.ui.motion.HudMotion;
import elite.intel.ui.theme.HudPalette;

import javax.swing.JComponent;
import javax.swing.border.MatteBorder;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LinearGradientPaint;
import java.awt.event.HierarchyEvent;

/**
 * A window's frame (the main window's and every dialog's, §10.1) with a light running along its top line, as on the
 * site's and the OBS kit's frames (§14). The light runs only while the shared {@link HudMotion} clock is live; at rest
 * the frame is the plain line it always was.
 */
public final class HudFrameBorder extends MatteBorder {

    /** One pass from the left edge to the right takes this long, whatever the window's width. */
    static final long PASS_MS = 6000;
    /** The light's length along the line. */
    static final int LIGHT_LENGTH = 140;

    private static final String LIT_KEY = "hud.frameBorder.lit";

    private HudFrameBorder(int thickness, Color color) {
        super(thickness, thickness, thickness, thickness, color);
    }

    /**
     * Creates the frame and keeps its light moving while {@code holder} - the component the border is set on, alone
     * or inside a compound border - is showing. Calling it again for the same holder only replaces the frame.
     */
    public static HudFrameBorder create(JComponent holder, int thickness, Color color) {
        keepLit(holder);
        return new HudFrameBorder(thickness, color);
    }

    /** Where the light's leading-left end is at {@code nowMs} on a line {@code width} long: it enters off the left edge and leaves off the right. */
    static int lightStart(long nowMs, int width) {
        double phase = (double) Math.floorMod(nowMs, PASS_MS) / PASS_MS;
        return (int) Math.round(phase * (width + LIGHT_LENGTH)) - LIGHT_LENGTH;
    }

    @Override
    public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
        super.paintBorder(c, g, x, y, width, height);
        if (top <= 0 || !HudMotion.shared().isLive()) return;
        int start = x + lightStart(HudMotion.shared().frameMs(), width);
        // WHY read the palette now: a colour theme applied live changes it (HudPalette, COLOR_THEMES.md).
        Color accent = opaque(HudPalette.HUD_COLOR_ROLE_PRIMARY_ACTION);
        Color clear = new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 0);
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            g2.setPaint(new LinearGradientPaint(start, y, start + LIGHT_LENGTH, y,
                    new float[]{0f, 0.4f, 0.6f, 1f}, new Color[]{clear, accent, accent, clear}));
            g2.fillRect(start, y, LIGHT_LENGTH, top);
        } finally {
            g2.dispose();
        }
    }

    private static void keepLit(JComponent holder) {
        if (holder.getClientProperty(LIT_KEY) != null) return;
        TopLineLight light = new TopLineLight(holder);
        holder.putClientProperty(LIT_KEY, light);
        holder.addHierarchyListener(e -> {
            if ((e.getChangeFlags() & HierarchyEvent.SHOWING_CHANGED) == 0) return;
            if (holder.isShowing()) {
                HudMotion.shared().add(light);
            } else {
                HudMotion.shared().remove(light);
            }
        });
        if (holder.isShowing()) HudMotion.shared().add(light);
    }

    private static Color opaque(Color color) {
        return new Color(color.getRed(), color.getGreen(), color.getBlue());
    }

    /** Repaints only the part of the top line the light covered last frame and covers now. */
    private static final class TopLineLight implements HudMotion.Animation {
        private final JComponent holder;
        private int lastStart = Integer.MIN_VALUE;

        TopLineLight(JComponent holder) {
            this.holder = holder;
        }

        @Override
        public void tick() {
            int lineHeight = HudPalette.HUD_BORDER_THICKNESS_ACCENT;
            int start = lightStart(HudMotion.shared().frameMs(), holder.getWidth());
            if (lastStart == Integer.MIN_VALUE || !HudMotion.shared().isLive()) {
                holder.repaint(0, 0, holder.getWidth(), lineHeight);
            } else {
                int from = Math.min(lastStart, start);
                int to = Math.max(lastStart, start) + LIGHT_LENGTH;
                holder.repaint(from, 0, to - from, lineHeight);
            }
            lastStart = HudMotion.shared().isLive() ? start : Integer.MIN_VALUE;
        }
    }
}
