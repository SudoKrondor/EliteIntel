package elite.intel.db.managers;

import elite.intel.ai.brain.actions.handlers.commands.custom.CustomCommandDefinition;
import elite.intel.ai.brain.actions.handlers.commands.custom.CustomCommandStep;
import elite.intel.db.dao.CustomCommandDao;
import elite.intel.db.util.Database;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.*;

/**
 * The commander's custom commands, read and written through {@link CustomCommandDao}.
 * <p>
 * The database gives each command its id, and every change is to one row by that id - or, for a restore, to all of
 * them in one transaction - so changing or deleting one command can never touch another. Nothing is cached here: the
 * running set lives in {@code CustomCommandRegistry}, which reads it back after every change.
 */
public class CustomCommandManager {

    private static final Logger log = LogManager.getLogger(CustomCommandManager.class);

    private static volatile CustomCommandManager instance;

    private CustomCommandManager() {
    }

    public static CustomCommandManager getInstance() {
        if (instance == null) {
            synchronized (CustomCommandManager.class) {
                if (instance == null) {
                    instance = new CustomCommandManager();
                }
            }
        }
        return instance;
    }

    /**
     * Every command, steps included, in the order they were added.
     */
    public List<CustomCommandDefinition> all() {
        record Rows(List<CustomCommandDao.CommandRow> commands, List<CustomCommandDao.StepRow> steps) {
        }
        Rows rows = Database.withDao(CustomCommandDao.class, dao -> new Rows(dao.commands(), dao.steps()));
        Map<Long, List<CustomCommandDao.StepRow>> stepsByCommand = new HashMap<>();
        rows.steps().forEach(step ->
                stepsByCommand.computeIfAbsent(step.commandId(), unused -> new ArrayList<>()).add(step));
        List<CustomCommandDefinition> commands = new ArrayList<>(rows.commands().size());
        for (CustomCommandDao.CommandRow row : rows.commands()) {
            readable(row, stepsByCommand.getOrDefault(row.id(), List.of())).ifPresent(commands::add);
        }
        return commands;
    }

    /**
     * Every action key a stored command holds, including the commands {@link #all()} cannot read.
     * <p>
     * WHY not read from {@link #all()}: a row skipped there still holds its key in the database, and a new command
     * given that key would break the unique index.
     */
    public List<String> actionKeys() {
        return Database.withDao(CustomCommandDao.class, CustomCommandDao::actionKeys);
    }

    /**
     * Stores a new command.
     *
     * @return the command as stored, with its id
     */
    public CustomCommandDefinition add(CustomCommandDefinition command) {
        requireUnsaved(command);
        long id = Database.withDao(CustomCommandDao.class, dao -> dao.insert(command));
        return command.withId(id);
    }

    /**
     * Stores new commands, all or none.
     */
    public void addAll(List<CustomCommandDefinition> commands) {
        commands.forEach(CustomCommandManager::requireUnsaved);
        Database.withDao(CustomCommandDao.class, dao -> {
            dao.insertAll(commands);
            return null;
        });
    }

    /**
     * Writes {@code command} over the stored command with its id.
     *
     * @throws IllegalArgumentException when the command has no id, or no stored command has it
     */
    public void update(CustomCommandDefinition command) {
        if (command.getId() == null) {
            throw new IllegalArgumentException("Cannot update custom command '" + command.getName()
                    + "': it was never saved");
        }
        boolean updated = Database.withDao(CustomCommandDao.class, dao -> dao.update(command));
        if (!updated) {
            throw new IllegalArgumentException("No custom command with id " + command.getId());
        }
    }

    public void delete(long id) {
        Database.withDao(CustomCommandDao.class, dao -> dao.delete(id));
    }

    /**
     * Replaces every command with {@code commands}, all or none: a restore from backup.
     */
    public void replaceAll(List<CustomCommandDefinition> commands) {
        commands.forEach(CustomCommandManager::requireUnsaved);
        Database.withDao(CustomCommandDao.class, dao -> {
            dao.replaceAll(commands);
            return null;
        });
    }

    /**
     * True when an old commands file with these bytes was moved in already.
     */
    public boolean isLegacyFileMoved(String fileSha256) {
        return Database.withDao(CustomCommandDao.class, dao -> dao.isMoved(fileSha256));
    }

    /**
     * Stores the commands moved from an old commands file and records the file as moved, all or none.
     */
    public void addMovedFromLegacyFile(List<CustomCommandDefinition> commands, String fileSha256) {
        commands.forEach(CustomCommandManager::requireUnsaved);
        Database.withDao(CustomCommandDao.class, dao -> {
            dao.insertMoved(commands, fileSha256, System.currentTimeMillis());
            return null;
        });
    }

    /**
     * WHY: an id is the database's to give. A command that arrives with one is a stored command being added a second
     * time, which is exactly how commands came to share ids when they lived in a file.
     */
    private static void requireUnsaved(CustomCommandDefinition command) {
        if (command.getId() != null) {
            throw new IllegalArgumentException("Custom command '" + command.getName() + "' is stored already (id "
                    + command.getId() + ")");
        }
    }

    /**
     * The row as a command, or nothing when this version cannot read it.
     * <p>
     * WHY skipped, not thrown: the registry loads every command before VEGA starts. A row with a step type a later
     * version added and this one does not know must cost the commander that one command, not all of them.
     */
    private static Optional<CustomCommandDefinition> readable(CustomCommandDao.CommandRow row,
                                                              List<CustomCommandDao.StepRow> stepRows) {
        List<CustomCommandStep> steps = new ArrayList<>(stepRows.size());
        for (CustomCommandDao.StepRow step : stepRows) {
            CustomCommandStep.Type type;
            try {
                type = CustomCommandStep.Type.valueOf(step.type());
            } catch (IllegalArgumentException unknown) {
                log.error("Custom commands: skipped '{}' (id {}), its step type {} is unknown to this version",
                        row.name(), row.id(), step.type());
                return Optional.empty();
            }
            steps.add(new CustomCommandStep(type, step.bindingId(), step.durationMs(), step.text(), step.rawKey(),
                    step.rawKeyModifier()));
        }
        return Optional.of(new CustomCommandDefinition(row.id(), row.actionKey(), row.name(), row.description(),
                row.phrases(), steps));
    }
}
