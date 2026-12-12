package elite.intel.ui.widget;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** The frame's light enters off the left edge, crosses at an even pace whatever the width, and leaves off the right. */
class HudFrameBorderTest {

    @Test
    void theLightEntersOffTheLeftCrossesAndStartsOverEachPass() {
        int width = 1000;
        long pass = HudFrameBorder.PASS_MS;

        assertEquals(-HudFrameBorder.LIGHT_LENGTH, HudFrameBorder.lightStart(0, width), "starts just off the left edge");
        assertEquals((width - HudFrameBorder.LIGHT_LENGTH) / 2, HudFrameBorder.lightStart(pass / 2, width), "half way at half time");
        assertEquals(HudFrameBorder.lightStart(pass / 4, width), HudFrameBorder.lightStart(pass * 3 + pass / 4, width), "every pass is the same");
    }
}
