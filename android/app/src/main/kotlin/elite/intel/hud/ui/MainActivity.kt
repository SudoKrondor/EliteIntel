package elite.intel.hud.ui

import android.content.Intent
import android.content.pm.ApplicationInfo
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import elite.intel.hud.ui.fx.Effects

/**
 * The app's one activity. Full screen, the system bars hidden: it is a cockpit display, not an app.
 *
 * It also takes the PC's pairing link (`eliteintel-hud://pair?...`), so the phone's own camera app can scan the code.
 */
class MainActivity : ComponentActivity() {

    private val viewModel: HudViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        chooseEffects()
        enableEdgeToEdge()
        hideSystemBars()
        preferSixtyHertz()
        // Before the first frame, so a start from a pairing link opens on the link, not on the camera.
        // Only on a fresh start: after a rotation the same link would pair a second time.
        if (savedInstanceState == null) takePairingLink(intent)
        setContent { HudApp(viewModel) }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        takePairingLink(intent)
    }

    override fun onStart() {
        super.onStart()
        viewModel.onStart()
    }

    override fun onStop() {
        viewModel.onStop()
        super.onStop()
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        // A permission prompt or the notification shade brings the bars back; hide them again on return.
        if (hasFocus) hideSystemBars()
    }

    private fun takePairingLink(intent: Intent?) {
        intent?.dataString?.let(viewModel::offer)
    }

    /**
     * The phone's best effect tier, or a lower one a debug build was started with, to see the fallbacks on a new
     * phone: `adb shell am start -n <package>/elite.intel.hud.ui.MainActivity --es tier glow` (or `bloom`).
     */
    private fun chooseEffects() {
        val debuggable = applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE != 0
        Effects.choose(if (debuggable) intent?.getStringExtra("tier") else null)
    }

    /**
     * WHY: the HUD animates all the time, and a 120 Hz phone would draw every frame twice for nothing a commander
     * could see. Sixty frames a second, on a phone that runs for hours by a HOTAS, is the battery's share.
     */
    private fun preferSixtyHertz() {
        window.attributes = window.attributes.apply { preferredRefreshRate = 60f }
    }

    private fun hideSystemBars() {
        WindowCompat.getInsetsController(window, window.decorView).apply {
            hide(WindowInsetsCompat.Type.systemBars())
            systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }
    }
}
