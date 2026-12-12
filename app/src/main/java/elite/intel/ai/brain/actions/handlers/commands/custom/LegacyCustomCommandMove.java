package elite.intel.ai.brain.actions.handlers.commands.custom;

import elite.intel.ai.brain.actions.handlers.commands.CommandRegistry;
import elite.intel.db.managers.CustomCommandManager;
import elite.intel.util.AppPaths;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HexFormat;
import java.util.List;

/**
 * Moves the commands file older versions kept, {@code custom-commands/custom_commands.json}, into the database, once
 * (docs/CUSTOM_COMMANDS_STORAGE.md).
 * <p>
 * The file being there is what starts it, so a V1.2 commander's first start is covered, and so is a V1.2 Backup
 * Settings and Data zip restored later: the restore puts that file back beside a database without its commands. What
 * is stored follows {@link CustomCommandIntake}: everything that can be stored, problems shown rather than dropped.
 * Then the file is renamed to {@code custom_commands.v1.json} and never deleted, so the original stays recoverable and
 * is not read again.
 * <p>
 * The file's SHA-256 is recorded in the same transaction as its commands. WHY: a crash between that transaction and
 * the rename would otherwise move the file a second time on the next start, find every key taken, and park every
 * command.
 */
public final class LegacyCustomCommandMove {

    private static final Logger log = LogManager.getLogger(LegacyCustomCommandMove.class);
    public static final String MOVED_FILE_NAME = "custom_commands.v1.json";
    private static final DateTimeFormatter TAKEN_NAME_STAMP = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss");

    private LegacyCustomCommandMove() {
    }

    /**
     * Moves the commands file in, if there is one. The built-in commands must be loaded first.
     *
     * @throws IllegalStateException when the built-in command registry is not loaded yet
     */
    public static Outcome runIfPresent() {
        // WHY fail fast: a command whose key is a built-in command's id must be moved parked, and with the registry
        // not loaded yet no id is known as built-in, so such a command would be stored able to run.
        if (CommandRegistry.getInstance().byId().isEmpty()) {
            throw new IllegalStateException("Load the built-in command registry before moving the old custom"
                    + " commands file in");
        }
        try {
            return run(AppPaths.getLegacyCustomCommandsFilePath());
        } catch (IOException e) {
            log.error("Could not resolve the old custom commands file - nothing moved", e);
            return Outcome.NONE;
        }
    }

    /**
     * Test seam: moves {@code file} in, with its {@code .bak} sibling as the fallback.
     */
    static Outcome run(Path file) {
        if (!Files.exists(file)) {
            return Outcome.NONE;
        }
        byte[] bytes;
        try {
            bytes = Files.readAllBytes(file);
        } catch (IOException e) {
            log.error("Could not read {} - custom commands not moved, will try again next start", file, e);
            return Outcome.UNREADABLE;
        }
        try {
            return moveIn(file, bytes);
        } catch (RuntimeException e) {
            // WHY broad: a deliberate boundary on the app's start. Database.withDao hands every database failure on
            // as a plain RuntimeException, so nothing narrower catches it. The move can be repeated by a later start,
            // so a failure costs the commander their commands for this run, never the app. The file is left in place
            // unless the transaction had already committed, in which case its recorded SHA-256 makes the next start
            // only rename it.
            log.error("Custom commands from {} could not be stored in the database - left in the file, will try"
                    + " again next start", file, e);
            return Outcome.FAILED;
        }
    }

    private static Outcome moveIn(Path file, byte[] bytes) {
        String sha256 = sha256(bytes);
        CustomCommandManager manager = CustomCommandManager.getInstance();
        if (manager.isLegacyFileMoved(sha256)) {
            log.warn("{} was moved into the database already; only renaming it now", file);
            renameAside(file);
            return Outcome.NONE;
        }
        Read read = read(file, bytes);
        if (read == null) {
            return Outcome.UNREADABLE;
        }
        CustomCommandIntake.Plan plan = CustomCommandIntake.plan(read.entries(), manager.actionKeys());
        manager.addMovedFromLegacyFile(plan.commands(), sha256);
        logPlan(file, plan, read.fromBackup());
        renameAside(file);
        return new Outcome(Status.MOVED, plan, read.fromBackup());
    }

    /**
     * The file's entries, else its {@code .bak} sibling's when the file cannot be parsed, else {@code null}.
     * A blank file holds no commands.
     */
    private static Read read(Path file, byte[] bytes) {
        String json = new String(bytes, StandardCharsets.UTF_8);
        if (json.isBlank()) {
            return new Read(List.of(), false);
        }
        try {
            return new Read(CustomCommandExportImportService.parse(json), false);
        } catch (IllegalArgumentException e) {
            log.warn("{} could not be read ({}), trying its backup", file.getFileName(), e.getMessage());
        }
        Path backup = file.resolveSibling(file.getFileName() + ".bak");
        try {
            return new Read(CustomCommandExportImportService.parse(Files.readString(backup, StandardCharsets.UTF_8)),
                    true);
        } catch (IOException | IllegalArgumentException e) {
            log.error("{} and its backup could not be read - custom commands not moved, both files left as they"
                    + " are", file, e);
            return null;
        }
    }

    private static void logPlan(Path file, CustomCommandIntake.Plan plan, boolean fromBackup) {
        log.info("Moved {} custom command(s) from {}{} into the database: {} parked, {} repeated entries stored"
                        + " once, {} left out", plan.commands().size(), file, fromBackup ? " (its .bak)" : "",
                plan.parkedCount(), plan.merged(), plan.leftOut().size());
        plan.commands().stream().filter(CustomCommandDefinition::isParked)
                .forEach(command -> log.warn("Custom command '{}' moved parked: it needs a new key", command.getName()));
        plan.leftOut().forEach(leftOut ->
                log.warn("Custom command '{}' left out of the move: {}", leftOut.label(), leftOut.reason()));
    }

    /**
     * Renames the moved file to {@value #MOVED_FILE_NAME}, or adds the time when that name is taken. A failed rename
     * is logged and left: the file is recorded as moved, so the next start only tries the rename again.
     */
    private static void renameAside(Path file) {
        Path target = file.resolveSibling(MOVED_FILE_NAME);
        if (Files.exists(target)) {
            target = file.resolveSibling("custom_commands.v1-" + LocalDateTime.now().format(TAKEN_NAME_STAMP) + ".json");
        }
        try {
            Files.move(file, target);
            log.info("Renamed {} to {}", file.getFileName(), target.getFileName());
        } catch (IOException e) {
            log.error("Could not rename {} to {} - will try again next start", file, target, e);
        }
    }

    private static String sha256(byte[] bytes) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("Every JVM must provide SHA-256", e);
        }
    }

    private record Read(List<CustomCommandDefinition> entries, boolean fromBackup) {
    }

    public enum Status {
        /** No file to move, or one moved before and only renamed now. */
        NONE,
        /** The file was moved in. */
        MOVED,
        /** Neither the file nor its backup could be read; both are left as they are. */
        UNREADABLE,
        /** The database could not store the commands; the file is left as it is and tried again next start. */
        FAILED
    }

    /**
     * What a start did with the old commands file.
     *
     * @param plan       what was stored and what was left out; empty unless {@link Status#MOVED}
     * @param fromBackup true when the file could not be read and its {@code .bak} was moved instead
     */
    public record Outcome(Status status, CustomCommandIntake.Plan plan, boolean fromBackup) {
        static final Outcome NONE = new Outcome(Status.NONE, new CustomCommandIntake.Plan(List.of(), List.of(), 0),
                false);
        static final Outcome UNREADABLE = new Outcome(Status.UNREADABLE, NONE.plan(), false);
        static final Outcome FAILED = new Outcome(Status.FAILED, NONE.plan(), false);
    }
}
