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
 * "Show the combat HUD for a minute" - one layout of FrameShift Command's Tactical HUD for FrameShift's one-minute
 * override, after which the saved layout returns by itself. FrameShift refuses it while its HUD is off or no game is
 * live. Automatic is not offered: it is a saved choice, {@link SetFrameShiftHudLayoutCommand}'s.
 * <p>
 * Offered only while FrameShift is connected and declares the layout choice.
 */
@RegisterCommand
public final class ShowFrameShiftHudLayoutForAMinuteCommand implements IntelCommand {

    public static final String ID = "show_frameshift_hud_layout_for_a_minute";

    private final FrameShiftLink link;

    public ShowFrameShiftHudLayoutForAMinuteCommand() {
        this(FrameShiftLink.getInstance());
    }

    ShowFrameShiftHudLayoutForAMinuteCommand(FrameShiftLink link) {
        this.link = link;
    }

    @Override
    public String id() {
        return ID;
    }

    @Override
    public String llmDescription() {
        return "Show one layout of the FrameShift Command companion app's Tactical HUD briefly, for a minute, then "
                + "return to the layout it keeps.";
    }

    @Override
    public boolean isVisibleForLLM(Status status) {
        return link.offersHudLayouts();
    }

    @Override
    public List<ActionParameterSpec> parameters() {
        return List.of(FrameShiftHudLayouts.parameter(FrameShiftHudLayouts.specific(),
                "The FrameShift HUD layout to show for a minute."));
    }

    @Override
    public String execute(JsonObject params, String responseText) {
        return FrameShiftHudLayouts.layout(params)
                .filter(layout -> layout != HudLayout.AUTOMATIC)
                .map(layout -> FrameShiftHudLayouts.spoken(link.selectHudLayout(layout, true), true))
                .orElseGet(FrameShiftHudLayouts::unknownLayout);
    }
}
