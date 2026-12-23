package elite.intel.ui.widget;
import static elite.intel.ui.theme.HudPalette.*;

import elite.intel.ui.theme.AppTheme;
import elite.intel.ui.theme.HudPalette;

import javax.swing.*;
import java.awt.*;

/**
 * HUD-styled Swing button with consistent cockpit fill, border, and hover states.
 */
public class HudButton extends JButton {

    private final boolean primary;
    private final HudClickEffect clickEffect = new HudClickEffect(this);
    // WHY not the square field pickers: their primary fill is a field affordance, not a choice the screen offers.
    private final HudPrimaryPulse primaryPulse = HudPrimaryPulse.attach(this, () -> isPrimaryChoice() || isBeckoningChoice());
    private boolean wasPressed;
    private boolean beckoning;

    /** When > 0, the button uses a fixed square footprint instead of the default action sizing. */
    private int squareSide = 0;

    /**
     * Creates a reusable HUD button.
     *
     * @param label   visible button text
     * @param primary true for the orange primary treatment, false for a subdued treatment
     */
    public HudButton(String label, boolean primary) {
        super(label != null ? label.toUpperCase() : "");
        this.primary = primary;
        setOpaque(false);
        setContentAreaFilled(false);
        setFocusPainted(false);
        setForeground(primary ? HudPalette.HUD_COLOR_ROLE_BUTTON_TEXT : HudPalette.HUD_COLOR_ROLE_PRIMARY_ACTION);
        setFont(getFont().deriveFont(Font.BOLD, HudPalette.HUD_FONT_BUTTON));
        setBorder(BorderFactory.createEmptyBorder(4, 14, 4, 14));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        // Prevent applyDarkPalette from overriding the state-driven foreground colour.
        putClientProperty(AppTheme.HUD_LOCKED_FOREGROUND, Boolean.TRUE);
        // Invert text to dark on the bright HUD_COLOR_ROLE_ACCENT_FILL pressed fill for secondary buttons.
        if (!primary) {
            getModel().addChangeListener(e -> setForeground(getModel().isPressed() ? HudPalette.HUD_COLOR_ROLE_SELECTED_TEXT : HudPalette.HUD_COLOR_ROLE_PRIMARY_ACTION));
        }
        getModel().addChangeListener(e -> playOnPress());
    }

    /** Plays the click flourish (§14) the moment the button goes down, by mouse or keyboard. */
    private void playOnPress() {
        boolean pressed = getModel().isPressed();
        if (pressed && !wasPressed) clickEffect.start();
        wasPressed = pressed;
    }

    /**
     * Switches the button to a fixed {@code side}x{@code side} footprint, used for compact
     * trailing field actions (e.g. pickers) that must align with a field's height and stay
     * narrow. Pass 0 to restore the default action-button sizing.
     */
    public void setSquareSide(int side) {
        this.squareSide = side;
        // Drop the wide text-button insets so the glyph/label centres in the square footprint.
        setBorder(side > 0 ? BorderFactory.createEmptyBorder() : BorderFactory.createEmptyBorder(4, 14, 4, 14));
        revalidate();
    }

    /**
     * Marks a subtle button as the one thing the screen is waiting for - Start Services while the services are off,
     * Wake Up while VEGA sleeps - so it breathes (§14) like a lit button until the screen says otherwise. It glows
     * only while enabled, and a primary button already breathes, so this changes nothing on one.
     */
    public void setBeckoning(boolean beckoning) {
        if (this.beckoning == beckoning) return;
        this.beckoning = beckoning;
        repaint();
    }

    private boolean isPrimaryChoice() {
        return primary && squareSide == 0;
    }

    private boolean isBeckoningChoice() {
        return beckoning && !primary && squareSide == 0;
    }

    @Override
    public Dimension getPreferredSize() {
        if (squareSide > 0) {
            return new Dimension(squareSide, squareSide);
        }
        Dimension d = super.getPreferredSize();
        return new Dimension(Math.max(90, d.width), HudPalette.HUD_BUTTON_HEIGHT);
    }

    @Override
    public Dimension getMinimumSize() {
        return squareSide > 0 ? getPreferredSize() : super.getMinimumSize();
    }

    @Override
    public Dimension getMaximumSize() {
        return squareSide > 0 ? getPreferredSize() : super.getMaximumSize();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            int w = getWidth();
            int h = getHeight();
            ButtonModel model = getModel();

            if (!isEnabled()) {
                // Unified disabled appearance for primary and secondary: warm fill + dim cold border.
                g2.setColor(HudPalette.HUD_COLOR_ROLE_TABLE_CELL_BACKGROUND);
                g2.fillRect(0, 0, w - 1, h - 1);
                g2.setColor(HudPalette.HUD_COLOR_ROLE_SECONDARY_BORDER);
                g2.drawRect(0, 0, w - 1, h - 1);
            } else if (primary) {
                paintPrimary(g2, w, h, model);
                primaryPulse.paint(g2, w, h);
                clickEffect.paint(g2, w, h, HudPalette.HUD_COLOR_ROLE_BUTTON_TEXT);
            } else {
                paintSecondary(g2, w, h, model);
                primaryPulse.paintGlow(g2, w, h);
                clickEffect.paint(g2, w, h, HudPalette.HUD_COLOR_ROLE_PRIMARY_ACTION);
            }
        } finally {
            g2.dispose();
        }
        super.paintComponent(g);
    }

    private void paintPrimary(Graphics2D g2, int w, int h, ButtonModel model) {
        Color fill = model.isPressed() ? HudPalette.HUD_COLOR_ROLE_PRIMARY_BUTTON_PRESSED_BACKGROUND
                   : model.isRollover() ? HudPalette.HUD_COLOR_ROLE_PRIMARY_BUTTON_HOVER_BACKGROUND
                   : HudPalette.HUD_COLOR_ROLE_PRIMARY_BUTTON_BACKGROUND;
        g2.setColor(fill);
        g2.fillRect(0, 0, w - 1, h - 1);
        g2.setColor(HudPalette.HUD_COLOR_ROLE_PRIMARY_ACTION);
        g2.drawRect(0, 0, w - 1, h - 1);
        Color glow = new Color(HudPalette.HUD_COLOR_ROLE_PRIMARY_ACTION.getRed(), HudPalette.HUD_COLOR_ROLE_PRIMARY_ACTION.getGreen(),
                HudPalette.HUD_COLOR_ROLE_PRIMARY_ACTION.getBlue(), 70);
        g2.setColor(glow);
        g2.drawRect(1, 1, w - 3, h - 3);
    }

    private void paintSecondary(Graphics2D g2, int w, int h, ButtonModel model) {
        Color fill = model.isPressed() ? HudPalette.HUD_COLOR_ROLE_ACCENT_FILL
                   : model.isRollover() ? HudPalette.HUD_COLOR_ROLE_TABLE_CELL_HOVER_BACKGROUND
                   : HudPalette.HUD_COLOR_ROLE_TABLE_CELL_BACKGROUND;
        Color border = HudPalette.HUD_COLOR_ROLE_CONTROL_DECORATION;
        g2.setColor(fill);
        g2.fillRect(0, 0, w - 1, h - 1);
        g2.setColor(border);
        g2.drawRect(0, 0, w - 1, h - 1);
    }
}
