package elite.intel.ai.brain.vega.mind;

import elite.intel.ai.brain.vega.clarify.PendingClarification;
import elite.intel.ai.brain.vega.model.GameStateSnapshot;
import elite.intel.ai.brain.vega.model.ThoughtSource;
import elite.intel.ai.brain.vega.model.Urgency;
import elite.intel.crew.CrewStation;

/**
 * Immutable input-side signals for one thought. Unlike {@link ThoughtDependencies}, which owns shared services,
 * this context travels with a thought from intake through prompt construction and is discarded when that thought ends.
 */
final class ThoughtContext {

    private final ThoughtSource source;
    private final Urgency urgency;
    private final String currentInput;
    private final String matchInput;
    private final GameStateSnapshot gameStateSnapshot;
    private final PendingClarification pendingClarification;
    /**
     * Who an event line is spoken to when it is not the commander, or {@code null} for the commander.
     */
    private final String addressee;
    /**
     * The crew station an event line is spoken by; always {@link CrewStation#VEGA} for a commander turn, whose
     * conversation is VEGA's own.
     */
    private final CrewStation station;
    /** Monotonic intake timestamp retained solely to attribute one thought's latency diagnostics. */
    private final long acceptedAtNanos;

    private ThoughtContext(ThoughtSource source, Urgency urgency, String currentInput, String matchInput,
                           GameStateSnapshot gameStateSnapshot, PendingClarification pendingClarification,
                           String addressee, CrewStation station, long acceptedAtNanos) {
        this.source = source;
        this.urgency = urgency;
        this.currentInput = currentInput;
        this.matchInput = matchInput;
        this.gameStateSnapshot = gameStateSnapshot;
        this.pendingClarification = pendingClarification;
        this.addressee = addressee;
        this.station = station;
        this.acceptedAtNanos = acceptedAtNanos;
    }

    /** Builds the turn signals for a commander input, whose canonical match text may differ from its raw wording. */
    static ThoughtContext commander(Urgency urgency, String currentInput, String matchInput) {
        return commander(urgency, currentInput, matchInput, System.nanoTime(), GameStateSnapshot.capture());
    }

    /** Builds commander turn signals with the intake timestamp captured by the dispatcher. */
    static ThoughtContext commander(Urgency urgency, String currentInput, String matchInput, long acceptedAtNanos) {
        return commander(urgency, currentInput, matchInput, acceptedAtNanos, GameStateSnapshot.capture());
    }

    /** Builds commander turn signals with an already-captured immutable routing state. */
    static ThoughtContext commander(Urgency urgency, String currentInput, String matchInput,
                                    GameStateSnapshot gameStateSnapshot) {
        return commander(urgency, currentInput, matchInput, System.nanoTime(), gameStateSnapshot);
    }

    /** Builds commander turn signals with both intake time and routing state captured by the dispatcher. */
    static ThoughtContext commander(Urgency urgency, String currentInput, String matchInput, long acceptedAtNanos,
                                    GameStateSnapshot gameStateSnapshot) {
        return new ThoughtContext(ThoughtSource.COMMANDER, urgency, currentInput, matchInput,
                gameStateSnapshot, null, null, CrewStation.VEGA, acceptedAtNanos);
    }

    /**
     * Builds the turn signals for an event, whose match text is the LLM-visible event prompt, spoken by
     * {@code station} to someone other than the commander ({@code addressee}), or to the commander when it is
     * {@code null}.
     */
    static ThoughtContext event(Urgency urgency, String currentInput, String matchInput, String addressee,
                                CrewStation station) {
        return new ThoughtContext(ThoughtSource.EVENT, urgency, currentInput, matchInput,
                null, null, addressee, station, System.nanoTime());
    }

    /** Returns a commander-context copy that owns one claimed cross-turn clarification. */
    ThoughtContext withPendingClarification(PendingClarification pendingClarification) {
        if (source != ThoughtSource.COMMANDER) {
            throw new IllegalStateException("Only commander thoughts may carry a pending clarification");
        }
        return this.pendingClarification == pendingClarification ? this
                : new ThoughtContext(source, urgency, currentInput, matchInput,
                gameStateSnapshot, pendingClarification, addressee, station, acceptedAtNanos);
    }

    /** The source lane and memory role for this thought. */
    ThoughtSource source() {
        return source;
    }

    /** The urgency chosen when this thought was accepted by the dispatcher. */
    Urgency urgency() {
        return urgency;
    }

    /** The raw user/event text retained for command execution and intake diagnostics. */
    String currentInput() {
        return currentInput;
    }

    /** The canonical input used for tool selection and prompt construction. */
    String matchInput() {
        return matchInput;
    }

    /**
     * The text to retain if this turn reaches a memory-producing settlement: canonical commander wording, or the
     * original event stimulus. Event match text may be an expanded LLM prompt rather than the stimulus itself, so
     * it must not be stored.
     */
    String memoryInput() {
        return source == ThoughtSource.COMMANDER ? matchInput : currentInput;
    }

    /** The immutable game-state inputs used for every visibility decision in this commander turn. */
    GameStateSnapshot gameStateSnapshot() {
        return gameStateSnapshot;
    }

    /** The clarification atomically claimed for this commander turn, or {@code null} for a fresh turn. */
    PendingClarification pendingClarification() {
        return pendingClarification;
    }

    /**
     * Who this event line is spoken to, or {@code null} when it is the commander (every commander turn).
     */
    String addressee() {
        return addressee;
    }

    /** The crew station this thought's lines are spoken by. */
    CrewStation station() {
        return station;
    }

    /** Monotonic timestamp at which this thought's input was accepted, used only for latency diagnostics. */
    long acceptedAtNanos() {
        return acceptedAtNanos;
    }
}
