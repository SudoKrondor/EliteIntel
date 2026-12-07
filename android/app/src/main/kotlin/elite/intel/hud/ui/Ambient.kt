package elite.intel.hud.ui

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import elite.intel.hud.hud.HudPalette
import elite.intel.hud.hud.PaletteRole
import elite.intel.hud.ui.fx.LocalHudTime
import elite.intel.hud.ui.fx.Motion
import kotlin.random.Random

private class Star(val x: Float, val y: Float, val speedDp: Float, val radiusDp: Float, val period: Float, val phase: Float)

/**
 * Behind the cards: a star field drifting so slowly it is felt more than seen, and a faint sweep line, so the screen
 * looks alive when nothing changes. Both move, so neither burns in.
 */
@Composable
fun Ambient(palette: HudPalette, modifier: Modifier = Modifier) {
    val time = LocalHudTime.current
    val stars = remember {
        val random = Random(1764)
        List(70) {
            Star(
                x = random.nextFloat(), y = random.nextFloat(),
                speedDp = 0.6f + random.nextFloat() * 2.4f,
                radiusDp = 0.5f + random.nextFloat() * 0.9f,
                period = Motion.STAR_TWINKLE_MIN + random.nextFloat() * (Motion.STAR_TWINKLE_MAX - Motion.STAR_TWINKLE_MIN),
                phase = random.nextFloat() * 10f,
            )
        }
    }
    Canvas(modifier) {
        val t = time.floatValue
        for (star in stars) {
            val travel = t * star.speedDp * density
            val x = ((star.x * size.width - travel) % size.width + size.width) % size.width
            val alpha = 0.07f + 0.20f * Motion.wave(t + star.phase, star.period)
            drawCircle(Color.White.copy(alpha = alpha), star.radiusDp * density, Offset(x, star.y * size.height))
        }
        val sweep = palette[PaletteRole.PRIMARY].asColor()
        val y = (t % Motion.SWEEP_PERIOD) / Motion.SWEEP_PERIOD * size.height
        val trail = 32.dp.toPx()
        drawRect(
            Brush.verticalGradient(listOf(Color.Transparent, sweep.copy(alpha = 0.03f)), startY = y - trail, endY = y),
            topLeft = Offset(0f, y - trail), size = Size(size.width, trail),
        )
        drawLine(sweep.copy(alpha = 0.07f), Offset(0f, y), Offset(size.width, y), 1.dp.toPx())
    }
}
