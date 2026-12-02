package elite.intel.ai.brain.actions.handlers.commands.builtin;

import com.google.gson.JsonObject;
import elite.intel.ai.brain.actions.ActionParameterSpec;
import elite.intel.ai.brain.actions.handlers.commands.IntelCommand;
import elite.intel.ai.brain.actions.handlers.commands.RegisterCommand;
import elite.intel.session.PlayerSession;
import elite.intel.session.Status;
import elite.intel.util.StringUtls;

import java.util.List;

/**
 * Stage-4b self-describing command for "toggle radio transmission".
 */
@RegisterCommand
public final class ToggleRadioCommand implements IntelCommand {
    public static final String ID = "toggle_radio";

    @Override
    public String llmDescription() {
        // WHY the "only radio" sentence: asked to "turn off the radio" the model used to answer that it
        // had no such function and to use the comms panel - it read "radio" as the ship's comms rather
        // than as this setting, and would only route once the commander named "radio chatter" exactly.
        // Nothing else in the game or the app is called a radio, so an unqualified radio order is this one.
        return "Turn the radio on or off ('state') - the ambient comms chatter VEGA plays between systems. "
                + "This is the only radio there is, so an unqualified 'turn the radio on/off' means this command.";
    }


    private static final String PARAM_STATE = "state";

    private static final List<ActionParameterSpec> PARAMETERS = buildParameters();

    private static List<ActionParameterSpec> buildParameters() {
        ActionParameterSpec state = new ActionParameterSpec(
                PARAM_STATE, "boolean", true,
                "Whether to turn it on (true) or off (false).",
                List.of("true", "false"),
                "on/enable/activate → true; off/disable/deactivate → false.");
        state.validate();
        return List.of(state);
    }

    @Override
    public String id() {
        return ID;
    }

    /** Touches only the app, so it is still offered with the game closed or at its main menu. */
    @Override
    public boolean needsGameLoaded() {
        return false;
    }

    /** App-side radio-playback setting (no game input); executable in any location. */
    @Override
    public boolean isVisibleForLLM(Status status) {
        return true;
    }

    @Override
    public List<ActionParameterSpec> parameters() {
        return PARAMETERS;
    }

    @Override
    public String execute(JsonObject params, String responseText) {
        boolean isOn = params.get(PARAM_STATE).getAsBoolean();
        PlayerSession playerSession = PlayerSession.getInstance();
        playerSession.setRadioTransmissionOn(isOn);
        String state = StringUtls.localizedResponse(isOn ? "handler.state.on" : "handler.state.off");
        return StringUtls.localizedResponse("handler.announcements.radio", state);
    }
}
