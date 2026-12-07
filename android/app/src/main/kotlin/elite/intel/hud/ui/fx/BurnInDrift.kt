package elite.intel.hud.ui.fx

/**
 * The whole frame moves a few pixels every few minutes, so four hours of the same lines in the same place do not burn
 * into an OLED screen. It glides to each spot over a few seconds, too slowly to see.
 */
object BurnInDrift {
    const val STEP_SECONDS = 150f
    const val GLIDE_SECONDS = 4f

    /** Where the frame stands, in dp from its true place: a loop of spots at most 3 dp out. */
    private val SPOTS = listOf(
        0f to 0f, 3f to 1f, 1f to 3f, -2f to 2f, -3f to -1f, -1f to -3f, 2f to -2f, 0f to 2f,
    )

    const val MAX_DP = 3f

    /** The offset in dp, [seconds] after the display started. */
    fun at(seconds: Float): Pair<Float, Float> {
        val step = (seconds / STEP_SECONDS).toInt()
        val into = seconds - step * STEP_SECONDS
        val to = SPOTS[step % SPOTS.size]
        if (step == 0 || into >= GLIDE_SECONDS) return to
        val from = SPOTS[(step - 1) % SPOTS.size]
        val f = into / GLIDE_SECONDS
        return (from.first + (to.first - from.first) * f) to (from.second + (to.second - from.second) * f)
    }
}
