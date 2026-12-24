package elite.intel.gameapi.journal.subscribers;

import com.google.common.eventbus.Subscribe;
import com.google.gson.JsonObject;
import elite.intel.ai.mouth.subscribers.events.MissionCriticalAnnouncementEvent;
import elite.intel.announcements.Announcement;
import elite.intel.db.managers.AnnouncementManager;
import elite.intel.eventbus.GameEventBus;
import elite.intel.gameapi.journal.events.TouchdownEvent;
import elite.intel.session.PlayerSession;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.BooleanSupplier;

import static elite.intel.util.StringUtls.localizedEvent;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.fail;

/**
 * The touchdown switch is over the voice only: the ship is back on the ground whether or not that is said.
 */
class TouchdownAnnouncementTest {

    private final PlayerSession session = PlayerSession.getInstance();
    private final List<String> spoken = new CopyOnWriteArrayList<>();

    @Subscribe
    public void onAnnouncement(MissionCriticalAnnouncementEvent event) {
        if (localizedEvent("event.touchdown").equals(event.getText())) spoken.add(event.getText());
    }

    @BeforeEach
    void theShipHasLeftOnItsOwn() {
        GameEventBus.register(this);
        session.setShipAutoDeparted(true);
    }

    @AfterEach
    void restore() {
        GameEventBus.unregister(this);
        AnnouncementManager.getInstance().setOn(Announcement.TOUCHDOWN, true);
        session.setShipAutoDeparted(false);
    }

    @Test
    void aTouchdownIsAnnounced() throws InterruptedException {
        new TouchdownEventSubscriber().onTouchdownEvent(touchdown());

        awaitTrue(() -> !spoken.isEmpty());
        assertEquals(1, spoken.size());
    }

    @Test
    void withTheSwitchOffTheLandingIsRecordedSilently() throws InterruptedException {
        AnnouncementManager.getInstance().setOn(Announcement.TOUCHDOWN, false);

        new TouchdownEventSubscriber().onTouchdownEvent(touchdown());

        awaitTrue(() -> !session.isShipAutoDeparted());
        // The callout would follow the record at once on the same thread.
        Thread.sleep(200);
        assertEquals(List.of(), spoken);
    }

    private static TouchdownEvent touchdown() {
        JsonObject json = new JsonObject();
        json.addProperty("timestamp", Instant.now().toString());
        json.addProperty("event", "Touchdown");
        json.addProperty("PlayerControlled", false);
        json.addProperty("OnPlanet", true);
        return new TouchdownEvent(json);
    }

    private static void awaitTrue(BooleanSupplier condition) throws InterruptedException {
        long deadline = System.currentTimeMillis() + 5000;
        while (!condition.getAsBoolean()) {
            if (System.currentTimeMillis() > deadline) fail("Condition not met within 5 seconds");
            Thread.sleep(10);
        }
    }
}
