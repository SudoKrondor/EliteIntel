package elite.intel.ai.brain.vega.tools;

import com.google.gson.JsonObject;
import elite.intel.ai.brain.actions.ActionParameterSpec;
import elite.intel.ai.brain.vega.VegaRuntime;
import elite.intel.ai.brain.vega.model.ThoughtSource;
import elite.intel.ai.brain.vega.model.Urgency;
import elite.intel.ai.brain.vega.model.speech.SpeechRequest;
import elite.intel.ai.brain.vega.speech.SpeechGateway;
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
     * (see {@link SpokenTextSymbols}). Every reader of {@link #PARAM_TEXT} goes through here so the line
     * that is spoken and the line that is remembered are the same one - which is why the strip belongs
     * here and not in the mouth: an em dash the commander hears as a minus sign should not survive into
     * the chat panel or the dialogue history either.
     */
    public static String textOf(JsonObject arguments) {
        return spokenForm(JsonUtils.getAsStringOrEmpty(arguments, PARAM_TEXT));
    }

    /** The same clean-up for words a model returned as plain text, with no {@code speak} call; blank for null. */
    public static String spokenForm(String modelText) {
        return SpokenTextSymbols.strip(SpokenTextEnvelope.unwrap(modelText));
    }

    @Override
    public String id() {
        return ID;
    }

    @Override
    public String llmDescription() {
        return "Speak a message to the commander.";
    }

    @Override
    public List<ActionParameterSpec> parameters() {
        return List.of(
                new ActionParameterSpec(PARAM_TEXT, "string", true,
                        "The exact words to speak to the commander.",
                        List.of(), null)
        );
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
