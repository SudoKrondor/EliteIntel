package elite.intel.ui.firstrun;

import elite.intel.ui.widget.HudText;
import elite.intel.ui.theme.HudPalette;

import javax.swing.*;
import java.awt.*;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * The few pieces every wizard screen is built from, so the screens look alike: a heading, short wrapped lines, a
 * ticked line, and work done off the EDT.
 */
final class PageParts {

    private static final float HEADING_SIZE = HudPalette.HUD_FONT_LG + 4f;

    private PageParts() {
    }

    static JComponent heading(String text) {
        return left(HudText.line(text, HudPalette.HUD_COLOR_ROLE_PRIMARY_TEXT, HEADING_SIZE, Font.BOLD));
    }

    static JComponent text(String text) {
        return left(HudText.wrapped(text, HudPalette.HUD_COLOR_ROLE_PRIMARY_TEXT, HudPalette.HUD_FONT_LG,
                FirstRunWizard.TEXT_WIDTH));
    }

    /** A line in the quieter colour, for what went wrong or what comes later. */
    static JComponent note(String text) {
        return left(HudText.wrapped(text, HudPalette.HUD_COLOR_ROLE_SECONDARY_TEXT, HudPalette.HUD_FONT_MD,
                FirstRunWizard.TEXT_WIDTH));
    }

    /** Something found, with its tick. */
    static JComponent tick(String text) {
        return left(HudText.line("✓  " + text, HudPalette.HUD_COLOR_ROLE_SUCCESS, HudPalette.HUD_FONT_LG,
                Font.PLAIN));
    }

    static Component gap() {
        return Box.createVerticalStrut(HudPalette.HUD_GAP * 2);
    }

    /** Buttons side by side, from the left. */
    static JComponent row(JComponent... buttons) {
        Box row = Box.createHorizontalBox();
        for (int i = 0; i < buttons.length; i++) {
            if (i > 0) row.add(Box.createHorizontalStrut(HudPalette.HUD_GAP * 2));
            row.add(buttons[i]);
        }
        // WHY: in a page laid out top to bottom, a row would otherwise stretch its buttons to fill the height left.
        row.setMaximumSize(row.getPreferredSize());
        return left(row);
    }

    /** A page laid out top to bottom, its parts aligned left. */
    static void stack(JPanel page) {
        page.setLayout(new BoxLayout(page, BoxLayout.Y_AXIS));
        page.setOpaque(false);
    }

    /**
     * Runs {@code work} off the EDT, then hands its result to {@code done} on the EDT. Work that throws hands nothing
     * over (the uncaught-exception handler logs it), so a screen that must not wait forever catches in its work.
     */
    static <T> void inBackground(String name, Supplier<T> work, Consumer<T> done) {
        Thread.ofVirtual().name(name).start(() -> {
            T result = work.get();
            SwingUtilities.invokeLater(() -> done.accept(result));
        });
    }

    private static JComponent left(JComponent component) {
        component.setAlignmentX(Component.LEFT_ALIGNMENT);
        return component;
    }
}
