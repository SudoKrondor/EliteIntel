package elite.intel.session.window;

import elite.intel.ai.brain.vega.model.GameStateSnapshot;
import elite.intel.session.PlayerSituation;
import elite.intel.session.Status;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The developer's switch that lets commands run without the game. */
class WithoutGameTest {

    private static final Status IN_GAME = Status.detached(PlayerSituation.IN_SHIP_DEEP_SPACE);
    private static final Status GAME_CLOSED = Status.detached(0, 0);

    @AfterEach
    void switchOff() {
        System.clearProperty(WithoutGame.PROPERTY);
    }

    @Test
    void offByDefaultTheGameMustBeLoadedAndFocusedAndNoKeyIsDropped() {
        assertFalse(GameStateSnapshot.capture(GAME_CLOSED, true).gameReady());
        assertFalse(GameStateSnapshot.capture(IN_GAME, false).gameReady());
        assertFalse(WithoutGame.blocksKeys(), "a commander's keys are never dropped");
    }

    @Test
    void onNeitherTheGameNorItsFocusIsNeeded() {
        System.setProperty(WithoutGame.PROPERTY, "true");

        assertTrue(GameStateSnapshot.capture(GAME_CLOSED, false).gameReady());
    }

    @Test
    void onKeysReachOnlyAGameKnownToHaveTheFocus() {
        System.setProperty(WithoutGame.PROPERTY, "true");

        // The suite is headless, so the shared focus cannot tell which window has it.
        assertTrue(WithoutGame.blocksKeys());
        assertTrue(WithoutGame.blocksKeys(GameWindowFocus.State.UNKNOWN));
        assertTrue(WithoutGame.blocksKeys(GameWindowFocus.State.ELSEWHERE));
        assertFalse(WithoutGame.blocksKeys(GameWindowFocus.State.GAME));
    }
}
