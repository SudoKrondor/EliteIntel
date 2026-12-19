package elite.intel.bindforge.rules;

import elite.intel.bindforge.io.KeyBindingsParser;
import elite.intel.bindforge.io.KeyBindingsParser.BindingSlots;
import elite.intel.bindforge.io.KeyBindingsParser.KeyBinding;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Whether the honk may press its fire trigger: a key, and one in no clash - the honk holds the trigger until the scan
 * registers, so a shared chord would hold the other control too (Krondor, 2026-12-19).
 */
class KeyAccessTest {

    private static final String FIRE = "PrimaryFire";
    private static final String BOOST = "UseBoostJuice";

    @Test
    void aCleanKeyIsPressable() {
        Map<String, BindingSlots> slots = new HashMap<>();
        slots.put(FIRE, new BindingSlots(key("Key_Space"), null));

        assertEquals(KeyAccess.PRESSABLE, KeyAccess.of(slots, List.of(FIRE)).get(FIRE));
    }

    @Test
    void noKeyIsNoKey() {
        assertEquals(KeyAccess.NO_KEY, KeyAccess.of(new HashMap<>(), List.of(FIRE)).get(FIRE));
    }

    /** The only slot shares its chord with Boost: holding it to honk would boost too. */
    @Test
    void aClashOnTheOnlySlotRefuses() {
        Map<String, BindingSlots> slots = new HashMap<>();
        slots.put(FIRE, new BindingSlots(key("Key_Tab"), null));
        slots.put(BOOST, new BindingSlots(key("Key_Tab"), null));

        assertEquals(KeyAccess.CLASHES, KeyAccess.of(slots, List.of(FIRE)).get(FIRE));
    }

    /**
     * {@link BindingConflictScanner#pressedBindings} steps around a blocking clash only, and Fire with Boost is not one:
     * it presses the clashing Primary, so a clean Secondary does not make the honk safe.
     */
    @Test
    void aClashOnThePrimaryRefusesEvenWithACleanSecondary() {
        Map<String, BindingSlots> slots = new HashMap<>();
        slots.put(FIRE, new BindingSlots(key("Key_Tab"), key("Key_Space")));
        slots.put(BOOST, new BindingSlots(key("Key_Tab"), null));

        assertEquals(KeyAccess.CLASHES, KeyAccess.of(slots, List.of(FIRE)).get(FIRE));
    }

    /** A clash on the slot VEGA does not press costs the commander's hand, not the honk. */
    @Test
    void aClashOnTheSecondaryAloneIsPressable() {
        Map<String, BindingSlots> slots = new HashMap<>();
        slots.put(FIRE, new BindingSlots(key("Key_Space"), key("Key_Tab")));
        slots.put(BOOST, new BindingSlots(key("Key_Tab"), null));

        assertEquals(KeyAccess.PRESSABLE, KeyAccess.of(slots, List.of(FIRE)).get(FIRE));
    }

    @Test
    void eachControlIsJudgedOnItsOwn() {
        Map<String, BindingSlots> slots = new HashMap<>();
        slots.put(FIRE, new BindingSlots(key("Key_Tab"), null));
        slots.put(BOOST, new BindingSlots(key("Key_Tab"), null));

        Map<String, KeyAccess> access = KeyAccess.of(slots, List.of(FIRE, "SecondaryFire"));

        assertEquals(KeyAccess.CLASHES, access.get(FIRE));
        assertEquals(KeyAccess.NO_KEY, access.get("SecondaryFire"));
    }

    @Test
    void noFileMeansNoKey() {
        assertEquals(Map.of(FIRE, KeyAccess.NO_KEY), KeyAccess.unreadable(List.of(FIRE)));
    }

    private static KeyBinding key(String key) {
        return KeyBindingsParser.getInstance().new KeyBinding(key, new String[0], false);
    }
}
