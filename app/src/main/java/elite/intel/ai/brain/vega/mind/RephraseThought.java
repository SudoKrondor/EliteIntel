package elite.intel.ai.brain.vega.mind;

import elite.intel.ai.brain.vega.diag.VegaDiagnostics;
import elite.intel.ai.brain.vega.model.llm.LlmRequest;
import elite.intel.ai.brain.vega.prompt.ComposedPrompt;
import elite.intel.ai.brain.vega.tools.SpeakFunction;
import elite.intel.crew.SpeakingStation;
import elite.intel.session.SystemSession;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.time.Duration;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CancellationException;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;

/**
 * Has the model say one finished announcement in other words, then voices it once. The line as written is the answer
 * to everything that can go wrong: no model, no answer in time, or an answer {@link RewordingCheck} turns down.
 */
final class RephraseThought extends Thought {

    private static final Logger log = LogManager.getLogger(RephraseThought.class);

    private final String line;
    private final List<String> names;
    private final boolean critical;
    private final Consumer<String> voice;
    /** Set by whoever speaks first, the answer or the deadline, so the line is never said twice. */
    private final AtomicBoolean settled = new AtomicBoolean();

    /**
     * @param names    the names in {@code line} that must come back letter for letter
     * @param critical whether the line is still said, as written, when the commander talks over the rewording
     * @param voice    speaks the final wording, in the voice the announcement belongs to
     */
    RephraseThought(ThoughtContext context, String line, List<String> names, boolean critical,
                    Consumer<String> voice, ThoughtDependencies dependencies) {
        super(context, dependencies);
        this.line = line;
        this.names = names;
        this.critical = critical;
        this.voice = voice;
    }

    /**
     * Speaks the line as written if nothing was said within {@code patience} of now.
     * <p>
     * WHY armed when the line is queued and not when it runs: the event lane takes one thought at a time, and a
     * "touchdown" behind a narration the model never answers would otherwise be heard most of a minute late.
     */
    void speakAsWrittenAfter(Duration patience) {
        CompletableFuture.delayedExecutor(patience.toMillis(), TimeUnit.MILLISECONDS).execute(() -> {
            if (!settle(line)) return;
            VegaDiagnostics.debug(trace(), "rephrase", "no new wording in time; the line stands as written");
            CompletableFuture<?> round = inFlight;
            if (round != null) round.cancel(true);
        });
    }

    @Override
    public void run() {
        if (settled.get()) return;
        settle(SpeakingStation.get(context.station(), this::wording));
    }

    /** The model's wording, or the line as written when there is none that can be trusted. */
    private String wording() {
        RewordingCheck check = new RewordingCheck(line, names, SystemSession.getInstance().getLanguage());
        String reworded = askModel(check.lineForModel());
        if (reworded.isBlank()) return line;
        Optional<String> problem = check.problemWith(reworded);
        if (problem.isPresent()) {
            VegaDiagnostics.debug(trace(), "rephrase", problem.get()
                    + "; the line stands as written: \"" + VegaDiagnostics.truncate(reworded) + "\"");
            return line;
        }
        VegaDiagnostics.debug(trace(), "rephrase", "\"" + VegaDiagnostics.truncate(reworded) + "\"");
        return reworded;
    }

    /** One plain-text round; blank when it brought nothing. */
    private String askModel(String asked) {
        ComposedPrompt prompt = dependencies.promptComposer().composeRephrase(asked);
        CompletableFuture<String> round = dependencies.llmGateway().completePlainText(new LlmRequest(
                newId(), prompt.messages(), prompt.tools(), prompt.profile(), trace(), maxToolCallsPerRound()));
        inFlight = round;
        if (settled.get() || isStopped()) {
            round.cancel(true); // the deadline or an interrupt raced ahead of registration
        }
        try {
            return SpeakFunction.spokenForm(round.join());
        } catch (CancellationException stopped) {
            return "";
        } catch (CompletionException failed) {
            log.warn("Rewording an announcement failed; it is spoken as written", failed);
            return "";
        } finally {
            inFlight = null;
        }
    }

    /** Voices the final wording unless something was already said or the line is no longer wanted. */
    private boolean settle(String wording) {
        if (!settled.compareAndSet(false, true)) return false;
        if (!isRuntimeActive()) return true;
        // WHY a critical line survives: spoken directly it cannot be interrupted, and rewording it must not lose it.
        if (interrupted && !critical) return true;
        voice.accept(wording);
        return true;
    }
}
