package elite.intel.ui.screen;

import org.junit.jupiter.api.Test;

import java.awt.Rectangle;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * The main window goes back where the commander left it, on whichever screen that was, and never somewhere it cannot
 * be reached.
 */
class WindowPlacementTest {

    /** A 2560x1440 main screen with a taskbar, and a 1920x1080 second screen to its right. */
    private static final Rectangle MAIN = new Rectangle(0, 0, 2560, 1400);
    private static final Rectangle SECOND = new Rectangle(2560, 0, 1920, 1040);
    private static final List<Rectangle> TWO_SCREENS = List.of(MAIN, SECOND);

    @Test
    void aWindowNeverPlacedOpensInItsDefaultPlace() {
        assertEquals(Optional.empty(), WindowPlacement.restore(new Rectangle(0, 0, 0, 0), TWO_SCREENS));
    }

    @Test
    void aWindowLeftOnTheSecondScreenGoesBackThere() {
        Rectangle left = new Rectangle(2700, 50, 1500, 900);
        assertEquals(Optional.of(left), WindowPlacement.restore(left, TWO_SCREENS));
    }

    @Test
    void aWindowLeftOnAScreenThatIsGoneOpensInItsDefaultPlace() {
        Rectangle left = new Rectangle(2700, 50, 1500, 900);
        assertEquals(Optional.empty(), WindowPlacement.restore(left, List.of(MAIN)));
    }

    @Test
    void aWindowAcrossTwoScreensGoesWhollyOntoTheOneHoldingMostOfIt() {
        Rectangle left = new Rectangle(2200, 100, 1500, 900);
        assertEquals(Optional.of(new Rectangle(2560, 100, 1500, 900)), WindowPlacement.restore(left, TWO_SCREENS));
    }

    @Test
    void aWindowWithItsTitleBarAboveTheScreenComesDownWhereItCanBeDragged() {
        Rectangle left = new Rectangle(100, -300, 1500, 900);
        assertEquals(Optional.of(new Rectangle(100, 0, 1500, 900)), WindowPlacement.restore(left, TWO_SCREENS));
    }

    @Test
    void aWindowBiggerThanItsScreenNowShrinksToFit() {
        Rectangle left = new Rectangle(2560, 0, 1920, 1300);
        assertEquals(Optional.of(new Rectangle(2560, 0, 1920, 1040)), WindowPlacement.restore(left, TWO_SCREENS));
    }
}
