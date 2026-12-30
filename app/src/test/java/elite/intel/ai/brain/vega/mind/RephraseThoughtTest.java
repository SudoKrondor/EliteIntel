package elite.intel.ai.brain.vega.mind;

import com.google.gson.JsonObject;
import elite.intel.ai.brain.vega.confirm.ConfirmationCoordinator;
import elite.intel.ai.brain.vega.llm.LlmGateway;
import elite.intel.ai.brain.vega.memory.SessionMemoryGateway;
import elite.intel.ai.brain.vega.model.Urgency;
import elite.intel.ai.brain.vega.model.llm.LlmRequest;
import elite.intel.ai.brain.vega.model.llm.LlmResult;
import elite.intel.ai.brain.vega.prompt.IntelActionAccessPolicy;
import elite.intel.ai.brain.vega.prompt.PromptComposer;
import elite.intel.ai.brain.vega.tools.SystemFunctionProvider;
import elite.intel.crew.CrewStation;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CopyOnWriteArrayList;

import static org.junit.jupiter.api.Assertions.*;

/**
 * An announcement is said exactly once, in new words when they can be trusted and as written in every other case.
 */
class RephraseThoughtTest {

    private static final String LINE = "Sold 1,320 units of Gold for 45.1 million credits.";

    private final CompletableFuture<String> answer = new CompletableFuture<>();
    private final List<String> spoken = new CopyOnWriteArrayList<>();
    private final List<LlmRequest> requests = new CopyOnWriteArrayList<>();

    @Test
    void theModelsWordingIsSpoken() {
        answer.complete("\"45.1 million credits richer, and 1,320 units of Gold lighter.\"");

        thought(false).run();

        assertEquals(List.of("45.1 million credits richer, and 1,320 units of Gold lighter."), spoken);
        assertTrue(requests.getFirst().tools().isEmpty());
        assertTrue(requests.getFirst().messages().getLast().content().contains(LINE));
    }

    @Test
    void aChangedFigureLeavesTheLineAsWritten() {
        answer.complete("45 million credits for 1,320 units of Gold.");

        thought(false).run();

        assertEquals(List.of(LINE), spoken);
    }

    @Test
    void noAnswerLeavesTheLineAsWritten() {
        answer.complete(null);

        thought(false).run();

        assertEquals(List.of(LINE), spoken);
    }

    @Test
    void aFailedRequestLeavesTheLineAsWritten() {
        answer.completeExceptionally(new IllegalStateException("offline"));

        thought(false).run();

        assertEquals(List.of(LINE), spoken);
    }

    @Test
    void aModelThatNeverAnswersIsNotWaitedFor() {
        RephraseThought thought = thought(false);
        thought.speakAsWrittenAfter(Duration.ofMillis(50));

        assertTimeoutPreemptively(Duration.ofSeconds(5), thought::run, "the deadline frees the event lane");

        assertEquals(List.of(LINE), spoken);
        assertTrue(answer.isCancelled());
    }

    @Test
    void aLineStillQueuedAtItsDeadlineIsSpokenThenAndNotAgain() throws InterruptedException {
        RephraseThought thought = thought(false);
        thought.speakAsWrittenAfter(Duration.ofMillis(20));
        long giveUp = System.currentTimeMillis() + 5000;
        while (spoken.isEmpty() && System.currentTimeMillis() < giveUp) Thread.sleep(5);

        thought.run();

        assertEquals(List.of(LINE), spoken);
        assertTrue(requests.isEmpty(), "nothing is asked for a line already spoken");
    }

    @Test
    void talkedOverAnOrdinaryLineIsDroppedAndACriticalOneIsNot() {
        RephraseThought ordinary = thought(false);
        ordinary.interrupt();
        ordinary.run();
        assertEquals(List.of(), spoken);

        RephraseThought critical = thought(true);
        critical.interrupt();
        critical.run();
        assertEquals(List.of(LINE), spoken);
    }

    private RephraseThought thought(boolean critical) {
        ThoughtDependencies dependencies = new ThoughtDependencies(
                new ScriptedLlm(),
                request -> fail("the announcement's own voice speaks it"),
                request -> CompletableFuture.completedFuture(new JsonObject()),
                new SessionMemoryGateway(),
                new PromptComposer(), new IntelActionAccessPolicy(), new SystemFunctionProvider(),
                (categories, input) -> List.of(), new VegaState(),
                invocation -> false, new ConfirmationCoordinator());
        return new RephraseThought(
                ThoughtContext.event(Urgency.NORMAL, LINE, LINE, null, CrewStation.LOGISTICS),
                LINE, List.of(), critical, spoken::add, dependencies);
    }

    private final class ScriptedLlm implements LlmGateway {
        @Override
        public CompletableFuture<LlmResult> submit(LlmRequest request) {
            return fail("a rewording offers no tools");
        }

        @Override
        public CompletableFuture<String> completePlainText(LlmRequest request) {
            requests.add(request);
            return answer;
        }
    }
}
