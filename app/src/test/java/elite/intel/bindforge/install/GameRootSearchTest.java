package elite.intel.bindforge.install;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * The folder people pick for "find it myself" is rarely the installation root (docs/FIRST_RUN_WIZARD.md, screen 2).
 */
class GameRootSearchTest {

    @TempDir
    Path drive;

    private Path steam;
    private Path root;

    @BeforeEach
    void aSteamInstall() throws IOException {
        steam = drive.resolve("Steam");
        root = steam.resolve("steamapps").resolve("common").resolve("Elite Dangerous");
        Path product = root.resolve("Products").resolve(GameInstallation.LIVE_PRODUCT);
        Files.createDirectories(product.resolve("ControlSchemes"));
        Files.createFile(product.resolve(GameInstallation.GAME_EXECUTABLE));
        Files.createDirectories(drive.resolve("Other").resolve("Stuff"));
    }

    @Test
    void theRootItself() {
        assertEquals(Optional.of(root), GameRootSearch.near(root));
    }

    @Test
    void aFolderInsideTheInstallation() {
        assertEquals(Optional.of(root), GameRootSearch.near(root.resolve("Products").resolve(GameInstallation.LIVE_PRODUCT)));
        assertEquals(Optional.of(root), GameRootSearch.near(root.resolve("Products")));
    }

    @Test
    void theStorefrontsFolderAbove() {
        assertEquals(Optional.of(root), GameRootSearch.near(steam));
        assertEquals(Optional.of(root), GameRootSearch.near(root.getParent()));
    }

    @Test
    void tooFarAboveIsNotFound() {
        assertEquals(Optional.empty(), GameRootSearch.near(drive));
    }

    @Test
    void aFolderWithNoGameNearIsNotFound() {
        assertEquals(Optional.empty(), GameRootSearch.near(drive.resolve("Other").resolve("Stuff")));
    }

    /** Control schemes alone, with no game executable, are not an installation a person vouched for. */
    @Test
    void aFolderShapedLikeTheGameWithoutItsExecutableIsNotFound() throws IOException {
        Files.delete(root.resolve("Products").resolve(GameInstallation.LIVE_PRODUCT).resolve(GameInstallation.GAME_EXECUTABLE));

        assertEquals(Optional.empty(), GameRootSearch.near(steam));
    }
}
