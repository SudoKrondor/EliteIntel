package elite.intel.hud.ui.fx

import androidx.compose.runtime.Composable
import androidx.compose.runtime.FloatState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.withFrameNanos

/**
 * Seconds since the display started, advanced every frame. Everything ambient reads it while drawing, never while
 * composing, so the clock redraws what moves and recomposes nothing.
 */
val LocalHudTime = staticCompositionLocalOf<FloatState> { error("HudApp provides the clock") }

@Composable
fun rememberHudTime(): FloatState {
    val time = remember { mutableFloatStateOf(0f) }
    LaunchedEffect(Unit) {
        val start = withFrameNanos { it }
        while (true) withFrameNanos { time.floatValue = (it - start) / 1_000_000_000f }
    }
    return time
}
