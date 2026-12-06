package elite.intel.db.dao;

import org.jdbi.v3.core.mapper.RowMapper;
import org.jdbi.v3.core.statement.StatementContext;
import org.jdbi.v3.sqlobject.config.RegisterRowMapper;
import org.jdbi.v3.sqlobject.customizer.Bind;
import org.jdbi.v3.sqlobject.statement.SqlQuery;
import org.jdbi.v3.sqlobject.statement.SqlUpdate;
import org.jdbi.v3.sqlobject.transaction.Transaction;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

/**
 * The commander's pronunciation list, one row per word and voice language (created by
 * {@code 20002__pronunciation.sql}).
 * <p>
 * Callers go through {@link elite.intel.db.managers.PronunciationManager}, which holds the list in memory so the
 * voice never reads the table.
 */
@RegisterRowMapper(PronunciationDao.Mapper.class)
public interface PronunciationDao {

    @SqlQuery("SELECT language, written, spoken FROM pronunciation")
    List<Row> all();

    /**
     * Adds the word, or changes its row if the language has it already.
     */
    @SqlUpdate("""
            INSERT OR REPLACE INTO pronunciation (language, match_key, written, spoken)
            VALUES (:language, :matchKey, :written, :spoken)
            """)
    void save(@Bind("language") String language, @Bind("matchKey") String matchKey,
              @Bind("written") String written, @Bind("spoken") String spoken);

    /**
     * Adds the word, and fails if the language has it already.
     */
    @SqlUpdate("""
            INSERT INTO pronunciation (language, match_key, written, spoken)
            VALUES (:language, :matchKey, :written, :spoken)
            """)
    void insert(@Bind("language") String language, @Bind("matchKey") String matchKey,
                @Bind("written") String written, @Bind("spoken") String spoken);

    @SqlUpdate("DELETE FROM pronunciation WHERE language = :language AND match_key = :matchKey")
    void delete(@Bind("language") String language, @Bind("matchKey") String matchKey);

    /**
     * Swaps one row for another, which may be for a different word: both or neither.
     * <p>
     * WHY an insert, not a save: when the new word is another row's, a save would quietly write over that row. The
     * insert fails instead, and the delete is rolled back with it.
     */
    @Transaction
    default void replace(String language, String oldMatchKey, String matchKey, String written, String spoken) {
        delete(language, oldMatchKey);
        insert(language, matchKey, written, spoken);
    }

    record Row(String language, String written, String spoken) {
    }

    class Mapper implements RowMapper<Row> {
        @Override
        public Row map(ResultSet rs, StatementContext ctx) throws SQLException {
            return new Row(rs.getString("language"), rs.getString("written"), rs.getString("spoken"));
        }
    }
}
