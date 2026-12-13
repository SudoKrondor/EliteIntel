package elite.intel.ai.brain.vega.speech;

import elite.intel.ai.brain.vega.model.Urgency;
import elite.intel.ai.brain.vega.model.speech.SpeechRequest;
import elite.intel.ai.mouth.subscribers.VocalisationRouter;
import elite.intel.ai.mouth.subscribers.events.AiVoxResponseEvent;
import elite.intel.ai.mouth.subscribers.events.TTSInterruptEvent;
import elite.intel.ai.mouth.subscribers.events.VocalisationRequestEvent;
import elite.intel.crew.Crew;
import elite.intel.crew.CrewStation;
import elite.intel.eventbus.GameEventBus;

import java.util.concurrent.CancellationException;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * {@link SpeechGateway} backed by the existing TTS pipeline. A {@link SpeechRequest} is published as a
 * {@link VocalisationRequestEvent} carrying a completion future that the active {@code MouthInterface}
 * (Supertonic or Google) completes when playback finishes (or when speech is interrupted/drained); that
 * future is returned to the caller, so the gateway is provider-agnostic and never touches the audio.
 * <p>
 * Voice: a line carries the crew station speaking it, and the gateway names that station's voice on the request
 * when the ship's crew is on and the officer has a voice of its own. Otherwise - VEGA, or a crew that is off - it
 * names none, and the Mouth speaks the ship's voice exactly as it did before the crew existed. The request also
 * carries the station heard, so the HUD labels an officer's line with its role rather than the ship's name.
 * <p>
 * Interruption: {@code URGENT} speech preempts whatever is currently playing via a {@link TTSInterruptEvent}
 * before enqueueing. Cancelling the returned future targets that exact request. The active Mouth owns the
 * authoritative speaking-state transitions after it synchronously claims the published request.
 */
public final class VegaSpeechGateway implements SpeechGateway {

    /**
     * Origin marker on the vocalisation event; VEGA voice is an AI response to the commander.
     */
    private static final Class<AiVoxResponseEvent> ORIGIN = AiVoxResponseEvent.class;

    private final Consumer<Object> publisher;
    /** How a station's line is heard: who says it, and in which voice (see {@link Crew#voiceOf}). */
    private final Function<CrewStation, Crew.Voice> voiceResolver;

    /**
     * Production constructor: publishes on the shared {@link GameEventBus}, in the voice of the station speaking.
     */
    public VegaSpeechGateway() {
        this(GameEventBus::publish, Crew::voiceOf);
    }

    /**
     * Test seam: inject a capturing publisher to avoid the real event bus. Every line is in the ship's own voice.
     */
    VegaSpeechGateway(Consumer<Object> publisher) {
        this(publisher, station -> Crew.Voice.VEGA);
    }

    /** Test seam: a capturing publisher and how each station is heard. */
    VegaSpeechGateway(Consumer<Object> publisher, Function<CrewStation, Crew.Voice> voiceResolver) {
        this.publisher = publisher;
        this.voiceResolver = voiceResolver;
    }

    @Override
    public CompletableFuture<Void> submit(SpeechRequest request) {
        CompletableFuture<Void> done = new CompletableFuture<>();
        done.whenComplete((v, ex) -> {
            if (done.isCancelled() || ex instanceof CancellationException) {
                publisher.accept(new TTSInterruptEvent(request.requestId()));
            }
        });
        // Urgent speech jumps ahead of whatever is currently playing.
        if (request.urgency() == Urgency.URGENT) {
            publisher.accept(new TTSInterruptEvent());
        }
        VocalisationRequestEvent event = VocalisationRequestEvent.trackedVega(
                request.requestId(), request.text(), voiceResolver.apply(request.station()), ORIGIN, true, done);
        try {
            publisher.accept(event);
            VocalisationRouter.rejectIfNoMouthClaims(event);
        } catch (RuntimeException failure) {
            if (!event.handle().rejectIfUnclaimed(failure)) {
                event.handle().fail(failure);
            }
        }
        return done;
    }
}
