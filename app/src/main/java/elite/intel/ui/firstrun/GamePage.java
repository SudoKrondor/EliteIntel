package elite.intel.ui.firstrun;

import elite.intel.bindforge.install.GameInstallationProvider;
import elite.intel.bindforge.install.GameRootSearch;
import elite.intel.bindforge.install.InstallationRegistry;
import elite.intel.db.dao.BindForgeInstallationsDao.InstallationRow;
import elite.intel.session.PlayerSession;
import elite.intel.ui.screen.bindings.GameInstallLocationsPanel;
import elite.intel.ui.theme.AppTheme;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javax.swing.*;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

import static elite.intel.ui.i18n.MultiLingualTextProvider.getText;

/**
 * Screen 2 (docs/FIRST_RUN_WIZARD.md): Elite Dangerous on this computer. Detection is BindForge's
 * ({@link InstallationRegistry}), so what is found here is what BindForge works with. Found, it is a tick per
 * installation, with no question about a second one. Not found, it is a hard stop: find it by hand, or quit.
 * <p>
 * A folder picked by hand need not be the installation's own: {@link GameRootSearch} looks around it.
 */
final class GamePage extends JPanel implements FirstRunPage {

    private static final Logger log = LogManager.getLogger(GamePage.class);

    private final Wizard wizard;
    private final InstallationRegistry registry = new InstallationRegistry(
            GameInstallationProvider.forThisPlatform(PlayerSession.getInstance().getBindingsDir()));
    private List<InstallationRow> found = List.of();
    private boolean busy;
    private String problem;

    GamePage(Wizard wizard) {
        this.wizard = wizard;
        PageParts.stack(this);
        detect();
    }

    @Override
    public boolean complete() {
        return !found.isEmpty();
    }

    private void detect() {
        busy = true;
        rebuild(getText("wizard.game.searching"));
        PageParts.inBackground("wizard-game-detection", this::rescan, this::detected);
    }

    private List<InstallationRow> rescan() {
        try {
            return registry.rescan().stream().filter(row -> !row.missing()).toList();
        } catch (RuntimeException e) {
            // WHY: a detection that failed must not leave the screen searching for ever. It shows "not found", where
            // the commander can still pick the folder by hand, and the log says what went wrong.
            log.error("Detecting Elite Dangerous for the first-run wizard failed", e);
            return List.of();
        }
    }

    private void detected(List<InstallationRow> rows) {
        busy = false;
        found = rows;
        rebuild(null);
        wizard.completionChanged();
    }

    private void rebuild(String busyLine) {
        removeAll();
        if (busy) {
            add(PageParts.text(busyLine));
        } else if (found.isEmpty()) {
            showNotFound();
        } else {
            showFound();
        }
        revalidate();
        repaint();
    }

    private void showFound() {
        add(PageParts.heading(getText("wizard.game.found")));
        for (InstallationRow row : found) {
            add(PageParts.gap());
            add(PageParts.tick(getText("wizard.game.installation",
                    getText("wizard.game.storefront." + row.storefront()))));
        }
    }

    private void showNotFound() {
        add(PageParts.heading(getText("wizard.game.notFound.title")));
        add(PageParts.gap());
        add(PageParts.text(getText("wizard.game.notFound.text")));
        if (problem != null) {
            add(PageParts.gap());
            add(PageParts.note(problem));
        }
        add(PageParts.gap());
        JButton findIt = AppTheme.makeButton(getText("wizard.game.findIt"));
        findIt.addActionListener(e -> findItByHand());
        JButton quit = AppTheme.makeButtonSubtle(getText("wizard.quit.confirm"));
        quit.addActionListener(e -> wizard.quitNow());
        add(PageParts.row(findIt, quit));
    }

    private void findItByHand() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle(getText("wizard.game.chooserTitle"));
        chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;
        Path chosen = chooser.getSelectedFile().toPath();
        busy = true;
        rebuild(getText("wizard.game.searchingFolder"));
        PageParts.inBackground("wizard-game-search", () -> addNear(chosen), this::searched);
    }

    /**
     * Off the EDT: the installation near {@code chosen}, added to BindForge's list, or empty when none is close enough
     * to find or it was refused.
     */
    private Optional<InstallationRow> addNear(Path chosen) {
        try {
            Optional<Path> root = GameRootSearch.near(chosen);
            if (root.isEmpty()) return Optional.empty();
            return Optional.of(registry.addByHand(root.get()));
        } catch (IllegalArgumentException e) {
            // WHY: the search and the registry ask the same question, so this needs the folder to change in between.
            // It is told as any folder that is not the game, and the commander can pick again.
            log.warn("The installation found near {} was refused", chosen, e);
            return Optional.empty();
        } catch (RuntimeException e) {
            // WHY broad: a thread boundary. A failure here must not leave the screen searching for ever: it shows as
            // not found, where the commander can pick again or quit, and the log keeps the cause.
            log.error("Looking for or adding the installation near {} failed", chosen, e);
            return Optional.empty();
        }
    }

    private void searched(Optional<InstallationRow> added) {
        if (added.isEmpty()) {
            busy = false;
            problem = getText("wizard.game.notAnInstall");
            rebuild(null);
            return;
        }
        problem = null;
        if (registry.asksForWinePrefix()) GameInstallLocationsPanel.askForWinePrefix(this, registry, added.get());
        detect();
    }
}
