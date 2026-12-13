package elite.intel.ai.mouth.supertonic;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SupertonicTTSPaceTest {

    @Test
    void neverAsksTheModelToGoFasterThanTheDefaultPace() {
        assertEquals(0.85f, SupertonicTTS.modelPace(1.2f), 1e-6f);
        assertEquals(0.85f, SupertonicTTS.modelPace(2f), 1e-6f);
    }

    @Test
    void rendersASlowerPaceInTheModelItself() {
        assertEquals(0.85f, SupertonicTTS.modelPace(1f), 1e-6f);
        assertEquals(0.765f, SupertonicTTS.modelPace(0.9f), 1e-6f);
        assertEquals(1.0, SupertonicTTS.stretchRate(1f), 1e-6);
        assertEquals(1.0, SupertonicTTS.stretchRate(0.9f), 1e-6);
    }

    @Test
    void stretchesTheRestOfThePaceAfterwards() {
        assertEquals(1.2, SupertonicTTS.stretchRate(1.2f), 1e-5);
        assertEquals(2.0, SupertonicTTS.stretchRate(2f), 1e-5);
    }
}
