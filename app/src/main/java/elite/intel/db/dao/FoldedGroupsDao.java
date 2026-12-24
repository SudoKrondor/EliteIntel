package elite.intel.db.dao;

import org.jdbi.v3.sqlobject.customizer.Bind;
import org.jdbi.v3.sqlobject.statement.SqlQuery;
import org.jdbi.v3.sqlobject.statement.SqlUpdate;

/**
 * The groups of checkboxes the user has folded away, from {@code 21001__folded_groups.sql}. Callers go through
 * {@link elite.intel.db.managers.FoldedGroupsManager}.
 */
public interface FoldedGroupsDao {

    @SqlQuery("SELECT COUNT(*) FROM folded_groups WHERE group_key = :key")
    int count(@Bind("key") String key);

    @SqlUpdate("INSERT INTO folded_groups (group_key) VALUES (:key) ON CONFLICT (group_key) DO NOTHING")
    void fold(@Bind("key") String key);

    @SqlUpdate("DELETE FROM folded_groups WHERE group_key = :key")
    void unfold(@Bind("key") String key);
}
