package elite.intel.session;

/**
 * Whether Elite-Intel is holding its services back because VEGA's controls are not set - a control it presses unbound,
 * or on a chord in a blocking conflict ({@code bindforge.rules.VegaControlsReadiness}; Krondor, 2026-12-03).
 * <p>
 * One run, three states: the launch check is {@link State#CHECKING} the binds file, then the services are
 * {@link State#HOLDING} or {@link State#RELEASED}. Released is final for the run: once the services were started -
 * by the check, by a later ready read, or by the commander's hand - nothing holds them again. Every change is under
 * one lock, so a start by hand while the check still reads the disk is never overridden by the check's answer.
 * <p>
 * {@code AppController} drives it; the screens read it through {@link #shared()} - the main window opens on BindForge
 * while it holds, and BindForge's bar says why VEGA is silent.
 */
public final class VegaControlsHold {

    public enum State {
        /** The launch check has not answered yet. */
        CHECKING,
        /** The services are held back until VEGA's controls are set. */
        HOLDING,
        /** The services were let start; nothing holds them again this run. */
        RELEASED
    }

    private static final VegaControlsHold SHARED = new VegaControlsHold();

    private State state = State.CHECKING;

    /** The app-wide hold. */
    public static VegaControlsHold shared() {
        return SHARED;
    }

    /**
     * The launch check found the controls not set: hold, unless the services were already let start meanwhile.
     *
     * @return whether the hold began - {@code false} if a start by hand came first
     */
    public synchronized boolean hold() {
        if (state != State.CHECKING) return false;
        state = State.HOLDING;
        return true;
    }

    /**
     * The services are let start - the controls are set, or the commander started them by hand.
     *
     * @return whether a hold was under way and has ended now, so the screens are to be told
     */
    public synchronized boolean release() {
        boolean wasHolding = state == State.HOLDING;
        state = State.RELEASED;
        return wasHolding;
    }

    /** Whether the services are held back now. */
    public synchronized boolean holding() {
        return state == State.HOLDING;
    }

    /** A fresh hold, as at launch - for tests. */
    static VegaControlsHold fresh() {
        return new VegaControlsHold();
    }
}
