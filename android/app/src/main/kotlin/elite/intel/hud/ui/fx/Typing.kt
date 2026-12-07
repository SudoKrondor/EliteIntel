package elite.intel.hud.ui.fx

/** VEGA's lines type in: quickly enough to read along, never so slowly that a long answer keeps the commander waiting. */
object Typing {
    const val CHARS_PER_SECOND = 45f
    const val LONGEST_MS = 2_000

    /** How long a line of [length] characters takes to type. */
    fun durationMs(length: Int): Int = minOf(LONGEST_MS, (length * 1000f / CHARS_PER_SECOND).toInt()).coerceAtLeast(1)
}
