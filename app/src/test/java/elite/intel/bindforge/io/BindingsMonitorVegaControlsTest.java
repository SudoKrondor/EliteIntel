package elite.intel.bindforge.io;

import elite.intel.bindforge.rules.VegaControls;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Which of VEGA's controls it can run without: the fire triggers, which only the honk presses - unless a custom command
 * presses one, which makes it essential like every other custom command's control (Krondor, 2026-12-19). The one place
 * that reads the custom commands' controls; everything that judges a file is handed what this returns.
 */
class BindingsMonitorVegaControlsTest {

    @AfterEach
    void forgetCustomCommands() {
        BindingsMonitor.useCustomCommandControls(Set.of());
    }

    @Test
    void theFireTriggersAreOptional() {
        VegaControls controls = BindingsMonitor.vegaControls();

        assertEquals(Set.of("PrimaryFire", "SecondaryFire"), controls.optional());
        assertTrue(controls.required().containsAll(controls.optional()), "an optional control VEGA does not press");
        assertFalse(controls.essential().contains("PrimaryFire"));
    }

    @Test
    void aFireTriggerACustomCommandPressesIsEssential() {
        BindingsMonitor.useCustomCommandControls(Set.of("SecondaryFire", "FriendsMenu"));

        VegaControls controls = BindingsMonitor.vegaControls();

        assertEquals(Set.of("PrimaryFire"), controls.optional());
        assertTrue(controls.essential().containsAll(Set.of("SecondaryFire", "FriendsMenu")));
        assertEquals(controls.required(), BindingsMonitor.requiredControls());
    }
}
