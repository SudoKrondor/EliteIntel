package elite.intel.hud.ui

import elite.intel.hud.R
import elite.intel.hud.ui.fx.glowing
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.sp

/** Exo 2 (SIL Open Font License), bundled: Latin and Cyrillic, the same on every phone whatever fonts it has. */
private fun exo(weight: Int) = Font(
    R.font.exo2,
    FontWeight(weight),
    variationSettings = FontVariation.Settings(FontVariation.weight(weight)),
)

val Exo2 = FontFamily(exo(400), exo(500), exo(600), exo(700))

/** Every text style the HUD draws with. Each screen draws through [text], so the look changes in one place. */
object HudType {
    val title = TextStyle(fontFamily = Exo2, fontWeight = FontWeight.Bold, fontSize = 23.sp, letterSpacing = 2.5.sp)
    val subtitle = TextStyle(fontFamily = Exo2, fontWeight = FontWeight.Medium, fontSize = 13.sp, letterSpacing = 2.sp)
    val row = TextStyle(fontFamily = Exo2, fontWeight = FontWeight.SemiBold, fontSize = 18.sp)
    val rowLabel = TextStyle(fontFamily = Exo2, fontWeight = FontWeight.Medium, fontSize = 14.sp, letterSpacing = 1.5.sp)
    val transcript = TextStyle(fontFamily = Exo2, fontSize = 16.sp)
    val banner = TextStyle(fontFamily = Exo2, fontWeight = FontWeight.Bold, fontSize = 30.sp, letterSpacing = 7.sp)
    val body = TextStyle(fontFamily = Exo2, fontSize = 17.sp, textAlign = TextAlign.Center)
    val hint = TextStyle(fontFamily = Exo2, fontSize = 13.sp, letterSpacing = 0.5.sp, textAlign = TextAlign.Center)
}

enum class Anchor { START, CENTER, END }

fun Int.asColor(): Color = Color(this)

fun TextMeasurer.layout(
    text: String,
    style: TextStyle,
    color: Color,
    maxWidth: Float,
    maxLines: Int = 1,
): TextLayoutResult = measure(
    text = text,
    style = style.copy(color = color).glowing(color),
    overflow = TextOverflow.Ellipsis,
    maxLines = maxLines,
    constraints = Constraints(maxWidth = maxWidth.toInt().coerceAtLeast(1)),
)

fun TextMeasurer.layout(
    text: AnnotatedString,
    style: TextStyle,
    maxWidth: Float,
    maxLines: Int,
): TextLayoutResult = measure(
    text = text,
    style = style,
    overflow = TextOverflow.Ellipsis,
    maxLines = maxLines,
    constraints = Constraints(maxWidth = maxWidth.toInt().coerceAtLeast(1)),
)

/**
 * Draws [text] with its top at [y]; [x] is its left edge, middle or right edge as [anchor] says.
 *
 * @return the height it took
 */
fun DrawScope.text(
    measurer: TextMeasurer,
    text: String,
    style: TextStyle,
    color: Color,
    x: Float,
    y: Float,
    anchor: Anchor = Anchor.START,
    maxWidth: Float = size.width,
    maxLines: Int = 1,
): Float {
    if (text.isEmpty()) return 0f
    val layout = measurer.layout(text, style, color, maxWidth, maxLines)
    val left = when (anchor) {
        Anchor.START -> x
        Anchor.CENTER -> x - layout.size.width / 2f
        Anchor.END -> x - layout.size.width
    }
    drawText(layout, topLeft = Offset(left, y))
    return layout.size.height.toFloat()
}
