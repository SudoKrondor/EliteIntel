package elite.intel.ai.mouth.supertonic;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SupertonicTTSPaceTest {

    @Test
    void neverAsksTheModelToGoFasterThanItsOwnPace() {
        assertEquals(0.85f, SupertonicTTS.modelPace(1f), 1e-6f);
        assertEquals(0.85f, SupertonicTTS.modelPace(1.2f), 1e-6f);
        assertEquals(0.85f, SupertonicTTS.modelPace(2f), 1e-6f);
    }

    @Test
    void stretchesTheRestOfThePaceAfterwards() {
        assertEquals(1.0, SupertonicTTS.stretchRate(1f), 1e-6);
        assertEquals(1.2, SupertonicTTS.stretchRate(1.2f), 1e-6);
        assertEquals(2.0, SupertonicTTS.stretchRate(2f), 1e-6);
    }
}
