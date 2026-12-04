package elite.intel.bindforge.install;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Optional;

/**
 * Finds the Elite Dangerous installation near a folder someone picked by hand (docs/FIRST_RUN_WIZARD.md, screen 2).
 * People pick the launcher's folder, {@code Products}, the game's own folder inside it, or the storefront's library
 * folder above it, so the search looks up from the choice and a few levels down into it for a folder that
 * {@linkplain GameInstallation#confirmsAnInstall confirms an install}. Touches the disk - not for the EDT.
 */
public final class GameRootSearch {

    private static final Logger log = LogManager.getLogger(GameRootSearch.class);

    /** {@code ...\Products\elite-dangerous-odyssey-64} is two below the root, and one more covers a picked file's folder. */
    private static final int LEVELS_UP = 3;
    /** A Steam folder holds the game at {@code steamapps\common\Elite Dangerous}: three down. */
    private static final int LEVELS_DOWN = 3;
    /** A drive's root three levels down can be tens of thousands of folders: the search gives up well before that. */
    private static final int MOST_FOLDERS_LOOKED_IN = 5_000;

    private GameRootSearch() {
    }

    /** The installation root at, above or below {@code chosen}; empty when none is close enough to find. */
    public static Optional<Path> near(Path chosen) {
        Path start = chosen.toAbsolutePath().normalize();
        Optional<Path> above = above(start);
        return above.isPresent() ? above : below(start);
    }

    private static Optional<Path> above(Path start) {
        Path folder = start;
        for (int level = 0; level <= LEVELS_UP && folder != null; level++) {
            if (GameInstallation.confirmsAnInstall(folder)) return Optional.of(folder);
            folder = folder.getParent();
        }
        return Optional.empty();
    }

    /** Breadth first, so the nearest installation wins and a shallow one is found before the budget runs out. */
    private static Optional<Path> below(Path start) {
        Deque<Path> folders = new ArrayDeque<>();
        Deque<Integer> depths = new ArrayDeque<>();
        folders.add(start);
        depths.add(0);
        int lookedIn = 0;
        while (!folders.isEmpty() && lookedIn < MOST_FOLDERS_LOOKED_IN) {
            Path folder = folders.poll();
            int depth = depths.poll();
            lookedIn++;
            if (GameInstallation.confirmsAnInstall(folder)) return Optional.of(folder);
            if (depth == LEVELS_DOWN) continue;
            for (Path child : subfolders(folder)) {
                folders.add(child);
                depths.add(depth + 1);
            }
        }
        return Optional.empty();
    }

    private static Iterable<Path> subfolders(Path folder) {
        Deque<Path> children = new ArrayDeque<>();
        try (DirectoryStream<Path> entries = Files.newDirectoryStream(folder, Files::isDirectory)) {
            entries.forEach(children::add);
        } catch (IOException e) {
            // WHY: a folder the user may not open (a system folder under a drive's root) cannot hold their game, and
            // the search goes on through the rest.
            log.debug("Skipped an unreadable folder while looking for the game: {}", folder, e);
        }
        return children;
    }
}
