package elite.intel.announcements;

import elite.intel.ai.brain.vega.VegaNarrator;
import elite.intel.ai.brain.vega.VegaRuntime;
import elite.intel.ai.brain.vega.prompt.WordingCue;
import elite.intel.ai.mouth.EventNarrator;
import elite.intel.crew.CrewStation;
import elite.intel.db.managers.AnnouncementManager;

import java.util.Arrays;
import java.util.List;

/**
 * The one door for an announcement whose words are fixed: a finished, localized line the app speaks unasked. It is
 * spoken as written, or, while the commander has "vary the wording" on (Commander, Announcements), reworded
 * by the LLM in the speaker's personality first.
 * <p>
 * A rewording never costs the commander the announcement: when the model is not there, takes too long, or changes a
 * figure or a name, the line is spoken as written (see {@link VegaNarrator#rephrase}).
 * <p>
 * {@code names} are the proper names in the line - a system, a station, a ship, a faction, a person - that a rewording
 * must keep letter for letter. Goods and materials are not among them: those are translated.
 * <p>
 * Whether the line may be spoken at all is the caller's question, asked of {@link AnnouncementManager#allows} first.
 * <p>
 * Not for a line that must be instant or word for word, which goes to {@link EventNarrator} or {@link VegaNarrator}
 * directly and never varies: fuel, oxygen and health warnings, refuel warnings, the commander's reminders, the neutron
 * boost countdown, the running guidance to a landing site, and the answer to anything the commander asked for.
 */
public final class Announcer {

    private Announcer() {
    }

    /**
     * Announces {@code line} in the interruptible voice, as {@link EventNarrator#say(CrewStation, String)} does.
     */
    public static void say(CrewStation station, String line, String... names) {
        if (!wordingVaries()) {
            EventNarrator.say(station, line);
            return;
        }
        VegaRuntime.narrator(station).rephrase(line, given(names), false, wording -> EventNarrator.say(station, wording));
    }

    /**
     * Announces {@code line} in the non-interruptible voice, as {@link EventNarrator#critical(CrewStation, String)}
     * does.
     */
    public static void critical(CrewStation station, String line, String... names) {
        if (!wordingVaries()) {
            EventNarrator.critical(station, line);
            return;
        }
        VegaRuntime.narrator(station).rephrase(line, given(names), true, wording -> EventNarrator.critical(station, wording));
    }

    /**
     * Announces {@code line} in turn with VEGA's narrations, as {@link VegaNarrator#announce} does: silent while VEGA
     * is not running.
     *
     * @param urgent whether the line cuts off what is being said
     */
    public static void announce(CrewStation station, String line, boolean urgent, String... names) {
        VegaNarrator narrator = VegaRuntime.narrator(station);
        if (!wordingVaries()) {
            narrator.announce(line, urgent);
            return;
        }
        // WHY filler: the wait for a turn is already over, and announce would queue the line a second time.
        narrator.rephrase(line, given(names), false, wording -> narrator.filler(wording, urgent));
    }

    /**
     * How a narration that has a set format is to be worded, to append to its instructions: {@code setFormat}, or a
     * fresh cue in its place while the wording varies. WHY: told to follow an exact format, the model says the same
     * sentence on every jump, which is what the option is there to end.
     */
    public static String wordingOf(String setFormat) {
        return wordingVaries() ? WordingCue.next() : setFormat;
    }

    /** The names there are: the journal leaves some out. */
    private static List<String> given(String... names) {
        return Arrays.stream(names).filter(name -> name != null && !name.isBlank()).toList();
    }

    private static boolean wordingVaries() {
        return AnnouncementManager.getInstance().isWordingVaried();
    }
}
