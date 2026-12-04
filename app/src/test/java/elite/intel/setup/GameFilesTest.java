package elite.intel.setup;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GameFilesTest {

    @TempDir
    Path home;

    /** A new player before the game ever ran: neither folder is there. */
    @Test
    void neitherFolderYet() {
        GameFiles files = GameFiles.look(home.resolve("journal"), home.resolve("bindings"));

        assertEquals(new GameFiles(false, false), files);
        assertFalse(files.allReady());
    }

    /** The game was started once: the splash screen wrote the first journal. */
    @Test
    void oneJournalIsEnough() throws IOException {
        Path journal = Files.createDirectories(home.resolve("journal"));
        Files.createFile(journal.resolve("Journal.2026-12-03T153919.01.log"));
        Path bindings = Files.createDirectories(home.resolve("bindings"));

        assertTrue(GameFiles.look(journal, bindings).allReady());
    }

    @Test
    void aFolderWithoutAJournalIsNotReady() throws IOException {
        Path journal = Files.createDirectories(home.resolve("journal"));
        Files.createFile(journal.resolve("Status.json"));

        assertFalse(GameFiles.look(journal, home).journalReady());
    }

    /** The bindings folder needs no binds file, only to be there. */
    @Test
    void anEmptyBindingsFolderIsThere() throws IOException {
        Path bindings = Files.createDirectories(home.resolve("bindings"));

        assertTrue(GameFiles.look(home, bindings).bindingsThere());
    }
}
