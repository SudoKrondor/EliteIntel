package elite.intel.ai.brain.vega;

import elite.intel.crew.CrewStation;

import java.util.List;
import java.util.function.Consumer;

/**
 * The single door a gameplay subscriber uses to give VEGA something to voice. It replaces the old
 * per-kind bridges ({@code CompanionSensorDataBridge}, {@code CompanionAnnouncementBridge}) and their intake
 * events: a subscriber that reacts to a game event calls one of these directly instead of publishing an event
 * for a bridge to forward. Reached statically via {@link VegaRuntime#narrator()}.
 * <p>
 * Four branches, one per stage of a subscriber's reaction (see docs/VEGA_ARCHITECTURE.md, "Something happened in the game"):
 * <ul>
 *   <li>{@link #filler} - a throwaway line at the <em>start</em> of processing (an ack while work runs); voiced
 *       and immediately forgotten (never enters memory, no LLM);</li>
 *   <li>{@link #narrate} - event data plus phrasing instructions; the data exists only for that LLM round, while
 *       the successful narration is voiced and then forgotten (a gameplay narration is never replayed
 *       into the commander prompt, so nothing stores it);</li>
 *   <li>{@link #announce} - a finished phrase voiced verbatim, and likewise not stored;</li>
 *   <li>{@link #rephrase} - a finished phrase said in other words, and as written when that fails. Reached through
 *       {@link elite.intel.announcements.Announcer}, which asks whether the commander wants it.</li>
 * </ul>
 * When VEGA subsystem is not running, {@link VegaRuntime#narrator()} returns {@link #NO_OP}, so a
 * subscriber can call unconditionally without guarding on VEGA.
 */
public interface VegaNarrator {

    /**
     * This narrator, speaking for {@code station}: its lines are phrased in that crew station's personality and
     * voiced in its voice when the ship's crew is on, and are VEGA's when it is off. {@link VegaRuntime#narrator()}
     * already speaks for the station of the handler calling it; a gameplay subscriber names its own with
     * {@link VegaRuntime#narrator(CrewStation)}.
     * <p>
     * The default ignores the station, for {@link #NO_OP} and for test doubles that do not care who speaks.
     */
    default VegaNarrator as(CrewStation station) {
        return this;
    }

    /**
     * Voices a start-of-processing throwaway line; never remembered, no LLM. {@code urgent} preempts current speech.
     */
    void filler(String text, boolean urgent);

    /**
     * Voices event data phrased by one LLM round. Nothing is stored: the data lives only in that request,
     * and the spoken line is not replayed into the commander prompt.
     *
     * @param data         event data used only in the current LLM request
     * @param instructions how to phrase it this turn
     */
    void narrate(String data, String instructions);

    /**
     * As {@link #narrate}, for a line VEGA transmits to someone other than the commander - a retort to a pirate
     * scanning the hold. The narration rules then speak to {@code addressee} and never address the commander.
     * <p>
     * The default narrates to the commander, for test doubles that do not care who is spoken to.
     *
     * @param addressee who the line is spoken to, as they should be named in it
     */
    default void narrateTo(String addressee, String data, String instructions) {
        narrate(data, instructions);
    }

    /**
     * Voices a finished phrase verbatim. Nothing is stored.
     *
     * @param phrase the finished line to voice
     * @param urgent whether the line preempts current speech
     */
    void announce(String phrase, boolean urgent);

    /**
     * Has one LLM round say a finished phrase in other words, in the speaker's personality and the commander's
     * language, and hands the result to {@code voice} exactly once. That is {@code phrase} itself when the model does
     * not answer, answers too late, or changes a figure or a name. Nothing is stored.
     * <p>
     * The default hands the phrase over as written, for {@link #NO_OP} and for test doubles that have no model.
     *
     * @param names    the names in {@code phrase} that must be said exactly as written
     * @param critical whether the phrase is still voiced, as written, when the commander talks over the rewording; one
     *                 that is not is dropped, as an interrupted narration is
     * @param voice    speaks the final wording, on whatever thread it is ready
     */
    default void rephrase(String phrase, List<String> names, boolean critical, Consumer<String> voice) {
        voice.accept(phrase);
    }

    /**
     * No-op narrator returned when VEGA subsystem is not running, so callers never need a mode guard.
     */
    VegaNarrator NO_OP = new VegaNarrator() {
        @Override
        public void filler(String text, boolean urgent) {
        }

        @Override
        public void narrate(String data, String instructions) {
        }

        @Override
        public void announce(String phrase, boolean urgent) {
        }
    };
}
