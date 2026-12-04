package elite.intel.session;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class VegaControlsHoldTest {

    @Test
    void theCheckHoldsWhenTheControlsAreNotSet() {
        VegaControlsHold hold = VegaControlsHold.fresh();

        assertTrue(hold.hold());
        assertTrue(hold.holding());
    }

    @Test
    void aStartByHandDuringTheCheckIsNotUndoneByItsAnswer() {
        VegaControlsHold hold = VegaControlsHold.fresh();

        assertFalse(hold.release(), "no hold was under way, so the screens are not told");
        assertFalse(hold.hold(), "the check's late answer does not hold the started services");
        assertFalse(hold.holding());
    }

    @Test
    void releasingAHoldSaysSoOnce() {
        VegaControlsHold hold = VegaControlsHold.fresh();
        hold.hold();

        assertTrue(hold.release());
        assertFalse(hold.release());
        assertFalse(hold.holding());
    }

    @Test
    void releasedIsFinalForTheRun() {
        VegaControlsHold hold = VegaControlsHold.fresh();
        hold.hold();
        hold.release();

        assertFalse(hold.hold());
        assertFalse(hold.holding());
    }
}
