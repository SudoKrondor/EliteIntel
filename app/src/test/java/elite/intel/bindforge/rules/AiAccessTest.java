package elite.intel.bindforge.rules;

import elite.intel.bindforge.io.KeyBindingsParser.BindingSlotType;
import elite.intel.bindforge.io.KeyBindingsParser.ReadOnlyBindingSlot;
import elite.intel.bindforge.io.KeyBindingsParser.ReadOnlyBindingSlots;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class AiAccessTest {

    private static final String LANDING_GEAR = "LandingGearToggle";
    private final AiAccess access = new AiAccess(new VegaControls(Set.of(LANDING_GEAR), Set.of()));

    @Test
    void aControlVegaNeverPressesIsNotJudgedWhateverItIsBoundTo() {
        assertEquals(AiAccess.State.NOT_USED, access.stateOf("HMD_Reset", slots(stick("Joy_3"), empty())));
        assertEquals(AiAccess.State.NOT_USED, access.stateOf("HMD_Reset", slots(empty(), empty())));
    }

    @Test
    void aKeyboardKeyInEitherSlotIsEnough() {
        assertEquals(AiAccess.State.READY, access.stateOf(LANDING_GEAR, slots(keyboard("Key_L"), empty())));
        assertEquals(AiAccess.State.READY, access.stateOf(LANDING_GEAR, slots(stick("Joy_6"), keyboard("Key_L"))));
    }

    @Test
    void aControlOnlyOnAStickIsOneVegaCannotPress() {
        assertEquals(AiAccess.State.CANT_PRESS, access.stateOf(LANDING_GEAR, slots(stick("Joy_6"), empty())));
    }

    @Test
    void aControlWithNothingBoundNeedsAKey() {
        assertEquals(AiAccess.State.NOT_BOUND, access.stateOf(LANDING_GEAR, slots(empty(), empty())));
        assertEquals(AiAccess.State.NOT_BOUND, access.stateOf(LANDING_GEAR, null));
    }

    /**
     * The fire triggers only honk, and many commanders keep them on a stick and a mouse: shown as the honk being off,
     * not as something VEGA needs (Krondor, 2026-12-19).
     */
    @Test
    void aFireTriggerWithNoKeyIsOnlyTheHonkOff() {
        AiAccess withFire = new AiAccess(new VegaControls(Set.of(LANDING_GEAR, "PrimaryFire"), Set.of("PrimaryFire")));

        assertEquals(AiAccess.State.OPTIONAL_NO_KEY, withFire.stateOf("PrimaryFire", slots(stick("Mouse_1"), stick("Joy_1"))));
        assertEquals(AiAccess.State.OPTIONAL_NO_KEY, withFire.stateOf("PrimaryFire", slots(empty(), empty())));
        assertEquals(AiAccess.State.READY, withFire.stateOf("PrimaryFire", slots(stick("Mouse_1"), keyboard("Key_Space"))));
    }

    /**
     * A fire trigger that is not optional - one a custom command presses ({@code BindingsMonitor.vegaControls}) - is
     * judged like that command's other controls: on a stick only, VEGA cannot press it, and the column says so rather
     * than "only for the honk" (Krondor, 2026-12-19).
     */
    @Test
    void aFireTriggerThatIsNotOptionalNeedsAKey() {
        AiAccess withFire = new AiAccess(new VegaControls(Set.of(LANDING_GEAR, "PrimaryFire", "SecondaryFire"),
                Set.of("SecondaryFire")));

        assertEquals(AiAccess.State.CANT_PRESS, withFire.stateOf("PrimaryFire", slots(stick("Mouse_1"), empty())));
        assertEquals(AiAccess.State.NOT_BOUND, withFire.stateOf("PrimaryFire", slots(empty(), empty())));
        assertEquals(AiAccess.State.OPTIONAL_NO_KEY, withFire.stateOf("SecondaryFire", slots(empty(), empty())));
    }

    @Test
    void bothSlotsTakenOnlyWhenNeitherIsFree() {
        assertTrue(AiAccess.bothSlotsTaken(slots(stick("Joy_6"), stick("Joy_7"))));
        assertFalse(AiAccess.bothSlotsTaken(slots(stick("Joy_6"), empty())));
        assertFalse(AiAccess.bothSlotsTaken(null));
    }

    private static ReadOnlyBindingSlots slots(ReadOnlyBindingSlot primary, ReadOnlyBindingSlot secondary) {
        return new ReadOnlyBindingSlots(primary, secondary);
    }

    private static ReadOnlyBindingSlot keyboard(String key) {
        return new ReadOnlyBindingSlot("Keyboard", key, null, null, false, BindingSlotType.PRIMARY, true, true);
    }

    private static ReadOnlyBindingSlot stick(String key) {
        return new ReadOnlyBindingSlot("VKB-Stick", key, null, null, false, BindingSlotType.PRIMARY, false, false);
    }

    private static ReadOnlyBindingSlot empty() {
        return new ReadOnlyBindingSlot("{NoDevice}", "", null, null, false, BindingSlotType.SECONDARY, false, true);
    }
}
