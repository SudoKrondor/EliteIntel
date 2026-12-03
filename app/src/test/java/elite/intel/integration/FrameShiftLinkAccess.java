package elite.intel.integration;

import elite.intel.ai.mouth.VocalisationHandle;
import elite.intel.i18n.Language;

import java.time.Duration;
import java.util.UUID;

/** Gives tests in other packages a fresh link, never the app's singleton. */
public final class FrameShiftLinkAccess {

    /** Speaks nothing: these tests never announce. */
    private static final FrameShiftLink.Speech SILENT = new FrameShiftLink.Speech() {
        @Override
        public VocalisationHandle speak(String text, Language language, boolean critical) {
            return new VocalisationHandle(UUID.randomUUID().toString(), !critical, null);
        }

        @Override
        public void cancel(VocalisationHandle line) {
            line.complete();
        }
    };

    private FrameShiftLinkAccess() {
    }

    public static FrameShiftLink newLink() {
        return new FrameShiftLink(Duration.ofMillis(200), SILENT, System::nanoTime);
    }
}
