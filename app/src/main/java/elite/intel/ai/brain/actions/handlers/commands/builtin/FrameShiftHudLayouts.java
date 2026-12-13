package elite.intel.ai.brain.actions.handlers.commands.builtin;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import elite.intel.ai.brain.actions.ActionParameterSpec;
import elite.intel.integration.FrameShiftLink.HudLayout;
import elite.intel.integration.FrameShiftLink.HudLayoutResult;
import elite.intel.util.StringUtls;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

/**
 * The layout parameter, and what the commander hears after choosing a layout for FrameShift's Tactical HUD, read
 * from FrameShift's answer: the layout it keeps or shows, never the request. Shared by
 * {@link SetFrameShiftHudLayoutCommand} and {@link ShowFrameShiftHudLayoutForAMinuteCommand}.
 */
final class FrameShiftHudLayouts {

    static final String PARAM_LAYOUT = "layout";

    private FrameShiftHudLayouts() {
    }

    /** The layout parameter, allowing these layouts. */
    static ActionParameterSpec parameter(List<HudLayout> allowed, String description) {
        return new ActionParameterSpec(
                PARAM_LAYOUT, "string", true, description, List.of(),
                "Match the layout the commander names, in any language, to one of the allowed values.",
                allowed.stream().map(HudLayout::wire).toList());
    }

    /** Every layout except automatic, which only a saved choice can be. */
    static List<HudLayout> specific() {
        return Arrays.stream(HudLayout.values()).filter(l -> l != HudLayout.AUTOMATIC).toList();
    }

    /** The layout the model picked, or empty when it is missing or not one FrameShift knows. */
    static Optional<HudLayout> layout(JsonObject params) {
        JsonElement value = params == null ? null : params.get(PARAM_LAYOUT);
        return value != null && value.isJsonPrimitive() ? HudLayout.fromWire(value.getAsString()) : Optional.empty();
    }

    static String unknownLayout() {
        return StringUtls.localizedResponse("handler.frameshift.hudLayout.unknown");
    }

    /**
     * The sentence for this outcome. A layout shown for a minute is said as such, the saved one otherwise; then
     * whether the HUD is hidden right now or FrameShift could not tell, since a chosen layout is not one on screen.
     *
     * @param temporary whether the commander asked for a minute: it picks the sentence for FrameShift's not_ready
     */
    static String spoken(HudLayoutResult result, boolean temporary) {
        return switch (result) {
            case HudLayoutResult.Selected selected -> selected(selected);
            case HudLayoutResult.Refused refused -> refused(refused, temporary);
            case HudLayoutResult.Offline ignored -> StringUtls.localizedResponse("handler.frameshift.offline");
            case HudLayoutResult.TimedOut ignored -> StringUtls.localizedResponse("handler.frameshift.timedOut");
        };
    }

    private static String selected(HudLayoutResult.Selected selected) {
        String line;
        if (selected.temporary().isPresent()) {
            line = StringUtls.localizedResponse("handler.frameshift.hudLayout.forAMinute", name(selected.temporary().get()));
        } else if (selected.saved() == HudLayout.AUTOMATIC) {
            line = StringUtls.localizedResponse("handler.frameshift.hudLayout.automatic");
        } else {
            line = StringUtls.localizedResponse("handler.frameshift.hudLayout.saved", name(selected.saved()));
        }
        if (Boolean.TRUE.equals(selected.visible())) return line;
        String visibility = selected.visible() == null
                ? StringUtls.localizedResponse("handler.frameshift.hudLayout.visibilityUnknown")
                : StringUtls.localizedResponse("handler.frameshift.hudLayout.hidden");
        return line + " " + visibility;
    }

    /**
     * The refusals the commander can act on get their own line. FrameShift's own sentence explains any other,
     * as it does for a route it would not track; without one the line is general.
     */
    private static String refused(HudLayoutResult.Refused refused, boolean temporary) {
        String code = refused.code() == null ? "" : refused.code();
        if (code.equals("hud_disabled")) return StringUtls.localizedResponse("handler.frameshift.hudLayout.hudOff");
        if (code.equals("not_ready")) {
            return temporary
                    ? StringUtls.localizedResponse("handler.frameshift.hudLayout.notLive")
                    : StringUtls.localizedResponse("handler.frameshift.hud.notReady");
        }
        String message = refused.message() == null ? "" : refused.message();
        return message.isEmpty()
                ? StringUtls.localizedResponse("handler.frameshift.hudLayout.refused")
                : StringUtls.localizedResponse("handler.frameshift.hudLayout.refusedBecause", message);
    }

    private static String name(HudLayout layout) {
        return StringUtls.localizedResponse("handler.frameshift.hudLayout.name." + layout.wire());
    }
}
