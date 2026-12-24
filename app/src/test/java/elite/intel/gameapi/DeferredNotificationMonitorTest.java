package elite.intel.gameapi;

import com.google.common.eventbus.Subscribe;
import elite.intel.ai.mouth.subscribers.events.MissionCriticalAnnouncementEvent;
import elite.intel.announcements.Announcement;
import elite.intel.db.managers.AnnouncementManager;
import elite.intel.db.managers.DeferredNotificationManager;
import elite.intel.eventbus.GameEventBus;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * A line queued minutes ago obeys the switch as it stands when the line falls due, not as it stood when it was queued.
 */
class DeferredNotificationMonitorTest {

    private static final String LINE = "Carrier departs in three minutes (test)";
    private static final long ALREADY_DUE = -1000L;

    private final DeferredNotificationManager queue = DeferredNotificationManager.getInstance();
    private final DeferredNotificationMonitor monitor = DeferredNotificationMonitor.getInstance();
    private final List<String> spoken = new CopyOnWriteArrayList<>();

    @Subscribe
    public void onAnnouncement(MissionCriticalAnnouncementEvent event) {
        if (LINE.equals(event.getText())) spoken.add(event.getText());
    }

    @BeforeEach
    void listen() {
        GameEventBus.register(this);
        queue.scheduleNotification(LINE, ALREADY_DUE);
    }

    @AfterEach
    void restore() {
        GameEventBus.unregister(this);
        AnnouncementManager.getInstance().setOn(Announcement.CARRIER_JUMPS, true);
        queue.get().forEach(queue::delete);
    }

    @Test
    void aLineThatFallsDueIsSpokenOnce() {
        monitor.speakDue();
        monitor.speakDue();

        assertEquals(List.of(LINE), spoken);
    }

    @Test
    void aLineQueuedBeforeCarrierJumpsWereTurnedOffIsDroppedUnspoken() {
        AnnouncementManager.getInstance().setOn(Announcement.CARRIER_JUMPS, false);
        monitor.speakDue();

        AnnouncementManager.getInstance().setOn(Announcement.CARRIER_JUMPS, true);
        monitor.speakDue();

        assertEquals(List.of(), spoken, "dropped, not held back until the switch is on again");
    }
}
