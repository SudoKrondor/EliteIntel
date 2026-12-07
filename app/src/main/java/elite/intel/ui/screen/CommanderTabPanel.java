package elite.intel.ui.screen;

import com.google.common.eventbus.Subscribe;
import elite.intel.ai.brain.ShipPersonality;
import elite.intel.ai.mouth.RadioVoicing;
import elite.intel.ai.mouth.TtsProvider;
import elite.intel.ai.mouth.google.GoogleVoiceProvider;
import elite.intel.ai.mouth.google.GoogleVoices;
import elite.intel.ai.mouth.subscribers.events.AiVoxDemoEvent;
import elite.intel.ai.mouth.supertonic.SupertonicVoices;
import elite.intel.db.dao.ShipDao;
import elite.intel.db.dao.ShipSettingsDao;
import elite.intel.db.managers.GlobalSettingsManager;
import elite.intel.db.managers.ShipLoadoutManager;
import elite.intel.db.managers.ShipManager;
import elite.intel.db.managers.ShipSettingsManager;
import elite.intel.eventbus.GameEventBus;
import elite.intel.eventbus.UiBus;
import elite.intel.gameapi.DataDirectoryValidator;
import elite.intel.gameapi.carrier.OurCarriers;
import elite.intel.gameapi.journal.events.dto.shiploadout.LoadoutConverter;
import elite.intel.gameapi.journal.events.dto.shiploadout.ShipLoadOutDto;
import elite.intel.gameapi.weapons.Armament;
import elite.intel.i18n.Language;
import elite.intel.session.PlayerSession;
import elite.intel.session.SystemSession;
import elite.intel.ui.dialog.HudConfirmDialog;
import elite.intel.ui.dialog.JournalImportDialog;
import elite.intel.ui.event.AppLogEvent;
import elite.intel.ui.event.CommanderChangedEvent;
import elite.intel.ui.event.TTSProviderChangedEvent;
import elite.intel.ui.i18n.LocalizedNumbers;
import elite.intel.ui.overlay.NativeHudOverlay;
import elite.intel.ui.screen.settings.SettingsPopup;
import elite.intel.ui.screen.settings.ShipSettingsPopup;
import elite.intel.ui.theme.AppTheme;
import elite.intel.ui.theme.HudGlyphs;
import elite.intel.ui.theme.HudPalette;
import elite.intel.ui.widget.*;
import elite.intel.util.AppPaths;
import elite.intel.util.StringUtls;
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
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Stream;

import static elite.intel.ui.i18n.MultiLingualTextProvider.getText;
import static elite.intel.ui.theme.AppTheme.*;
import static elite.intel.ui.theme.HudForms.*;
import static elite.intel.ui.theme.HudPalette.*;
import static org.apache.commons.lang3.StringUtils.trimToNull;

public class CommanderTabPanel extends JPanel {

    /**
     * The carrier voice column's "no voice picked" entry: traffic control is a different stranger every time,
     * which is what every station on the channel sounds like and what carriers sounded like before this.
     */
    static final String RANDOM_VOICE = "";

    private static final int COL_SHIP = 0;
    private static final int COL_SHIP_MAKE = 1;
    private static final int COL_DPS = 2;
    private static final int COL_VOICE = 3;
    private static final int COL_PERSONALITY = 4;
    private static final int COL_GEAR = 5;
    private static final int COMMANDER_NAME_COLUMNS = 24;

    /**
     * i18n key prefix for {@link ShipPersonality} labels; single owner for the cell renderer and the dropdown editor.
     */
    private static final String PERSONALITY_I18N_PREFIX = "ship.personality.";
    /**
     * Maps a {@link ShipPersonality} enum name to its localized, HUD-cased display label.
     */
    private static String personalityLabel(String enumName) {
        return getText(PERSONALITY_I18N_PREFIX + enumName.toLowerCase(Locale.ROOT))
                .toUpperCase(Locale.ROOT);
    }

    /**
     * Maps a stored voice enum name to a readable label, resolved against the active TTS provider's voices.
     * Google shows "DisplayName - accent · quality": the accent disambiguates voices that share a display
     * name (e.g. Spanish vs Portuguese "Dora"), and the quality tier (HD vs Standard) shows what the selected
     * language actually delivers.
     * Falls back to the raw name when the stored voice is not valid for the active provider (for example after
     * a TTS provider switch).
     */
    private String voiceLabel(String enumName) {
        if (enumName == null) return "";
        try {
            TtsProvider provider = SystemSession.getInstance().getTtsProvider();
            if (provider.isLocal()) {
                return localVoiceLabel(enumName);
            }
            GoogleVoices v = GoogleVoices.valueOf(enumName);
            String base = v.getDisplayName() + " - " + googleVoiceDescriptor(v);
            // Quality is filled off the EDT (resolving a voice may query the provider); until then, no tier.
            String quality = voiceQualityLabels.get(enumName);
            return quality == null ? base : base + " · " + quality;
        } catch (IllegalArgumentException e) {
            return enumName;
        }
    }

    /**
     * Fleet-label descriptor for a Google voice. In English the accent (American/British/Australian) tells the
     * voices apart; in any other language every Google voice is synthesized in that language (its Chirp3-HD
     * character), so only the localized gender is shown instead of a misleading English accent.
     */
    private static String googleVoiceDescriptor(GoogleVoices v) {
        if (SystemSession.getInstance().getLanguage() == Language.EN) {
            return v.getDescription();
        }
        return getText(v.isMale() ? "player.fleet.voice.male" : "player.fleet.voice.female");
    }

    /**
     * Recomputes each Google voice's quality tier (HD vs Standard) for the current language off the EDT, since
     * resolving a voice may query the TTS provider (a listVoices round-trip on first use), then repaints the
     * fleet grid so the labels show the tier. Shown only for a non-English cloud voice once the TTS engine has
     * wired its voice lookup: English is uniformly HD (no tier needed), the local engine's labels carry no
     * tier, and before the lookup is wired resolution is optimistic (so no tier is shown).
     */
    private void refreshVoiceQualityLabels() {
        voiceQualityLabels.clear();
        if (SystemSession.getInstance().useLocalTTS()
                || SystemSession.getInstance().getLanguage() == Language.EN
                || !GoogleVoiceProvider.getInstance().hasVoiceLookup()) {
            return;
        }
        Thread.ofVirtual().start(() -> {
            GoogleVoiceProvider provider = GoogleVoiceProvider.getInstance();
            for (GoogleVoices v : GoogleVoices.values()) {
                voiceQualityLabels.put(v.name(), qualityLabel(provider.getVoiceParams(v.name()).getName()));
            }
            SwingUtilities.invokeLater(() -> {
                if (fleetTable != null) fleetTable.repaint();
            });
        });
    }

    /** HD when the resolved Google voice is a Chirp voice (Chirp3-HD / Chirp-HD); Standard otherwise. */
    private static String qualityLabel(String googleVoiceName) {
        boolean hd = googleVoiceName != null && googleVoiceName.contains("Chirp");
        return getText(hd ? "player.fleet.voice.hd" : "player.fleet.voice.standard");
    }

    private final PlayerSession playerSession = PlayerSession.getInstance();

    private JTextField playerAltNameField;
    private JCheckBox addressMeBox;
    private JTextField journalDirField;
    private ToggleTreePanel shipSettingsPanel;
    /** Global Ship Settings' FSD toggle, kept so a declined warning can untick its box. */
    private SettingToggle fsdToggle;
    private ToggleTreePanel announcementsPanel;
    private ExoMasteryTabPanel exoMasteryPanel;
    private MassacreSetsTabPanel massacreSetsPanel;
    private LocationBookmarksTabPanel bookmarksPanel;
    /** The section tabs, read and set across a rebuild for a colour theme ({@link #selectedSection}). */
    private JTabbedPane sectionTabs;
    private JTable fleetTable;
    private FleetTableModel fleetTableModel;
    /**
     * Voice column for carrier rows: the radio engine's roster, rebuilt whenever the fleet grid reloads.
     */
    private final ComboColumnRenderer carrierVoiceRenderer = new ComboColumnRenderer(this::radioVoiceLabel);
    private final TableCellRenderer emptyCellRenderer = new HudTable.ValueCellRenderer();
    private TableCellEditor carrierVoiceEditor;
    /** Per-voice quality tier label (enum name -> localized "HD"/"Standard") for the current language, filled off-EDT. */
    private final Map<String, String> voiceQualityLabels = new ConcurrentHashMap<>();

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
            // Discard an open fleet combo before replacing its provider-specific editor and model.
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

        fleetTableModel = new FleetTableModel(playerSession);
        // Carrier rows share the grid but not its editors: their voices come from the radio engine's roster,
        // and they have neither a personality nor per-ship settings to open.
        fleetTable = new JTable(fleetTableModel) {
            @Override
            public TableCellRenderer getCellRenderer(int row, int col) {
                if (!fleetTableModel.rowAt(row).isCarrier()) return super.getCellRenderer(row, col);
                return switch (col) {
                    case COL_VOICE -> carrierVoiceRenderer;
                    case COL_PERSONALITY, COL_GEAR -> emptyCellRenderer;
                    default -> super.getCellRenderer(row, col);
                };
            }

            @Override
            public TableCellEditor getCellEditor(int row, int col) {
                if (col == COL_VOICE && carrierVoiceEditor != null && fleetTableModel.rowAt(row).isCarrier()) {
                    return carrierVoiceEditor;
                }
                return super.getCellEditor(row, col);
            }
        };
        HudTable.style(fleetTable);
        fleetTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        fleetTable.getColumnModel().getColumn(COL_SHIP).setCellRenderer(new HudTable.ValueCellRenderer());
        fleetTable.getColumnModel().getColumn(COL_SHIP_MAKE).setCellRenderer(new HudTable.ValueCellRenderer());
        fleetTable.getColumnModel().getColumn(COL_DPS).setCellRenderer(new HudTable.ValueCellRenderer());
        fleetTable.getColumnModel().getColumn(COL_VOICE).setCellRenderer(new ComboColumnRenderer(this::voiceLabel));
        fleetTable.getColumnModel().getColumn(COL_PERSONALITY).setCellRenderer(new ComboColumnRenderer(CommanderTabPanel::personalityLabel));
        fleetTable.getColumnModel().getColumn(COL_GEAR).setCellRenderer(new GearButtonRenderer());
        fleetTable.getColumnModel().getColumn(COL_GEAR).setCellEditor(new GearButtonEditor());

        fleetTable.getColumnModel().getColumn(COL_SHIP).setPreferredWidth(200);
        fleetTable.getColumnModel().getColumn(COL_SHIP_MAKE).setPreferredWidth(150);
        fleetTable.getColumnModel().getColumn(COL_DPS).setPreferredWidth(110);
        fleetTable.getColumnModel().getColumn(COL_VOICE).setPreferredWidth(160);
        fleetTable.getColumnModel().getColumn(COL_PERSONALITY).setPreferredWidth(160);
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

        refreshVoiceQualityLabels(); // initial HD/Standard tiers for the fleet voice list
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
     * Every spoken-announcement toggle, in one place.
     * <p>
     * The standalone ones are backed by {@link PlayerSession} and are the categories the
     * {@code toggle_all_announcements} voice command flips, which is why {@link #initData()} refreshes the
     * page: a voice command may have changed one while the tab was not visible.
     * <p>
     * The route announcements are a tree, and the tree is the code's: {@code StartJumpSubscriber} and
     * {@code JumpCompletedSubscriber} say nothing at all while the route toggle is off, whatever the
     * {@link GlobalSettingsManager} switches under it say, and the fuel-star clause is only ever spoken as
     * part of the remaining-jumps line. A dependent listed here that the subscribers did not honour would
     * be shown greyed out while still speaking.
     */
    private ToggleTreePanel buildAnnouncementsPanel() {
        GlobalSettingsManager mgr = GlobalSettingsManager.getInstance();
        announcementsPanel = new ToggleTreePanel(List.of(
                SettingToggle.of("announcements.discovery",
                        playerSession::isDiscoveryAnnouncementOn, playerSession::setDiscoveryAnnouncementOn),
                SettingToggle.of("announcements.planetaryApproach",
                        playerSession::isPlanetaryApproachAnnouncementOn, playerSession::setPlanetaryApproachAnnouncementOn),
                SettingToggle.of("announcements.radarContact",
                        playerSession::isRadarContactAnnouncementOn, playerSession::setRadarContactAnnouncementOn),
                SettingToggle.of("announcements.mining",
                        playerSession::isMiningAnnouncementOn, playerSession::setMiningAnnouncementOn),
                SettingToggle.of("announcements.cargoScoopPickup",
                        playerSession::isCargoScoopPickupAnnouncementOn, playerSession::setCargoScoopPickupAnnouncementOn),
                SettingToggle.of("announcements.navigation",
                        playerSession::isNavigationAnnouncementOn, playerSession::setNavigationAnnouncementOn),
                SettingToggle.of("announcements.radioTransmissions",
                        playerSession::isRadioTransmissionOn, playerSession::setRadioTransmissionOn,
                        SettingToggle.of("announcements.aiRespondsToPirateScan",
                                mgr::getAiRespondsToPirateScan, mgr::setAiRespondsToPirateScan)),
                SettingToggle.of("announcements.aiBountyKillGloat",
                        mgr::getAiBountyKillGloat, mgr::setAiBountyKillGloat),
                SettingToggle.of("announcements.route",
                        playerSession::isRouteAnnouncementOn, playerSession::setRouteAnnouncementOn,
                        SettingToggle.of("automation.announceJumpRoute", mgr::getAnnounceJumpRoute, mgr::setAnnounceJumpRoute),
                        SettingToggle.of("automation.announceJumpTraffic", mgr::getAnnounceJumpTraffic, mgr::setAnnounceJumpTraffic),
                        SettingToggle.of("automation.announceJumpDeaths", mgr::getAnnounceJumpDeaths, mgr::setAnnounceJumpDeaths),
                        SettingToggle.of("automation.announceArrival", mgr::getAnnounceArrival, mgr::setAnnounceArrival),
                        SettingToggle.of("automation.announceRemainingJumps", mgr::getAnnounceRemainingJumps, mgr::setAnnounceRemainingJumps,
                                SettingToggle.of("automation.announceFuelAvailable", mgr::getAnnounceFuelAvailable, mgr::setAnnounceFuelAvailable)))));
        return announcementsPanel;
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
        List<ShipDao.Ship> ships = (commanderName != null && !commanderName.isBlank())
                ? ShipManager.getInstance().getShipsForCommander(commanderName)
                : ShipManager.getInstance().getAllShips();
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

        // The radio engine follows the game client's language, so this roster is rebuilt with the rest of the grid.
        carrierVoiceEditor = new HudComboCellEditor(new HudComboBox<>(
                radioVoiceOptions(), this::radioVoiceLabel, RANDOM_VOICE::equals));

        // Voice options depend on current TTS provider; rebuild editor on every call. Every voice the active
        // engine has is offered, male and female alike - the picked voice also decides how VEGA
        // speaks of itself (see SystemSession.getVoiceGender()).
        TtsProvider provider = SystemSession.getInstance().getTtsProvider();
        String[] voiceOptions = byGenderThenName(provider, provider.voiceRoster()).toArray(String[]::new);
        // labelFn shows "DisplayName - accent"; getCellEditorValue() still returns the raw enum name to store.
        fleetTable.getColumnModel().getColumn(COL_VOICE)
                .setCellEditor(new HudComboCellEditor(new HudComboBox<>(voiceOptions, this::voiceLabel)));

        String[] personalityOptions =
                Arrays.stream(ShipPersonality.values()).map(Enum::name).toArray(String[]::new);
        // labelFn localizes the dropdown display only; getCellEditorValue() still returns the raw enum name to store.
        fleetTable.getColumnModel().getColumn(COL_PERSONALITY)
                .setCellEditor(new HudComboCellEditor(
                        new HudComboBox<>(personalityOptions, CommanderTabPanel::personalityLabel)));

        refreshVoiceQualityLabels(); // provider/language may have changed; recompute the HD/Standard tiers
    }

    /**
     * Normalizes a stored ship voice to a voice of the active TTS provider, keeping its gender: a voice
     * belonging to another engine (or no voice at all) resolves to this provider's default. That keeps the
     * fleet grid's displayed/selected voice a valid dropdown option and in step with what the active provider
     * actually speaks.
     */
    static String normalizeVoice(String voiceName) {
        return SystemSession.getInstance().getTtsProvider().voiceOrDefault(voiceName);
    }

    /**
     * A Supertonic voice as a label: "DisplayName - gender", with the gender in the app language. Every voice
     * speaks every language, so an accent would mislead.
     */
    private static String localVoiceLabel(String enumName) {
        SupertonicVoices v = SupertonicVoices.valueOf(enumName);
        return v.getDisplayName() + " - " + getText(v.isMale() ? "player.fleet.voice.male" : "player.fleet.voice.female");
    }

    /**
     * The voices a carrier's traffic control can be given: the radio engine's roster, not the main mouth's.
     * A transmission is voiced by the engine {@code RadioVoicing} names - Supertonic - so a Google voice
     * picked here would name a speaker the engine that has to say the line has never heard of.
     */
    private static String[] radioVoiceOptions() {
        return Stream.concat(Stream.of(RANDOM_VOICE), radioVoiceRoster()).toArray(String[]::new);
    }

    /**
     * Every voice the engine that speaks radio may transmit in, by enum name - its ship-only voices left out.
     */
    private static Stream<String> radioVoiceRoster() {
        TtsProvider engine = RadioVoicing.engine();
        return byGenderThenName(engine, engine.radioVoiceRoster());
    }

    /**
     * A roster in the order a voice dropdown lists it: female voices, then male, each alphabetical by the name
     * the commander reads. The engines declare their voices in no order a person can scan.
     */
    private static Stream<String> byGenderThenName(TtsProvider engine, Stream<String> roster) {
        return roster.sorted(Comparator.comparing(engine::voiceGender)
                .thenComparing(voice -> voiceDisplayName(engine, voice), String.CASE_INSENSITIVE_ORDER));
    }

    private static String voiceDisplayName(TtsProvider engine, String voice) {
        return switch (engine) {
            case SUPERTONIC -> SupertonicVoices.valueOf(voice).getDisplayName();
            case GOOGLE -> GoogleVoices.valueOf(voice).getDisplayName();
        };
    }

    /**
     * A carrier's stored voice as the fleet grid must show it - the carrier equivalent of
     * {@link #normalizeVoice}, which does the same job for a ship, against the radio engine's roster rather
     * than the active provider's.
     * <p>
     * No voice stored means the commander never picked one, which is shown as {@code RANDOM_VOICE} and draws a
     * stranger per transmission. A voice the radio engine no longer carries is a different thing: a cast is
     * curated by hand and a voice that breaks immersion is removed from it, so a carrier can hold a name that
     * is no longer offered. That is shown as the engine's default, because that is what
     * {@code SherpaOnnxTTS.resolveVoiceName} will actually speak it in - the grid must not promise a voice the
     * channel will not use.
     * <p>
     * Showing the stale name instead would be worse than cosmetic: these combos are not editable, and
     * {@code JComboBox.setSelectedItem} silently <em>rejects</em> a value its model does not hold, leaving
     * whatever was selected before - so opening that dropdown and clicking away would reassign the carrier to a
     * voice the commander never picked.
     */
    static String carrierVoiceCell(String stored) {
        if (stored == null || stored.isBlank()) return RANDOM_VOICE;
        if (isRadioVoice(stored)) return stored;
        return RadioVoicing.engine().defaultVoiceName();
    }

    private static boolean isRadioVoice(String voiceName) {
        return voiceName != null && radioVoiceRoster().anyMatch(voiceName::equals);
    }

    /**
     * A carrier voice as a label, resolved against the radio engine rather than the active TTS provider.
     */
    private String radioVoiceLabel(String enumName) {
        if (enumName == null || enumName.isEmpty()) return getText("player.fleet.voice.random");
        try {
            return localVoiceLabel(enumName);
        } catch (IllegalArgumentException e) {
            return enumName;
        }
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
     * One line of the fleet grid. Ships and carriers share the voice column and nothing else: a carrier is
     * not crewed by VEGA, so it has no personality and no per-ship settings, only the voice its traffic control
     * answers on. See {@link CarrierRow}.
     */
    private interface FleetRow {
        String name();

        /**
         * What kind of thing this is, for the second column: the ship's make, or which carrier it is.
         */
        String kind();

        String voice();

        /** The DPS column: the ship's raw DPS, or what it is when it carries no weapon. Empty for a carrier. */
        default String armament() {
            return "";
        }

        /**
         * Stores the picked voice and returns the line to audition it with.
         */
        String applyVoice(String voiceName);

        default boolean isCarrier() {
            return false;
        }

        default ShipDao.Ship ship() {
            return null;
        }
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
        public String voice() {
            return normalizeVoice(ship.getVoice());
        }

        @Override
        public String applyVoice(String voiceName) {
            ship.setVoice(voiceName);
            ShipManager.getInstance().saveShip(ship);
            String speakerName = trimToNull(name());
            return StringUtls.shipIntroduction(speakerName == null ? voiceName : speakerName);
        }
    }

    /**
     * A fleet or squadron carrier. Its voice is a radio-engine voice, not a ship voice: traffic control comes
     * over the comms channel, which the main mouth never speaks on (see {@code RadioVoicing}). The stored
     * value is null when the commander has not picked one, which is what draws a stranger at random - the
     * behaviour every transmission had before this column existed.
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
        public String voice() {
            return carrierVoiceCell(carrier.data().getVoice());
        }

        @Override
        public String applyVoice(String voiceName) {
            boolean random = RANDOM_VOICE.equals(voiceName);
            carrier.update(data -> data.setVoice(random ? null : voiceName));
            return random
                    ? null
                    : StringUtls.carrierTrafficControl(carrier.data().getCarrierName());
        }

        @Override
        public boolean isCarrier() {
            return true;
        }
    }

    /** Table model for the fleet voice configuration grid. */
    private static class FleetTableModel extends AbstractTableModel {
        private final PlayerSession playerSession;
        private final String[] columnNames;
        private List<FleetRow> rows = Collections.emptyList();

        FleetTableModel(PlayerSession playerSession) {
            this.playerSession = playerSession;
            columnNames = new String[]{
                    getText("player.fleet.ship"),
                    getText("player.fleet.shipMake"),
                    getText("player.fleet.dps"),
                    getText("player.fleet.voice"),
                    getText("player.fleet.personality"),
                    ""
            };
        }

        void setRows(List<FleetRow> rows) {
            this.rows = rows;
        }

        FleetRow rowAt(int row) {
            return rows.get(row);
        }

        @Override public int getRowCount()    { return rows.size(); }

        @Override
        public int getColumnCount() {
            return 6;
        }
        @Override public String getColumnName(int col) { return columnNames[col]; }

        @Override
        public Class<?> getColumnClass(int col) {
            return col == COL_GEAR ? Object.class : String.class;
        }

        @Override
        public boolean isCellEditable(int row, int col) {
            if (col < COL_VOICE) return false;
            // A carrier has a voice and nothing else to configure here.
            return col == COL_VOICE || !rows.get(row).isCarrier();
        }

        @Override
        public Object getValueAt(int row, int col) {
            FleetRow fleetRow = rows.get(row);
            return switch (col) {
                case COL_SHIP -> fleetRow.name();
                case COL_SHIP_MAKE -> fleetRow.kind();
                case COL_DPS -> fleetRow.armament();
                case COL_VOICE -> fleetRow.voice();
                case COL_PERSONALITY -> fleetRow.isCarrier() ? "" : fleetRow.ship().getPersonality();
                case COL_GEAR -> fleetRow.ship();
                default -> null;
            };
        }

        @Override
        public void setValueAt(Object value, int row, int col) {
            FleetRow fleetRow = rows.get(row);
            switch (col) {
                case COL_VOICE -> {
                    String voiceName = (String) value;
                    String audition = fleetRow.applyVoice(voiceName);
                    // A carrier is auditioned over the radio, because that is the only way it is ever heard.
                    if (audition != null) {
                        GameEventBus.publish(new AiVoxDemoEvent(audition, voiceName, fleetRow.isCarrier()));
                    }
                }
                case COL_PERSONALITY -> {
                    if (fleetRow.isCarrier()) return;
                    fleetRow.ship().setPersonality((String) value);
                    ShipManager.getInstance().saveShip(fleetRow.ship());
                }
            }
            fireTableCellUpdated(row, col);
        }
    }

    /**
     * Cell renderer for editable combo columns (Voice/Personality).
     * Optionally localizes enum values and draws a muted down affordance at the right edge.
     */
    private static final class ComboColumnRenderer extends HudTable.CellRenderer {
        /**
         * Display-text mapper applied to the raw cell value; {@code null} renders the value as-is (Voice).
         * Personality passes {@link CommanderTabPanel#personalityLabel}, the shared owner used by the dropdown editor too.
         */
        private final Function<? super String, String> labelFn;
        private boolean selectedRow;
        // Local pixel geometry - not a colour/font/component-height token.
        private static final int ARROW_AREA = 18;

        ComboColumnRenderer(Function<? super String, String> labelFn) {
            this.labelFn = labelFn;
        }

        @Override
        public Component getTableCellRendererComponent(
                JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int col) {
            this.selectedRow = isSelected;
            Object display = (labelFn != null && value != null) ? labelFn.apply((String) value) : value;
            super.getTableCellRendererComponent(table, display, isSelected, hasFocus, row, col);
            // Restore vpad from super, widen right side to reserve space for down.
            int vpad = getVerticalPadding();
            setBorder(new EmptyBorder(vpad, 8, vpad, ARROW_AREA));
            return this;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            try {
                Color arrow = selectedRow ? HudPalette.HUD_COLOR_ROLE_SELECTED_TEXT : HudPalette.HUD_COLOR_ROLE_CONTROL_DECORATION;
                HudGlyphs.paintHudArrowDown(g2, getWidth() - ARROW_AREA, 0, ARROW_AREA - 4, getHeight(), arrow);
            } finally {
                g2.dispose();
            }
        }
    }

    // -------------------------------------------------------------------------

    /**
     * Combo cell editor that keeps HUD_COLOR_ROLE_TABLE_CELL_BACKGROUND background regardless of row selection.
     */
    private static final class HudComboCellEditor extends DefaultCellEditor {
        HudComboCellEditor(HudComboBox<String> combo) {
            super(combo);
        }

        @Override
        public Component getTableCellEditorComponent(
                JTable table, Object value, boolean isSelected, int row, int col) {
            Component c = super.getTableCellEditorComponent(table, value, isSelected, row, col);
            c.setBackground(HudPalette.HUD_COLOR_ROLE_TABLE_CELL_BACKGROUND); // section 3: input field stays warm on any row state
            c.setForeground(HudPalette.HUD_COLOR_ROLE_PRIMARY_TEXT);
            return c;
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

        /** Applies the cell appearance for the current selection state and returns the ready panel. */
        JPanel apply(boolean isSelected) {
            panel.setBackground(isSelected ? HUD_COLOR_ROLE_ACCENT_FILL : HUD_COLOR_ROLE_TABLE_CELL_BACKGROUND);
            panel.setOpaque(true);
            gear.setIcon(gearIcon(isSelected));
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
            return cell.apply(isSelected);
        }
    }

    // -------------------------------------------------------------------------

    /** Cell editor that opens {@link ShipSettingsPopup} on a single click. */
    private static class GearButtonEditor extends AbstractCellEditor implements TableCellEditor {
        private final GearCell cell = new GearCell();
        private ShipDao.Ship currentShip;
        private JTable ownerTable;

        GearButtonEditor() {
            cell.gear.addActionListener(e -> {
                if (currentShip != null) {
                    String identifier = displayShipName(currentShip);
                    ShipSettingsDao.ShipSettings settings =
                            ShipSettingsManager.getInstance().getSettings(currentShip.getShipId());
                    SettingsPopup popup = ShipSettingsPopup.create(ownerTable, identifier, settings);
                    Window owner = SwingUtilities.getWindowAncestor(ownerTable);
                    AppTheme.runWithModalScrim(owner, () -> popup.setVisible(true));
                }
                fireEditingStopped();
            });
        }

        @Override public Object getCellEditorValue() { return currentShip; }

        @Override public boolean isCellEditable(EventObject e) { return true; }

        @Override
        public Component getTableCellEditorComponent(
                JTable table, Object value, boolean isSelected, int row, int col) {
            ownerTable = table;
            currentShip = (ShipDao.Ship) value;
            JPanel panel = cell.apply(isSelected);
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
