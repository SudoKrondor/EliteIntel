package elite.intel.hud.ui.fx

/**
 * When the pager may move by itself. The live card is what the commander most likely wants, but a card they are
 * reading is never pulled out from under them: after a touch, the pager waits [IDLE_MS] before it moves.
 */
object LiveCardPolicy {
    /** About 20 seconds, as the spec asks; there is no setting for it. */
    const val IDLE_MS = 20_000L

    /** Glide back to the live card: the commander is on another one and has not touched the screen for a while. */
    fun shouldReturn(nowMs: Long, lastTouchMs: Long, current: Int, live: Int): Boolean =
        live >= 0 && current != live && nowMs - lastTouchMs >= IDLE_MS

    /** The live card changed: follow it at once only if the commander is not handling the screen. */
    fun followsNewLive(nowMs: Long, lastTouchMs: Long): Boolean = nowMs - lastTouchMs >= IDLE_MS
}
