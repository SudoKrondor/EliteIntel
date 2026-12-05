package elite.intel.session.ui;

import elite.intel.ai.hands.Bindings;
import elite.intel.ai.hands.events.GameInputSequenceEvent;
import elite.intel.ai.hands.events.GameInputStep;
import elite.intel.bindforge.io.BindingsMonitor;
import elite.intel.bindforge.io.KeyBindingsParser;
import elite.intel.eventbus.GameControllerBus;
import elite.intel.session.Status;
import elite.intel.session.StatusFlags;
import elite.intel.session.StatusFlags.GuiFocus;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

import static elite.intel.util.SleepNoThrow.sleep;

/**
 * Dispatches panel navigation keystrokes on behalf of c
 * command handlers.
 * <p>
 * Owns no state itself - all panel/tab tracking lives in PanelStateTracker.
 * Command handlers instantiate this with their CommandOperator and call
 * openAndNavigate() / closeAndRestore(). Everything else is handled here.
 */
public class UINavigator {

    private static final Logger log = LogManager.getLogger(UINavigator.class);
    private final Status status = Status.getInstance();

    private static final int RANDOM_MIN = 99;
    private static final int RANDOM_MAX = 201;
    private static final int PANEL_OPEN_POLL_MS = 50;   // how often to check GuiFocus after sending open key
    private static final int PANEL_OPEN_TIMEOUT_MS = 3000; // per-attempt timeout before concluding the key was missed
    private static final int PANEL_OPEN_MAX_ATTEMPTS = 3;  // retry limit before giving up
    private static final int PANEL_SETTLE_MS = 10;  // settle time after panel confirms open before cycling tabs
    private static final int TAB_CYCLE_PAUSE_MS = 10; // extra pause between each tab keystroke

    private final PanelStateTracker tracker = PanelStateTracker.getInstance();

    public UINavigator() {
    }

    // -------------------------------------------------------------------------
    // Public API for command handlers
    // -------------------------------------------------------------------------

    /**
     * Open a panel, navigate to the target tab, and leave it open.
     * If the panel is already open (and we opened it), just navigates to the target tab.
     * Design contract: panels always open on their default tab (game behaviour + user convention).
     */
    public void openAndNavigate(GuiFocus panel, PanelTab target) {
        // If we already have this panel open and the game confirms it, just navigate.
        // Verify GuiFocus too - lastOpenedPanel can be stale if the player closed it externally.
        if (tracker.getLastOpenedPanel() == panel && status.getGuiFocus() == panel) {
            navigateToTargetTab(panel, target);
            return;
        }

        closeOpenPanel();

        PanelState<?> state = tracker.getState(panel);
        if (state == null) {
            return;
        }

        tracker.notifyEliteIntelOpeningPanel(panel);
        pressOpenUntilShown(panel);

        // Panel is now open. Per design contract it is always on the default tab.
        state.resetToDefault();

        navigateToTargetTab(panel, target);
        inputDelay(250);
    }

    /**
     * Opens a panel and leaves it on whatever tab the game shows, touching no tab and assuming none.
     * <p>
     * WHY: the game reopens a panel on the tab it was last left on, which only Elite-Intel's own closes keep
     * at the default. A caller that cannot afford a wrong guess (the docking request) opens it this way and moves
     * only from a tab the tracker knows ({@link #navigateIfTabKnown}).
     *
     * @return true once the game reports the panel open
     */
    public boolean openOnRememberedTab(GuiFocus panel) {
        if (tracker.getState(panel) == null) {
            throw new IllegalArgumentException("No tab-tracked panel for GuiFocus: " + panel);
        }
        tracker.notifyEliteIntelOpeningPanel(panel);
        pressOpenUntilShown(panel);
        return status.getGuiFocus() == panel;
    }

    /**
     * Moves an open panel to a tab when the tracker knows which tab it is on, and does nothing otherwise.
     *
     * @return true if the tracker knew the tab and the steps were sent
     */
    public boolean navigateIfTabKnown(GuiFocus panel, PanelTab target) {
        PanelState<?> state = tracker.getState(panel);
        if (state == null || !state.isKnown()) {
            return false;
        }
        navigateToTargetTab(panel, target);
        return true;
    }

    /**
     * Records that an open panel is proven to be on the given tab, so {@link #closeAndRestore} can step back
     * to the default from there.
     */
    @SuppressWarnings({"unchecked", "rawtypes"})
    public void confirmTab(GuiFocus panel, PanelTab tab) {
        PanelState state = tracker.getState(panel);
        if (state != null) {
            state.recordTab((Enum & PanelTab) tab);
        }
    }

    /**
     * Closes a panel whose tab is not known, leaving it where it is and the tracker saying so.
     * Sends the panel key only while the game reports the panel open, since that key is a toggle.
     */
    public void closeOnUnknownTab(GuiFocus panel) {
        PanelState<?> state = tracker.getState(panel);
        if (status.getGuiFocus() == panel) {
            closePanel(panel);
            inputDelay(RANDOM_MAX);
        }
        tracker.notifyEliteIntelClosedPanel();
        if (state != null) {
            state.markUnknown();
        }
    }

    /**
     * Sends the panel's open key until the game reports it open, unless it already does.
     * openPanel() is a toggle - sending it while the panel is open would close it.
     */
    private void pressOpenUntilShown(GuiFocus panel) {
        if (status.getGuiFocus() == panel) {
            tracker.notifyEliteIntelOpenSettled();
            return;
        }
        for (int attempt = 1; attempt <= PANEL_OPEN_MAX_ATTEMPTS; attempt++) {
            boolean bound = openPanel(panel);
            if (waitForPanel(panel)) break;
            if (!bound) {
                // The panel key is unbound in the game: retrying only re-sends the same key and
                // re-announces "key binding not found" (InputSequenceExecutor already announced once).
                // A missing binding is permanent, so fail fast instead of spamming attempts.
                log.warn("Panel {} key is unbound; aborting after one attempt", panel);
                break;
            }
            log.warn("Panel {} did not open after {}ms (attempt {}/{}), retrying",
                    panel, PANEL_OPEN_TIMEOUT_MS, attempt, PANEL_OPEN_MAX_ATTEMPTS);
        }
        // The tracker has seen the panel arrive by now (it hears GuiFocus before Status does), or never will.
        tracker.notifyEliteIntelOpenSettled();
        sleep(PANEL_SETTLE_MS);
    }


    /**
     * Tells the tracker that the game has already reset a panel to its default tab
     * without any keystroke from us - e.g. when the game switches context on SRV
     * deploy/recover. No keystrokes are sent; this is purely a state sync.
     */
    public void assumeDefaultState(GuiFocus panel) {
        PanelState<?> state = tracker.getState(panel);
        if (state != null) {
            state.resetToDefault();
        }
    }

    /**
     * Backs out of whatever UI the game has open so the next panel opens on a clean focus.
     */
    public void closeOpenPanel() {
        StatusFlags.GuiFocus lastOpened = tracker.getLastOpenedPanel();
        if (lastOpened != null) {
            if (status.getGuiFocus() == lastOpened) {
                closeAndRestore(lastOpened);
            } else {
                // Tracker is stale: panel was closed externally (player action or failed open).
                // Sync the tracker without sending any keystrokes - the panel is already closed.
                tracker.notifyEliteIntelClosedPanel();
            }
        }

        if (status.isFssModeActive()) {

            GameControllerBus.publish(GameInputSequenceEvent.single(GameInputStep.bindingTap(Bindings.GameCommand.BINDING_EXPLORATION_FSSQUIT.getGameBinding())));
        }

        if (status.isSaaModeActive()) {
            GameControllerBus.publish(GameInputSequenceEvent.single(GameInputStep.bindingTap(Bindings.GameCommand.EXPLORATION_SAAEXIT_THIRD_PERSON.getGameBinding())));
        }

        // WHY: a full-screen mode (maps, FSS, SAA, station services, codex) sits several UI_Back presses
        // deep, so back all the way out of it. Three is enough for a side panel. This used to be behind a
        // commander toggle - with it off the next panel opened on top of a stale focus and every
        // subsequent keystroke went astray, so backing out is now unconditional.
        int backTaps = isInDeepUiMode() ? 10 : 3;
        for (int i = 0; i < backTaps; i++) {
            GameControllerBus.publish(GameInputSequenceEvent.single(GameInputStep.bindingTap(Bindings.GameCommand.BINDING_EXIT_KEY.getGameBinding())));
        }
    }

    /**
     * Backs out of an open panel, map or full-screen mode, and sends nothing when the game shows none.
     * <p>
     * WHY: {@link #closeOpenPanel()} always fires at least three UI_Back presses, which is harmless before a
     * panel opens but not before a custom command - a macro started from the docked station menu would be
     * backed out of the very screen it was recorded on.
     */
    public void closeOpenUi() {
        if (status.getGuiFocus() == GuiFocus.NO_FOCUS && !isInDeepUiMode()) {
            return;
        }
        closeOpenPanel();
    }

    private boolean isInDeepUiMode() {
        if (status.isGalaxyMapOpen()) return true;
        if (status.isSystemMapOpen()) return true;
        if (status.isOrreryOpen()) return true;
        if (status.isFssModeActive()) return true;
        if (status.isSaaModeActive()) return true;
        if (status.isStationServicesOpen()) return true;
        return status.isCodexOpen();
    }


    /**
     * Retrace steps back to the default tab, then close the panel.
     * Always retraces regardless of how far navigation went - the user
     * expects panels to be left on the default tab after every close.
     */
    public void closeAndRestore(GuiFocus panel) {
        PanelState<?> state = tracker.getState(panel);
        if (state == null) {
            return;
        }
        navigateToDefaultTab(panel, state.getDefault());
        closePanel(panel);
        inputDelay(RANDOM_MAX);
        tracker.notifyEliteIntelClosedPanel();
        state.resetToDefault();
    }

    // -------------------------------------------------------------------------
    // Private navigation helpers
    // -------------------------------------------------------------------------

    // Always navigate to target by going right (NEXT_PANEL).
    // NOTE: Frontier inverted the tab direction bindings. Do not "fix" this.
    @SuppressWarnings({"unchecked", "rawtypes"})

    private void navigateToTargetTab(GuiFocus panel, PanelTab target) {
        PanelState state = tracker.getState(panel);
        if (state == null) {
            return;
        }
        int steps = state.stepsToRight(target);
        if (steps == 0) return;
        String key;
        if (target instanceof CenterPanel) {
            key = Bindings.GameCommand.BINDING_UI_DOWN.getGameBinding();
        } else {
            key = Bindings.GameCommand.BINDING_CYCLE_NEXT_PANEL.getGameBinding();
        }

        for (int i = 0; i < steps; i++) {
            sleep(TAB_CYCLE_PAUSE_MS);
            GameControllerBus.publish(GameInputSequenceEvent.single(GameInputStep.bindingTap(key))); // always tap - binding.hold flag must be ignored for tab cycling
        }
        state.recordTab((Enum & PanelTab) target);
    }

    // Always navigate to default by going left (PREVIOUS_PANEL).
    // NOTE: Frontier inverted the tab direction bindings. Do not "fix" this.
    @SuppressWarnings({"unchecked", "rawtypes"})
    private void navigateToDefaultTab(GuiFocus panel, PanelTab defaultTarget) {
        PanelState state = tracker.getState(panel);
        if (state == null) {
            return;
        }
        int steps = state.stepsToLeft(defaultTarget);
        if (steps == 0) return;
        String key = Bindings.GameCommand.BINDING_CYCLE_PREVIOUS_PANEL.getGameBinding();
        for (int i = 0; i < steps; i++) {
            GameControllerBus.publish(GameInputSequenceEvent.single(GameInputStep.bindingTap(key))); // always tap - binding.hold flag must be ignored for tab cycling
            sleep(TAB_CYCLE_PAUSE_MS);
        }
        state.recordTab((Enum & PanelTab) defaultTarget);
    }


    /**
     * Polls {@link Status#getGuiFocus()} until the panel opens or the timeout expires.
     *
     * @return true if the panel opened, false if the timeout was reached (key was likely missed)
     */
    private boolean waitForPanel(GuiFocus panel) {
        long deadline = System.currentTimeMillis() + PANEL_OPEN_TIMEOUT_MS;
        while (status.getGuiFocus() != panel && System.currentTimeMillis() < deadline) {
            sleep(PANEL_OPEN_POLL_MS);
        }
        return status.getGuiFocus() == panel;
    }

    /**
     * Sends the panel's focus keystroke.
     *
     * @return true if the resolved key is actually bound in the game (and was dispatched);
     * false if no binding applies to the current context or the key is unbound - the caller
     * uses this to avoid retrying a permanently missing binding.
     */
    private boolean openPanel(GuiFocus panel) {
        Status status = Status.getInstance();
        String binding = null;
        if (status.isInSrv()) {
            binding = switch (panel) {
                case EXTERNAL_PANEL -> Bindings.GameCommand.BINDING_FOCUS_LEFT_PANEL_BUGGY.getGameBinding();
                case COMMS_PANEL -> Bindings.GameCommand.BINDING_FOCUS_COMMS_PANEL_BUGGY.getGameBinding();
                case INTERNAL_PANEL -> Bindings.GameCommand.BINDING_FOCUS_INTERNAL_PANEL_BUGGY.getGameBinding();
                case CENTRAL_PANEL -> Bindings.GameCommand.BINDING_FOCUS_ROLE_PANEL_BUGGY.getGameBinding();
                default -> throw new IllegalArgumentException("No panel binding for GuiFocus: " + panel);
            };
        } else if (status.isInMainShip() || status.isInFighter()) {
            binding = switch (panel) {
                case EXTERNAL_PANEL -> Bindings.GameCommand.BINDING_FOCUS_LEFT_PANEL.getGameBinding();
                case COMMS_PANEL -> Bindings.GameCommand.BINDING_FOCUS_COMMS_PANEL.getGameBinding();
                case INTERNAL_PANEL -> Bindings.GameCommand.BINDING_FOCUS_INTERNAL_PANEL.getGameBinding();
                case CENTRAL_PANEL -> Bindings.GameCommand.BINDING_FOCUS_ROLE_PANEL.getGameBinding();
                default -> throw new IllegalArgumentException("No panel binding for GuiFocus: " + panel);
            };
        }
        if (binding == null) {
            return false; // no panel binding applies to the current context (e.g. on foot)
        }
        GameControllerBus.publish(GameInputSequenceEvent.of(
                GameInputStep.bindingTap(binding), // panel focus keys must be tapped, not held
                GameInputStep.delay(RANDOM_MAX)
        ));
        return isBound(binding);
    }

    /** True if the game currently has a key assigned to the given binding id (shares BindingsMonitor's live map). */
    private boolean isBound(String bindingId) {
        Map<String, KeyBindingsParser.KeyBinding> bindings = BindingsMonitor.getInstance().getBindings();
        return bindings != null && bindings.get(bindingId) != null;
    }

    private void closePanel(GuiFocus panel) {
        tracker.notifyEliteIntelClosingPanel(panel);
        // Pressing the panel's own open key again closes it
        openPanel(panel);
    }

    public static int randomDelay() {
        return RANDOM_MIN + ThreadLocalRandom.current().nextInt(RANDOM_MAX - RANDOM_MIN + 1);
    }

    private void inputDelay(int delayMs) {
        GameControllerBus.publish(GameInputSequenceEvent.single(GameInputStep.delay(delayMs)));
    }
}
