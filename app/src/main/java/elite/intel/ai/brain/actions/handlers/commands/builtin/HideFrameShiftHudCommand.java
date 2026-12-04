package elite.intel.ai.brain.actions.handlers.commands.builtin;

import com.google.gson.JsonObject;
import elite.intel.ai.brain.actions.handlers.commands.IntelCommand;
import elite.intel.ai.brain.actions.handlers.commands.RegisterCommand;
import elite.intel.integration.FrameShiftLink;
import elite.intel.session.Status;

/**
 * "Turn off the FrameShift HUD" - the whole Tactical HUD of FrameShift Command, never single cards: the commander
 * sets those up in FrameShift. Turns off its Enable Tactical HUD setting, as the switch on its HUD page does: for
 * Elite Intel the choice is whether to use FrameShift's HUD at all. Elite Intel's own overlay is
 * {@link HideHudOverlayCommand}'s and is not touched.
 * <p>
 * Offered only while FrameShift is connected and declares the switch. The id says hide because that is how
 * commanders put it.
 */
@RegisterCommand
public final class HideFrameShiftHudCommand implements IntelCommand {

    public static final String ID = "hide_frameshift_hud";

    private final FrameShiftLink link;

    public HideFrameShiftHudCommand() {
        this(FrameShiftLink.getInstance());
    }

    HideFrameShiftHudCommand(FrameShiftLink link) {
        this.link = link;
    }

    @Override
    public String id() {
        return ID;
    }

    @Override
    public String llmDescription() {
        return "Turn off (stop using) the Tactical HUD of the FrameShift Command companion app (not the Elite Intel overlay).";
    }

    @Override
    public boolean isVisibleForLLM(Status status) {
        return link.offersTacticalHud();
    }

    @Override
    public String execute(JsonObject params, String responseText) {
        return FrameShiftTacticalHud.spoken(link.switchTacticalHud(false));
    }
}
