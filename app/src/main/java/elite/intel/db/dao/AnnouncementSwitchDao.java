package elite.intel.db.dao;

import org.jdbi.v3.sqlobject.customizer.Bind;
import org.jdbi.v3.sqlobject.statement.SqlQuery;
import org.jdbi.v3.sqlobject.statement.SqlUpdate;

import java.util.Optional;

/**
 * The announcement switches from {@code 21000__announcement_switches.sql}: a row for each one the commander has moved,
 * and one for the wording option on the same page.
 * Callers go through {@link elite.intel.db.managers.AnnouncementManager}.
 */
public interface AnnouncementSwitchDao {

    @SqlQuery("SELECT is_on FROM announcement_switch WHERE switch_key = :key")
    Optional<Boolean> find(@Bind("key") String key);

    @SqlUpdate("""
            INSERT INTO announcement_switch (switch_key, is_on) VALUES (:key, :on)
            ON CONFLICT (switch_key) DO UPDATE SET is_on = excluded.is_on
            """)
    void save(@Bind("key") String key, @Bind("on") boolean on);
}
