package elite.intel.session.ui;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static elite.intel.session.StatusFlags.GuiFocus.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Which GuiFocus transitions leave the left panel's tab known: only Elite-Intel's own opening and closing.
 */
class PanelStateTrackerTest {

    private final PanelStateTracker tracker = PanelStateTracker.getInstance();
    private final PanelState<LeftPanel> left = tracker.getLeftPanel();

    @BeforeEach
    void eliteIntelLastClosedTheLeftPanel() {
        tracker.onGuiFocusChanged(NO_FOCUS);
        tracker.notifyEliteIntelOpenSettled();
        tracker.notifyEliteIntelClosedPanel();
        left.resetToDefault();
    }

    @Test
    void theCommanderOpeningThePanelForgetsTheTab() {
        tracker.onGuiFocusChanged(EXTERNAL_PANEL);

        assertFalse(left.isKnown());
    }

    @Test
    void ourOwnOpenAndCloseKeepTheTab() {
        tracker.notifyEliteIntelOpeningPanel(EXTERNAL_PANEL);
        tracker.onGuiFocusChanged(EXTERNAL_PANEL);
        tracker.notifyEliteIntelOpenSettled();
        tracker.notifyEliteIntelClosingPanel(EXTERNAL_PANEL);
        tracker.onGuiFocusChanged(NO_FOCUS);

        assertTrue(left.isKnown());
    }

    @Test
    void thePanelWeLeftOpenIsTheCommandersOnceTheyCloseIt() {
        // "show contacts": we open it and leave it open; the commander may change tabs, then closes it.
        tracker.notifyEliteIntelOpeningPanel(EXTERNAL_PANEL);
        tracker.onGuiFocusChanged(EXTERNAL_PANEL);
        tracker.notifyEliteIntelOpenSettled();
        tracker.onGuiFocusChanged(NO_FOCUS);

        assertFalse(left.isKnown());
    }

    @Test
    void aSettledOpeningDoesNotSwallowTheCommandersNextOne() {
        tracker.notifyEliteIntelOpeningPanel(EXTERNAL_PANEL);
        tracker.notifyEliteIntelOpenSettled(); // the game never showed it

        tracker.onGuiFocusChanged(EXTERNAL_PANEL);

        assertFalse(left.isKnown());
    }
}
