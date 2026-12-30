package elite.intel.gameapi.journal.subscribers;

import com.google.common.eventbus.Subscribe;
import elite.intel.ai.brain.actions.handlers.CommandHandlerFactory;
import elite.intel.ai.brain.vega.VegaRuntime;
import elite.intel.announcements.Announcement;
import elite.intel.announcements.Announcer;
import elite.intel.crew.CrewStation;
import elite.intel.db.managers.AnnouncementManager;
import elite.intel.gameapi.journal.events.SupercruiseDestinationDropEvent;
import elite.intel.session.PlayerSession;
import elite.intel.util.SpokenName;
import elite.intel.util.StringUtls;

public class SuperCruiseDropSubscriber {

    private final PlayerSession playerSession = PlayerSession.getInstance();
    private final CommandHandlerFactory commandHandlerFactory = CommandHandlerFactory.getInstance();

    @Subscribe
    public void onSuperCruiseDrop(SupercruiseDestinationDropEvent event) {
        Thread.ofVirtual().start(() -> {
            if (event.getThreat() > 0 && AnnouncementManager.getInstance().allows(Announcement.THREAT_LEVEL)) {
                String instructions = """
                            Notify user about supercruise exit and threat level
                            - level 0 threat level is none
                            - level 1 - 2 threat level low
                            - level 3 - 5 threat level medium
                            - level 6 - 8 threat level high
                        """;
                VegaRuntime.narrator(CrewStation.NAVIGATION).narrate(" Dropped from supercruise. Threat level: " + event.getThreat() + ". ", instructions);
            }


            String carrierName = playerSession.getFleetCarrierData().getCarrierName();
            if (carrierName != null && event.getType().toUpperCase().startsWith(carrierName.toUpperCase())
                    && AnnouncementManager.getInstance().allows(Announcement.WELCOME_BACK)) {
                String spokenName = SpokenName.of(carrierName);
                Announcer.say(CrewStation.NAVIGATION, StringUtls.localizedEvent("event.supercruise.welcomeHomeCarrier", spokenName), spokenName);
            }
        });
    }
}
