package elite.intel.setup;

import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Whether the game's two folders are ready for Elite-Intel (docs/FIRST_RUN_WIZARD.md, screen 3). Unlike the startup
 * checks it says nothing out loud: the wizard shows the answer.
 *
 * @param journalReady   the journal folder holds a journal - the game writes the first one at its splash screen
 *                       (checked 2026-12-03), before any other file, so {@code Status.json} is not waited for
 * @param bindingsThere  the bindings folder exists; it may hold no binds file yet, and need not, for setup to go on
 */
public record GameFiles(boolean journalReady, boolean bindingsThere) {

    /** Looks at both folders. Touches the disk. */
    public static GameFiles look(Path journalFolder, Path bindingsFolder) {
        return new GameFiles(SetupCheck.hasJournalFiles(journalFolder),
                bindingsFolder != null && Files.isDirectory(bindingsFolder));
    }

    public boolean allReady() {
        return journalReady && bindingsThere;
    }
}
