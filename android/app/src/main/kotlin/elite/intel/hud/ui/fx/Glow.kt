package elite.intel.hud.ui.fx

import android.graphics.BlurMaskFilter
import android.graphics.Paint
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asAndroidPath
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.TextStyle

/*
 * Light for the GLOW tier (Android 9 to 11), which has no screen-wide bloom: each line, dot and letter carries its own
 * halo. On the higher tiers the bloom pass lights everything at once, so these draw plain.
 */

private const val HALO_ALPHA = 0.55f

/** The halo's paint, shared: drawing runs on the main thread only. */
private val haloPaint = Paint(Paint.ANTI_ALIAS_FLAG)
private val blurs = HashMap<Int, BlurMaskFilter>()

private fun haloOn(): Boolean = Effects.tier == EffectTier.GLOW

private inline fun DrawScope.halo(color: Color, radius: Float, draw: (android.graphics.Canvas, Paint) -> Unit) {
    if (!haloOn() || color.alpha <= 0f) return
    val key = radius.toInt().coerceAtLeast(1)
    haloPaint.reset()
    haloPaint.isAntiAlias = true
    haloPaint.color = color.copy(alpha = color.alpha * HALO_ALPHA).toArgb()
    haloPaint.maskFilter = blurs.getOrPut(key) { BlurMaskFilter(key.toFloat(), BlurMaskFilter.Blur.NORMAL) }
    drawIntoCanvas { draw(it.nativeCanvas, haloPaint) }
}

fun DrawScope.glowLine(color: Color, start: Offset, end: Offset, width: Float) {
    halo(color, width * 3f + 4f) { canvas, paint ->
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = width * 2.5f
        paint.strokeCap = Paint.Cap.ROUND
        canvas.drawLine(start.x, start.y, end.x, end.y, paint)
    }
    drawLine(color, start, end, width)
}

fun DrawScope.glowCircle(color: Color, radius: Float, center: Offset) {
    halo(color, radius * 1.5f + 3f) { canvas, paint ->
        paint.style = Paint.Style.FILL
        canvas.drawCircle(center.x, center.y, radius * 1.4f, paint)
    }
    drawCircle(color, radius, center)
}

fun DrawScope.glowRect(color: Color, topLeft: Offset, size: Size, corner: Float) {
    halo(color, size.height + 2f) { canvas, paint ->
        paint.style = Paint.Style.FILL
        canvas.drawRoundRect(topLeft.x, topLeft.y, topLeft.x + size.width, topLeft.y + size.height, corner, corner, paint)
    }
    drawRoundRect(color, topLeft, size, CornerRadius(corner))
}

/** An outline, round-jointed, with a halo on the GLOW tier. */
fun DrawScope.glowPath(color: Color, path: Path, width: Float) {
    halo(color, width * 3f + 4f) { canvas, paint ->
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = width * 2.5f
        paint.strokeCap = Paint.Cap.ROUND
        paint.strokeJoin = Paint.Join.ROUND
        canvas.drawPath(path.asAndroidPath(), paint)
    }
    drawPath(path, color, style = Stroke(width, cap = StrokeCap.Round, join = StrokeJoin.Round))
}

/** Text with a halo of its own colour, on the GLOW tier only. */
fun TextStyle.glowing(color: Color): TextStyle =
    if (haloOn() && color.alpha > 0f) copy(shadow = Shadow(color.copy(alpha = color.alpha * 0.8f), Offset.Zero, 10f))
    else this
