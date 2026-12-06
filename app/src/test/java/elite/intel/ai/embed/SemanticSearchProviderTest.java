package elite.intel.ai.embed;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNull;

/**
 * A model that cannot load degrades semantic search to word matching instead of failing every turn. A Windows
 * commander's tokenizer native library failed to load (2026-12-06): the first load threw
 * {@link UnsatisfiedLinkError}, every later one {@link NoClassDefFoundError}, and neither is an exception.
 */
class SemanticSearchProviderTest {

    @Test
    void aNativeLibraryThatFailsToLoadMeansNoModel() {
        assertNull(SemanticSearchProvider.loadOrNull(() -> {
            throw new UnsatisfiedLinkError("Can't load library: libwinpthread-1.dll");
        }));
    }

    @Test
    void aClassWhoseNativeSetupFailedEarlierMeansNoModel() {
        assertNull(SemanticSearchProvider.loadOrNull(() -> {
            throw new NoClassDefFoundError("Could not initialize class ai.djl.huggingface.tokenizers.jni.LibUtils");
        }));
    }

    @Test
    void aMissingModelFileMeansNoModel() {
        assertNull(SemanticSearchProvider.loadOrNull(() -> {
            throw new IllegalStateException("model file missing");
        }));
    }
}
