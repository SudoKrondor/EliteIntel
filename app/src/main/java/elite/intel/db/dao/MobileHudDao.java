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
import java.util.Optional;

/**
 * The phone HUD's switch, the PC's certificate, and the paired phones (created by {@code 20003__mobile_hud.sql}; each
 * phone's diagnostics by {@code 20004__mobile_hud_diagnostics.sql}).
 * <p>
 * Callers go through {@link elite.intel.db.managers.MobileHudManager}.
 */
@RegisterRowMapper(MobileHudDao.DeviceMapper.class)
public interface MobileHudDao {

    @SqlQuery("SELECT enabled FROM mobile_hud WHERE id = 1")
    boolean isEnabled();

    @SqlUpdate("UPDATE mobile_hud SET enabled = :enabled WHERE id = 1")
    void setEnabled(@Bind("enabled") boolean enabled);

    @SqlQuery("SELECT identity FROM mobile_hud WHERE id = 1")
    Optional<byte[]> identity();

    @SqlUpdate("UPDATE mobile_hud SET identity = :identity WHERE id = 1")
    void setIdentity(@Bind("identity") byte[] identity);

    @SqlQuery("SELECT token_hash, name, paired_at, last_seen, diagnostics FROM mobile_hud_device ORDER BY paired_at")
    List<Device> devices();

    @SqlQuery("SELECT token_hash, name, paired_at, last_seen, diagnostics FROM mobile_hud_device"
            + " WHERE token_hash = :tokenHash")
    Optional<Device> device(@Bind("tokenHash") String tokenHash);

    @SqlUpdate("""
            INSERT INTO mobile_hud_device (token_hash, name, paired_at, last_seen)
            VALUES (:tokenHash, :name, :pairedAt, :pairedAt)
            """)
    void addDevice(@Bind("tokenHash") String tokenHash, @Bind("name") String name, @Bind("pairedAt") long pairedAt);

    @SqlUpdate("UPDATE mobile_hud_device SET last_seen = :seenAt WHERE token_hash = :tokenHash")
    void seen(@Bind("tokenHash") String tokenHash, @Bind("seenAt") long seenAt);

    @SqlUpdate("UPDATE mobile_hud_device SET diagnostics = :diagnostics WHERE token_hash = :tokenHash")
    void setDiagnostics(@Bind("tokenHash") String tokenHash, @Bind("diagnostics") String diagnostics);

    @SqlUpdate("DELETE FROM mobile_hud_device WHERE token_hash = :tokenHash")
    void forget(@Bind("tokenHash") String tokenHash);

    /**
     * @param tokenHash   SHA-256 of the phone's token, hex
     * @param lastSeen    epoch milliseconds, or 0 when never seen since pairing
     * @param diagnostics what the phone last said about itself, as JSON, for the support bundle; null if it never did
     */
    record Device(String tokenHash, String name, long pairedAt, long lastSeen, String diagnostics) {
    }

    class DeviceMapper implements RowMapper<Device> {
        @Override
        public Device map(ResultSet rs, StatementContext ctx) throws SQLException {
            return new Device(rs.getString("token_hash"), rs.getString("name"), rs.getLong("paired_at"),
                    rs.getLong("last_seen"), rs.getString("diagnostics"));
        }
    }
}
