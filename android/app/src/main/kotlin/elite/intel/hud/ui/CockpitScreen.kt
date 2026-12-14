package elite.intel.hud.ui

import android.content.res.Configuration
import android.os.SystemClock
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import elite.intel.hud.R
import elite.intel.hud.hud.HudPalette
import elite.intel.hud.hud.HudSnapshot
import elite.intel.hud.hud.PaletteRole
import elite.intel.hud.protocol.HudCard
import elite.intel.hud.protocol.HudLine
import elite.intel.hud.protocol.HudRow
import elite.intel.hud.protocol.RowState
import elite.intel.hud.protocol.Speaker
import elite.intel.hud.ui.fx.LiveCardPolicy
import elite.intel.hud.ui.fx.LocalHudTime
import elite.intel.hud.ui.fx.Motion
import elite.intel.hud.ui.fx.Typing
import elite.intel.hud.ui.fx.chromaSplit
import elite.intel.hud.ui.fx.glowCircle
import elite.intel.hud.ui.fx.glowLine
import elite.intel.hud.ui.fx.glowRect
import elite.intel.hud.ui.fx.glowing
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.math.roundToInt

private val HEADER_HEIGHT = 74.dp
private val ROW_HEIGHT = 46.dp
private val SIDE = 18.dp

/** A value wraps rather than lose its end: up to this many lines, its row growing to hold them. */
private const val VALUE_MAX_LINES = 3

/** Where a row's text starts: one line of [HudType.row], centred in a one-line row. */
private val ROW_TEXT_TOP = (ROW_HEIGHT - 24.dp) / 2

/** Older lines of the conversation keep this many lines each; the newest takes what it needs. */
private const val OLDER_LINE_MAX_LINES = 2

/** The frame and the separators: dimmer than the data, so the static lines are not what burns into an OLED. */
private const val CHROME_ALPHA = 0.32f

/**
 * The cards in a pager, one per page, with the transcript below them (beside them in landscape), over the ambient
 * star field. The voice button ([VoiceKey]) sits between the cards and the transcript, or above the transcript in
 * landscape, once the PC has said which one to show.
 *
 * @param goLive raised by each double-tap: go to the live card at once
 * @param reconnecting the link is being tried again, so the voice button would reach nobody
 */
@Composable
fun CockpitScreen(
    hud: HudSnapshot,
    goLive: Int,
    voice: VoiceActions,
    reconnecting: Boolean,
    modifier: Modifier = Modifier,
) {
    val landscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
    // WHY here and not in the pager: the two layouts are different branches, and state remembered inside one is lost
    // when the phone turns - the commander reading the third card would be thrown back to the first.
    val pager = rememberPagerState(pageCount = { hud.cards.size })
    Box(modifier.fillMaxSize()) {
        Ambient(hud.palette, Modifier.fillMaxSize())
        if (landscape) {
            Row(Modifier.fillMaxSize()) {
                CardPager(hud, goLive, pager, Modifier.weight(0.62f).fillMaxHeight())
                Column(Modifier.weight(0.38f).fillMaxHeight()) {
                    hud.voice?.let { state ->
                        VoiceKey(state, hud.palette, !reconnecting, voice,
                            Modifier.fillMaxWidth().padding(start = 4.dp, end = SIDE, top = VOICE_KEY_GAP)
                                .height(VOICE_KEY_HEIGHT))
                    }
                    Transcript(hud.lines, hud.palette, Modifier.weight(1f).fillMaxWidth())
                }
            }
        } else {
            Column(Modifier.fillMaxSize()) {
                CardPager(hud, goLive, pager, Modifier.weight(1f).fillMaxWidth())
                hud.voice?.let { state ->
                    VoiceKey(state, hud.palette, !reconnecting, voice,
                        Modifier.fillMaxWidth().padding(horizontal = SIDE, vertical = VOICE_KEY_GAP / 2)
                            .height(VOICE_KEY_HEIGHT))
                }
                Transcript(hud.lines, hud.palette, Modifier.fillMaxWidth().height(176.dp))
            }
        }
    }
}

@Composable
private fun CardPager(hud: HudSnapshot, goLive: Int, pager: PagerState, modifier: Modifier) {
    val cards = hud.cards
    val liveIndex = cards.indexOfFirst { it.id == hud.live }
    val currentLive by rememberUpdatedState(liveIndex)
    var lastTouch by remember { mutableLongStateOf(SystemClock.uptimeMillis()) }
    // Raised when the pager moves to the live card by itself, so that card draws in as it arrives.
    var arrival by remember { mutableIntStateOf(0) }

    LaunchedEffect(goLive) {
        if (goLive > 0 && currentLive >= 0) pager.animateScrollToPage(currentLive)
    }
    // Back to the live card by itself, once the commander has left the screen alone for a while.
    LaunchedEffect(pager) {
        while (true) {
            delay(1_000)
            if (LiveCardPolicy.shouldReturn(SystemClock.uptimeMillis(), lastTouch, pager.currentPage, currentLive)) {
                pager.animateScrollToPage(currentLive)
            }
        }
    }
    // A new live card: follow it if the commander is not handling the screen; otherwise only the edge pulses.
    var knownLive by remember { mutableStateOf(hud.live) }
    LaunchedEffect(hud.live) {
        if (hud.live == knownLive) return@LaunchedEffect
        knownLive = hud.live
        if (currentLive >= 0 && pager.currentPage != currentLive &&
            LiveCardPolicy.followsNewLive(SystemClock.uptimeMillis(), lastTouch)
        ) {
            pager.scrollToPage(currentLive)
            arrival++
        }
    }

    Column(
        modifier.pointerInput(Unit) {
            // Watches every touch without taking any, so swipes, scrolls and taps all count as handling the screen.
            awaitPointerEventScope {
                while (true) {
                    awaitPointerEvent(PointerEventPass.Initial)
                    lastTouch = SystemClock.uptimeMillis()
                }
            }
        }
    ) {
        Box(Modifier.weight(1f).fillMaxWidth()) {
            if (cards.isEmpty()) {
                NoCards(hud.palette, Modifier.fillMaxSize())
            } else {
                HorizontalPager(
                    state = pager,
                    modifier = Modifier.fillMaxSize(),
                    // Keyed by id, so the card on screen stays on screen when others come and go.
                    key = { cards[it].id },
                ) { page ->
                    val card = cards[page]
                    Box(Modifier.fillMaxSize().holographicSwipe(pager, page)) {
                        CardView(card, live = card.id == hud.live, palette = hud.palette, arrival = arrival)
                    }
                }
                val towardLive = when {
                    liveIndex < 0 || liveIndex == pager.currentPage -> 0
                    liveIndex < pager.currentPage -> -1
                    else -> 1
                }
                EdgePulse(towardLive, hud.palette[PaletteRole.PRIMARY].asColor(), Modifier.fillMaxSize())
            }
        }
        PageDots(cards, hud.live, pager.currentPage, hud.palette)
    }
}

/**
 * A swipe is not a slide: the card stays nearly in place, turns a little, splits into its colours and fades, while the
 * next one comes through it.
 */
private fun Modifier.holographicSwipe(pager: PagerState, page: Int): Modifier = graphicsLayer {
    val offset = ((pager.currentPage - page) + pager.currentPageOffsetFraction).coerceIn(-1f, 1f)
    val away = abs(offset)
    translationX = offset * size.width * 0.72f
    alpha = (1f - away * 1.25f).coerceIn(0f, 1f)
    rotationY = offset * -16f
    cameraDistance = 14f * density
    renderEffect = chromaSplit(away * 26.dp.toPx())
}

@Composable
private fun CardView(card: HudCard, live: Boolean, palette: HudPalette, arrival: Int) {
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    val time = LocalHudTime.current
    val scroll = rememberScrollState()
    val liveLabel = stringResource(R.string.cockpit_live)
    val primary = palette[PaletteRole.PRIMARY].asColor()

    // A scan line draws the card in, top to bottom: when it first appears, and when the pager brings it back.
    val reveal = remember(card.id) { Animatable(0f) }
    LaunchedEffect(card.id, arrival) {
        reveal.snapTo(0f)
        reveal.animateTo(1f, tween(560, easing = LinearOutSlowInEasing))
    }
    BoxWithConstraints(
        Modifier
            .fillMaxSize()
            .drawWithContent {
                val edge = size.height * reveal.value
                clipRect(bottom = edge) { this@drawWithContent.drawContent() }
                if (reveal.value < 1f) {
                    val fade = 1f - reveal.value
                    drawRect(
                        Brush.verticalGradient(listOf(Color.Transparent, primary.copy(alpha = 0.22f * fade)),
                            startY = edge - 36.dp.toPx(), endY = edge),
                        topLeft = Offset(0f, edge - 36.dp.toPx()), size = Size(size.width, 36.dp.toPx()),
                    )
                    glowLine(primary.copy(alpha = fade), Offset(0f, edge), Offset(size.width, edge), 2.dp.toPx())
                }
            }
            .verticalScroll(scroll)
    ) {
        val width = constraints.maxWidth.toFloat()
        val heights = remember(card.rows, width, density) {
            card.rows.map { with(density) { rowHeight(measurer, it, width) } }
        }
        // The commander turned the overlay's page by voice: bring the same rows into view.
        LaunchedEffect(card.page?.first) {
            val first = card.page?.first ?: return@LaunchedEffect
            // The first page keeps the card's title in view; later pages bring their first row to the top.
            val target = if (first == 0) 0f else with(density) { HEADER_HEIGHT.toPx() } + heights.take(first).sum()
            scroll.animateScrollTo(target.roundToInt())
        }
        Column(Modifier.fillMaxWidth()) {
            Canvas(Modifier.fillMaxWidth().height(HEADER_HEIGHT)) {
                drawHeader(measurer, card, live, liveLabel, palette, time.floatValue)
            }
            card.rows.forEachIndexed { index, row ->
                // Keyed by place and label, so a row's animation stays with that row when the list changes.
                key(index, row.label) {
                    val height = with(density) { heights.getOrElse(index) { ROW_HEIGHT.toPx() }.toDp() }
                    RowView(row, palette, height, appearDelayMs = 120 + index * 60, arrival = arrival)
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

private fun DrawScope.drawHeader(
    measurer: TextMeasurer,
    card: HudCard,
    live: Boolean,
    liveLabel: String,
    palette: HudPalette,
    seconds: Float,
) {
    val side = SIDE.toPx()
    val right = size.width - side
    val primary = palette[PaletteRole.PRIMARY].asColor()
    val dim = palette[PaletteRole.DISABLED].asColor()

    text(measurer, card.title, HudType.title, primary, side, 14.dp.toPx(), maxWidth = right - side - 96.dp.toPx())
    text(measurer, card.subtitle, HudType.subtitle, dim, side, 46.dp.toPx(), maxWidth = right - side)
    if (live) {
        // The beacon: a dot that breathes and a label that follows it.
        val beat = Motion.wave(seconds, Motion.LIVE_BEACON_PERIOD)
        val labelWidth = measurer.layout(liveLabel, HudType.subtitle, primary, size.width).size.width
        val dot = Offset(right - labelWidth - 12.dp.toPx(), 26.dp.toPx())
        drawCircle(primary.copy(alpha = 0.25f * beat), 4.dp.toPx() + 6.dp.toPx() * beat, dot)
        glowCircle(primary, 4.dp.toPx(), dot)
        text(measurer, liveLabel, HudType.subtitle, primary.copy(alpha = 0.55f + 0.45f * beat), right,
            18.dp.toPx(), Anchor.END)
    }
    val y = HEADER_HEIGHT.toPx() - 4.dp.toPx()
    drawLine(primary.copy(alpha = CHROME_ALPHA), Offset(side, y), Offset(right, y), 1.dp.toPx())
    // Corner ticks at the ends of the rule: the frame of a ship's display.
    val tick = 6.dp.toPx()
    drawLine(primary.copy(alpha = CHROME_ALPHA), Offset(side, y), Offset(side, y - tick), 1.dp.toPx())
    drawLine(primary.copy(alpha = CHROME_ALPHA), Offset(right, y), Offset(right, y - tick), 1.dp.toPx())
}

/**
 * A value row's value, laid out in the width its label leaves: right-aligned, wrapping onto up to
 * [VALUE_MAX_LINES] lines, so a long one ("Frame Shift Drive (SCO): Increased range G5 + Mass Manager") is read whole.
 */
private fun Density.valueLayout(measurer: TextMeasurer, row: HudRow.Value, rowWidth: Float, color: Color): TextLayoutResult {
    val width = rowWidth - 2 * SIDE.toPx()
    // The value takes whatever the label leaves: a short label ("10.") leaves it nearly the whole row.
    val labelWidth = if (row.label.isEmpty()) 0f
    else measurer.layout(row.label, HudType.rowLabel, color, width * 0.45f).size.width.toFloat()
    val valueWidth = width - labelWidth - if (labelWidth > 0f) 16.dp.toPx() else 0f
    return measurer.layout(row.value, HudType.row.copy(textAlign = TextAlign.End), color, valueWidth, VALUE_MAX_LINES)
}

/** How tall a row is, in pixels: one line's row, and a line more for each line a value wraps onto. */
private fun Density.rowHeight(measurer: TextMeasurer, row: HudRow, rowWidth: Float): Float {
    val oneLine = ROW_HEIGHT.toPx()
    if (row !is HudRow.Value || row.value.isEmpty()) return oneLine
    val layout = valueLayout(measurer, row, rowWidth, Color.White)
    return oneLine + (layout.size.height - layout.getLineBottom(0))
}

/**
 * One row, with its own animation: values roll to their new text, bars fill with a spark at the leading edge, a
 * track's stops light one after another, a row that turns WARN pulses once and a CRITICAL one keeps a slow pulse.
 */
@Composable
private fun RowView(row: HudRow, palette: HudPalette, height: Dp, appearDelayMs: Int, arrival: Int) {
    val measurer = rememberTextMeasurer()
    val time = LocalHudTime.current

    val warnPulse = remember { Animatable(0f) }
    var lastState by remember { mutableStateOf<RowState?>(null) }
    LaunchedEffect(row.state) {
        val before = lastState
        lastState = row.state
        if (row.state == RowState.WARN && before != null && before != RowState.WARN) {
            warnPulse.snapTo(1f)
            warnPulse.animateTo(0f, tween((Motion.WARN_PULSE_SECONDS * 1000).toInt()))
        }
    }

    // Value rows: the old text rolls up and out as the new one rolls in.
    val value = (row as? HudRow.Value)?.value
    var shownValue by remember { mutableStateOf(value) }
    var oldValue by remember { mutableStateOf<String?>(null) }
    val roll = remember { Animatable(1f) }
    LaunchedEffect(value) {
        if (value == shownValue) return@LaunchedEffect
        oldValue = shownValue
        shownValue = value
        roll.snapTo(0f)
        roll.animateTo(1f, tween(340, easing = FastOutSlowInEasing))
    }

    // Progress rows: the bar fills from empty as the card arrives, then follows the value; the count rolls with it.
    val progress = row as? HudRow.Progress
    val fill = remember { Animatable(0f) }
    val count = remember { Animatable(0f) }
    LaunchedEffect(progress?.fraction, arrival) {
        val target = progress ?: return@LaunchedEffect
        if (fill.value == 0f) delay(appearDelayMs.toLong())
        fill.animateTo(target.fraction, tween(750, easing = FastOutSlowInEasing))
    }
    LaunchedEffect(progress?.current) {
        val target = progress ?: return@LaunchedEffect
        if (count.value == 0f) delay(appearDelayMs.toLong())
        count.animateTo(target.current.toFloat(), tween(750, easing = FastOutSlowInEasing))
    }

    // Track rows: the stops light one after another.
    val track = row as? HudRow.Track
    val lit = remember { Animatable(0f) }
    LaunchedEffect(track?.stops, arrival) {
        val stops = track?.stops ?: return@LaunchedEffect
        lit.snapTo(0f)
        delay(appearDelayMs.toLong())
        lit.animateTo(stops.size.toFloat(), tween(110 * stops.size, easing = LinearEasing))
    }

    Canvas(Modifier.fillMaxWidth().height(height)) {
        val left = SIDE.toPx()
        val right = size.width - left
        val width = right - left
        val labelColor = palette[PaletteRole.DISABLED].asColor()
        var valueColor = palette.of(row.state).asColor()
        // The label sits by the first line; a value that wraps carries on below it.
        val textTop = ROW_TEXT_TOP.toPx()

        // A row in trouble: one pulse for WARN, a slow steady one for CRITICAL.
        val glow = when (row.state) {
            RowState.CRITICAL -> 0.35f + 0.65f * Motion.wave(time.floatValue, Motion.CRITICAL_PERIOD)
            else -> warnPulse.value
        }
        if (glow > 0f) {
            drawRect(
                Brush.horizontalGradient(listOf(valueColor.copy(alpha = 0.20f * glow), Color.Transparent),
                    startX = 0f, endX = size.width * 0.8f),
            )
            if (row.state == RowState.CRITICAL) valueColor = valueColor.copy(alpha = 0.7f + 0.3f * glow)
        }

        when (row) {
            is HudRow.Value -> {
                text(measurer, row.label, HudType.rowLabel, labelColor, left, textTop + 2.dp.toPx(), maxWidth = width * 0.45f)
                val travel = ROW_HEIGHT.toPx() * 0.45f
                val r = roll.value
                val old = oldValue
                if (r < 1f && old != null) {
                    val gone = valueLayout(measurer, row.copy(value = old), size.width,
                        valueColor.copy(alpha = valueColor.alpha * (1f - r)))
                    drawText(gone, topLeft = Offset(right - gone.size.width, textTop - travel * r))
                }
                clipRect(top = 0f, bottom = size.height) {
                    val shown = valueLayout(measurer, row, size.width, valueColor.copy(alpha = valueColor.alpha * r))
                    drawText(shown, topLeft = Offset(right - shown.size.width, textTop + travel * (1f - r)))
                }
            }

            is HudRow.Progress -> {
                text(measurer, row.label, HudType.rowLabel, labelColor, left, textTop + 2.dp.toPx(), maxWidth = width * 0.4f)
                val readout = "${count.value.roundToInt()} / ${row.max}"
                text(measurer, readout, HudType.row, valueColor, right, textTop, Anchor.END, maxWidth = width * 0.25f)
                val barLeft = left + width * 0.42f
                val barRight = right - width * 0.27f
                val barTop = size.height / 2 - 4.dp.toPx()
                val bar = Size(barRight - barLeft, 8.dp.toPx())
                drawRoundRect(labelColor.copy(alpha = 0.6f), Offset(barLeft, barTop), bar,
                    androidx.compose.ui.geometry.CornerRadius(2.dp.toPx()), style = Stroke(1.dp.toPx()))
                val filled = bar.width * fill.value.coerceIn(0f, 1f)
                if (filled > 0f) glowRect(valueColor, Offset(barLeft, barTop), Size(filled, bar.height), 2.dp.toPx())
                // The spark rides the leading edge while the bar is still moving.
                val moving = abs(fill.value - row.fraction)
                if (moving > 0.002f) {
                    val spark = Offset(barLeft + filled, barTop + bar.height / 2)
                    val strength = (moving * 8f).coerceIn(0.3f, 1f)
                    drawCircle(Color.White.copy(alpha = 0.35f * strength), 9.dp.toPx() * strength, spark)
                    glowCircle(Color.White.copy(alpha = strength), 3.dp.toPx(), spark)
                }
            }

            is HudRow.Track -> {
                text(measurer, row.label, HudType.rowLabel, labelColor, left, textTop + 2.dp.toPx(), maxWidth = width * 0.35f)
                text(measurer, row.value, HudType.row, valueColor, right, textTop, Anchor.END, maxWidth = width * 0.2f)
                val step = 18.dp.toPx()
                val start = left + width * 0.38f
                row.stops.take(7).forEachIndexed { i, stop ->
                    val centre = Offset(start + i * step, size.height / 2)
                    val on = (lit.value - i).coerceIn(0f, 1f)
                    val color = palette.of(stop).asColor()
                    drawCircle(color.copy(alpha = 0.35f), 5.dp.toPx(), centre, style = Stroke(1.dp.toPx()))
                    if (on > 0f) glowCircle(color.copy(alpha = on), 5.dp.toPx(), centre)
                }
            }
        }
        drawLine(labelColor.copy(alpha = CHROME_ALPHA * 0.6f), Offset(left, size.height), Offset(right, size.height), 1f)
    }
}

/** On any card but the live one, the screen edge facing it pulses with a slow chevron: the way back is shown. */
@Composable
private fun EdgePulse(direction: Int, color: Color, modifier: Modifier) {
    if (direction == 0) return
    val time = LocalHudTime.current
    Canvas(modifier) {
        val beat = Motion.wave(time.floatValue, Motion.EDGE_PULSE_PERIOD)
        val band = 16.dp.toPx()
        val atLeft = direction < 0
        val edgeX = if (atLeft) 0f else size.width
        val innerX = if (atLeft) band else size.width - band
        drawRect(
            Brush.horizontalGradient(listOf(color.copy(alpha = 0.10f + 0.30f * beat), Color.Transparent),
                startX = edgeX, endX = innerX),
            topLeft = Offset(minOf(edgeX, innerX), 0f), size = Size(band, size.height),
        )
        val middle = size.height / 2
        val arm = 9.dp.toPx()
        val push = 3.dp.toPx() * beat * (if (atLeft) -1 else 1)
        val tipX = (if (atLeft) 7.dp.toPx() else size.width - 7.dp.toPx()) + push
        val backX = tipX + (if (atLeft) arm else -arm)
        val chevron = color.copy(alpha = 0.35f + 0.55f * beat)
        glowLine(chevron, Offset(backX, middle - arm), Offset(tipX, middle), 2.dp.toPx())
        glowLine(chevron, Offset(tipX, middle), Offset(backX, middle + arm), 2.dp.toPx())
    }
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

/** One dot per card: the one on screen filled, the live one ringed and glowing. */
@Composable
private fun PageDots(cards: List<HudCard>, live: String?, current: Int, palette: HudPalette) {
    val time = LocalHudTime.current
    Canvas(Modifier.fillMaxWidth().height(24.dp)) {
        if (cards.size < 2) return@Canvas
        val step = 18.dp.toPx()
        val start = size.width / 2 - step * (cards.size - 1) / 2
        val primary = palette[PaletteRole.PRIMARY].asColor()
        val dim = palette[PaletteRole.DISABLED].asColor()
        val beat = Motion.wave(time.floatValue, Motion.LIVE_BEACON_PERIOD)
        cards.forEachIndexed { i, card ->
            val centre = Offset(start + i * step, size.height / 2)
            if (i == current) glowCircle(primary, 4.dp.toPx(), centre) else drawCircle(dim, 3.5.dp.toPx(), centre)
            if (card.id == live) {
                drawCircle(primary.copy(alpha = 0.5f + 0.5f * beat), 7.5.dp.toPx(), centre, style = Stroke(1.5.dp.toPx()))
            }
        }
    }
}

/**
 * The conversation, newest at the bottom. The newest line stays until another replaces it, because the commander comes
 * back to it, and it is shown whole: it takes the room it needs, up to all of it, and the older lines above it - dimmer,
 * and their own words dimmer still than the ship's - fill what is left. A new line from VEGA types in.
 */
@Composable
private fun Transcript(lines: List<HudLine>, palette: HudPalette, modifier: Modifier) {
    val measurer = rememberTextMeasurer()
    val newest = lines.lastOrNull()
    // What was already there when the screen opened is not typed again.
    val seenAtOpen = remember { newest?.id }
    val typeIt = newest != null && newest.speaker == Speaker.AI && newest.id != seenAtOpen
    val length = newest?.text?.length ?: 0
    val typed = remember(newest?.id, newest?.text) { Animatable(if (typeIt) 0f else length.toFloat()) }
    LaunchedEffect(newest?.id, newest?.text) {
        if (typeIt) typed.animateTo(length.toFloat(), tween(Typing.durationMs(length), easing = LinearEasing))
    }

    Canvas(modifier.padding(horizontal = SIDE, vertical = 8.dp)) {
        drawLine(palette[PaletteRole.DISABLED].asColor().copy(alpha = CHROME_ALPHA), Offset(0f, 0f),
            Offset(size.width, 0f), 1f)
        val ceiling = 8.dp.toPx()
        var bottom = size.height
        for ((age, line) in lines.reversed().withIndex()) {
            val base = palette[if (line.speaker == Speaker.AI) PaletteRole.AI else PaletteRole.USER].asColor()
            val alpha = (if (age == 0) 1f else 0.5f) * (if (line.speaker == Speaker.USER) 0.75f else 1f)
            val color = base.copy(alpha = alpha)
            val style = HudType.transcript.glowing(color)
            // The newest is cut only when even the whole panel cannot hold it.
            val maxLines = if (age == 0) linesThatFit(measurer, annotated(line, color, line.text.length), style,
                size.width, bottom - ceiling) else OLDER_LINE_MAX_LINES
            // The whole line sets the height, so the text does not jump as it types.
            val full = measurer.layout(annotated(line, color, line.text.length), style, size.width, maxLines)
            val top = bottom - full.size.height
            if (top < ceiling) break
            val shown = if (age == 0) typed.value.toInt().coerceIn(0, line.text.length) else line.text.length
            val layout = if (shown == line.text.length) full
            else measurer.layout(annotated(line, color, shown), style, size.width, maxLines)
            drawText(layout, topLeft = Offset(0f, top))
            bottom = top - 6.dp.toPx()
        }
    }
}

/** How many lines of [text] fit in [height]: all of them when it fits, at least one. */
private fun linesThatFit(measurer: TextMeasurer, text: AnnotatedString, style: TextStyle, width: Float, height: Float): Int {
    val whole = measurer.layout(text, style, width, Int.MAX_VALUE)
    var lines = whole.lineCount
    while (lines > 1 && whole.getLineBottom(lines - 1) > height) lines--
    return lines
}

private fun annotated(line: HudLine, color: Color, shown: Int): AnnotatedString = buildAnnotatedString {
    if (line.name.isNotBlank()) {
        withStyle(SpanStyle(color = color, fontWeight = FontWeight.Bold)) { append(line.name.uppercase()) }
        append("  ")
    }
    withStyle(SpanStyle(color = color)) { append(line.text.take(shown)) }
    if (shown < line.text.length) withStyle(SpanStyle(color = color)) { append('▌') }
}
