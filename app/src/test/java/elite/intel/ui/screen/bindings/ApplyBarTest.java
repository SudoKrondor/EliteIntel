package elite.intel.ui.screen.bindings;

import elite.intel.bindforge.storage.Create;
import org.junit.jupiter.api.Test;

import static elite.intel.ui.i18n.MultiLingualTextProvider.getText;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * APPLY's report, without Swing: the line asking the commander to open and close the game's controls screen when the
 * game is running, so it loads what APPLY wrote. Compared through the bundles, so it holds in any language. And when
 * CREATE's dialog opens by itself.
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

    /** A fresh install after first-time startup: no binds file of the user's, none pending - the dialog opens. */
    @Test
    void createOpensWithNoBindsFileOfTheUsers() {
        assertTrue(ApplyBar.needsCreate(new Create.State(true, false), false, false));
    }

    /** A CREATE waiting for APPLY, or a binds file the user already has: nothing to ask. */
    @Test
    void createDoesNotOpenWithABindsFile() {
        assertFalse(ApplyBar.needsCreate(new Create.State(true, true), false, false));
        assertFalse(ApplyBar.needsCreate(new Create.State(false, true), false, false));
    }

    /** Before first-time startup, while read only, or during a write: first-time startup, OVERRIDE or the write first. */
    @Test
    void createDoesNotOpenBeforeSetUpWhileReadOnlyOrWriting() {
        assertFalse(ApplyBar.needsCreate(Create.State.NOT_SET_UP, false, false));
        assertFalse(ApplyBar.needsCreate(new Create.State(true, false), true, false));
        assertFalse(ApplyBar.needsCreate(new Create.State(true, false), false, true));
    }
}
