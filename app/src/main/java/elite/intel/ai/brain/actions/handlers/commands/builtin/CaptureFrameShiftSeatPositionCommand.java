package elite.intel.ai.brain.actions.handlers.commands.builtin;

import com.google.gson.JsonObject;
import elite.intel.ai.brain.actions.handlers.commands.IntelCommand;
import elite.intel.ai.brain.actions.handlers.commands.RegisterCommand;
import elite.intel.integration.FrameShiftLink;
import elite.intel.integration.FrameShiftLink.SeatReason;
import elite.intel.integration.FrameShiftLink.SeatResult;
import elite.intel.session.Status;
import elite.intel.util.StringUtls;

/**
 * "Capture my seat position" - where the commander's head is when they look straight ahead, from which FrameShift
 * Command places its cockpit mirror and Tactical HUD cards in VR. FrameShift forgets it with every new flight, and its
 * own button for it cannot be pressed from inside a headset.
 * <p>
 * Not the game's head look: "center view" and "reset" are {@link ResetHeadLookAheadCommand}'s, which presses a key.
 * <p>
 * Offered only while FrameShift declares it, which it does while its HUD is set to show in a headset, and only for a
 * sentence that names the seat, calibrating or FrameShift ({@code ai_action_cues}).
 */
@RegisterCommand
public final class CaptureFrameShiftSeatPositionCommand implements IntelCommand {

    public static final String ID = "capture_frameshift_seat_position";

    private final FrameShiftLink link;

    public CaptureFrameShiftSeatPositionCommand() {
        this(FrameShiftLink.getInstance());
    }

    CaptureFrameShiftSeatPositionCommand(FrameShiftLink link) {
        this.link = link;
    }

    @Override
    public String id() {
        return ID;
    }

    @Override
    public String llmDescription() {
        return "Capture (calibrate) the commander's VR seat position, from which the FrameShift Command companion app "
                + "places its mirror and HUD (not the game's head look or the ship's position).";
    }

    @Override
    public boolean isVisibleForLLM(Status status) {
        return link.offersSeatPosition();
    }

    @Override
    public String execute(JsonObject params, String responseText) {
        return spoken(link.captureSeatPosition());
    }

    static String spoken(SeatResult result) {
        return switch (result) {
            case SeatResult.State state -> state(state.reason());
            case SeatResult.Refused refused when "not_ready".equals(refused.code()) ->
                    StringUtls.localizedResponse("handler.frameshift.hud.notReady");
            case SeatResult.Refused ignored -> StringUtls.localizedResponse("handler.frameshift.seat.failed");
            case SeatResult.Offline ignored -> StringUtls.localizedResponse("handler.frameshift.offline");
            case SeatResult.TimedOut ignored -> StringUtls.localizedResponse("handler.frameshift.timedOut");
        };
    }

    private static String state(SeatReason reason) {
        return StringUtls.localizedResponse(switch (reason) {
            case CAPTURED -> "handler.frameshift.seat.captured";
            case SUPPRESSED -> "handler.frameshift.seat.suppressed";
            case NOT_IN_COCKPIT -> "handler.frameshift.seat.notInCockpit";
            case EMERGENCY_HIDDEN -> "handler.frameshift.seat.emergencyHidden";
            case HUD_OFF -> "handler.frameshift.seat.hudOff";
            case VR_OFF -> "handler.frameshift.mirror.vrOff";
            case HEADSET_UNAVAILABLE -> "handler.frameshift.mirror.headsetUnavailable";
            case UNAVAILABLE -> "handler.frameshift.hud.notReady";
            case FAILED -> "handler.frameshift.seat.failed";
        });
    }
}
