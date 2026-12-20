package elite.intel.ai.brain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The supported-local-model match is a case-insensitive substring on the root name {@code gemma-4-e4b},
 * so namespaced/tagged variants (e.g. {@code google/gemma-4-e4b}, {@code gemma-4-e4b:latest}) still pass
 * while V1.0's {@code tulu} model and any other model fail.
 */
class LocalLlmModelCheckTest {

    @Test
    void acceptsSupportedRootWithAnyNamespaceOrTag() {
        assertTrue(LocalLlmModelCheck.isSupported("gemma-4-e4b"));
        assertTrue(LocalLlmModelCheck.isSupported("google/gemma-4-e4b"));
        assertTrue(LocalLlmModelCheck.isSupported("gemma-4-e4b:latest"));
        assertTrue(LocalLlmModelCheck.isSupported("  GOOGLE/Gemma-4-E4B  "));
    }

    /**
     * Reported to work by commanders with the hardware for it, so it is accepted without a nag.
     */
    @Test
    void acceptsTheLargerGemmaReportedToWork() {
        assertTrue(LocalLlmModelCheck.isSupported("google/gemma-4-26b-a4b"));
        assertTrue(LocalLlmModelCheck.isSupported("gemma-4-26b-a4b"));
        assertFalse(LocalLlmModelCheck.isSupported("google/gemma-4-31b"));
    }

    @Test
    void rejectsOtherModelsAndBlanks() {
        assertFalse(LocalLlmModelCheck.isSupported("tulu3.1:8b-supernova"));
        assertFalse(LocalLlmModelCheck.isSupported("gemma-2-9b"));
        assertFalse(LocalLlmModelCheck.isSupported(""));
        assertFalse(LocalLlmModelCheck.isSupported("   "));
        assertFalse(LocalLlmModelCheck.isSupported(null));
    }

    /**
     * The prefix agreed with the bridge's developer (2026-12-20), case ignored, with a model named after it.
     */
    @Test
    void recognisesTheBridgePrefixOnly() {
        assertTrue(LocalLlmModelCheck.isBridge("eibridge/claude-sonnet"));
        assertTrue(LocalLlmModelCheck.isBridge("  EIBridge/gpt-5  "));
        assertFalse(LocalLlmModelCheck.isBridge("eibridge/"));
        assertFalse(LocalLlmModelCheck.isBridge("google/eibridge-claude"));
        assertFalse(LocalLlmModelCheck.isBridge("google/gemma-4-e4b"));
        assertFalse(LocalLlmModelCheck.isBridge(""));
        assertFalse(LocalLlmModelCheck.isBridge(null));
    }

    @Test
    void aBridgeIsAnnouncedOnceInsteadOfTheGemmaWarning() {
        assertEquals(LocalLlmModelCheck.Warning.BRIDGE_FIRST_SEEN,
                LocalLlmModelCheck.warningFor("eibridge/claude-sonnet", false));
        assertEquals(LocalLlmModelCheck.Warning.NONE,
                LocalLlmModelCheck.warningFor("eibridge/claude-sonnet", true));
    }

    /**
     * A bridge relaying to a Gemma is still a bridge: what answers is not the model this version was tested on.
     */
    @Test
    void aBridgeNamingGemmaIsStillABridge() {
        assertEquals(LocalLlmModelCheck.Warning.BRIDGE_FIRST_SEEN,
                LocalLlmModelCheck.warningFor("eibridge/gemma-4-e4b", false));
    }

    /**
     * Hearing the bridge notice says nothing about a wrong local model: that warning still comes at every start.
     */
    @Test
    void otherModelsAreJudgedAsBefore() {
        assertEquals(LocalLlmModelCheck.Warning.NONE, LocalLlmModelCheck.warningFor("google/gemma-4-e4b", false));
        assertEquals(LocalLlmModelCheck.Warning.UNSUPPORTED_MODEL,
                LocalLlmModelCheck.warningFor("qwen3.5-4b", false));
        assertEquals(LocalLlmModelCheck.Warning.UNSUPPORTED_MODEL,
                LocalLlmModelCheck.warningFor("qwen3.5-4b", true));
    }
}
