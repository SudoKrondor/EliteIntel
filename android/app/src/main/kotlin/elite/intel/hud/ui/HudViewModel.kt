package elite.intel.hud.ui

import android.app.Application
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.os.Build
import android.provider.Settings
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import elite.intel.hud.link.HudLink
import elite.intel.hud.link.LinkState
import elite.intel.hud.link.LinkTarget
import elite.intel.hud.link.NsdPcFinder
import elite.intel.hud.link.readDeviceFacts
import elite.intel.hud.link.readNetworkFacts
import elite.intel.hud.protocol.OfferResult
import elite.intel.hud.protocol.PairingUri
import elite.intel.hud.store.Brightness
import elite.intel.hud.store.DisplaySettings
import elite.intel.hud.store.PairingStore
import elite.intel.hud.store.PcLook
import elite.intel.hud.store.PcLookStore
import elite.intel.hud.ui.fx.Effects
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit

/** Why a scanned code was not taken. */
enum class ScanProblem { NOT_OURS, UPDATE_APP }

/** Which screen the app shows. */
sealed interface HudUi {
    /**
     * @param canGoBack a PC is already paired, so leaving the camera goes back to it
     */
    data class Scan(val problem: ScanProblem?, val canGoBack: Boolean) : HudUi

    data class Link(val state: LinkState) : HudUi

    /** Made-up cards with no PC behind them ([elite.intel.hud.demo.DemoScript]), for someone who has none to pair. */
    data object Demo : HudUi
}

/**
 * The app's state across screens and rotations: the pairing, the link, and whether the camera is up.
 *
 * The link runs only while the app is on screen ([onStart] to [onStop]). It is a display: with nobody looking, there
 * is nothing to keep it connected for, and the battery is worth more.
 */
class HudViewModel(app: Application) : AndroidViewModel(app) {

    private val store = PairingStore(app)
    private val link = HudLink(
        scope = viewModelScope,
        baseClient = OkHttpClient.Builder()
            .connectTimeout(4, TimeUnit.SECONDS)
            .readTimeout(0, TimeUnit.SECONDS)
            .build(),
        clientVersion = appVersion(app),
        deviceName = deviceName(app),
        networkFacts = { readNetworkFacts(app) },
        onPaired = store::save,
        finder = NsdPcFinder(app),
        deviceFacts = { readDeviceFacts(app) },
        effects = { Effects.tier.name to !Effects.shaderBroken },
    )

    private val display = DisplaySettings(app)
    private val mutableBrightness = MutableStateFlow(display.brightness())

    /** How bright the HUD is drawn (see [Brightness]). */
    val brightness: StateFlow<Float> = mutableBrightness.asStateFlow()

    /** This app's version, for the About page. */
    val version: String = appVersion(app)

    private val lookStore = PcLookStore(app)
    private val mutableLook = MutableStateFlow(lookStore.load())

    /** The PC's language and colours: live while connected, remembered from the last time otherwise. */
    val look: StateFlow<PcLook> = mutableLook.asStateFlow()

    private val connectivity = app.getSystemService(ConnectivityManager::class.java)

    /** A phone that joins Wi-Fi or Ethernet tries the PC at once rather than at the end of its pause. */
    private val networkWatch = object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: Network) {
            link.networkAvailable()
        }
    }
    private var watchingNetwork = false

    private val scanning = MutableStateFlow(store.load() == null)
    private var demo = false
    private val scanProblem = MutableStateFlow<ScanProblem?>(null)

    /**
     * WHY set by hand rather than combined from the flows: a combined flow catches up a dispatch later, and the first
     * frame of a start from a pairing link then showed the camera - long enough to ask for a permission the link
     * did not need. Every change below updates it before returning.
     */
    private val mutableUi = MutableStateFlow(currentUi())
    val ui: StateFlow<HudUi> = mutableUi.asStateFlow()

    init {
        viewModelScope.launch {
            link.state.collect { state ->
                if (state is LinkState.Connected && !state.reconnecting) remember(state)
                refresh()
            }
        }
    }

    private fun remember(state: LinkState.Connected) {
        // WHY only after the welcome: until then the snapshot's language is the default, not the PC's.
        if (state.hud.serverVersion.isEmpty()) return
        val now = PcLook(state.hud.language, state.hud.palette)
        if (now == mutableLook.value) return
        mutableLook.value = now
        lookStore.save(now)
    }

    private fun currentUi(): HudUi = when {
        demo -> HudUi.Demo
        scanning.value -> HudUi.Scan(scanProblem.value, canGoBack = store.load() != null)
        else -> HudUi.Link(link.state.value)
    }

    private fun refresh() {
        mutableUi.value = currentUi()
    }

    fun onStart() {
        watchNetwork(true)
        // A pairing that a scan or a link just started is already running: starting the saved one would cancel it.
        if (demo || scanning.value || link.state.value != LinkState.Idle) return
        store.load()?.let { link.connect(LinkTarget.Saved(it)) }
    }

    fun onStop() {
        watchNetwork(false)
        link.stop()
    }

    private fun watchNetwork(on: Boolean) {
        if (on == watchingNetwork) return
        watchingNetwork = on
        if (on) {
            val request = NetworkRequest.Builder()
                .addTransportType(NetworkCapabilities.TRANSPORT_WIFI)
                .addTransportType(NetworkCapabilities.TRANSPORT_ETHERNET)
                .build()
            connectivity.registerNetworkCallback(request, networkWatch)
        } else {
            connectivity.unregisterNetworkCallback(networkWatch)
        }
    }

    /** A pairing code, from the camera or from a link the phone's own camera app opened. */
    fun offer(text: String) {
        when (val result = PairingUri.parse(text)) {
            is OfferResult.Ok -> {
                // A pairing link opened from the phone's camera app ends a demo: the commander has a PC now.
                demo = false
                if (store.load()?.fingerprint != result.offer.fingerprint) forgetLook()
                scanProblem.value = null
                scanning.value = false
                link.connect(LinkTarget.Pairing(result.offer))
            }

            is OfferResult.NewerProtocol -> scanProblem.value = ScanProblem.UPDATE_APP
            OfferResult.NotOurs -> if (scanning.value) scanProblem.value = ScanProblem.NOT_OURS
        }
        refresh()
    }

    /** From the camera: no PC, so show what the app would. A real link would only get in its way. */
    fun startDemo() {
        link.stop()
        scanProblem.value = null
        demo = true
        refresh()
    }

    /** Ends the demo too: the camera is where a real PC comes from. */
    fun scanAgain() {
        demo = false
        link.stop()
        scanProblem.value = null
        scanning.value = true
        refresh()
    }

    fun leaveScan() {
        val saved = store.load() ?: return
        demo = false
        scanning.value = false
        link.connect(LinkTarget.Saved(saved))
        refresh()
    }

    fun retryNow() {
        link.retryNow()
    }

    fun isPaired(): Boolean = store.load() != null

    /** The Sleep/Wake button: asks the PC to put VEGA to sleep ([asleep]) or wake her. */
    fun sleep(asleep: Boolean) {
        link.sleep(asleep)
    }

    /** The push-to-talk button went down ([held]) or up. */
    fun talk(held: Boolean) {
        link.talk(held)
    }

    /** The next brightness level down, and back to full after the dimmest. */
    fun cycleBrightness() {
        val next = Brightness.next(mutableBrightness.value)
        mutableBrightness.value = next
        display.setBrightness(next)
    }

    /**
     * Drops the paired PC from this phone, its token with it, and opens the camera. The PC still lists the phone until
     * it is forgotten there too, but the token is gone from here, so it is never used again.
     */
    fun forgetPc() {
        demo = false
        link.stop()
        store.clear()
        forgetLook()
        scanProblem.value = null
        scanning.value = true
        refresh()
    }

    private fun forgetLook() {
        lookStore.clear()
        mutableLook.value = lookStore.load()
    }

    override fun onCleared() {
        watchNetwork(false)
    }

    private companion object {
        fun appVersion(app: Application): String = try {
            app.packageManager.getPackageInfo(app.packageName, 0).versionName ?: "0"
        } catch (e: android.content.pm.PackageManager.NameNotFoundException) {
            "0"
        }

        /** The name the commander gave the phone ("Alex's Pixel"), which is what they will recognise on the PC. */
        fun deviceName(app: Application): String =
            Settings.Global.getString(app.contentResolver, Settings.Global.DEVICE_NAME)?.takeIf { it.isNotBlank() }
                ?: "${Build.MANUFACTURER} ${Build.MODEL}".trim()
    }
}
