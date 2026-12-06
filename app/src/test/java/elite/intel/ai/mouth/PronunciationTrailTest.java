package elite.intel.ai.mouth;

import elite.intel.i18n.Language;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PronunciationTrailTest {

    private static final Instant NOW = Instant.parse("2026-12-05T21:33:12Z");
    private static final PronunciationList GRAY = new PronunciationList(
            List.of(Pronunciation.of(Language.EN, "Gray", "Grey")));

    private final PronunciationTrail trail = new PronunciationTrail(Clock.fixed(NOW, ZoneOffset.UTC));

    @Test
    void countsEveryLineAndKeepsOnlyTheChangedOnes() {
        trail.record(Language.EN, GRAY.respelling("Landing at Gray."));
        trail.record(Language.EN, GRAY.respelling("Landing at Lave."));
        trail.record(Language.RU, PronunciationList.EMPTY.respelling("Посадка."));

        PronunciationTrail.Snapshot snapshot = trail.snapshot();

        assertEquals(Map.of(Language.EN, 2, Language.RU, 1), snapshot.spoken());
        assertEquals(Map.of(Language.EN, 1), snapshot.changed());
        assertEquals(List.of(new PronunciationTrail.Line(NOW, Language.EN,
                        List.of(new PronunciationList.Change("Gray", "Grey")), "Landing at Grey.")),
                snapshot.newestFirst());
    }

    @Test
    void keepsTheNewestLinesItChanged() {
        for (int line = 1; line <= PronunciationTrail.KEPT + 5; line++) {
            trail.record(Language.EN, GRAY.respelling("Gray " + line));
        }

        List<PronunciationTrail.Line> kept = trail.snapshot().newestFirst();

        assertEquals(PronunciationTrail.KEPT, kept.size());
        assertEquals("Grey " + (PronunciationTrail.KEPT + 5), kept.getFirst().respelled());
        assertEquals("Grey 6", kept.getLast().respelled());
        assertEquals(PronunciationTrail.KEPT + 5, trail.snapshot().changed().get(Language.EN));
    }

    @Test
    void aLongLineIsCutButItsChangesAreKeptWhole() {
        String longLine = "Gray " + "x".repeat(PronunciationTrail.MAX_LINE_LENGTH * 2);

        trail.record(Language.EN, GRAY.respelling(longLine));

        PronunciationTrail.Line line = trail.snapshot().newestFirst().getFirst();
        assertEquals(PronunciationTrail.MAX_LINE_LENGTH + 1, line.respelled().length());
        assertTrue(line.respelled().endsWith("…"));
        assertEquals(List.of(new PronunciationList.Change("Gray", "Grey")), line.changes());
    }
}
