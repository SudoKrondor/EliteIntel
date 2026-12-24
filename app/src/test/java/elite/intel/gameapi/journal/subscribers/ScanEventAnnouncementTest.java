package elite.intel.gameapi.journal.subscribers;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import elite.intel.ai.brain.vega.VegaNarrator;
import elite.intel.ai.brain.vega.VegaRuntimeGraph;
import elite.intel.ai.brain.vega.VegaRuntimeTestSupport;
import elite.intel.announcements.Announcement;
import elite.intel.db.dao.PlayerDao;
import elite.intel.db.managers.AnnouncementManager;
import elite.intel.db.util.Database;
import elite.intel.gameapi.journal.events.ScanEvent;
import elite.intel.gameapi.journal.events.dto.LocationDto;
import elite.intel.session.PlayerSession;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import static elite.intel.util.StringUtls.localizedEvent;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.fail;

/**
 * "New System discovered!" was always spoken before there were switches, so it has one of its own: the discoveries
 * switch, which many commanders have off, does not silence it.
 */
class ScanEventAnnouncementTest {

    private static final long STAR_BODY_ID = 0L;
    private static final long ANOTHER_BODY_ID = 77L;

    private final AnnouncementManager switches = AnnouncementManager.getInstance();
    private final CapturingNarrator narrator = new CapturingNarrator();
    private boolean discoveriesBefore;
    private VegaRuntimeGraph runtimeGraph;

    @BeforeEach
    void setUp() {
        discoveriesBefore = switches.isOn(Announcement.DISCOVERIES);
        runtimeGraph = VegaRuntimeTestSupport.installNarrator(narrator);
    }

    @AfterEach
    void tearDown() {
        VegaRuntimeTestSupport.uninstall(runtimeGraph);
        switches.setOn(Announcement.DISCOVERIES, discoveriesBefore);
        switches.setOn(Announcement.NEW_DISCOVERIES, true);
    }

    @Test
    void aNewSystemIsAnnouncedWithDiscoveriesOff() throws InterruptedException {
        switches.setOn(Announcement.DISCOVERIES, false);

        scanUndiscoveredStar("Synuefe AA-A a1-1", 910_000_001L);

        assertEquals(List.of(localizedEvent("event.scan.newSystem")), narrator.announced);
    }

    @Test
    void itsOwnSwitchSilencesIt() throws InterruptedException {
        switches.setOn(Announcement.DISCOVERIES, true);
        switches.setOn(Announcement.NEW_DISCOVERIES, false);

        scanUndiscoveredStar("Synuefe AA-A a1-2", 910_000_002L);

        assertEquals(List.of(), narrator.announced);
    }

    /**
     * Returns once the scan is fully handled: the last scan is stored after the announcement.
     */
    private static void scanUndiscoveredStar(String system, long address) throws InterruptedException {
        JsonObject json = JsonParser.parseString("""
                { "timestamp":"2026-12-23T11:33:50Z", "event":"Scan", "ScanType":"AutoScan",
                  "BodyName":"%1$s", "BodyID":0, "StarSystem":"%1$s", "SystemAddress":%2$d,
                  "DistanceFromArrivalLS":0.0, "StarType":"K", "WasDiscovered":false, "WasMapped":false }
                """.formatted(system, address)).getAsJsonObject();
        PlayerSession.getInstance().setLastScan(new LocationDto(ANOTHER_BODY_ID));
        new ScanEventSubscriber().onScanEvent(new ScanEvent(json));

        long deadline = System.currentTimeMillis() + 5000;
        while (lastScanId() != STAR_BODY_ID) {
            if (System.currentTimeMillis() > deadline) fail("the scan was not handled within 5 seconds");
            Thread.sleep(10);
        }
    }

    private static long lastScanId() {
        return Database.withDao(PlayerDao.class, dao -> dao.get().getLastScanId());
    }

    private static final class CapturingNarrator implements VegaNarrator {
        private final List<String> announced = new CopyOnWriteArrayList<>();

        @Override
        public void filler(String text, boolean urgent) {
        }

        @Override
        public void narrate(String data, String instructions) {
        }

        @Override
        public void announce(String phrase, boolean urgent) {
            announced.add(phrase);
        }
    }
}
