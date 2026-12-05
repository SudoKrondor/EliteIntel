package elite.intel.ui.inputmonitor;

import elite.intel.ui.theme.HudPalette;

import java.awt.*;

/**
 * The Input Monitor tab's own names for the colours it uses.
 * <p>
 * Each one names a {@link HudPalette} role, never a literal colour: the tab is part of the app window, so it
 * must follow the commander's colour theme like every other screen. The readout windows in {@code overlay/}
 * are different: they float over the game, and their colours are the commander's settings in each readout's
 * own dialog, so they are not drawn from here.
 */
public final class InputMonitorPalette {

    private InputMonitorPalette() {
    }

    // WHY methods, not constants: a theme applies live, and a constant would keep the colour of the theme the app
    // started in.

    public static Color descriptionText() {
        return HudPalette.HUD_COLOR_ROLE_SECONDARY_TEXT;
    }

    public static Color statusPendingText() {
        return HudPalette.HUD_COLOR_ROLE_SECONDARY_TEXT;
    }

    public static Color statusUnavailableText() {
        return HudPalette.HUD_COLOR_ROLE_DANGER;
    }
}
