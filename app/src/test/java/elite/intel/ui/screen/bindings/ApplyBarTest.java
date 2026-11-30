package elite.intel.ui.screen.bindings;

import org.junit.jupiter.api.Test;

import static elite.intel.ui.i18n.MultiLingualTextProvider.getText;
import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * APPLY's report, without Swing: the line asking the commander to open and close the game's controls screen when the
 * game is running, so it loads what APPLY wrote. Compared through the bundles, so it holds in any language.
 */
class ApplyBarTest {

    /** Status.json's flags at the main menu, or with the game closed: nothing to reload, no line. */
    @Test
    void noControlsScreenLineWhenTheGameIsNotRunning() {
        assertEquals("", ApplyBar.gameRunningLine(0));
    }

    /** In the cockpit (shields up, in main ship, analysis mode - support bundle 56GBT9): the line, on its own line. */
    @Test
    void controlsScreenLineWhenTheGameIsRunning() {
        assertEquals("\n" + getText("bindings.applyBar.result.gameRunning"), ApplyBar.gameRunningLine(150994952L));
    }
}
