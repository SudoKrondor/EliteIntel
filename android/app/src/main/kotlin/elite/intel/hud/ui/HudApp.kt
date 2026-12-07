package elite.intel.hud.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import elite.intel.hud.hud.HudPalette
import elite.intel.hud.link.LinkState
import elite.intel.hud.link.LocalNetworkPermission
import elite.intel.hud.link.LostReason

/**
 * Picks the screen. Everywhere but the camera, a long press anywhere starts pairing again: it needs no aim, and it is
 * the way out when a PC was reinstalled or replaced.
 */
@Composable
fun HudApp(viewModel: HudViewModel) {
    val ui by viewModel.ui.collectAsStateWithLifecycle()
    val context = LocalContext.current

    var askedLocalNetwork by rememberSaveable { mutableStateOf(false) }
    val askLocalNetwork = rememberPermissionAsker(LocalNetworkPermission.NAME) { granted ->
        if (granted) viewModel.retryNow()
    }
    val linkState = (ui as? HudUi.Link)?.state
    // Asked for the moment there is a PC to reach, once: Android 17 refuses the LAN without it, silently.
    LaunchedEffect(linkState is LinkState.Connecting) {
        if (linkState is LinkState.Connecting && !askedLocalNetwork && !LocalNetworkPermission.granted(context)) {
            askedLocalNetwork = true
            askLocalNetwork.ask()
        }
    }

    // The screen stays on while there is a HUD to look at.
    LocalView.current.keepScreenOn = linkState is LinkState.Connected

    Box(
        Modifier
            .fillMaxSize()
            .background(Color.Black)
            .windowInsetsPadding(WindowInsets.displayCutout)
    ) {
        when (val screen = ui) {
            is HudUi.Scan -> ScanScreen(screen.problem, screen.canGoBack, viewModel::offer, viewModel::leaveScan)
            is HudUi.Link -> Box(
                Modifier.fillMaxSize().pointerInput(screen.state) {
                    detectTapGestures(
                        onLongPress = { viewModel.scanAgain() },
                        onTap = {
                            val state = screen.state
                            if (state !is LinkState.Lost) return@detectTapGestures
                            when {
                                state.reason == LostReason.LOCAL_NETWORK_PERMISSION ->
                                    askLocalNetwork.askOrOpenSettings()

                                state.retrying -> viewModel.retryNow()
                                else -> viewModel.scanAgain()
                            }
                        },
                    )
                }
            ) {
                LinkScreen(screen.state)
            }
        }
    }
}

@Composable
private fun LinkScreen(state: LinkState) {
    when (state) {
        LinkState.Idle -> Unit
        is LinkState.Connecting -> ConnectingScreen(state.pc, state.pairing, HudPalette())
        is LinkState.Lost -> SignalLostScreen(state.reason, state.pc, state.retrying, HudPalette())
        is LinkState.Connected -> when (state.hud.inGame) {
            null -> LinkEstablishedScreen(state.hud.pc, state.hud.palette)
            false -> StandbyScreen(state.hud.pc, state.hud.palette)
            true -> CockpitScreen(state.hud)
        }
    }
}
