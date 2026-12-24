package elite.intel.gameapi.journal.subscribers;

import com.google.common.eventbus.Subscribe;
import elite.intel.ai.brain.vega.VegaRuntime;
import elite.intel.announcements.Announcement;
import elite.intel.crew.CrewStation;
import elite.intel.db.managers.AnnouncementManager;
import elite.intel.gameapi.journal.events.NavRouteEvent;

import static elite.intel.util.StringUtls.localizedEvent;

public class NavRouteSetSubscriber {

    @Subscribe
    public void onNavRouteSetEvent(NavRouteEvent event) {
        if (AnnouncementManager.getInstance().allows(Announcement.ROUTE)) {
            VegaRuntime.narrator(CrewStation.NAVIGATION).announce(localizedEvent("event.route.set"), false);
        }
    }
}
