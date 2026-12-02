package elite.intel.db.managers;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The HUD overlay's auto-hide settings survive a save of the shared {@code global_settings} row, which is written
 * whole: a column missing from the save would be reset each time any other setting changed.
 */
class HudAutoHideSettingsTest {

    private final GlobalSettingsManager settings = GlobalSettingsManager.getInstance();

    @AfterEach
    void backToTheMigrationDefaults() {
        settings.setHudHideInMap(false);
        settings.setHudHideInStationServices(false);
        settings.setHudHideWhenGameUnfocused(false);
    }

    @Test
    void eachSettingIsStoredAndSurvivesTheOthersBeingWritten() {
        settings.setHudHideInMap(true);
        settings.setHudHideInStationServices(true);
        settings.setHudHideWhenGameUnfocused(true);
        settings.setAutoGearUpOnTakeOff(settings.getAutoGearUpOnTakeOff());

        assertTrue(settings.getHudHideInMap());
        assertTrue(settings.getHudHideInStationServices());
        assertTrue(settings.getHudHideWhenGameUnfocused());

        settings.setHudHideInStationServices(false);
        assertTrue(settings.getHudHideInMap());
        assertFalse(settings.getHudHideInStationServices());
        assertTrue(settings.getHudHideWhenGameUnfocused());
    }
}
