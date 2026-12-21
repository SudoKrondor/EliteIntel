package elite.intel.bindforge.rules;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * The controls VEGA presses, taken at one moment: every one of them, which auto-assign fills, and the ones among them
 * VEGA can run without - the fire triggers, which only the honk presses, unless a custom command presses one too
 * (Krondor, 2026-12-19). The hold, the startup missing-binding check, the first-run screen and the Anomalies tab judge
 * the rest, {@link #essential()}.
 * <p>
 * WHY one value handed in, never read where it is judged: the custom-command half changes while the app runs, so a
 * judgement that looked it up twice could see two different sets. {@code BindingsMonitor.vegaControls()} makes it
 * from one read.
 *
 * @param required every control VEGA presses, in the order a judgement reports them
 * @param optional the ones of {@code required} VEGA can run without
 */
public record VegaControls(Set<String> required, Set<String> optional) {

    public VegaControls {
        required = Collections.unmodifiableSet(new LinkedHashSet<>(required));
        optional = Set.copyOf(optional);
        if (!required.containsAll(optional)) {
            throw new IllegalArgumentException("Optional controls VEGA does not press: " + optional + " not all in "
                    + required);
        }
    }

    /** {@link #required()} without the optional controls, in the same order: the ones VEGA cannot run without. */
    public Set<String> essential() {
        Set<String> essential = new LinkedHashSet<>(required);
        essential.removeAll(optional);
        return Collections.unmodifiableSet(essential);
    }

    /** Whether VEGA presses {@code control} only for a feature it can run without. */
    public boolean isOptional(String control) {
        return optional.contains(control);
    }
}
