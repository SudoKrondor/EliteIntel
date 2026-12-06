package elite.intel.ai.mouth;

import elite.intel.i18n.Language;

import java.time.Clock;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Collections;
import java.util.Deque;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * What the commander's pronunciation list did to the local voice since the app started, for the support bundle: how
 * many lines each language's list was run over, how many of them it changed, and the last {@value #KEPT} it changed.
 * <p>
 * WHY: by design a respelling reaches the voice and nothing else, not the AI log, the HUD or the app log. So an entry
 * that catches more than the commander meant ("Col" in every sector name), or one that never fires because the voice
 * speaks another language than the entry's, leaves no trace anywhere else in a bundle.
 * <p>
 * In memory only, gone at restart, like the microphone's levels: it answers for the session being reported. The voice
 * records into the one {@link #getInstance instance} each line it hands the list, and nothing else does, so the counts
 * are the lines Supertonic spoke.
 */
public final class PronunciationTrail {

    private static final PronunciationTrail INSTANCE = new PronunciationTrail(Clock.systemUTC());

    static final int KEPT = 20;

    /**
     * A changed line longer than this is cut. The words changed are listed whole beside it, and they are the point.
     */
    static final int MAX_LINE_LENGTH = 200;

    /**
     * One line the list changed: when, in which language, the words it matched, and the line the voice was given.
     */
    public record Line(Instant at, Language language, List<PronunciationList.Change> changes, String respelled) {

        public Line {
            changes = List.copyOf(changes);
        }
    }

    /**
     * @param spoken      lines the list was run over, by language
     * @param changed     of those, the lines it changed
     * @param newestFirst the last {@value #KEPT} lines it changed
     */
    public record Snapshot(Map<Language, Integer> spoken, Map<Language, Integer> changed, List<Line> newestFirst) {
    }

    private final Clock clock;
    private final Map<Language, Integer> spoken = new EnumMap<>(Language.class);
    private final Map<Language, Integer> changed = new EnumMap<>(Language.class);
    private final Deque<Line> recent = new ArrayDeque<>();

    PronunciationTrail(Clock clock) {
        this.clock = clock;
    }

    public static PronunciationTrail getInstance() {
        return INSTANCE;
    }

    public synchronized void record(Language language, PronunciationList.Respelling respelling) {
        spoken.merge(language, 1, Integer::sum);
        if (!respelling.changed()) return;
        changed.merge(language, 1, Integer::sum);
        recent.addFirst(new Line(clock.instant(), language, respelling.changes(), cut(respelling.text())));
        if (recent.size() > KEPT) recent.removeLast();
    }

    public synchronized Snapshot snapshot() {
        return new Snapshot(Collections.unmodifiableMap(new EnumMap<>(spoken)),
                Collections.unmodifiableMap(new EnumMap<>(changed)), List.copyOf(recent));
    }

    private static String cut(String line) {
        return line.length() <= MAX_LINE_LENGTH ? line : line.substring(0, MAX_LINE_LENGTH) + "…";
    }
}
