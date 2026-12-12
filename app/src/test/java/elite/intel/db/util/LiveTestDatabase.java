package elite.intel.db.util;

import elite.intel.io.FileTrees;
import elite.intel.util.AppPaths;
import org.jdbi.v3.core.Handle;
import org.jdbi.v3.core.Jdbi;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

/**
 * Points a local-integration run at a snapshot of the developer's own databases, taken once per JVM.
 * <p>
 * WHY a snapshot rather than the real files: the live suites need the real settings (the saved model, the API
 * keys, the journal folder), but they also stage state the commander never had - a construction site, a position at
 * a catalogued body, a Powerplay pledge - and change the language and push-to-talk setting. Written into the real
 * files, a run stopped from the IDE left that behind in the commander's own data. The snapshot also keeps a running
 * Elite Intel out of the run: its Status.json reader writes the real files, so it no longer overwrites the game state
 * a test set, and two runs at once no longer share one language setting.
 * <p>
 * Must run before anything opens {@link Database}: its location is read once, when the class loads.
 * {@link #useSnapshot()} checks that it was in time and fails rather than let a run write the real files.
 */
public final class LiveTestDatabase {

    private static final String SHARED_URL_PROPERTY = "elite.intel.db.url";
    private static final String COMMANDER_URL_PROPERTY = "elite.intel.db.commander.url";
    private static final String SHARED_FILE = "database.db";

    /** The snapshot folder once taken; null before. */
    private static Path snapshot;

    private LiveTestDatabase() {
    }

    /**
     * Copies every database file into a temporary folder, points {@link Database} at the copies and opens it;
     * the folder is deleted when the JVM exits. Does nothing the second time, nor when the run already names a
     * database of its own (the unit-test tasks' in-memory one).
     *
     * @throws IllegalStateException when {@link Database} was opened on the real files before this ran
     */
    public static synchronized void useSnapshot() throws IOException {
        if (snapshot != null) return;
        if (System.getProperty(SHARED_URL_PROPERTY) != null) return;
        Path folder = Files.createTempDirectory("elite-intel-live-test-db");
        Runtime.getRuntime().addShutdownHook(new Thread(() -> deleteQuietly(folder), "live-test-db-cleanup"));
        copyDatabases(AppPaths.getDatabasePath().getParent(), folder);
        System.setProperty(SHARED_URL_PROPERTY, "jdbc:sqlite:" + folder.resolve(SHARED_FILE) + Database.CONNECTION_OPTIONS);
        System.setProperty(COMMANDER_URL_PROPERTY, folder.resolve("cmdr_{fid}.db").toString());
        snapshot = folder;
        requireOpenedOnSnapshot(folder.resolve(SHARED_FILE));
    }

    /**
     * Copies with {@code VACUUM INTO}, as the app's own backup does: the files run in WAL mode, so a plain file
     * copy can miss recent writes or catch a page half-way while Elite Intel is running.
     */
    private static void copyDatabases(Path from, Path to) throws IOException {
        List<Path> databases;
        try (Stream<Path> files = Files.list(from)) {
            databases = files.filter(f -> Files.isRegularFile(f) && f.getFileName().toString().endsWith(".db"))
                    .sorted()
                    .toList();
        }
        for (Path database : databases) {
            Path copy = to.resolve(database.getFileName().toString());
            Jdbi.create("jdbc:sqlite:" + database + "?busy_timeout=5000").useHandle(h ->
                    h.execute("VACUUM INTO '" + copy.toString().replace("'", "''") + "'"));
        }
    }

    private static void requireOpenedOnSnapshot(Path expected) throws IOException {
        String opened;
        try (Handle handle = Database.init()) {
            opened = handle.createQuery("SELECT file FROM pragma_database_list WHERE name = 'main'")
                    .mapTo(String.class)
                    .one();
        }
        if (!Files.isSameFile(Path.of(opened), expected)) {
            throw new IllegalStateException("The database was opened on " + opened + " before the live test took its "
                    + "snapshot; call LiveTestDatabase.useSnapshot() before anything touches Database");
        }
    }

    private static void deleteQuietly(Path folder) {
        try {
            FileTrees.delete(folder);
        } catch (IOException e) {
            System.out.println("Live test database snapshot not deleted: " + folder + " (" + e.getMessage() + ")");
        }
    }
}
