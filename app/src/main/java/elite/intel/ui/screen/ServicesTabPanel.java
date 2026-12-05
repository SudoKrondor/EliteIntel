package elite.intel.ui.screen;

import elite.intel.ui.dialog.HudConfirmDialog;
import elite.intel.ui.screen.services.*;
import elite.intel.ui.theme.AppTheme;
import elite.intel.ui.theme.HudPalette;
import elite.intel.ui.widget.HudFooter;
import elite.intel.ui.widget.HudScrollingPage;
import elite.intel.ui.widget.HudUpdateButton;

import javax.swing.*;
import java.awt.*;
import java.util.List;

import static elite.intel.ui.i18n.MultiLingualTextProvider.getText;

public class ServicesTabPanel extends JPanel {

    private static final int AI_TAB_INDEX = 0;

    private final LanguagePanel languagePanel = new LanguagePanel();
    private final AiServicesPanel aiServicesPanel = new AiServicesPanel();
    private final AudioServicesPanel audioPanel = new AudioServicesPanel();
    private final InputServicesPanel inputPanel = new InputServicesPanel();

    private HudUpdateButton updateAppButton;

    // Tracks the previously-selected section tab so the unsaved-changes guard can revert.
    private int lastTabIndex = AI_TAB_INDEX;
    private boolean tabGuardActive = false;

    public ServicesTabPanel() {
        buildUi();
    }

    public void dispose() {
        audioPanel.dispose();
        inputPanel.dispose();
        if (updateAppButton != null) updateAppButton.dispose();
    }

    private void buildUi() {
        setLayout(new BorderLayout(HudPalette.HUD_GAP, HudPalette.HUD_GAP));
        setBackground(HudPalette.HUD_COLOR_ROLE_APPLICATION_BACKGROUND);
        setBorder(AppTheme.hudScreenBorder());

        JTabbedPane tabs = AppTheme.makeSectionTabs();
        tabs.setTabPlacement(JTabbedPane.TOP);
        // Each page scrolls rather than squashing its rows when the window is shorter than it.
        tabs.addTab(getText("settings.tab.aiServices"), HudScrollingPage.scrollPane(aiServicesPanel));
        tabs.addTab(getText("settings.tab.audio"), HudScrollingPage.scrollPane(audioPanel));
        tabs.addTab(getText("settings.tab.comms"), HudScrollingPage.scrollPane(inputPanel));
        tabs.addChangeListener(e -> guardAiServicesTab(tabs));

        updateAppButton = new HudUpdateButton(false);
        JButton backupButton = AppTheme.makeButtonSubtle(getText("settings.appData.backup.button"));
        backupButton.addActionListener(e -> AppDataActions.backUp(this));
        JButton restoreButton = AppTheme.makeButtonSubtle(getText("settings.appData.restore.button"));
        restoreButton.addActionListener(e -> AppDataActions.restore(this));

        // Non-modal footer: no BACK, no status - the app-wide actions on the right (shared rail).
        JPanel footer = HudFooter.build(false, null, null, List.of(backupButton, restoreButton, updateAppButton));

        add(languagePanel, BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);
        add(footer, BorderLayout.SOUTH);
    }

    public void initData() {
        languagePanel.initData();
        aiServicesPanel.initData();
        audioPanel.initData();
        inputPanel.initData();
    }

    /**
     * When leaving the AI Services tab with unsaved edits, prompts to Save / Discard / Keep editing.
     * Save or Discard let the switch proceed; Keep editing (or an aborted save) reverts the selection.
     */
    private void guardAiServicesTab(JTabbedPane tabs) {
        if (tabGuardActive) return;
        int newIndex = tabs.getSelectedIndex();
        if (lastTabIndex == AI_TAB_INDEX && newIndex != AI_TAB_INDEX && aiServicesPanel.isDirty()) {
            HudConfirmDialog.Result choice = HudConfirmDialog.show(
                    this,
                    getText("settings.ai.unsaved.title"),
                    getText("settings.ai.unsaved.message"),
                    getText("button.save"),                 // primary
                    getText("settings.ai.discardChanges"),  // extra
                    getText("settings.ai.keepEditing"));    // dismiss
            if (choice == HudConfirmDialog.Result.PRIMARY) {        // Save
                if (!aiServicesPanel.save()) {
                    revertToAiTab(tabs);
                    return;
                }
            } else if (choice == HudConfirmDialog.Result.EXTRA) {   // Discard
                aiServicesPanel.reload();
            } else {                                                // Keep editing / closed
                revertToAiTab(tabs);
                return;
            }
        }
        lastTabIndex = tabs.getSelectedIndex();
    }

    private void revertToAiTab(JTabbedPane tabs) {
        tabGuardActive = true;
        tabs.setSelectedIndex(AI_TAB_INDEX);
        tabGuardActive = false;
        lastTabIndex = AI_TAB_INDEX;
    }
}
