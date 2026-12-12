package elite.intel.db.dao;

import elite.intel.ai.brain.actions.handlers.commands.custom.CustomCommandDefinition;
import elite.intel.ai.brain.actions.handlers.commands.custom.CustomCommandStep;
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
 * The commander's custom commands and their steps (created by {@code 20006__custom_commands.sql}).
 * <p>
 * Callers go through {@link elite.intel.db.managers.CustomCommandManager}. Every write of a command writes its steps
 * in the same transaction, so a command is never seen with half its steps.
 */
@RegisterRowMapper(CustomCommandDao.CommandRowMapper.class)
@RegisterRowMapper(CustomCommandDao.StepRowMapper.class)
public interface CustomCommandDao {

    @SqlQuery("SELECT id, action_key, name, description, phrases FROM custom_command ORDER BY id")
    List<CommandRow> commands();

    /**
     * Every action key a stored command holds, read from the rows themselves - so a command this version cannot
     * read (see {@code CustomCommandManager.all}) still counts as holding its key.
     */
    @SqlQuery("SELECT action_key FROM custom_command WHERE action_key IS NOT NULL")
    List<String> actionKeys();

    @SqlQuery("""
            SELECT custom_command_id, type, binding_id, duration_ms, text, raw_key, raw_key_modifier
            FROM custom_command_step
            ORDER BY custom_command_id, position
            """)
    List<StepRow> steps();

    /**
     * Stores a new command and its steps.
     *
     * @return the id SQLite gave it
     */
    @Transaction
    default long insert(CustomCommandDefinition command) {
        insertCommand(command.getActionKey(), command.getName(), command.getDescription(), command.getPhrases());
        long id = lastInsertId();
        insertSteps(id, command.getSteps());
        return id;
    }

    /**
     * Stores new commands, all or none.
     */
    @Transaction
    default void insertAll(List<CustomCommandDefinition> commands) {
        commands.forEach(this::insert);
    }

    /**
     * Writes {@code command} over the row with its id, steps included.
     *
     * @return false when there is no such row
     */
    @Transaction
    default boolean update(CustomCommandDefinition command) {
        long id = command.getId();
        if (updateCommand(id, command.getActionKey(), command.getName(), command.getDescription(),
                command.getPhrases()) == 0) {
            return false;
        }
        deleteSteps(id);
        insertSteps(id, command.getSteps());
        return true;
    }

    /**
     * Replaces every command with {@code commands}, all or none.
     */
    @Transaction
    default void replaceAll(List<CustomCommandDefinition> commands) {
        deleteAll();
        insertAll(commands);
    }

    /**
     * Stores the commands moved from an old commands file and records the file as moved, all or none.
     */
    @Transaction
    default void insertMoved(List<CustomCommandDefinition> commands, String fileSha256, long movedAt) {
        insertAll(commands);
        recordMove(fileSha256, movedAt);
    }

    @SqlUpdate("DELETE FROM custom_command WHERE id = :id")
    int delete(@Bind("id") long id);

    @SqlQuery("SELECT EXISTS (SELECT 1 FROM custom_command_legacy_move WHERE file_sha256 = :sha256)")
    boolean isMoved(@Bind("sha256") String fileSha256);

    @SqlUpdate("""
            INSERT INTO custom_command (action_key, name, description, phrases)
            VALUES (:actionKey, :name, :description, :phrases)
            """)
    void insertCommand(@Bind("actionKey") String actionKey, @Bind("name") String name,
                       @Bind("description") String description, @Bind("phrases") String phrases);

    /** The id of the row this connection inserted last; read in the same transaction as the insert. */
    @SqlQuery("SELECT last_insert_rowid()")
    long lastInsertId();

    @SqlUpdate("""
            UPDATE custom_command
            SET action_key = :actionKey, name = :name, description = :description, phrases = :phrases
            WHERE id = :id
            """)
    int updateCommand(@Bind("id") long id, @Bind("actionKey") String actionKey, @Bind("name") String name,
                      @Bind("description") String description, @Bind("phrases") String phrases);

    default void insertSteps(long commandId, List<CustomCommandStep> steps) {
        for (int position = 0; position < steps.size(); position++) {
            CustomCommandStep step = steps.get(position);
            insertStep(commandId, position, step.getType().name(), step.getBindingId(), step.getDurationMs(),
                    step.getText(), step.getRawKey(), step.getRawKeyModifier());
        }
    }

    @SqlUpdate("""
            INSERT INTO custom_command_step
                (custom_command_id, position, type, binding_id, duration_ms, text, raw_key, raw_key_modifier)
            VALUES (:commandId, :position, :type, :bindingId, :durationMs, :text, :rawKey, :rawKeyModifier)
            """)
    void insertStep(@Bind("commandId") long commandId, @Bind("position") int position, @Bind("type") String type,
                    @Bind("bindingId") String bindingId, @Bind("durationMs") int durationMs,
                    @Bind("text") String text, @Bind("rawKey") String rawKey,
                    @Bind("rawKeyModifier") String rawKeyModifier);

    @SqlUpdate("DELETE FROM custom_command_step WHERE custom_command_id = :id")
    void deleteSteps(@Bind("id") long id);

    @SqlUpdate("DELETE FROM custom_command")
    void deleteAll();

    @SqlUpdate("INSERT INTO custom_command_legacy_move (file_sha256, moved_at) VALUES (:sha256, :movedAt)")
    void recordMove(@Bind("sha256") String fileSha256, @Bind("movedAt") long movedAt);

    record CommandRow(long id, String actionKey, String name, String description, String phrases) {
    }

    record StepRow(long commandId, String type, String bindingId, int durationMs, String text, String rawKey,
                   String rawKeyModifier) {
    }

    class CommandRowMapper implements RowMapper<CommandRow> {
        @Override
        public CommandRow map(ResultSet rs, StatementContext ctx) throws SQLException {
            return new CommandRow(rs.getLong("id"), rs.getString("action_key"), rs.getString("name"),
                    rs.getString("description"), rs.getString("phrases"));
        }
    }

    class StepRowMapper implements RowMapper<StepRow> {
        @Override
        public StepRow map(ResultSet rs, StatementContext ctx) throws SQLException {
            return new StepRow(rs.getLong("custom_command_id"), rs.getString("type"), rs.getString("binding_id"),
                    rs.getInt("duration_ms"), rs.getString("text"), rs.getString("raw_key"),
                    rs.getString("raw_key_modifier"));
        }
    }
}
