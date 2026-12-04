package elite.intel.ui.firstrun;

import elite.intel.ui.theme.HudPalette;

import javax.swing.*;
import java.awt.*;

/**
 * A microphone's level as one bar that moves when the commander speaks - all the first-run wizard needs, where the
 * main window's {@code HudMicMeter} reads out floor, gate and peak. The scale is decibels below full scale, so a
 * normal voice fills most of it and a quiet room shows a little.
 */
final class LevelBar extends JComponent {

    /** The dBFS reference the main window's meter uses ({@code HudMicMeter}), so the two read alike. */
    private static final double FULL_SCALE = 32768.0;
    private static final double BOTTOM_DBFS = -60.0;
    private static final Dimension SIZE = new Dimension(FirstRunWizard.TEXT_WIDTH / 2, 18);

    private double fraction;

    LevelBar() {
        setOpaque(false);
        setPreferredSize(SIZE);
        setMaximumSize(SIZE);
        setAlignmentX(LEFT_ALIGNMENT);
    }

    /** @param rms a frame's RMS in 16-bit sample units */
    void setLevel(double rms) {
        fraction = fraction(rms);
        repaint();
    }

    /** @return how much of the bar {@code rms} fills, from 0 at {@link #BOTTOM_DBFS} and below to 1 at full scale */
    static double fraction(double rms) {
        double dbfs = rms <= 0 ? BOTTOM_DBFS : 20 * Math.log10(rms / FULL_SCALE);
        return Math.clamp((dbfs - BOTTOM_DBFS) / -BOTTOM_DBFS, 0.0, 1.0);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            int width = getWidth();
            int height = getHeight();
            g2.setColor(HudPalette.HUD_COLOR_ROLE_FRAME_BORDER);
            g2.drawRect(0, 0, width - 1, height - 1);
            g2.setColor(HudPalette.HUD_COLOR_ROLE_SUCCESS);
            g2.fillRect(2, 2, (int) ((width - 4) * fraction), height - 4);
        } finally {
            g2.dispose();
        }
    }
}
