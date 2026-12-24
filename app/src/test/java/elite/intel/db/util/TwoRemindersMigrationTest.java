package elite.intel.db.util;

import org.jdbi.v3.core.Handle;
import org.jdbi.v3.core.Jdbi;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * One stored reminder becomes two: the errand stays in row 1, the commander's own moves to row 2.
 */
class TwoRemindersMigrationTest {

    @Test
    void aReminderWithNoSystemIsTheCommandersOwnAndMoves() throws IOException {
        try (Handle handle = migrated(null)) {
            assertEquals(2, id(handle));
        }
    }

    @Test
    void anErrandStaysAndIsNotATradesOwn() throws IOException {
        try (Handle handle = migrated("Alioth")) {
            assertEquals(1, id(handle));
            assertEquals(0, handle.select("SELECT fromTrade FROM destination_reminder").mapTo(Integer.class).one());
        }
    }

    private static Handle migrated(String starSystem) throws IOException {
        Handle handle = Jdbi.create("jdbc:sqlite::memory:").open();
        handle.execute("CREATE TABLE destination_reminder (id INTEGER PRIMARY KEY AUTOINCREMENT, starSystem TEXT, "
                + "reminder TEXT, stationName TEXT, contact TEXT)");
        handle.execute("INSERT INTO destination_reminder (id, starSystem, reminder) VALUES (1, ?, 'buy limpets')", starSystem);
        MigrationScripts.run(handle, "commander/20004__two_reminders.sql");
        return handle;
    }

    private static int id(Handle handle) {
        return handle.select("SELECT id FROM destination_reminder").mapTo(Integer.class).one();
    }
}
