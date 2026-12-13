package elite.intel.gameapi.journal.subscribers;

import com.google.common.eventbus.Subscribe;
import elite.intel.ai.brain.vega.VegaRuntime;
import elite.intel.crew.CrewStation;
import elite.intel.db.dao.LocationDao.Coordinates;
import elite.intel.db.managers.ConflictZoneManager;
import elite.intel.db.managers.HuntingGroundManager;
import elite.intel.db.managers.LocationManager;
import elite.intel.db.managers.PowerConflictZoneManager;
import elite.intel.gameapi.journal.events.FSSSignalDiscoveredEvent;
import elite.intel.gameapi.journal.events.dto.FssSignalDto;
import elite.intel.gameapi.journal.events.dto.LocationDto;
import elite.intel.gameapi.missions.ResourceSiteProfile;
import elite.intel.gameapi.signals.*;
import elite.intel.session.PlayerSession;
import elite.intel.session.SystemSession;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.time.Duration;
import java.time.Instant;

import static elite.intel.util.StringUtls.localizedEvent;
import static elite.intel.util.StringUtls.localizedEventPlural;

@SuppressWarnings("unused")
public class FSSSignalDiscoveredSubscriber {

    private static final Logger log = LogManager.getLogger(FSSSignalDiscoveredSubscriber.class);

    private static final String USS_TYPE_SALVAGE = "$USS_Type_Salvage";
    private static final String USS_TYPE_VALUABLE_SALVAGE = "$USS_Type_ValuableSalvage";
    private static final String USS_TYPE_VERY_VALUABLE_SALVAGE = "$USS_Type_VeryValuableSalvage";
    private static final String NOTABLE_STELLAR_PHENOMENON = "$Fixed_Event_Life_Cloud;";
    private static final int SECONDS_PER_MINUTE = 60;

    private final PlayerSession playerSession = PlayerSession.getInstance();
    private final HuntingGroundManager huntingGrounds = HuntingGroundManager.getInstance();
    private final ConflictZoneManager conflictZones = ConflictZoneManager.getInstance();
    private final PowerConflictZoneManager powerConflictZones = PowerConflictZoneManager.getInstance();
    private final SystemSession systemSession = SystemSession.getInstance();
    private final ResourceSiteSweep resourceSites = new ResourceSiteSweep();
    private final ConflictZoneSweep conflictZoneSweep = new ConflictZoneSweep();
    private final FssAnnouncementGate announcements = new FssAnnouncementGate();

    @Subscribe
    public void onFSSSignalDiscovered(FSSSignalDiscoveredEvent event) {
        Thread.ofVirtual().start(() -> {
            LocationDto location = recordSignal(event);
            recordResourceSite(event, location);
            recordConflictZone(event, location);

            if (event.getUssTypeLocalised() != null && event.getUssTypeLocalised().equals("Nonhuman signal source")) {
                announceSignal(event, localizedEvent("event.fss.signal.nonhuman", event.getThreatLevel()));
            }
            if (event.getUssType() != null && event.getUssType().contains(USS_TYPE_SALVAGE)) {
                announceSignal(event, salvageMessage("event.fss.signal.salvage.low", event));
            }
            if (event.getUssType() != null && event.getUssType().contains(USS_TYPE_VALUABLE_SALVAGE)) {
                announceSignal(event, salvageMessage("event.fss.signal.salvage.valuable", event));
            }
            if (event.getUssType() != null && event.getUssType().contains(USS_TYPE_VERY_VALUABLE_SALVAGE)) {
                announceSignal(event, salvageMessage("event.fss.signal.salvage.veryValuable", event));
            }
            if (event.getSignalName() != null && event.getSignalName().contains(NOTABLE_STELLAR_PHENOMENON)) {
                announceOnce(event, NOTABLE_STELLAR_PHENOMENON, localizedEvent("event.fss.notable.stellar.phenomenon"),
                        FssAnnouncementGate.SYSTEM_FEATURE);
            }
        });
    }

    /**
     * A short-lived signal: held back only when the same sentence was just said about the same system.
     */
    private void announceSignal(FSSSignalDiscoveredEvent event, String message) {
        announceOnce(event, message, message, FssAnnouncementGate.SIGNAL_REPEAT);
    }

    /**
     * Every FSS signal announcement is a discovery, so all of them follow the commander's discovery setting.
     */
    private void announceOnce(FSSSignalDiscoveredEvent event, String what, String message, Duration quiet) {
        if (!Boolean.TRUE.equals(playerSession.isDiscoveryAnnouncementOn())) return;
        String key = event.getSystemAddress() + "|" + what;
        if (!announcements.shouldAnnounce(key, Instant.parse(event.getTimestamp()), quiet)) return;
        publishVoice(message);
    }

    /**
     * Files a resource extraction site against the system that reported it. Silently: the ledger is
     * quiet data acquisition, and a line here would fire on arrival in most populated systems. The
     * commander reads it back by asking for a hunting ground.
     * <p>
     * WHY the location resolved from the event's own system address rather than the star we think we
     * are orbiting: signals do not always follow the arrival that explains them, and crediting one to
     * wherever the app last thought it was records resource sites in systems that have none.
     */
    private void recordResourceSite(FSSSignalDiscoveredEvent event, LocationDto location) {
        ResourceSiteGrade grade = ResourceSiteGrade.fromSymbol(event.getSignalName());
        if (grade == null) return;

        String starSystem = location.getStarName();
        if (starSystem == null || starSystem.isBlank()) return;

        ResourceSiteProfile sweep = resourceSites.add(event.getSystemAddress() + "@" + event.getTimestamp(), grade);
        huntingGrounds.recordResourceSites(
                starSystem,
                event.getSystemAddress(),
                new Coordinates(starSystem, location.getX(), location.getY(), location.getZ()),
                sweep,
                event.getTimestamp()
        );
    }

    /**
     * Files a conflict zone against the system that reported it, the same way and for the same
     * reasons as a resource site. Silent: the ledger is read back by asking for a war zone.
     */
    private void recordConflictZone(FSSSignalDiscoveredEvent event, LocationDto location) {
        ConflictZoneSignal zone = ConflictZoneSignal.fromSymbol(event.getSignalName());
        if (zone == null) return;

        String starSystem = location.getStarName();
        if (starSystem == null || starSystem.isBlank()) return;

        // Keyed by the system alone, not the timestamp: the FSS reports a busy system's signals over a
        // few seconds, and a per-second key would split one sweep into batches of which the ledger's MAX
        // keeps only the largest. Zones are counted by identity, so a re-arrival re-announcing the same
        // set adds nothing, and a different system starts the tally over.
        ConflictZoneProfile sweep = conflictZoneSweep.add(String.valueOf(event.getSystemAddress()), zone);
        Coordinates coordinates = new Coordinates(starSystem, location.getX(), location.getY(), location.getZ());
        conflictZones.recordZones(starSystem, event.getSystemAddress(), coordinates, sweep, event.getTimestamp());
        // A power's war has a ledger of its own, read back by a commander pledged to one of the powers there.
        if (zone.intensity() == ConflictZoneIntensity.POWERPLAY) {
            powerConflictZones.recordZones(starSystem, event.getSystemAddress(), coordinates, sweep.powerplay(),
                    event.getTimestamp());
        }
    }

    /**
     * Files the signal on the record of the system's facts, and returns that record for its name and coordinates.
     * <p>
     * WHY that record rather than the primary star's: a system entered by carrier has no primary star on record
     * until the star is scanned, so its signals - and the resource sites and conflict zones they announce - were
     * written to nothing.
     */
    static LocationDto recordSignal(FSSSignalDiscoveredEvent event) {
        LocationManager locations = LocationManager.getInstance();
        LocationDto system = locations.findSystemRecord(event.getSystemAddress());
        String recordName = system.getPlanetName();
        if (recordName == null || recordName.isBlank()) {
            log.debug("FSS signal {} not filed: no record of system {} to file it on", event.getSignalName(), event.getSystemAddress());
            return system;
        }

        FssSignalDto signal = new FssSignalDto();
        signal.setSignalName(event.getSignalName());
        signal.setSignalNameLocalised(event.getSignalNameLocalised());
        signal.setSignalType(event.getSignalType());
        signal.setSpawningFaction(event.getSpawningFactionLocalised());
        signal.setSpawningState(event.getSpawningStateLocalised());
        signal.setThreatLevel(event.getThreatLevel());
        signal.setTimeRemaining(event.getTimeRemaining());
        signal.setUssType(event.getUssType());
        signal.setUssTypeLocalised(event.getUssTypeLocalised());
        signal.setSystemAddress(event.getSystemAddress());
        return locations.updateNamedBody(event.getSystemAddress(), system.getBodyId(), recordName,
                record -> record.addDetectedSignal(signal));
    }

    private void publishVoice(String message) {
        VegaRuntime.narrator(CrewStation.SCIENCE).announce(message, false);
    }


    private String salvageMessage(String qualityKey, FSSSignalDiscoveredEvent event) {
        StringBuilder msg = new StringBuilder(localizedEvent(qualityKey));

        if (event.getUssTypeLocalised() != null && !event.getUssTypeLocalised().isBlank()) {
            msg.append(" ").append(event.getUssTypeLocalised());
        }

        String timeRemaining = formatTimeRemaining(event.getTimeRemaining());
        if (!timeRemaining.isEmpty()) {
            msg.append(": ").append(timeRemaining);
        }

        if (event.getThreatLevel() > 0) {
            msg.append(localizedEvent("event.fss.signal.salvage.threatLevel", event.getThreatLevel()));
        }

        return msg.toString();
    }

    /**
     * TimeRemaining is absent on most signal types, so a zero here means "no timer", not "expired".
     */
    private String formatTimeRemaining(double seconds) {
        int minutes = (int) (seconds / SECONDS_PER_MINUTE);
        if (minutes <= 0) {
            return "";
        }
        return localizedEvent("event.fss.signal.timeRemaining", localizedEventPlural(minutes, "event.time.minutes"));
    }

}
