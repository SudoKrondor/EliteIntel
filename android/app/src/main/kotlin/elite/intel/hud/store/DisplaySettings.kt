package elite.intel.hud.store

import android.content.Context

/**
 * How bright the HUD is drawn, as a share of full: in a dark room the phone's own lowest brightness can still be too
 * much next to the game. Dimmed by the app rather than the screen setting, so it holds whatever the phone's automatic
 * brightness does, and black stays black.
 */
object Brightness {
    val LEVELS = listOf(1f, 0.75f, 0.5f, 0.3f)

    /** The next level down, and back to full after the dimmest. */
    fun next(current: Float): Float {
        val at = LEVELS.indexOfFirst { kotlin.math.abs(it - current) < 0.01f }
        return LEVELS[(at + 1) % LEVELS.size]
    }

    fun percent(level: Float): Int = Math.round(level * 100)
}

class DisplaySettings(context: Context) {

    private val prefs = context.getSharedPreferences("display", Context.MODE_PRIVATE)

    fun brightness(): Float = prefs.getFloat(BRIGHTNESS, 1f).takeIf { it in Brightness.LEVELS } ?: 1f

    fun setBrightness(level: Float) {
        prefs.edit().putFloat(BRIGHTNESS, level).apply()
    }

    private companion object {
        const val BRIGHTNESS = "brightness"
    }
}
