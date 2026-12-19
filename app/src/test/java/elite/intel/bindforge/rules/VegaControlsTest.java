package elite.intel.bindforge.rules;

import org.junit.jupiter.api.Test;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class VegaControlsTest {

    /** The essential controls keep the order given, since a readiness reports its missing ones in that order. */
    @Test
    void theEssentialOnesAreTheRestInTheOrderGiven() {
        Set<String> required = new LinkedHashSet<>(List.of("UI_Up", "PrimaryFire", "UI_Select", "SecondaryFire"));

        VegaControls controls = new VegaControls(required, Set.of("PrimaryFire", "SecondaryFire"));

        assertEquals(List.of("UI_Up", "UI_Select"), List.copyOf(controls.essential()));
        assertTrue(controls.isOptional("PrimaryFire"));
        assertFalse(controls.isOptional("UI_Up"));
    }

    /** Optional means "VEGA presses it but can do without": a control it never presses cannot be one. */
    @Test
    void anOptionalControlVegaDoesNotPressIsRefused() {
        assertThrows(IllegalArgumentException.class,
                () -> new VegaControls(Set.of("UI_Up"), Set.of("PrimaryFire")));
    }
}
