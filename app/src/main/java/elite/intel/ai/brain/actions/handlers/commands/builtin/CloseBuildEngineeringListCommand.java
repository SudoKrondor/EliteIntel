package elite.intel.ai.brain.actions.handlers.commands.builtin;

import com.google.gson.JsonObject;
import elite.intel.ai.brain.actions.handlers.commands.IntelCommand;
import elite.intel.ai.brain.actions.handlers.commands.RegisterCommand;
import elite.intel.crew.CrewStation;
import elite.intel.session.Status;
import elite.intel.ui.overlay.BuildEngineeringCard;

/** "Clear the engineering plan" - takes the FrameShift build's engineering plan off the overlay. */
@RegisterCommand(station = CrewStation.LOGISTICS)
public final class CloseBuildEngineeringListCommand implements IntelCommand {
    public static final String ID = "close_build_engineering_list";

    @Override
    public String llmDescription() {
        return "Clear the ship build engineering plan from the overlay.";
    }

    @Override
    public String id() {
        return ID;
    }

    /** Only while the plan has modules on it. */
    @Override
    public boolean isVisibleForLLM(Status status) {
        return BuildEngineeringCard.getInstance().isShowing();
    }

    @Override
    public String execute(JsonObject params, String responseText) {
        BuildEngineeringCard.getInstance().close();
        return null;
    }
}
