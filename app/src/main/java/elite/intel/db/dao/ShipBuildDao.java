package elite.intel.db.dao;

import org.jdbi.v3.sqlobject.customizer.Bind;
import org.jdbi.v3.sqlobject.statement.SqlQuery;
import org.jdbi.v3.sqlobject.statement.SqlUpdate;

import java.util.List;

/**
 * Each ship's latest build as loadout JSON, keyed by the game's ShipID. Read and written by ShipLoadoutManager.
 * <p>
 * Not the fleet: a sold or destroyed ship's row stays. WHY no delete on sale: the fleet grid lists only the ships
 * {@code ShipManager} holds and looks each one's build up here, so an orphan row is never shown, and a ShipID is not
 * reused.
 */
public interface ShipBuildDao {

    @SqlUpdate("INSERT OR REPLACE INTO ship_build (shipId, json) VALUES (:shipId, :json)")
    void save(@Bind("shipId") int shipId, @Bind("json") String json);

    @SqlQuery("SELECT json FROM ship_build")
    List<String> all();
}
