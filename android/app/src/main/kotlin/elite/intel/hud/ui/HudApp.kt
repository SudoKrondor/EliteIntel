package elite.intel.hud.ui

import android.content.res.Configuration
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import elite.intel.hud.demo.DemoTag
import elite.intel.hud.demo.rememberDemoHud
import elite.intel.hud.hud.HudPalette
import elite.intel.hud.link.LinkState
import elite.intel.hud.link.LocalNetworkPermission
import elite.intel.hud.link.LostReason
import elite.intel.hud.protocol.VoiceState
import elite.intel.hud.ui.fx.BurnInDrift
import elite.intel.hud.ui.fx.LocalHudTime
import elite.intel.hud.ui.fx.hudLight
import elite.intel.hud.ui.fx.rememberHudTime

/**
 * Picks the screen. Everywhere but the camera, a long press anywhere opens the menu ([HudMenu]): it needs no aim, and
 * it holds the way out when a PC was reinstalled or replaced, or out of the demo.
 */
@Composable
fun HudApp(viewModel: HudViewModel) {
    val ui by viewModel.ui.collectAsStateWithLifecycle()
    val context = LocalContext.current

    var askedLocalNetwork by rememberSaveable { mutableStateOf(false) }
    val askLocalNetwork = rememberPermissionAsker(LocalNetworkPermission.NAME) { granted ->
        if (granted) viewModel.retryNow()
    }
    val look by viewModel.look.collectAsStateWithLifecycle()
    // The demo draws through the same screens as a PC that is connected, and in the language they speak. Its
    // Sleep/Wake button works on a pretend VEGA, so whoever tries it sees what the button does.
    var demoAsleep by rememberSaveable { mutableStateOf(false) }
    val demoHud = if (ui is HudUi.Demo) {
        rememberDemoHud(resourcesIn(look.language)).copy(voice = VoiceState(pushToTalk = false, asleep = demoAsleep))
    } else null
    val voice = remember(ui is HudUi.Demo) {
        if (ui is HudUi.Demo) VoiceActions(sleep = { demoAsleep = it }, talk = {})
        else VoiceActions(viewModel::sleep, viewModel::talk)
    }
    val linkState = (ui as? HudUi.Link)?.state ?: demoHud?.let { LinkState.Connected(it) }
    // Asked for the moment there is a PC to reach, once: Android 17 refuses the LAN without it, silently.
    LaunchedEffect(linkState is LinkState.Connecting) {
        if (linkState is LinkState.Connecting && !askedLocalNetwork && !LocalNetworkPermission.granted(context)) {
            askedLocalNetwork = true
            askLocalNetwork.ask()
        }
    }

    // The screen stays on while there is a HUD to look at.
    LocalView.current.keepScreenOn = linkState is LinkState.Connected

    val time = rememberHudTime()
    var booted by rememberSaveable { mutableStateOf(false) }
    // Raised each time the link comes up, to show "LINK ESTABLISHED" once over whatever screen is showing.
    var linkFlash by remember { mutableIntStateOf(0) }
    LaunchedEffect(linkState is LinkState.Connected) { if (linkState is LinkState.Connected) linkFlash++ }
    // Raised by each double-tap: the cockpit goes to the live card.
    var goLive by remember { mutableIntStateOf(0) }
    val currentState by rememberUpdatedState(linkState)
    val brightness by viewModel.brightness.collectAsStateWithLifecycle()
    var menu by rememberSaveable { mutableStateOf<MenuPage?>(null) }
    // The camera closes the menu, so it does not come back by itself after pairing.
    LaunchedEffect(ui is HudUi.Scan) { if (ui is HudUi.Scan) menu = null }
    // Back leaves the demo for the camera, where a real PC comes from. The menu's own Back comes first while it is open.
    BackHandler(enabled = ui is HudUi.Demo && menu == null) { viewModel.scanAgain() }
    // The PC's colours while it is connected, and the ones it had last time while it is not.
    val palette = (linkState as? LinkState.Connected)?.hud?.palette ?: look.palette
    val landscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE

    InLanguage(look.language) {
        CompositionLocalProvider(LocalHudTime provides time) {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(Color.Black)
                    .windowInsetsPadding(WindowInsets.displayCutout)
            ) {
                when (val screen = ui) {
                    is HudUi.Scan -> ScanScreen(screen.problem, screen.canGoBack, viewModel::offer, viewModel::leaveScan,
                        viewModel::startDemo)
                    is HudUi.Link, HudUi.Demo -> Box(
                        Modifier
                            .fillMaxSize()
                            // The commander's brightness, over everything the light pass made.
                            .drawWithContent {
                                drawContent()
                                if (brightness < 1f) drawRect(Color.Black.copy(alpha = 1f - brightness))
                            }
                            // The light pass draws the black itself, so black stays true black under the bloom.
                            .hudLight()
                            .background(Color.Black)
                            // WHY keyed on nothing: the state changes with every HUD update, and restarting the detector
                            // each time dropped a double-tap or a long press half way through.
                            .pointerInput(Unit) {
                                detectTapGestures(
                                    onLongPress = { menu = MenuPage.MAIN },
                                    onDoubleTap = { if (currentState is LinkState.Connected) goLive++ },
                                    onTap = {
                                        val state = currentState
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
                        // The whole frame drifts a few pixels every few minutes, against OLED burn-in.
                        Box(Modifier.fillMaxSize().offset {
                            val (x, y) = BurnInDrift.at(time.floatValue)
                            IntOffset(x.dp.roundToPx(), y.dp.roundToPx())
                        }) {
                            LinkScreen(linkState ?: LinkState.Idle, goLive, palette, voice)
                            if (screen is HudUi.Demo) DemoTag(palette, landscape)
                            if (linkFlash > 0) LinkFlash(linkFlash, palette)
                        }
                    }
                }
                // WHY outside the dimmer: the menu holds the brightness, so it must stay readable at the dimmest.
                val page = menu
                if (page != null && ui !is HudUi.Scan) {
                    HudMenu(
                        page = page,
                        palette = palette,
                        brightness = brightness,
                        version = viewModel.version,
                        demo = ui is HudUi.Demo,
                        // WHY not in the demo: forgetting a real PC from a made-up cockpit would surprise anyone.
                        paired = ui !is HudUi.Demo && viewModel.isPaired(),
                        onPage = { menu = it },
                        onPairAgain = { menu = null; viewModel.scanAgain() },
                        onForget = { menu = null; viewModel.forgetPc() },
                        onBrightness = viewModel::cycleBrightness,
                    )
                }
                if (!booted) BootSequence(palette) { booted = true }
            }
        }
    }
}

@Composable
private fun LinkScreen(state: LinkState, goLive: Int, palette: HudPalette, voice: VoiceActions) {
    when (state) {
        LinkState.Idle -> Unit
        is LinkState.Connecting -> ConnectingScreen(state.pc, state.pairing, palette)
        is LinkState.Lost -> SignalLostScreen(state.reason, state.pc, state.retrying, palette)
        is LinkState.Connected -> Box(Modifier.fillMaxSize()) {
            // Dimmed while reconnecting: what is on screen is the last thing known, not live.
            Box(Modifier.fillMaxSize().graphicsLayer { alpha = if (state.reconnecting) 0.35f else 1f }) {
                when (state.hud.inGame) {
                    null -> LinkEstablishedScreen(state.hud.pc, state.hud.palette)
                    false -> StandbyScreen(state.hud.pc, state.hud.palette)
                    true -> CockpitScreen(state.hud, goLive, voice, state.reconnecting)
                }
            }
            if (state.reconnecting) ReconnectingBand(state.hud.palette)
        }
    }
}
