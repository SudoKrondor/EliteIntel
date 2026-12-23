package elite.intel.session.window;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * A developer's switch, {@code -Delite.intel.dev.withoutGame=true}: commands and queries are offered while the game
 * is closed, at its main menu or behind another window, so an integration (FrameShift Command) can be tested without
 * flying. Off for every commander, and not a setting: it is read from the command line and stored nowhere.
 * <p>
 * It lifts only the rule that the game must be loaded and in focus. An action's own conditions still apply, so one
 * that needs the ship is not offered while no ship is loaded.
 * <p>
 * Unlike the diagnostics harness, commands really run. So no key is pressed while the switch is on unless the game's
 * window is known to have the focus ({@link #blocksKeys}): a misheard command would otherwise type into the
 * developer's editor.
 */
public final class WithoutGame {

    public static final String PROPERTY = "elite.intel.dev.withoutGame";

    private static final Logger log = LogManager.getLogger(WithoutGame.class);

    private WithoutGame() {
    }

    public static boolean isAllowed() {
        return Boolean.getBoolean(PROPERTY);
    }

    /** Whether a key press must be dropped now. Always false without the switch. */
    public static boolean blocksKeys() {
        return isAllowed() && blocksKeys(GameWindowFocus.shared().current());
    }

    /** With the switch on, a platform that cannot tell which window has the focus gets no keys either. */
    static boolean blocksKeys(GameWindowFocus.State focus) {
        return focus != GameWindowFocus.State.GAME;
    }

    /** Leaves a line in the log, so a log or support bundle from such a run explains itself. */
    public static void logIfAllowed() {
        if (isAllowed()) {
            log.warn("{} is on: commands run without the game, and keys are pressed only while the game has the focus",
                    PROPERTY);
        }
    }
}
