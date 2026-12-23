package elite.intel.ai.mouth.supertonic;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;

class SupertonicTTSTest {

    @Test
    void splitsOnSentenceEndingPunctuationButNotOnCommas() {
        assertArrayEquals(new String[]{"Hello, Commander.", "Ready?", "Go!", "Now"},
                "Hello, Commander. Ready? Go! Now".split(SupertonicTTS.SENTENCE_BOUNDARY));
    }

    @Test
    void keepsAnAbbreviatedMarkInOneSentence() {
        assertArrayEquals(new String[]{"Your Cobra Mk. III is ready.", "Launch."},
                "Your Cobra Mk. III is ready. Launch.".split(SupertonicTTS.SENTENCE_BOUNDARY));
        assertArrayEquals(new String[]{"Кобра Мк. III готова.", "Старт."},
                "Кобра Мк. III готова. Старт.".split(SupertonicTTS.SENTENCE_BOUNDARY));
    }

    @Test
    void neverSplitsADecimal() {
        assertArrayEquals(new String[]{"Jump range 3.4 light years.", "Fuel at 12.5 tons."},
                "Jump range 3.4 light years. Fuel at 12.5 tons.".split(SupertonicTTS.SENTENCE_BOUNDARY));
    }

    @Test
    void keepsAScaleAbbreviatedWithADotInOneSentence() {
        assertArrayEquals(new String[]{"На счету 6,7 млн. кредитов.", "Готово."},
                "На счету 6,7 млн. кредитов. Готово.".split(SupertonicTTS.SENTENCE_BOUNDARY));
        assertArrayEquals(new String[]{"Kontostand 6,7 Mio. Credits.", "Fertig."},
                "Kontostand 6,7 Mio. Credits. Fertig.".split(SupertonicTTS.SENTENCE_BOUNDARY));
    }

    @Test
    void stillEndsASentenceOnAScaleAbbreviation() {
        assertArrayEquals(new String[]{"Стоимость 6,7 млн.", "Готово."},
                "Стоимость 6,7 млн. Готово.".split(SupertonicTTS.SENTENCE_BOUNDARY));
    }
}
