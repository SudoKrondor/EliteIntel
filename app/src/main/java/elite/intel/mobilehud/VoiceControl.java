package elite.intel.mobilehud;

import java.util.function.Consumer;

/**
 * VEGA's ears, as far as a phone may touch them: the Sleep/Wake gate in hands-free mode, the push-to-talk gate in
 * push-to-talk mode. Nothing here reaches the game.
 * <p>
 * Which of the two the commander uses is the desktop's setting, never the phone's: the phone is told the mode and
 * shows the button that fits it.
 */
interface VoiceControl {

    /**
     * @param pushToTalk the commander's push-to-talk setting is on, so the button holds the microphone open
     * @param asleep     the Sleep/Wake gate is closed; consulted only when {@code pushToTalk} is off
     */
    record State(boolean pushToTalk, boolean asleep) {
    }

    State state();

    /**
     * Tells {@code changes} each new state. One listener, set once.
     */
    void listen(Consumer<State> changes);

    /**
     * Asks for the Sleep/Wake gate to close ({@code true}) or open. Ignored under push-to-talk, where there is no
     * sleep, and when the gate is already that way.
     */
    void sleep(boolean asleep);

    /**
     * The phone's push-to-talk button went down ({@code true}) or up. Must not block: it is called on the socket's
     * thread with a lock held.
     */
    void talk(boolean held);
}
