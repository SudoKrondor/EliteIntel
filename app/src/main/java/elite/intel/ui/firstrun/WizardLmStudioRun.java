package elite.intel.ui.firstrun;

import elite.intel.ai.brain.inference.lmstudio.install.InstallOutcome;
import elite.intel.ai.brain.inference.lmstudio.install.LmStudioSetupOffer;
import elite.intel.eventbus.UiBus;
import elite.intel.session.SystemSession;
import elite.intel.ui.dialog.LmStudioInstallDialog;
import elite.intel.ui.event.RestartBrainEvent;

import javax.swing.*;

/**
 * The LM Studio install the wizard started, which runs in its own window while the commander carries on
 * (docs/FIRST_RUN_WIZARD.md, screen 5). Held here rather than by the AI screen, which is built again each time the
 * commander comes back to it, and outlives the wizard: the window stays up once the main window opens.
 * <p>
 * Event thread only.
 */
final class WizardLmStudioRun {

    /** How the install stands, as the AI screen tells it. */
    enum State {
        /** The window was never opened, or was closed before it started. */
        NOT_STARTED,
        RUNNING,
        DONE,
        /** It failed or was stopped: the Services tab's LM Studio button picks it up from there. */
        STOPPED
    }

    private static LmStudioInstallDialog window;
    private static State state = State.NOT_STARTED;
    private static final Runnable NOBODY = () -> { };
    private static Runnable onChange = NOBODY;

    private WizardLmStudioRun() {
    }

    static State state() {
        return state;
    }

    /** Tells {@code listener}, and no one else, when the install's state changes: the AI screen showing now. */
    static void follow(Runnable listener) {
        onChange = listener;
    }

    /**
     * Stops telling {@code listener}, if it is still the one told: a screen leaving. WHY only then: a screen built
     * again may have followed already, and must keep hearing.
     */
    static void unfollow(Runnable listener) {
        if (onChange == listener) onChange = NOBODY;
    }

    /** Opens the install window for {@code offer}, or brings it forward when it is already open. */
    static void open(LmStudioSetupOffer offer, boolean onAmd) {
        if (window != null && window.isDisplayable()) {
            window.toFront();
            return;
        }
        window = LmStudioInstallDialog.openAlongside(offer, onAmd, WizardLmStudioRun::save,
                new LmStudioInstallDialog.Listener() {
                    @Override
                    public void started() {
                        changeTo(State.RUNNING);
                    }

                    @Override
                    public void ended(InstallOutcome outcome) {
                        changeTo(outcome instanceof InstallOutcome.Completed ? State.DONE : State.STOPPED);
                    }
                });
    }

    /**
     * Brings a still-open install window in front of the main window, which opens over it when the wizard ends.
     */
    static void raise() {
        if (window != null && window.isDisplayable()) SwingUtilities.invokeLater(window::toFront);
    }

    private static void changeTo(State next) {
        state = next;
        onChange.run();
    }

    /**
     * The install's last step, on its own thread. Writes the settings the Services tab's save would, and restarts
     * the brain the same way: a no-op while the wizard is up, since no service runs yet, and what puts VEGA on the
     * new model when the install ends after the main window has opened.
     */
    private static void save(String address, String model) {
        SystemSession session = SystemSession.getInstance();
        session.setLmStudioSettings(address, model);
        session.setUseLocalCommandLlm(true);
        session.setUseLocalQueryLlm(true);
        UiBus.publish(new RestartBrainEvent());
    }
}
