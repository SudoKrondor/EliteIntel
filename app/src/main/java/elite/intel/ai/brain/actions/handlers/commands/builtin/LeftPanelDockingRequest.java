package elite.intel.ai.brain.actions.handlers.commands.builtin;

/**
 * Sends a docking request from the ship's left panel with exactly one select, and lets the journal say whether it
 * went out.
 * <p>
 * WHY: the game reopens the left panel on the tab it was last left on and writes that tab nowhere (issue #137).
 * Elite-Intel knows the tab while nobody else has had the panel since Elite-Intel last closed it. Otherwise it
 * assumes Navigation - the game's default, where commanders leave it - as it always did. Two alternatives were built
 * and rejected in game: trying every tab in turn (slow, and a select on a wrong tab acts on whatever it lands on),
 * and refusing until the commander set the tab by hand (that makes the voice command pointless). What the assumption
 * costs when it is wrong is one select on another tab, which is backed out of; then the commander hears that the
 * request did not go out and why, instead of the silence of before. Only the journal ({@code DockingRequested} or
 * {@code DockingDenied}) says the request went out.
 */
final class LeftPanelDockingRequest {

    enum Outcome {
        /** The journal shows the request reached the station (granted or denied). */
        SENT,
        /** The select was pressed on the tab Elite-Intel put the panel on, and the journal shows no request. */
        NOT_SENT,
        /** The select was pressed on an assumed tab, and the journal shows no request: the tab may have been wrong. */
        NOT_SENT_TAB_ASSUMED,
        /** The left panel did not open, or the screen became something other than the left panel. */
        LOST_THE_PANEL
    }

    /** What one UI_Back did, as {@code GuiFocus} reports it. */
    enum AfterBack {
        PANEL_STILL_OPEN,
        PANEL_CLOSED,
        SOMETHING_ELSE
    }

    /** The left panel as the request drives it. Each method returns once the game has had time to answer. */
    interface LeftPanelControls {
        /** True while Elite-Intel was the last to have the panel, so it knows the tab. */
        boolean isTabTracked();

        /** Backs out of any open UI and opens the left panel on the tab the game remembers. */
        boolean open();

        /**
         * Counts the open panel as on Navigation. Called only once the panel is open: backing out of it first, had
         * the commander left it open, would otherwise forget the tab all over again.
         */
        void assumeNavigation();

        /** Moves from the known tab to Contacts; false if the tab stopped being known (the commander took the panel). */
        boolean goToContacts();

        /** Starts listening for a fresh reply, forgetting any earlier one. */
        void forgetEarlierReplies();

        /** Presses the keys that request docking on Contacts - exactly one select. */
        void pressRequestDocking();

        /** Waits for {@code DockingRequested} or {@code DockingDenied}. */
        boolean awaitReply();

        AfterBack back();

        /** Steps back from Contacts to the default tab and closes the panel; the tab stays known. */
        void closeOnContacts();

        /** Closes the panel if it is open, its tab unknown from then on. */
        void closeOnUnknownTab();
    }

    private final LeftPanelControls panel;

    LeftPanelDockingRequest(LeftPanelControls panel) {
        this.panel = panel;
    }

    Outcome run() {
        boolean tracked = panel.isTabTracked();
        if (!panel.open()) {
            panel.closeOnUnknownTab();
            return Outcome.LOST_THE_PANEL;
        }
        if (!tracked) {
            panel.assumeNavigation();
        }
        if (!panel.goToContacts()) {
            panel.closeOnUnknownTab();
            return Outcome.LOST_THE_PANEL;
        }
        panel.forgetEarlierReplies();
        panel.pressRequestDocking();
        if (panel.awaitReply()) {
            panel.closeOnContacts();
            return Outcome.SENT;
        }
        if (tracked) {
            // WHY trust the tab after a miss: Elite-Intel put the panel there itself, so the select was on Contacts
            // and the usual cause is the station being out of range - not a reason to forget where the panel is.
            panel.closeOnContacts();
            return Outcome.NOT_SENT;
        }
        // The assumed tab may have been wrong, and the select may have opened a card there.
        AfterBack after = panel.back();
        panel.closeOnUnknownTab();
        return after == AfterBack.SOMETHING_ELSE ? Outcome.LOST_THE_PANEL : Outcome.NOT_SENT_TAB_ASSUMED;
    }
}
