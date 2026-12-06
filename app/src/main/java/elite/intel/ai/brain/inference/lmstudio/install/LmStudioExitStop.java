package elite.intel.ai.brain.inference.lmstudio.install;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.function.Consumer;
import java.util.function.Predicate;

/**
 * Stops the app's own LM Studio when the app exits, whichever part of the app has it running: the services
 * ({@link LmStudioHost}), or an install run - finished or not - while the services were stopped.
 * <p>
 * WHY one hook for both: an install that stops part-way leaves LM Studio's daemon running with no service to stop it
 * (a Windows tester's did, 2026-11-10), and a finished one hands it to the host, which must not stop it a second time
 * at exit. Only a normal exit runs it; a process killed from the task manager stops nothing.
 */
final class LmStudioExitStop {

    static final LmStudioExitStop INSTANCE = new LmStudioExitStop(
            Runtime.getRuntime()::addShutdownHook, Runtime.getRuntime()::removeShutdownHook);

    private final Consumer<Thread> addHook;
    private final Predicate<Thread> removeHook;
    private Thread hook;
    /** What {@link #hook} runs, kept so {@link #stopNow()} can run it early. */
    private Runnable armedStop;

    /**
     * @param addHook    registers a thread to run at exit; throws {@link IllegalStateException} once the app is exiting
     * @param removeHook takes a registered thread back; throws {@link IllegalStateException} once the app is exiting
     */
    LmStudioExitStop(Consumer<Thread> addHook, Predicate<Thread> removeHook) {
        this.addHook = addHook;
        this.removeHook = removeHook;
    }

    /**
     * Has {@code stop} run at exit, unless something is already armed: the first to arm keeps it, and they all stop
     * the same LM Studio. Skipped at exit when {@code lms} is gone - an uninstall already stopped and deleted it.
     */
    synchronized void arm(Path lms, Runnable stop) {
        if (hook != null) return;
        Runnable stopIfPresent = () -> {
            if (Files.exists(lms)) stop.run();
        };
        Thread next = new Thread(stopIfPresent, "lm-studio-shutdown");
        try {
            addHook.accept(next);
        } catch (IllegalStateException exiting) {
            // WHY nothing to do: the app is already exiting, and an LM Studio started this late is not this run's.
            return;
        }
        hook = next;
        armedStop = stopIfPresent;
    }

    /**
     * Stops the armed LM Studio now rather than at exit, and takes the exit stop back.
     * <p>
     * WHY: the commander moved the brain off this PC while an install run's LM Studio was still up with no host to
     * stop it, and its model would otherwise hold the graphics card's memory until the app closes.
     *
     * @return false when nothing was armed, or the app is already exiting and the hook is stopping LM Studio itself
     */
    boolean stopNow() {
        Runnable stop;
        synchronized (this) {
            if (hook == null) return false;
            stop = armedStop;
            if (!disarm()) return false;
        }
        // WHY outside the lock: lms takes seconds to unload and stop, and arm() must not wait on it.
        stop.run();
        return true;
    }

    /**
     * Takes the exit stop back, for a caller about to stop LM Studio itself.
     *
     * @return false when the app is already exiting, so the hook is stopping LM Studio and the caller must not
     */
    synchronized boolean disarm() {
        if (hook == null) return true;
        try {
            removeHook.test(hook);
        } catch (IllegalStateException exiting) {
            return false;
        }
        hook = null;
        armedStop = null;
        return true;
    }

    synchronized boolean isArmed() {
        return hook != null;
    }
}
