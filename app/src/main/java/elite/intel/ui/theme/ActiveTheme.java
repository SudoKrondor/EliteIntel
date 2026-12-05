package elite.intel.ui.theme;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javax.swing.*;
import java.awt.*;
import java.util.function.Supplier;

/**
 * The colour theme the app draws with.
 * <p>
 * {@link HudPalette} reads its colour roles from here when it first loads, so the theme the app starts in is
 * installed once at startup, before anything touches the palette ({@link #install}). A theme the commander applies
 * later is switched to live ({@link #switchTo}): the palette and the look and feel's defaults are read again, and the
 * main window is rebuilt so every component takes the new colours (see {@code docs/COLOR_THEMES.md}, Applying).
 * <p>
 * An install made too late cannot take effect, so both ways of getting the startup order wrong log an error rather
 * than leaving a commander with a theme that silently did not apply.
 */
public final class ActiveTheme {

    private static final Logger log = LogManager.getLogger(ActiveTheme.class);

    private static volatile ColorTheme theme;
    private static volatile boolean paletteRead;

    private ActiveTheme() {
    }

    /** Sets the theme to start in. Call it once, before anything builds a window or touches {@link HudPalette}. */
    public static synchronized void install(ColorTheme chosen) {
        if (paletteRead) {
            log.error("Colour theme '{}' installed after the palette was read; it is not used", chosen.name());
            return;
        }
        theme = chosen;
    }

    /**
     * Switches the running app to {@code chosen}: the palette's roles and the look and feel's colour defaults take its
     * colours. Components already built keep theirs, so the caller rebuilds the window right after, in the same task
     * on the event thread, before anything paints a half-switched window.
     */
    public static void switchTo(ColorTheme chosen) {
        if (!SwingUtilities.isEventDispatchThread()) {
            throw new IllegalStateException("A colour theme is switched on the event thread");
        }
        use(chosen, true);
    }

    /**
     * Builds something in {@code draft}'s colours - the palette and the look and feel's defaults - and puts back the
     * theme in use after, even when {@code build} throws. For the colour theme preview, whose sample components take
     * the draft's colours when they are built. On the event thread, which paints nothing meanwhile.
     */
    public static <T> T buildIn(ColorTheme draft, Supplier<T> build) {
        return within(draft, true, build);
    }

    /**
     * Paints in {@code draft}'s palette and puts back the theme in use after. WHY the palette alone: the components
     * took the look and feel's defaults when they were built ({@link #buildIn}), but read the palette as they paint.
     * On the event thread.
     */
    public static void paintIn(ColorTheme draft, Runnable paint) {
        within(draft, false, () -> {
            paint.run();
            return null;
        });
    }

    private static <T> T within(ColorTheme draft, boolean defaults, Supplier<T> task) {
        if (!SwingUtilities.isEventDispatchThread()) {
            throw new IllegalStateException("A colour theme preview is drawn on the event thread");
        }
        ColorTheme inUse = theme;
        use(draft, defaults);
        try {
            return task.get();
        } finally {
            use(inUse, defaults);
        }
    }

    private static void use(ColorTheme chosen, boolean defaults) {
        synchronized (ActiveTheme.class) {
            theme = chosen;
            paletteRead = true;
        }
        HudPalette.reload();
        if (defaults) HudLookAndFeel.installHudDefaults();
    }

    /** The colour the installed theme gives {@code role}, for {@link HudPalette}'s initialisation. */
    static synchronized Color color(ThemeRole role) {
        if (!paletteRead && theme == null) {
            log.error("The palette was read before a colour theme was installed; Default is used for this run");
        }
        paletteRead = true;
        return (theme == null ? ColorTheme.DEFAULT : theme).color(role);
    }
}
