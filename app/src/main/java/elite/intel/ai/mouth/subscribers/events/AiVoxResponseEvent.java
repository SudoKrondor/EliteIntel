package elite.intel.ai.mouth.subscribers.events;

import elite.intel.crew.CrewStation;

import javax.annotation.Nullable;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;

public class AiVoxResponseEvent extends BaseVoxEvent {

    @Nullable private final CompletableFuture<Void> completionFuture;
    private final CrewStation station;
    private final boolean narration;

    public AiVoxResponseEvent(String textToVoice) {
        this(textToVoice, (CompletableFuture<Void>) null);
    }

    /**
     * A game-event callout one of the crew stations makes ({@code EventNarrator.say}); spoken in that officer's voice
     * while the crew is on, and heard over the away-from-ship effect like the rest of VEGA's speech.
     */
    public AiVoxResponseEvent(String textToVoice, CrewStation station) {
        super(textToVoice, false);
        this.completionFuture = null;
        this.station = Objects.requireNonNull(station, "station");
        this.narration = true;
    }

    /**
     * Carries a completion signal; the TTS pipeline must complete {@code completionFuture} after
     * audio playback finishes. Used by customCommand SPEAK steps to block until TTS is done.
     */
    public AiVoxResponseEvent(String textToVoice, @Nullable CompletableFuture<Void> completionFuture) {
        super(textToVoice, false);
        this.completionFuture = completionFuture;
        this.station = CrewStation.VEGA;
        this.narration = false;
    }

    @Nullable
    public CompletableFuture<Void> getCompletionFuture() {
        return completionFuture;
    }

    /**
     * True for a game-event callout ({@code EventNarrator.say}), false for a system response (setup, bindings, journal
     * errors, greetings), which stays dry wherever the commander is.
     */
    public boolean isNarration() {
        return narration;
    }

    /** Who says it: VEGA unless a station's callout. */
    public CrewStation station() {
        return station;
    }
}
