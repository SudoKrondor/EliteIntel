package elite.intel.ai.brain.vega.input;

import com.google.common.eventbus.Subscribe;
import com.google.gson.JsonObject;
import elite.intel.ai.brain.actions.IntelAction;
import elite.intel.ai.brain.actions.handlers.CommandHandlerFactory;
import elite.intel.ai.brain.actions.handlers.QueryHandlerFactory;
import elite.intel.ai.brain.actions.handlers.commands.CommandRegistry;
import elite.intel.ai.brain.actions.handlers.queries.QueryRegistry;
import elite.intel.ai.brain.inference.lmstudio.install.LiveTestLmStudio;
import elite.intel.ai.brain.vega.VegaRuntime;
import elite.intel.ai.brain.vega.diag.VegaDiagnostics;
import elite.intel.ai.brain.vega.execution.ExecutionGateway;
import elite.intel.ai.brain.vega.memory.facts.MemoryFactSourceRegistry;
import elite.intel.ai.brain.vega.mind.ThoughtDispatcher;
import elite.intel.ai.brain.vega.model.GameStateSnapshot;
import elite.intel.ai.brain.vega.model.ThoughtSource;
import elite.intel.ai.brain.vega.prompt.IntelActionAccessPolicy;
import elite.intel.ai.brain.vega.speech.SpeechGateway;
import elite.intel.ai.brain.vega.tools.RequestInputFunction;
import elite.intel.ai.brain.vega.tools.SystemFunction;
import elite.intel.ai.brain.vega.tools.SystemFunctionRegistry;
import elite.intel.db.util.Database;
import elite.intel.db.util.LiveTestDatabase;
import elite.intel.eventbus.GameEventBus;
import elite.intel.eventbus.UiBus;
import elite.intel.gameapi.UserInputEvent;
import elite.intel.gameapi.gamestate.dtos.GameEvents;
import elite.intel.i18n.Language;
import elite.intel.session.Status;
import elite.intel.session.SystemSession;
import elite.intel.ui.event.AppLogDebugEvent;
import elite.intel.ui.event.AppLogEvent;
import elite.intel.ui.event.CommanderMatchInputChangedEvent;
import elite.intel.util.Cypher;
import elite.intel.util.json.JsonUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.jupiter.api.Assertions.fail;

/**
 * Boots the real VEGA subsystem the production way and drives commander input over the bus, so the
 * {@code NaturalSpeech*IntegrationTest} routing suites exercise the actual VEGA path (reflex gate →
 * semantic reducer → VEGA LLM → execution) rather than the retiring legacy brain.
 * <p>
 * Lives in {@code vega.input} alongside {@link VegaEvalHarness}, whose recording-gateway pattern it
 * mirrors: VEGA LLM is the production one ({@code VegaLlmGatewayFactory.create()} via the gate's
 * null-override), but execution is a recording gateway so game COMMANDS are captured, never executed (no
 * keystrokes), while QUERIES and system functions run for real (read-only) so a turn settles the production
 * way. Every dispatched tool name - reflex or LLM-selected - is captured, since {@code Thought.execute} routes
 * all game actions through this gateway. When a dangerous command opens a confirmation, the harness answers
 * "yes" through the normal commander-input path before recording the command.
 */
public final class VegaRoutingHarness {

    private static final long TURN_START_GRACE_MS = 15_000;
    private static final long TURN_TIMEOUT_MS = 90_000;
    private static final long POLL_MS = 50;

    /**
     * End-to-end timing for one routed input, measured after the harness has already completed {@link #boot()}.
     */
    public record TurnTiming(long timeToFirstToolMillis, long timeToIdleMillis, boolean settled) {
    }

    // StatusFlags bit values (mirror elite.intel.session.StatusFlags). VEGA path enforces
    // isVisibleForLLM, so each test forces the game context its target command needs (see applyStateFor).
    private static final long FLAG_DOCKED = 1L;
    private static final long FLAG_LANDED = 2L;
    private static final long FLAG_SUPERCRUISE = 16L;
    private static final long FLAG_IN_WING = 128L;
    private static final long FLAG_HAS_LAT_LONG = 2_097_152L;
    private static final long FLAG_IN_MAIN_SHIP = 16_777_216L;
    private static final long FLAG_IN_SRV = 67_108_864L;
    private static final long FLAG2_ON_FOOT = 1L; // flags2

    /**
     * Candidate {@code {flags, flags2}} game contexts, tried in order; the first in which the target command
     * reports {@code isVisibleForLLM} is applied for that test. Main-ship-in-normal-space is first, so all
     * state-independent and main-ship commands take it; the rarer contexts cover the gated commands.
     */
    private static final long[][] PROBE_STATES = {
            {FLAG_IN_MAIN_SHIP, 0L},                     // piloting the main ship, normal space
            {FLAG_IN_MAIN_SHIP | FLAG_SUPERCRUISE, 0L},  // in supercruise
            {FLAG_IN_MAIN_SHIP | FLAG_DOCKED, 0L},       // docked
            {FLAG_IN_MAIN_SHIP | FLAG_LANDED, 0L},       // landed
            {FLAG_IN_SRV, 0L},                           // in the SRV
            {0L, FLAG2_ON_FOOT},                         // on foot
            {FLAG_IN_MAIN_SHIP | FLAG_HAS_LAT_LONG, 0L}, // flying over a planetary surface
            {FLAG_IN_MAIN_SHIP | FLAG_IN_WING, 0L},      // in a wing
    };

    private final Language language;
    private final List<String> turnTools = new CopyOnWriteArrayList<>();
    private final List<RoutedCall> turnCalls = new CopyOnWriteArrayList<>();
    // The phrases submitted to speech this turn, captured so a failed assertion can show the model's actual
    // answer, including a direct request_input question, not just dispatched tool names.
    private final List<String> turnSpeech = new CopyOnWriteArrayList<>();
    private final List<String> turnClarificationDiagnostics = new CopyOnWriteArrayList<>();
    // Turn diagnostics are emitted through UiBus in production; capture latency plus the exact inlined facts here
    // so Gradle/IDE local-integration output shows the model context used for routing.
    private final List<String> turnLatencyDiagnostics = new CopyOnWriteArrayList<>();
    // A failed assertion needs every model attempt made during THIS route, including retry/continuation calls.
    private final List<String> turnLlmTranscript = new CopyOnWriteArrayList<>();
    private final Map<String, IntelAction> actionsById = new HashMap<>();
    private final AtomicLong firstToolNanos = new AtomicLong();

    private volatile TurnTiming lastTurnTiming = new TurnTiming(-1, -1, false);
    private volatile String lastMatchInput = "";
    /**
     * What the reducer offered for the last turn that missed its target, rendered while that turn's staged world
     * was still up: replayed after {@link RoutingWorld} takes it down, a staged command is no longer offered.
     */
    private volatile String lastMissSelection = "";
    private volatile GameStateSnapshot lastGameStateSnapshot;

    private VegaSubsystemGate gate;
    private ThoughtDispatcher dispatcher;
    private long bootSavedFlags;
    private long bootSavedFlags2;
    private boolean statusSaved;
    private boolean uiRegistered;

    public VegaRoutingHarness(Language language) {
        this.language = language;
    }

    private record RoutedCall(String toolName, JsonObject arguments) {
    }

    /**
     * Rebuilds the runtime graph so an ordered live scenario starts with empty session conversation state.
     */
    public void restart() throws Exception {
        shutdown();
        boot();
    }

    /**
     * Boots VEGA subsystem pinned to this harness's language; call once per suite.
     */
    public void boot() throws Exception {
        // WHY first: the language, push-to-talk and the staged worlds (RoutingWorld) are written to a snapshot,
        // never to the developer's own database.
        LiveTestDatabase.useSnapshot();
        Cypher.initializeKey();
        Database.init().close(); // init() returns an open pooled handle; close it so the pool isn't starved
        SystemSession.getInstance().setLanguage(language);
        // WHY: with push-to-talk on, wake and sleep are hidden from the LLM (WakeupCommand/SleepCommand
        // isVisibleForLLM), so their cases would fail on the developer's own setting, whatever the model does.
        SystemSession.getInstance().setPushToTalkEnabled(false);
        LiveTestLmStudio.useModelNamedForThisRun();
        LiveTestLmStudio.ensureServingSavedModel();
        CommandRegistry.getInstance().load();
        QueryRegistry.getInstance().load();
        MemoryFactSourceRegistry.getInstance().load();
        SystemFunctionRegistry registry = SystemFunctionRegistry.getInstance();
        if (registry.byId().isEmpty()) {
            registry.load();
        }
        Map<String, SystemFunction> systemFunctions = registry.byId();
        // id -> action, used ONLY to read each target command's isVisibleForLLM (a pure predicate, no execution)
        // when choosing the test's game context.
        actionsById.putAll(CommandHandlerFactory.getInstance().registerCommandHandlers());
        QueryHandlerFactory.getInstance().registerQueryHandlers().forEach(actionsById::put);

        // Routing-only execution. Game COMMANDS and QUERIES are recorded but NEVER executed - running them
        // would press keys (commands) or call third-party REST APIs (queries: EDSM/Spansh). But SYSTEM
        // FUNCTIONS are internal VEGA mechanics with no external game side effect, so they run for real.
        // Every tool name is still recorded; game queries remain recording-only.
        ExecutionGateway recording = request -> {
            String toolName = request.toolName();
            firstToolNanos.compareAndSet(0L, System.nanoTime());
            turnTools.add(toolName);
            JsonObject arguments = request.arguments() == null
                    ? new JsonObject()
                    : request.arguments().deepCopy();
            turnCalls.add(new RoutedCall(toolName, arguments));
            SystemFunction fn = systemFunctions.get(toolName);
            if (fn != null) {
                try {
                    JsonObject result = fn.handle(toolName, request.arguments(), "");
                    if (result != null) {
                        return CompletableFuture.completedFuture(result);
                    }
                } catch (Exception failure) {
                    // WHY: a system-function failure must not abort the turn, but it must not pass as "recorded".
                    System.out.printf("VEGA routing: system function %s failed: %s%n", toolName, failure);
                }
            }
            JsonObject recorded = new JsonObject();
            recorded.addProperty("status", "recorded");
            return CompletableFuture.completedFuture(recorded);
        };

        // Capture every phrase at the actual speech boundary. request_input is intentionally handled inside
        // CommanderThought rather than through ExecutionGateway, so this is the observable proof that its
        // question was voiced; it also keeps local-integration runs silent.
        SpeechGateway recordingSpeech = request -> {
            turnSpeech.add(request.text());
            return CompletableFuture.completedFuture(null);
        };

        // null LLM override → production VEGA LLM gateway
        gate = new VegaSubsystemGate(null, recording, recordingSpeech);
        gate.start();
        dispatcher = gate.dispatcher();
        UiBus.register(this);
        uiRegistered = true;

        // Remember the tester's real status so it can be restored on shutdown; each test sets its own context.
        GameEvents.StatusEvent snapshot = Status.getInstance().getStatus();
        bootSavedFlags = snapshot.getFlags();
        bootSavedFlags2 = snapshot.getFlags2();
        statusSaved = true;

        Thread.sleep(1500); // let the graph settle before the first turn
    }

    /**
     * Stops the subsystem and restores the status snapshot; safe if never booted.
     */
    public void shutdown() {
        if (uiRegistered) {
            UiBus.unregister(this);
            uiRegistered = false;
        }
        if (gate != null) {
            gate.stop();
            gate = null;
        }
        if (statusSaved) {
            GameEvents.StatusEvent snapshot = Status.getInstance().getStatus();
            snapshot.setFlags(bootSavedFlags);
            snapshot.setFlags2(bootSavedFlags2);
            Status.getInstance().setStatus(snapshot);
            statusSaved = false;
        }
    }

    /**
     * Publishes the commander input the production way, waits for the turn to settle, and returns the tool
     * names VEGA dispatched this turn (game action plus any system functions such as speak).
     */
    public List<String> route(String input) throws InterruptedException {
        turnTools.clear();
        turnCalls.clear();
        turnSpeech.clear();
        turnClarificationDiagnostics.clear();
        turnLatencyDiagnostics.clear();
        turnLlmTranscript.clear();
        firstToolNanos.set(0L);
        lastMatchInput = "";
        lastGameStateSnapshot = null;
        lastTurnTiming = new TurnTiming(-1, -1, false);
        long turnStartedNanos = System.nanoTime();
        GameEventBus.publish(new UserInputEvent(input));
        // Wait for the turn to start: the dispatcher goes busy, or a tool is already recorded (a fast reflex may
        // finish before we observe "busy"). The grace tolerates a slow LLM first token; exiting on a recorded
        // tool keeps the reflex path fast. Without this a slow start returned an empty [] dispatch.
        long startBy = System.currentTimeMillis() + TURN_START_GRACE_MS;
        while (dispatcher.isIdle() && turnTools.isEmpty() && System.currentTimeMillis() < startBy) {
            Thread.sleep(POLL_MS);
        }
        // Then wait for it to finish.
        long deadline = System.currentTimeMillis() + TURN_TIMEOUT_MS;
        boolean confirmationAnswered = false;
        while (!dispatcher.isIdle() && System.currentTimeMillis() < deadline) {
            if (!confirmationAnswered && gate.hasPendingDangerousConfirmation()) {
                confirmationAnswered = true;
                GameEventBus.publish(new UserInputEvent("yes"));
            }
            Thread.sleep(POLL_MS);
        }
        long firstToolAtNanos = firstToolNanos.get();
        long firstToolMillis = firstToolAtNanos == 0L ? -1
                : TimeUnit.NANOSECONDS.toMillis(firstToolAtNanos - turnStartedNanos);
        long idleMillis = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - turnStartedNanos);
        boolean settled = dispatcher.isIdle();
        lastTurnTiming = new TurnTiming(firstToolMillis, idleMillis, settled);
        printTurnLatency(input, lastTurnTiming);
        captureLlmTranscript(input);
        return List.copyOf(turnTools);
    }

    /**
     * Returns the end-to-end measurement recorded by the most recent {@link #route(String)} call.
     */
    public TurnTiming lastTurnTiming() {
        return lastTurnTiming;
    }

    /**
     * Returns the phrases submitted to the speech gateway during the most recent turn.
     */
    public List<String> lastTurnSpeech() {
        return List.copyOf(turnSpeech);
    }

    /**
     * Whether the most recent turn opened the expected validated request_input continuation.
     */
    public boolean lastTurnRequestedInput(String actionId, String parameterName) {
        String expected = " settle: request_input " + actionId + "." + parameterName;
        return turnClarificationDiagnostics.stream().anyMatch(line -> line.contains(expected));
    }

    /**
     * Returns one argument from the most recent recorded invocation of {@code toolName}.
     */
    public Optional<String> lastArgument(String toolName, String parameterName) {
        for (int i = turnCalls.size() - 1; i >= 0; i--) {
            RoutedCall call = turnCalls.get(i);
            if (toolName.equals(call.toolName())) {
                String value = JsonUtils.getAsStringOrEmpty(call.arguments(), parameterName);
                return value.isBlank() ? Optional.empty() : Optional.of(value);
            }
        }
        return Optional.empty();
    }

    /**
     * Captures info-level VEGA latency diagnostics for the active local-integration turn.
     */
    @Subscribe
    public void onAppLog(AppLogEvent event) {
        captureTurnDiagnostic(event.getData());
    }

    /**
     * Captures detail-level VEGA latency diagnostics for the active local-integration turn.
     */
    @Subscribe
    public void onAppLogDebug(AppLogDebugEvent event) {
        captureTurnDiagnostic(event.getData());
    }

    /**
     * Captures the exact per-turn normalized input without storing it in shared VEGA runtime state.
     */
    @Subscribe
    public void onCommanderMatchInputChanged(CommanderMatchInputChangedEvent event) {
        lastMatchInput = event.text();
        lastGameStateSnapshot = event.gameStateSnapshot();
    }

    private void captureTurnDiagnostic(String line) {
        if (line != null && line.contains(" settle: request_input ")) {
            turnClarificationDiagnostics.add(line);
            firstToolNanos.compareAndSet(0L, System.nanoTime());
            turnTools.add(RequestInputFunction.ID);
        }
        if (isLatencyDiagnostic(line)) {
            turnLatencyDiagnostics.add(line);
        }
    }

    private static boolean isLatencyDiagnostic(String line) {
        return line != null && line.startsWith("VEGA ")
                && (line.contains(" intake:")
                || line.contains(" compose:")
                || line.contains(" facts:")
                || line.contains(" llm:")
                || line.contains(" llm-http:")
                || line.contains(" latency:")
                || line.contains(" exec-time:")
                || line.contains(" done:"));
    }

    /**
     * Retains every model-facing diagnostic emitted during the completed turn for a later assertion failure.
     */
    private void captureLlmTranscript(String input) {
        List<String> llmLines = turnLatencyDiagnostics.stream()
                .filter(VegaRoutingHarness::isLlmDiagnostic)
                .toList();
        if (llmLines.isEmpty()) {
            return;
        }
        turnLlmTranscript.add("=== LLM turn: \"" + input + "\" ===");
        turnLlmTranscript.addAll(llmLines);
    }

    private static boolean isLlmDiagnostic(String line) {
        return line != null && (line.contains(" compose:")
                || line.contains(" facts:")
                || line.contains(" llm:")
                || line.contains(" llm-http:"));
    }

    private String llmTranscript() {
        return turnLlmTranscript.isEmpty()
                ? "<no LLM calls in current turn>"
                : String.join(System.lineSeparator(), turnLlmTranscript);
    }

    private void printTurnLatency(String input, TurnTiming timing) {
        System.out.printf("%n=== VEGA turn latency: \"%s\" ===%n", input);
        turnLatencyDiagnostics.forEach(System.out::println);
        System.out.printf("VEGA routing timing: first-tool=%d ms, idle=%d ms, settled=%s%n",
                timing.timeToFirstToolMillis(), timing.timeToIdleMillis(), timing.settled());
    }

    /**
     * Asserts the expected action id is among the tools VEGA dispatched for the input. The game
     * context is set, for this test only, to the first {@link #PROBE_STATES state} in which the target command
     * is visible to the router (VEGA path enforces {@code isVisibleForLLM}); the prior status snapshot
     * is restored afterwards.
     */
    public void assertRouted(String input, String expectedAction) throws InterruptedException {
        assertRoutedToAnyOf(input, expectedAction);
    }

    /**
     * Like {@link #assertRouted}, for a sentence two commands answer equally well: the world is staged for
     * {@code expectedAction}, and dispatching it or any of {@code alsoCorrect} passes. "Go to candidate number one"
     * with the HGE list on screen is both {@code navigate_to_hge_candidate 1} and {@code navigate_to_list_number 1},
     * which hands the number to the list's own command - the same route either way.
     */
    public void assertRoutedToAnyOf(String input, String expectedAction, String... alsoCorrect)
            throws InterruptedException {
        List<String> accepted = new ArrayList<>(List.of(alsoCorrect));
        accepted.addFirst(expectedAction);
        List<String> tools = routeWithActionVisible(input, expectedAction);
        if (accepted.stream().noneMatch(tools::contains)) {
            // On failure also surface what the semantic reducer offered for this input, so a miss can be told
            // apart at a glance: the reducer never proposed the target (reducer/alias problem) vs. it proposed
            // it but VEGA LLM did not pick it (prompt/model problem).
            String expected = accepted.size() == 1 ? "\"" + expectedAction + "\"" : "one of " + accepted;
            fail("Input: \"" + input + "\" → dispatched " + tools + " but expected " + expected
                    + "; reducer selected " + lastMissSelection
                    + System.lineSeparator() + "LLM said: " + (turnSpeech.isEmpty() ? "<nothing>" : String.join(" | ", turnSpeech))
                    + System.lineSeparator() + "Timing: " + lastTurnTiming
                    + System.lineSeparator() + "LLM transcript for current turn:"
                    + System.lineSeparator() + llmTranscript());
        }
    }

    /**
     * Routes one input while forcing a game state in which {@code visibleAction} is offered to the LLM: the
     * {@link RoutingWorld} it needs, then the first status that shows it.
     *
     * @throws AssertionError when no state the harness can set offers it, so the model was never given the choice
     */
    public List<String> routeWithActionVisible(String input, String visibleAction) throws InterruptedException {
        Status status = Status.getInstance();
        GameEvents.StatusEvent snapshot = status.getStatus();
        long savedFlags = snapshot.getFlags();
        long savedFlags2 = snapshot.getFlags2();
        try (RoutingWorld.Staged ignored = RoutingWorld.stageFor(visibleAction)) {
            if (!applyStateFor(visibleAction, status, snapshot)) {
                fail("\"" + visibleAction + "\" is not offered in any state the routing harness can set");
            }
            List<String> tools = route(input);
            if (!tools.contains(visibleAction)) {
                lastMissSelection = reducerSelection();
            }
            return tools;
        } finally {
            snapshot.setFlags(savedFlags);
            snapshot.setFlags2(savedFlags2);
            status.setStatus(snapshot);
            status.setFighterOut(false);
        }
    }

    /**
     * Re-runs the semantic reducer for the turn that just failed and renders the tool names it selected. The
     * reducer is deterministic on {@code (allowedCategories, matchInput)}, so replaying it with the commander
     * categories over the last {@link CommanderMatchInputChangedEvent} value (the exact normalized phrase the
     * turn's reducer saw) reproduces that turn's selection. Best-effort: never masks the routing assertion, so
     * any lookup failure renders as a note.
     */
    private String reducerSelection() {
        try {
            return VegaDiagnostics.names(VegaRuntime.reducer().selectTools(
                    new IntelActionAccessPolicy().allowedCategories(ThoughtSource.COMMANDER),
                    lastMatchInput, null, lastGameStateSnapshot));
        } catch (RuntimeException unavailable) {
            return "<reducer unavailable: " + unavailable.getMessage() + ">";
        }
    }

    /**
     * Sets the game status to the first probe state in which {@code actionId} is visible (else main ship).
     *
     * @return false when {@code actionId} is a game action no probe state offers; true for one that is offered, and
     * for a tool that is not a game action (a system function)
     */
    private boolean applyStateFor(String actionId, Status status, GameEvents.StatusEvent snapshot) {
        IntelAction action = actionsById.get(actionId);
        status.setFighterOut(false);
        if (action != null) {
            for (long[] candidate : PROBE_STATES) {
                snapshot.setFlags(candidate[0]);
                snapshot.setFlags2(candidate[1]);
                status.setStatus(snapshot);
                if (action.isVisibleForLLM(status)) {
                    return true; // this context makes the target visible
                }
            }
            // Fighter orders gate on isFighterOut (a Status boolean, not a flag): try with a fighter deployed.
            snapshot.setFlags(FLAG_IN_MAIN_SHIP);
            snapshot.setFlags2(0L);
            status.setStatus(snapshot);
            status.setFighterOut(true);
            if (action.isVisibleForLLM(status)) {
                return true;
            }
            status.setFighterOut(false);
        }
        snapshot.setFlags(FLAG_IN_MAIN_SHIP); // fallback
        snapshot.setFlags2(0L);
        status.setStatus(snapshot);
        return action == null;
    }
}
