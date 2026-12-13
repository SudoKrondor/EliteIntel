package elite.intel.gameapi.journal.subscribers;

import com.google.common.eventbus.Subscribe;
import elite.intel.ai.brain.vega.VegaRuntime;
import elite.intel.crew.CrewStation;
import elite.intel.gameapi.journal.events.NavRouteEvent;
import elite.intel.session.PlayerSession;

import static elite.intel.util.StringUtls.localizedEvent;

public class NavRouteSetSubscriber {

    @Subscribe
    public void onNavRouteSetEvent(NavRouteEvent event) {
        if (PlayerSession.getInstance().isRouteAnnouncementOn()) {
            VegaRuntime.narrator(CrewStation.NAVIGATION).announce(localizedEvent("event.route.set"), false);
        }
    }
}
