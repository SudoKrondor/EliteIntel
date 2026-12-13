package elite.intel.ai.brain.actions.handlers.commands.builtin;

import com.google.gson.JsonObject;
import elite.intel.ai.brain.actions.ActionParameterSpec;
import elite.intel.ai.brain.actions.handlers.commands.IntelCommand;
import elite.intel.ai.brain.actions.handlers.commands.RegisterCommand;
import elite.intel.integration.FrameShiftLink;
import elite.intel.integration.FrameShiftLink.HudLayout;
import elite.intel.session.Status;

import java.util.List;

/**
 * "Switch to the mining HUD", "put the FrameShift HUD back on automatic" - the layout FrameShift Command's Tactical
 * HUD keeps. FrameShift turns the HUD on, saves the layout and ends any layout shown for a minute; automatic hands the
 * choice back to FrameShift, which picks the layout from what the commander is doing. Turning the whole HUD on or off
 * stays {@link ShowFrameShiftHudCommand}'s and {@link HideFrameShiftHudCommand}'s, and a layout for a minute is
 * {@link ShowFrameShiftHudLayoutForAMinuteCommand}'s, so no phrase has to carry a yes or no.
 * <p>
 * Offered only while FrameShift is connected and declares the layout choice.
 */
@RegisterCommand
public final class SetFrameShiftHudLayoutCommand implements IntelCommand {

    public static final String ID = "set_frameshift_hud_layout";

    private final FrameShiftLink link;

    public SetFrameShiftHudLayoutCommand() {
        this(FrameShiftLink.getInstance());
    }

    SetFrameShiftHudLayoutCommand(FrameShiftLink link) {
        this.link = link;
    }

    @Override
    public String id() {
        return ID;
    }

    @Override
    public String llmDescription() {
        return "Choose the layout the Tactical HUD of the FrameShift Command companion app keeps showing, or put it "
                + "back on automatic (not the game's own combat or analysis cockpit mode).";
    }

    @Override
    public boolean isVisibleForLLM(Status status) {
        return link.offersHudLayouts();
    }

    @Override
    public List<ActionParameterSpec> parameters() {
        return List.of(FrameShiftHudLayouts.parameter(List.of(HudLayout.values()),
                "The FrameShift HUD layout to keep. 'automatic' lets FrameShift pick it from the activity."));
    }

    @Override
    public String execute(JsonObject params, String responseText) {
        return FrameShiftHudLayouts.layout(params)
                .map(layout -> FrameShiftHudLayouts.spoken(link.selectHudLayout(layout, false), false))
                .orElseGet(FrameShiftHudLayouts::unknownLayout);
    }
}
