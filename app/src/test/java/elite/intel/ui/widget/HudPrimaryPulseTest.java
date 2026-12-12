package elite.intel.ui.widget;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** A primary button's breath rises and falls smoothly, once a breath, and every breath is the same. */
class HudPrimaryPulseTest {

    @Test
    void theBreathIsAtRestAtTheStartAndDeepestHalfWay() {
        long breath = HudPrimaryPulse.BREATH_MS;

        assertEquals(0.0, HudPrimaryPulse.depth(0), 1e-9);
        assertEquals(1.0, HudPrimaryPulse.depth(breath / 2), 1e-9);
        assertEquals(0.5, HudPrimaryPulse.depth(breath / 4), 1e-9);
        assertEquals(HudPrimaryPulse.depth(breath / 3), HudPrimaryPulse.depth(breath * 5 + breath / 3), 1e-9);
    }
}
