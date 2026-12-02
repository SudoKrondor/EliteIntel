package elite.intel.ui.overlay;

import com.sun.jna.Platform;

/**
 * Whether the game's window is the one the commander is using right now.
 * <p>
 * Asked by {@link HudAutoHide} for the "hide when the game loses focus" setting, and only while that setting is on,
 * so a commander who never turns it on never opens the native connection behind it. The overlay binary is not asked
 * instead because it does not know which window is the game, and teaching it would mean a Windows rebuild for every
 * change to how the game is recognised.
 */
interface GameWindowFocus extends AutoCloseable {

    enum State {
        /** The game's window has the focus. */
        GAME,
        /** Something else has it: another program, the desktop, a native Wayland window. */
        ELSEWHERE,
        /** This platform cannot say. Never a reason to hide: a HUD that vanishes for good looks broken. */
        UNKNOWN
    }

    State current();

    @Override
    void close();

    static GameWindowFocus forThisPlatform() {
        if (Platform.isWindows()) return new WindowsGameWindowFocus();
        if (Platform.isLinux()) return new X11GameWindowFocus();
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
