package elite.intel.mobilehud;

import com.google.common.eventbus.Subscribe;
import elite.intel.ai.ears.RemotePushToTalkEvent;
import elite.intel.eventbus.DeviceBus;
import elite.intel.eventbus.UiBus;
import elite.intel.session.SystemSession;
import elite.intel.ui.event.PttModeChangedEvent;
import elite.intel.ui.event.SleepWakeStateChangedEvent;
import elite.intel.ui.event.ToggleSleepWakeEvent;

import java.util.function.Consumer;

/**
 * The phone's buttons, wired to the same places as the desktop's own: Sleep/Wake asks {@code AppController} exactly as
 * the AI tab button does (so VEGA says "Sleeping." and the button there follows), and push-to-talk is one more trigger
 * of {@link elite.intel.ai.ears.PushToTalkService}, beside the controller and mouse buttons.
 * <p>
 * The state is kept here rather than read from {@link SystemSession} each time, which would be a database read per
 * question; it follows the events that announce every change.
 */
final class MobileHudVoice implements VoiceControl {

    private volatile State state;
    private volatile Consumer<State> listener = s -> {
    };

    MobileHudVoice() {
        SystemSession session = SystemSession.getInstance();
        state = new State(session.isPushToTalkEnabled(), session.isSleeping());
        UiBus.register(this);
    }

    @Override
    public State state() {
        return state;
    }

    @Override
    public void listen(Consumer<State> changes) {
        listener = changes;
    }

    @Override
    public void sleep(boolean asleep) {
        State now = state;
        if (now.pushToTalk() || now.asleep() == asleep) return;
        UiBus.publish(new ToggleSleepWakeEvent(asleep));
    }

    @Override
    public void talk(boolean held) {
        DeviceBus.publish(new RemotePushToTalkEvent(held));
    }

    @Subscribe
    public void onSleepWakeStateChanged(SleepWakeStateChangedEvent event) {
        change(new State(state.pushToTalk(), event.sleeping()));
    }

    @Subscribe
    public void onPttModeChanged(PttModeChangedEvent event) {
        change(new State(event.isActive(), state.asleep()));
    }

    private synchronized void change(State next) {
        if (next.equals(state)) return;
        state = next;
        listener.accept(next);
    }
}
