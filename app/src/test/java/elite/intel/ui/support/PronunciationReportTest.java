package elite.intel.ui.support;

import elite.intel.ai.mouth.Pronunciation;
import elite.intel.ai.mouth.PronunciationList;
import elite.intel.ai.mouth.PronunciationTrail;
import elite.intel.ai.mouth.TtsProvider;
import elite.intel.i18n.Language;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PronunciationReportTest {

    private static final ZoneId BERLIN = ZoneId.of("Europe/Berlin");
    private static final PronunciationTrail.Snapshot NOTHING_SPOKEN =
            new PronunciationTrail.Snapshot(Map.of(), Map.of(), List.of());

    @Test
    void listsEveryEntryAndWhatItChanged() {
        Map<Language, List<Pronunciation>> lists = Map.of(Language.EN, List.of(
                Pronunciation.of(Language.EN, "Achenar", "ack en ar"),
                Pronunciation.of(Language.EN, "Gray", "Grey")));
        PronunciationTrail.Snapshot trail = new PronunciationTrail.Snapshot(
                Map.of(Language.EN, 143), Map.of(Language.EN, 12),
                List.of(new PronunciationTrail.Line(Instant.parse("2026-12-05T20:33:12Z"), Language.EN,
                        List.of(new PronunciationList.Change("Achenar", "Ack en ar"),
                                new PronunciationList.Change("GRAY", "Grey")),
                        "Ack en ar is Grey.")));

        assertEquals("""
                Pronunciation list (Services > Speech > Pronunciation...)
                Applied by Supertonic only: to every radio voice, and to VEGA while Supertonic voices her.
                VEGA's voice: SUPERTONIC, so the list is applied to her.

                Entries: 2
                  EN, 2:
                    "Achenar" -> "ack en ar"
                    "Gray" -> "Grey"

                Lines Supertonic spoke since the app started, and how many the list changed:
                  EN  143 spoken, 12 changed

                The last lines it changed, newest first:
                  2026-12-05 21:33:12  EN  "Achenar" -> "Ack en ar", "GRAY" -> "Grey"
                      Ack en ar is Grey.
                """, PronunciationReport.describe(lists, trail, TtsProvider.SUPERTONIC, BERLIN));
    }

    /**
     * "VEGA still says it wrong" with VEGA on Google is answered here: her voice never sees the list.
     */
    @Test
    void saysWhenVegasVoiceDoesNotUseTheList() {
        String report = PronunciationReport.describe(Map.of(), NOTHING_SPOKEN, TtsProvider.GOOGLE, BERLIN);

        assertTrue(report.contains("VEGA's voice: GOOGLE, so the list is not applied to her."), report);
    }

    /**
     * An entry in one language and a voice in another is the other way a correction never fires.
     */
    @Test
    void aLanguageTheVoiceSpokeIsCountedEvenWhenNothingChanged() {
        PronunciationTrail.Snapshot trail = new PronunciationTrail.Snapshot(Map.of(Language.RU, 20), Map.of(), List.of());

        String report = PronunciationReport.describe(Map.of(), trail, TtsProvider.SUPERTONIC, BERLIN);

        assertTrue(report.contains("Entries: none\n"), report);
        assertTrue(report.contains("  RU  20 spoken, 0 changed\n"), report);
        assertTrue(report.contains("newest first:\n  none\n"), report);
    }

    @Test
    void saysWhenNoLineWasSpoken() {
        String report = PronunciationReport.describe(Map.of(), NOTHING_SPOKEN, TtsProvider.SUPERTONIC, BERLIN);

        assertTrue(report.contains("how many the list changed:\n  none\n"), report);
    }
}
