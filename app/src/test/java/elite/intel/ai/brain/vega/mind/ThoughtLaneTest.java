package elite.intel.ai.brain.vega.mind;

import org.junit.jupiter.api.Test;

import java.util.concurrent.CancellationException;
import java.util.concurrent.CompletionException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

/**
 * The diagnostic line a finished thought leaves: "done" for a clean or cancelled end, "failed" naming the cause
 * otherwise. A support bundle once showed "done" after every failed turn, which hid the failure (2026-12-06).
 */
class ThoughtLaneTest {

    @Test
    void aCleanEndIsNotAFailure() {
        assertNull(ThoughtLane.failureSummary(null));
    }

    @Test
    void aCancelledThoughtIsNotAFailure() {
        assertNull(ThoughtLane.failureSummary(new CancellationException("interrupted")));
        assertNull(ThoughtLane.failureSummary(new CompletionException(new CancellationException("interrupted"))));
    }

    @Test
    void aFailureIsNamedByItsRootCause() {
        Throwable wrapped = new CompletionException(new CompletionException(
                new NoClassDefFoundError("Could not initialize class LibUtils")));

        assertEquals("NoClassDefFoundError: Could not initialize class LibUtils", ThoughtLane.failureSummary(wrapped));
    }

    @Test
    void aFailureWithNoMessageIsNamedByItsTypeAlone() {
        assertEquals("NullPointerException", ThoughtLane.failureSummary(new NullPointerException()));
    }
}
