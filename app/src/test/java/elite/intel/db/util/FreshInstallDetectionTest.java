package elite.intel.db.util;

import org.jdbi.v3.core.Handle;
import org.jdbi.v3.core.Jdbi;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static elite.intel.db.util.MigrationScripts.run;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * What {@link Database#isNewThisStart()} is read from: whether the shared file held a table before this start migrated
 * it. Only a fresh install has none, and only a fresh install is owed the first-run wizard (docs/FIRST_RUN_WIZARD.md,
 * <em>Fresh install only</em>).
 */
class FreshInstallDetectionTest {

    @Test
    void aDatabaseWithNoTableIsAFreshInstall() {
        try (Handle handle = Jdbi.create("jdbc:sqlite::memory:").open()) {
            assertTrue(Database.hasNoTables(handle));
        }
    }

    /** An upgrade, a reinstall or a restored backup brings its tables with it, the wizard's own among them. */
    @Test
    void aDatabaseWithATableIsNot() throws IOException {
        try (Handle handle = Jdbi.create("jdbc:sqlite::memory:").open()) {
            run(handle, "20001__first_run_wizard.sql");

            assertFalse(Database.hasNoTables(handle));
        }
    }

    /** An index or a view alone is not an install's data: only tables count. */
    @Test
    void onlyTablesCount() {
        try (Handle handle = Jdbi.create("jdbc:sqlite::memory:").open()) {
            handle.execute("CREATE VIEW only_a_view AS SELECT 1");

            assertTrue(Database.hasNoTables(handle));
        }
    }
}
