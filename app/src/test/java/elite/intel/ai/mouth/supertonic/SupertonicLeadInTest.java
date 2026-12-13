package elite.intel.ai.mouth.supertonic;

import elite.intel.i18n.Language;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Every sentence reaches the model after two commas, so the model does not swallow the start of its first word.
 */
class SupertonicLeadInTest {

    @Test
    void everySentenceStartsWithTheLeadIn() {
        assertEquals(", , Affirmative.", SupertonicTTS.getInstance().textForSynthesis("Affirmative.", Language.EN));
    }

    @Test
    void theLeadInComesBeforeEverySentenceWhateverItsLanguage() {
        String italian = SupertonicTTS.getInstance().textForSynthesis("Certo.", Language.IT);
        assertEquals(SupertonicTTS.LEAD_IN, italian.substring(0, SupertonicTTS.LEAD_IN.length()));
    }
}
