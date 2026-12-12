package elite.intel.ui.widget;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The click flourish's timing: the ripple reaches the corners exactly at its end. */
class HudClickEffectTest {

    @Test
    void theRippleGrowsFastThenSlowsAndReachesTheCornersAtTheEnd() {
        double early = HudClickEffect.rippleReach(HudClickEffect.RIPPLE_MS / 4);
        double late = HudClickEffect.rippleReach(HudClickEffect.RIPPLE_MS * 3 / 4);

        assertEquals(0.0, HudClickEffect.rippleReach(0), 1e-9);
        assertTrue(early > 0.5, "most of the way out in the first quarter");
        assertTrue(late > early);
        assertEquals(1.0, HudClickEffect.rippleReach(HudClickEffect.RIPPLE_MS), 1e-9);
        assertEquals(1.0, HudClickEffect.rippleReach(HudClickEffect.RIPPLE_MS * 2), 1e-9, "never past the corners");
    }
}
