package elite.intel.ai.brain.actions.handlers.commands.builtin;

import elite.intel.ai.hands.Bindings;
import elite.intel.ai.hands.events.GameInputSequenceEvent;
import elite.intel.ai.hands.events.GameInputStep;
import elite.intel.eventbus.GameControllerBus;
import elite.intel.session.Status;
import elite.intel.session.StatusFlags.GuiFocus;
import elite.intel.session.ui.LeftPanel;
import elite.intel.session.ui.PanelStateTracker;
import elite.intel.session.ui.UINavigator;

import java.time.Duration;

import static elite.intel.util.SleepNoThrow.sleep;

/**
 * The main ship's left panel, driven by key presses and read back from {@code GuiFocus} and the journal.
 */
final class ShipLeftPanelControls implements LeftPanelDockingRequest.LeftPanelControls {

    private static final GuiFocus LEFT_PANEL = GuiFocus.EXTERNAL_PANEL;

    /** How long the station gets to answer. The game writes the journal line as the request goes out. */
    private static final Duration REPLY_TIMEOUT = Duration.ofMillis(2000);
    /** How long a UI_Back gets to show up in Status.json (polled every 120 ms) before we call the panel open. */
    private static final int BACK_SETTLE_MS = 1000;
    /** How long backing out of other UI gets before the panel is opened. */
    private static final int CLEAR_FOCUS_MS = 1500;
    private static final int FOCUS_POLL_MS = 50;
    private static final int TAB_SETTLE_MS = 400;

    private final UINavigator navigator;
    private final DockingReplyWatch replies;
    private final Status status = Status.getInstance();

    ShipLeftPanelControls(UINavigator navigator, DockingReplyWatch replies) {
        this.navigator = navigator;
        this.replies = replies;
    }

    @Override
    public boolean isTabTracked() {
        return PanelStateTracker.getInstance().getLeftPanel().isKnown();
    }

    @Override
    public void assumeNavigation() {
        navigator.confirmTab(LEFT_PANEL, LeftPanel.NAVIGATION);
    }

    @Override
    public boolean open() {
        navigator.closeOpenPanel();
        if (!awaitFocus(GuiFocus.NO_FOCUS, CLEAR_FOCUS_MS)) {
            return false;
        }
        return navigator.openOnRememberedTab(LEFT_PANEL);
    }

    @Override
    public boolean goToContacts() {
        if (!navigator.navigateIfTabKnown(LEFT_PANEL, LeftPanel.CONTACTS)) {
            return false;
        }
        sleep(TAB_SETTLE_MS);
        return true;
    }

    @Override
    public void forgetEarlierReplies() {
        replies.forgetEarlierReplies();
    }

    @Override
    public void pressRequestDocking() {
        GameControllerBus.publish(GameInputSequenceEvent.of(
                // On Contacts the cursor may sit on the request button, where UI_Right would step back to the
                // station entry: go left onto the list first.
                GameInputStep.bindingTap(Bindings.GameCommand.BINDING_UI_LEFT.getGameBinding()),
                GameInputStep.bindingTap(Bindings.GameCommand.BINDING_UI_DOWN.getGameBinding()),
                GameInputStep.bindingHold(Bindings.GameCommand.BINDING_UI_UP.getGameBinding(), 700), // the station heads the list
                GameInputStep.bindingTap(Bindings.GameCommand.BINDING_UI_RIGHT.getGameBinding()),
                GameInputStep.delay(700),
                GameInputStep.bindingHold(Bindings.GameCommand.BINDING_UI_SELECT.getGameBinding(), 120)
        ));
    }

    @Override
    public boolean awaitReply() {
        return replies.awaitReply(REPLY_TIMEOUT);
    }

    @Override
    public LeftPanelDockingRequest.AfterBack back() {
        GameControllerBus.publish(GameInputSequenceEvent.single(
                GameInputStep.bindingTap(Bindings.GameCommand.BINDING_UI_BACK.getGameBinding())));
        sleep(FOCUS_POLL_MS);
        long deadline = System.currentTimeMillis() + BACK_SETTLE_MS;
        while (System.currentTimeMillis() < deadline) {
            GuiFocus focus = status.getGuiFocus();
            if (focus == GuiFocus.NO_FOCUS) return LeftPanelDockingRequest.AfterBack.PANEL_CLOSED;
            if (focus != LEFT_PANEL) return LeftPanelDockingRequest.AfterBack.SOMETHING_ELSE;
            sleep(FOCUS_POLL_MS);
        }
        return LeftPanelDockingRequest.AfterBack.PANEL_STILL_OPEN;
    }

    @Override
    public void closeOnContacts() {
        navigator.confirmTab(LEFT_PANEL, LeftPanel.CONTACTS);
        navigator.closeAndRestore(LEFT_PANEL);
    }

    @Override
    public void closeOnUnknownTab() {
        navigator.closeOnUnknownTab(LEFT_PANEL);
    }

    private boolean awaitFocus(GuiFocus wanted, int timeoutMs) {
        long deadline = System.currentTimeMillis() + timeoutMs;
        while (status.getGuiFocus() != wanted && System.currentTimeMillis() < deadline) {
            sleep(FOCUS_POLL_MS);
        }
        return status.getGuiFocus() == wanted;
    }
}
