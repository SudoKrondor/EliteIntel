package elite.intel.ai.brain.vega.model;

import elite.intel.gameapi.gamestate.dtos.GameEvents;
import elite.intel.session.Status;
import elite.intel.session.window.GameWindowFocus;
import elite.intel.session.window.WithoutGame;

import java.util.Objects;

/**
 * Immutable visibility inputs captured once for a commander turn. Exact reflex and reduction derive their candidate
 * sets from this same snapshot, so a live status update cannot split one turn across incompatible game contexts.
 * This is a routing snapshot only; execution is not revalidated against live state.
 *
 * @param gameFocused whether the game's window may have the focus ({@link GameWindowFocus#mayBeFocused}): false
 *                    only when another window is known to have it
 */
public record GameStateSnapshot(long shipStatusFlags, long playerContextFlags, boolean isFighterOut,
                                boolean gameFocused) {

    /** Captures the current process-wide game state in one status-row read, and asks which window has the focus. */
    public static GameStateSnapshot capture() {
        return capture(Status.getInstance(), GameWindowFocus.shared().mayBeFocused());
    }

    /**
     * Captures the visibility fields from the supplied status source, a what-if one included, with the game window
     * taken as focused: a supplied status is about the game's state, not about the desktop.
     */
    public static GameStateSnapshot capture(Status source) {
        return capture(source, true);
    }

    /** Captures the visibility fields from the supplied status source and the given window focus. */
    public static GameStateSnapshot capture(Status source, boolean gameFocused) {
        Status required = Objects.requireNonNull(source, "source");
        GameEvents.StatusEvent status = Objects.requireNonNull(required.getStatus(), "source status");
        return new GameStateSnapshot(status.getFlags(), status.getFlags2(), required.isFighterOut(), gameFocused);
    }

    /**
     * Whether the commander is in the game and its window has the focus - what every command and query but VEGA's
     * own controls waits for ({@link elite.intel.ai.brain.actions.IntelAction#needsGameInFocus}).
     */
    public boolean gameReady() {
        return gameReady(visibilityStatus(), gameFocused);
    }

    /**
     * The one rule behind {@link #gameReady()}, for a caller that holds a status instead of a snapshot. Always true
     * under the developer's switch {@link WithoutGame}.
     */
    public static boolean gameReady(Status status, boolean gameFocused) {
        return WithoutGame.isAllowed() || (gameFocused && status.isInGame());
    }

    /** Builds a detached status view for existing {@code IntelAction.isVisibleForLLM} predicates. */
    public Status visibilityStatus() {
        Status status = Status.detached(shipStatusFlags, playerContextFlags);
        status.setFighterOut(isFighterOut);
        return status;
    }
}
