package elite.intel.ai.ears;

import elite.intel.ai.mouth.subscribers.events.AiVoxResponseEvent;
import elite.intel.eventbus.GameEventBus;
import elite.intel.util.StringUtls;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

/**
 * {@link CalibrationPrompts#SPOKEN}: the calibration's prompts and findings in VEGA's voice, for the main window, where
 * the speech service is running.
 */
final class SpokenCalibrationPrompts implements CalibrationPrompts {

    private static final Logger log = LogManager.getLogger(SpokenCalibrationPrompts.class);
    // Upper bound on how long we wait for a TTS prompt to finish playing before
    // recording. Guards against a TTS pipeline that never signals completion.
    private static final int TTS_COMPLETION_TIMEOUT_MS = 15000;
    // Short settle delay after the prompt finishes so the speaker tail/click is
    // not captured at the start of the recording window.
    private static final int POST_PROMPT_SETTLE_MS = 300;

    @Override
    public void phase(Phase phase) {
        speakAndWait(speechKey(phase));
    }

    @Override
    public void finding(Finding finding) {
        GameEventBus.publish(new AiVoxResponseEvent(StringUtls.localizedResponse(speechKey(finding))));
    }

    /** The response-bundle key VEGA speaks for {@code phase}. */
    static String speechKey(Phase phase) {
        return switch (phase) {
            case STAY_QUIET -> "speech.audioCalibrationRemainSilent";
            case COUNT_TO_12 -> "speech.audioCalibrationCountTo12";
        };
    }

    /** The response-bundle key VEGA speaks for {@code finding}. */
    static String speechKey(Finding finding) {
        return switch (finding) {
            case NOISY_ROOM -> "speech.audioCalibrationNoisy";
            case MIC_TOO_QUIET -> "speech.audioCalibrationMicQuiet";
        };
    }

    /**
     * Speaks a calibration prompt and blocks until the TTS pipeline finishes playing it
     * (or until {@link #TTS_COMPLETION_TIMEOUT_MS} elapses), then waits a short settle
     * delay. This replaces a fixed sleep so a prompt longer than the old delay does not
     * bleed its audio tail into the recording window - important for localized prompts
     * whose spoken length varies by language.
     *
     * @param speechKey the llm-bundle key of the prompt to speak.
     */
    private static void speakAndWait(String speechKey) {
        CompletableFuture<Void> done = new CompletableFuture<>();
        GameEventBus.publish(new AiVoxResponseEvent(StringUtls.localizedResponse(speechKey), done));
        log.info("Prompted '{}', waiting up to {}ms for TTS to finish", speechKey, TTS_COMPLETION_TIMEOUT_MS);
        try {
            done.get(TTS_COMPLETION_TIMEOUT_MS, TimeUnit.MILLISECONDS);
            Thread.sleep(POST_PROMPT_SETTLE_MS);
        } catch (TimeoutException e) {
            log.warn("TTS prompt '{}' did not finish within {}ms; proceeding with calibration", speechKey, TTS_COMPLETION_TIMEOUT_MS);
        } catch (ExecutionException e) {
            log.warn("TTS prompt '{}' completed exceptionally: {}", speechKey,
                    e.getCause() != null ? e.getCause().getMessage() : e.getMessage());
        } catch (InterruptedException e) {
            log.warn("TTS prompt wait interrupted: {}", e.getMessage());
            Thread.currentThread().interrupt();
        }
    }
}
