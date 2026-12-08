package elite.intel.util;

import elite.intel.i18n.Language;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TtsFillerRulesTest {

    @Test
    void preservesCaseWhenNoFillerIsRemoved() {
        assertEquals("detriti", TtsFillerRules.stripLeading("detriti", Language.IT));
    }

    @Test
    void capitalizesTheTextAfterRemovingAFiller() {
        assertEquals("Detriti", TtsFillerRules.stripLeading("eh, detriti", Language.IT));
    }
}
