package elite.intel.gameapi.journal.subscribers;

import com.google.common.eventbus.Subscribe;
import elite.intel.announcements.Announcement;
import elite.intel.announcements.Announcer;
import elite.intel.crew.CrewStation;
import elite.intel.db.managers.AnnouncementManager;
import elite.intel.gameapi.journal.events.WingInviteEvent;

import static elite.intel.util.StringUtls.localizedEvent;

/**
 * Tells the commander another commander has invited them into a wing.
 * <p>
 * WHY the line is fixed, as {@link FriendsEventSubscriber}'s are: the journal gives a name and nothing else, and a bare
 * player name reads to a small model like anything - the Friends announcement, phrased by the LLM, once came back
 * with a friend's name as a place. A finished, localized line cannot invent anything (review, 2026-10-17). While the
 * commander has the wording varied it is still this sentence the model rewords, never the bare name.
 */
public class WingInviteSubscriber {

    @Subscribe
    public void onWingInvite(WingInviteEvent event) {
        String name = event.getName();
        if (name == null || name.isBlank()) return;
        if (!AnnouncementManager.getInstance().allows(Announcement.SOCIAL)) return;
        Announcer.announce(CrewStation.VEGA, localizedEvent("event.wingInvite", name), false, name);
    }
}
