package elite.intel.ui.event;

/**
 * Asks {@code AppController} to read VEGA's controls again while it holds the services back for them - the BindForge
 * tab came on screen, where the commander may be back from fixing them in the game. Does nothing while the services
 * are not held.
 */
public record VegaControlsCheckEvent() {
}
