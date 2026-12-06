package elite.intel.ui.support;

import elite.intel.ai.mouth.Pronunciation;
import elite.intel.ai.mouth.PronunciationList;
import elite.intel.ai.mouth.PronunciationTrail;
import elite.intel.ai.mouth.TtsProvider;
import elite.intel.db.managers.PronunciationManager;
import elite.intel.i18n.Language;
import elite.intel.session.SystemSession;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * The commander's pronunciation list, and what it did since the app started (see {@link PronunciationTrail}), carried
 * in the support bundle as {@value #REPORT_ENTRY}.
 * <p>
 * WHY: a report of a word said wrong, or of a sentence that went strange, may be the commander's own entry at work,
 * and nothing else in a bundle can show it. The list lives in the database, which the bundle does not carry, and a
 * respelling reaches the voice alone.
 * <p>
 * Times are local, like the application log's, so a line can be found in it.
 */
public final class PronunciationReport {

    public static final String REPORT_ENTRY = "pronunciation.txt";

    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private PronunciationReport() {
    }

    /**
     * Reads the list from the database, so the bundle worker calls it, not the EDT.
     */
    public static String render() {
        PronunciationManager pronunciations = PronunciationManager.getInstance();
        Map<Language, List<Pronunciation>> lists = new EnumMap<>(Language.class);
        for (Language language : Language.values()) {
            List<Pronunciation> entries = pronunciations.entries(language);
            if (!entries.isEmpty()) lists.put(language, entries);
        }
        return describe(lists, PronunciationTrail.getInstance().snapshot(),
                SystemSession.getInstance().getTtsProvider(), ZoneId.systemDefault());
    }

    /**
     * @param lists     each language's entries; a language with none is absent
     * @param vegaVoice the engine voicing VEGA: the list is applied to her only when it is Supertonic
     * @param zone      the zone the trail's times are written in
     */
    static String describe(Map<Language, List<Pronunciation>> lists, PronunciationTrail.Snapshot trail,
                           TtsProvider vegaVoice, ZoneId zone) {
        StringBuilder text = new StringBuilder("Pronunciation list (Services > Speech > Pronunciation...)\n")
                .append("Applied by Supertonic only: to every radio voice, and to VEGA while Supertonic voices her.\n")
                .append("VEGA's voice: ").append(vegaVoice.name())
                .append(vegaVoice == TtsProvider.SUPERTONIC ? ", so the list is applied to her.\n"
                        : ", so the list is not applied to her.\n");
        appendEntries(text, lists);
        appendCounts(text, trail);
        appendRecent(text, trail, zone);
        return text.toString();
    }

    private static void appendEntries(StringBuilder text, Map<Language, List<Pronunciation>> lists) {
        int total = lists.values().stream().mapToInt(List::size).sum();
        text.append("\nEntries: ").append(total == 0 ? "none" : total).append('\n');
        lists.forEach((language, entries) -> {
            text.append("  ").append(language.name()).append(", ").append(entries.size()).append(":\n");
            entries.forEach(entry -> text.append("    ")
                    .append(quoted(entry.written())).append(" -> ").append(quoted(entry.spoken())).append('\n'));
        });
    }

    private static void appendCounts(StringBuilder text, PronunciationTrail.Snapshot trail) {
        text.append("\nLines Supertonic spoke since the app started, and how many the list changed:\n");
        if (trail.spoken().isEmpty()) {
            text.append("  none\n");
            return;
        }
        trail.spoken().forEach((language, spoken) -> text.append("  ").append(language.name()).append("  ")
                .append(spoken).append(" spoken, ").append(trail.changed().getOrDefault(language, 0))
                .append(" changed\n"));
    }

    private static void appendRecent(StringBuilder text, PronunciationTrail.Snapshot trail, ZoneId zone) {
        text.append("\nThe last lines it changed, newest first:\n");
        if (trail.newestFirst().isEmpty()) {
            text.append("  none\n");
            return;
        }
        for (PronunciationTrail.Line line : trail.newestFirst()) {
            text.append("  ").append(TIME.format(line.at().atZone(zone))).append("  ")
                    .append(line.language().name()).append("  ").append(changes(line.changes())).append('\n')
                    .append("      ").append(line.respelled()).append('\n');
        }
    }

    private static String changes(List<PronunciationList.Change> changes) {
        return changes.stream()
                .map(change -> quoted(change.found()) + " -> " + quoted(change.spoken()))
                .collect(Collectors.joining(", "));
    }

    private static String quoted(String text) {
        return '"' + text + '"';
    }
}
