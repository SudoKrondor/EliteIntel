package elite.intel.crew;

import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The station on a thread is a scope, like the commander file in {@code Database.inCommanderFile}: it holds for
 * the work it wraps and gives the thread back as it found it, even when the work throws, so the next job on a
 * pooled thread never speaks as the last one's station.
 */
class SpeakingStationTest {

    @Test
    void aThreadWithNoStationSpeaksAsVega() {
        assertEquals(CrewStation.VEGA, SpeakingStation.current());
    }

    @Test
    void aStationHoldsForTheWorkItWrapsAndNoLonger() {
        AtomicReference<CrewStation> inner = new AtomicReference<>();
        AtomicReference<CrewStation> outerAfterInner = new AtomicReference<>();

        SpeakingStation.run(CrewStation.SCIENCE, () -> {
            SpeakingStation.run(CrewStation.NAVIGATION, () -> inner.set(SpeakingStation.current()));
            outerAfterInner.set(SpeakingStation.current());
        });

        assertEquals(CrewStation.NAVIGATION, inner.get());
        assertEquals(CrewStation.SCIENCE, outerAfterInner.get(), "a nested station gives the outer one back");
        assertEquals(CrewStation.VEGA, SpeakingStation.current());
    }

    @Test
    void workThatThrowsStillGivesTheThreadBack() {
        assertThrows(IllegalStateException.class, () -> SpeakingStation.run(CrewStation.TACTICAL, () -> {
            throw new IllegalStateException("boom");
        }));

        assertEquals(CrewStation.VEGA, SpeakingStation.current());
    }

    @Test
    void anotherThreadDoesNotSeeTheStation() throws Exception {
        AtomicReference<CrewStation> elsewhere = new AtomicReference<>();

        SpeakingStation.run(CrewStation.LOGISTICS, () -> {
            Thread other = Thread.ofVirtual().start(() -> elsewhere.set(SpeakingStation.current()));
            try {
                other.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });

        assertEquals(CrewStation.VEGA, elsewhere.get());
    }

    @Test
    void onlyOfficersAreReadBackFromStorage() {
        assertEquals(CrewStation.SCIENCE, CrewStation.fromStored("SCIENCE"));
        assertNull(CrewStation.fromStored("VEGA"), "VEGA is never a stored crew row");
        assertNull(CrewStation.fromStored("CHEF"));
        assertNull(CrewStation.fromStored(null));
    }
}
