package elite.intel.ui.motion;

import javax.swing.SwingUtilities;
import javax.swing.Timer;
import java.awt.KeyboardFocusManager;
import java.awt.Toolkit;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * The one clock every HUD animation runs on (ED_HUD_REFERENCE §14). It ticks only while one of Elite Intel's own
 * windows is the active window and something is animating, so nothing is drawn while the commander is in the game,
 * or in any other program. When it stops it ticks once more, so each animation can paint itself at rest instead of
 * freezing mid-move.
 * <p>
 * Everything happens on the event thread: the timer fires there, and animations are added and removed there.
 */
public final class HudMotion {

    /** One animation: told to repaint what moved. It reads {@link #frameMs()} for the time and asks {@link #isLive()} whether to draw motion. */
    public interface Animation {
        void tick();
    }

    /** About 60 frames a second: a light crossing a wide window moves a few pixels a frame instead of jumping. */
    static final int FRAME_MS = 16;

    private final Timer timer = new Timer(FRAME_MS, e -> tickAll());
    private final Set<Animation> animations = new LinkedHashSet<>();
    private boolean appActive;
    private long frameMs = nowMs();

    HudMotion() {
        timer.setCoalesce(true);
    }

    /** The app-wide clock, following which window is active. */
    public static HudMotion shared() {
        return Shared.INSTANCE;
    }

    /**
     * The time of the current frame, in milliseconds. WHY one time per frame rather than the clock read at each use:
     * an animation repaints the area it works out in its tick, and must then paint at that same place, or a late
     * paint lands partly outside the repainted area and the motion stutters.
     */
    public long frameMs() {
        return frameMs;
    }

    /** Whether animations should show motion now. False means paint at rest. */
    public boolean isLive() {
        return appActive;
    }

    public void add(Animation animation) {
        animations.add(animation);
        update();
    }

    public void remove(Animation animation) {
        animations.remove(animation);
        update();
    }

    void setAppActive(boolean active) {
        if (appActive == active) return;
        appActive = active;
        update();
    }

    boolean isTicking() {
        return timer.isRunning();
    }

    private void update() {
        boolean wanted = appActive && !animations.isEmpty();
        if (wanted == timer.isRunning()) return;
        if (wanted) {
            frameMs = nowMs();
            timer.start();
            return;
        }
        timer.stop();
        tickAll();
    }

    private void tickAll() {
        // WHY sync: on Linux, Java2D may hold the last frame's drawing back, so frames reach the screen in uneven bursts.
        Toolkit.getDefaultToolkit().sync();
        frameMs = nowMs();
        // WHY a copy: a one-shot animation removes itself from inside its own tick.
        for (Animation animation : new ArrayList<>(animations)) {
            animation.tick();
        }
    }

    private static long nowMs() {
        return System.nanoTime() / 1_000_000;
    }

    /** Lazy holder, so a headless test that never asks for the shared clock never touches the focus manager. */
    private static final class Shared {
        static final HudMotion INSTANCE = followingActiveWindow();

        private static HudMotion followingActiveWindow() {
            HudMotion motion = new HudMotion();
            KeyboardFocusManager focus = KeyboardFocusManager.getCurrentKeyboardFocusManager();
            motion.setAppActive(focus.getActiveWindow() != null);
            // WHY read it again later instead of trusting the event: moving between two of our own windows (the main
            // window and a dialog) passes through "no active window" for a moment, and stopping there would flicker.
            focus.addPropertyChangeListener("activeWindow",
                    e -> SwingUtilities.invokeLater(() -> motion.setAppActive(focus.getActiveWindow() != null)));
            return motion;
        }
    }
}
