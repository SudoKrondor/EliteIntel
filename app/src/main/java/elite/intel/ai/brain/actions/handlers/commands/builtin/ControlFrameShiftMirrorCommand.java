package elite.intel.ai.brain.actions.handlers.commands.builtin;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import elite.intel.ai.brain.actions.ActionParameterSpec;
import elite.intel.ai.brain.actions.handlers.commands.IntelCommand;
import elite.intel.ai.brain.actions.handlers.commands.RegisterCommand;
import elite.intel.integration.FrameShiftLink;
import elite.intel.integration.FrameShiftLink.MirrorAction;
import elite.intel.integration.FrameShiftLink.MirrorReason;
import elite.intel.integration.FrameShiftLink.MirrorResult;
import elite.intel.session.Status;
import elite.intel.util.StringUtls;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

/**
 * "Show the mirror", "hide the mirror", "is the mirror on" - FrameShift Command's window as a panel in the VR cockpit.
 * FrameShift does it itself: no key is pressed. Its Tactical HUD is {@link ShowFrameShiftHudCommand}'s and
 * {@link HideFrameShiftHudCommand}'s and is not touched.
 * <p>
 * WHY one command with an action and not one per verb: several tools with nearly the same words would compete for
 * every phrase. The aliases name the action, so they still run without the model.
 * <p>
 * Offered only while FrameShift declares the mirror, which it does while the commander has it enabled, and only for a
 * sentence that says "mirror" ({@code ai_action_cues}), so no other phrase can land here.
 */
@RegisterCommand
public final class ControlFrameShiftMirrorCommand implements IntelCommand {

    public static final String ID = "control_frameshift_mirror";
    static final String PARAM_ACTION = "action";

    private final FrameShiftLink link;

    public ControlFrameShiftMirrorCommand() {
        this(FrameShiftLink.getInstance());
    }

    ControlFrameShiftMirrorCommand(FrameShiftLink link) {
        this.link = link;
    }

    @Override
    public String id() {
        return ID;
    }

    @Override
    public String llmDescription() {
        return "Show, hide or toggle the VR cockpit mirror of the FrameShift Command companion app, or say whether "
                + "the mirror is on.";
    }

    @Override
    public boolean isVisibleForLLM(Status status) {
        return link.offersMirror();
    }

    @Override
    public List<ActionParameterSpec> parameters() {
        return List.of(new ActionParameterSpec(
                PARAM_ACTION, "string", true,
                "What to do with the mirror. 'status' only says whether it is on.", List.of(),
                "Match what the commander asks for, in any language, to one of the allowed values.",
                Arrays.stream(MirrorAction.values()).map(MirrorAction::wire).toList()));
    }

    @Override
    public String execute(JsonObject params, String responseText) {
        return action(params)
                .map(action -> spoken(action, link.controlMirror(action)))
                .orElseGet(() -> line("unknownAction"));
    }

    private static Optional<MirrorAction> action(JsonObject params) {
        JsonElement value = params == null ? null : params.get(PARAM_ACTION);
        return value != null && value.isJsonPrimitive() ? MirrorAction.fromWire(value.getAsString()) : Optional.empty();
    }

    /** What the commander hears: how the mirror stands now, never the request. */
    static String spoken(MirrorAction action, MirrorResult result) {
        return switch (result) {
            // WHY: asked to hide it, the commander does not care what else would have kept it off screen.
            case MirrorResult.State state when action == MirrorAction.HIDE && Boolean.FALSE.equals(state.requested()) ->
                    line("hidden");
            case MirrorResult.State state -> state(state.reason());
            case MirrorResult.Refused refused when "not_ready".equals(refused.code()) -> hudNotReady();
            case MirrorResult.Refused ignored -> line("failed");
            case MirrorResult.Offline ignored -> StringUtls.localizedResponse("handler.frameshift.offline");
            case MirrorResult.TimedOut ignored -> StringUtls.localizedResponse("handler.frameshift.timedOut");
        };
    }

    private static String state(MirrorReason reason) {
        return switch (reason) {
            case VISIBLE -> line("visible");
            case HIDDEN -> line("hidden");
            case STARTING -> line("starting");
            case SUPPRESSED -> line("suppressed");
            case CALIBRATION_REQUIRED -> line("calibrationRequired");
            case EMERGENCY_HIDDEN -> line("emergencyHidden");
            case HUD_OFF -> line("hudOff");
            case VR_OFF -> line("vrOff");
            case HEADSET_UNAVAILABLE -> line("headsetUnavailable");
            case NOT_IN_COCKPIT -> line("notInCockpit");
            case WINDOW_UNAVAILABLE -> line("windowUnavailable");
            case SHORTCUT_BUSY -> line("shortcutBusy");
            case UNAVAILABLE -> hudNotReady();
            case FAILED -> line("failed");
        };
    }

    private static String hudNotReady() {
        return StringUtls.localizedResponse("handler.frameshift.hud.notReady");
    }

    private static String line(String key) {
        return StringUtls.localizedResponse("handler.frameshift.mirror." + key);
    }
}
