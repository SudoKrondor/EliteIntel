package elite.intel.bindforge.rules;

import elite.intel.bindforge.io.KeyBindingsParser;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

/**
 * Whether VEGA can press one control on its own, for a feature that runs only with an
 * {@linkplain elite.intel.ai.hands.Bindings.GameCommand#isOptional() optional} control - the honk and its fire trigger.
 * The services' hold leaves such a control out ({@link VegaControls#essential()}), so the feature judges it itself
 * before it presses anything.
 * <p>
 * WHY a clash refuses like a missing key (Krondor, 2026-12-19): the honk <i>holds</i> its trigger until the scan
 * registers, so a chord it shares with Boost or Deploy Hardpoints would do that too - an outcome no one can foresee. Any
 * conflict counts, not only a blocking one: no blocking pair holds a fire trigger, and
 * {@link BindingConflictScanner#pressedBindings} steps around nothing else, so it would press the clashing chord even
 * with a clean Secondary. A missing key costs only the honk.
 */
public enum KeyAccess {
    /** A keyboard key VEGA can press, on a chord in no conflict. */
    PRESSABLE,
    /** No keyboard key VEGA can press: bound to a controller only, or not at all. */
    NO_KEY,
    /** The key VEGA would press is in a conflict with another control - holding it would work that control too. */
    CLASHES;

    /**
     * Each of {@code controls} judged against one binds file, in the order given.
     *
     * @param slots action name → its keyboard Primary/Secondary pair, as {@link KeyBindingsParser#toExecutableSlots}
     *              makes it
     */
    public static Map<String, KeyAccess> of(Map<String, KeyBindingsParser.BindingSlots> slots,
                                            Collection<String> controls) {
        Set<String> asked = new LinkedHashSet<>(controls);
        Map<String, KeyBindingsParser.KeyBinding> pressed = BindingConflictScanner.pressedBindings(slots);
        Set<String> clashing = BindingConflictScanner.clashingOnPressed(slots, asked);
        Map<String, KeyAccess> access = new LinkedHashMap<>();
        for (String control : asked) {
            access.put(control, pressed.get(control) == null ? NO_KEY : clashing.contains(control) ? CLASHES : PRESSABLE);
        }
        return access;
    }

    /** Every one of {@code controls} as {@link #NO_KEY}: no binds file could be read, so there is no key to press. */
    public static Map<String, KeyAccess> unreadable(Collection<String> controls) {
        Map<String, KeyAccess> access = new LinkedHashMap<>();
        controls.forEach(control -> access.put(control, NO_KEY));
        return access;
    }
}
