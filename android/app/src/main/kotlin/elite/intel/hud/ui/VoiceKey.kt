package elite.intel.hud.ui

import android.view.HapticFeedbackConstants
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import elite.intel.hud.R
import elite.intel.hud.hud.HudPalette
import elite.intel.hud.hud.PaletteRole
import elite.intel.hud.protocol.VoiceState
import elite.intel.hud.ui.fx.LocalHudTime
import elite.intel.hud.ui.fx.Motion
import elite.intel.hud.ui.fx.glowPath
import kotlinx.coroutines.delay
import java.util.Locale
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

/** What the voice button does: whichever of the two the PC's voice mode gives it. */
class VoiceActions(val sleep: (asleep: Boolean) -> Unit, val talk: (held: Boolean) -> Unit)

/** The button's height, and the room around it, wherever the cockpit puts it. */
val VOICE_KEY_HEIGHT = 64.dp
val VOICE_KEY_GAP = 8.dp

/** How long a tap waits for the PC to say VEGA went to sleep or woke before the button stops showing it is busy. */
private const val SLEEP_ANSWER_MS = 3_000L

/**
 * VEGA's ears on the phone: Sleep/Wake while the commander talks hands-free (a tap), push-to-talk while they use it
 * (a hold). Which one is the PC's setting, never the phone's: the PC tells the phone ([VoiceState]).
 *
 * It takes every touch that lands on it, so a press here never swipes the cards, double-taps or opens the menu.
 *
 * @param enabled false while the link is being tried again: a press would go nowhere, so the button says so
 */
@Composable
fun VoiceKey(
    voice: VoiceState,
    palette: HudPalette,
    enabled: Boolean,
    actions: VoiceActions,
    modifier: Modifier = Modifier,
) {
    val measurer = rememberTextMeasurer()
    val time = LocalHudTime.current
    val view = LocalView.current
    val locale = LocalConfiguration.current.locales[0]
    val touch = remember { KeyTouch() }
    val words = VoiceWords(
        sleep = stringResource(R.string.voice_sleep),
        wake = stringResource(R.string.voice_wake),
        talk = stringResource(R.string.voice_talk),
        listening = stringResource(R.string.voice_listening),
        sleeping = stringResource(R.string.voice_sleeping),
        pushToTalk = stringResource(R.string.voice_push_to_talk),
    ).uppercase(locale)

    // The state a tap asked for, until the PC says VEGA is in it, or a little while passes.
    var asked by remember { mutableStateOf<Boolean?>(null) }
    LaunchedEffect(voice.asleep, asked) { if (asked == voice.asleep) asked = null }
    LaunchedEffect(asked) {
        if (asked == null) return@LaunchedEffect
        delay(SLEEP_ANSWER_MS)
        asked = null
    }

    val currentVoice by rememberUpdatedState(voice)
    val currentEnabled by rememberUpdatedState(enabled)
    val currentActions by rememberUpdatedState(actions)
    // A button that leaves the screen mid-press lets go, or the PC would hold the microphone until the press lapses.
    DisposableEffect(Unit) {
        onDispose { if (touch.holding) currentActions.talk(false) }
    }

    Canvas(
        modifier.pointerInput(Unit) {
            awaitEachGesture {
                // Consumed, so the card pager, the double-tap and the long press for the menu never see it.
                val down = awaitFirstDown()
                down.consume()
                val press = currentVoice
                val live = currentEnabled
                val talk = live && press.pushToTalk
                if (live) {
                    touch.press(time.floatValue, down.position)
                    view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
                }
                if (talk) {
                    touch.holding = true
                    currentActions.talk(true)
                }
                var last = down.position
                try {
                    // WHY not waitForUpOrCancellation: that gives up when the finger slides off the button, and a
                    // commander holding push-to-talk while looking at the game must not be cut off mid-sentence.
                    while (true) {
                        val event = awaitPointerEvent()
                        event.changes.forEach { it.consume() }
                        val change = event.changes.firstOrNull { it.id == down.id } ?: break
                        last = change.position
                        if (!change.pressed) break
                    }
                } finally {
                    touch.release(time.floatValue)
                    if (talk) {
                        touch.holding = false
                        currentActions.talk(false)
                        view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY_RELEASE)
                    }
                }
                val inside = last.x in 0f..size.width.toFloat() && last.y in 0f..size.height.toFloat()
                if (live && !press.pushToTalk && inside) {
                    asked = !press.asleep
                    currentActions.sleep(!press.asleep)
                }
            }
        }
    ) {
        val face = VoiceKeyFace.of(voice, enabled, touch.holding, busy = asked != null, palette, words)
        val inset = 6.dp.toPx()
        drawVoiceKey(Rect(inset, inset, size.width - inset, size.height - inset), face, touch, time.floatValue, measurer)
    }
}

/** The button's words, in the language the PC speaks. */
data class VoiceWords(
    val sleep: String,
    val wake: String,
    val talk: String,
    val listening: String,
    val sleeping: String,
    val pushToTalk: String,
) {
    fun uppercase(locale: Locale) = VoiceWords(
        sleep.uppercase(locale), wake.uppercase(locale), talk.uppercase(locale), listening.uppercase(locale),
        sleeping.uppercase(locale), pushToTalk.uppercase(locale),
    )
}

enum class VoiceGlyph { MIC_OPEN, MIC_CLOSED, MOON }

/**
 * How the button looks now. Hands-free, the label is what a tap does (SLEEP, WAKE UP) and the status line is how VEGA
 * is; under push-to-talk the label is TALK, and the status says the microphone is open while the button is held.
 *
 * @param lit resting light, 0 to 1
 * @param breath seconds per slow breath; 0 for a steady light
 * @param on spins the rings fast: VEGA is taking in what is said now
 * @param busy the light runs round the rim: a tap is waiting for the PC's answer
 */
data class VoiceKeyFace(
    val label: String,
    val status: String,
    val glyph: VoiceGlyph,
    val color: Color,
    val lit: Float,
    val breath: Float = 0f,
    val on: Boolean = false,
    val busy: Boolean = false,
) {
    companion object {
        fun of(
            voice: VoiceState,
            enabled: Boolean,
            holding: Boolean,
            busy: Boolean,
            palette: HudPalette,
            words: VoiceWords,
        ): VoiceKeyFace {
            val primary = palette[PaletteRole.PRIMARY].asColor()
            val dim = palette[PaletteRole.DISABLED].asColor()
            return when {
                !enabled -> VoiceKeyFace(
                    label = if (voice.pushToTalk) words.talk else if (voice.asleep) words.wake else words.sleep,
                    status = "", glyph = if (voice.pushToTalk) VoiceGlyph.MIC_CLOSED else VoiceGlyph.MOON,
                    color = dim, lit = 0.15f,
                )

                voice.pushToTalk && holding -> VoiceKeyFace(words.talk, words.listening, VoiceGlyph.MIC_OPEN,
                    palette[PaletteRole.USER].asColor(), lit = 1f, on = true)

                voice.pushToTalk -> VoiceKeyFace(words.talk, words.pushToTalk, VoiceGlyph.MIC_CLOSED, primary, lit = 0.45f)

                voice.asleep -> VoiceKeyFace(words.wake, words.sleeping, VoiceGlyph.MOON, mix(dim, primary, 0.35f),
                    lit = 0.35f, breath = Motion.VOICE_ASLEEP_PERIOD, busy = busy)

                else -> VoiceKeyFace(words.sleep, words.listening, VoiceGlyph.MIC_OPEN, primary, lit = 0.6f, on = true,
                    busy = busy)
            }
        }
    }
}

private class Spark(val x: Float, val y: Float, val vx: Float, val vy: Float, val life: Float)
private class Ripple(val at: Offset, val t0: Float, val sparks: List<Spark>)

/**
 * What a finger is doing to the button. Written by the gesture code, read while drawing; the clock redraws every frame,
 * so none of it needs to be Compose state.
 */
private class KeyTouch {
    var down = false
    var downAt = -10f
    var upAt = -10f
    /** Push-to-talk is held down from this phone now. */
    var holding = false
    /** When the button last changed what it shows, for the flare. */
    var flareAt = -10f
    var lastLabel: String? = null
    private val ripples = ArrayDeque<Ripple>()
    private val random = Random(7)

    fun press(t: Float, at: Offset) {
        down = true
        downAt = t
        val sparks = List(18) {
            val a = random.nextFloat() * 2f * PI.toFloat()
            val v = 120f + random.nextFloat() * 380f
            Spark(at.x, at.y, cos(a) * v, sin(a) * v, 0.35f + random.nextFloat() * 0.5f)
        }
        ripples.addLast(Ripple(at, t, sparks))
        while (ripples.size > 4) ripples.removeFirst()
    }

    fun release(t: Float) {
        down = false
        upAt = t
    }

    fun ripples(t: Float): List<Ripple> {
        while (ripples.isNotEmpty() && t - ripples.first().t0 > 1.2f) ripples.removeFirst()
        return ripples
    }
}

/** The button's outline: a panel with two corners cut. */
private fun keyPath(r: Rect, cut: Float): Path = Path().apply {
    val small = cut * 0.35f
    moveTo(r.left + cut, r.top)
    lineTo(r.right - small, r.top)
    lineTo(r.right, r.top + small)
    lineTo(r.right, r.bottom - cut)
    lineTo(r.right - cut, r.bottom)
    lineTo(r.left + small, r.bottom)
    lineTo(r.left, r.bottom - small)
    lineTo(r.left, r.top + cut)
    close()
}

private val labelStyle = TextStyle(fontFamily = Exo2, fontWeight = FontWeight.Bold, fontSize = 19.sp, letterSpacing = 3.sp)
private val statusStyle =
    TextStyle(fontFamily = Exo2, fontWeight = FontWeight.SemiBold, fontSize = 11.sp, letterSpacing = 2.sp)

private fun DrawScope.drawVoiceKey(r: Rect, face: VoiceKeyFace, touch: KeyTouch, t: Float, measurer: TextMeasurer) {
    val d = density
    if (touch.lastLabel != null && touch.lastLabel != face.label) touch.flareAt = t
    touch.lastLabel = face.label

    val color = face.color
    val press = if (touch.down) min(1f, (t - touch.downAt) / 0.06f) else (1f - (t - touch.upAt) / 0.45f).coerceIn(0f, 1f)
    val flare = (1f - (t - touch.flareAt) / 0.8f).coerceIn(0f, 1f)
    val beat = if (face.breath > 0f) 0.45f + 0.55f * Motion.wave(t, face.breath) else 1f
    val light = (face.lit * beat + 0.9f * press + 0.6f * flare).coerceIn(0f, 1.6f)
    val bright = light.coerceAtMost(1f)

    val cut = min(r.width, r.height) * 0.22f
    val centre = r.center
    withTransform({ scale(1f - 0.03f * press, 1f - 0.03f * press, centre) }) {
        val path = keyPath(r, cut)

        // The glass, darker than the stars behind it, lit from below.
        drawPath(path, Color.Black.copy(alpha = 0.82f))
        drawPath(
            path, Brush.verticalGradient(
                0f to Color.Transparent, 0.6f to color.copy(alpha = 0.03f + 0.05f * light),
                1f to color.copy(alpha = 0.06f + 0.12f * light), startY = r.top, endY = r.bottom,
            )
        )
        if (press > 0f) drawPath(path, color.copy(alpha = 0.18f * press))

        clipPath(path) {
            // A faint grid etched in the glass, drifting.
            val step = 14f * d
            var x = r.left - (t * 6f * d) % step
            while (x < r.right) {
                drawLine(color.copy(alpha = 0.05f), Offset(x, r.top), Offset(x + r.height * 0.3f, r.bottom), 1f)
                x += step
            }
            // A sheen sweeps across when pressed.
            val sinceDown = t - touch.downAt
            if (sinceDown in 0f..0.6f) {
                val sx = r.left - r.width * 0.3f + (r.width * 1.6f) * (sinceDown / 0.6f)
                drawRect(
                    Brush.linearGradient(
                        listOf(Color.Transparent, Color.White.copy(alpha = 0.22f), Color.Transparent),
                        start = Offset(sx - 60f * d, r.top), end = Offset(sx + 60f * d, r.bottom),
                    ),
                    topLeft = r.topLeft, size = r.size,
                )
            }
            // Shock rings and sparks from where the finger landed.
            for (ripple in touch.ripples(t)) {
                val age = t - ripple.t0
                val radius = age * r.width * 0.9f
                val alpha = (1f - age / 0.9f).coerceIn(0f, 1f)
                drawCircle(color.copy(alpha = 0.7f * alpha), radius, ripple.at, style = Stroke(3f * d * alpha + 1f))
                drawCircle(Color.White.copy(alpha = 0.35f * alpha), radius * 0.72f, ripple.at, style = Stroke(1.5f * d))
                for (s in ripple.sparks) {
                    val f = age / s.life
                    if (f >= 1f) continue
                    val px = s.x + s.vx * age * d * 0.5f
                    val py = s.y + s.vy * age * d * 0.5f
                    drawLine(
                        Color.White.copy(alpha = 1f - f), Offset(px, py),
                        Offset(px - s.vx * 0.02f * d, py - s.vy * 0.02f * d), 2f * d, StrokeCap.Round,
                    )
                }
            }
        }

        // The rim: a bright line, and a fainter one inside it.
        glowPath(color.copy(alpha = (0.45f + 0.5f * light).coerceAtMost(1f)), path, 1.6f * d)
        val inset = 4f * d
        drawPath(
            keyPath(Rect(r.left + inset, r.top + inset, r.right - inset, r.bottom - inset), cut * 0.8f),
            color.copy(alpha = 0.16f + 0.1f * light), style = Stroke(1f * d),
        )
        if (face.busy) {
            // Waiting for the PC: light runs round the rim.
            drawPath(
                path, Color.White.copy(alpha = 0.85f),
                style = Stroke(2.5f * d, pathEffect = PathEffect.dashPathEffect(floatArrayOf(18f * d, 26f * d), -t * 90f * d)),
            )
        }

        // Ruler ticks along the foot, with a light running along them.
        val ticks = 32
        val runner = (t / Motion.VOICE_TICKS_PERIOD) % 1f
        for (i in 0..ticks) {
            val f = i / ticks.toFloat()
            val x = r.left + cut + (r.width - 2 * cut) * f
            val near = (1f - abs(f - runner) * 6f).coerceIn(0f, 1f)
            val tall = if (i % 8 == 0) 6f else 3f
            drawLine(color.copy(alpha = 0.18f + 0.6f * near), Offset(x, r.bottom - 5f * d),
                Offset(x, r.bottom - (5f + tall) * d), 1f * d)
        }
        // Brackets off the two cut corners.
        val b = cut * 0.55f
        val bracket = color.copy(alpha = 0.8f)
        drawLine(bracket, Offset(r.left - 4 * d, r.top + cut + b), Offset(r.left - 4 * d, r.top + cut), 2f * d)
        drawLine(bracket, Offset(r.left + cut, r.top - 4 * d), Offset(r.left + cut + b, r.top - 4 * d), 2f * d)
        drawLine(bracket, Offset(r.right + 4 * d, r.bottom - cut - b), Offset(r.right + 4 * d, r.bottom - cut), 2f * d)
        drawLine(bracket, Offset(r.right - cut, r.bottom + 4 * d), Offset(r.right - cut - b, r.bottom + 4 * d), 2f * d)

        // The icon at the left in its spinning rings, the words beside it.
        val iconSide = r.height * 0.46f
        val ic = Offset(r.left + cut * 0.5f + r.height * 0.5f, centre.y - 1f * d)
        drawCircle(
            Brush.radialGradient(listOf(color.copy(alpha = 0.10f + 0.22f * bright), Color.Transparent), ic, iconSide),
            iconSide, ic,
        )
        val ringR = iconSide * 0.78f
        val spin = t * (if (face.on) 70f else 18f)
        for (k in 0 until 3) {
            drawArc(
                color.copy(alpha = 0.25f + 0.35f * bright), spin + k * 120f, 70f, false,
                topLeft = Offset(ic.x - ringR, ic.y - ringR), size = Size(ringR * 2, ringR * 2), style = Stroke(1.5f * d),
            )
        }
        val outer = ringR + 4f * d
        drawArc(
            color.copy(alpha = 0.18f), -spin * 0.6f, 300f, false,
            topLeft = Offset(ic.x - outer, ic.y - outer), size = Size(outer * 2, outer * 2),
            style = Stroke(1f * d, pathEffect = PathEffect.dashPathEffect(floatArrayOf(2f * d, 5f * d))),
        )
        glyph(face.glyph, ic, iconSide * 0.72f, mix(color, Color.White, 0.25f * bright))

        val x = ic.x + outer + 16f * d
        val room = r.right - cut * 0.5f - x
        val textColor = mix(color, Color.White, 0.55f * bright + 0.1f)
        if (face.status.isEmpty()) {
            text(measurer, face.label, labelStyle, textColor, x, centre.y - 13f * d, maxWidth = room)
        } else {
            val top = centre.y - 22f * d
            text(measurer, face.label, labelStyle, textColor, x, top, maxWidth = room)
            drawLine(color.copy(alpha = 0.5f), Offset(x, top + 26f * d), Offset(x + room * 0.8f, top + 26f * d), 1f * d)
            text(measurer, face.status, statusStyle, mix(color, Color.White, 0.2f), x, top + 29f * d, maxWidth = room)
        }
    }
}

/** Line-art icons, drawn rather than loaded so they glow like the rest. [c] is the middle, [s] the square's side. */
private fun DrawScope.glyph(g: VoiceGlyph, c: Offset, s: Float, color: Color) {
    val path = Path()
    val w = s * 0.08f
    fun p(x: Float, y: Float) = Offset(c.x + x * s, c.y + y * s)
    fun moveTo(x: Float, y: Float) = path.moveTo(c.x + x * s, c.y + y * s)
    fun lineTo(x: Float, y: Float) = path.lineTo(c.x + x * s, c.y + y * s)
    fun quadTo(x1: Float, y1: Float, x: Float, y: Float) =
        path.quadraticTo(c.x + x1 * s, c.y + y1 * s, c.x + x * s, c.y + y * s)

    when (g) {
        VoiceGlyph.MIC_OPEN, VoiceGlyph.MIC_CLOSED -> {
            path.addRoundRect(
                androidx.compose.ui.geometry.RoundRect(
                    Rect(p(-0.13f, -0.44f), Size(0.26f * s, 0.52f * s)),
                    androidx.compose.ui.geometry.CornerRadius(0.13f * s),
                )
            )
            moveTo(-0.26f, -0.04f); quadTo(-0.26f, 0.26f, 0f, 0.26f); quadTo(0.26f, 0.26f, 0.26f, -0.04f)
            moveTo(0f, 0.26f); lineTo(0f, 0.40f); moveTo(-0.14f, 0.42f); lineTo(0.14f, 0.42f)
            if (g == VoiceGlyph.MIC_CLOSED) {
                moveTo(-0.38f, -0.40f); lineTo(0.38f, 0.40f)
            } else {
                for (i in 0..3) {
                    val y = -0.32f + i * 0.09f
                    drawLine(color.copy(alpha = 0.6f), p(-0.06f, y), p(0.06f, y), w * 0.6f)
                }
            }
        }

        VoiceGlyph.MOON -> {
            // A crescent: one disc with another bitten out of it, and two small z's beside it.
            val disc = Path().apply { addOval(Rect(p(-0.06f, 0.04f), 0.36f * s)) }
            val bite = Path().apply { addOval(Rect(p(0.12f, -0.10f), 0.30f * s)) }
            path.op(disc, bite, PathOperation.Difference)
            moveTo(0.20f, -0.44f); lineTo(0.36f, -0.44f); lineTo(0.20f, -0.28f); lineTo(0.36f, -0.28f)
            moveTo(0.38f, -0.20f); lineTo(0.48f, -0.20f); lineTo(0.38f, -0.10f); lineTo(0.48f, -0.10f)
        }
    }
    glowPath(color, path, w)
}

private fun mix(a: Color, b: Color, f: Float) = Color(
    a.red + (b.red - a.red) * f, a.green + (b.green - a.green) * f, a.blue + (b.blue - a.blue) * f,
    a.alpha + (b.alpha - a.alpha) * f,
)
