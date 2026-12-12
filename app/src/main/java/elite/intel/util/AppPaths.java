package elite.intel.util;

import com.sun.jna.Native;
import com.sun.jna.WString;
import com.sun.jna.win32.StdCallLibrary;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;

public final class AppPaths {

    /**
     * The commands file V1.1 and V1.2 kept. Custom commands live in the database since V2.0, so nothing writes this
     * name: it is read once, to move them in ({@code LegacyCustomCommandMove}).
     */
    public static final String LEGACY_CUSTOM_COMMANDS_FILE_NAME = "custom_commands.json";

    private static Path APP_DIR;

    private AppPaths() {
    }

    public static Path getAppDirectory() {
        return APP_DIR;
    }


    /// --- APP USER DATA LOCATION

    /**
     * The folder holding everything the app keeps for the commander - the databases, custom commands, BindForge's
     * working copy and the player backups. Backup Settings and Data saves from it and a restore lands in it; a new
     * folder under it that holds the commander's data must join {@code AppDataArchive.FOLDERS}, or no backup has it.
     * BindForge's working copy is the exception: it is left out on purpose ({@code AppDataArchive.FOLDERS} says why).
     */
    public static Path getAppDataDir() throws IOException {
        return getAppDataBase().resolve("elite-intel");
    }

    public static Path getDatabasePath() throws IOException {
        Path dbDir = getAppDataBase().resolve("elite-intel/db");
        Files.createDirectories(dbDir);
        return dbDir.resolve("database.db");
    }

    /**
     * Returns the path of the commands file older versions kept, creating the custom command data directory if needed.
     * Custom commands live in the database now; the file is read once, to move them in
     * ({@code LegacyCustomCommandMove}), and then renamed aside.
     */
    public static Path getLegacyCustomCommandsFilePath() throws IOException {
        Path dir = getAppDataBase().resolve("elite-intel/custom-commands");
        Files.createDirectories(dir);
        return dir.resolve(LEGACY_CUSTOM_COMMANDS_FILE_NAME);
    }

    /**
     * Returns the directory for durable, timestamped custom-command backups written before an import or a restore
     * changes the set, creating it if needed.
     */
    public static Path getCustomCommandsBackupDir() throws IOException {
        Path dir = getAppDataBase().resolve("elite-intel/custom-commands/backups");
        Files.createDirectories(dir);
        return dir;
    }

    /** Returns BindForge's working copy folder ({@code bindforge.storage.WorkingCopy}), creating it if needed. */
    public static Path getWorkingCopyDir() throws IOException {
        Path dir = getAppDataBase().resolve("elite-intel/working-copy");
        Files.createDirectories(dir);
        return dir;
    }

    /**
     * Returns the folder BindForge's check moves what does not belong in the bindings folder to - each move in a
     * date-stamped folder of its own - creating it if needed (storage.md rule 14, <em>Settled 2026-11-08</em>).
     * BindForge does nothing more with it: the user opens it in the file manager.
     */
    public static Path getLeftoverUserFilesDir() throws IOException {
        Path dir = getAppDataBase().resolve("elite-intel/Leftover User Files");
        Files.createDirectories(dir);
        return dir;
    }

    /**
     * Returns the folder of the commander's colour themes, one JSON file each ({@code ThemeFile}), creating it if
     * needed. The built-in themes are in the jar, not here.
     */
    public static Path getThemesDir() throws IOException {
        Path dir = getAppDataBase().resolve("elite-intel/themes");
        Files.createDirectories(dir);
        return dir;
    }

    /**
     * Returns the directory for user-facing, on-demand player backups (bindings/preset
     * snapshots, and later other profile data), creating it if needed.
     */
    public static Path getPlayerBackupsDir() throws IOException {
        Path dir = getAppDataBase().resolve("elite-intel/playerbackups");
        Files.createDirectories(dir);
        return dir;
    }

    /**
     * Root of the file-driven diagnostics harness (LOCALAPPDATA/elite-intel/diagnostics). Unlike the other
     * data-dir helpers this deliberately does NOT create the directory: {@code DiagnosticsMode} decides
     * whether diagnostics mode is on by whether the input file exists, and creating the tree as a side
     * effect of that check would defeat the gate. Writers create the directory when they open their files.
     */
    public static Path getDiagnosticsDir() throws IOException {
        return getAppDataBase().resolve("elite-intel/diagnostics");
    }

    /** Phrase input file an automated tester appends to; its presence at startup enables diagnostics mode. */
    public static Path getDiagnosticsInputFile() throws IOException {
        return getDiagnosticsDir().resolve("input.txt");
    }

    /** Session log mirroring the SYSTEM LOG plus DIAG turn markers, written only while in diagnostics mode. */
    public static Path getDiagnosticsLogFile() throws IOException {
        return getDiagnosticsDir().resolve("session.log");
    }

    /**
     * Optional file holding a language code (e.g. {@code RU}) the tester writes before launch. The command
     * language must be set at startup, before VEGA is built: its semantic reducer freezes the language
     * at construction, so switching afterwards would not reach it.
     */
    public static Path getDiagnosticsLanguageFile() throws IOException {
        return getDiagnosticsDir().resolve("language.txt");
    }

    private static Path getAppDataBase() throws IOException {
        if (OsDetector.getOs() == OsDetector.OS.LINUX || OsDetector.getOs() == OsDetector.OS.MAC) {
            String dataHome = System.getenv("XDG_DATA_HOME");
            return dataHome != null && !dataHome.isEmpty()
                    ? Path.of(dataHome)
                    : Path.of(System.getProperty("user.home"), ".local/share");
        } else if (OsDetector.getOs() == OsDetector.OS.WINDOWS) {
            String localAppData = System.getenv("LOCALAPPDATA");
            if (localAppData == null || localAppData.isEmpty()) {
                throw new IllegalStateException("LOCALAPPDATA not set");
            }
            return Path.of(localAppData);
        }
        throw new IllegalStateException("Unsupported OS");
    }

    public static Path getTtsModelDir() {
        return getDistributionFile("tts");
    }

    public static Path getNativeLibDir() {
        return getDistributionFile("native");
    }

    public static Path getParakeetModelDir() {
        return getDistributionFile("parakeet");
    }

    /**
     * Directory holding the in-process text-embedding model (multilingual-e5-small int8 ONNX +
     * tokenizer), shipped in distribution/embed/ exactly like the Parakeet and Supertonic models so the
     * installer/updater bundle it and users never hunt one down.
     */
    public static Path getEmbedModelDir() {
        return getDistributionFile("embed/multilingual-e5-small");
    }

    /**
     * The native HUD overlay binary, shipped in distribution/overlays/ like the
     * TTS/STT models so the installer bundles it.
     * <p>
     * The overlay is a separate process rather than Swing because AWT re-uploads
     * a per-pixel translucent window on every repaint and visibly strobes on
     * each typewriter tick, which no Java2D pipeline or process arrangement
     * avoids.
     */
    public static Path getOverlayBinary() {
        String name = OsDetector.getOs() == OsDetector.OS.WINDOWS
                ? "elite-intel-overlay.exe"
                : "elite-intel-overlay";
        return getDistributionFile("overlays/" + name);
    }

    private static Path getDistributionFile(String subPath) {
        if (isRunningFromJar()) {
            return APP_DIR.resolve(subPath);
        }
        return APP_DIR.resolve("../distribution/" + subPath).normalize();
    }

    private static boolean isRunningFromJar() {
        try {
            return Path.of(AppPaths.class.getProtectionDomain()
                            .getCodeSource().getLocation().toURI())
                    .toString().endsWith(".jar");
        } catch (Exception e) {
            return false;
        }
    }


    public static String getSecretKeyFile() {
        if (OsDetector.getOs() == OsDetector.OS.LINUX || OsDetector.getOs() == OsDetector.OS.MAC) {
            return System.getProperty("user.home")
                    + File.separator
                    + ".local"
                    + File.separator
                    + "share"
                    + File.separator
                    + "elite-intel"
                    + File.separator
                    + "secret.key";
        } else {
            return System.getenv("LOCALAPPDATA")
                    + File.separator
                    + "elite-intel"
                    + File.separator
                    + "secret.key";
        }
    }

    static {
        Path dir = null;

        // start optimistic
        try {
            // CASE 1: Running from a JAR → use the JAR's folder
            Path codeSource = Path.of(
                    AppPaths.class.getProtectionDomain()
                            .getCodeSource()
                            .getLocation()
                            .toURI()
            );

            // If it's a JAR file → use its parent directory
            if (codeSource.toString().endsWith(".jar")) {
                dir = codeSource.getParent();
            } else {
                // CASE 2: Running from IDE → walk up to find project root (build.gradle)
                Path current = codeSource;
                while (current != null) {
                    if (Files.exists(current.resolve("build.gradle")) ||
                            Files.exists(current.resolve("build.gradle.kts")) ||
                            Files.exists(current.resolve("settings.gradle"))) {
                        dir = current;
                        break;
                    }
                    current = current.getParent();
                }
            }
        } catch (Exception e) {
            // ignore - will fall back
        }

        // FINAL FALLBACK: current working directory (./)
        if (dir == null) {
            dir = Path.of(".").toAbsolutePath().normalize();
        }

        APP_DIR = dir;
    }

    // -- Native path helpers --------------------------------------------------

    private interface Kernel32 extends StdCallLibrary {
        int GetShortPathNameW(WString lpszLongPath, char[] lpszShortPath, int cchBuffer);
    }

    /**
     * On Windows, converts a path to its 8.3 short form so native libraries that
     * do not handle non-ASCII characters (e.g. sherpa-onnx on a system with a
     * non-Latin username) can open the file.  No-op on Linux/macOS.
     * <p>
     * The short form comes back upper-cased ({@code UNICOD~1.BIN}), and sherpa-onnx
     * checks some file extensions byte for byte - Supertonic's unicode indexer must
     * end in {@code .bin}, and a mismatch there exits the whole process. So the
     * short form is lower-cased before it is handed over: Windows file systems are
     * case-insensitive, so the file still opens, and the extension check passes.
     */
    public static String toNativePath(Path path) {
        String s = path.toAbsolutePath().toString();
        if (!System.getProperty("os.name", "").toLowerCase(Locale.ROOT).contains("win")) return s;
        try {
            Kernel32 k32 = Native.load("kernel32", Kernel32.class);
            char[] buf = new char[s.length() + 260];
            int len = k32.GetShortPathNameW(new WString(s), buf, buf.length);
            if (len > 0 && len < buf.length) return new String(buf, 0, len).toLowerCase(Locale.ROOT);
        } catch (Throwable ignored) {
            // fall through - return original path
        }
        return s;
    }
}
