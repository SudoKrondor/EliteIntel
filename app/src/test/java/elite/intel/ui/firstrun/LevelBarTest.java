package elite.intel.ui.firstrun;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LevelBarTest {

    @Test
    void silenceAndAnythingBelowTheScaleShowAnEmptyBar() {
        assertEquals(0.0, LevelBar.fraction(0));
        assertEquals(0.0, LevelBar.fraction(-5));
        assertEquals(0.0, LevelBar.fraction(10), "-70 dBFS is below the bar");
    }

    @Test
    void fullScaleFillsTheBarAndNothingOverflowsIt() {
        assertEquals(1.0, LevelBar.fraction(32768), 1e-9);
        assertEquals(1.0, LevelBar.fraction(100_000), 1e-9);
    }

    @Test
    void theScaleIsInDecibels() {
        double minus30Dbfs = 32768 * Math.pow(10, -30 / 20.0);
        assertEquals(0.5, LevelBar.fraction(minus30Dbfs), 1e-9);
    }
}
