package elite.intel.hud.demo

import elite.intel.hud.hud.HudSnapshot
import elite.intel.hud.protocol.HudCard
import elite.intel.hud.protocol.HudLine
import elite.intel.hud.protocol.HudRow
import elite.intel.hud.protocol.RowState
import elite.intel.hud.protocol.Speaker

/** The made-up HUD's words, in the app's language (see `DemoHud`). Place names are the game's, never translated. */
data class DemoWords(
    val mission: String,
    val target: String,
    val pirates: String,
    val kills: String,
    val stack: String,
    val reward: String,
    val rewardValue: String,
    val shields: String,
    val shieldsUp: String,
    val offline: String,
    val route: String,
    val jumps: String,
    val next: String,
    val star: String,
    val scoopable: String,
    val fuel: String,
    val bookmarks: String,
    /** What the commander says and what the ship answers, in turn. */
    val exchanges: List<Pair<String, String>>,
)

/**
 * A HUD with nobody behind it, for someone with no PC to pair: Play's reviewers, and a commander deciding whether
 * the app is worth setting up. It moves the way the real one does - kills counting up, a warning, the live card
 * changing, a conversation typing in - so the cockpit's animations all show. A pure function of the step, so the
 * same step always draws the same HUD and a test can walk it.
 */
object DemoScript {

    /** How often the demo moves on. */
    const val STEP_MS = 2_000L

    /** Steps before the demo starts over: two minutes. */
    const val LOOP = 60

    const val MISSION = "demo-mission"
    const val ROUTE = "demo-route"
    const val BOOKMARKS = "demo-bookmarks"

    /** The shields are down for these steps of each loop, to show a critical row. */
    private val SHIELDS_DOWN = 10..17

    /** The route is the live card for these, as if the ship had just jumped. */
    private val ROUTE_LIVE = 30..39

    /** A new conversation line every this many steps. */
    private const val LINE_EVERY = 3

    private const val FIRST_KILLS = 18
    private const val KILLS_NEEDED = 40
    private const val KILLS_EVERY = 3

    private val PLACES = listOf("Jameson Memorial", "Hutton Orbital", "Sol", "Colonia", "Shinrarta Dezhra",
        "Sagittarius A*", "Beagle Point")

    private const val COMMANDER = "CMDR"
    private const val SHIP = "VEGA"

    fun snapshot(step: Int, words: DemoWords): HudSnapshot {
        val inLoop = step.mod(LOOP)
        return HudSnapshot(
            pc = "DEMO",
            inGame = true,
            cards = listOf(mission(inLoop, words), route(words), bookmarks(words)),
            live = if (inLoop in ROUTE_LIVE) ROUTE else MISSION,
            lines = lines(step, words),
        )
    }

    private fun mission(inLoop: Int, words: DemoWords): HudCard {
        val kills = FIRST_KILLS + inLoop / KILLS_EVERY
        val shieldsDown = inLoop in SHIELDS_DOWN
        return HudCard(MISSION, words.mission, "HIP 21991", listOf(
            HudRow.Value(words.target, words.pirates, RowState.NORMAL),
            HudRow.Progress(words.kills, kills, KILLS_NEEDED, if (kills > 30) RowState.GOOD else RowState.WARN),
            HudRow.Track(words.stack, "4", listOf(RowState.GOOD, RowState.GOOD, RowState.WARN, RowState.CRITICAL),
                RowState.NORMAL),
            HudRow.Value(words.reward, words.rewardValue, RowState.GOOD),
            if (shieldsDown) HudRow.Value(words.shields, words.offline, RowState.CRITICAL)
            else HudRow.Value(words.shields, words.shieldsUp, RowState.GOOD),
        ), page = null)
    }

    private fun route(words: DemoWords) = HudCard(ROUTE, words.route, words.jumps, listOf(
        HudRow.Value(words.next, "Shinrarta Dezhra", RowState.NORMAL),
        HudRow.Value(words.star, words.scoopable, RowState.GOOD),
        HudRow.Value(words.fuel, "72 %", RowState.NORMAL),
    ), page = null)

    private fun bookmarks(words: DemoWords) = HudCard(BOOKMARKS, words.bookmarks, "", PLACES.mapIndexed { i, place ->
        HudRow.Value("${i + 1}.", place, RowState.NORMAL)
    }, page = null)

    /**
     * Line k is said at step k x [LINE_EVERY]: the commander's even, the ship's odd. Ids keep rising across loops, as
     * the PC's do, so the cockpit types each new line in.
     */
    private fun lines(step: Int, words: DemoWords): List<HudLine> {
        if (words.exchanges.isEmpty()) return emptyList()
        val said = step / LINE_EVERY + 1
        return (maxOf(0, said - HudSnapshot.KEPT_LINES) until said).map { k ->
            val (question, answer) = words.exchanges[(k / 2) % words.exchanges.size]
            if (k % 2 == 0) HudLine(k + 1L, Speaker.USER, COMMANDER, question)
            else HudLine(k + 1L, Speaker.AI, SHIP, answer)
        }
    }
}
