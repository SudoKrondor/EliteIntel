package elite.intel.session.window;

import org.junit.jupiter.api.Test;

import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

/**
 * Which window is the game's, on X11 (FrameShift Command's rule) and on Windows.
 */
class GameWindowRecognitionTest {

    private static final Supplier<String> NOT_ASKED = () -> fail("process read needlessly");

    @Test
    void theGamesOwnClassIsEnough() {
        assertTrue(X11GameWindowFocus.isGameWindow("EliteDangerous64.exe", "elitedangerous64.exe", "", NOT_ASKED));
        assertTrue(X11GameWindowFocus.isGameWindow("", "EliteDangerous64", "", NOT_ASKED));
    }

    @Test
    void theSteamClassNeedsTheGamesTitleBecauseTheLauncherSharesIt() {
        assertTrue(X11GameWindowFocus.isGameWindow("steam_app_359320", "steam_app_359320",
                "Elite - Dangerous (CLIENT)", NOT_ASKED));
        assertFalse(X11GameWindowFocus.isGameWindow("steam_app_359320", "steam_app_359320",
                "Elite Launcher", NOT_ASKED));
    }

    @Test
    void otherwiseTheProcessNameConfirmsTheTitleEvenCutTo15Characters() {
        assertTrue(X11GameWindowFocus.isGameWindow("Wine", "wine", "Elite - Dangerous (CLIENT)",
                () -> "EliteDangerous6"));
        assertFalse(X11GameWindowFocus.isGameWindow("Wine", "wine", "Elite - Dangerous (CLIENT)",
                () -> "firefox"));
    }

    @Test
    void anotherWindowIsNotTheGame() {
        assertFalse(X11GameWindowFocus.isGameWindow("jetbrains-idea", "jetbrains-idea", "EliteIntel", NOT_ASKED));
        assertFalse(X11GameWindowFocus.isGameWindow(null, null, null, NOT_ASKED));
    }

    @Test
    void onWindowsTheExecutableNamesTheGame() {
        assertTrue(WindowsGameWindowFocus.isGameExecutable(
                "C:\\Program Files (x86)\\Steam\\steamapps\\common\\Elite Dangerous\\Products\\elite-dangerous-odyssey-64\\EliteDangerous64.exe"));
        assertFalse(WindowsGameWindowFocus.isGameExecutable("C:\\Games\\EDLaunch.exe"));
        assertFalse(WindowsGameWindowFocus.isGameExecutable("C:\\Program Files\\EliteIntel\\elite_intel.exe"));
    }
}
