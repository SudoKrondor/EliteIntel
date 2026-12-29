package elite.intel.gameapi.journal.subscribers;

import com.google.common.eventbus.Subscribe;
import elite.intel.ai.brain.vega.VegaRuntime;
import elite.intel.announcements.Announcement;
import elite.intel.announcements.Announcer;
import elite.intel.crew.CrewStation;
import elite.intel.db.managers.AnnouncementManager;
import elite.intel.db.managers.GlobalSettingsManager;
import elite.intel.gameapi.journal.events.StartJumpEvent;
import elite.intel.gameapi.search.edsm.EdsmApiClient;
import elite.intel.gameapi.search.edsm.dto.DeathsDto;
import elite.intel.gameapi.search.edsm.dto.TrafficDto;
import elite.intel.session.PlayerSession;
import elite.intel.util.SleepNoThrow;

import static elite.intel.util.StringUtls.localizedEvent;

@SuppressWarnings("unused")
public class StartJumpSubscriber {

    @Subscribe
    public void onStartJumpEvent(StartJumpEvent event) {
        if ("Hyperspace".equalsIgnoreCase(event.getJumpType())) {
            Thread.ofVirtual().start(() -> {
                GlobalSettingsManager settings = GlobalSettingsManager.getInstance();
                boolean announceRoute = settings.getAnnounceJumpRoute();
                boolean announceTraffic = settings.getAnnounceJumpTraffic();
                boolean announceDeaths = settings.getAnnounceJumpDeaths();

                StringBuilder sb = new StringBuilder();
                if (announceRoute) {
                    sb.append(localizedEvent("event.startJump.route", event.getStarSystem(), event.getStarClass()));
                }
                // Skip the EDSM lookups entirely when the matching announcement is disabled.
                if (announceTraffic) {
                    TrafficDto trafficDto = EdsmApiClient.searchTraffic(event.getStarSystem());
                    if (trafficDto.getData() != null && trafficDto.getData().getTraffic() != null && trafficDto.getData().getTraffic().getTotal() > 0) {
                        if (sb.length() > 0) sb.append(" ");
                        sb.append(localizedEvent("event.startJump.traffic", trafficDto.getData().getTraffic().toYaml()));
                    }
                }
                if (announceDeaths) {
                    DeathsDto deathsDto = EdsmApiClient.searchDeaths(event.getStarSystem());
                    if (deathsDto.getData() != null && deathsDto.getData().getDeaths() != null && deathsDto.getData().getDeaths().getTotal() > 0) {
                        if (sb.length() > 0) sb.append(" ");
                        sb.append(localizedEvent("event.startJump.deaths", deathsDto.getData().getDeaths().toYaml()));
                    }
                }

                PlayerSession playerSession = PlayerSession.getInstance();
                playerSession.clearGenusPaymentAnnounced();
                if (AnnouncementManager.getInstance().allows(Announcement.ROUTE) && sb.length() > 0) {
                    SleepNoThrow.sleep(3000);
                    VegaRuntime.narrator(CrewStation.NAVIGATION).narrate(sb.toString(), narrationInstructions());
                }
            }); // end virtual thread
        }
    }

    /**
     * How the jump is to be worded: the set format, or freely while the commander has the wording varied. Kept well
     * under the instructions' length limit, which would cut the format off the end.
     */
    static String narrationInstructions() {
        return """
                Notify User about the star system we are traveling to.
                Data may include the system's name and star class, traffic and fatalities.
                Traffic total, weekly and daily is the number of ships that traveled through this system.
                Deaths total, weekly and daily is the number of ships lost in this system.
                - IF no traffic data is available, omit mentioning traffic info.
                - IF no deaths data is available, omit mentioning fatalities.
                """ + Announcer.wordingOf("""
                Use this exact format.
                Example: In route to <name>, <class> class star.
                Example: Traffic: total X, weekly Y, daily Z. Deaths: total A, weekly B, daily C.
                """);
    }
}
