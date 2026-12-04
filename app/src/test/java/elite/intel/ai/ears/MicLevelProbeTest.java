package elite.intel.ai.ears;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MicLevelProbeTest {

    @Test
    void digitalSilenceIsSilenceButAQuietRoomIsNot() {
        assertTrue(MicLevelProbe.isSilence(0));
        assertTrue(MicLevelProbe.isSilence(0.4));
        assertFalse(MicLevelProbe.isSilence(30), "a quiet room");
    }
}
