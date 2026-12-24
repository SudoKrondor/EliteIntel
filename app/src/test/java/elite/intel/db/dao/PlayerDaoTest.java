package elite.intel.db.dao;

import elite.intel.db.util.Database;
import elite.intel.session.PlayerSession;
import org.jdbi.v3.core.Handle;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * V2.0 still shows two announcement switches this version dropped, and a tester moves one database between the two.
 */
class PlayerDaoTest {

    @AfterEach
    void restoreDefaults() {
        setRetiredSwitches(1, 0);
    }

    @Test
    void savingLeavesTheSwitchesOnlyV20ReadsAsTheyWere() {
        setRetiredSwitches(0, 1);
        PlayerSession session = PlayerSession.getInstance();
        boolean mining = session.isMiningAnnouncementOn();

        session.setMiningAnnouncementOn(!mining);

        assertEquals(!mining, session.isMiningAnnouncementOn());
        assertEquals("0|1", retiredSwitches());
        session.setMiningAnnouncementOn(mining);
    }

    private static void setRetiredSwitches(int navigation, int radar) {
        try (Handle handle = Database.init()) {
            handle.execute("UPDATE user_preferences SET is_navigation_announcement_on = ?, radarAnnouncementOn = ?",
                    navigation, radar);
        }
    }

    private static String retiredSwitches() {
        try (Handle handle = Database.init()) {
            return handle.createQuery(
                            "SELECT is_navigation_announcement_on || '|' || radarAnnouncementOn FROM user_preferences")
                    .mapTo(String.class).one();
        }
    }
}
