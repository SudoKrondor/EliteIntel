package elite.intel.ui.widget;

import elite.intel.ui.theme.HudPalette;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Text pieces for the screens that talk to the commander in sentences rather than settings: the BindForge reconcile
 * wizard and the first-run setup wizard. Every colour is a {@link HudPalette} role, given by the caller.
 */
public final class HudText {

    private HudText() {
    }

    /**
     * Text that wraps at {@code width} pixels: a text area that cannot be edited, selected or focused, and passes a click
     * through to the button it sits in (a choice card, a chip), so the whole button answers.
     */
    public static JComponent wrapped(String text, Color color, float size, int width) {
        JTextArea area = new JTextArea(text);
        area.setEditable(false);
        area.setFocusable(false);
        area.setHighlighter(null);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setOpaque(false);
        area.setBorder(null);
        area.setForeground(color);
        area.setFont(UIManager.getFont("Label.font").deriveFont(size));
        // WHY: a wrapping text area reports one line until it knows its width - given the width, it gives the height.
        area.setSize(new Dimension(width, Short.MAX_VALUE));
        Dimension wanted = new Dimension(width, area.getPreferredSize().height);
        area.setPreferredSize(wanted);
        area.setMaximumSize(wanted);
        area.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                AbstractButton owner = (AbstractButton) SwingUtilities.getAncestorOfClass(AbstractButton.class, area);
                if (owner != null && owner.isEnabled()) owner.doClick();
            }
        });
        area.setCursor(null);
        return area;
    }

    /** A line of text in one colour and size, not wrapped. */
    public static JLabel line(String text, Color color, float size, int style) {
        JLabel label = new JLabel(text);
        label.setForeground(color);
        label.setFont(label.getFont().deriveFont(style, size));
        return label;
    }

    /** A link-like button: accent text, no box. */
    public static JButton link(String text) {
        JButton button = new JButton("<html><u>" + html(text) + "</u></html>");
        button.setForeground(HudPalette.HUD_COLOR_ROLE_PRIMARY_ACTION);
        button.setFont(button.getFont().deriveFont(HudPalette.HUD_FONT_SM));
        button.setContentAreaFilled(false);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setOpaque(false);
        button.setMargin(new Insets(0, 0, 0, 0));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }

    /** Text safe inside a label's HTML. */
    private static String html(String text) {
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\n", "<br>");
    }
}
