package elite.intel.ui.firstrun;

import elite.intel.session.PlayerSession;
import elite.intel.setup.GameFiles;
import elite.intel.ui.widget.HudText;
import elite.intel.ui.theme.AppTheme;

import javax.swing.*;
import java.nio.file.Path;

import static elite.intel.ui.i18n.MultiLingualTextProvider.getText;

/**
 * Screen 3 (docs/FIRST_RUN_WIZARD.md): the game's journal and bindings folders. The wizard shows it only when one of
 * them is not ready.
 * <p>
 * A journal folder with no journal is almost always a new player who has not started the game yet, not a wrong
 * folder, so the screen asks them to start it and watches the folder: the moment the splash screen writes the first
 * journal, it moves on by itself. A moved folder is the rare case, behind a small link.
 * <p>
 * A missing bindings folder holds nothing up: the controls screen skips, and BindForge offers first-time startup once
 * the game has made the folder.
 */
final class GameFilesPage extends JPanel implements FirstRunPage {

    private static final int LOOK_EVERY_MS = 2_000;

    private final Wizard wizard;
    private final PlayerSession player = PlayerSession.getInstance();
    private final Timer watch = new Timer(LOOK_EVERY_MS, e -> lookAgain());
    private GameFiles files;
    private boolean looking;
    /**
     * Bumped when the commander picks a journal folder, so a look begun on the old folder, still running, does not
     * put back the answer the pick replaced.
     */
    private int lookGeneration;
    private String problem;

    GameFilesPage(Wizard wizard) {
        this.wizard = wizard;
        PageParts.stack(this);
        // WHY on the EDT this once: the screen needs an answer to show anything, and it is two folder listings.
        files = look();
        rebuild();
    }

    @Override
    public boolean complete() {
        return files.journalReady();
    }

    @Override
    public void addNotify() {
        super.addNotify();
        watch.start();
    }

    @Override
    public void removeNotify() {
        watch.stop();
        super.removeNotify();
    }

    private GameFiles look() {
        return GameFiles.look(player.getJournalPath(), player.getBindingsDir());
    }

    private void lookAgain() {
        if (looking) return;
        looking = true;
        int generation = lookGeneration;
        PageParts.inBackground("wizard-game-files", this::look, now -> {
            looking = false;
            if (generation == lookGeneration) looked(now);
        });
    }

    private void looked(GameFiles now) {
        if (now.equals(files)) return;
        boolean gameJustStarted = !files.journalReady() && now.journalReady();
        files = now;
        rebuild();
        wizard.completionChanged();
        if (gameJustStarted && now.allReady()) wizard.next();
    }

    private void rebuild() {
        removeAll();
        if (files.journalReady()) showReady();
        else showStartTheGame();
        revalidate();
        repaint();
    }

    private void showStartTheGame() {
        add(PageParts.heading(getText("wizard.files.startGame.title")));
        add(PageParts.gap());
        add(PageParts.text(getText("wizard.files.startGame.text")));
        if (problem != null) {
            add(PageParts.gap());
            add(PageParts.note(problem));
        }
        add(PageParts.gap());
        JButton later = AppTheme.makeButtonSubtle(getText("wizard.files.quitLater"));
        later.addActionListener(e -> wizard.quitNow());
        JButton elsewhere = HudText.link(getText("wizard.files.elsewhere"));
        elsewhere.addActionListener(e -> chooseJournalFolder());
        add(PageParts.row(later, elsewhere));
    }

    private void showReady() {
        add(PageParts.heading(getText("wizard.files.title")));
        add(PageParts.gap());
        add(PageParts.tick(getText("wizard.files.journalReady")));
        add(PageParts.gap());
        if (files.bindingsThere()) add(PageParts.tick(getText("wizard.files.bindingsReady")));
        else add(PageParts.note(getText("wizard.files.bindingsLater")));
    }

    private void chooseJournalFolder() {
        JFileChooser chooser = new JFileChooser(player.getJournalPath().toFile());
        chooser.setDialogTitle(getText("wizard.files.chooserTitle"));
        chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;
        Path chosen = chooser.getSelectedFile().toPath();
        // WHY checked before it is stored: a folder with no journal would replace the default, which may yet fill
        // when the game starts.
        if (!GameFiles.look(chosen, null).journalReady() || !player.setJournalPath(chosen.toString())) {
            problem = getText("wizard.files.notJournalFolder");
            rebuild();
            return;
        }
        problem = null;
        lookGeneration++;
        looked(look());
    }
}
