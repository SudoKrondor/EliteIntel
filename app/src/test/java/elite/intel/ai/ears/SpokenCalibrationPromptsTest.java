package elite.intel.ai.ears;

import elite.intel.ai.brain.i18n.ResponseTextProvider;
import elite.intel.i18n.Language;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNotEquals;

/**
 * {@link CalibrationPrompts#SPOKEN} keeps what the main window's calibration always said: every phase and finding is a
 * line VEGA has in every language. The response bundles hand back the key itself for a line they lack, which TTS
 * would then read out.
 */
class SpokenCalibrationPromptsTest {

    @Test
    void everyPhaseIsSpokenInEveryLanguage() {
        for (CalibrationPrompts.Phase phase : CalibrationPrompts.Phase.values()) {
            assertSpoken(SpokenCalibrationPrompts.speechKey(phase));
        }
    }

    @Test
    void everyFindingIsSpokenInEveryLanguage() {
        for (CalibrationPrompts.Finding finding : CalibrationPrompts.Finding.values()) {
            assertSpoken(SpokenCalibrationPrompts.speechKey(finding));
        }
    }

    private static void assertSpoken(String key) {
        for (Language language : Language.values()) {
            assertNotEquals(key, ResponseTextProvider.getText(language, key), language + " has no line for " + key);
        }
    }
}
