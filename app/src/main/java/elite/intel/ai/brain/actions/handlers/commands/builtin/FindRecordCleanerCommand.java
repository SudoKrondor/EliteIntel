package elite.intel.ai.brain.actions.handlers.commands.builtin;

import com.google.gson.JsonObject;
import elite.intel.ai.brain.actions.handlers.commands.IntelCommand;
import elite.intel.ai.brain.actions.handlers.commands.RegisterCommand;
import elite.intel.crew.CrewStation;
import elite.intel.db.dao.LocationDao;
import elite.intel.db.managers.LocationManager;
import elite.intel.db.managers.ReminderManager;
import elite.intel.db.managers.ShipManager;
import elite.intel.gameapi.ReminderContact;
import elite.intel.gameapi.inputs.RoutePlotter;
import elite.intel.gameapi.search.PermitLockedSystems;
import elite.intel.gameapi.search.spansh.station.CurrentSystemFilter;
import elite.intel.gameapi.search.spansh.station.recordcleaner.RecordCleanerResultDto;
import elite.intel.gameapi.search.spansh.station.recordcleaner.RecordCleanerSearch;
import elite.intel.session.PlayerSession;
import elite.intel.session.Status;
import elite.intel.util.StringUtls;

import java.util.List;

/**
 * Plots a route to the nearest Record Cleaner, the contact that clears high bounties and notoriety.
 *
 * <p>It was "find interstellar factor" until the game's Law &amp; Disorder update (4.5.0.0, 2026-12-09) removed
 * Interstellar Factors. Fines and low bounties are now paid at any port's Administrative Contact, so only the
 * heavy ones are worth a trip, and that trip is to a Record Cleaner.
 */
@RegisterCommand(station = CrewStation.TACTICAL)
public final class FindRecordCleanerCommand implements IntelCommand {
    public static final String ID = "find_record_cleaner";

    @Override
    public String llmDescription() {
        return "Find and plot a route to the nearest Record Cleaner, to clear high bounties and notoriety.";
    }


    private final LocationManager locationManager = LocationManager.getInstance();
    private final ReminderManager reminderManager = ReminderManager.getInstance();
    private final ShipManager shipManager = ShipManager.getInstance();

    @Override
    public String id() {
        return ID;
    }

    /// Route plotting available anywhere in the game
    @Override
    public boolean isVisibleForLLM(Status status) {
        return true;
    }

    @Override
    public String execute(JsonObject params, String responseText) {
        LocationDao.Coordinates coordinates = locationManager.getGalacticCoordinates();
        if (coordinates == null) {
            return StringUtls.localizedResponse("handler.recordCleaner.noCoords");
        }
        // WHY: same pad rule the trade route calculation applies - a large ship is only shown ports it can
        // dock at, otherwise the route ends at an outpost it has to turn around and leave, bounty unpaid.
        List<RecordCleanerResultDto.Result> results = RecordCleanerSearch.findNearestRecordCleaners(
                coordinates.x(), coordinates.y(), coordinates.z(), 100, 6000, shipManager.requireLargePad()
        );

        results = PermitLockedSystems.reachable(
                CurrentSystemFilter.exclude(results, PlayerSession.getInstance().currentStarSystem()));
        if (results.isEmpty()) {
            return StringUtls.localizedResponse("handler.recordCleaner.notFound");
        }

        String stationName = results.getFirst().getStationName();
        String starName = results.getFirst().getSystemName();
        String announcement = StringUtls.localizedResponse("handler.recordCleaner.visit", stationName, starName);
        // Read back on arrival in that system, so the system name has no place in it.
        reminderManager.setReminder(StringUtls.localizedResponse("handler.recordCleaner.reminder", stationName),
                starName, stationName, ReminderContact.RECORD_CLEANER);
        return new RoutePlotter().plotRouteAnd(announcement, starName);
    }
}
