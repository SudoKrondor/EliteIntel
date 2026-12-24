package elite.intel.gameapi.journal.subscribers;

import com.google.common.eventbus.Subscribe;
import elite.intel.ai.mouth.EventNarrator;
import elite.intel.announcements.Announcement;
import elite.intel.db.managers.AnnouncementManager;
import elite.intel.gameapi.journal.events.DockSRVEvent;
import elite.intel.session.PlayerSession;

import static elite.intel.util.StringUtls.localizedEvent;

public class DockSRVEventSubscriber {

    @Subscribe
    public void onDockSRVEvent(DockSRVEvent event) {
        if (!AnnouncementManager.getInstance().allows(Announcement.WELCOME_BACK)) return;
        EventNarrator.say(localizedEvent("event.srv.welcomeBack", PlayerSession.getInstance().getVariablePlayerName()));
    }
}
