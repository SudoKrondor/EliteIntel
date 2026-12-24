package elite.intel.db.dao;

import elite.intel.gameapi.StationName;
import org.jdbi.v3.core.mapper.RowMapper;
import org.jdbi.v3.core.statement.StatementContext;
import org.jdbi.v3.sqlobject.config.RegisterRowMapper;
import org.jdbi.v3.sqlobject.customizer.Bind;
import org.jdbi.v3.sqlobject.customizer.BindBean;
import org.jdbi.v3.sqlobject.statement.SqlQuery;
import org.jdbi.v3.sqlobject.statement.SqlUpdate;

import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Two reminders, one row each: row 1 is the errand the app leaves when it plans a trip, row 2 the commander's own note.
 */
@RegisterRowMapper(DestinationReminderDao.DestinationMapper.class)
public interface DestinationReminderDao {


    @SqlUpdate("""
            INSERT OR REPLACE INTO destination_reminder (id, starSystem, reminder, stationName, contact, fromTrade)
            VALUES (1, :starSystem, :reminder, :stationName, :contact, :fromTrade)
            """)
    void save(@BindBean Reminder data);

    @SqlQuery("SELECT * FROM destination_reminder WHERE id = 1")
    Reminder get();

    @SqlUpdate("DELETE FROM destination_reminder WHERE id = 1")
    void clear();

    @SqlUpdate("DELETE FROM destination_reminder WHERE id = 1 AND fromTrade")
    void clearFromTrade();

    @SqlUpdate("INSERT OR REPLACE INTO destination_reminder (id, reminder) VALUES (2, :note)")
    void saveNote(@Bind("note") String note);

    @SqlQuery("SELECT reminder FROM destination_reminder WHERE id = 2")
    String getNote();

    @SqlUpdate("DELETE FROM destination_reminder")
    void clearAll();

    class DestinationMapper implements RowMapper<Reminder> {

        @Override
        public Reminder map(ResultSet rs, StatementContext ctx) throws SQLException {
            Reminder destination = new Reminder();
            destination.setReminder(rs.getString("reminder"));
            destination.setStarSystem(rs.getString("starSystem"));
            destination.setStationName(rs.getString("stationName"));
            destination.setContact(rs.getString("contact"));
            destination.setFromTrade(rs.getBoolean("fromTrade"));
            return destination;
        }
    }


    class Reminder {
        public Reminder() {
        }

        private String starSystem;
        private String reminder;
        private String stationName;
        private String contact;
        private boolean fromTrade;

        /**
         * The spoken sentence. Prose for the voice, in the language it was created in.
         */
        public String getReminder() {
            return reminder;
        }

        public void setReminder(String reminder) {
            this.reminder = reminder;
        }

        public String getStarSystem() {
            return starSystem;
        }

        public void setStarSystem(String starSystem) {
            this.starSystem = starSystem;
        }

        /**
         * The port, when the reminder is for one; null for a reminder about a place. Read through
         * {@link StationName} for the same reason the construction site is: an errand set before that
         * normalisation existed still names its port with the game's UI symbol attached.
         */
        public String getStationName() {
            return StationName.display(stationName);
        }

        public void setStationName(String stationName) {
            this.stationName = stationName;
        }

        /**
         * The {@code ReminderContact} constant name, or null. Stored as the enum name so the label can
         * be looked up in the reader's language rather than frozen at write time.
         */
        public String getContact() {
            return contact;
        }

        public void setContact(String contact) {
            this.contact = contact;
        }

        /**
         * Whether a trade the app is guiding left this reminder, so the sale that ends the trade clears it.
         */
        public boolean isFromTrade() {
            return fromTrade;
        }

        public void setFromTrade(boolean fromTrade) {
            this.fromTrade = fromTrade;
        }
    }
}
