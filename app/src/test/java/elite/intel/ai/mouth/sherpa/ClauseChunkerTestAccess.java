package elite.intel.ai.mouth.sherpa;

import java.util.List;

public final class ClauseChunkerTestAccess {

    private ClauseChunkerTestAccess() {
    }

    public static List<String> chunk(String text) {
        return ClauseChunker.chunk(text);
    }
}
