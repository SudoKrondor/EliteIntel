package elite.intel.gameapi.journal.subscribers;

import com.google.common.eventbus.Subscribe;
import elite.intel.announcements.Announcement;
import elite.intel.announcements.Announcer;
import elite.intel.crew.CrewStation;
import elite.intel.db.managers.AnnouncementManager;
import elite.intel.gameapi.journal.events.DockSRVEvent;
import elite.intel.session.PlayerSession;

import static elite.intel.util.StringUtls.localizedEvent;

public class DockSRVEventSubscriber {

    @Subscribe
    public void onDockSRVEvent(DockSRVEvent event) {
        if (!AnnouncementManager.getInstance().allows(Announcement.WELCOME_BACK)) return;
        Announcer.say(CrewStation.VEGA, localizedEvent("event.srv.welcomeBack", PlayerSession.getInstance().getVariablePlayerName()));
    }
}
