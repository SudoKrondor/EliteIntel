package elite.intel.ai.hands;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** The fire control each honk trigger setting names - the honk, the voice command and the ship settings all read it. */
class BindingsHonkTriggerTest {

    @Test
    void eachTriggerTheShipSettingsOfferNamesItsFireControl() {
        assertEquals(List.of("PrimaryFire", "SecondaryFire"),
                Bindings.HONK_TRIGGERS.stream().map(Bindings::honkFireBinding).toList());
    }

    /** The column is NOT NULL DEFAULT 1 and only the ship settings write it, so any other value is a bug. */
    @Test
    void aTriggerTheShipSettingsDoNotOfferIsRefused() {
        assertThrows(IllegalArgumentException.class, () -> Bindings.honkFireBinding(0));
        assertThrows(IllegalArgumentException.class, () -> Bindings.honkFireBinding(3));
    }
}
