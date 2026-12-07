package elite.intel.hud.link

import org.junit.Assert.assertEquals
import org.junit.Test

class FailureTallyTest {

    @Test
    fun countsEachReasonAndTimesFromTheFirstFailure() {
        val tally = FailureTally()
        assertEquals(emptyMap<String, Int>(), tally.counts())
        assertEquals(0L, tally.seconds(5_000))

        tally.record(LostReason.BLOCKED, 10_000)
        tally.record(LostReason.BLOCKED, 14_000)
        tally.record(LostReason.NOT_LISTENING, 20_000)

        assertEquals(mapOf("BLOCKED" to 2, "NOT_LISTENING" to 1), tally.counts())
        assertEquals(42L, tally.seconds(52_000))
    }

    @Test
    fun aGoodConnectionStartsTheCountAgain() {
        val tally = FailureTally()
        tally.record(LostReason.LINK_LOST, 1_000)
        tally.clear()

        assertEquals(emptyMap<String, Int>(), tally.counts())
        assertEquals(0L, tally.seconds(60_000))
    }
}
