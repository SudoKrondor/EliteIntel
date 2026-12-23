package elite.intel.ui.widget;

import elite.intel.ui.motion.HudMotion;
import elite.intel.ui.theme.HudPalette;

import javax.swing.JButton;
import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.event.HierarchyEvent;
import java.util.function.BooleanSupplier;

/**
 * The breath a lit {@link HudButton} takes (§14): an enabled primary button's fill fades to dark and back, so the
 * choice the screen offers - New, Save, or Apply once there are edits to apply - draws the eye. A subtle button the
 * screen marks as beckoning ({@link HudButton#setBeckoning}) breathes the other way: its dark fill and frame glow
 * toward {@code HUD_COLOR_ROLE_PRIMARY_ACTION} and back. Every breathing button on screen breathes in step, off the
 * shared clock's frame time, the glow brightest when the lit fills are.
 */
final class HudPrimaryPulse implements HudMotion.Animation {

    /** One breath, from lit to dark and back. */
    static final long BREATH_MS = 2000;
    /** How close to the dark background the fill gets at the deepest point of the breath. */
    private static final float DEEPEST = 0.8f;
    /** How far a beckoning subtle button's fill glows toward the accent at the height of the breath; low enough that its accent label still reads. */
    private static final float BRIGHTEST_GLOW = 0.3f;

    private final JButton button;
    private final BooleanSupplier lit;
    private boolean wasBreathing;

    private HudPrimaryPulse(JButton button, BooleanSupplier lit) {
        this.button = button;
        this.lit = lit;
    }

    /** Lets {@code button} breathe whenever it is on screen, enabled and {@code lit} says it is a lit or beckoning button. */
    static HudPrimaryPulse attach(JButton button, BooleanSupplier lit) {
        HudPrimaryPulse pulse = new HudPrimaryPulse(button, lit);
        button.addHierarchyListener(e -> {
            if ((e.getChangeFlags() & HierarchyEvent.SHOWING_CHANGED) == 0) return;
            if (button.isShowing()) {
                HudMotion.shared().add(pulse);
            } else {
                HudMotion.shared().remove(pulse);
            }
        });
        return pulse;
    }

    /** How deep into the breath the button is, 0 (lit) to 1 (darkest), at {@code nowMs}: a smooth fall and rise, one breath per {@link #BREATH_MS}. */
    static double depth(long nowMs) {
        double phase = (double) Math.floorMod(nowMs, BREATH_MS) / BREATH_MS;
        return 0.5 - 0.5 * Math.cos(2 * Math.PI * phase);
    }

    @Override
    public void tick() {
        boolean breathing = breathing();
        // WHY repaint once more after it stops: to give the fill back its full light, not leave it part dark.
        if (breathing || wasBreathing) button.repaint();
        wasBreathing = breathing;
    }

    /** Darkens the fill inside the frame, over the fill and under the label, so the frame and label stay as they are. */
    void paint(Graphics2D g, int width, int height) {
        if (!breathing()) return;
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            g2.setColor(HudPalette.HUD_COLOR_ROLE_APPLICATION_BACKGROUND);
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, DEEPEST * (float) depth(HudMotion.shared().frameMs())));
            g2.fillRect(1, 1, width - 2, height - 2);
        } finally {
            g2.dispose();
        }
    }

    /**
     * Glows a subtle button's fill and frame toward the accent, over the fill and under the label. In step with
     * {@link #paint}: brightest where the lit fills are at full light.
     */
    void paintGlow(Graphics2D g, int width, int height) {
        if (!breathing()) return;
        float glow = (float) (1 - depth(HudMotion.shared().frameMs()));
        Color accent = HudPalette.HUD_COLOR_ROLE_PRIMARY_ACTION;
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            g2.setColor(accent);
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, BRIGHTEST_GLOW * glow));
            g2.fillRect(1, 1, width - 2, height - 2);
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, glow));
            g2.drawRect(0, 0, width - 1, height - 1);
        } finally {
            g2.dispose();
        }
    }

    private boolean breathing() {
        return HudMotion.shared().isLive() && lit.getAsBoolean() && button.isShowing() && button.isEnabled()
                && !button.getModel().isPressed();
    }
}
