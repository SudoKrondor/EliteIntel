package elite.intel.ai.mouth.supertonic;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SupertonicTTSPaceTest {

    @Test
    void mapsTheVoiceTuningRangeToTheSherpaPaceRange() {
        assertEquals(0.9f, SupertonicTTS.toModelPace(1f), 1e-6f);
        assertEquals(1.2f, SupertonicTTS.toModelPace(1.5f), 1e-6f);
        assertEquals(1.5f, SupertonicTTS.toModelPace(2f), 1e-6f);
    }

    @Test
    void holdsSherpaAtNeutralPaceAndUsesWsolaForBothFasterAndSlowerSpeech() {
        assertEquals(1f, SupertonicTTS.nativeModelPace(), 1e-6f);
        assertEquals(0.9f, SupertonicTTS.wsolaTempo(1f), 1e-6f);
        assertEquals(1f, SupertonicTTS.wsolaTempo(1f + 1f / 6f), 1e-6f);
        assertEquals(1.5f, SupertonicTTS.wsolaTempo(2f), 1e-6f);
        assertTrue(SupertonicTTS.shouldUseWsola(1f));
        assertFalse(SupertonicTTS.shouldUseWsola(1f + 1f / 6f));
        assertTrue(SupertonicTTS.shouldUseWsola(2f));
    }
}
