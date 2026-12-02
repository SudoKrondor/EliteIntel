package elite.intel.ui.overlay;

import com.sun.jna.platform.win32.Kernel32;
import com.sun.jna.platform.win32.User32;
import com.sun.jna.platform.win32.WinDef;
import com.sun.jna.platform.win32.WinNT;
import com.sun.jna.ptr.IntByReference;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.Locale;

/**
 * The game has the focus when the foreground window belongs to {@code EliteDangerous64.exe}, the test FrameShift
 * Command's HUD uses. The process is looked up once per foreground process rather than on every poll.
 */
final class WindowsGameWindowFocus implements GameWindowFocus {

    private static final Logger log = LogManager.getLogger(WindowsGameWindowFocus.class);
    private static final int PROCESS_QUERY_LIMITED_INFORMATION = 0x1000;
    private static final String GAME_EXECUTABLE = "elitedangerous64.exe";

    private boolean broken;
    private int lastPid = -1;
    private boolean lastWasGame;

    @Override
    public synchronized State current() {
        if (broken) return State.UNKNOWN;
        try {
            WinDef.HWND foreground = User32.INSTANCE.GetForegroundWindow();
            if (foreground == null) return State.ELSEWHERE;
            IntByReference pid = new IntByReference();
            User32.INSTANCE.GetWindowThreadProcessId(foreground, pid);
            if (pid.getValue() != lastPid) {
                lastPid = pid.getValue();
                lastWasGame = isGame(lastPid);
            }
            return lastWasGame ? State.GAME : State.ELSEWHERE;
        } catch (LinkageError e) {
            // Deliberate catch of an Error: a JNA that cannot bind user32 is a broken native setup, which
            // must cost the commander this one setting and nothing else.
            broken = true;
            log.warn("Cannot read the foreground window; the HUD will not hide when the game loses focus: {}",
                    e.toString());
            return State.UNKNOWN;
        }
    }

    private static boolean isGame(int pid) {
        WinNT.HANDLE process = Kernel32.INSTANCE.OpenProcess(PROCESS_QUERY_LIMITED_INFORMATION, false, pid);
        if (process == null) return false;
        try {
            char[] path = new char[1024];
            IntByReference length = new IntByReference(path.length);
            if (!Kernel32.INSTANCE.QueryFullProcessImageName(process, 0, path, length)) return false;
            return isGameExecutable(new String(path, 0, length.getValue()));
        } finally {
            Kernel32.INSTANCE.CloseHandle(process);
        }
    }

    static boolean isGameExecutable(String path) {
        String file = path.substring(Math.max(path.lastIndexOf('\\'), path.lastIndexOf('/')) + 1);
        return file.toLowerCase(Locale.ROOT).equals(GAME_EXECUTABLE);
    }

    @Override
    public void close() {
        // Nothing held between polls.
    }
}
