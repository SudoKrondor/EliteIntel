package elite.intel.hud.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.text.drawText
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import elite.intel.hud.R
import elite.intel.hud.hud.HudPalette
import elite.intel.hud.hud.PaletteRole
import elite.intel.hud.link.LostReason
import elite.intel.hud.ui.fx.LocalHudTime
import elite.intel.hud.ui.fx.Motion
import elite.intel.hud.ui.fx.glowLine
import kotlin.random.Random

/** What moves on a message screen. */
enum class Decor {
    NONE,

    /** The connecting screen: a radar sweep looking for the PC. */
    RADAR,

    /** Standby: the banner breathes, the display at rest. */
    BREATH,

    /** Signal lost: static, and now and then the banner glitches. */
    STATIC,
}

/**
 * A banner, a line or two under it, and a hint at the bottom: every screen that is not the cards. Drawn over the
 * ambient star field.
 */
@Composable
fun MessageScreen(
    banner: String,
    bannerColor: Color,
    lines: List<String>,
    hint: String?,
    palette: HudPalette,
    modifier: Modifier = Modifier,
    decor: Decor = Decor.NONE,
) {
    val measurer = rememberTextMeasurer()
    val time = LocalHudTime.current
    Box(modifier.fillMaxSize()) {
        Ambient(palette, Modifier.fillMaxSize())
        Canvas(Modifier.fillMaxSize()) {
            val t = time.floatValue
            val width = size.width - 48.dp.toPx()
            val middle = size.width / 2
            if (decor == Decor.STATIC) drawStatic(bannerColor, t)
            if (decor == Decor.RADAR) drawRadar(bannerColor, Offset(middle, size.height * 0.64f), t)

            var y = size.height * 0.28f
            val alpha = if (decor == Decor.BREATH) 0.55f + 0.45f * Motion.wave(t, Motion.STANDBY_BREATH_PERIOD) else 1f
            val glitch = if (decor == Decor.STATIC) glitchAt(t) else 0f
            if (glitch != 0f) {
                // The banner tears sideways for a moment and splits into its colours.
                val shift = glitch * 7.dp.toPx()
                text(measurer, banner, HudType.banner, Color(0xFFFF2040).copy(alpha = 0.6f), middle + shift, y,
                    Anchor.CENTER, width)
                text(measurer, banner, HudType.banner, Color(0xFF20E0FF).copy(alpha = 0.6f), middle - shift, y,
                    Anchor.CENTER, width)
            }
            y += text(measurer, banner, HudType.banner, bannerColor.copy(alpha = alpha), middle + glitch * 3.dp.toPx(), y,
                Anchor.CENTER, width)
            y += 10.dp.toPx()
            glowLine(bannerColor.copy(alpha = 0.6f * alpha), Offset(middle - 60.dp.toPx(), y),
                Offset(middle + 60.dp.toPx(), y), 1.dp.toPx())
            y += 22.dp.toPx()
            for ((i, line) in lines.withIndex()) {
                val color = if (i == 0) palette[PaletteRole.PRIMARY].asColor() else palette[PaletteRole.DISABLED].asColor()
                y += text(measurer, line, HudType.body, color, middle, y, Anchor.CENTER, width, maxLines = 6)
                y += 14.dp.toPx()
            }
            if (hint != null) {
                text(measurer, hint, HudType.hint, palette[PaletteRole.DISABLED].asColor(), middle,
                    size.height - 72.dp.toPx(), Anchor.CENTER, width, maxLines = 3)
            }
        }
    }
}

/**
 * How far the banner is torn sideways at [seconds]: zero almost always, a short tear of 140 ms once every
 * [Motion.GLITCH_INTERVAL] seconds.
 */
private fun glitchAt(seconds: Float): Float {
    val into = seconds % Motion.GLITCH_INTERVAL
    if (into > 0.14f) return 0f
    return if (into < 0.07f) 1f else -0.6f
}

/** Fine speckle, re-drawn [Motion.GRAIN_FPS] times a second and never brighter than a tenth: static, not a flash. */
private fun DrawScope.drawStatic(color: Color, seconds: Float) {
    val frame = (seconds * Motion.GRAIN_FPS).toInt()
    val random = Random(frame)
    val dot = 2.dp.toPx()
    repeat(260) {
        drawRect(
            color.copy(alpha = 0.03f + random.nextFloat() * 0.07f),
            Offset(random.nextFloat() * size.width, random.nextFloat() * size.height), Size(dot * 2, dot),
        )
    }
    // A band of interference drifts down the screen.
    val bandY = (seconds * 40.dp.toPx()) % (size.height + 60.dp.toPx()) - 30.dp.toPx()
    drawRect(color.copy(alpha = 0.05f), Offset(0f, bandY), Size(size.width, 14.dp.toPx()))
}

/** A radar sweep with its fading trail, and the rings it sweeps over. */
private fun DrawScope.drawRadar(color: Color, centre: Offset, seconds: Float) {
    val radius = 64.dp.toPx()
    for (ring in 1..3) {
        drawCircle(color.copy(alpha = 0.16f), radius * ring / 3f, centre, style = Stroke(1.dp.toPx()))
    }
    val angle = (seconds % Motion.RADAR_PERIOD) / Motion.RADAR_PERIOD * 360f
    // The trail is a fixed gradient that ends bright at 0 degrees; turning the canvas puts that end on the sweep line.
    rotate(angle, centre) {
        drawCircle(
            Brush.sweepGradient(
                0f to Color.Transparent, 0.8f to Color.Transparent, 1f to color.copy(alpha = 0.35f), center = centre,
            ),
            radius, centre,
        )
    }
    val rad = Math.toRadians(angle.toDouble())
    glowLine(color.copy(alpha = 0.8f), centre,
        Offset(centre.x + radius * kotlin.math.cos(rad).toFloat(), centre.y + radius * kotlin.math.sin(rad).toFloat()),
        1.5.dp.toPx())
}

@Composable
fun ConnectingScreen(pc: String, pairing: Boolean, palette: HudPalette) {
    MessageScreen(
        banner = stringResource(if (pairing) R.string.connecting_pairing else R.string.connecting),
        bannerColor = palette[PaletteRole.PRIMARY].asColor(),
        lines = listOf(pc),
        hint = stringResource(R.string.hint_pair_again),
        palette = palette,
        decor = Decor.RADAR,
    )
}

/** Connected, before the PC has said whether the game is running. */
@Composable
fun LinkEstablishedScreen(pc: String, palette: HudPalette) {
    MessageScreen(stringResource(R.string.link_established), palette[PaletteRole.SUCCESS].asColor(), listOf(pc), null,
        palette)
}

/** Connected, but the game is not running: the ship's display at rest. */
@Composable
fun StandbyScreen(pc: String, palette: HudPalette) {
    MessageScreen(
        banner = stringResource(R.string.standby),
        bannerColor = palette[PaletteRole.PRIMARY].asColor(),
        lines = listOf(stringResource(R.string.standby_waiting), pc),
        hint = stringResource(R.string.hint_pair_again),
        palette = palette,
        decor = Decor.BREATH,
    )
}

@Composable
fun SignalLostScreen(reason: LostReason, pc: String, retrying: Boolean, palette: HudPalette) {
    val (title, body) = lostText(reason)
    val action = when {
        reason == LostReason.LOCAL_NETWORK_PERMISSION -> stringResource(R.string.lost_tap_allow)
        retrying -> stringResource(R.string.lost_retrying)
        else -> stringResource(R.string.lost_tap_scan)
    }
    MessageScreen(
        banner = stringResource(R.string.signal_lost),
        bannerColor = palette[PaletteRole.DANGER].asColor(),
        lines = listOf(title, body, pc),
        hint = "$action\n${stringResource(R.string.hint_pair_again)}",
        palette = palette,
        decor = Decor.STATIC,
    )
}

@Composable
private fun lostText(reason: LostReason): Pair<String, String> {
    val (title, body) = when (reason) {
        LostReason.NO_WIFI -> R.string.lost_no_wifi to R.string.lost_no_wifi_body
        LostReason.LOCAL_NETWORK_PERMISSION -> R.string.lost_permission to R.string.lost_permission_body
        LostReason.DIFFERENT_NETWORK -> R.string.lost_different_network to R.string.lost_different_network_body
        LostReason.NOT_LISTENING -> R.string.lost_not_listening to R.string.lost_not_listening_body
        LostReason.BLOCKED -> R.string.lost_blocked to R.string.lost_blocked_body
        LostReason.PC_CHANGED -> R.string.lost_pc_changed to R.string.lost_pc_changed_body
        LostReason.FORGOTTEN -> R.string.lost_forgotten to R.string.lost_forgotten_body
        LostReason.PAIRING_EXPIRED -> R.string.lost_pairing_expired to R.string.lost_pairing_expired_body
        LostReason.UPDATE_APP -> R.string.lost_update_app to R.string.lost_update_app_body
        LostReason.UPDATE_PC -> R.string.lost_update_pc to R.string.lost_update_pc_body
        LostReason.TURNED_OFF -> R.string.lost_turned_off to R.string.lost_turned_off_body
        LostReason.LINK_LOST -> R.string.lost_link to R.string.lost_link_body
        LostReason.CLIENT_BUG -> R.string.lost_client_bug to R.string.lost_client_bug_body
        LostReason.UNKNOWN -> R.string.lost_unknown to R.string.lost_unknown_body
    }
    return stringResource(title) to stringResource(body)
}

/**
 * A band across the middle of the dimmed cockpit while a link that dropped a moment ago is tried again: the cards
 * under it are the last ones known, so the commander should see they are not live, but need not lose them for a blip.
 */
@Composable
fun ReconnectingBand(palette: HudPalette, modifier: Modifier = Modifier) {
    val measurer = rememberTextMeasurer()
    val time = LocalHudTime.current
    val label = stringResource(R.string.cockpit_reconnecting)
    Canvas(modifier.fillMaxSize()) {
        val warning = palette[PaletteRole.WARNING].asColor()
        val glow = 0.55f + 0.45f * Motion.wave(time.floatValue, Motion.RECONNECTING_PERIOD)
        val height = 64.dp.toPx()
        val top = (size.height - height) / 2f
        drawRect(Color.Black.copy(alpha = 0.85f), Offset(0f, top), Size(size.width, height))
        val line = 1.dp.toPx()
        drawLine(warning.copy(alpha = glow), Offset(0f, top), Offset(size.width, top), line)
        drawLine(warning.copy(alpha = glow), Offset(0f, top + height), Offset(size.width, top + height), line)
        val layout = measurer.layout(label, HudType.title, warning.copy(alpha = glow), size.width - 32.dp.toPx())
        drawText(layout, topLeft = Offset((size.width - layout.size.width) / 2f, top + (height - layout.size.height) / 2f))
    }
}
