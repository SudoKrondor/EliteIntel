package elite.intel.session.ui;

import elite.intel.session.StatusFlags.GuiFocus;

/**
 * Tracks which tab the player is on for each of the four ship UI panels.
 * <p>
 * This class is pure state - no keyboard, no command handlers, no Bindings.
 * It lives in PlayerSession and is safe to access from anywhere including
 * StatusEventSubscriber.
 * <p>
 * UINavigator (in the command handler layer) reads and mutates this state
 * when it dispatches keystrokes, keeping the two concerns fully separated.
 */
public class PanelStateTracker {

    private static volatile PanelStateTracker instance;

    private final PanelState<LeftPanel> leftPanel = new PanelState<>(LeftPanel.NAVIGATION);
    private final PanelState<CommsPanel> commsPanel = new PanelState<>(CommsPanel.CHAT);
    private final PanelState<CenterPanel> centrePanel = new PanelState<>(CenterPanel.COMMANDER);
    private final PanelState<RightPanel> rightPanel = new PanelState<>(RightPanel.MAIN);

    // The panel EliteIntel is opening right now: set just before the open keystroke, and cleared once the game
    // has shown it (or failed to). Only this one transition is ours; any other arrival at a panel is the player's.
    // WHY not a flag held for as long as our panel stays open: a panel a command leaves open (show contacts) is
    // the player's to close and reopen, and a flag still set then took the player's tab changes for ours.
    private volatile GuiFocus openingPanel = null;

    // The panel EliteIntel is closing right now: set just before the close keystroke, consumed when the game
    // shows the panel gone. A stale one is harmless - the player can only close a panel they or we opened
    // since, and either opening already settled what the tab is.
    private volatile GuiFocus closingPanel = null;

    // The focus the game last reported, so leaving a panel can be told apart from arriving at one.
    private volatile GuiFocus lastFocus = GuiFocus.NO_FOCUS;

    // The panel EliteIntel most recently opened. Used by ClosePanelHandler
    // so a generic "close" command knows which panel to restore and close
    // without the user having to specify it.
    private volatile GuiFocus lastOpenedPanel = null;

    private PanelStateTracker() {
    }

    public static PanelStateTracker getInstance() {
        if (instance == null) {
            synchronized (PanelStateTracker.class) {
                if (instance == null) {
                    instance = new PanelStateTracker();
                }
            }
        }
        return instance;
    }

    // -------------------------------------------------------------------------
    // Called by StatusEventSubscriber on every GuiFocus transition
    // -------------------------------------------------------------------------

    /**
     * Must be called whenever GuiFocus changes in the status event loop.
     * A panel the player opened, or closed, has an unknown tab from then on: we cannot observe where they
     * navigated while it was in their hands - including a panel a command opened and left open for them.
     */
    public void onGuiFocusChanged(GuiFocus newFocus) {
        GuiFocus left = lastFocus;
        lastFocus = newFocus;
        PanelState<?> leftState = getState(left);
        if (leftState != null) {
            if (closingPanel == left) {
                closingPanel = null;
            } else {
                leftState.markUnknown();
            }
        }

        PanelState<?> state = getState(newFocus);
        if (state == null) {
            return;
        }
        if (openingPanel == newFocus) {
            openingPanel = null;
            return;
        }
        // Player opened the panel - tab position is now unknown
        state.markUnknown();
    }

    // -------------------------------------------------------------------------
    // Called by UINavigator before/after dispatching keystrokes
    // -------------------------------------------------------------------------

    /**
     * Called by UINavigator just before it sends the open-panel keystroke.
     */
    public void notifyEliteIntelOpeningPanel(GuiFocus panel) {
        openingPanel = panel;
        closingPanel = null;
        lastOpenedPanel = panel;
    }

    /**
     * Called by UINavigator once the game has shown the panel it was opening, or given up on it, so a later
     * opening of that panel counts as the player's.
     */
    public void notifyEliteIntelOpenSettled() {
        openingPanel = null;
    }

    /**
     * Called by UINavigator just before it sends the close-panel keystroke, so the panel going away is not
     * taken for the player closing it.
     */
    public void notifyEliteIntelClosingPanel(GuiFocus panel) {
        closingPanel = panel;
    }

    /**
     * Called by UINavigator just after it sends the close-panel keystroke.
     */
    public void notifyEliteIntelClosedPanel() {
        lastOpenedPanel = null;
    }

    // -------------------------------------------------------------------------
    // Panel state accessors - used by UINavigator for delta navigation
    // -------------------------------------------------------------------------

    public PanelState<LeftPanel> getLeftPanel() {
        return leftPanel;
    }

    public PanelState<CommsPanel> getCommsPanel() {
        return commsPanel;
    }

    public PanelState<CenterPanel> getCentrePanel() {
        return centrePanel;
    }

    public PanelState<RightPanel> getRightPanel() {
        return rightPanel;
    }

    /**
     * Returns the panel EliteIntel last opened, or null if no panel is currently open.
     */
    public GuiFocus getLastOpenedPanel() {
        return lastOpenedPanel;
    }

    public PanelState<?> getState(GuiFocus panel) {
        if (panel == GuiFocus.EXTERNAL_PANEL) {
            return leftPanel;
        }
        if (panel == GuiFocus.COMMS_PANEL) {
            return commsPanel;
        }
        if (panel == GuiFocus.CENTRAL_PANEL) {
            return centrePanel;
        }
        if (panel == GuiFocus.INTERNAL_PANEL) {
            return rightPanel;
        }
        return null;
    }
}