package elite.intel.ui.widget;

import org.junit.jupiter.api.Test;

import java.awt.Rectangle;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** A dialog opens as a line drawing out from the centre, then a panel unfolding from it; it closes the same backwards. */
class HudUnfoldingFrameTest {

    @Test
    void theLineDrawsOutBeforeThePanelUnfolds() {
        double lineDone = HudUnfoldingFrame.LINE_SHARE;

        assertEquals(0.0, HudUnfoldingFrame.lineReach(0), 1e-9, "closed: no line");
        assertEquals(1.0, HudUnfoldingFrame.lineReach(lineDone), 1e-9, "the line is full width when its share ends");
        assertEquals(0.0, HudUnfoldingFrame.bandReach(lineDone), 1e-9, "and only then does the panel start to unfold");
        assertTrue(HudUnfoldingFrame.bandReach((lineDone + 1) / 2) > 0.5, "unfolds fast, then slows");
        assertEquals(1.0, HudUnfoldingFrame.bandReach(1), 1e-9, "open: the whole panel");
    }

    @Test
    void theWindowIsCutToTheLineThenToTheBandAndIsNeverEmpty() {
        assertEquals(new Rectangle(199, 99, 1, 2), HudUnfoldingFrame.openArea(0, 400, 200, 2), "closed: a single point of the line");
        assertEquals(new Rectangle(0, 99, 400, 2), HudUnfoldingFrame.openArea(HudUnfoldingFrame.LINE_SHARE, 400, 200, 2), "the full line");
        assertEquals(new Rectangle(0, 0, 400, 200), HudUnfoldingFrame.openArea(1, 400, 200, 2), "open: the whole window");
    }
}
