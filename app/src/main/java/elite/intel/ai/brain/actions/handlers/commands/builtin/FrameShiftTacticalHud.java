package elite.intel.ai.brain.actions.handlers.commands.builtin;

import elite.intel.integration.FrameShiftLink.HudResult;
import elite.intel.util.StringUtls;

/**
 * What the commander hears after asking FrameShift to turn its Tactical HUD on or off, read from FrameShift's
 * answer: the HUD's own state, never the request. Shared by {@link HideFrameShiftHudCommand} and
 * {@link ShowFrameShiftHudCommand}.
 */
final class FrameShiftTacticalHud {

    private FrameShiftTacticalHud() {
    }

    static String spoken(HudResult result) {
        return switch (result) {
            case HudResult.Switched switched when !switched.enabled() ->
                    StringUtls.localizedResponse("handler.frameshift.hud.off");
            case HudResult.Switched switched when switched.visible() ->
                    StringUtls.localizedResponse("handler.frameshift.hud.on");
            case HudResult.Switched ignored -> StringUtls.localizedResponse("handler.frameshift.hud.onWhenAllowed");
            case HudResult.Refused refused -> refused(refused.code());
            case HudResult.Offline ignored -> StringUtls.localizedResponse("handler.frameshift.offline");
            case HudResult.TimedOut ignored -> StringUtls.localizedResponse("handler.frameshift.timedOut");
        };
    }

    /** FrameShift's refusal message is logged by the link, never spoken: the code picks the sentence. */
    private static String refused(String code) {
        return switch (code == null ? "" : code) {
            case "not_ready" -> StringUtls.localizedResponse("handler.frameshift.hud.notReady");
            case "emergency_hidden" -> StringUtls.localizedResponse("handler.frameshift.hud.emergencyHidden");
            default -> StringUtls.localizedResponse("handler.frameshift.hud.refused");
        };
    }
}
