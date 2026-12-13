package elite.intel.ui.screen.settings;

import elite.intel.ai.mouth.subscribers.events.AiVoxDemoEvent;
import elite.intel.eventbus.GameEventBus;
import elite.intel.gameapi.carrier.OurCarriers;
import elite.intel.ui.widget.HudComboBox;
import elite.intel.util.StringUtls;

import javax.swing.*;
import java.awt.*;
import java.util.List;

import static elite.intel.ui.i18n.MultiLingualTextProvider.getText;
import static elite.intel.ui.theme.AppTheme.hudReadoutLabel;
import static elite.intel.ui.theme.AppTheme.transparentPanel;
import static elite.intel.ui.theme.HudPalette.HUD_GAP;

/**
 * A carrier's settings: the one voice its traffic control answers on. A carrier has no crew - landing-pad
 * announcements are all it says, as radio - so this is all there is to set. It moved here from the fleet grid with
 * the ships' voices (see docs/CREW_STATIONS.md).
 * <p>
 * The voice is a radio-engine voice, not a ship voice: traffic control comes over the comms channel, which the main
 * mouth never speaks on (see {@code RadioVoicing}). No voice stored is what draws a stranger at random. A pick is
 * written at once and auditioned over the radio, because that is the only way the carrier is ever heard.
 */
public final class CarrierSettingsPopup {

    private CarrierSettingsPopup() {
    }

    /**
     * @param title the carrier's name as the fleet grid shows it
     */
    public static SettingsPopup create(Component parent, OurCarriers.Ours carrier, String title) {
        return new SettingsPopup(parent, getText("popup.carrierSettings", title), List.of(() -> voiceRow(carrier)));
    }

    private static JPanel voiceRow(OurCarriers.Ours carrier) {
        JPanel row = transparentPanel(new FlowLayout(FlowLayout.LEFT, HUD_GAP, 4));
        row.add(hudReadoutLabel(getText("player.fleet.trafficControlVoice")));

        HudComboBox<String> voice = new HudComboBox<>(VoiceChoices.radioVoiceOptions(),
                VoiceChoices::radioVoiceLabel, VoiceChoices.RANDOM_VOICE::equals);
        voice.setSelectedItem(VoiceChoices.carrierVoiceCell(carrier.data().getVoice()));
        voice.addActionListener(e -> {
            String picked = (String) voice.getSelectedItem();
            if (picked == null) return;
            boolean random = VoiceChoices.RANDOM_VOICE.equals(picked);
            carrier.update(data -> data.setVoice(random ? null : picked));
            if (!random) {
                GameEventBus.publish(new AiVoxDemoEvent(
                        StringUtls.carrierTrafficControl(carrier.data().getCarrierName()), picked, true));
            }
        });
        row.add(voice);
        return row;
    }
}
