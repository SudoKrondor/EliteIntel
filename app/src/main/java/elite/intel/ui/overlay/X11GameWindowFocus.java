package elite.intel.ui.overlay;

import com.sun.jna.Native;
import com.sun.jna.NativeLong;
import com.sun.jna.Pointer;
import com.sun.jna.platform.unix.X11;
import com.sun.jna.ptr.IntByReference;
import com.sun.jna.ptr.NativeLongByReference;
import com.sun.jna.ptr.PointerByReference;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.function.Supplier;

/**
 * The game has the focus when the window manager's {@code _NET_ACTIVE_WINDOW} is the game's window.
 * <p>
 * Read over an X connection of its own, which reads window properties and nothing else - it never sends input, so
 * it is not the kind of client KWin asks the commander to allow. On a Wayland session it is XWayland's: the game
 * (Proton) and the overlay are X windows there, and when a native Wayland window has the focus the compositor sets
 * the active window to none, which reads here as {@link State#ELSEWHERE}, the right answer.
 * <p>
 * Which window is the game is FrameShift Command's rule ({@code native/tactical-hud/x11.cpp}), ported as is
 * because it is already tried against Steam, Lutris and the launcher: see {@link #isGameWindow}.
 */
final class X11GameWindowFocus implements GameWindowFocus {

    private static final Logger log = LogManager.getLogger(X11GameWindowFocus.class);

    /** Forget a verdict this old: a window can be mapped before the game has given it its title. */
    private static final long VERDICT_TTL_MS = 2000;
    private static final X11.Atom ANY_PROPERTY_TYPE = new X11.Atom(0);
    private static final Set<String> ELITE_NAMES = Set.of("elitedangerous64.exe", "elitedangerous64", "elite dangerous");
    private static final String STEAM_APP = "steam_app_359320";

    private final X11 x11;
    private X11.Display display;
    private boolean broken;
    /** Closed with the overlay. A poll that was already running when it closed must not open a new connection. */
    private boolean closed;
    private X11.Atom activeWindow, netWmName, netWmPid, wmClass;

    private long lastWindow = -1;
    private boolean lastWasGame;
    private long lastCheckedAt;

    X11GameWindowFocus() {
        this.x11 = loadX11();
        this.broken = x11 == null;
    }

    private static X11 loadX11() {
        try {
            return X11.INSTANCE;
        } catch (LinkageError e) {
            // Deliberate catch of an Error: no libX11 at all costs the commander this one setting, nothing else.
            log.warn("No libX11; the HUD will not hide when the game loses focus: {}", e.toString());
            return null;
        }
    }

    @Override
    public synchronized State current() {
        if (!connected()) return State.UNKNOWN;
        Optional<Long> active = readCardinal(x11.XDefaultRootWindow(display), activeWindow, X11.XA_WINDOW);
        if (active.isEmpty()) return State.UNKNOWN;   // a window manager without EWMH: cannot tell
        long window = active.get();
        if (window == 0) return State.ELSEWHERE;      // the desktop, or a native Wayland window
        long now = System.currentTimeMillis();
        if (window != lastWindow || now - lastCheckedAt > VERDICT_TTL_MS) {
            lastWindow = window;
            lastCheckedAt = now;
            lastWasGame = isGameWindow(new X11.Window(window));
        }
        return lastWasGame ? State.GAME : State.ELSEWHERE;
    }

    private boolean connected() {
        if (broken || closed) return false;
        if (display != null) return true;
        display = x11.XOpenDisplay(null);
        if (display == null) {
            broken = true;
            log.warn("No X display; the HUD will not hide when the game loses focus");
            return false;
        }
        activeWindow = x11.XInternAtom(display, "_NET_ACTIVE_WINDOW", false);
        netWmName = x11.XInternAtom(display, "_NET_WM_NAME", false);
        netWmPid = x11.XInternAtom(display, "_NET_WM_PID", false);
        wmClass = x11.XInternAtom(display, "WM_CLASS", false);
        return true;
    }

    private boolean isGameWindow(X11.Window window) {
        // WM_CLASS is "instance\0class\0".
        String[] hint = readText(window, wmClass).orElse("").split("\0", -1);
        String instance = hint.length > 0 ? hint[0] : "";
        String className = hint.length > 1 ? hint[1] : "";
        String title = readText(window, netWmName).filter(t -> !t.isEmpty())
                .orElseGet(() -> readText(window, X11.XA_WM_NAME).orElse(""));
        return isGameWindow(className, instance, title, () -> processName(window));
    }

    /**
     * FrameShift's rule. The game's own class names it outright. Failing that the title must be the game's -
     * "Elite - Dangerous (CLIENT)" - because the launcher shares the Steam class and only its title ("Elite
     * Launcher") tells it apart, and then either the Steam class or the process name confirms it. The process
     * name is read only when it is needed. {@code /proc/<pid>/comm} is cut at 15 characters, which is why
     * "elitedangerous6" is accepted.
     */
    static boolean isGameWindow(String className, String instance, String title, Supplier<String> processName) {
        String cls = lower(className), inst = lower(instance), name = lower(title);
        if (ELITE_NAMES.contains(cls) || ELITE_NAMES.contains(inst)) return true;
        boolean gameTitle = name.equals("elite - dangerous") || name.equals("elite dangerous")
                || name.startsWith("elite - dangerous (");
        if (!gameTitle) return false;
        if (STEAM_APP.equals(cls) || STEAM_APP.equals(inst)) return true;
        String process = lower(processName.get());
        return ELITE_NAMES.contains(process) || process.equals("elitedangerous6");
    }

    private static String lower(String value) {
        return value == null ? "" : value.trim().toLowerCase(Locale.ROOT);
    }

    private String processName(X11.Window window) {
        Optional<Long> pid = readCardinal(window, netWmPid, X11.XA_CARDINAL);
        if (pid.isEmpty() || pid.get() == 0) return "";
        try {
            return Files.readString(Path.of("/proc", pid.get().toString(), "comm")).trim();
        } catch (IOException e) {
            return "";   // gone, or another user's: either way not provably the game
        }
    }

    private Optional<Long> readCardinal(X11.Window window, X11.Atom property, X11.Atom type) {
        return readProperty(window, property, type, 1).flatMap(p -> {
            if (p.format() != 32 || p.count() < 1) return Optional.empty();
            // Format-32 items are C longs in Xlib's memory, whatever their wire size.
            return Optional.of(p.data().getNativeLong(0).longValue() & 0xFFFFFFFFL);
        });
    }

    private Optional<String> readText(X11.Window window, X11.Atom property) {
        return readProperty(window, property, ANY_PROPERTY_TYPE, 256).flatMap(p -> {
            if (p.format() != 8) return Optional.empty();
            byte[] bytes = p.data().getByteArray(0, (int) p.count());
            return Optional.of(new String(bytes, StandardCharsets.UTF_8));
        });
    }

    private record Property(int format, long count, Pointer data) {
    }

    /**
     * One property, copied out before Xlib's buffer is freed. Empty when the window has no such property or is
     * already gone.
     * <p>
     * A window that closes between reading {@code _NET_ACTIVE_WINDOW} and asking it for its class is an X error,
     * and Xlib's own error handler ends the process. It is not installed here: the error handler is one per
     * process, and AWT (this is a Swing app, already up by the time the overlay starts) owns it - its handler logs
     * an error nobody claimed and returns, deliberately never calling Xlib's. Installing one here would take that
     * away from AWT. The failed read returns a non-zero status, which is the empty answer below.
     */
    private Optional<Property> readProperty(X11.Window window, X11.Atom property, X11.Atom type, long maxLongs) {
        X11.AtomByReference actualType = new X11.AtomByReference();
        IntByReference format = new IntByReference();
        NativeLongByReference count = new NativeLongByReference();
        NativeLongByReference after = new NativeLongByReference();
        PointerByReference data = new PointerByReference();
        int status = x11.XGetWindowProperty(display, window, property, new NativeLong(0), new NativeLong(maxLongs),
                false, type, actualType, format, count, after, data);
        Pointer buffer = data.getValue();
        try {
            if (status != X11.Success || buffer == null || actualType.getValue() == null
                    || actualType.getValue().longValue() == 0) {
                return Optional.empty();
            }
            long items = count.getValue().longValue();
            int bytes = (int) (format.getValue() == 32 ? items * Native.LONG_SIZE : items * (format.getValue() / 8));
            Pointer copy = new com.sun.jna.Memory(Math.max(1, bytes));
            copy.write(0, buffer.getByteArray(0, bytes), 0, bytes);
            return Optional.of(new Property(format.getValue(), items, copy));
        } finally {
            if (buffer != null) x11.XFree(buffer);
        }
    }

    @Override
    public synchronized void close() {
        closed = true;
        if (display != null) {
            x11.XCloseDisplay(display);
            display = null;
        }
    }
}
