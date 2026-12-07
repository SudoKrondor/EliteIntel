package elite.intel.hud.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import elite.intel.hud.R
import elite.intel.hud.hud.HudPalette
import elite.intel.hud.hud.PaletteRole
import elite.intel.hud.link.LostReason

/**
 * A banner, a line or two under it, and a hint at the bottom: every screen that is not the cards.
 */
@Composable
fun MessageScreen(
    banner: String,
    bannerColor: Color,
    lines: List<String>,
    hint: String?,
    palette: HudPalette,
    modifier: Modifier = Modifier,
) {
    val measurer = rememberTextMeasurer()
    Canvas(modifier.fillMaxSize()) {
        val width = size.width - 48.dp.toPx()
        val middle = size.width / 2
        var y = size.height * 0.3f
        y += text(measurer, banner, HudType.banner, bannerColor, middle, y, Anchor.CENTER, width)
        y += 10.dp.toPx()
        drawLine(bannerColor.copy(alpha = 0.6f), Offset(middle - 60.dp.toPx(), y), Offset(middle + 60.dp.toPx(), y),
            1.dp.toPx())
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

@Composable
fun ConnectingScreen(pc: String, pairing: Boolean, palette: HudPalette) {
    MessageScreen(
        banner = stringResource(if (pairing) R.string.connecting_pairing else R.string.connecting),
        bannerColor = palette[PaletteRole.PRIMARY].asColor(),
        lines = listOf(pc),
        hint = stringResource(R.string.hint_pair_again),
        palette = palette,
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
