package elite.intel.ai.brain.vega.tools;

import com.google.gson.JsonObject;
import elite.intel.ai.brain.actions.ActionParameterSpec;
import elite.intel.ai.brain.vega.VegaRuntime;
import elite.intel.ai.brain.vega.model.ThoughtSource;
import elite.intel.ai.brain.vega.model.Urgency;
import elite.intel.ai.brain.vega.model.speech.SpeechRequest;
import elite.intel.ai.brain.vega.speech.SpeechGateway;
import elite.intel.ai.mouth.SpeechEmotes;
import elite.intel.crew.SpeakingStation;
import elite.intel.util.json.JsonUtils;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/** System function that sends a phrase to the commander through the speech gateway. */
@RegisterSystemFunction
public final class SpeakFunction implements SystemFunction {

    public static final String ID = "speak";

    /**
     * Argument carrying the text to vocalize; read by the {@code Thought} to record VEGA's words.
     */
    public static final String PARAM_TEXT = "text";
    private static final String STATUS_SPOKEN = "spoken";

    /**
     * The words a {@code speak} invocation carries, with any response envelope the model wrapped them in
     * removed (see {@link SpokenTextEnvelope}) and the characters a speech engine reads aloud stripped
     * (see {@link SpokenTextSymbols}), and any laugh that does not open the line dropped
     * (see {@link SpeechEmotes#openingOnly}). Every reader of {@link #PARAM_TEXT} goes through here so the line
     * that is spoken and the line that is remembered are the same one - which is why the strip belongs
     * here and not in the mouth: an em dash the commander hears as a minus sign should not survive into
     * the chat panel or the dialogue history either.
     */
    public static String textOf(JsonObject arguments) {
        return spokenForm(JsonUtils.getAsStringOrEmpty(arguments, PARAM_TEXT));
    }

    /** The same clean-up for words a model returned as plain text, with no {@code speak} call; blank for null. */
    public static String spokenForm(String modelText) {
        return SpeechEmotes.openingOnly(SpokenTextSymbols.strip(SpokenTextEnvelope.unwrap(modelText)));
    }

    @Override
    public String id() {
        return ID;
    }

    @Override
    public String llmDescription() {
        return "Speak a message to the commander.";
    }

    /**
     * WHY example phrases: every command brings its own, so a remark that named a ship part ("chaff never seems to
     * fool them") matched the command and ran it. The same rule written into the prompt changed nothing
     * (measured with {@code ChatOrCommandLiveTest}, 2026-12-30).
     */
    @Override
    public String llmDescription(ThoughtSource source) {
        if (source != ThoughtSource.COMMANDER) return llmDescription();
        return "Talk to the commander: answer them, or join in when they only comment, complain or remember. "
                + "Example phrases: that was a close call, I hate this scanner, my old fighter was terrible, "
                + "limpets are so expensive, mining is boring, I love the sound of the drills, that carrier looks old.";
    }

    @Override
    public List<ActionParameterSpec> parameters() {
        return textDescribedAs("The exact words to speak to the commander.");
    }

    /**
     * WHY a worked example: told of a hard seat she answered "I have adjusted the lumbar support", with no function
     * run. Rules against claiming an action changed little, an example of the reply wanted beside the one not wanted
     * did (measured with {@code ChatOrCommandLiveTest}, 2026-12-30). The prompt's chat branch carries the same pair.
     */
    @Override
    public List<ActionParameterSpec> parameters(ThoughtSource source) {
        if (source != ThoughtSource.COMMANDER) return parameters();
        return textDescribedAs("The exact words to speak to the commander. To a comment like \"that asteroid nearly got "
                + "us\", say \"Far too close for my taste\", not \"I will adjust our course\" or \"I can scan for "
                + "others\".");
    }

    private static List<ActionParameterSpec> textDescribedAs(String description) {
        return List.of(new ActionParameterSpec(PARAM_TEXT, "string", true, description, List.of(), null));
    }

    @Override
    public Set<ThoughtSource> sources() {
        return EnumSet.of(ThoughtSource.COMMANDER, ThoughtSource.EVENT);
    }

    /**
     * Vocalizes the {@code text} through VEGA {@link SpeechGateway}, spoken by the station this thread speaks for:
     * VEGA in the commander's conversation, the narrating station in an event.
     * Fire-and-return: it does not block on playback (TTS runs async).
     */
    @Override
    public JsonObject handle(String action, JsonObject params, String text) {
        String toSpeak = textOf(params);
        VegaRuntime.speech().submit(new SpeechRequest(UUID.randomUUID().toString(), toSpeak, Urgency.NORMAL,
                SpeakingStation.current()));
        JsonObject result = new JsonObject();
        result.addProperty(SystemFunctionResultFields.STATUS, STATUS_SPOKEN);
        return result;
    }
}
