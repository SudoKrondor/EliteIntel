package elite.intel.session.window;

import com.sun.jna.Platform;
import elite.intel.diagnostics.DiagnosticsMode;

import java.awt.GraphicsEnvironment;

/**
 * Whether the game's window is the one the commander is using right now.
 * <p>
 * Asked by the HUD overlay's auto-hide for the "hide when the game loses focus" setting, which opens its own
 * instance only while that setting is on, and by VEGA through {@link #shared()} on every commander turn: no command
 * or query is offered while another window has the focus. The overlay binary is not asked instead because it does
 * not know which window is the game, and teaching it would mean a Windows rebuild for every change to how the game
 * is recognised.
 */
public interface GameWindowFocus extends AutoCloseable {

    enum State {
        /** The game's window has the focus. */
        GAME,
        /** Something else has it: another program, the desktop, a native Wayland window. */
        ELSEWHERE,
        /**
         * This platform cannot say. Never a reason to hide the HUD or to refuse a command: a HUD that vanishes for
         * good, or a VEGA that refuses everything on a setup we cannot read, looks broken.
         */
        UNKNOWN
    }

    State current();

    @Override
    void close();

    /** Whether the game may have the focus: only a window known to be another one says no. */
    default boolean mayBeFocused() {
        return current() != State.ELSEWHERE;
    }

    /** The app-wide instance VEGA asks; opened on first use and never closed. */
    static GameWindowFocus shared() {
        return SharedFocus.INSTANCE;
    }

    static GameWindowFocus forThisPlatform() {
        if (Platform.isWindows()) return new WindowsGameWindowFocus();
        if (Platform.isLinux()) return new X11GameWindowFocus();
        return unknown();
    }

    /** For where there is no way to tell. */
    static GameWindowFocus unknown() {
        return new GameWindowFocus() {
            @Override
            public State current() {
                return State.UNKNOWN;
            }

            @Override
            public void close() {
            }
        };
    }
}

/**
 * Lazy holder: the native connection is opened by the first turn that asks, not at class load. A headless JVM (the
 * test suite) has no desktop to read, so it cannot say - and must not open a connection to the developer's own.
 * Neither can the diagnostics harness: it simulates the game, so there is no game window, and the developer's own
 * desktop would otherwise refuse every command it feeds.
 */
final class SharedFocus {
    static final GameWindowFocus INSTANCE = GraphicsEnvironment.isHeadless() || DiagnosticsMode.isEnabled()
            ? GameWindowFocus.unknown()
            : GameWindowFocus.forThisPlatform();

    private SharedFocus() {
    }
}
