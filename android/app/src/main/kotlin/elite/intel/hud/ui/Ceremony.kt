package elite.intel.hud.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import elite.intel.hud.R
import elite.intel.hud.hud.HudPalette
import elite.intel.hud.hud.PaletteRole
import elite.intel.hud.ui.fx.glowLine

/** The boot sequence's length. */
private const val BOOT_MS = 2_600

/** How long "LINK ESTABLISHED" stays over the screen once the PC answers. */
private const val LINK_FLASH_MS = 1_700

/** 0 to 1 over the stretch from [from] to [to] of a 0-to-1 timeline. */
private fun span(t: Float, from: Float, to: Float) = ((t - from) / (to - from)).coerceIn(0f, 1f)

/**
 * The start-up sequence when the app opens: the frame opens out from the middle, a rule draws across, the name types
 * in, the systems come online, and it all fades into whatever screen is next. Touches pass straight through it.
 */
@Composable
fun BootSequence(palette: HudPalette, onDone: () -> Unit) {
    val measurer = rememberTextMeasurer()
    val progress = remember { Animatable(0f) }
    val title = stringResource(R.string.boot_title)
    val lines = listOf(stringResource(R.string.boot_line_display), stringResource(R.string.boot_line_link))
    LaunchedEffect(Unit) {
        progress.animateTo(1f, tween(BOOT_MS, easing = LinearEasing))
        onDone()
    }
    Canvas(Modifier.fillMaxSize()) {
        val t = progress.value
        val fadeOut = 1f - span(t, 0.82f, 1f)
        drawRect(Color.Black.copy(alpha = fadeOut))
        val primary = palette[PaletteRole.PRIMARY].asColor().copy(alpha = fadeOut)
        val dim = palette[PaletteRole.DISABLED].asColor().copy(alpha = fadeOut)
        val middle = Offset(size.width / 2, size.height / 2)

        // The frame's corners open out from the middle.
        val open = span(t, 0f, 0.28f)
        val halfW = size.width * 0.42f * open
        val halfH = size.height * 0.30f * open
        val arm = 22.dp.toPx() * open
        val stroke = 2.dp.toPx()
        for (sx in listOf(-1f, 1f)) for (sy in listOf(-1f, 1f)) {
            val corner = Offset(middle.x + sx * halfW, middle.y + sy * halfH)
            glowLine(primary.copy(alpha = primary.alpha * 0.7f), corner, Offset(corner.x - sx * arm, corner.y), stroke)
            glowLine(primary.copy(alpha = primary.alpha * 0.7f), corner, Offset(corner.x, corner.y - sy * arm), stroke)
        }

        // A rule draws across under the name.
        val rule = span(t, 0.18f, 0.45f)
        val ruleY = middle.y + 8.dp.toPx()
        if (rule > 0f) {
            glowLine(primary, Offset(middle.x - halfW * rule, ruleY), Offset(middle.x + halfW * rule, ruleY), 1.5.dp.toPx())
        }

        // The name types in above it.
        val typed = (title.length * span(t, 0.30f, 0.55f)).toInt()
        if (typed > 0) {
            text(measurer, title.take(typed), HudType.banner, primary, middle.x,
                ruleY - 52.dp.toPx(), Anchor.CENTER, size.width - 32.dp.toPx())
        }

        // The systems come online, one line after another.
        var y = ruleY + 18.dp.toPx()
        lines.forEachIndexed { i, line ->
            val on = span(t, 0.52f + i * 0.12f, 0.62f + i * 0.12f)
            if (on > 0f) {
                text(measurer, line, HudType.subtitle, dim.copy(alpha = dim.alpha * on), middle.x, y, Anchor.CENTER,
                    size.width - 32.dp.toPx())
            }
            y += 22.dp.toPx()
        }
    }
}

/**
 * "LINK ESTABLISHED" across the middle of the screen when the PC answers, over whatever is already showing, then gone.
 * A sweep runs along the band as it opens, the reconnect sweep after a lost signal.
 */
@Composable
fun LinkFlash(flash: Int, palette: HudPalette) {
    val measurer = rememberTextMeasurer()
    val label = stringResource(R.string.link_established)
    val progress = remember(flash) { Animatable(0f) }
    LaunchedEffect(flash) { progress.animateTo(1f, tween(LINK_FLASH_MS, easing = LinearEasing)) }
    if (progress.value >= 1f) return
    Canvas(Modifier.fillMaxSize()) {
        val t = progress.value
        val show = span(t, 0f, 0.15f) * (1f - span(t, 0.7f, 1f))
        if (show <= 0f) return@Canvas
        val color = palette[PaletteRole.SUCCESS].asColor()
        val bandHeight = 64.dp.toPx() * span(t, 0f, 0.15f)
        val top = size.height / 2 - bandHeight / 2
        drawRect(Color.Black.copy(alpha = 0.82f * show), Offset(0f, top), Size(size.width, bandHeight))
        glowLine(color.copy(alpha = 0.6f * show), Offset(0f, top), Offset(size.width, top), 1.dp.toPx())
        glowLine(color.copy(alpha = 0.6f * show), Offset(0f, top + bandHeight), Offset(size.width, top + bandHeight),
            1.dp.toPx())
        val sweepX = size.width * span(t, 0f, 0.55f)
        drawRect(
            Brush.horizontalGradient(listOf(Color.Transparent, color.copy(alpha = 0.35f * show)),
                startX = sweepX - 90.dp.toPx(), endX = sweepX),
            topLeft = Offset(sweepX - 90.dp.toPx(), top), size = Size(90.dp.toPx(), bandHeight),
        )
        text(measurer, label, HudType.banner, color.copy(alpha = show), size.width / 2,
            size.height / 2 - 20.dp.toPx(), Anchor.CENTER, size.width - 24.dp.toPx())
    }
}
