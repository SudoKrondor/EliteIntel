package elite.intel.db.dao;

import org.jdbi.v3.core.mapper.RowMapper;
import org.jdbi.v3.core.statement.StatementContext;
import org.jdbi.v3.sqlobject.config.RegisterRowMapper;
import org.jdbi.v3.sqlobject.customizer.Bind;
import org.jdbi.v3.sqlobject.statement.SqlQuery;
import org.jdbi.v3.sqlobject.statement.SqlUpdate;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

/**
 * The officers' own voices and personalities, one row per ship and station that has something of its own. A null
 * half follows the ship's (see migration {@code 20002__ship_crew.sql}).
 */
@RegisterRowMapper(ShipCrewDao.StationRowMapper.class)
public interface ShipCrewDao {

    @SqlQuery("SELECT * FROM ship_crew_station WHERE shipId = :shipId")
    List<StationRow> stations(@Bind("shipId") int shipId);

    @SqlUpdate("""
            INSERT INTO ship_crew_station (shipId, station, voice, personality, remarks)
            VALUES (:shipId, :station, :voice, :personality, :remarks)
            ON CONFLICT (shipId, station) DO UPDATE SET
                voice       = excluded.voice,
                personality = excluded.personality,
                remarks     = excluded.remarks
            """)
    void save(@Bind("shipId") int shipId, @Bind("station") String station,
              @Bind("voice") String voice, @Bind("personality") String personality,
              @Bind("remarks") boolean remarks);

    @SqlUpdate("DELETE FROM ship_crew_station WHERE shipId = :shipId AND station = :station")
    void delete(@Bind("shipId") int shipId, @Bind("station") String station);

    /** Every officer's own voice, on every ship: the voice names belong to the engine that is being replaced. */
    @SqlUpdate("UPDATE ship_crew_station SET voice = NULL")
    void clearAllVoices();

    /** A row with nothing of its own says nothing a missing row does not. */
    @SqlUpdate("DELETE FROM ship_crew_station WHERE voice IS NULL AND personality IS NULL AND NOT remarks")
    void deleteEmpty();

    /**
     * One stored row; {@code station} is a {@code CrewStation} name, voice or personality null when it follows the
     * ship, {@code remarks} whether the officer speaks up unasked (migration {@code 20003__ship_crew_remarks.sql}).
     */
    record StationRow(int shipId, String station, String voice, String personality, boolean remarks) {
    }

    class StationRowMapper implements RowMapper<StationRow> {
        @Override
        public StationRow map(ResultSet rs, StatementContext ctx) throws SQLException {
            return new StationRow(rs.getInt("shipId"), rs.getString("station"),
                    rs.getString("voice"), rs.getString("personality"), rs.getBoolean("remarks"));
        }
    }
}
