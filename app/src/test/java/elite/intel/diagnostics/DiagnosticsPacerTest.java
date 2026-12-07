package elite.intel.diagnostics;

import elite.intel.ai.ears.IsSpeakingEvent;
import org.junit.jupiter.api.Test;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertTrue;

class DiagnosticsPacerTest {

    private static final long GRACE_MS = 5_000;
    /*
     * WHY the upper bounds are the timeout, not a tighter figure: these run on the real clock, and what they guard is
     * that a turn settles instead of running into the timeout. A tight bound would only measure the CI runner.
     */
    private static final long TIMEOUT_MS = 10_000;

    /**
     * The 2026-12-07 run: the startup announcement ended three seconds into a cold first turn, and that end was
     * taken as the turn starting, so the turn was marked done before the model had answered.
     */
    @Test
    void theEndOfEarlierSpeechIsNotTheTurnStarting() throws Exception {
        DiagnosticsPacer pacer = new DiagnosticsPacer();
        pacer.onSpeaking(new IsSpeakingEvent(true)); // the startup announcement, still playing
        pacer.markInjected();

        ScheduledExecutorService clock = Executors.newSingleThreadScheduledExecutor();
        try {
            clock.schedule(() -> pacer.onSpeaking(new IsSpeakingEvent(false)), 200, TimeUnit.MILLISECONDS);
            // The turn answers only after a slow reducer.
            clock.schedule(pacer::markActivity, 1_500, TimeUnit.MILLISECONDS);
            clock.schedule(() -> pacer.onSpeaking(new IsSpeakingEvent(true)), 1_500, TimeUnit.MILLISECONDS);
            clock.schedule(() -> pacer.onSpeaking(new IsSpeakingEvent(false)), 1_800, TimeUnit.MILLISECONDS);

            long started = System.currentTimeMillis();
            pacer.awaitTurnSettled(GRACE_MS, TIMEOUT_MS);
            long waited = System.currentTimeMillis() - started;

            assertTrue(waited >= 1_800, "settled after " + waited + " ms, before the turn's own speech ended");
        } finally {
            clock.shutdownNow();
        }
    }

    @Test
    void aTurnSettlesOnceItsOwnSpeechEnds() throws Exception {
        DiagnosticsPacer pacer = new DiagnosticsPacer();
        pacer.markInjected();

        ScheduledExecutorService clock = Executors.newSingleThreadScheduledExecutor();
        try {
            clock.schedule(() -> pacer.onSpeaking(new IsSpeakingEvent(true)), 100, TimeUnit.MILLISECONDS);
            clock.schedule(() -> pacer.onSpeaking(new IsSpeakingEvent(false)), 400, TimeUnit.MILLISECONDS);

            long started = System.currentTimeMillis();
            pacer.awaitTurnSettled(GRACE_MS, TIMEOUT_MS);
            long waited = System.currentTimeMillis() - started;

            assertTrue(waited >= 400 && waited < TIMEOUT_MS, "settled after " + waited + " ms");
        } finally {
            clock.shutdownNow();
        }
    }

    @Test
    void aTurnThatNeverStartsGivesUpAfterTheGrace() {
        DiagnosticsPacer pacer = new DiagnosticsPacer();
        pacer.markInjected();

        long started = System.currentTimeMillis();
        pacer.awaitTurnSettled(300, TIMEOUT_MS);
        long waited = System.currentTimeMillis() - started;

        assertTrue(waited >= 300 && waited < TIMEOUT_MS, "gave up after " + waited + " ms");
    }
}
