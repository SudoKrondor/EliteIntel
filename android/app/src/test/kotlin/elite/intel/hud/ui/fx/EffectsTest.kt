package elite.intel.hud.ui.fx

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class EffectsTest {

    @Test
    fun eachAndroidVersionGetsTheTierTheSpecGivesIt() {
        assertEquals(EffectTier.GLOW, EffectTier.forSdk(28))
        assertEquals(EffectTier.GLOW, EffectTier.forSdk(30))
        assertEquals(EffectTier.BLOOM, EffectTier.forSdk(31))
        assertEquals(EffectTier.BLOOM, EffectTier.forSdk(32))
        assertEquals(EffectTier.FULL, EffectTier.forSdk(33))
        assertEquals(EffectTier.FULL, EffectTier.forSdk(37))
    }

    @Test
    fun aTierAskedForIsHonouredOnlyDownward() {
        assertEquals(EffectTier.GLOW, EffectTier.capped(EffectTier.FULL, "glow"))
        assertEquals(EffectTier.BLOOM, EffectTier.capped(EffectTier.FULL, "BLOOM"))
        assertEquals(EffectTier.GLOW, EffectTier.capped(EffectTier.GLOW, "full"))
        assertEquals(EffectTier.FULL, EffectTier.capped(EffectTier.FULL, "plasma"))
        assertEquals(EffectTier.FULL, EffectTier.capped(EffectTier.FULL, null))
    }

    @Test
    fun nothingFlashesFasterThanThreeTimesASecond() {
        for (period in Motion.PULSE_PERIODS) assertTrue("period $period", period >= 1f / 3f)
        assertTrue(Motion.GRAIN_FPS <= 12f)
    }

    @Test
    fun theWaveStaysBetweenNothingAndFull() {
        for (i in 0..200) {
            val v = Motion.wave(i * 0.037f, Motion.LIVE_BEACON_PERIOD)
            assertTrue(v in 0f..1f)
        }
    }

    @Test
    fun theFrameDriftsAFewDpAndGlidesBetweenSpots() {
        assertEquals(0f to 0f, BurnInDrift.at(0f))
        assertEquals(0f to 0f, BurnInDrift.at(BurnInDrift.STEP_SECONDS - 1f))
        assertEquals(3f to 1f, BurnInDrift.at(BurnInDrift.STEP_SECONDS + BurnInDrift.GLIDE_SECONDS))
        val halfway = BurnInDrift.at(BurnInDrift.STEP_SECONDS + BurnInDrift.GLIDE_SECONDS / 2)
        assertEquals(1.5f, halfway.first, 0.001f)
        assertEquals(0.5f, halfway.second, 0.001f)
        // A four-hour session never leaves the few-dp box, and every step moves it.
        var t = 0f
        while (t < 4 * 3600f) {
            val (x, y) = BurnInDrift.at(t)
            assertTrue(abs(x) <= BurnInDrift.MAX_DP && abs(y) <= BurnInDrift.MAX_DP)
            t += 7.3f
        }
        for (step in 0 until 16) {
            assertTrue(BurnInDrift.at(step * BurnInDrift.STEP_SECONDS + 10f) !=
                BurnInDrift.at((step + 1) * BurnInDrift.STEP_SECONDS + 10f))
        }
    }

    @Test
    fun thePagerGoesBackOnlyAfterTheScreenWasLeftAlone() {
        val touched = 1_000L
        val later = touched + LiveCardPolicy.IDLE_MS
        assertFalse(LiveCardPolicy.shouldReturn(later - 1, touched, current = 2, live = 0))
        assertTrue(LiveCardPolicy.shouldReturn(later, touched, current = 2, live = 0))
        assertFalse(LiveCardPolicy.shouldReturn(later, touched, current = 0, live = 0))
        assertFalse(LiveCardPolicy.shouldReturn(later, touched, current = 2, live = -1))
        assertFalse(LiveCardPolicy.followsNewLive(touched + 5_000, touched))
        assertTrue(LiveCardPolicy.followsNewLive(later, touched))
    }

    @Test
    fun aLineTypesAtReadingSpeedButNeverForLong() {
        assertEquals(1_000, Typing.durationMs(45))
        assertEquals(Typing.LONGEST_MS, Typing.durationMs(900))
        assertEquals(1, Typing.durationMs(0))
    }
}
