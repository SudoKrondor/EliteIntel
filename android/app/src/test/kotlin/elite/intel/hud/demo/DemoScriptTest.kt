package elite.intel.hud.demo

import elite.intel.hud.hud.HudSnapshot
import elite.intel.hud.protocol.HudRow
import elite.intel.hud.protocol.RowState
import elite.intel.hud.protocol.Speaker
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DemoScriptTest {

    private val words = DemoWords(
        mission = "MASSACRE", target = "TARGET", pirates = "Pirates", kills = "KILLS", stack = "STACK",
        reward = "REWARD", rewardValue = "48.2 M CR", shields = "SHIELDS", shieldsUp = "UP", offline = "OFFLINE",
        route = "ROUTE", jumps = "4 JUMPS", next = "NEXT", star = "STAR", scoopable = "K", fuel = "FUEL",
        bookmarks = "BOOKMARKS", exchanges = listOf("q1" to "a1", "q2" to "a2"),
    )

    private fun at(step: Int) = DemoScript.snapshot(step, words)

    @Test
    fun everyStepIsAGameInProgressWithItsLiveCardAmongTheCards() {
        repeat(3 * DemoScript.LOOP) { step ->
            val hud = at(step)
            assertEquals(true, hud.inGame)
            assertEquals(3, hud.cards.size)
            assertTrue("step $step", hud.cards.any { it.id == hud.live })
        }
    }

    @Test
    fun killsCountUpAndStartOverWithTheLoop() {
        fun kills(step: Int) = (at(step).cards.first().rows[1] as HudRow.Progress)
        val all = (0 until DemoScript.LOOP).map { kills(it).current }
        assertEquals(all.sorted(), all)
        assertTrue(all.first() < all.last())
        assertTrue(all.all { it <= kills(0).max })
        assertEquals(kills(0), kills(DemoScript.LOOP))
    }

    @Test
    fun theShieldsGoDownAndTheRouteGoesLiveForAWhileInEachLoop() {
        val shieldsDown = (0 until DemoScript.LOOP).filter { at(it).cards.first().rows.last().state == RowState.CRITICAL }
        val routeLive = (0 until DemoScript.LOOP).filter { at(it).live == DemoScript.ROUTE }
        assertEquals((10..17).toList(), shieldsDown)
        assertEquals((30..39).toList(), routeLive)
    }

    @Test
    fun theConversationGrowsInTurnsAndALineNeverChangesOnceSaid() {
        var seen = mapOf<Long, String>()
        repeat(2 * DemoScript.LOOP) { step ->
            val lines = at(step).lines
            assertTrue(lines.size in 1..HudSnapshot.KEPT_LINES)
            assertEquals(lines.map { it.id }.sorted(), lines.map { it.id })
            lines.forEach { line ->
                assertEquals(if (line.id % 2 == 1L) Speaker.USER else Speaker.AI, line.speaker)
                seen[line.id]?.let { assertEquals("line ${line.id} at step $step", it, line.text) }
            }
            seen = seen + lines.associate { it.id to it.text }
        }
        // Each answer follows its own question.
        val first = at(9).lines
        assertEquals(listOf("q1", "a1", "q2", "a2"), first.take(4).map { it.text })
    }
}
