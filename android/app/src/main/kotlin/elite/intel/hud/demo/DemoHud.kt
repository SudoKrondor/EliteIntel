package elite.intel.hud.demo

import android.content.res.Resources
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import elite.intel.hud.R
import elite.intel.hud.hud.HudPalette
import elite.intel.hud.hud.HudSnapshot
import elite.intel.hud.hud.PaletteRole
import elite.intel.hud.ui.Anchor
import elite.intel.hud.ui.HudType
import elite.intel.hud.ui.VOICE_KEY_GAP
import elite.intel.hud.ui.VOICE_KEY_HEIGHT
import elite.intel.hud.ui.asColor
import elite.intel.hud.ui.text
import kotlinx.coroutines.delay

/**
 * The demo's HUD, moving on every [DemoScript.STEP_MS] while the app is on screen.
 *
 * @param resources the app's strings in the language the rest of the screen speaks (see `resourcesIn`)
 */
@Composable
fun rememberDemoHud(resources: Resources): HudSnapshot {
    val words = remember(resources) { demoWords(resources) }
    // Saved, so turning the phone does not start the demo over.
    var step by rememberSaveable { mutableIntStateOf(0) }
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    // Only while on screen, as the real link runs only then.
    LaunchedEffect(lifecycle) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            while (true) {
                delay(DemoScript.STEP_MS)
                step++
            }
        }
    }
    return remember(step, words) { DemoScript.snapshot(step, words) }
}

private fun demoWords(resources: Resources): DemoWords = DemoWords(
    mission = resources.getString(R.string.demo_mission),
    target = resources.getString(R.string.demo_target),
    pirates = resources.getString(R.string.demo_pirates),
    kills = resources.getString(R.string.demo_kills),
    stack = resources.getString(R.string.demo_stack),
    reward = resources.getString(R.string.demo_reward),
    rewardValue = resources.getString(R.string.demo_reward_value),
    shields = resources.getString(R.string.demo_shields),
    shieldsUp = resources.getString(R.string.demo_shields_up),
    offline = resources.getString(R.string.demo_offline),
    route = resources.getString(R.string.demo_route),
    jumps = resources.getString(R.string.demo_jumps),
    next = resources.getString(R.string.demo_next),
    star = resources.getString(R.string.demo_star),
    scoopable = resources.getString(R.string.demo_scoopable),
    fuel = resources.getString(R.string.demo_fuel),
    bookmarks = resources.getString(R.string.demo_bookmarks),
    exchanges = listOf(
        resources.getString(R.string.demo_say_1) to resources.getString(R.string.demo_reply_1),
        resources.getString(R.string.demo_say_2) to resources.getString(R.string.demo_reply_2),
        resources.getString(R.string.demo_say_3) to resources.getString(R.string.demo_reply_3),
        resources.getString(R.string.demo_say_4) to resources.getString(R.string.demo_reply_4),
    ),
)

/**
 * Says the data is made up, all the time the demo runs, so no screenshot of it passes for the real thing. Just above
 * the page dots in portrait (the cockpit's transcript, 176 dp, the voice button and the dots, 24 dp, are fixed at the
 * bottom); under the card in landscape, where the transcript is beside it.
 */
@Composable
fun DemoTag(palette: HudPalette, landscape: Boolean, modifier: Modifier = Modifier) {
    val measurer = rememberTextMeasurer()
    val label = stringResource(R.string.demo_tag)
    Canvas(modifier.fillMaxSize()) {
        val color = palette[PaletteRole.WARNING].asColor().copy(alpha = 0.85f)
        if (landscape) {
            text(measurer, label, HudType.hint, color, size.width * 0.31f, size.height - 36.dp.toPx(), Anchor.CENTER)
        } else {
            val height = measurer.measure(label, HudType.hint).size.height
            val below = 206.dp + VOICE_KEY_HEIGHT + VOICE_KEY_GAP
            text(measurer, label, HudType.hint, color, size.width / 2f, size.height - below.toPx() - height,
                Anchor.CENTER)
        }
    }
}
