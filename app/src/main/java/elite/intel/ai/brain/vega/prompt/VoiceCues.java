package elite.intel.ai.brain.vega.prompt;

import elite.intel.ai.ApiFactory;
import elite.intel.ai.brain.ShipPersonality;
import elite.intel.ai.mouth.TtsProvider;
import elite.intel.crew.Crew;
import elite.intel.crew.CrewStation;

import java.util.concurrent.ThreadLocalRandom;

/**
 * Whether VEGA may laugh in this reply, and the prompt line that lets her.
 * <p>
 * A laugh answers what somebody else said or did, never the speaker's own line: a joke is funnier delivered dry. So it
 * always opens the reply, and it is offered in two places only - a conversational reply to a commander who is joking
 * ({@link #conversationRule}), and an event line made to mock ({@link #withLaughOnCoinFlip}). Every other narration
 * and reworded announcement is dry. {@code SpeechEmotes.openingOnly} drops a laugh the model puts anywhere else.
 * <p>
 * Offered only when both halves hold: the speaker's personality wants it, and the main voice is Supertonic, the one
 * engine that voices the tags. Anywhere else the line would cost prompt for tags that get stripped before they are
 * heard. The model is asked for one bare tag; {@code SpeechEmotes} writes the repeat count the engine needs and
 * drops any extra, so the rule says nothing about counting.
 */
public final class VoiceCues {

    /**
     * Separate from the personality clauses' own "no heh, haha" lines, which stay: those stop the engine reading a
     * laugh out as the word "ha". The tag is the laugh the engine can actually make.
     */
    static final String RULE = """
            Voice cue: when the commander tells a joke, makes fun of themselves or is sarcastic, open the reply with \
            one <laugh>, untranslated. Never for bad news, a plain remark, an order or a question. Deliver your own \
            jokes dry.""";

    /**
     * Points back at {@link #RULE} from the prompt branch that answers small talk. The second half is for the wildest
     * personality, which laughed at every other plain remark without it.
     */
    static final String CHAT_CUE =
            " Start with <laugh> if their own line is a joke or sarcasm; a plain remark or question gets none.";

    private VoiceCues() {
    }

    /**
     * Whether a reply phrased in {@code personality} may carry an emote at all.
     */
    public static boolean available(ShipPersonality personality) {
        return personality.allowsEmotes()
                && ApiFactory.getInstance().getActiveTtsProvider() == TtsProvider.SUPERTONIC;
    }

    /**
     * The line that follows the personality in the prompt that answers the commander, or nothing when a reply phrased
     * in {@code personality} may not carry an emote.
     */
    static String conversationRule(ShipPersonality personality) {
        return available(personality) ? "\n" + RULE : "";
    }

    /**
     * The reminder for the prompt's chat branch, or nothing on the same terms.
     * <p>
     * WHY both: the branch is what the model follows for small talk, and with no word of the laugh there it laughed at
     * half as many jokes. The whole rule moved into the branch was worse still, 2 of 48 (gemma-4-e4b, 2026-12-30).
     */
    static String chatCue(ShipPersonality personality) {
        return available(personality) ? CHAT_CUE : "";
    }

    /**
     * Event instructions for a line made to mock - a gloat over a kill, a retort to a pirate: half the time a laugh at
     * the target is invited, half the time the line is delivered dry. Unchanged when emotes are not available to
     * {@code station}, the crew station the line will be spoken by.
     */
    public static String withLaughOnCoinFlip(CrewStation station, String instructions) {
        return available(Crew.speaker(station).personality())
                ? coinFlipped(instructions, ThreadLocalRandom.current().nextBoolean())
                : instructions;
    }

    static String coinFlipped(String instructions, boolean laugh) {
        return laugh ? instructions + " You may open it with one <laugh>, untranslated." : instructions;
    }
}
