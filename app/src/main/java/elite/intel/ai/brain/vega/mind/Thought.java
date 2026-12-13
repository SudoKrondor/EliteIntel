package elite.intel.ai.brain.vega.mind;

import com.google.gson.JsonObject;
import elite.intel.ai.brain.AIConstants;
import elite.intel.ai.brain.health.MistralFundingRefusal;
import elite.intel.ai.brain.i18n.ResponseTextProvider;
import elite.intel.ai.brain.vega.confirm.ConfirmationCoordinator;
import elite.intel.ai.brain.vega.diag.VegaDiagnostics;
import elite.intel.ai.brain.vega.llm.LlmGateway;
import elite.intel.ai.brain.vega.memory.VegaMemoryPolicy;
import elite.intel.ai.brain.vega.model.IntelActionCategory;
import elite.intel.ai.brain.vega.model.ThoughtSource;
import elite.intel.ai.brain.vega.model.Urgency;
import elite.intel.ai.brain.vega.model.execution.ExecutionRequest;
import elite.intel.ai.brain.vega.model.llm.*;
import elite.intel.ai.brain.vega.model.memory.MemoryRecord;
import elite.intel.ai.brain.vega.model.speech.SpeechRequest;
import elite.intel.ai.brain.vega.prompt.ComposedPrompt;
import elite.intel.ai.brain.vega.prompt.Fact;
import elite.intel.ai.brain.vega.prompt.PromptXml;
import elite.intel.ai.brain.vega.tools.SpeakFunction;
import elite.intel.ai.brain.vega.tools.SystemFunctionResultFields;
import elite.intel.ai.mouth.SpeechEmotes;
import elite.intel.crew.CrewStation;
import elite.intel.crew.SpeakingStation;
import elite.intel.i18n.Language;
import elite.intel.session.SystemSession;
import elite.intel.util.json.JsonUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.time.Instant;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * A unit of work of the consciousness: the parts shared by every kind of thought. It holds its turn-scoped
 * input signals and shared collaborators, and provides the building blocks - assembling the prompt,
 * running a single interruptible LLM round, executing a tool call, and publishing completed memory records.
 * <p>
 * It owns no thinking loop. Each concrete kind drives its own {@link #run}: {@link CommanderThought} the full
 * tool-calling round with dangerous-action confirmation, {@link EventThought} a single short round (or a verbatim
 * line) that phrases a subscriber's reaction. Completed dialogue, query, and event records are published atomically.
 * <p>
 * Threading: the cognitive part starts on a dispatcher lane thread; detached completion may run on an execution
 * thread. {@link #interrupt} cooperates through a volatile flag and cancellation of the owned future.
 */
public abstract class Thought {

    private static final Logger log = LogManager.getLogger(Thought.class);

    /** Monotonic sequence backing the short per-thought {@link #trace} id, so concurrent lanes are told apart in the log. */
    private static final AtomicInteger TRACE_SEQ = new AtomicInteger();
    /** Existing localized service phrase for a command/query/macro execution that could not complete. */
    private static final String CANNOT_EXECUTE_KEY = "handler.common.cantDoNow";
    /**
     * Localized service phrase for a turn lost because the LLM provider never answered, not because the request was impossible.
     */
    private static final String SERVICE_UNREACHABLE_KEY = "handler.common.aiServiceUnreachable";
    /**
     * What a round that ran out of time reports: the provider did not answer.
     */
    private static final LlmResult NO_ANSWER = new LlmResult(LlmResult.Status.SERVICE_UNAVAILABLE, List.of());

    /** Stable per-thought diagnostic tag ({@code SOURCE#n}), correlating every SYSTEM LOG line of this one thought. */
    private final String trace;
    /** Immutable input-side signals born with this thought; distinct from service-owning {@link #dependencies}. */
    protected final ThoughtContext context;
    protected final ThoughtDependencies dependencies;

    /** Set by {@link #interrupt} from another thread; a run honors it at step boundaries. */
    protected volatile boolean interrupted;
    /** The currently owned LLM, confirmation, or detached-handler future, or null. */
    protected volatile CompletableFuture<?> inFlight;
    /** Linearizes a completed memory publication against interruption of this thought. */
    private final Object settlementPublicationLock = new Object();
    /**
     * Marker used to report the latency until this turn first begins tool execution. Set on the lane thread by
     * the turn's first call and read by any later call of the same turn, which a batch runs on the thread that
     * completed the call before it; the settlement chain's happens-before is what makes that read safe.
     */
    private boolean firstToolStarted;

    /** Set when the model never answered this thought; its lane then drops the queued thoughts that need the model. */
    private volatile boolean endedWithoutAnAnswer;

    /** Creates a thought from its immutable turn signals and the shared service context. */
    protected Thought(ThoughtContext context, ThoughtDependencies dependencies) {
        this.context = context;
        this.dependencies = dependencies;
        this.trace = context.source() + "#" + TRACE_SEQ.incrementAndGet();
    }

    /**
     * The per-thought diagnostic tag ({@code SOURCE#n}); every {@link VegaDiagnostics} line of this thought carries it.
     */
    public final String trace() {
        return trace;
    }

    /** Returns the elapsed time since the dispatcher accepted this turn, for diagnostics only. */
    final long elapsedSinceAcceptanceMillis() {
        return TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - context.acceptedAtNanos());
    }

    // --- factories (the public construction API; each returns the matching concrete kind) ---

    /** Creates a thought from a commander reply. */
    public static Thought commander(Urgency urgency, String input, ThoughtDependencies dependencies) {
        return commander(ThoughtContext.commander(urgency, input, input), dependencies);
    }

    /**
     * As above, but with a separate canonical {@code matchInput} (e.g. an STT-corrected form) used for
     * tool selection, the LLM-visible current input, and commander memory; raw {@code input} stays with execution.
     */
    public static Thought commander(Urgency urgency, String input, String matchInput, ThoughtDependencies dependencies) {
        return commander(ThoughtContext.commander(urgency, input, matchInput), dependencies);
    }

    /** Creates a commander thought from turn signals already prepared by the dispatcher. */
    static Thought commander(ThoughtContext context, ThoughtDependencies dependencies) {
        return new CommanderThought(context, dependencies);
    }

    /**
     * Creates a reactive thought from a gameplay subscriber's {@link elite.intel.ai.brain.vega.VegaNarrator} call:
     * VEGA phrases the supplied event data and speaks it. Data and instructions exist only in this LLM request; after a
     * successful round the narration is voiced and not stored.
     */
    public static Thought eventReaction(Urgency urgency, String stimulus, String instructions,
                                        ThoughtDependencies dependencies) {
        return eventReaction(urgency, stimulus, instructions, null, CrewStation.VEGA, dependencies);
    }

    /**
     * As above, spoken by {@code station}, for a line spoken to {@code addressee} rather than the commander - a
     * reply over comms to an NPC. A {@code null} addressee is the commander.
     */
    public static Thought eventReaction(Urgency urgency, String stimulus, String instructions, String addressee,
                                        CrewStation station, ThoughtDependencies dependencies) {
        String eventData = boundTransientInput(stimulus, VegaMemoryPolicy.eventDataMaxChars());
        StringBuilder promptInput = new StringBuilder(PromptXml.element("event_data", eventData));
        if (instructions != null && !instructions.isBlank()) {
            promptInput.append("\n\n")
                    .append(PromptXml.element("narration_instructions", boundTransientInput(
                            instructions, VegaMemoryPolicy.eventInstructionsMaxChars())));
        }
        return new EventThought(
                ThoughtContext.event(urgency, eventData, promptInput.toString(), addressee, station), dependencies);
    }

    /**
     * Creates a verbatim reactive thought from a gameplay subscriber that already has a finished phrase: it is
     * voiced as-is (no LLM) and not stored.
     */
    public static Thought eventVerbatim(Urgency urgency, String phrase, ThoughtDependencies dependencies) {
        return eventVerbatim(urgency, phrase, CrewStation.VEGA, dependencies);
    }

    /** As above, spoken by {@code station}. */
    public static Thought eventVerbatim(Urgency urgency, String phrase, CrewStation station,
                                        ThoughtDependencies dependencies) {
        return new EventThought(ThoughtContext.event(urgency, phrase, phrase, null, station), phrase, dependencies);
    }

    /**
     * Creates a reflex thought for one safe action selected by an exact reflex. It runs on the commander lane
     * like a {@link CommanderThought} but skips the LLM entirely. Commands remain outside memory; completed
     * queries publish a commander/VEGA QUERY pair.
     */
    public static Thought reflex(Urgency urgency, String input, String commandId, ThoughtDependencies dependencies) {
        return reflex(ThoughtContext.commander(urgency, input, input), commandId, new JsonObject(), dependencies);
    }

    /**
     * Creates a reflex thought from turn signals already prepared by the dispatcher, running the action with the
     * arguments its alias supplied (empty when the action takes none).
     */
    static Thought reflex(ThoughtContext context, String commandId, JsonObject arguments,
                          ThoughtDependencies dependencies) {
        return new ReflexThought(context, commandId, arguments, dependencies);
    }

    /** Runs this thought on the lane thread. Each concrete kind drives its own lifecycle. */
    public abstract void run();

    /**
     * Whether this thought cannot do anything without an answer from the model, so a queued one is dropped once the
     * turn ahead of it ended with the model not answering ({@link #endedWithoutAnAnswer()}). Default: no.
     */
    boolean needsTheModel() {
        return false;
    }

    /**
     * Whether this thought ended because the model never answered - unreachable, refused, or past the deadline.
     * Read by its lane once the thought's cognitive stage returns.
     */
    final boolean endedWithoutAnAnswer() {
        return endedWithoutAnAnswer;
    }

    /**
     * This thought was dropped from its lane's queue and never ran: a clarification it claimed at submit goes back,
     * so the commander's repeat of the answer - the dropping turn told them to try again - still resumes the action.
     * WHY: the claim happens at submit, before the queue, and a dropped answer otherwise took VEGA's question with it.
     */
    final void dropped() {
        if (context.pendingClarification() != null) {
            dependencies.clarificationCoordinator().giveBack(context.pendingClarification());
        }
    }

    /** Records that the model never answered this thought, so its lane drops the queued thoughts that need it. */
    protected final void markEndedWithoutAnAnswer() {
        endedWithoutAnAnswer = true;
    }

    /**
     * Starts the lane-owned lifecycle and returns its real completion. The default is synchronous; thoughts that
     * detach slow handler work override this so the lane worker may accept the next turn while lifecycle tracking,
     * watchdog interruption, and {@code isIdle()} continue until the detached work settles.
     */
    CompletableFuture<Void> startLifecycle() {
        if (isStopped()) {
            return CompletableFuture.completedFuture(null);
        }
        try {
            run();
            return CompletableFuture.completedFuture(null);
        } catch (Throwable failure) {
            return CompletableFuture.failedFuture(failure);
        }
    }

    /**
     * IntelAction categories this thought may use - the single input to game-tool selection. Default: the
     * access policy's categories for this thought's source (COMMANDER -> QUERY/ACTION/MACRO; EVENT -> none,
     * since a reactive {@link EventThought} only phrases pre-digested subscriber data, so the one reducer call
     * offers no game tools).
     */
    protected Set<IntelActionCategory> allowedCategories() {
        return dependencies.intelActionAccessPolicy().allowedCategories(source());
    }

    /**
     * System tools offered to the LLM for this thought. An LLM-driven thought overrides this; other thought types
     * inherit the empty default.
     */
    protected List<LlmToolDefinition> systemTools(List<LlmToolDefinition> gameTools) {
        return List.of();
    }

    /**
     * How many function calls this thought can settle in one round. The default of one keeps every thought that
     * reads a single invocation honest: the gateway repairs a longer response instead of letting calls be
     * silently dropped here. Only a thought that really executes a batch raises it.
     */
    protected int maxToolCallsPerRound() {
        return 1;
    }

    /**
     * One LLM round, registered as the interruptible in-flight handle. A provider/transport failure or an
     * interrupt-driven cancellation (exceptional future) is treated as no usable result.
     */
    protected LlmResult submitRound(List<LlmMessage> flow, List<LlmToolDefinition> tools, PromptCacheProfile profile) {
        if (isStopped()) {
            return null;
        }
        int maxCalls = maxToolCallsPerRound();
        VegaDiagnostics.debug(trace, "llm", "request: tools=" + tools.size() + " messages=" + flow.size()
                + (maxCalls > 1 ? " max-calls=" + maxCalls : ""));
        CompletableFuture<LlmResult> future = dependencies.llmGateway()
                .submit(new LlmRequest(newId(), List.copyOf(flow), tools, profile, trace, maxCalls));
        inFlight = future;
        if (isStopped()) {
            future.cancel(true); // interrupt raced ahead of registration: cancel now so join unblocks
        }
        // Time the whole round: the gateway runs its repair/retry synchronously within this one future, so the
        // elapsed covers every physical call, separating LLM latency from the turn's exec/confirmation time.
        long startedMillis = System.currentTimeMillis();
        try {
            LlmResult result = future.join();
            VegaDiagnostics.debug(trace, "llm",
                    describeResult(result) + " | " + (System.currentTimeMillis() - startedMillis) + " ms");
            return result;
        } catch (RuntimeException llmFailure) {
            if (!isStopped() && LlmGateway.isTimeout(llmFailure)) {
                // WHY a result, not null: the provider never answered, which is "the service did not answer" -
                // not a failure of this turn's own code. A Windows tester's local model, still slow from its first
                // load, ran past the deadline and the commander heard "I can't do that right now" (2026-11-10).
                log.warn("VEGA LLM round got no answer within the deadline: {}", llmFailure.getMessage());
                VegaDiagnostics.debug(trace, "llm", "response: no answer within the deadline");
                return NO_ANSWER;
            }
            if (!isStopped()) {
                // A provider/transport failure (not an interrupt-driven cancel) - surface the cause.
                log.warn("VEGA LLM round failed; treating as no usable result", llmFailure);
            }
            VegaDiagnostics.debug(trace, "llm", isStopped() ? "response: cancelled" : "response: failed");
            return null;
        } finally {
            inFlight = null;
        }
    }

    /**
     * One-line diagnostic for an LLM result: the tool-calls (or {@code none}/{@code INVALID}), the provider
     * finish reason, and the length + snippet of any free text the model returned alongside the tool-calls -
     * which the consciousness turn discards. A non-zero {@code dropped-text} means the model "answered" as plain
     * text instead of a {@code speak} call, which reads in the log as a silent turn (see LlmResult.droppedText).
     */
    private static String describeResult(LlmResult result) {
        if (result == null) {
            return "response: none";
        }
        StringBuilder sb = new StringBuilder(result.isValid()
                ? "response: " + VegaDiagnostics.calls(result.toolInvocations())
                : "response: INVALID");
        if (result.finishReason() != null) {
            sb.append(" | finish=").append(result.finishReason());
        }
        // Only surface dropped free text when there is some: a silent turn (model "answered" as plain text
        // instead of a speak call) is the anomaly worth seeing; the common zero case is noise.
        String dropped = result.droppedText();
        if (dropped != null && !dropped.isBlank()) {
            sb.append(" | dropped-text=").append(dropped.length())
                    .append(": \"").append(VegaDiagnostics.truncate(dropped)).append("\"");
        }
        return sb.toString();
    }

    /** This turn's reduced game tools, when reducing them started, and how long it took. */
    protected record ReducedGameTools(List<LlmToolDefinition> tools, long startedNanos, long reducerMillis) {
    }

    /** Reduces the game tools this turn may offer; {@link #composeInitialPrompt(ReducedGameTools)} takes the result. */
    protected final ReducedGameTools reduceGameTools() {
        long reducerStartedNanos = System.nanoTime();
        List<LlmToolDefinition> gameTools = selectedGameTools();
        return new ReducedGameTools(gameTools, reducerStartedNanos, elapsedMillis(reducerStartedNanos));
    }

    /** Assembles the seed prompt: reduced game tools, system tools, recent history, and live fact candidates. */
    protected ComposedPrompt composeInitialPrompt() {
        return composeInitialPrompt(reduceGameTools());
    }

    /** Assembles the seed prompt around game tools already reduced for this turn. */
    protected ComposedPrompt composeInitialPrompt(ReducedGameTools reduced) {
        long composeStartedNanos = reduced.startedNanos();
        List<LlmToolDefinition> gameTools = reduced.tools();
        long reducerMillis = reduced.reducerMillis();
        List<LlmToolDefinition> sysTools = systemTools(gameTools);
        long historyStartedNanos = System.nanoTime();
        List<MemoryRecord> history = dependencies.memoryGateway().readRecentHistory();
        long historyMillis = elapsedMillis(historyStartedNanos);
        long factsStartedNanos = System.nanoTime();
        List<Fact> candidates = factCandidates();
        long factsMillis = elapsedMillis(factsStartedNanos);
        long promptStartedNanos = System.nanoTime();
        ComposedPrompt composed = dependencies.promptComposer().compose(
                source(), context.matchInput(), gameTools, sysTools, history, candidates,
                context.pendingClarification(), context.addressee());
        long promptMillis = elapsedMillis(promptStartedNanos);
        // The game-tool count and list are already owned by the reduce line (kept=N -> [...]) and the total sent is
        // owned by the llm request line (tools=N); compose reports only what it adds to the prompt - the system
        // tools, grounding facts, and recent-history depth - so no tool count is repeated across lines.
        VegaDiagnostics.debug(trace, "compose",
                "sysTools=" + VegaDiagnostics.names(sysTools)
                        + " facts=" + candidates.size() + " history=" + history.size()
                        + " | reduce=" + reducerMillis + " ms"
                        + " history=" + historyMillis + " ms"
                        + " facts=" + factsMillis + " ms"
                        + " prompt=" + promptMillis + " ms"
                        + " total=" + elapsedMillis(composeStartedNanos) + " ms");
        // Show the actual source-tagged live facts, one per line as in the prompt, numbered i/total so multiple
        // grounding facts are easy to count and reference.
        int factNo = 0;
        for (Fact fact : candidates) {
            VegaDiagnostics.debug(trace, "facts",
                    (++factNo) + "/" + candidates.size() + " " + VegaDiagnostics.fact(fact));
        }
        return composed;
    }

    /**
     * Host-provided live facts to append to the system prompt. Default none; a COMMANDER thought overrides it.
     */
    protected List<Fact> factCandidates() {
        return List.of();
    }

    /**
     * The single point where game tools are formed. Normal candidates are reduced from the current input; a
     * claimed clarification target is re-resolved by id against this turn's visibility snapshot and prepended.
     */
    private List<LlmToolDefinition> selectedGameTools() {
        Set<IntelActionCategory> categories = allowedCategories();
        List<LlmToolDefinition> selected = dependencies.reducer().selectTools(
                categories, context.matchInput(), null, context.gameStateSnapshot());
        var pending = context.pendingClarification();
        if (pending == null) {
            return selected;
        }

        var target = dependencies.reducer().findToolById(
                categories, pending.actionId(), context.gameStateSnapshot());
        if (target.isEmpty()) {
            VegaDiagnostics.debug(trace, "clarify",
                    "target unavailable in current state: " + pending.actionId());
            return selected;
        }

        Map<String, LlmToolDefinition> merged = new LinkedHashMap<>();
        merged.put(target.get().name(), target.get());
        selected.forEach(tool -> merged.putIfAbsent(tool.name(), tool));
        VegaDiagnostics.debug(trace, "clarify", "re-offered target " + pending.actionId());
        return List.copyOf(merged.values());
    }

    private static long elapsedMillis(long startedNanos) {
        return TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - startedNanos);
    }

    /** Submits one tool-call and attributes its execution latency to this thought without awaiting it. */
    protected CompletableFuture<JsonObject> submitExecution(LlmToolInvocation inv) {
        if (isStopped()) {
            return CompletableFuture.failedFuture(
                    new CancellationException("VEGA runtime generation is no longer active"));
        }
        // Only game tools (command/query/macro) dump their call+args here. System functions have dedicated
        // diagnostic lines, so their raw call would only be a redundant copy. Every failure is still surfaced.
        if (dependencies.actionTypeResolver().resolve(inv.name()).isGameAction()) {
            VegaDiagnostics.debug(trace, "exec", inv.name() + VegaDiagnostics.args(inv.arguments()));
        }
        if (!firstToolStarted) {
            firstToolStarted = true;
            VegaDiagnostics.debug(trace, "latency", "time-to-first-tool=" + elapsedSinceAcceptanceMillis() + " ms");
        }
        long executionStartedNanos = System.nanoTime();
        CompletableFuture<JsonObject> future = dependencies.executionGateway()
                .submit(new ExecutionRequest(newId(), inv.name(), inv.arguments(), originalExecutionInputFor(inv),
                        matchExecutionInputFor(inv), dependencies.runtimeGeneration().generationId()));
        future.whenComplete((ignored, failure) -> VegaDiagnostics.debug(trace, "exec-time",
                inv.name() + "=" + elapsedMillis(executionStartedNanos) + " ms"));
        return future;
    }

    /**
     * Gives a resumed target both the originating order and the terse parameter reply. A superseding action sees
     * only the current words, so handler-level fallback parsing cannot accidentally inherit the abandoned order.
     */
    private String originalExecutionInputFor(LlmToolInvocation inv) {
        var pending = context.pendingClarification();
        return pending != null && pending.actionId().equals(inv.name())
                ? pending.originalInput() + "\n" + context.currentInput()
                : context.currentInput();
    }

    /** Mirrors the execution input using the canonical wording shown to the model. */
    private String matchExecutionInputFor(LlmToolInvocation inv) {
        var pending = context.pendingClarification();
        return pending != null && pending.actionId().equals(inv.name())
                ? pending.originalInput() + "\n" + context.matchInput()
                : context.matchInput();
    }

    /** Runs one tool call via the execution gateway; a failed call becomes a structured local error result. */
    protected JsonObject execute(LlmToolInvocation inv) {
        try {
            return submitExecution(inv).join();
        } catch (RuntimeException failed) {
            VegaDiagnostics.debug(trace, "exec", inv.name() + " failed: " + VegaDiagnostics.truncate(String.valueOf(failed.getMessage())));
            return executionError(inv.name(), failed);
        }
    }

    /**
     * A failed execution rendered as an error result the LLM can read (the cause is unwrapped if present).
     */
    protected static JsonObject executionError(String tool, Throwable failed) {
        Throwable cause = failed.getCause() != null ? failed.getCause() : failed;
        JsonObject error = new JsonObject();
        error.addProperty("error", String.valueOf(cause.getMessage()));
        error.addProperty("tool", tool);
        return error;
    }

    /**
     * Commits one complete conversational turn from the input retained by this thought's context and the LLM's
     * non-blank spoken reply. Both entries are built before publication and admitted through one runtime-generation
     * fence; command feedback, clarification prompts, and service phrases must not call this method because none is
     * an LLM dialogue reply.
     */
    protected void recordDialoguePair(String reply) {
        if (isStopped() || reply == null || reply.isBlank()) {
            return;
        }
        // WHY stripped: a remembered emote is copied into the next reply, and the next, until every line laughs.
        MemoryRecord record = MemoryRecord.dialogue(Instant.now(), context.memoryInput(), SpeechEmotes.strip(reply));
        boolean recorded = publishSettlement(() -> dependencies.memoryGateway().write(record));
        if (recorded) {
            VegaDiagnostics.debug(trace, "memory", "record dialogue");
        }
    }

    /** The text a {@code speak} invocation carries (the words to vocalize), or empty when absent. */
    protected static String spokenTextOf(LlmToolInvocation speak) {
        return SpeakFunction.textOf(speak.arguments());
    }

    /**
     * Applies the shared memory and speech policy for completed game-tool outcomes. The handler's own words are
     * spoken by the station the tool declares. The shared failure phrase is VEGA's, because it is the app saying
     * something went wrong, not an officer reporting.
     */
    protected void settleToolOutcome(LlmToolInvocation inv, JsonObject result) {
        if (!isRuntimeActive()) {
            return;
        }
        CrewStation station = spokenTextOf(result).isBlank()
                ? CrewStation.VEGA
                : dependencies.actionTypeResolver().stationOf(inv.name());
        SpeakingStation.run(station, () -> settleToolOutcomeAs(inv, result));
    }

    private void settleToolOutcomeAs(LlmToolInvocation inv, JsonObject result) {
        switch (dependencies.actionTypeResolver().resolve(inv.name())) {
            case QUERY -> settleQueryOutcome(result);
            case COMMAND -> {
                String outcome = spokenOutcomeText(result);
                if (!outcome.isBlank()) {
                    voice(outcome, false);
                }
            }
            case MACRO -> {
                // Successful macros narrate their own SPEAK steps. A failed macro otherwise has no user-visible
                // completion at all, so publish the shared failure phrase instead.
                if (isExecutionFailure(result)) {
                    String failure = spokenOutcomeText(result);
                    voice(failure, false);
                }
            }
            case SYSTEM, UNKNOWN -> { /* no generic speech or memory write; the function owns any side effects */ }
        }
    }

    /**
     * Settles every QUERY path. Failures are voiced but never remembered; a successful non-blank answer is stored
     * with the commander input as one pair and then voiced. Interrupted, cancelled and empty queries leave no
     * memory. The settlement lock prevents a late handler from publishing after interruption won the race.
     *
     */
    private void settleQueryOutcome(JsonObject result) {
        if (!isRuntimeActive()) {
            return;
        }
        if (isExecutionFailure(result)) {
            String failure = spokenOutcomeText(result);
            if (!failure.isBlank()) {
                voice(failure, false);
            }
            return;
        }

        String answer = spokenTextOf(result);
        if (answer.isBlank()) {
            return;
        }
        publishQueryAnswer(answer);
    }

    /**
     * Publishes one completed query answer as the commander/VEGA pair and voices it. Write and speech are
     * one settlement, so an interrupted turn leaves neither. A thought that settles several calls against one
     * utterance overrides this, voices the answer as it arrives and uses
     * {@link #recordQueryAnswerWithoutVoicing} once at the end of the turn instead.
     */
    protected void publishQueryAnswer(String answer) {
        if (isStopped() || answer == null || answer.isBlank()) {
            return;
        }
        MemoryRecord record = MemoryRecord.query(Instant.now(), context.memoryInput(), answer);
        publishQueryRecord(() -> {
            dependencies.memoryGateway().write(record);
            voice(answer, false);
        });
    }

    /**
     * Writes one completed question/answer pair for a caller that has already voiced the answer itself.
     */
    protected void recordQueryAnswerWithoutVoicing(String answer) {
        if (isStopped() || answer == null || answer.isBlank()) {
            return;
        }
        MemoryRecord record = MemoryRecord.query(Instant.now(), context.memoryInput(), answer);
        publishQueryRecord(() -> dependencies.memoryGateway().write(record));
    }

    /**
     * Admits one query publication through the settlement fence and reports it once when it is admitted.
     */
    private void publishQueryRecord(Runnable publication) {
        if (publishSettlement(publication)) {
            VegaDiagnostics.debug(trace, "memory", "record query");
        }
    }

    /** The handler-provided spoken text in a tool result, or empty when absent. */
    protected static String spokenTextOf(JsonObject result) {
        return result == null ? "" : JsonUtils.getAsStringOrEmpty(result, AIConstants.PROPERTY_TEXT_TO_SPEECH_RESPONSE);
    }

    /**
     * Returns the handler-provided reply, or the localized failure phrase for an error result that supplied no
     * speakable text. This keeps execution details in diagnostics while the commander always receives a clear
     * outcome.
     */
    protected static String spokenOutcomeText(JsonObject result) {
        String handlerText = spokenTextOf(result);
        return !handlerText.isBlank() || !isExecutionFailure(result) ? handlerText : executionFailurePhrase();
    }

    private static boolean isExecutionFailure(JsonObject result) {
        return result != null && result.has(SystemFunctionResultFields.ERROR);
    }

    /** Returns the fixed localized phrase used when a command, query, or macro execution fails. */
    protected static String executionFailurePhrase() {
        return servicePhrase(CANNOT_EXECUTE_KEY);
    }

    /**
     * Returns the fixed localized phrase for a turn the provider never answered. Distinct from
     * {@link #executionFailurePhrase()} on purpose: "I can't do that right now" reads as a refusal of the
     * request the commander just made, which sends them looking for a fault in a feature that is working.
     */
    protected static String serviceUnreachablePhrase() {
        // WHY: "try again in a moment" told commanders on an unfunded Mistral account to wait for a bug fix.
        if (MistralFundingRefusal.lastRefusal()) {
            return MistralFundingRefusal.phrase();
        }
        return servicePhrase(SERVICE_UNREACHABLE_KEY);
    }

    private static String servicePhrase(String key) {
        Language language = SystemSession.getInstance().getLanguage();
        return ResponseTextProvider.getText(language, key);
    }

    /**
     * Voices a non-blank phrase through the speech gateway (mission-critical -> urgent/preempting channel), spoken
     * by the station this thread speaks for: VEGA on the commander lane, the tool's station while its outcome
     * settles, the narration's station on the event lane.
     */
    protected void voice(String text, boolean critical) {
        if (!isRuntimeActive() || text == null || text.isBlank()) {
            return;
        }
        CrewStation station = SpeakingStation.current();
        VegaDiagnostics.debug(trace, "voice", (critical ? "urgent " : "") + stationTag(station)
                + "\"" + VegaDiagnostics.truncate(text) + "\"");
        dependencies.speechGateway().submit(
                new SpeechRequest(newId(), text, critical ? Urgency.URGENT : Urgency.NORMAL, station));
    }

    /** Names the station in a "voice:" diagnostic line, so a support bundle shows who was asked to say it. */
    private static String stationTag(CrewStation station) {
        return station.isVega() ? "" : station.name().toLowerCase(Locale.ROOT) + " ";
    }

    /**
     * Interrupts the thought from another thread: raises the interrupt flag and cancels the awaited
     * future so the lane thread unblocks and dies. It never cancels a started action or macro and
     * writes no memory itself; an incomplete commander turn has no pair to publish.
     */
    public final void interrupt() {
        CompletableFuture<?> current;
        synchronized (settlementPublicationLock) {
            interrupted = true;
            current = inFlight;
        }
        if (current != null) {
            current.cancel(true);
        }
    }

    /** Runs one all-or-nothing settlement publication unless interruption/runtime shutdown won first. */
    private boolean publishSettlement(Runnable publication) {
        synchronized (settlementPublicationLock) {
            if (isStopped()) {
                return false;
            }
            return dependencies.runtimeGeneration().runIfActive(publication);
        }
    }

    /** Whether this thought's runtime generation still permits memory, execution, and speech side effects. */
    protected final boolean isRuntimeActive() {
        return dependencies.runtimeGeneration().isActive();
    }

    /** Whether interruption or runtime shutdown requires this thought to stop at the current boundary. */
    protected final boolean isStopped() {
        return interrupted || !isRuntimeActive();
    }

    public final ThoughtSource source() {
        return context.source();
    }

    public final Urgency urgency() {
        return context.urgency();
    }

    protected static String newId() {
        return UUID.randomUUID().toString();
    }

    /** Bounds transient prompt data without creating a memory representation of the source payload. */
    private static String boundTransientInput(String text, int maxChars) {
        String value = text == null ? "" : text;
        if (value.length() <= maxChars) {
            return value;
        }
        return value.substring(0, Math.max(0, maxChars - 3)).stripTrailing() + "...";
    }

    /**
     * How long a dangerous action waits for the commander's confirmation before discard.
     */
    private static final long CONFIRMATION_TIMEOUT_SECONDS = 30;
    /**
     * Response-bundle key for the fixed, code-voiced dangerous-action confirmation prompt.
     */
    private static final String CONFIRM_DANGEROUS_KEY = "handler.common.confirmDangerousAction";
    /**
     * Response-bundle key for the line voiced when the commander declines, moves on, or never answers.
     */
    private static final String DANGEROUS_CANCELLED_KEY = "handler.common.dangerousActionCancelled";

    private enum ConfirmationOutcome {CONFIRMED, CANCELLED, TIMED_OUT, INTERRUPTED}

    /**
     * Holds a validated dangerous tool call and waits for the commander's confirmation. The model is never told
     * an action is dangerous: the thought detects it from the danger policy and voices a fixed, localized
     * confirmation prompt itself (no LLM). The commander's next words decide it - {@code VegaSubsystemGate}
     * classifies them as yes or no. On confirm the call runs; on a no, a different request, or silence it is
     * discarded and VEGA says so. Blocks this thought's lane, and nothing else, until the answer arrives.
     * Confirmation and execution contribute no conversational memory.
     */
    protected final void handleDangerousConfirmation(LlmToolInvocation invocation) {
        if (!isRuntimeActive()) {
            return;
        }
        VegaDiagnostics.info(trace(), "confirm", "dangerous action detected: " + invocation.name());

        // Code-voiced confirmation prompt (no LLM); urgent so it preempts before anything runs. The command's own
        // question when it has one - it names what is about to be done - else the generic one.
        String question = dependencies.dangerousActionPolicy().confirmationPrompt(invocation);
        voice(question == null || question.isBlank() ? responsePhrase(CONFIRM_DANGEROUS_KEY) : question, true);

        ConfirmationOutcome outcome = awaitConfirmationOutcome();
        if (!isRuntimeActive()) {
            return;
        }
        VegaDiagnostics.info(trace(), "confirm", "outcome=" + outcome.name().toLowerCase(Locale.ROOT));
        switch (outcome) {
            case CONFIRMED -> settleToolOutcome(invocation, execute(invocation));
            case CANCELLED, TIMED_OUT -> voice(responsePhrase(DANGEROUS_CANCELLED_KEY), true);
            case INTERRUPTED -> {
            } // a barge-in or shutdown already owns what the commander hears next
        }
    }

    /**
     * Blocks on the confirmation coordinator; maps confirm/cancel/timeout/overlap to its typed runtime outcome.
     */
    private ConfirmationOutcome awaitConfirmationOutcome() {
        ConfirmationCoordinator coordinator = dependencies.confirmationCoordinator();
        CompletableFuture<Boolean> wait = coordinator.open();
        if (wait == null) {
            return ConfirmationOutcome.CANCELLED; // an overlapping confirmation is already pending (§1.6.25)
        }
        inFlight = wait;
        if (isStopped()) {
            wait.cancel(true);
        }
        try {
            return wait.get(CONFIRMATION_TIMEOUT_SECONDS, TimeUnit.SECONDS)
                    ? ConfirmationOutcome.CONFIRMED
                    : ConfirmationOutcome.CANCELLED;
        } catch (TimeoutException timedOut) {
            return ConfirmationOutcome.TIMED_OUT;
        } catch (CancellationException interruptedWait) {
            return ConfirmationOutcome.INTERRUPTED;
        } catch (InterruptedException interruptedException) {
            Thread.currentThread().interrupt();
            return ConfirmationOutcome.INTERRUPTED;
        } catch (ExecutionException failed) {
            return ConfirmationOutcome.CANCELLED;
        } finally {
            inFlight = null;
            coordinator.close(wait);
        }
    }

    /**
     * A fixed, code-generated confirmation line in the commander's language (no LLM).
     */
    protected static String responsePhrase(String key) {
        Language language = SystemSession.getInstance().getLanguage();
        return ResponseTextProvider.getText(language, key);
    }
}
