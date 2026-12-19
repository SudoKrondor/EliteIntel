package elite.intel.bindforge.io;

import elite.intel.bindforge.io.KeyBindingsParser.BindingSlots;
import elite.intel.bindforge.rules.KeyAccess;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.fail;

/**
 * Where the honk's key lookup reads the binds file: the services' snapshot while they run - the file the game uses, as
 * last parsed - else the disk, with an unreadable file read as no key at all (Krondor, 2026-12-19).
 */
class BindingsMonitorKeyAccessTest {

    private static final String FIRE = "PrimaryFire";

    @Test
    void theSnapshotIsReadWhileTheServicesRun() {
        Map<String, KeyAccess> access = BindingsMonitor.keyAccess(withFireOn("Key_Space"),
                () -> fail("the disk was read while a snapshot was there"), List.of(FIRE));

        assertEquals(Map.of(FIRE, KeyAccess.PRESSABLE), access);
    }

    /** The snapshot wins even when the disk says otherwise: the game reads the file the services last parsed. */
    @Test
    void theSnapshotWinsOverTheDisk() {
        Map<String, KeyAccess> access = BindingsMonitor.keyAccess(Map.of(), () -> withFireOn("Key_Space"),
                List.of(FIRE));

        assertEquals(Map.of(FIRE, KeyAccess.NO_KEY), access);
    }

    @Test
    void theDiskIsReadWithNoSnapshot() {
        Map<String, KeyAccess> access = BindingsMonitor.keyAccess(null, () -> withFireOn("Key_Space"), List.of(FIRE));

        assertEquals(Map.of(FIRE, KeyAccess.PRESSABLE), access);
    }

    @Test
    void aFileThatCannotBeReadIsNoKey() {
        Map<String, KeyAccess> access = BindingsMonitor.keyAccess(null, () -> {
            throw new IOException("no binds file");
        }, List.of(FIRE, "SecondaryFire"));

        assertEquals(Map.of(FIRE, KeyAccess.NO_KEY, "SecondaryFire", KeyAccess.NO_KEY), access);
    }

    private static Map<String, BindingSlots> withFireOn(String key) {
        return Map.of(FIRE, new BindingSlots(KeyBindingsParser.getInstance().new KeyBinding(key, new String[0], false),
                null));
    }
}
