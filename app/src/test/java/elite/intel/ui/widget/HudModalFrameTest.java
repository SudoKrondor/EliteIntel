package elite.intel.ui.widget;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** A dialog opens as a line drawing out from the centre, then a panel unfolding from it; it closes the same backwards. */
class HudModalFrameTest {

    @Test
    void theLineDrawsOutBeforeThePanelUnfolds() {
        double lineDone = HudModalFrame.LINE_SHARE;

        assertEquals(0.0, HudModalFrame.lineReach(0), 1e-9, "closed: no line");
        assertEquals(1.0, HudModalFrame.lineReach(lineDone), 1e-9, "the line is full width when its share ends");
        assertEquals(0.0, HudModalFrame.bandReach(lineDone), 1e-9, "and only then does the panel start to unfold");
        assertTrue(HudModalFrame.bandReach((lineDone + 1) / 2) > 0.5, "unfolds fast, then slows");
        assertEquals(1.0, HudModalFrame.bandReach(1), 1e-9, "open: the whole panel");
    }
}
