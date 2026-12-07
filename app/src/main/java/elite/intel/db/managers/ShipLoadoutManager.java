package elite.intel.db.managers;

import elite.intel.db.dao.ShipBuildDao;
import elite.intel.db.dao.ShipLoadoutDao;
import elite.intel.db.util.Database;
import elite.intel.gameapi.journal.events.dto.shiploadout.ShipLoadOutDto;
import elite.intel.util.json.GsonFactory;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

public class ShipLoadoutManager {
    private static volatile ShipLoadoutManager instance;

    private ShipLoadoutManager() {
    }

    public static ShipLoadoutManager getInstance() {
        if (instance == null) {
            synchronized (ShipLoadoutManager.class) {
                if (instance == null) {
                    instance = new ShipLoadoutManager();
                }
            }
        }
        return instance;
    }

    /*
     * save, get and update are synchronized together. WHY: update is a read-modify-write; a Loadout saved between
     * its read and its write would otherwise be overwritten by the older record it read.
     */
    public synchronized void save(ShipLoadOutDto event) {
        String json = event.toJson();
        // One transaction, so the loadout and the ship's build never disagree when a write fails.
        Database.inScopedTransaction(() -> {
            Database.withDao(ShipLoadoutDao.class, dao -> {
                ShipLoadoutDao.ShipLoadout data = new ShipLoadoutDao.ShipLoadout();
                data.setJson(json);
                dao.save(data);
                return null;
            });
            // The same build, filed under its ship, so the fleet grid can show every ship the commander has boarded.
            Database.withDao(ShipBuildDao.class, dao -> {
                dao.save(event.getShipId(), json);
                return null;
            });
        });
    }

    /** The latest build of every ship boarded since builds were kept, by ShipID. */
    public synchronized Map<Integer, ShipLoadOutDto> builds() {
        List<String> rows = Database.withDao(ShipBuildDao.class, ShipBuildDao::all);
        Map<Integer, ShipLoadOutDto> builds = new HashMap<>();
        for (String json : rows) {
            ShipLoadOutDto build = GsonFactory.getGson().fromJson(json, ShipLoadOutDto.class);
            if (build != null) {
                builds.put(build.getShipId(), build);
            }
        }
        return builds;
    }

    public synchronized ShipLoadOutDto get() {
        return Database.withDao(ShipLoadoutDao.class, dao ->{
            ShipLoadoutDao.ShipLoadout shipLoadout = dao.get();
            if (shipLoadout == null) return null;
            return GsonFactory.getGson().fromJson(shipLoadout.getJson(), ShipLoadOutDto.class);
        });
    }

    /**
     * Changes the stored loadout in place: {@code change} edits it and answers whether it changed; only then is it
     * saved. Nothing happens when no loadout is stored.
     *
     * @return whether the stored loadout changed
     */
    public synchronized boolean update(Predicate<ShipLoadOutDto> change) {
        ShipLoadOutDto loadout = get();
        if (loadout == null || !change.test(loadout)) {
            return false;
        }
        save(loadout);
        return true;
    }

    public synchronized void clear() {
        Database.withDao(ShipLoadoutDao.class, dao ->{
            dao.clear();
            return null;
        });
    }
}
