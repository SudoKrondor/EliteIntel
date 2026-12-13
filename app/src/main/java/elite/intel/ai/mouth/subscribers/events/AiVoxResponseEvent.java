package elite.intel.ai.mouth.subscribers.events;

import elite.intel.crew.CrewStation;

import javax.annotation.Nullable;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;

public class AiVoxResponseEvent extends BaseVoxEvent {

    @Nullable private final CompletableFuture<Void> completionFuture;
    private final CrewStation station;

    public AiVoxResponseEvent(String textToVoice) {
        this(textToVoice, (CompletableFuture<Void>) null);
    }

    /** A game-event callout one of the crew stations makes; spoken in that officer's voice while the crew is on. */
    public AiVoxResponseEvent(String textToVoice, CrewStation station) {
        super(textToVoice, false);
        this.completionFuture = null;
        this.station = Objects.requireNonNull(station, "station");
    }

    /**
     * Carries a completion signal; the TTS pipeline must complete {@code completionFuture} after
     * audio playback finishes. Used by customCommand SPEAK steps to block until TTS is done.
     */
    public AiVoxResponseEvent(String textToVoice, @Nullable CompletableFuture<Void> completionFuture) {
        super(textToVoice, false);
        this.completionFuture = completionFuture;
        this.station = CrewStation.VEGA;
    }

    @Nullable
    public CompletableFuture<Void> getCompletionFuture() {
        return completionFuture;
    }

    /** Who says it: VEGA unless a station's callout. */
    public CrewStation station() {
        return station;
    }
}
