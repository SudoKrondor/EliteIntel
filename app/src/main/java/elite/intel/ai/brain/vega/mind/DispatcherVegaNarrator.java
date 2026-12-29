package elite.intel.ai.brain.vega.mind;

import elite.intel.ai.brain.vega.VegaNarrator;
import elite.intel.ai.brain.vega.VegaRuntimeGeneration;
import elite.intel.ai.brain.vega.model.Urgency;
import elite.intel.ai.brain.vega.model.speech.SpeechRequest;
import elite.intel.ai.brain.vega.speech.SpeechGateway;
import elite.intel.crew.CrewStation;

import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;

/**
 * Production {@link VegaNarrator}: routes a subscriber's voicing request to the right owner - a
 * start-of-processing filler straight to the {@link SpeechGateway} (voiced, not remembered), and a narrated or
 * verbatim result to the {@link ThoughtDispatcher}'s EVENT lane (voiced, and not stored either - a gameplay
 * narration is never replayed into the commander prompt).
 * It holds no state of its own; it is the thin composition point installed into
 * {@code VegaRuntime} so gameplay subscribers reach VEGA through one door.
 */
public final class DispatcherVegaNarrator implements VegaNarrator {

    private final ThoughtDispatcher dispatcher;
    private final SpeechGateway speech;
    private final VegaRuntimeGeneration runtimeGeneration;
    /** Who speaks what this narrator is asked to voice. */
    private final CrewStation station;

    /** The narrator VEGA speaks through. */
    public DispatcherVegaNarrator(
            ThoughtDispatcher dispatcher,
            SpeechGateway speech,
            VegaRuntimeGeneration runtimeGeneration
    ) {
        this(dispatcher, speech, runtimeGeneration, CrewStation.VEGA);
    }

    private DispatcherVegaNarrator(ThoughtDispatcher dispatcher, SpeechGateway speech,
                                   VegaRuntimeGeneration runtimeGeneration, CrewStation station) {
        this.dispatcher = dispatcher;
        this.speech = speech;
        this.runtimeGeneration = runtimeGeneration;
        this.station = station;
    }

    @Override
    public VegaNarrator as(CrewStation station) {
        return station == this.station ? this : new DispatcherVegaNarrator(dispatcher, speech, runtimeGeneration, station);
    }

    @Override
    public void filler(String text, boolean urgent) {
        if (!runtimeGeneration.isActive() || text == null || text.isBlank()) {
            return;
        }
        // Start-of-processing throwaway line: straight to TTS, no thought and no memory (it carries no
        // information worth remembering).
        speech.submit(new SpeechRequest(UUID.randomUUID().toString(), text, urgency(urgent), station));
    }

    @Override
    public void narrate(String data, String instructions) {
        if (runtimeGeneration.isActive()) {
            dispatcher.submitEventReaction(data, instructions, null, Urgency.NORMAL, station);
        }
    }

    @Override
    public void narrateTo(String addressee, String data, String instructions) {
        if (runtimeGeneration.isActive()) {
            dispatcher.submitEventReaction(data, instructions, addressee, Urgency.NORMAL, station);
        }
    }

    @Override
    public void announce(String phrase, boolean urgent) {
        if (runtimeGeneration.isActive()) {
            dispatcher.submitEventVerbatim(phrase, urgency(urgent), station);
        }
    }

    @Override
    public void rephrase(String phrase, List<String> names, boolean critical, Consumer<String> voice) {
        if (runtimeGeneration.isActive()) {
            dispatcher.submitEventRephrase(phrase, names, critical, voice, station);
        }
    }

    private static Urgency urgency(boolean urgent) {
        return urgent ? Urgency.URGENT : Urgency.NORMAL;
    }
}
