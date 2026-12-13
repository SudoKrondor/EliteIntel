package elite.intel.ai.brain.actions.handlers.commands.builtin;

import com.google.gson.JsonObject;
import elite.intel.ai.brain.actions.handlers.commands.IntelCommand;
import elite.intel.ai.brain.actions.handlers.commands.RegisterCommand;
import elite.intel.crew.CrewStation;
import elite.intel.db.managers.LocationManager;
import elite.intel.db.managers.Whereabouts;
import elite.intel.gameapi.journal.events.dto.LocationDto;
import elite.intel.session.PlayerSession;
import elite.intel.session.Status;
import elite.intel.util.StringUtls;

import java.util.Optional;

/**
 * Owns its own execution: body migrated 1:1 from the legacy SetCurrentStarAsHomeSystem,
 * routed through CommandRegistry via the self-describing model.
 */
@RegisterCommand(station = CrewStation.NAVIGATION)
public final class SetHomeSystemCommand implements IntelCommand {
    public static final String ID = "set_home_system";

    @Override
    public String llmDescription() {
        return "Set the commander's current star system as the home system.";
    }


    private final PlayerSession playerSession = PlayerSession.getInstance();
    private final LocationManager locationManager = LocationManager.getInstance();

    @Override
    public String id() {
        return ID;
    }

    /**
     * Sets the home system, but that overrides whatever home system was set before.
     */
    @Override
    public boolean isDangerous() {
        return true;
    }

    /** App-side bookkeeping (tags current system as home); executable in any location. */
    @Override
    public boolean isVisibleForLLM(Status status) {
        return true;
    }

    @Override
    public String execute(JsonObject params, String responseText) {
        Optional<Whereabouts> here = locationManager.here();
        if (here.isEmpty()) {
            return StringUtls.localizedResponse("handler.homeSystem.noCoords");
        }
        LocationDto newHome = here.get().system();
        if (newHome.getBodyId() == -1) {
            return StringUtls.localizedResponse("handler.homeSystem.primaryStarNotFound", here.get().starSystem());
        }

        playerSession.setHomeSystem(newHome);
        return StringUtls.localizedResponse("handler.homeSystem.setting", here.get().starSystem());
    }
}
