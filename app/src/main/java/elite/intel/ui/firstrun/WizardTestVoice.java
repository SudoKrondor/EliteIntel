package elite.intel.ui.firstrun;

import elite.intel.ai.mouth.sherpa.SherpaOnnxTTS;
import elite.intel.ai.mouth.subscribers.events.LocalVoiceAuditionEvent;
import elite.intel.ai.mouth.supertonic.SupertonicTTS;
import elite.intel.ai.mouth.supertonic.SupertonicVoices;
import elite.intel.eventbus.GameEventBus;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import static elite.intel.ui.i18n.MultiLingualTextProvider.getText;

/**
 * The Ready screen's test voice (docs/FIRST_RUN_WIZARD.md, screen 7): one sentence in the chosen language, in
 * Supertonic's {@link SupertonicVoices#EMMA}, with only the speech output started - no service runs yet.
 * <p>
 * WHY started in the radio role: the main role greets the commander when it starts, which the wizard does not want,
 * and a voice audition plays in either role. The services set the role they need before they start the engine, so
 * {@link #stopIfStarted} need only stop it.
 */
final class WizardTestVoice {

    private static final Logger log = LogManager.getLogger(WizardTestVoice.class);

    private static boolean started;

    private WizardTestVoice() {
    }

    /** Plays the test sentence, starting the engine the first time. Blocks while the engine loads - not for the EDT. */
    static synchronized void play() {
        if (!started) {
            SupertonicTTS engine = SupertonicTTS.getInstance();
            engine.setRole(SherpaOnnxTTS.Role.RADIO);
            engine.start();
            started = true;
        }
        GameEventBus.publish(new LocalVoiceAuditionEvent(getText("voiceTuning.test.sentence"),
                SupertonicVoices.EMMA.name()));
    }

    /**
     * Stops the engine if the test voice started it, before the services start their own. WHY before: a running engine
     * ignores a second start, so it would keep the radio role and never speak VEGA's narration. A sentence still
     * playing is cut off; waits for an engine still loading - not for the EDT.
     */
    static synchronized void stopIfStarted() {
        if (!started) return;
        started = false;
        try {
            SupertonicTTS.getInstance().stop();
        } catch (RuntimeException e) {
            // WHY broad: Finish waits on this before starting the services, so nothing here may keep the app from
            // opening. The services' own start of the engine reports a real fault.
            log.error("First-run wizard could not stop the test voice", e);
        }
    }
}
