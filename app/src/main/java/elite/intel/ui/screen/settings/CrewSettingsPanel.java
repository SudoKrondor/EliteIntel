package elite.intel.ui.screen.settings;

import elite.intel.ai.mouth.subscribers.events.AiVoxDemoEvent;
import elite.intel.crew.CrewStation;
import elite.intel.crew.remarks.CrewRemarks;
import elite.intel.db.dao.ShipDao;
import elite.intel.db.dao.ShipSettingsDao;
import elite.intel.db.managers.ShipCrewManager;
import elite.intel.db.managers.ShipManager;
import elite.intel.eventbus.GameEventBus;
import elite.intel.eventbus.UiBus;
import elite.intel.session.PlayerSession;
import elite.intel.ui.dialog.HudConfirmDialog;
import elite.intel.ui.event.AppLogEvent;
import elite.intel.ui.theme.AppTheme;
import elite.intel.ui.widget.HudCheckBox;
import elite.intel.ui.widget.HudComboBox;
import elite.intel.util.StringUtls;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;

import static elite.intel.ui.i18n.MultiLingualTextProvider.getText;
import static elite.intel.ui.theme.AppTheme.hudReadoutLabel;
import static elite.intel.ui.theme.AppTheme.transparentPanel;
import static elite.intel.ui.theme.HudForms.baseGbc;
import static elite.intel.ui.theme.HudPalette.HUD_COLOR_ROLE_DISABLED;
import static elite.intel.ui.theme.HudPalette.HUD_COLOR_ROLE_PRIMARY_TEXT;
import static org.apache.commons.lang3.StringUtils.trimToNull;

/**
 * Who speaks aboard one ship: VEGA's voice and personality, the Crew checkbox, and the four officers, each with
 * the Remarks switch when it has a remark to make ({@link CrewRemarks}).
 * <p>
 * VEGA's voice and personality are the ship's own ({@code ship.voice}, {@code ship.personality}) and are the whole
 * ship's voice while its crew is off. They lived in the fleet grid until the crew came; they moved here because
 * four more stations do not fit a grid row (see docs/CREW_STATIONS.md).
 * <p>
 * An officer left on {@link #SAME_AS_VEGA} stores nothing and follows VEGA when it speaks, so changing VEGA's voice
 * here later carries every officer left on it. Unchecking Crew switches the officers off and keeps what they were
 * set to.
 * <p>
 * The fleet can be given this ship's VEGA and crew in one go (Copy settings to other ships), as a copy each ship
 * keeps and can change on its own.
 * <p>
 * Voices and personalities are written as they are picked, the way the fleet grid wrote them, and a voice is
 * auditioned as it is picked. The Crew checkbox belongs to the ship's settings and is saved with them when the
 * dialog closes.
 */
public final class CrewSettingsPanel implements SettingRow {

    /** The officer dropdowns' first entry: nothing of its own, speak as VEGA does. Stored as no value at all. */
    static final String SAME_AS_VEGA = "";

    private final ShipDao.Ship ship;
    /** The ship's name as the commander reads it, or null when it has none: VEGA introduces itself with it. */
    private final String shipName;
    private final ShipSettingsDao.ShipSettings settings;
    private final VoiceChoices choices = new VoiceChoices();

    public CrewSettingsPanel(ShipDao.Ship ship, String shipName, ShipSettingsDao.ShipSettings settings) {
        this.ship = ship;
        this.shipName = trimToNull(shipName);
        this.settings = settings;
    }

    @Override
    public JPanel build() {
        JPanel panel = transparentPanel(new GridBagLayout());
        GridBagConstraints gbc = baseGbc();

        List<HudComboBox<String>> combos = new ArrayList<>();
        addVegaRow(panel, gbc, combos);

        gbc.gridy++;
        gbc.gridx = 0;
        gbc.gridwidth = 4;
        HudCheckBox crew = new HudCheckBox(getText("ship.crew.enabled"), settings.isCrewEnabled());
        crew.setToolTipText(getText("ship.crew.enabled.tooltip"));
        panel.add(crew, gbc);
        gbc.gridwidth = 1;

        List<Component> officerRows = new ArrayList<>();
        ShipCrewManager.getInstance().assignments(ship.getShipId()).forEach((station, assignment) -> {
            gbc.gridy++;
            officerRows.addAll(addOfficerRow(panel, gbc, station, assignment, combos));
        });

        Runnable applyEnabled = () -> officerRows.forEach(component -> enable(component, crew.isSelected()));
        applyEnabled.run();
        crew.addActionListener(e -> {
            settings.setCrewEnabled(crew.isSelected());
            applyEnabled.run();
        });

        gbc.gridy++;
        gbc.gridx = 0;
        gbc.gridwidth = 4;
        panel.add(copyToOtherShipsButton(crew), gbc);
        gbc.gridwidth = 1;

        choices.refreshQualityLabels(() -> combos.forEach(Component::repaint));
        return panel;
    }

    private void addVegaRow(JPanel panel, GridBagConstraints gbc, List<HudComboBox<String>> combos) {
        gbc.gridx = 0;
        panel.add(hudReadoutLabel(getText("ship.crew.vega")), gbc);

        HudComboBox<String> voice = new HudComboBox<>(VoiceChoices.shipVoiceOptions(), choices::voiceLabel);
        voice.setSelectedItem(VoiceChoices.normalizeVoice(ship.getVoice()));
        voice.addActionListener(e -> {
            String picked = (String) voice.getSelectedItem();
            if (picked == null || picked.equals(ship.getVoice())) return;
            ship.setVoice(picked);
            ShipManager.getInstance().saveShip(ship);
            combos.forEach(Component::repaint);
            audition(StringUtls.shipIntroduction(shipName == null ? picked : shipName), picked);
        });
        gbc.gridx = 1;
        panel.add(voice, gbc);
        combos.add(voice);

        HudComboBox<String> personality = new HudComboBox<>(VoiceChoices.personalityOptions(),
                VoiceChoices::personalityLabel);
        personality.setSelectedItem(ship.getPersonality());
        personality.addActionListener(e -> {
            String picked = (String) personality.getSelectedItem();
            if (picked == null || picked.equals(ship.getPersonality())) return;
            ship.setPersonality(picked);
            ShipManager.getInstance().saveShip(ship);
            combos.forEach(Component::repaint);
        });
        gbc.gridx = 2;
        panel.add(personality, gbc);
        combos.add(personality);
    }

    /**
     * "Copy settings to other ships": set one ship up and give every other ship in the fleet the same VEGA and crew.
     * A copy, not a shared profile, so each ship can still be changed on its own afterwards. Asked first, because it
     * replaces what the other ships had. Usable with the crew off too: VEGA's voice alone is worth copying.
     */
    private JButton copyToOtherShipsButton(HudCheckBox crew) {
        JButton copy = AppTheme.makeButton(getText("ship.crew.copyToOtherShips"));
        copy.setToolTipText(getText("ship.crew.copyToOtherShips.tooltip"));
        copy.setEnabled(!otherShips().isEmpty());
        copy.addActionListener(e -> {
            List<ShipDao.Ship> others = otherShips();
            if (others.isEmpty()) return;
            if (!HudConfirmDialog.confirm(copy, getText("ship.crew.copyToOtherShips.title"),
                    getText("ship.crew.copyToOtherShips.message"),
                    getText("ship.crew.copyToOtherShips.confirm"), getText("button.cancel"))) {
                return;
            }
            int copied = ShipCrewManager.getInstance().copyCrew(ship, crew.isSelected(), others);
            UiBus.publish(new AppLogEvent("Voice and crew settings copied to " + copied + " other ships"));
        });
        return copy;
    }

    /** The fleet as the Commander tab lists it, less this ship. */
    private List<ShipDao.Ship> otherShips() {
        return ShipManager.getInstance().getFleet(PlayerSession.getInstance().getInGameName()).stream()
                .filter(other -> !other.getShipId().equals(ship.getShipId()))
                .toList();
    }

    /** One officer's row; returns its components, which the Crew checkbox enables and disables. */
    private List<Component> addOfficerRow(JPanel panel, GridBagConstraints gbc, CrewStation station,
                                          ShipCrewManager.Assignment assignment, List<HudComboBox<String>> combos) {
        String role = officerLabel(station);
        JLabel label = hudReadoutLabel(role);
        gbc.gridx = 0;
        panel.add(label, gbc);

        // WHY the default names VEGA's current pick: the commander sees what the officer will sound like, and the
        // label is drawn at paint time, so it follows a change to VEGA's row in this same dialog.
        HudComboBox<String> voice = new HudComboBox<>(withSameAsVega(VoiceChoices.shipVoiceOptions()),
                value -> SAME_AS_VEGA.equals(value)
                        ? sameAsVega(choices.voiceLabel(VoiceChoices.normalizeVoice(ship.getVoice())))
                        : choices.voiceLabel(value),
                SAME_AS_VEGA::equals);
        voice.setSelectedItem(officerVoiceCell(assignment.voice()));
        gbc.gridx = 1;
        panel.add(voice, gbc);
        combos.add(voice);

        HudComboBox<String> personality = new HudComboBox<>(withSameAsVega(VoiceChoices.personalityOptions()),
                value -> SAME_AS_VEGA.equals(value)
                        ? sameAsVega(VoiceChoices.personalityLabel(ship.getPersonality()))
                        : VoiceChoices.personalityLabel(value),
                SAME_AS_VEGA::equals);
        personality.setSelectedItem(officerPersonalityCell(assignment.personality()));
        gbc.gridx = 2;
        panel.add(personality, gbc);
        combos.add(personality);

        // WHY only some rows: an officer with no remark to make would offer a switch that does nothing.
        HudCheckBox remarks = CrewRemarks.STATIONS.contains(station)
                ? new HudCheckBox(getText("ship.crew.remarks"), assignment.remarks())
                : null;
        if (remarks != null) {
            remarks.setToolTipText(getText("ship.crew.remarks.tooltip." + station.name().toLowerCase(Locale.ROOT)));
            gbc.gridx = 3;
            panel.add(remarks, gbc);
        }

        Runnable store = () -> ShipCrewManager.getInstance().save(ship.getShipId(), station,
                new ShipCrewManager.Assignment(stored(voice), stored(personality),
                        remarks != null && remarks.isSelected()));
        voice.addActionListener(e -> {
            store.run();
            String picked = stored(voice);
            if (picked != null) audition(StringUtls.crewIntroduction(role), picked);
        });
        personality.addActionListener(e -> store.run());
        if (remarks == null) return List.of(label, voice, personality);
        remarks.addActionListener(e -> store.run());
        return List.of(label, voice, personality, remarks);
    }

    /**
     * An officer's stored voice as its dropdown shows it: {@link #SAME_AS_VEGA} for none, or for a voice the active
     * engine no longer has - which is what that officer is heard in ({@code Crew.speaker}). A stale name would be
     * silently rejected by the combo, so clicking away would store whatever was selected before.
     */
    static String officerVoiceCell(String stored) {
        if (stored == null) return SAME_AS_VEGA;
        return Stream.of(VoiceChoices.shipVoiceOptions()).anyMatch(stored::equals) ? stored : SAME_AS_VEGA;
    }

    /** An officer's stored personality as its dropdown shows it, {@link #SAME_AS_VEGA} for none or an unknown one. */
    static String officerPersonalityCell(String stored) {
        if (stored == null) return SAME_AS_VEGA;
        return Stream.of(VoiceChoices.personalityOptions()).anyMatch(stored::equals) ? stored : SAME_AS_VEGA;
    }

    /** The officer's role as the commander reads it. */
    static String officerLabel(CrewStation station) {
        return getText("ship.crew.station." + station.name().toLowerCase(Locale.ROOT));
    }

    private static String sameAsVega(String vegasPick) {
        return getText("ship.crew.sameAsVega", vegasPick);
    }

    private static String[] withSameAsVega(String[] options) {
        return Stream.concat(Stream.of(SAME_AS_VEGA), Stream.of(options)).toArray(String[]::new);
    }

    private static String stored(HudComboBox<String> combo) {
        String value = (String) combo.getSelectedItem();
        return value == null || SAME_AS_VEGA.equals(value) ? null : value;
    }

    private static void audition(String line, String voiceName) {
        GameEventBus.publish(new AiVoxDemoEvent(line, voiceName, false));
    }

    private static void enable(Component component, boolean on) {
        component.setEnabled(on);
        if (component instanceof JLabel label) {
            label.setForeground(on ? HUD_COLOR_ROLE_PRIMARY_TEXT : HUD_COLOR_ROLE_DISABLED);
        }
    }
}
