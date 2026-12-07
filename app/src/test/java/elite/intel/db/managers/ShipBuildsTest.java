package elite.intel.db.managers;

import elite.intel.db.util.Database;
import elite.intel.gameapi.journal.events.dto.shiploadout.ShipLoadOutDto;
import org.jdbi.v3.core.Handle;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class ShipBuildsTest {

    private final ShipLoadoutManager manager = ShipLoadoutManager.getInstance();
    private ShipLoadOutDto saved;

    @BeforeEach
    void keepTheCurrentLoadout() {
        saved = manager.get();
    }

    @AfterEach
    void restore() {
        manager.clear();
        if (saved != null) {
            manager.save(saved);
        }
    }

    @Test
    void everySavedBuildIsKeptUnderItsShip() {
        manager.save(build(901, "Graystreak"));
        manager.save(build(902, "Grayfarmer"));

        Map<Integer, ShipLoadOutDto> builds = manager.builds();

        assertEquals("Graystreak", builds.get(901).getShipName());
        assertEquals("Grayfarmer", builds.get(902).getShipName());
        assertEquals(902, manager.get().getShipId(), "the current loadout is still the newest");
    }

    @Test
    void aNewerBuildReplacesTheShipsOlderOne() {
        manager.save(build(903, "Before"));
        manager.save(build(903, "After"));

        assertEquals("After", manager.builds().get(903).getShipName());
    }

    @Test
    void anEngineeringUpdateReachesTheShipsBuild() {
        manager.save(build(904, "Before"));

        manager.update(loadout -> {
            loadout.setShipName("Crafted");
            return true;
        });

        assertEquals("Crafted", manager.builds().get(904).getShipName());
    }

    /**
     * A save whose build write fails leaves the loadout as it was too: the two are one transaction, so they never
     * disagree. The build's table is moved out of the way to make that write fail.
     */
    @Test
    void aFailedBuildWriteLeavesTheLoadoutAsItWas() {
        manager.save(build(905, "Before"));

        rename("ship_build", "ship_build_away");
        try {
            assertThrows(RuntimeException.class, () -> manager.save(build(905, "Lost")));
        } finally {
            rename("ship_build_away", "ship_build");
        }

        assertEquals("Before", manager.get().getShipName());
        assertEquals("Before", manager.builds().get(905).getShipName());
    }

    private static void rename(String from, String to) {
        try (Handle handle = Database.init()) {
            handle.execute("ALTER TABLE cmdr." + from + " RENAME TO " + to);
        }
    }

    private static ShipLoadOutDto build(int shipId, String name) {
        ShipLoadOutDto build = new ShipLoadOutDto();
        build.setShipId(shipId);
        build.setShipName(name);
        return build;
    }
}
