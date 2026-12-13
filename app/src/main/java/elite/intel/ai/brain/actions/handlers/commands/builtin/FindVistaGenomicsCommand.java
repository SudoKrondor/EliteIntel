package elite.intel.ai.brain.actions.handlers.commands.builtin;

import com.google.gson.JsonObject;
import elite.intel.ai.brain.actions.handlers.commands.IntelCommand;
import elite.intel.ai.brain.actions.handlers.commands.RegisterCommand;
import elite.intel.ai.brain.vega.VegaRuntime;
import elite.intel.crew.CrewStation;
import elite.intel.db.dao.LocationDao;
import elite.intel.db.managers.LocationManager;
import elite.intel.db.managers.ReminderManager;
import elite.intel.gameapi.ReminderContact;
import elite.intel.gameapi.inputs.RoutePlotter;
import elite.intel.gameapi.search.PermitLockedSystems;
import elite.intel.gameapi.search.spansh.station.CurrentSystemFilter;
import elite.intel.gameapi.search.spansh.station.vista.VistaGenomicsLocationDto;
import elite.intel.gameapi.search.spansh.station.vista.VistaGenomicsSearch;
import elite.intel.gameapi.search.spansh.station.vista.VistaSearchCriteria;
import elite.intel.session.PlayerSession;
import elite.intel.session.Status;
import elite.intel.util.StringUtls;
import elite.intel.util.json.GetNumberFromParam;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * Self-describing "find vista genomics" command.
 * Owns its own execution: body migrated 1:1 from the legacy FindVistaGenomicsHandler,
 * routed through CommandRegistry via the self-describing model.
 */
@RegisterCommand(station = CrewStation.SCIENCE)
public final class FindVistaGenomicsCommand implements IntelCommand {
    public static final String ID = "find_vista_genomics";

    @Override
    public String llmDescription() {
        return "Find and plot a route to the nearest Vista Genomics facility to sell exobiology / organic scan data.";
    }


    @Override
    public String id() {
        return ID;
    }

    /**
     * Route plotting is available anywhere in the game, so the command is offered everywhere.
     */
    @Override
    public boolean isVisibleForLLM(Status status) {
        return true;
    }

    @Override
    public String execute(JsonObject params, String responseText) {
        Number range = GetNumberFromParam.extractRangeParameter(params, 250);
        VegaRuntime.narrator().filler(StringUtls.localizedResponse("handler.vistaGenomics.searching"), false);


        VistaSearchCriteria criteria = new VistaSearchCriteria();
        VistaSearchCriteria.Filters filters = new VistaSearchCriteria.Filters();
        VistaSearchCriteria.Service service = new VistaSearchCriteria.Service();
        service.setName(List.of("Vista Genomics"));
        filters.setServices(List.of(service));

        VistaSearchCriteria.Distance distance = new VistaSearchCriteria.Distance();
        distance.setMin(0);
        distance.setMax(range.intValue());
        filters.setDistance(distance);
        criteria.setFilters(filters);
        criteria.setSort(List.of(new VistaSearchCriteria.DistanceSort()));

        LocationDao.Coordinates galacticCoordinates = LocationManager.getInstance().getGalacticCoordinates();

        VistaSearchCriteria.ReferenceCoords coords = new VistaSearchCriteria.ReferenceCoords();
        coords.setX(galacticCoordinates.x());
        coords.setY(galacticCoordinates.y());
        coords.setZ(galacticCoordinates.z());
        criteria.setReferenceCoords(coords);

        List<VistaGenomicsLocationDto.Result> results = PermitLockedSystems.reachable(CurrentSystemFilter.exclude(
                VistaGenomicsSearch.findVistaGenomics(criteria), PlayerSession.getInstance().currentStarSystem()));
        if (results.isEmpty()) {
            return StringUtls.localizedResponse("handler.vistaGenomics.notFound");
        }

        // Unlike the other station searches this DTO hands back Spansh's order untouched, so nearest
        // has to be picked rather than assumed.
        Optional<VistaGenomicsLocationDto.Result> first =
                results.stream().min(Comparator.comparingDouble(VistaGenomicsLocationDto.Result::getDistance));
        RoutePlotter routePlotter = new RoutePlotter();
        VistaGenomicsLocationDto.Result result = first.get();

        String announcement = StringUtls.localizedResponse("handler.vistaGenomics.headTo", result.getSystemName(), result.getStationName());
        // Arguments were the wrong way round here: the signature is (text, starSystem), so this stored
        // the whole spoken sentence in the starSystem column and the system name as the reminder text.
        // The announcement says where to fly; the reminder is heard once we are there, so it says only what
        // to look for.
        ReminderManager.getInstance().setReminder(
                StringUtls.localizedResponse("handler.vistaGenomics.reminder", result.getStationName()),
                result.getSystemName(), result.getStationName(), ReminderContact.VISTA_GENOMICS);
        VegaRuntime.narrator().filler(announcement, false);
        return routePlotter.plotRoute(result.getSystemName());
    }
}
