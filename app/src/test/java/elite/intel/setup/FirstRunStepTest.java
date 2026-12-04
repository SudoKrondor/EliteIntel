package elite.intel.setup;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FirstRunStepTest {

    private static final FirstRunStep FIRST = FirstRunStep.values()[0];
    private static final FirstRunStep LAST = FirstRunStep.values()[FirstRunStep.values().length - 1];

    @Test
    void theWizardOpensOnTheLanguageAndEndsOnReady() {
        assertEquals(FirstRunStep.LANGUAGE, FIRST);
        assertEquals(FirstRunStep.READY, LAST);
        assertTrue(FIRST.isFirst());
        assertTrue(LAST.isLast());
    }

    @Test
    void nextAndPreviousWalkTheScreensInOrder() {
        for (FirstRunStep step : FirstRunStep.values()) {
            if (!step.isLast()) assertEquals(step, step.next().previous());
        }
        assertFalse(FIRST.next().isFirst());
    }

    @Test
    void thereIsNothingBeforeTheFirstOrAfterTheLast() {
        assertThrows(IllegalStateException.class, FIRST::previous);
        assertThrows(IllegalStateException.class, LAST::next);
    }
}
