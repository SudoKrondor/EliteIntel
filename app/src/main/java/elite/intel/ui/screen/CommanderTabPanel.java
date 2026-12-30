package elite.intel.ui.screen;

import com.google.common.eventbus.Subscribe;
import elite.intel.ai.mouth.RadioVoicing;
import elite.intel.session.SystemSession;
import elite.intel.ai.brain.inference.lmstudio.install.LmStudioHost;
import elite.intel.announcements.Announcement;
import elite.intel.announcements.AnnouncementGroup;
import elite.intel.bindforge.rules.KeyAccess;
import elite.intel.db.dao.ShipDao;
import elite.intel.db.dao.ShipSettingsDao;
import elite.intel.db.managers.AnnouncementManager;
import elite.intel.db.managers.FoldedGroupsManager;
import elite.intel.db.managers.GlobalSettingsManager;
import elite.intel.db.managers.ShipLoadoutManager;
import elite.intel.db.managers.ShipManager;
import elite.intel.db.managers.ShipSettingsManager;
import elite.intel.eventbus.UiBus;
import elite.intel.gameapi.DataDirectoryValidator;
import elite.intel.gameapi.carrier.OurCarriers;
import elite.intel.gameapi.journal.events.dto.shiploadout.LoadoutConverter;
import elite.intel.gameapi.journal.events.dto.shiploadout.ShipLoadOutDto;
import elite.intel.gameapi.weapons.Armament;
import elite.intel.session.PlayerSession;
import elite.intel.ui.dialog.HudConfirmDialog;
import elite.intel.ui.dialog.JournalImportDialog;
import elite.intel.ui.event.AppLogEvent;
import elite.intel.ui.event.CommanderChangedEvent;
import elite.intel.ui.event.TTSProviderChangedEvent;
import elite.intel.ui.i18n.LocalizedNumbers;
import elite.intel.ui.overlay.NativeHudOverlay;
import elite.intel.ui.screen.settings.CarrierSettingsPopup;
import elite.intel.ui.screen.settings.SettingsPopup;
import elite.intel.ui.screen.settings.ShipSettingsPopup;
import elite.intel.ui.theme.AppTheme;
import elite.intel.ui.theme.HudGlyphs;
import elite.intel.ui.theme.HudPalette;
import elite.intel.ui.widget.*;
import elite.intel.util.AppPaths;
import elite.intel.ui.screen.colorthemes.ColorThemesTabPanel;
import org.apache.logging.log4j.LogManager;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.TableCellEditor;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableColumn;
import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.util.*;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;
import java.util.function.Function;

import static elite.intel.ui.i18n.MultiLingualTextProvider.getText;
import static elite.intel.ui.theme.AppTheme.*;
import static elite.intel.ui.theme.HudForms.*;
import static elite.intel.ui.theme.HudPalette.*;
import static org.apache.commons.lang3.StringUtils.trimToNull;

public class CommanderTabPanel extends JPanel {

    private static final int COL_SHIP = 0;
    private static final int COL_SHIP_MAKE = 1;
    private static final int COL_DPS = 2;
    private static final int COL_GEAR = 3;
    private static final int COMMANDER_NAME_COLUMNS = 24;

    private final PlayerSession playerSession = PlayerSession.getInstance();

    private JTextField playerAltNameField;
    private JCheckBox addressMeBox;
    private JTextField journalDirField;
    private ToggleTreePanel shipSettingsPanel;
    /** Global Ship Settings' FSD toggle, kept so a declined warning can untick its box. */
    private SettingToggle fsdToggle;
    private ToggleTreePanel announcementsPanel;
    /** Above the announcement groups, for it covers them all; kept so a declined warning can untick its box. */
    private final SettingToggle variedWordingToggle = SettingToggle.of("announcements.variedWording",
            AnnouncementManager.getInstance()::isWordingVaried, this::writeVariedWording);
    private ExoMasteryTabPanel exoMasteryPanel;
    private MassacreSetsTabPanel massacreSetsPanel;
    private LocationBookmarksTabPanel bookmarksPanel;
    /** The section tabs, read and set across a rebuild for a colour theme ({@link #selectedSection}). */
    private JTabbedPane sectionTabs;
    private JTable fleetTable;
    private FleetTableModel fleetTableModel;

    public CommanderTabPanel() {
        buildUi();
        UiBus.register(this);
    }

    /** Leaves the UI bus, with the sections that joined it: the window is being rebuilt. On the EDT. */
    public void dispose() {
        UiBus.unregister(this);
        exoMasteryPanel.dispose();
        massacreSetsPanel.dispose();
        bookmarksPanel.dispose();
    }

    /** The section showing, so a rebuild for a colour theme can come back to it. On the EDT. */
    public int selectedSection() {
        return sectionTabs.getSelectedIndex();
    }

    /** Shows the section {@link #selectedSection} gave, if this build has it. On the EDT. */
    public void selectSection(int index) {
        if (index >= 0 && index < sectionTabs.getTabCount()) sectionTabs.setSelectedIndex(index);
    }

    /**
     * A commander loaded in the game. When it is a different one, the database has already switched to their own
     * file, so the fleet grid, the commander name and every per-commander field must be read again or the tab
     * keeps showing the previous commander's ships.
     */
    @Subscribe
    public void onCommanderChanged(CommanderChangedEvent event) {
        SwingUtilities.invokeLater(() -> {
            if (fleetTable.isEditing()) {
                fleetTable.getCellEditor().cancelCellEditing();
            }
            initData();
        });
    }

    @Subscribe
    public void onTTSProviderChanged(TTSProviderChangedEvent event) {
        SwingUtilities.invokeLater(() -> {
            // The ships' voices were just reset to the new engine's: show the grid as it now is.
            if (fleetTable.isEditing()) {
                fleetTable.getCellEditor().cancelCellEditing();
            }
            initData();
        });
    }

    private void buildUi() {
        setLayout(new BorderLayout());
        setBackground(HUD_COLOR_ROLE_APPLICATION_BACKGROUND);
        setBorder(hudScreenBorder());

        HudSection profileSection = HudSection.flat(getText("player.section.commanderProfile"), new GridBagLayout());
        JPanel profile = profileSection.body();
        GridBagConstraints gbc = baseGbc();

        addLabel(profile, getText("player.commanderName"), gbc, 0);
        playerAltNameField = makeTextField();
        playerAltNameField.setToolTipText(getText("player.commanderName.tooltip"));
        // Wide enough for a name and no wider: the journal folder on this row is the one that needs the room.
        playerAltNameField.setColumns(COMMANDER_NAME_COLUMNS);
        playerAltNameField.setMinimumSize(playerAltNameField.getPreferredSize());
        gbc.gridx = 1;
        profile.add(playerAltNameField, gbc);
        playerAltNameField.addActionListener(e -> saveCommanderName());
        playerAltNameField.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override public void focusLost(java.awt.event.FocusEvent e) { saveCommanderName(); }
        });

        // Beside the name, because it decides what becomes of it: with this off the commander is not
        // addressed at all - no name, no rank, no honorific - rather than addressed some other way.
        addressMeBox = toggle("player.addressMe",
                playerSession.isAddressMeOn(), playerSession::setAddressMeOn);
        addressMeBox.setToolTipText(getText("player.addressMe.tooltip"));
        gbc.gridx = 2;
        profile.add(addressMeBox, gbc);

        gbc.gridx = 3;
        profile.add(makeFieldLabel(getText("player.journalDirectory")), gbc);

        journalDirField = makeTextField();
        journalDirField.setEditable(false);
        addField(profile, journalDirField, gbc, 4, 1.0);

        JButton selectJournalDirButton = makeFieldButton(HudGlyphs.verticalEllipsisIcon(HUD_FIELD_HEIGHT), HUD_FIELD_HEIGHT);
        selectJournalDirButton.setToolTipText(getText("button.select"));
        selectJournalDirButton.addActionListener(e -> chooseJournalDir());
        // Compact square picker - fixed size, do not stretch like a field.
        gbc.gridx = 5;
        gbc.weightx = 0;
        gbc.fill = GridBagConstraints.NONE;
        profile.add(selectJournalDirButton, gbc);

        // On the commander's own row: what an import teaches - their contracts, discoveries, samples - is theirs.
        JButton importJournalsButton = AppTheme.makeButtonSubtle(getText("player.importJournals"));
        importJournalsButton.setToolTipText(getText("player.importJournals.tooltip"));
        importJournalsButton.addActionListener(e -> JournalImportDialog.open(this));
        gbc.gridx = 6;
        profile.add(importJournalsButton, gbc);

        fleetTableModel = new FleetTableModel();
        // Ships and carriers share the grid. Who speaks aboard a ship - VEGA and its crew - and the voice a
        // carrier's traffic control answers on are set in each row's settings dialog, behind the gear.
        fleetTable = new JTable(fleetTableModel);
        HudTable.style(fleetTable);
        fleetTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        fleetTable.getColumnModel().getColumn(COL_SHIP).setCellRenderer(new HudTable.ValueCellRenderer());
        fleetTable.getColumnModel().getColumn(COL_SHIP_MAKE).setCellRenderer(new HudTable.ValueCellRenderer());
        fleetTable.getColumnModel().getColumn(COL_DPS).setCellRenderer(new HudTable.ValueCellRenderer());
        fleetTable.getColumnModel().getColumn(COL_GEAR).setCellRenderer(new GearButtonRenderer());
        fleetTable.getColumnModel().getColumn(COL_GEAR).setCellEditor(new GearButtonEditor());

        fleetTable.getColumnModel().getColumn(COL_SHIP).setPreferredWidth(200);
        fleetTable.getColumnModel().getColumn(COL_SHIP_MAKE).setPreferredWidth(150);
        fleetTable.getColumnModel().getColumn(COL_DPS).setPreferredWidth(110);
        TableColumn gearCol = fleetTable.getColumnModel().getColumn(COL_GEAR);
        gearCol.setPreferredWidth(HUD_TABLE_ROW_HEIGHT + 4);
        gearCol.setMaxWidth(HUD_TABLE_ROW_HEIGHT + 10);

        JPanel fleetTab = transparentPanel(new BorderLayout());
        fleetTab.setBorder(new EmptyBorder(HUD_GAP, 0, 0, 0));
        fleetTab.add(HudTable.dataPlaneScrollPane(fleetTable), BorderLayout.CENTER);

        // The fleet grid is the one that grows with the window, so the tabs take the centre and the
        // toggle pages sit at the top of theirs.
        JTabbedPane tabs = AppTheme.makeSectionTabs();
        sectionTabs = tabs;
        tabs.setTabPlacement(JTabbedPane.TOP);
        tabs.addTab(getText("player.tab.fleetManagement"), fleetTab);
        tabs.addTab(getText("player.tab.globalShipSettings"), HudScrollingPage.scrollPane(buildShipSettingsPanel()));
        tabs.addTab(getText("player.tab.announcements"), HudScrollingPage.scrollPane(buildAnnouncementsPanel()));
        exoMasteryPanel = new ExoMasteryTabPanel();
        tabs.addTab(getText("player.tab.exoMastery"), HudScrollingPage.scrollPane(exoMasteryPanel));
        massacreSetsPanel = new MassacreSetsTabPanel();
        tabs.addTab(getText("player.tab.massacreSets"), HudScrollingPage.scrollPane(massacreSetsPanel));
        // Like the fleet grid, a table that grows with the window: no scrolling page around it.
        bookmarksPanel = new LocationBookmarksTabPanel();
        tabs.addTab(getText("player.tab.bookmarks"), bookmarksPanel);
        colorThemesTab().ifPresent(tab -> tabs.addTab(getText("player.tab.colorThemes"), tab));

        JPanel tabsHolder = transparentPanel(new BorderLayout());
        tabsHolder.setBorder(new EmptyBorder(HUD_GAP, 0, 0, 0));
        tabsHolder.add(tabs, BorderLayout.CENTER);

        add(profileSection, BorderLayout.NORTH);
        add(tabsHolder, BorderLayout.CENTER);
    }

    /**
     * A labelled checkbox that writes straight back to the setting it reads.
     */
    private static JCheckBox toggle(String labelKey, boolean selected, Consumer<Boolean> onChange) {
        JCheckBox box = makeCheckBox(getText(labelKey), selected);
        box.addActionListener(e -> onChange.accept(box.isSelected()));
        return box;
    }


    /**
     * Ship automation toggles, all backed by {@link GlobalSettingsManager}. Announcements live on their own
     * tab, including the jump-related ones that used to sit in this grid's third column.
     */
    private ToggleTreePanel buildShipSettingsPanel() {
        GlobalSettingsManager mgr = GlobalSettingsManager.getInstance();
        fsdToggle = SettingToggle.of("automation.useFsdToggle", mgr::getUseFsdToggle, this::writeFsdToggle);
        shipSettingsPanel = new ToggleTreePanel(List.of(
                SettingToggle.of("automation.autoSpeedUpForFtl", mgr::getAutoSpeedUpForFtl, mgr::setAutoSpeedUpForFtl),
                SettingToggle.of("automation.autoLightsOffForFtl", mgr::getAutoLightsForFtl, mgr::setAutoLightsForFtl),
                SettingToggle.of("automation.autoNightVisionOffForFtl", mgr::getAutoNightVisionOff, mgr::setAutoNightVisionOffForSrv),
                SettingToggle.of("automation.autoHardpointsRetractForFtl", mgr::getAutoHardpointsRetractForFtl, mgr::setAutoHardpointsRetractForFtl),
                SettingToggle.of("automation.autoLandingGearUpForFtl", mgr::getAutoLandingGearUpForFtl, mgr::setAutoLandingGearUpForFtl),
                SettingToggle.of("automation.autoCargoScoopRetractForFtl", mgr::getAutoCargoScoopRetractForFtl, mgr::setAutoCargoScoopRetractForFtl),
                SettingToggle.of("automation.autoGearUpOnTakeOff", mgr::getAutoGearUpOnTakeOff, mgr::setAutoGearUpOnTakeOff),
                SettingToggle.of("automation.autoLightsOffForSrvDeployment", mgr::getAutoLightsOffForSrvDeployment, mgr::setAutoLightsOffForSrvDeployment),
                SettingToggle.of("automation.autoPlotNextNeutronJump", mgr::getAutoPlotNextNeutronJump, mgr::setAutoPlotNextNeutronJump),
                fsdToggle,
                SettingToggle.of("automation.hudHideInMap", mgr::getHudHideInMap,
                        on -> writeHudAutoHide(mgr::setHudHideInMap, on)),
                SettingToggle.of("automation.hudHideInStationServices", mgr::getHudHideInStationServices,
                        on -> writeHudAutoHide(mgr::setHudHideInStationServices, on)),
                SettingToggle.of("automation.hudHideWhenGameUnfocused", mgr::getHudHideWhenGameUnfocused,
                        on -> writeHudAutoHide(mgr::setHudHideWhenGameUnfocused, on))));
        return shipSettingsPanel;
    }

    /**
     * Stores one of the HUD overlay's auto-hide settings and applies it to the overlay already on screen, so the
     * commander sees the effect without restarting it.
     */
    private static void writeHudAutoHide(Consumer<Boolean> store, boolean on) {
        store.accept(on);
        NativeHudOverlay.autoHideSettingsChanged();
    }

    /**
     * Turns the FSD toggle on only once the commander has read what it does: with it on the game, not the app, decides
     * whether "supercruise" or "jump" ends in supercruise or hyperspace, which catches out anyone who has not met the
     * game's Toggle Frame Shift Drive. Turning it off needs no warning. Declined, the box goes back to off.
     */
    private void writeFsdToggle(boolean on) {
        GlobalSettingsManager mgr = GlobalSettingsManager.getInstance();
        if (on && !HudConfirmDialog.confirm(this, getText("automation.useFsdToggle.warning.title"),
                getText("automation.useFsdToggle.warning.message"),
                getText("automation.useFsdToggle.warning.confirm"), getText("button.cancel"))) {
            shipSettingsPanel.checkBox(fsdToggle).setSelected(false);
            return;
        }
        mgr.setUseFsdToggle(on);
    }

    /**
     * Has the AI reword the announcements only once a commander whose AI is billed or limited by the token has read
     * that each of them becomes a request. A model on their own hardware costs nothing, so nothing is asked. Declined,
     * the box goes back to off.
     */
    private void writeVariedWording(boolean on) {
        if (on && !LmStudioHost.brainIsLocal(SystemSession.getInstance())
                && !HudConfirmDialog.confirm(this, getText("announcements.variedWording.warning.title"),
                getText("announcements.variedWording.warning.message"),
                getText("announcements.variedWording.warning.confirm"), getText("button.cancel"))) {
            announcementsPanel.checkBox(variedWordingToggle).setSelected(false);
            return;
        }
        AnnouncementManager.getInstance().setWordingVaried(on);
    }

    private ToggleTreePanel buildAnnouncementsPanel() {
        FoldedGroupsManager folded = FoldedGroupsManager.getInstance();
        List<SettingToggle> page = new ArrayList<>();
        page.add(variedWordingToggle);
        page.addAll(announcementToggles());
        announcementsPanel = new ToggleTreePanel(page,
                new ToggleTreePanel.Folding(folded::isFolded, folded::setFolded));
        return announcementsPanel;
    }

    /**
     * Every spoken-announcement toggle, in one place, below the wording option that covers them all, grouped by what the line is about. The groups are the same
     * whether or not a ship has a crew: they follow the announcement, not the voice.
     * <p>
     * Every group and line is a switch of {@link AnnouncementManager}, which answers for both at once, so a line under
     * a group that is off is silent and not only greyed out. The voice commands flip the same switches, which is why
     * {@link #initData()} refreshes the page: one may have moved while the tab was not visible.
     * <p>
     * What hangs under a line is the code's tree too: {@code StartJumpSubscriber} and {@code JumpCompletedSubscriber}
     * say nothing at all while the route toggle is off, whatever the {@link GlobalSettingsManager} switches under it
     * say, and the fuel-star clause is only ever spoken as part of the remaining-jumps line. A dependent listed here
     * that the subscribers did not honour would be shown greyed out while still speaking.
     */
    static List<SettingToggle> announcementToggles() {
        GlobalSettingsManager mgr = GlobalSettingsManager.getInstance();
        return List.of(
                group("announcements.group.combat", AnnouncementGroup.COMBAT,
                        line("announcements.targets", Announcement.TARGETS),
                        line("announcements.crimes", Announcement.CRIMES),
                        line("announcements.pirateAlert", Announcement.PIRATE_ALERT),
                        line("announcements.kills", Announcement.KILLS,
                                SettingToggle.of("announcements.aiBountyKillGloat",
                                        mgr::getAiBountyKillGloat, mgr::setAiBountyKillGloat))),
                group("announcements.group.exploration", AnnouncementGroup.EXPLORATION,
                        line("announcements.discovery", Announcement.DISCOVERIES),
                        line("announcements.newDiscoveries", Announcement.NEW_DISCOVERIES),
                        line("announcements.sampleDistance", Announcement.SAMPLE_DISTANCE)),
                group("announcements.group.navigation", AnnouncementGroup.NAVIGATION,
                        line("announcements.planetaryApproach", Announcement.PLANETARY_APPROACH),
                        line("announcements.touchdown", Announcement.TOUCHDOWN),
                        line("announcements.threatLevel", Announcement.THREAT_LEVEL),
                        line("announcements.glide", Announcement.GLIDE),
                        line("announcements.shipDistance", Announcement.SHIP_DISTANCE),
                        line("announcements.neutronBoost", Announcement.NEUTRON_BOOST),
                        line("announcements.carrierJumps", Announcement.CARRIER_JUMPS),
                        line("announcements.route", Announcement.ROUTE,
                                SettingToggle.of("automation.announceJumpRoute", mgr::getAnnounceJumpRoute, mgr::setAnnounceJumpRoute),
                                SettingToggle.of("automation.announceJumpTraffic", mgr::getAnnounceJumpTraffic, mgr::setAnnounceJumpTraffic),
                                SettingToggle.of("automation.announceJumpDeaths", mgr::getAnnounceJumpDeaths, mgr::setAnnounceJumpDeaths),
                                SettingToggle.of("automation.announceArrival", mgr::getAnnounceArrival, mgr::setAnnounceArrival),
                                SettingToggle.of("automation.announceRemainingJumps", mgr::getAnnounceRemainingJumps, mgr::setAnnounceRemainingJumps,
                                        SettingToggle.of("automation.announceFuelAvailable", mgr::getAnnounceFuelAvailable, mgr::setAnnounceFuelAvailable)))),
                group("announcements.group.tradeAndMining", AnnouncementGroup.TRADE_AND_MINING,
                        line("announcements.mining", Announcement.MINING),
                        line("announcements.cargoScoopPickup", Announcement.CARGO_SCOOP_PICKUPS),
                        line("announcements.sales", Announcement.SALES),
                        line("announcements.tradeRoute", Announcement.TRADE_ROUTE),
                        line("announcements.constructionMarket", Announcement.CONSTRUCTION_MARKET)),
                group("announcements.group.general", AnnouncementGroup.GENERAL,
                        line("announcements.missions", Announcement.MISSIONS),
                        line("announcements.finance", Announcement.FINANCE),
                        line("announcements.promotions", Announcement.PROMOTIONS),
                        line("announcements.social", Announcement.SOCIAL),
                        line("announcements.welcomeBack", Announcement.WELCOME_BACK),
                        line("announcements.newShip", Announcement.NEW_SHIP),
                        line("announcements.shipIntroduction", Announcement.SHIP_INTRODUCTION),
                        line("announcements.radioTransmissions", Announcement.RADIO,
                                SettingToggle.of("announcements.aiRespondsToPirateScan",
                                        mgr::getAiRespondsToPirateScan, mgr::setAiRespondsToPirateScan))));
    }

    private static SettingToggle group(String labelKey, AnnouncementGroup group, SettingToggle... lines) {
        AnnouncementManager announcements = AnnouncementManager.getInstance();
        return SettingToggle.of(labelKey, () -> announcements.isOn(group), on -> announcements.setOn(group, on), lines);
    }

    private static SettingToggle line(String labelKey, Announcement announcement, SettingToggle... dependents) {
        AnnouncementManager announcements = AnnouncementManager.getInstance();
        return SettingToggle.of(labelKey, () -> announcements.isOn(announcement),
                on -> announcements.setOn(announcement, on), dependents);
    }

    public void initData() {
        playerAltNameField.setText(
                playerSession.getAlternativeName() != null ? playerSession.getAlternativeName() : "");
        addressMeBox.setSelected(playerSession.isAddressMeOn());
        showJournalDir();

        // A voice command (toggle_all_announcements and friends) can flip these behind the UI's back.
        shipSettingsPanel.refresh();
        announcementsPanel.refresh();
        exoMasteryPanel.initData();
        massacreSetsPanel.initData();

        String commanderName = playerSession.getInGameName();
        List<ShipDao.Ship> ships = new ArrayList<>(ShipManager.getInstance().getFleet(commanderName));
        ships.sort((a, b) -> displayShipName(a).compareToIgnoreCase(displayShipName(b)));

        // Each ship's latest build, kept since builds were first stored: a ship not boarded since has none.
        Map<Integer, ShipLoadOutDto> builds = ShipLoadoutManager.getInstance().builds();
        List<FleetRow> rows = new ArrayList<>(ships.size() + 2);
        ships.forEach(ship -> rows.add(new ShipRow(ship, armamentCell(builds.get(ship.getShipId())))));
        // The carriers go last rather than into the name sort: there are at most two of them, and a
        // commander looking for their carrier expects it in the same place every time.
        OurCarriers.known().forEach(carrier -> rows.add(new CarrierRow(carrier)));

        fleetTableModel.setRows(rows);
        fleetTableModel.fireTableDataChanged();
    }

    static String displayShipName(ShipDao.Ship ship) {
        String displayName = LoadoutConverter.toDisplayShipName(ship.getShipName(), ship.getShipIdentifier());
        return displayName == null ? getText("player.fleet.unknown") : displayName;
    }

    static String shipMakeName(ShipDao.Ship ship) {
        String resolved = LoadoutConverter.toDisplayShipName(null, ship.getShipIdentifier());
        return resolved != null ? resolved : getText("player.fleet.unknown");
    }

    private void saveCommanderName() {
        String current = playerAltNameField.getText();
        String stored = playerSession.getAlternativeName();
        // The field loses focus on every tab switch; only persist (and log) when the value actually
        // changed, so an untouched name does not spam "Commander name saved" into the log.
        if (current.equals(stored == null ? "" : stored)) return;
        playerSession.setAlternativeName(current);
        UiBus.publish(new AppLogEvent("Commander name saved"));
    }

    /**
     * The field shares its row with the rest of the profile and is read-only, so a long path can be clipped with
     * no way to scroll it: the tooltip carries the whole of it.
     */
    private void showJournalDir() {
        String path = playerSession.getJournalPath().toString();
        journalDirField.setText(path);
        journalDirField.setToolTipText(path + " - " + getText("player.journalDirectory.tooltip"));
    }

    private void chooseJournalDir() {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        chooser.setDialogTitle(getText("player.journalDirectory.dialog"));
        String current = playerSession.getJournalPath().toString();
        if (!current.isBlank()) chooser.setCurrentDirectory(new File(current).getParentFile());
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            String path = chooser.getSelectedFile().getAbsolutePath();
            // A quoted path pasted into the chooser's file-name box comes back appended to the folder on
            // show, quotes and all. Storing that made every later read throw and the window stop opening,
            // so a choice that cannot be used is refused here rather than saved.
            if (!playerSession.setJournalPath(path)) {
                UiBus.publish(new AppLogEvent(getText("player.journalDirectory.unusable")));
                DataDirectoryValidator.warnUnusable(DataDirectoryValidator.DirectoryKind.JOURNAL);
                return;
            }
            showJournalDir();
            UiBus.publish(new AppLogEvent("Journal directory updated"));
            DataDirectoryValidator.validateAndWarn(playerSession.getJournalPath(), DataDirectoryValidator.DirectoryKind.JOURNAL);
        }
    }

    // -------------------------------------------------------------------------

    /**
     * The DPS cell for a ship's build: its raw DPS rounded, with a "+" when some weapon's DPS cannot be told (the
     * figure is then a floor), "?" when none can; otherwise (Mining Rig) or (Civilian). Empty when the ship has
     * not been boarded since builds were kept.
     */
    static String armamentCell(ShipLoadOutDto build) {
        if (build == null) return "";
        Armament armament = Armament.of(build);
        return switch (armament.kind()) {
            case ARMED -> !armament.hasKnownDps() ? "?"
                    : LocalizedNumbers.grouped(Math.round(armament.total())) + (armament.complete() ? "" : "+");
            case MINING_RIG -> getText("player.fleet.dps.miningRig");
            case CIVILIAN -> getText("player.fleet.dps.civilian");
        };
    }

    /**
     * One line of the fleet grid. Ships and carriers share the grid and its gear: a ship's gear opens the ship
     * settings (who speaks aboard - VEGA and its crew - and how the hull behaves), a carrier's opens the one voice
     * its traffic control answers on. A carrier has no crew. See {@link CarrierRow}.
     */
    interface FleetRow {
        String name();

        /**
         * What kind of thing this is, for the second column: the ship's make, or which carrier it is.
         */
        String kind();

        /** The DPS column: the ship's raw DPS, or what it is when it carries no weapon. Empty for a carrier. */
        default String armament() {
            return "";
        }

        /**
         * Reads what the row's gear opens and hands back how to build that dialog on the EDT. Off the EDT: a ship's honk
         * row looks its triggers up in the binds file, which is read from the disk while the services are stopped.
         */
        Function<Component, SettingsPopup> readSettings();

        /**
         * What the gear opens, as its tooltip. WHY: the voice used to be a column of this grid, and a commander
         * looking for it there must be told where it went.
         */
        String settingsTooltip();
    }

    private record ShipRow(ShipDao.Ship ship, String armament) implements FleetRow {
        @Override
        public String name() {
            return displayShipName(ship);
        }

        @Override
        public String kind() {
            return shipMakeName(ship);
        }

        @Override
        public Function<Component, SettingsPopup> readSettings() {
            ShipSettingsDao.ShipSettings settings = ShipSettingsManager.getInstance().getSettings(ship.getShipId());
            Map<Integer, KeyAccess> triggerAccess = ShipSettingsPopup.triggerAccess();
            return owner -> ShipSettingsPopup.create(owner, ship, name(), settings, triggerAccess);
        }

        @Override
        public String settingsTooltip() {
            return getText("player.fleet.settings.ship.tooltip");
        }
    }

    /**
     * A fleet or squadron carrier. Its voice is a radio-engine voice, set in its own settings dialog: traffic
     * control comes over the comms channel, which the main mouth never speaks on (see {@code RadioVoicing}).
     */
    private record CarrierRow(OurCarriers.Ours carrier) implements FleetRow {
        @Override
        public String name() {
            String carrierName = trimToNull(carrier.data().getCarrierName());
            String callSign = trimToNull(carrier.data().getCallSign());
            if (carrierName == null) return callSign == null ? getText("player.fleet.unknown") : callSign;
            return callSign == null ? carrierName : carrierName + " " + callSign;
        }

        @Override
        public String kind() {
            return getText(carrier.kind() == OurCarriers.Kind.FLEET
                    ? "player.fleet.fleetCarrier"
                    : "player.fleet.squadronCarrier");
        }

        @Override
        public Function<Component, SettingsPopup> readSettings() {
            return owner -> CarrierSettingsPopup.create(owner, carrier, name());
        }

        @Override
        public String settingsTooltip() {
            return getText("player.fleet.settings.carrier.tooltip");
        }
    }

    /** Table model for the fleet grid. */
    private static class FleetTableModel extends AbstractTableModel {
        private final String[] columnNames = {
                getText("player.fleet.ship"),
                getText("player.fleet.shipMake"),
                getText("player.fleet.dps"),
                ""
        };
        private List<FleetRow> rows = Collections.emptyList();

        void setRows(List<FleetRow> rows) {
            this.rows = rows;
        }

        @Override public int getRowCount()    { return rows.size(); }

        @Override
        public int getColumnCount() {
            return columnNames.length;
        }
        @Override public String getColumnName(int col) { return columnNames[col]; }

        @Override
        public Class<?> getColumnClass(int col) {
            return col == COL_GEAR ? Object.class : String.class;
        }

        /** Only the gear: everything a row has to set lives in the dialog behind it. */
        @Override
        public boolean isCellEditable(int row, int col) {
            return col == COL_GEAR;
        }

        @Override
        public Object getValueAt(int row, int col) {
            FleetRow fleetRow = rows.get(row);
            return switch (col) {
                case COL_SHIP -> fleetRow.name();
                case COL_SHIP_MAKE -> fleetRow.kind();
                case COL_DPS -> fleetRow.armament();
                case COL_GEAR -> fleetRow;
                default -> null;
            };
        }
    }

    // -------------------------------------------------------------------------

    /** Shared appearance of a fleet gear cell (section 6: borderless raster icon + per-row tint).
     *  Composition: the renderer and editor hold a GearCell and delegate the painting to it. */
    private static class GearCell {
        final JPanel panel = new JPanel(new BorderLayout());
        final JButton gear = new JButton();
        private final ImageIcon gearBase =
                HudGlyphs.scaledIcon(CommanderTabPanel.class, "/images/setting.png", HUD_ICON_TABLE);
        private ImageIcon gearOrange;
        private ImageIcon gearDark;

        GearCell() {
            gear.setOpaque(false);
            gear.setContentAreaFilled(false);
            gear.setBorderPainted(false);
            gear.setFocusPainted(false);
            gear.setHorizontalAlignment(SwingConstants.CENTER);
            panel.add(gear, BorderLayout.CENTER);
        }

        private ImageIcon gearIcon(boolean selected) {
            if (selected) {
                if (gearDark == null)
                    gearDark = HudGlyphs.tintIcon(gearBase, HUD_ICON_TABLE, HUD_ICON_TABLE, HudPalette.HUD_COLOR_ROLE_SELECTED_TEXT);
                return gearDark;
            }
            if (gearOrange == null)
                gearOrange = HudGlyphs.tintIcon(gearBase, HUD_ICON_TABLE, HUD_ICON_TABLE, HudPalette.HUD_COLOR_ROLE_CONTROL_DECORATION);
            return gearOrange;
        }

        /**
         * Applies the cell appearance for the current selection state and the row's tooltip, and returns the ready
         * panel. The tooltip goes on the panel: that is the component the table asks when the pointer rests on it.
         */
        JPanel apply(boolean isSelected, Object row) {
            panel.setBackground(isSelected ? HUD_COLOR_ROLE_ACCENT_FILL : HUD_COLOR_ROLE_TABLE_CELL_BACKGROUND);
            panel.setOpaque(true);
            gear.setIcon(gearIcon(isSelected));
            String tooltip = row instanceof FleetRow fleetRow ? fleetRow.settingsTooltip() : null;
            panel.setToolTipText(tooltip);
            gear.setToolTipText(tooltip);
            return panel;
        }
    }

    // -------------------------------------------------------------------------

    /** Stamp renderer for the gear settings button column. */
    private static class GearButtonRenderer implements TableCellRenderer {
        private final GearCell cell = new GearCell();

        @Override
        public Component getTableCellRendererComponent(
                JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int col) {
            return cell.apply(isSelected, value);
        }
    }

    // -------------------------------------------------------------------------

    /**
     * Cell editor that opens the row's settings dialog on a single click. The row's settings are read on a worker first
     * and the dialog built on the EDT once they are in, as BindForge's screens read off the EDT; a second click while
     * one is being read opens nothing more.
     */
    static class GearButtonEditor extends AbstractCellEditor implements TableCellEditor {
        private final GearCell cell = new GearCell();
        private FleetRow currentRow;
        private JTable ownerTable;
        private boolean opening;

        GearButtonEditor() {
            cell.gear.addActionListener(e -> {
                FleetRow row = currentRow;
                JTable table = ownerTable;
                fireEditingStopped();
                if (row != null && !opening) open(row, table);
            });
        }

        private void open(FleetRow row, JTable table) {
            opening = true;
            table.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
            new SwingWorker<Function<Component, SettingsPopup>, Void>() {
                @Override
                protected Function<Component, SettingsPopup> doInBackground() {
                    return row.readSettings();
                }

                @Override
                protected void done() {
                    opening = false;
                    table.setCursor(Cursor.getDefaultCursor());
                    Function<Component, SettingsPopup> build;
                    try {
                        build = get();
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        return;
                    } catch (ExecutionException e) {
                        // WHY only logged: a binds file that cannot be read already reads as no key, so what lands
                        // here is a bug - as before, when it was thrown on the EDT, the dialog does not open.
                        LogManager.getLogger(CommanderTabPanel.class)
                                .error("Could not read the settings of {}", row.name(), e.getCause());
                        return;
                    }
                    SettingsPopup popup = build.apply(table);
                    Window owner = SwingUtilities.getWindowAncestor(table);
                    AppTheme.runWithModalScrim(owner, () -> popup.setVisible(true));
                }
            }.execute();
        }

        @Override public Object getCellEditorValue() { return currentRow; }

        @Override public boolean isCellEditable(EventObject e) { return true; }

        @Override
        public Component getTableCellEditorComponent(
                JTable table, Object value, boolean isSelected, int row, int col) {
            ownerTable = table;
            currentRow = (FleetRow) value;
            JPanel panel = cell.apply(isSelected, value);
            // Defer the click so editCellAt completes before the popup opens and editing stops.
            SwingUtilities.invokeLater(cell.gear::doClick);
            return panel;
        }
    }

    /**
     * The Color Themes tab, or none when the themes folder cannot be made: the rest of the Commander screen must not
     * depend on it.
     */
    private static Optional<JComponent> colorThemesTab() {
        try {
            return Optional.of(new ColorThemesTabPanel(AppPaths.getThemesDir()));
        } catch (IOException e) {
            LogManager.getLogger(CommanderTabPanel.class).error("Could not open the colour themes folder", e);
            return Optional.empty();
        }
    }
}
