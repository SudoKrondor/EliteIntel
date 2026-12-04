package elite.intel.ui.firstrun;

import elite.intel.ai.ears.CalibrationPrompts.Finding;
import elite.intel.ui.firstrun.MicrophonePage.Outcome;
import org.junit.jupiter.api.Test;

import java.util.EnumSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** What the calibration's findings tell the commander on screen 4 (docs/FIRST_RUN_WIZARD.md). */
class MicrophonePageTest {

    @Test
    void nothingFoundIsReady() {
        assertEquals(Outcome.READY, MicrophonePage.outcomeOf(Set.of()));
    }

    @Test
    void eachFindingIsSaid() {
        assertEquals(Outcome.NOISY_ROOM, MicrophonePage.outcomeOf(Set.of(Finding.NOISY_ROOM)));
        assertEquals(Outcome.TOO_QUIET, MicrophonePage.outcomeOf(Set.of(Finding.MIC_TOO_QUIET)));
    }

    /** A noisy room still works; a microphone too quiet is the one the commander can fix, so it is the one said. */
    @Test
    void tooQuietOutranksANoisyRoom() {
        assertEquals(Outcome.TOO_QUIET, MicrophonePage.outcomeOf(EnumSet.allOf(Finding.class)));
    }
}
