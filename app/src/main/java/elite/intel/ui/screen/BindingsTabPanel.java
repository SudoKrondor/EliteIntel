package elite.intel.ui.screen;

import com.google.common.eventbus.Subscribe;
import elite.intel.bindforge.storage.ReadOnlyMode;
import elite.intel.eventbus.UiBus;
import elite.intel.session.VegaControlsHold;
import elite.intel.ui.event.BindForgeReadOnlyChangedEvent;
import elite.intel.ui.event.BindingsFolderChangedEvent;
import elite.intel.ui.event.GameFoldersChangedEvent;
import elite.intel.ui.event.VegaControlsCheckEvent;
import elite.intel.ui.screen.bindings.*;
import elite.intel.ui.theme.AppTheme;
import elite.intel.ui.theme.HudPalette;

import javax.swing.*;
import java.awt.*;
import java.awt.event.HierarchyEvent;

import static elite.intel.ui.i18n.MultiLingualTextProvider.getText;

/**
 * Outer BIND FORGE tab shell hosting the "Bind Editor", "Preset Editor", "Binding Management" and "Alias Designer"
 * sub-tabs,
 * matching the {@code AppTheme.makeSectionTabs()} pattern already used by
 * {@link ActionsTabPanel} and {@link ServicesTabPanel}.
 * <p>
 * <strong>The one APPLY / DISCARD bar sits above the sub-tabs</strong>, beneath Elite-Intel's main tabs, where the mouse
 * goes to leave BindForge (overview.md, <em>APPLY and DISCARD - one pair</em>; Storage S4a). Leaving it with edits not
 * applied asks first ({@link #leave}; Storage S7).
 * <p>
 * <strong>While the user has no binds file of their own, the editors are greyed</strong> and CREATE's dialog opens at the
 * end of the click's questions; cancelled, File Manager stays usable, so a returning player can restore a backup instead
 * (storage.md rule 16; Storage S11; Krondor, 2026-12-03).
 */
public class BindingsTabPanel extends JPanel {

    private final BindingProfilePanel bindingProfilePanel = new BindingProfilePanel();
    private final PresetEditorPanel presetEditorPanel = new PresetEditorPanel();
    private final BindingManagementPanel bindingManagementPanel = new BindingManagementPanel();
    private final AliasDesignerPanel aliasDesignerPanel = new AliasDesignerPanel();
    // WHY: the binds files are in this folder, and Game Install Locations names it - a new one is read again there.
    private final BindingsFolderField bindingsFolder =
            new BindingsFolderField(bindingManagementPanel::refreshInstallLocations);
    private final PlayedInstallationField played = new PlayedInstallationField();
    private final ApplyBar applyBar = new ApplyBar(played, bindingsFolder);
    // WHY last: CREATE's dialog closes the BindForge click's questions - with no binds file of the user's there is
    // nothing to edit, so it is asked rather than left on a button a new player does not know to press (Krondor,
    // 2026-12-03).
    private final SplitPresetFlow splitPreset = new SplitPresetFlow(this, applyBar, applyBar::offerCreateIfNeeded);
    // WHY afterwards: the split preset file's question comes after first-time startup and the check, with BindForge's
    // other questions at the click, never over them (Krondor, 2026-11-10, Storage S13f).
    private final FirstTimeStartupFlow firstTimeStartup = new FirstTimeStartupFlow(this, splitPreset::askIfNeeded);
    private final LeavePrompt leavePrompt = applyBar.leavePrompt(this);
    /** Alias Designer, Bind Editor, Preset Editor and File Manager. */
    private JTabbedPane subTabs;
    /** Whether read only was on when last heard. On the EDT. */
    private boolean readOnly;
    /** The editor tabs are usable - the user has a binds file. On the EDT. */
    private boolean editorsUsable = true;
    /** CREATE has made a file: show the Bind Editor once its tab comes alive. On the EDT. */
    private boolean showEditorWhenUsable;

    public BindingsTabPanel() {
        buildUi();
        // WHY: first-time startup runs from a click on the BindForge tab - this one, not a sub-tab (storage.md rule 1) -
        // every time it is shown while the flag is not set, so one abandoned is offered again (Alan, 2026-10-25). It may
        // open over whichever sub-tab is showing.
        addHierarchyListener(event -> {
            if ((event.getChangeFlags() & HierarchyEvent.SHOWING_CHANGED) == 0 || !isShowing()) return;
            firstTimeStartup.offerIfNeeded();
            applyBar.refreshCreate();
            // WHY: the commander may be back from setting VEGA's controls in the game; held services start if so.
            if (VegaControlsHold.shared().holding()) UiBus.publish(new VegaControlsCheckEvent());
        });
        UiBus.register(this);
        // WHY after registering: read only may have been worked out before this panel existed, and its event missed.
        readOnly = ReadOnlyMode.stored().activeIfKnown();
    }

    /**
     * Read only ending - OVERRIDE, or the last missing installation removed in Game Install Locations - runs what it held
     * back straight away, on screen: the check, first-time startup, the offer of the newest backup (Storage S14a Q3;
     * S14c, Alan, 2026-11-06). Not at the first work-out, which only finds out whether it is on.
     */
    @Subscribe
    public void onReadOnlyChanged(BindForgeReadOnlyChangedEvent event) {
        SwingUtilities.invokeLater(() -> {
            boolean now = ReadOnlyMode.stored().activeIfKnown();
            boolean ended = readOnly && !now;
            readOnly = now;
            if (ended && isShowing()) firstTimeStartup.offerIfNeeded();
        });
    }

    /**
     * Anything in the bindings folder changed - a save from the game's controls screen, say: the check runs again at the
     * next click on this tab (storage.md rule 5; Storage S17). Heard on the monitor thread; it only clears a flag.
     */
    @Subscribe
    public void onBindingsFolderChanged(BindingsFolderChangedEvent event) {
        firstTimeStartup.checkAgainAtNextClick();
    }

    /**
     * The installation being played changed (linux-several-installations.md, rule 2): the bindings folder is another
     * now, so it is shown again, Game Install Locations reads it again, and the check runs again at the next click - the
     * new folder may hold changes made in the game.
     */
    @Subscribe
    public void onGameFoldersChanged(GameFoldersChangedEvent event) {
        SwingUtilities.invokeLater(() -> {
            bindingsFolder.refresh();
            bindingManagementPanel.refreshInstallLocations();
        });
        firstTimeStartup.checkAgainAtNextClick();
    }

    private void buildUi() {
        setLayout(new BorderLayout());
        setBackground(HudPalette.HUD_COLOR_ROLE_APPLICATION_BACKGROUND);
        setBorder(AppTheme.hudScreenBorder());

        JTabbedPane tabs = AppTheme.makeSectionTabs();
        subTabs = tabs;
        tabs.setTabPlacement(JTabbedPane.TOP);
        // WHY this order - Alias Designer, Bind Editor, Preset Editor, Bind File Management (Alan, 2026-11-12).
        tabs.addTab(getText("bindings.tab.aliasDesigner"), aliasDesignerPanel);
        tabs.addTab(getText("bindings.tab.bindingProfile"), bindingProfilePanel);
        // WHY a tab of its own, beside the Bind Editor: which binds file the game loads is the other half of editing
        // one (Alan, 2026-11-10, P4).
        tabs.addTab(getText("bindings.tab.presetEditor"), presetEditorPanel);
        tabs.addTab(getText("bindings.tab.bindingManagement"), bindingManagementPanel);
        // WHY: a retarget keeps bindings by button number, so on another model some land on other buttons - the
        // notice after it offers the bindings for review (A12).
        aliasDesignerPanel.setReviewBindings(() -> tabs.setSelectedComponent(bindingProfilePanel));
        // WHY: the binds file is chosen in File Manager and shown in the Bind Editor - LOAD opens it there, so the press
        // shows its result (Storage S15, D1, Alan, 2026-11-04).
        bindingManagementPanel.setBindEditor(new BindsFileSection.BindEditor() {
            @Override
            public String shown() {
                return bindingProfilePanel.shownFile();
            }

            @Override
            public void load(String file) {
                bindingProfilePanel.load(file);
                tabs.setSelectedComponent(bindingProfilePanel);
            }

            @Override
            public void showRenamed(String file) {
                // WHY no tab switch: the rename was pressed in File Manager, and its result is shown there (Storage
                // S16, Q1, Alan, 2026-11-04).
                bindingProfilePanel.load(file);
            }
        });

        // WHY: Run First-Time Startup Again runs it at once - the user is on the BindForge tab already, so waiting for the
        // next click on it left them to leave and come back (Alan, 2026-11-11, Storage S19).
        bindingManagementPanel.setRunAgain(firstTimeStartup::runAgainNow);
        // WHY: an installation added with its Wine prefix is one more to play, and one removed is one fewer.
        bindingManagementPanel.setInstallListChanged(played::refresh);

        add(applyBar, BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);
        applyBar.onCreateState(state -> editorsUsable(tabs, state.editors()));
        // WHY: the new file is what the user came to edit - left on File Manager, a new player did not know what to do
        // next (Krondor, 2026-12-03). The tabs come alive when the edits are read again, which may be before or after.
        applyBar.onCreated(() -> {
            if (editorsUsable) {
                tabs.setSelectedComponent(bindingProfilePanel);
            } else {
                showEditorWhenUsable = true;
            }
        });
    }

    /**
     * Greys the editor tabs, or brings them back. A greyed tab that is showing gives way to File Manager, so no editor
     * is left on screen with nothing of the user's to edit (Alan, 2026-11-02, Storage S11). The Preset Editor is greyed
     * with them (P4).
     */
    private void editorsUsable(JTabbedPane tabs, boolean usable) {
        editorsUsable = usable;
        for (Component editor : new Component[]{bindingProfilePanel, presetEditorPanel, aliasDesignerPanel}) {
            int index = tabs.indexOfComponent(editor);
            tabs.setEnabledAt(index, usable);
            tabs.setToolTipTextAt(index, usable ? null : getText("bindings.create.tabLocked"));
        }
        presetEditorPanel.setEditorsUsable(usable);
        // WHY: File Manager's Bindings File section opens a file in an editor, so it is greyed with them (S15, D3).
        bindingManagementPanel.setEditorsUsable(usable);
        if (!usable && tabs.getSelectedComponent() != bindingManagementPanel) {
            tabs.setSelectedComponent(bindingManagementPanel);
        }
        if (usable && showEditorWhenUsable) {
            showEditorWhenUsable = false;
            tabs.setSelectedComponent(bindingProfilePanel);
        }
    }

    /**
     * VEGA waits for its controls: shows the Bind Editor's Anomalies tab, which lists the controls it waits for, each
     * with its auto-fix. Opened on whichever sub-tab was showing, a commander held back did not know where to look
     * (Krondor, 2026-12-18). With no binds file of the user's the editors are greyed and File Manager stays. On the EDT.
     */
    public void showVegaControls() {
        if (!editorsUsable) return;
        subTabs.setSelectedComponent(bindingProfilePanel);
        bindingProfilePanel.showAnomalies();
    }

    /**
     * Leaving BindForge - another main tab, or closing Elite-Intel: runs {@code leave} now, later or never, as the user
     * chooses when there are edits not applied (storage.md rule 9). On the EDT.
     */
    public void leave(LeavePrompt.Leaving leaving, Runnable leave) {
        leavePrompt.request(leaving, leave);
    }

    public void dispose() {
        UiBus.unregister(this);
        bindingProfilePanel.dispose();
        presetEditorPanel.dispose();
        bindingManagementPanel.dispose();
        aliasDesignerPanel.dispose();
        applyBar.dispose();
        played.dispose();
    }

    public void initData() {
        bindingsFolder.refresh();
        played.refresh();
        bindingProfilePanel.initData();
        presetEditorPanel.initData();
        bindingManagementPanel.initData();
        aliasDesignerPanel.initData();
    }
}
