package elite.intel.ui.support;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.GeneralSecurityException;

/**
 * The team's tool for opening a locked Support Bundle ({@code <name>_LOCKED.zip}), run as
 * {@code ./gradlew unlockSupportBundle -Pbundle=<file> [-PkeyDir=<folder>]}. Writes {@code <name>_UNLOCKED.zip}
 * beside it.
 * <p>
 * It reads the unlocked working copy of the team key, {@code support-key-<keyId>.pem}, from the key folder
 * ({@code ~/.config/elite-intel} unless given). It never asks for a passphrase: unlocking the key is a one-time
 * {@code openssl} step per machine, described in the keys repository's README and in
 * {@code docs/SUPPORT_BUNDLE_LOCKING.md}.
 */
public final class SupportBundleUnlock {

    private static final String LOCKED_SUFFIX = "_LOCKED.zip";
    private static final String UNLOCKED_SUFFIX = "_UNLOCKED.zip";

    private SupportBundleUnlock() {
    }

    public static void main(String[] args) {
        if (args.length < 1 || args[0].isBlank()) {
            System.err.println("Usage: ./gradlew unlockSupportBundle -Pbundle=<name>_LOCKED.zip [-PkeyDir=<folder>]");
            System.exit(2);
        }
        Path locked = expandHome(args[0]);
        Path keyDir = args.length > 1 && !args[1].isBlank()
                ? expandHome(args[1])
                : Path.of(System.getProperty("user.home"), ".config", "elite-intel");
        try {
            Path unlocked = unlockedCopyOf(locked);
            Files.write(unlocked, SupportBundleLock.unlock(locked, keyDir));
            System.out.println("Unlocked: " + unlocked);
        } catch (IOException | GeneralSecurityException e) {
            System.err.println("Could not unlock " + locked + ": " + e.getMessage());
            System.exit(1);
        }
    }

    /**
     * {@code <name>_LOCKED.zip} becomes {@code <name>_UNLOCKED.zip}; any other name gets {@code _UNLOCKED.zip}
     * added in place of its {@code .zip}.
     */
    static Path unlockedCopyOf(Path locked) {
        String name = locked.getFileName().toString();
        String stem = name.endsWith(LOCKED_SUFFIX)
                ? name.substring(0, name.length() - LOCKED_SUFFIX.length())
                : name.replaceFirst("(?i)\\.zip$", "");
        return locked.toAbsolutePath().resolveSibling(stem + UNLOCKED_SUFFIX);
    }

    // WHY: a shell expands ~ only at the start of a word, so "-Pbundle=~/Downloads/..." reaches the tool with the
    // tilde still in it.
    private static Path expandHome(String path) {
        return path.startsWith("~") ? Path.of(System.getProperty("user.home") + path.substring(1)) : Path.of(path);
    }
}
