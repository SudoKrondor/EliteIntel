package elite.intel.crew;

import java.util.Objects;
import java.util.concurrent.Callable;
import java.util.function.Supplier;

/**
 * The station whose words this thread is producing: set around a command or query handler (the station its
 * annotation declares) and around a gameplay narration (the station that asked for it), and read by everything that
 * turns those words into speech - the analysis prompt, the narration prompt, the speech request.
 * <p>
 * WHY a scope rather than a parameter: the words come out of 280 handlers and the shared code they call (a Spansh
 * search warning, an analysis prompt built deep inside each provider's endpoint). Passing a station through every
 * one of them would change every signature on the way for a value only the last step reads. The precedent is
 * {@code Database.inCommanderFile}: one thread's work, told once where it belongs.
 * <p>
 * A thread nobody scoped reads {@link CrewStation#VEGA}, which is what every line was before the crew existed. The
 * commander's own conversation is never scoped, so it is always VEGA's.
 */
public final class SpeakingStation {

    private static final ThreadLocal<CrewStation> CURRENT = new ThreadLocal<>();

    private SpeakingStation() {
    }

    /** The station this thread speaks for, or {@link CrewStation#VEGA} outside any scope. */
    public static CrewStation current() {
        CrewStation station = CURRENT.get();
        return station == null ? CrewStation.VEGA : station;
    }

    /**
     * Runs {@code work} on this thread speaking for {@code station}, then restores whatever this thread spoke for
     * before, so a scope nested inside another one (a handler calling a narrator) unwinds cleanly.
     */
    public static <T> T call(CrewStation station, Callable<T> work) throws Exception {
        Objects.requireNonNull(station, "station");
        CrewStation previous = CURRENT.get();
        CURRENT.set(station);
        try {
            return work.call();
        } finally {
            if (previous == null) {
                CURRENT.remove();
            } else {
                CURRENT.set(previous);
            }
        }
    }

    /** As {@link #call}, for work that throws no checked exception. */
    public static <T> T get(CrewStation station, Supplier<T> work) {
        try {
            return call(station, work::get);
        } catch (RuntimeException | Error unchecked) {
            throw unchecked;
        } catch (Exception impossible) {
            throw new IllegalStateException("A supplier threw a checked exception", impossible);
        }
    }

    /** As {@link #call}, for work with no result. */
    public static void run(CrewStation station, Runnable work) {
        get(station, () -> {
            work.run();
            return null;
        });
    }
}
