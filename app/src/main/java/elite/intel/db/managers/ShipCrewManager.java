package elite.intel.db.managers;

import elite.intel.crew.CrewStation;
import elite.intel.db.dao.ShipCrewDao;
import elite.intel.db.dao.ShipDao;
import elite.intel.db.dao.ShipSettingsDao;
import elite.intel.db.util.Database;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Each ship's crew: whether it is on, and what each officer was given of its own. What an officer was not given
 * follows the ship's voice and personality, resolved when it speaks ({@code Crew}), never copied in.
 */
public final class ShipCrewManager {

    private static ShipCrewManager instance;

    private ShipCrewManager() {
    }

    public static synchronized ShipCrewManager getInstance() {
        if (instance == null) {
            instance = new ShipCrewManager();
        }
        return instance;
    }

    /**
     * What an officer has of its own: a voice or personality, null where it follows the ship, and whether it makes
     * its remarks - speaks up unasked about its station (off unless the commander ticked it).
     */
    public record Assignment(String voice, String personality, boolean remarks) {
        public static final Assignment FOLLOWS_SHIP = new Assignment(null, null, false);

        /** A voice and personality with the officer's remarks off. */
        public Assignment(String voice, String personality) {
            this(voice, personality, false);
        }

        public boolean followsShip() {
            return voice == null && personality == null && !remarks;
        }
    }

    /** Whether the ship's crew is on. A ship whose settings were never saved has it off. */
    public boolean isCrewEnabled(int shipId) {
        return Database.withDao(ShipSettingsDao.class, dao -> dao.isCrewEnabled(shipId));
    }

    /** Every officer of the ship, {@link Assignment#FOLLOWS_SHIP} where it has nothing of its own. */
    public Map<CrewStation, Assignment> assignments(int shipId) {
        Map<CrewStation, Assignment> assignments = new EnumMap<>(CrewStation.class);
        CrewStation.OFFICERS.forEach(station -> assignments.put(station, Assignment.FOLLOWS_SHIP));
        for (ShipCrewDao.StationRow row : Database.withDao(ShipCrewDao.class, dao -> dao.stations(shipId))) {
            CrewStation station = CrewStation.fromStored(row.station());
            // WHY skipped: a station a newer version stored has no officer here to speak for it.
            if (station == null) continue;
            assignments.put(station, new Assignment(row.voice(), row.personality(), row.remarks()));
        }
        return assignments;
    }

    /** What one officer has of its own. */
    public Assignment assignment(int shipId, CrewStation station) {
        return assignments(shipId).getOrDefault(station, Assignment.FOLLOWS_SHIP);
    }

    /**
     * Stores what an officer has of its own; an assignment with nothing of its own removes the row.
     *
     * @throws IllegalArgumentException for {@link CrewStation#VEGA}, whose voice is the ship's own
     */
    public void save(int shipId, CrewStation station, Assignment assignment) {
        Objects.requireNonNull(assignment, "assignment");
        if (station.isVega()) {
            throw new IllegalArgumentException("VEGA speaks in the ship's own voice, not a crew row");
        }
        Database.withDao(ShipCrewDao.class, dao -> {
            if (assignment.followsShip()) {
                dao.delete(shipId, station.name());
            } else {
                dao.save(shipId, station.name(), assignment.voice(), assignment.personality(), assignment.remarks());
            }
            return Void.TYPE;
        });
    }

    /**
     * Gives other ships this ship's VEGA and crew: VEGA's voice and personality, the Crew switch, and each officer's
     * voice, personality and remarks. One transaction, so a failure part way leaves every ship as it was.
     * <p>
     * A copy, not a shared profile: each ship keeps its own settings afterwards, and changing one later changes only
     * that one. Nothing else of the ship's settings (honk, vehicle bay, trade profile) is touched.
     *
     * @param from        the ship whose crew is copied, as the dialog holds it
     * @param crewEnabled its Crew switch as the dialog shows it, which is saved only when the dialog closes
     * @param to          the ships to give it to; {@code from} among them is skipped
     * @return how many ships were given it
     */
    public int copyCrew(ShipDao.Ship from, boolean crewEnabled, List<ShipDao.Ship> to) {
        Map<CrewStation, Assignment> officers = assignments(from.getShipId());
        List<ShipDao.Ship> others = to.stream().filter(ship -> !ship.getShipId().equals(from.getShipId())).toList();
        Database.inScopedTransaction(() -> {
            for (ShipDao.Ship ship : others) {
                ship.setVoice(from.getVoice());
                ship.setPersonality(from.getPersonality());
                ShipManager.getInstance().saveShip(ship);
                ShipSettingsDao.ShipSettings settings = ShipSettingsManager.getInstance().getSettings(ship.getShipId());
                settings.setCrewEnabled(crewEnabled);
                ShipSettingsManager.getInstance().saveShipSettings(settings);
                officers.forEach((station, assignment) -> save(ship.getShipId(), station, assignment));
            }
        });
        return others.size();
    }

    /**
     * Forgets every officer's own voice on every ship, keeping their personalities: each engine names its voices
     * differently, so after an engine switch they would name voices the new engine does not have. The officers then
     * speak in the ship's voice until given another.
     */
    public void clearAllVoices() {
        Database.withDao(ShipCrewDao.class, dao -> {
            dao.clearAllVoices();
            dao.deleteEmpty();
            return Void.TYPE;
        });
    }
}
