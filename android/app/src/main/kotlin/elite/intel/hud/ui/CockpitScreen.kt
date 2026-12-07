package elite.intel.hud.ui

import android.content.res.Configuration
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import elite.intel.hud.R
import elite.intel.hud.hud.HudPalette
import elite.intel.hud.hud.HudSnapshot
import elite.intel.hud.hud.PaletteRole
import elite.intel.hud.protocol.HudCard
import elite.intel.hud.protocol.HudLine
import elite.intel.hud.protocol.HudRow
import elite.intel.hud.protocol.Speaker

private val HEADER_HEIGHT = 72.dp
private val ROW_HEIGHT = 44.dp
private val SIDE = 18.dp

/**
 * The cards in a pager, one per page, with the transcript below them (beside them in landscape). Plain drawing:
 * the cockpit look, the live beacon's pulse and going back to the live card by itself come in slice 4.
 */
@Composable
fun CockpitScreen(hud: HudSnapshot, modifier: Modifier = Modifier) {
    val landscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
    if (landscape) {
        Row(modifier.fillMaxSize()) {
            Column(Modifier.weight(0.62f).fillMaxHeight()) { CardPager(hud, Modifier.weight(1f)) }
            Transcript(hud.lines, hud.palette, Modifier.weight(0.38f).fillMaxHeight())
        }
    } else {
        Column(modifier.fillMaxSize()) {
            CardPager(hud, Modifier.weight(1f))
            Transcript(hud.lines, hud.palette, Modifier.fillMaxWidth().height(170.dp))
        }
    }
}

@Composable
private fun CardPager(hud: HudSnapshot, modifier: Modifier) {
    val cards = hud.cards
    val pager = rememberPagerState(pageCount = { cards.size })
    // The pager opens on the live card, which the PC puts first.
    Column(modifier) {
        if (cards.isEmpty()) {
            NoCards(hud.palette, Modifier.weight(1f).fillMaxWidth())
        } else {
            HorizontalPager(
                state = pager,
                modifier = Modifier.weight(1f).fillMaxWidth(),
                // Keyed by id, so the card on screen stays on screen when others come and go.
                key = { cards[it].id },
            ) { page ->
                CardView(cards[page], live = cards[page].id == hud.live, palette = hud.palette)
            }
        }
        PageDots(cards, hud.live, pager.currentPage, hud.palette)
    }
}

@Composable
private fun CardView(card: HudCard, live: Boolean, palette: HudPalette) {
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    val scroll = rememberScrollState()
    val liveLabel = stringResource(R.string.cockpit_live)
    // The commander turned the overlay's page by voice: bring the same rows into view.
    LaunchedEffect(card.page?.first) {
        val first = card.page?.first ?: return@LaunchedEffect
        scroll.animateScrollTo(with(density) { (HEADER_HEIGHT + ROW_HEIGHT * first).roundToPx() })
    }
    Box(Modifier.fillMaxSize().verticalScroll(scroll)) {
        Canvas(Modifier.fillMaxWidth().height(HEADER_HEIGHT + ROW_HEIGHT * card.rows.size + 24.dp)) {
            val side = SIDE.toPx()
            val primary = palette[PaletteRole.PRIMARY].asColor()
            val dim = palette[PaletteRole.DISABLED].asColor()
            val right = size.width - side

            text(measurer, card.title, HudType.title, primary, side, 14.dp.toPx(), maxWidth = right - side - 90.dp.toPx())
            if (live) text(measurer, liveLabel, HudType.subtitle, primary, right, 20.dp.toPx(), Anchor.END)
            text(measurer, card.subtitle, HudType.subtitle, dim, side, 44.dp.toPx(), maxWidth = right - side)
            drawLine(dim, Offset(side, HEADER_HEIGHT.toPx() - 4.dp.toPx()), Offset(right, HEADER_HEIGHT.toPx() - 4.dp.toPx()),
                strokeWidth = 1.dp.toPx())

            card.rows.forEachIndexed { index, row ->
                val top = HEADER_HEIGHT.toPx() + ROW_HEIGHT.toPx() * index
                drawRow(measurer, row, palette, side, right, top, ROW_HEIGHT.toPx())
            }
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawRow(
    measurer: androidx.compose.ui.text.TextMeasurer,
    row: HudRow,
    palette: HudPalette,
    left: Float,
    right: Float,
    top: Float,
    height: Float,
) {
    val labelColor = palette[PaletteRole.DISABLED].asColor()
    val valueColor = palette.of(row.state).asColor()
    val width = right - left
    val textTop = top + (height - 24.dp.toPx()) / 2
    when (row) {
        is HudRow.Value -> {
            val labelWidth = text(measurer, row.label, HudType.rowLabel, labelColor, left, textTop + 1.dp.toPx(),
                maxWidth = width * 0.45f)
            text(measurer, row.value, HudType.row, valueColor, right, textTop, Anchor.END,
                maxWidth = if (labelWidth > 0) width * 0.53f else width)
        }

        is HudRow.Progress -> {
            text(measurer, row.label, HudType.rowLabel, labelColor, left, textTop + 1.dp.toPx(), maxWidth = width * 0.4f)
            val readout = "${row.current} / ${row.max}"
            text(measurer, readout, HudType.row, valueColor, right, textTop, Anchor.END, maxWidth = width * 0.25f)
            val barLeft = left + width * 0.42f
            val barRight = right - width * 0.27f
            val barTop = top + height / 2 - 4.dp.toPx()
            val barSize = Size(barRight - barLeft, 8.dp.toPx())
            drawRoundRect(labelColor, Offset(barLeft, barTop), barSize, CornerRadius(2.dp.toPx()),
                style = Stroke(1.dp.toPx()))
            drawRoundRect(valueColor, Offset(barLeft, barTop), Size(barSize.width * row.fraction, barSize.height),
                CornerRadius(2.dp.toPx()))
        }

        is HudRow.Track -> {
            text(measurer, row.label, HudType.rowLabel, labelColor, left, textTop + 1.dp.toPx(), maxWidth = width * 0.35f)
            text(measurer, row.value, HudType.row, valueColor, right, textTop, Anchor.END, maxWidth = width * 0.2f)
            val step = 18.dp.toPx()
            val start = left + width * 0.38f
            row.stops.take(7).forEachIndexed { i, stop ->
                drawCircle(palette.of(stop).asColor(), 5.dp.toPx(), Offset(start + i * step, top + height / 2))
            }
        }
    }
    drawLine(labelColor.copy(alpha = 0.25f), Offset(left, top + height), Offset(right, top + height), 1f)
}

@Composable
private fun NoCards(palette: HudPalette, modifier: Modifier) {
    val measurer = rememberTextMeasurer()
    val message = stringResource(R.string.cockpit_no_cards)
    Canvas(modifier) {
        text(measurer, message, HudType.body, palette[PaletteRole.DISABLED].asColor(), size.width / 2,
            size.height / 2 - 12.dp.toPx(), Anchor.CENTER, maxWidth = size.width - 48.dp.toPx(), maxLines = 3)
    }
}

/** One dot per card: the one on screen filled, the live one ringed. */
@Composable
private fun PageDots(cards: List<HudCard>, live: String?, current: Int, palette: HudPalette) {
    Canvas(Modifier.fillMaxWidth().height(22.dp)) {
        if (cards.size < 2) return@Canvas
        val step = 18.dp.toPx()
        val start = size.width / 2 - step * (cards.size - 1) / 2
        val primary = palette[PaletteRole.PRIMARY].asColor()
        val dim = palette[PaletteRole.DISABLED].asColor()
        cards.forEachIndexed { i, card ->
            val center = Offset(start + i * step, size.height / 2)
            drawCircle(if (i == current) primary else dim, 4.dp.toPx(), center)
            if (card.id == live) drawCircle(primary, 7.dp.toPx(), center, style = Stroke(1.5.dp.toPx()))
        }
    }
}

/**
 * The conversation, newest at the bottom. The newest line stays until another replaces it, because the commander comes
 * back to it; the older ones above it are dimmer. Their own words are dimmer still than the ship's.
 */
@Composable
private fun Transcript(lines: List<HudLine>, palette: HudPalette, modifier: Modifier) {
    val measurer = rememberTextMeasurer()
    Canvas(modifier.padding(horizontal = SIDE, vertical = 8.dp)) {
        drawLine(palette[PaletteRole.DISABLED].asColor().copy(alpha = 0.5f), Offset(0f, 0f), Offset(size.width, 0f), 1f)
        var bottom = size.height
        for ((age, line) in lines.reversed().withIndex()) {
            val base = palette[if (line.speaker == Speaker.AI) PaletteRole.AI else PaletteRole.USER].asColor()
            val alpha = (if (age == 0) 1f else 0.5f) * (if (line.speaker == Speaker.USER) 0.75f else 1f)
            val layout = measurer.layout(annotated(line, base.copy(alpha = alpha)), HudType.transcript, size.width,
                maxLines = if (age == 0) 4 else 2)
            val top = bottom - layout.size.height
            if (top < 8.dp.toPx()) break
            drawText(layout, topLeft = Offset(0f, top))
            bottom = top - 6.dp.toPx()
        }
    }
}

private fun annotated(line: HudLine, color: Color): AnnotatedString = buildAnnotatedString {
    if (line.name.isNotBlank()) {
        withStyle(SpanStyle(color = color, fontWeight = FontWeight.Bold)) { append(line.name.uppercase()) }
        append("  ")
    }
    withStyle(SpanStyle(color = color)) { append(line.text) }
}
