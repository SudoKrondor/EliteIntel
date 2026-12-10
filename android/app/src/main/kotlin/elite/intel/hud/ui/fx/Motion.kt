package elite.intel.hud.ui.fx

import kotlin.math.PI
import kotlin.math.sin

/**
 * Every period that makes something brighten and dim, in one place, so a test can hold them all to the spec's one
 * rule for animation: nothing flashes faster than three times a second, so the display is safe for photosensitive
 * players. The shader's grain and the signal-lost static are fine speckle under a tenth of full brightness, not
 * flashes, and change at most [GRAIN_FPS] times a second.
 */
object Motion {
    /** The live card's beacon. */
    const val LIVE_BEACON_PERIOD = 1.6f

    /** A CRITICAL row keeps this slow pulse. */
    const val CRITICAL_PERIOD = 2.2f

    /** A WARN row pulses once, over this long. */
    const val WARN_PULSE_SECONDS = 0.9f

    /** The screen edge that points at the live card. */
    const val EDGE_PULSE_PERIOD = 2.0f

    /** The standby banner, the display at rest. */
    const val STANDBY_BREATH_PERIOD = 5.0f

    /** One glitch of the signal-lost banner, at most this often. */
    const val GLITCH_INTERVAL = 2.7f

    /** The connecting screen's radar sweep. */
    const val RADAR_PERIOD = 2.5f

    /** The reconnecting strip over the cockpit while a dropped link is tried again. */
    const val RECONNECTING_PERIOD = 1.8f

    /** The voice button breathing while VEGA sleeps. */
    const val VOICE_ASLEEP_PERIOD = 4.0f

    /** The light that runs along the voice button's foot. */
    const val VOICE_TICKS_PERIOD = 2.9f

    /** The ambient sweep line, top to bottom. */
    const val SWEEP_PERIOD = 9.0f

    /** The shader's faint flicker: its fastest sine. */
    const val FLICKER_PERIOD = (2 * PI / 1.7).toFloat()

    /** The slowest a star twinkles, and the fastest. */
    const val STAR_TWINKLE_MIN = 3.5f
    const val STAR_TWINKLE_MAX = 9.0f

    const val GRAIN_FPS = 12f

    /** Everything above that repeats or pulses: the test's list. */
    val PULSE_PERIODS = listOf(
        LIVE_BEACON_PERIOD, CRITICAL_PERIOD, WARN_PULSE_SECONDS, EDGE_PULSE_PERIOD, STANDBY_BREATH_PERIOD,
        GLITCH_INTERVAL, RADAR_PERIOD, RECONNECTING_PERIOD, SWEEP_PERIOD, FLICKER_PERIOD, STAR_TWINKLE_MIN,
        VOICE_ASLEEP_PERIOD, VOICE_TICKS_PERIOD,
    )

    /** 0 to 1 and back, once per [period] seconds. */
    fun wave(seconds: Float, period: Float): Float = 0.5f + 0.5f * sin(2f * PI.toFloat() * seconds / period)
}
