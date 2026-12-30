package elite.intel.gameapi.journal.subscribers;

import com.google.common.eventbus.Subscribe;
import elite.intel.announcements.Announcement;
import elite.intel.announcements.Announcer;
import elite.intel.crew.CrewStation;
import elite.intel.db.managers.AnnouncementManager;
import elite.intel.gameapi.journal.events.CommitCrimeEvent;
import elite.intel.gameapi.journal.events.SupercruiseEntryEvent;

import java.util.List;

/**
 * Two questions about a crime, answered in one place because the second depends on the first: whether to
 * interrupt the commander now ({@link CrimeAlertGate}), and what to tell him on the way out about the ones
 * that were held back ({@link CrimeSpreeTally}).
 */
public class CommitCrimeEventSubscriber {

    private final CrimeAlertGate gate = new CrimeAlertGate();
    private final CrimeSpreeTally tally = new CrimeSpreeTally();

    @Subscribe
    public void onCommitCrimeEvent(CommitCrimeEvent event) {
        // Both decisions are taken on the bus thread, before the narration is handed to a thread of its
        // own, so that two crimes a second apart cannot both pass the gate or be counted out of order.
        boolean announced = gate.admit(event);
        tally.record(event, announced);
        if (announced && AnnouncementManager.getInstance().allows(Announcement.CRIMES)) {
            Thread.ofVirtual().start(() -> Announcer.critical(CrewStation.TACTICAL, CrimeReportPhrase.of(event),
                    event.getFaction(), event.getSpokenVictim()));
        }
    }

    /**
     * The commander has stopped being somewhere and started travelling, so the spree is over and the bill
     * is due. Spoken with the interruptible voice: it is a reckoning, not a warning.
     */
    @Subscribe
    public void onSupercruiseEntryEvent(SupercruiseEntryEvent event) {
        List<CrimeSpreeTally.Reckoning> reckoning = tally.close();
        if (reckoning.isEmpty() || !AnnouncementManager.getInstance().allows(Announcement.CRIMES)) return;
        Thread.ofVirtual().start(() -> reckoning.forEach(owed ->
                Announcer.say(CrewStation.VEGA, owed.line(), owed.faction())));
    }
}
