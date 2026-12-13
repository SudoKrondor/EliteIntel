package elite.intel.ai.brain.actions.handlers.commands.builtin;

import com.google.gson.JsonObject;
import elite.intel.ai.brain.actions.ActionParameterSpec;
import elite.intel.ai.brain.actions.handlers.commands.IntelCommand;
import elite.intel.ai.brain.actions.handlers.commands.RegisterCommand;
import elite.intel.crew.CrewStation;
import elite.intel.gameapi.journal.events.dto.TargetLocation;
import elite.intel.session.PlayerSession;
import elite.intel.session.Status;
import elite.intel.util.StringUtls;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.List;

/**
 * Self-describing "navigate to coordinates" command.
 * Owns its own execution: body migrated 1:1 from the legacy NavigateToCoordinatesHandler,
 * routed through CommandRegistry via the self-describing model.
 */
@RegisterCommand(station = CrewStation.NAVIGATION)
public final class NavigateToCoordinatesCommand implements IntelCommand {
    public static final String ID = "navigate_to_coordinates";

    @Override
    public String llmDescription() {
        return "Start surface navigation guidance to the latitude 'lat' and longitude 'lon' on the current or approached planetary body.";
    }


    private static final Logger log = LogManager.getLogger(NavigateToCoordinatesCommand.class);

    private static final String PARAM_LAT = "lat";
    private static final String PARAM_LON = "lon";

    private static final List<ActionParameterSpec> PARAMETERS = buildParameters();

    private static List<ActionParameterSpec> buildParameters() {
        ActionParameterSpec lat = new ActionParameterSpec(
                PARAM_LAT,
                "number",
                true,
                "Target latitude on the body surface, in degrees. Valid range -90 to 90.",
                List.of("12.3456", "-45.0"),
                "Planetary latitude the commander wants to navigate to."
        );
        ActionParameterSpec lon = new ActionParameterSpec(
                PARAM_LON,
                "number",
                true,
                "Target longitude on the body surface, in degrees. Valid range -180 to 180.",
                List.of("78.9012", "-120.5"),
                "Planetary longitude the commander wants to navigate to."
        );
        lat.validate();
        lon.validate();
        return List.of(lat, lon);
    }

    @Override
    public String id() {
        return ID;
    }

    /**
     * Surface navigation to lat/long needs only the game's own coordinates. It reports them in ship, SRV or on
     * foot alike, and in supercruise from inside a body's gravity well, early enough to plan the descent.
     */
    @Override
    public boolean isVisibleForLLM(Status status) {
        return true;
    }

    @Override
    public List<ActionParameterSpec> parameters() {
        return PARAMETERS;
    }

    @Override
    public String execute(JsonObject params, String responseText) {
        PlayerSession playerSession = PlayerSession.getInstance();

        if(params.get(PARAM_LAT) == null || params.get(PARAM_LON) == null) {
            return StringUtls.localizedResponse("handler.common.sayAgain");
        }

        double latitude = params.get(PARAM_LAT).getAsDouble();
        double longitude = params.get(PARAM_LON).getAsDouble();

        if (latitude < -90 || latitude > 90 || longitude < -180 || longitude > 180) {
            log.error("Invalid coordinates: " + latitude + ", " + longitude);
            return StringUtls.localizedResponse("handler.navigate.invalidCoords");
        } else {
            TargetLocation tracking = playerSession.getTracking();
            tracking.setEnabled(true);
            tracking.setLatitude(latitude);
            tracking.setLongitude(longitude);
            tracking.setRequestedTime(System.currentTimeMillis());
            playerSession.setTracking(tracking);
            log.info("Starting navigation to coordinates: " + latitude + ", " + longitude);
            return StringUtls.localizedResponse("handler.navigate.startingNavCoords", latitude, longitude);
        }
    }
}
