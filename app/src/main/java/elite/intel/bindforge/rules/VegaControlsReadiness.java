package elite.intel.bindforge.rules;

import elite.intel.bindforge.io.KeyBindingsParser;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Whether VEGA can drive the game with a binds file: every control it presses has a keyboard binding, and none it
 * presses sits on a chord in a blocking conflict (Krondor, 2026-12-03). Only those two count - any other anomaly in
 * the file costs the commander's hand, not the assistant. While a file is not ready, Elite-Intel does not start its
 * services at launch and opens on BindForge instead ({@code AppController}).
 *
 * @param readable whether a binds file could be read at all - with none, nothing VEGA presses is bound
 * @param missing  the controls VEGA presses that have no keyboard binding, in the order {@code required} gave
 * @param blocking the blocking conflicts on a chord VEGA presses - {@link BindingConflictScanner#blockingOnPressed}
 */
public record VegaControlsReadiness(boolean readable, List<String> missing,
                                    List<BindingConflictScanner.Conflict> blocking) {

    public VegaControlsReadiness {
        missing = List.copyOf(missing);
        blocking = List.copyOf(blocking);
    }

    /** No binds file could be read: nothing VEGA presses is bound. */
    public static final VegaControlsReadiness UNREADABLE = new VegaControlsReadiness(false, List.of(), List.of());

    /**
     * @param slots    action name → its keyboard Primary/Secondary pair, as {@link KeyBindingsParser#toExecutableSlots}
     *                 makes it
     * @param required the controls VEGA presses
     */
    public static VegaControlsReadiness of(Map<String, KeyBindingsParser.BindingSlots> slots, Set<String> required) {
        Map<String, KeyBindingsParser.KeyBinding> pressed = BindingConflictScanner.pressedBindings(slots);
        List<String> missing = required.stream().filter(control -> pressed.get(control) == null).toList();
        return new VegaControlsReadiness(true, missing, BindingConflictScanner.blockingOnPressed(slots, required));
    }

    public boolean ready() {
        return readable && missing.isEmpty() && blocking.isEmpty();
    }
}
