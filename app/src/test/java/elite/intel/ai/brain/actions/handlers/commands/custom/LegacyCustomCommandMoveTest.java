package elite.intel.ai.brain.actions.handlers.commands.custom;

import elite.intel.ai.brain.actions.handlers.commands.CommandRegistry;
import elite.intel.ai.brain.actions.handlers.queries.QueryRegistry;
import elite.intel.db.managers.CustomCommandManager;
import elite.intel.db.util.Database;
import org.jdbi.v3.core.Handle;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The once-only move of a V1.1/V1.2 commands file into the database: everything that can be stored is, the file is
 * renamed aside and kept, and a start that finds it again never moves it twice.
 */
class LegacyCustomCommandMoveTest {

    private static final String HAIL = """
            {"id": "11111111-aaaa", "actionKey": "hail_the_station", "name": "Hail", "phrases": "hail the station",
             "steps": [{"type": "SPEAK", "text": "hello"}]}""";
    private static final String GREET_SAME_ID = """
            {"id": "11111111-aaaa", "actionKey": "greet_the_tower", "name": "Greet", "phrases": "greet the tower",
             "steps": [{"type": "SPEAK", "text": "hi"}]}""";
    private static final String HAIL_SAME_KEY = """
            {"id": "22222222-bbbb", "actionKey": "hail_the_station", "name": "Hail Again",
             "phrases": "say hello to the station", "steps": [{"type": "SPEAK", "text": "hello again"}]}""";

    private final CustomCommandManager manager = CustomCommandManager.getInstance();

    @TempDir
    Path folder;
    private Path file;

    @BeforeAll
    static void loadRegistries() {
        // The intake checks keys against the built-in commands, read from the registries.
        CommandRegistry.getInstance().load();
        QueryRegistry.getInstance().load();
    }

    @BeforeEach
    @AfterEach
    void emptyTheTables() {
        file = folder.resolve("custom_commands.json");
        try (Handle handle = Database.init()) {
            handle.execute("DELETE FROM custom_command");
            handle.execute("DELETE FROM custom_command_legacy_move");
        }
    }

    @Test
    void noFileMovesNothing() {
        assertEquals(LegacyCustomCommandMove.Status.NONE, LegacyCustomCommandMove.run(file).status());
        assertTrue(manager.all().isEmpty());
    }

    @Test
    void aFileIsMovedInAndRenamedAside() throws IOException {
        write(file, "[" + HAIL + "]");

        LegacyCustomCommandMove.Outcome outcome = LegacyCustomCommandMove.run(file);

        assertEquals(LegacyCustomCommandMove.Status.MOVED, outcome.status());
        assertFalse(outcome.fromBackup());
        assertEquals(List.of("hail_the_station"), keys());
        assertFalse(Files.exists(file));
        assertEquals("[" + HAIL + "]", Files.readString(folder.resolve(LegacyCustomCommandMove.MOVED_FILE_NAME)));
    }

    @Test
    void twoCommandsSharingAnIdAreTwoCommands() throws IOException {
        // The bug this move exists for: one id, two commands, and a delete took both.
        write(file, "[" + HAIL + "," + GREET_SAME_ID + "]");

        LegacyCustomCommandMove.run(file);

        List<CustomCommandDefinition> all = manager.all();
        assertEquals(List.of("hail_the_station", "greet_the_tower"),
                all.stream().map(CustomCommandDefinition::getActionKey).toList());
        assertNotEquals(all.get(0).getId(), all.get(1).getId());
    }

    @Test
    void theSecondOfTwoCommandsSharingAKeyIsMovedParked() throws IOException {
        write(file, "[" + HAIL + "," + HAIL_SAME_KEY + "]");

        LegacyCustomCommandMove.Outcome outcome = LegacyCustomCommandMove.run(file);

        List<CustomCommandDefinition> all = manager.all();
        assertEquals(2, all.size());
        assertEquals("hail_the_station", all.get(0).getActionKey());
        assertTrue(all.get(1).isParked());
        assertEquals("Hail Again", all.get(1).getName());
        assertEquals(1, outcome.plan().parkedCount());
    }

    @Test
    void aKeyAStoredCommandHoldsIsMovedParked() throws IOException {
        // A V1.2 backup restored after the first move brings a file back beside commands already stored.
        manager.add(new CustomCommandDefinition(null, "hail_the_station", "Stored", "", "stored phrase",
                List.of(new CustomCommandStep(CustomCommandStep.Type.SPEAK, null, 0, "ok"))));
        write(file, "[" + HAIL + "]");

        LegacyCustomCommandMove.run(file);

        assertEquals(2, manager.all().size());
        assertTrue(manager.all().get(1).isParked());
    }

    @Test
    void aKeyHeldByAStoredCommandThisVersionCannotReadIsMovedParked() throws IOException {
        // A row a later version wrote (an unknown step type) is skipped when the commands are read, but it still
        // holds its key: moving a command with that key in unparked would break the unique index and the start.
        CustomCommandDefinition later = manager.add(new CustomCommandDefinition(null, "hail_the_station", "Later",
                "", "later phrase", List.of(new CustomCommandStep(CustomCommandStep.Type.SPEAK, null, 0, "ok"))));
        try (Handle handle = Database.init()) {
            handle.execute("UPDATE custom_command_step SET type = 'TELEPORT' WHERE custom_command_id = ?",
                    later.getId());
        }
        write(file, "[" + HAIL + "]");

        LegacyCustomCommandMove.Outcome outcome = LegacyCustomCommandMove.run(file);

        assertEquals(LegacyCustomCommandMove.Status.MOVED, outcome.status());
        assertEquals(1, outcome.plan().parkedCount());
        assertTrue(manager.all().getFirst().isParked());
    }

    @Test
    void aKeyThatIsABuiltInCommandsIdIsMovedParked() throws IOException {
        // V1.2 never ran it (the built-in kept its id), so it comes in parked, not as a second tool of that name.
        String builtInId = CommandRegistry.getInstance().byId().keySet().iterator().next();
        write(file, """
                [{"id": "33333333-cccc", "actionKey": "%s", "name": "Shadow", "phrases": "shadow phrase",
                  "steps": [{"type": "SPEAK", "text": "hello"}]}]""".formatted(builtInId));

        LegacyCustomCommandMove.run(file);

        assertTrue(manager.all().getFirst().isParked());
    }

    @Test
    void aBrokenEntryIsLeftOutAndTheRestMoved() throws IOException {
        write(file, "[" + HAIL + ", {\"actionKey\": \"no_steps_here\", \"name\": \"Empty\", \"phrases\": \"empty\","
                + " \"steps\": []}, null]");

        LegacyCustomCommandMove.Outcome outcome = LegacyCustomCommandMove.run(file);

        assertEquals(List.of("hail_the_station"), keys());
        assertEquals(List.of("Empty", "(empty entry)"),
                outcome.plan().leftOut().stream().map(CustomCommandIntake.LeftOut::label).toList());
    }

    @Test
    void aBlankFileHoldsNoCommands() throws IOException {
        write(file, "  \n");

        LegacyCustomCommandMove.Outcome outcome = LegacyCustomCommandMove.run(file);

        assertEquals(LegacyCustomCommandMove.Status.MOVED, outcome.status());
        assertTrue(manager.all().isEmpty());
        assertFalse(Files.exists(file));
    }

    @Test
    void anUnreadableFileFallsBackToItsBackup() throws IOException {
        write(file, "[{ not json");
        write(folder.resolve("custom_commands.json.bak"), "[" + HAIL + "]");

        LegacyCustomCommandMove.Outcome outcome = LegacyCustomCommandMove.run(file);

        assertEquals(LegacyCustomCommandMove.Status.MOVED, outcome.status());
        assertTrue(outcome.fromBackup());
        assertEquals(List.of("hail_the_station"), keys());
        assertFalse(Files.exists(file));
    }

    @Test
    void whenNeitherFileCanBeReadBothAreLeftAsTheyAre() throws IOException {
        write(file, "[{ not json");
        write(folder.resolve("custom_commands.json.bak"), "{\"not\": \"an array\"}");

        LegacyCustomCommandMove.Outcome outcome = LegacyCustomCommandMove.run(file);

        assertEquals(LegacyCustomCommandMove.Status.UNREADABLE, outcome.status());
        assertTrue(manager.all().isEmpty());
        assertEquals("[{ not json", Files.readString(file));
        assertFalse(Files.exists(folder.resolve(LegacyCustomCommandMove.MOVED_FILE_NAME)));
    }

    @Test
    void aTakenRenameTargetGetsTheTimeAdded() throws IOException {
        write(folder.resolve(LegacyCustomCommandMove.MOVED_FILE_NAME), "earlier move");
        write(file, "[" + HAIL + "]");

        LegacyCustomCommandMove.run(file);

        assertEquals("earlier move", Files.readString(folder.resolve(LegacyCustomCommandMove.MOVED_FILE_NAME)));
        try (Stream<Path> files = Files.list(folder)) {
            assertEquals(1, files.map(path -> path.getFileName().toString())
                    .filter(name -> name.matches("custom_commands\\.v1-\\d{8}-\\d{6}\\.json")).count());
        }
        assertFalse(Files.exists(file));
    }

    @Test
    void aFileMovedBeforeACrashIsOnlyRenamedNotMovedAgain() throws IOException {
        // The commands were stored and the file recorded, then the app died before the rename.
        String json = "[" + HAIL + "]";
        write(file, json);
        manager.addMovedFromLegacyFile(List.of(new CustomCommandDefinition(null, "hail_the_station", "Hail", "",
                        "hail the station", List.of(new CustomCommandStep(CustomCommandStep.Type.SPEAK, null, 0,
                        "hello")))),
                sha256(json));

        LegacyCustomCommandMove.Outcome outcome = LegacyCustomCommandMove.run(file);

        assertEquals(LegacyCustomCommandMove.Status.NONE, outcome.status());
        assertEquals(1, manager.all().size(), "moving it again would have parked a second copy");
        assertFalse(Files.exists(file));
        assertTrue(Files.exists(folder.resolve(LegacyCustomCommandMove.MOVED_FILE_NAME)));
    }

    @Test
    void anOlderFileWithoutActionKeysIsKeyedByItsIds() throws IOException {
        // The earliest V1.1 files routed a command by its id; it stays the key so the command keeps working.
        write(file, """
                [{"id": "legacy_command_key", "name": "Legacy", "phrases": "legacy phrase",
                  "steps": [{"type": "SPEAK", "text": "hello"}]}]""");

        LegacyCustomCommandMove.run(file);

        assertEquals(List.of("legacy_command_key"), keys());
    }

    private List<String> keys() {
        return manager.all().stream().map(CustomCommandDefinition::getActionKey).toList();
    }

    private static void write(Path path, String text) throws IOException {
        Files.writeString(path, text, StandardCharsets.UTF_8);
    }

    private static String sha256(String text) {
        try {
            return HexFormat.of().formatHex(
                    MessageDigest.getInstance("SHA-256").digest(text.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }
}
