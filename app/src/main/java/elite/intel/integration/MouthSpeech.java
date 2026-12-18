package elite.intel.integration;

import elite.intel.ai.mouth.VocalisationHandle;
import elite.intel.ai.mouth.subscribers.VocalisationRouter;
import elite.intel.ai.mouth.subscribers.events.TTSInterruptEvent;
import elite.intel.ai.mouth.subscribers.events.VocalisationRequestEvent;
import elite.intel.eventbus.GameEventBus;
import elite.intel.i18n.Language;

import javax.annotation.Nullable;

/**
 * FrameShift Command's announcements spoken by the active Mouth, in the ship's voice: an ordinary line as
 * interruptible system speech, a critical one as a mission-critical announcement. Both are heard the way VEGA is,
 * over the transmission effect on foot or in an SRV.
 */
final class MouthSpeech implements FrameShiftLink.Speech {

    @Override
    public VocalisationHandle speak(String text, @Nullable Language language, boolean critical) {
        VocalisationRequestEvent request;
        if (critical) {
            // WHY the interrupt first: a critical line cuts in the way the commander's voice does, stopping and
            // dropping interruptible speech. The interrupt spares a mission-critical line already playing, so this
            // one queues behind it.
            GameEventBus.publish(new TTSInterruptEvent());
            request = VocalisationRequestEvent.missionCritical(text, language);
        } else {
            request = VocalisationRequestEvent.systemSpeech(text, language);
        }
        VocalisationRouter.publishToMouth(request);
        return request.handle();
    }

    @Override
    public void cancel(VocalisationHandle line) {
        GameEventBus.publish(new TTSInterruptEvent(line.requestId()));
    }
}
