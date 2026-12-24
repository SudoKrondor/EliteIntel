package elite.intel.gameapi.journal.subscribers;

import com.google.common.eventbus.Subscribe;
import elite.intel.ai.brain.vega.VegaRuntime;
import elite.intel.announcements.Announcement;
import elite.intel.crew.CrewStation;
import elite.intel.db.managers.AnnouncementManager;
import elite.intel.db.managers.LocationManager;
import elite.intel.gameapi.SignalName;
import elite.intel.gameapi.journal.ScanBodyClassifier;
import elite.intel.gameapi.journal.events.FSSBodySignalsEvent;
import elite.intel.gameapi.journal.events.dto.FssSignalDto;
import elite.intel.gameapi.journal.events.dto.LocationDto;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.List;

import static elite.intel.util.StringUtls.localizedEventPlural;

public class FSSBodySignalsSubscriber {

    private static final Logger log = LogManager.getLogger(FSSBodySignalsSubscriber.class);

    /**
     * What a signal report said about a body, for the announcement.
     */
    record SignalCounts(int bio, int geo) {
    }

    @Subscribe
    public void onFssBodySignal(FSSBodySignalsEvent event) {
        Thread.ofVirtual().start(() -> {
            SignalCounts counts = record(event);
            if (counts == null || !AnnouncementManager.getInstance().allows(Announcement.DISCOVERIES)) return;
            if (counts.bio() > 0)
                VegaRuntime.narrator(CrewStation.SCIENCE).announce(localizedEventPlural(counts.bio(), "event.fss.body.bioSignals"), false);
            if (counts.geo() > 0)
                VegaRuntime.narrator(CrewStation.SCIENCE).announce(localizedEventPlural(counts.geo(), "event.fss.body.geoSignals"), false);
        });
    }

    /**
     * Files the report onto the body's record in one locked write. Shared with the pre-scan so a replayed report
     * and a live one file the same thing, and the one place that decides whether a report can be filed at all.
     *
     * @return the counts the report carried, or null when there is nothing to file: no signals, no body name or ID
     * to file them under, or no system name - the last said here, because six moons' bio signals once went
     * missing to it without a word.
     */
    static SignalCounts record(FSSBodySignalsEvent event) {
        if (event.getBodyName() == null || event.getBodyID() == null) return null;
        if (event.getSignals() == null || event.getSignals().isEmpty()) return null;
        LocationManager locations = LocationManager.getInstance();
        // Not the primary star's name: that record exists only for a system we jumped into, so in a system entered
        // by carrier every FSS signal report used to be written to nothing.
        String starName = locations.findStarName(event.getSystemAddress());
        if (starName == null || starName.isBlank()) {
            log.debug("FSS body signals for {} not filed: nothing names system {}", event.getBodyName(), event.getSystemAddress());
            return null;
        }
        LocationDto system = locations.findSystemRecord(event.getSystemAddress());
        LocationDto body = locations.updateNamedBody(event.getSystemAddress(), event.getBodyID(), event.getBodyName(),
                location -> file(location, event, starName, system));
        return new SignalCounts(body.getBioSignals(), body.getGeoSignals());
    }

    /**
     * Writes the report onto the body's record: name, kind, coordinates, the signal list and the bio and geo counts.
     */
    private static void file(LocationDto location, FSSBodySignalsEvent event, String starName, LocationDto system) {
        location.setX(system.getX());
        location.setY(system.getY());
        location.setZ(system.getZ());
        location.setStarName(starName);
        location.setPlanetName(event.getBodyName());
        location.setSystemAddress(event.getSystemAddress());
        location.setBodyId(event.getBodyID());
        // A body the FSS resolved on an earlier visit gets no Scan event this time round, so this signal
        // report may be the only thing ever written about it: read the kind off the designation rather than
        // leave the row unclassified, or the bio count it carries never reaches a moon tally.
        location.setLocationType(ScanBodyClassifier.resolve(location));

        List<FSSBodySignalsEvent.Signal> signals = event.getSignals();
        location.setFssSignals(signals);
        int bioSignals = 0;
        int geoSignals = 0;
        for (FSSBodySignalsEvent.Signal s : signals) {
            FssSignalDto signal = new FssSignalDto();
            signal.setSignalName(event.getEvent());
            signal.setSignalType(SignalName.display(s.getTypeLocalised(), s.getType()));
            if ("$SAA_SignalType_Biological;".equalsIgnoreCase(s.getType())) {
                bioSignals = bioSignals + s.getCount();
            }
            if ("$SAA_SignalType_Geological;".equalsIgnoreCase(s.getType())) {
                geoSignals = geoSignals + s.getCount();
            }
            signal.setSystemAddress(event.getSystemAddress());
            location.addDetectedSignal(signal);
        }

        location.setBioSignals(bioSignals);
        location.setGeoSignals(geoSignals);
    }
}
