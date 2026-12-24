package elite.intel.gameapi.journal.subscribers;

import com.google.common.eventbus.Subscribe;
import elite.intel.ai.brain.vega.VegaRuntime;
import elite.intel.ai.brain.vega.prompt.VoiceCues;
import elite.intel.ai.mouth.EventNarrator;
import elite.intel.ai.mouth.RadioVoicing;
import elite.intel.ai.mouth.subscribers.events.RadioTransmissionEvent;
import elite.intel.announcements.Announcement;
import elite.intel.crew.CrewStation;
import elite.intel.db.managers.AnnouncementManager;
import elite.intel.db.managers.CargoHoldManager;
import elite.intel.db.managers.GlobalSettingsManager;
import elite.intel.eventbus.GameEventBus;
import elite.intel.gameapi.StationName;
import elite.intel.gameapi.carrier.OurCarriers;
import elite.intel.gameapi.i18n.EventsTextProvider;
import elite.intel.gameapi.journal.events.ReceiveTextEvent;
import elite.intel.i18n.Language;
import elite.intel.util.SpokenName;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

import static elite.intel.util.StringUtls.localizedEvent;

@SuppressWarnings("unused")
public class TransmissionReceivedSubscriber {

    private static final int DEDUP_CACHE_SIZE = 50;
    private final Set<String> recentTransmissions = Collections.newSetFromMap(
            new LinkedHashMap<>(DEDUP_CACHE_SIZE + 1, 0.75f, true) {
                @Override
                protected boolean removeEldestEntry(Map.Entry<String, Boolean> e) {
                    return size() > DEDUP_CACHE_SIZE;
                }
            }
    );

    @Subscribe
    public void onReceiveTextEvent(ReceiveTextEvent event) {
        Thread.ofVirtual().start(() -> {
            String key = event.getFrom() + "|" + event.getMessageLocalised();
            synchronized (recentTransmissions) {
                if (!recentTransmissions.add(key)) return;
            }

            boolean isRadioOn = AnnouncementManager.getInstance().allows(Announcement.RADIO);
            CargoHoldManager cargoHoldManager = CargoHoldManager.getInstance();
            boolean haveCargo = cargoHoldManager.get() != null && cargoHoldManager.get().getCount() > 0;

            if (event.isPirateMessage() && haveCargo && !isRadioOn) {
                if (AnnouncementManager.getInstance().allows(Announcement.PIRATE_ALERT)) {
                    EventNarrator.critical(CrewStation.TACTICAL, localizedEvent("event.pirate.alert"));
                }
                return;
            }

            if (!isRadioOn) return;

            if (event.getMessageLocalised() != null && !event.getMessageLocalised().toLowerCase().contains("entered channel")) {
                boolean isStation = event.getMessage().toLowerCase().contains("station");

                if (event.getFrom().toLowerCase().contains("cruise")) return;
                if (event.getFrom().toLowerCase().contains("military")) return;
                if (event.getMessage().contains("$STATION_docking_granted;")) return;

                // The sender as the game names it for a human: From is a symbol like
                // "$ShipName_Police_Federation;" for anything that is not a commander, and a colonisation
                // ship signs its traffic control "$EXT_PANEL_ColonisationShip; Schroter's Progress" with no
                // localised sibling at all - so the fallback goes through StationName rather than straight
                // to the mouth.
                String source = event.getFromLocalised() == null || event.getFromLocalised().isBlank()
                        ? StationName.display(event.getFrom())
                        : event.getFromLocalised();

                // Our own carrier's traffic control speaks with the voice the commander gave it, if any.
                // Matched on the raw From, which is where the callsign is: a carrier signs its transmissions
                // with its name and callsign together ("LONE WOLF GHY-L8X").
                String voice = OurCarriers.radioVoiceOf(event.getFrom());
                // Nobody else draws a voice a carrier answers on, or a passing station would reply in the
                // commander's own carrier's voice.
                Set<String> reserved = OurCarriers.assignedVoices();
                // One NPC pilot is an individual the commander hears again and has to recognise mid-fight, so
                // their name keeps them on one voice. A station or a police wing is signed with what it is
                // rather than who, has no name here, and goes on drawing a stranger per transmission.
                String pilot = event.getNpcPilotName();

                // The words are the game client's, so they are read in its language, not the commander's.
                Language clientLanguage = RadioVoicing.transmissionLanguage();

                if (isStation) {
                    if (!event.getMessageLocalised().toLowerCase().contains("fire zone")) {
                        // One resolution of the sender for both: the spoken line and the label on screen
                        // name the same station, rather than disagreeing whenever the journal localises it.
                        // The "traffic control" opening is ours but heads the client's text, so it is worded in
                        // the client's language too: one line, one language, read in it.
                        GameEventBus.publish(new RadioTransmissionEvent(
                                EventsTextProvider.getText(clientLanguage, "event.transmission.trafficControl",
                                        // A carrier signs in capitals ("LONE WOLF GHY-L8X"), which the
                                        // voice spells (#138). The label keeps the game's spelling.
                                        SpokenName.of(source), event.getMessageLocalised()),
                                clientLanguage,
                                localizedEvent("event.trafficControl.speaker", source),
                                voice, reserved, pilot));
                    }
                } else {
                    GameEventBus.publish(new RadioTransmissionEvent(
                            event.getMessageLocalised(), clientLanguage, source, voice, reserved, pilot));
                    if (event.isPirateCargoScan() && GlobalSettingsManager.getInstance().getAiRespondsToPirateScan()) {
                        retortToPirateScan(source, event.getMessageLocalised());
                    }
                }
            }
        });
    }

    /**
     * VEGA's own answer to a pirate's cargo scan, phrased fresh by the LLM each time. A dependent of the radio
     * toggle in the Announcements tree, so it is only reached with the radio on - the hail it answers has just
     * been heard. Spoken to the pirate, not the commander: the narration rules otherwise address the commander,
     * and no wording in the instructions alone turned the model away from that.
     */
    private static void retortToPirateScan(String pirate, String hail) {
        VegaRuntime.narrator(CrewStation.TACTICAL).narrateTo(pirate,
                "Pirate " + pirate + " is scanning our cargo hold and radioed us: \"" + hail + "\"",
                VoiceCues.withLaughInvited(CrewStation.TACTICAL, "One short, sarcastic and vitriolic retort to " + pirate
                        + " about their scan of our hold. One sentence, no profanity."));
    }
}
