package elite.intel.ai.brain.actions.handlers.commands.builtin;

import com.google.gson.JsonObject;
import elite.intel.ai.brain.actions.handlers.commands.IntelCommand;
import elite.intel.ai.brain.actions.handlers.commands.RegisterCommand;
import elite.intel.crew.CrewStation;
import elite.intel.session.PlayerSession;
import elite.intel.session.Status;
import elite.intel.ui.overlay.BuildEngineeringCard;

/**
 * "Take me to the next engineer" - goes on to the next engineer of the ship build's engineering plan, when the
 * commander chooses to. Says whether the materials for that engineer's work are held, sets the reminder and plots the
 * route ({@link FrameShiftBuildEngineering#nextEngineer()}).
 * <p>
 * Works from the plan held, so it needs no answer from FrameShift. Offered while the plan has an unlocked engineer with
 * work left other than the one in the ship's system.
 */
@RegisterCommand(station = CrewStation.LOGISTICS)
public final class NavigateToNextBuildEngineerCommand implements IntelCommand {
    public static final String ID = "navigate_to_next_build_engineer";

    @Override
    public String llmDescription() {
        return "Plot a route to the next engineer on the ship build engineering plan, set a reminder there, and say whether the commander has the materials for that engineer's work.";
    }

    @Override
    public String id() {
        return ID;
    }

    @Override
    public boolean isVisibleForLLM(Status status) {
        return BuildEngineeringCard.getInstance().nextStop(PlayerSession.getInstance().currentStarSystem()).isPresent();
    }

    @Override
    public String execute(JsonObject params, String responseText) {
        return FrameShiftBuildEngineering.nextEngineer();
    }
}
