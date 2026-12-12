package elite.intel.ui.motion;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The clock runs only while one of the app's windows is active and something animates, so nothing is drawn while the
 * commander is in the game; when it stops, every animation gets one last tick to paint itself at rest.
 */
class HudMotionTest {

    @Test
    void ticksOnlyWhileTheAppIsActiveAndSomethingAnimates() {
        HudMotion motion = new HudMotion();
        HudMotion.Animation animation = () -> { };

        motion.add(animation);
        assertFalse(motion.isTicking(), "another window (the game) is active");

        motion.setAppActive(true);
        assertTrue(motion.isTicking());

        motion.remove(animation);
        assertFalse(motion.isTicking(), "nothing left to animate");
    }

    @Test
    void stoppingGivesEveryAnimationOneLastTickToPaintAtRest() {
        HudMotion motion = new HudMotion();
        List<Boolean> liveAtTick = new ArrayList<>();
        motion.add(() -> liveAtTick.add(motion.isLive()));
        motion.setAppActive(true);

        motion.setAppActive(false);

        assertFalse(motion.isTicking());
        assertEquals(List.of(false), liveAtTick, "one tick, told the motion is over");
    }

    @Test
    void anAnimationCanRemoveItselfFromItsOwnTick() {
        HudMotion motion = new HudMotion();
        motion.add(new HudMotion.Animation() {
            @Override
            public void tick() {
                motion.remove(this);
            }
        });
        motion.setAppActive(true);

        motion.setAppActive(false);

        assertFalse(motion.isTicking());
    }
}
