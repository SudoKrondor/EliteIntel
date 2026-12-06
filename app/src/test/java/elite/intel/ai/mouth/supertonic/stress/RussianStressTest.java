package elite.intel.ai.mouth.supertonic.stress;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertNull;

/**
 * Stress models that cannot load leave Russian unmarked instead of stopping the voice. A Windows commander's
 * tokenizer native library failed to load (2026-12-06): the first load threw {@link UnsatisfiedLinkError}, every
 * later one {@link NoClassDefFoundError}, and neither is an exception.
 */
class RussianStressTest {

    @TempDir
    Path modelDir;

    @Test
    void aNativeLibraryThatFailsToLoadMeansNoStressMarks() {
        assertNull(RussianStress.loadOrNull(modelDir, dir -> {
            throw new UnsatisfiedLinkError("Can't load library: libwinpthread-1.dll");
        }));
    }

    @Test
    void aClassWhoseNativeSetupFailedEarlierMeansNoStressMarks() {
        assertNull(RussianStress.loadOrNull(modelDir, dir -> {
            throw new NoClassDefFoundError("Could not initialize class ai.djl.huggingface.tokenizers.jni.LibUtils");
        }));
    }

    @Test
    void aMissingModelFolderMeansNoStressMarks() {
        assertNull(RussianStress.loadOrNull(modelDir.resolve("absent"), dir -> {
            throw new AssertionError("a missing folder is never handed to the loader");
        }));
    }
}
