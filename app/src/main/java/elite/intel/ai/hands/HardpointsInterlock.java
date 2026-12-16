package elite.intel.ai.hands;

import elite.intel.ai.hands.events.GameInputStep;

import static elite.intel.ai.hands.Bindings.GameCommand.BINDING_HARDPOINTS_TOGGLE;

/**
 * The one keystroke the app never sends inside a station's no-fire zone: the hardpoints toggle while the
 * hardpoints are stowed. Station security destroys a ship that runs its weapons out there, and a misheard
 * command ("estrai il carrello" taken for "estrai le armi") is enough to do it.
 * <p>
 * Checked here, under every caller, rather than in the deploy command alone: a custom command or any future
 * sequence that presses the toggle reaches the game through the same executor. Retracting stays allowed - a
 * toggle with the hardpoints out stows them, which is what the station wants.
 */
final class HardpointsInterlock {

    private HardpointsInterlock() {
    }

    /**
     * True when this step would run the hardpoints out inside a no-fire zone and must not be sent.
     * A release ({@code BINDING_UP}) is never blocked: it presses nothing, and a held key must be let go.
     */
    static boolean blocks(GameInputStep step, boolean hardpointsDeployed, boolean insideNoFireZone) {
        if (!insideNoFireZone || hardpointsDeployed) return false;
        if (!BINDING_HARDPOINTS_TOGGLE.getGameBinding().equals(step.getBindingId())) return false;
        return switch (step.getType()) {
            case BINDING_TAP, BINDING_FORCED_TAP, BINDING_HOLD, BINDING_DOWN -> true;
            default -> false;
        };
    }
}
