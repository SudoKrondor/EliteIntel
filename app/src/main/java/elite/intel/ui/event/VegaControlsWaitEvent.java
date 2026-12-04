package elite.intel.ui.event;

/**
 * Whether Elite-Intel is holding its services back because VEGA's controls are not set - missing, or on a chord in a
 * blocking conflict ({@code bindforge.rules.VegaControlsReadiness}). While {@code waiting}, the main window shows
 * BindForge and says why; once APPLY sorts the controls the services start and this comes again with {@code false}.
 * Published by {@code AppController}, on whichever thread decided it.
 */
public record VegaControlsWaitEvent(boolean waiting) {
}
