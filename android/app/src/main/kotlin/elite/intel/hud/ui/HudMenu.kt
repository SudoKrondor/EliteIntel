package elite.intel.hud.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import elite.intel.hud.R
import elite.intel.hud.hud.HudPalette
import elite.intel.hud.hud.PaletteRole
import elite.intel.hud.store.Brightness
import kotlinx.coroutines.delay
import kotlin.math.floor

/** Which page of the menu is open. */
enum class MenuPage { MAIN, ABOUT }

private enum class MenuItem { PAIR_AGAIN, END_DEMO, FORGET, BRIGHTNESS, ABOUT, CLOSE }

/**
 * The app's menu, opened by a long press anywhere: big rows a commander can hit without aiming, drawn like the rest of
 * the HUD. Forgetting the PC asks for a second tap, because it cannot be undone without the PC.
 *
 * @param demo the demo is running: its way out takes the place of pairing again, and leads to the camera all the same
 * @param paired a PC is paired, so there is one to forget
 * @param onPage the page to show, or null to close the menu
 * @param onPairAgain opens the camera, which also ends the demo
 */
@Composable
fun HudMenu(
    page: MenuPage,
    palette: HudPalette,
    brightness: Float,
    version: String,
    demo: Boolean,
    paired: Boolean,
    onPage: (MenuPage?) -> Unit,
    onPairAgain: () -> Unit,
    onForget: () -> Unit,
    onBrightness: () -> Unit,
) {
    BackHandler { onPage(if (page == MenuPage.ABOUT) MenuPage.MAIN else null) }
    when (page) {
        MenuPage.MAIN -> MainMenu(palette, brightness, demo, paired, onPage, onPairAgain, onForget, onBrightness)
        MenuPage.ABOUT -> AboutPage(palette, version) { onPage(MenuPage.MAIN) }
    }
}

@Composable
private fun MainMenu(
    palette: HudPalette,
    brightness: Float,
    demo: Boolean,
    paired: Boolean,
    onPage: (MenuPage?) -> Unit,
    onPairAgain: () -> Unit,
    onForget: () -> Unit,
    onBrightness: () -> Unit,
) {
    val measurer = rememberTextMeasurer()
    var confirmForget by remember { mutableStateOf(false) }
    LaunchedEffect(confirmForget) {
        if (confirmForget) {
            delay(CONFIRM_MS)
            confirmForget = false
        }
    }
    val items = listOfNotNull(if (demo) MenuItem.END_DEMO else MenuItem.PAIR_AGAIN, MenuItem.FORGET.takeIf { paired },
        MenuItem.BRIGHTNESS, MenuItem.ABOUT, MenuItem.CLOSE)
    val labels = items.associateWith { item ->
        when (item) {
            MenuItem.PAIR_AGAIN -> stringResource(R.string.menu_pair_again)
            MenuItem.END_DEMO -> stringResource(R.string.menu_end_demo)
            MenuItem.FORGET -> stringResource(if (confirmForget) R.string.menu_forget_confirm else R.string.menu_forget)
            MenuItem.BRIGHTNESS -> stringResource(R.string.menu_brightness, Brightness.percent(brightness))
            MenuItem.ABOUT -> stringResource(R.string.menu_about)
            MenuItem.CLOSE -> stringResource(R.string.menu_close)
        }
    }
    Canvas(
        Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.94f))
            .pointerInput(items, confirmForget) {
                detectTapGestures { at ->
                    val row = ROW_HEIGHT.toPx()
                    val top = (size.height - items.size * row) / 2f
                    // A tap off the rows closes the menu, as does CLOSE: either is easy to hit.
                    when (items.getOrNull(floor((at.y - top) / row).toInt().takeIf { at.y >= top } ?: -1)) {
                        MenuItem.PAIR_AGAIN, MenuItem.END_DEMO -> onPairAgain()
                        MenuItem.FORGET -> if (confirmForget) onForget() else confirmForget = true
                        MenuItem.BRIGHTNESS -> onBrightness()
                        MenuItem.ABOUT -> onPage(MenuPage.ABOUT)
                        MenuItem.CLOSE, null -> onPage(null)
                    }
                }
            }
    ) {
        val row = ROW_HEIGHT.toPx()
        val top = (size.height - items.size * row) / 2f
        val primary = palette[PaletteRole.PRIMARY].asColor()
        val chrome = primary.copy(alpha = CHROME_ALPHA)
        val inset = 32.dp.toPx()
        val line = 1.dp.toPx()
        items.forEachIndexed { index, item ->
            val y = top + index * row
            drawLine(chrome, Offset(inset, y), Offset(size.width - inset, y), line)
            val color = if (item == MenuItem.FORGET && confirmForget) palette[PaletteRole.DANGER].asColor() else primary
            val layout = measurer.layout(labels.getValue(item), MENU_TYPE, color, size.width - 2 * inset)
            drawText(layout, topLeft = Offset((size.width - layout.size.width) / 2f, y + (row - layout.size.height) / 2f))
        }
        val bottom = top + items.size * row
        drawLine(chrome, Offset(inset, bottom), Offset(size.width - inset, bottom), line)
    }
}

/** The version, what the app is and is not, and the licences of what it is built from, scrolled; a tap goes back. */
@Composable
private fun AboutPage(palette: HudPalette, version: String, onBack: () -> Unit) {
    val context = LocalContext.current
    val licenceTexts = remember {
        LICENCE_FILES.map { file -> context.assets.open(file).bufferedReader().use { it.readText() }.let(::rewrap) }
    }
    val title = stringResource(R.string.app_name)
    val versionLine = stringResource(R.string.about_version, version)
    val disclaimer = stringResource(R.string.about_disclaimer)
    val heading = stringResource(R.string.about_licences)
    val back = stringResource(R.string.about_back)
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    val primary = palette[PaletteRole.PRIMARY].asColor()
    val dim = palette[PaletteRole.DISABLED].asColor()

    BoxWithConstraints(Modifier.fillMaxSize().background(Color.Black)) {
        val inset = with(density) { 24.dp.toPx() }
        val width = constraints.maxWidth - 2 * inset
        val gap = with(density) { 18.dp.toPx() }
        // Laid out once per width: the licence texts are long, and measuring them every frame would cost.
        val blocks: List<TextLayoutResult> = remember(width, title, versionLine, disclaimer, heading, back, palette) {
            // WHY a fixed width: laid out in only a maximum one, a line shrinks to its text and has nothing to centre in.
            fun block(text: String, style: TextStyle, color: Color) =
                measurer.measure(text, style.copy(color = color),
                    constraints = Constraints.fixedWidth(width.toInt().coerceAtLeast(1)))
            listOf(
                block(title, HudType.title.copy(textAlign = TextAlign.Center), primary),
                block(versionLine, HudType.subtitle.copy(textAlign = TextAlign.Center), dim),
                block(disclaimer, ABOUT_TYPE, primary),
                block(heading, HudType.subtitle, primary),
                block(COMPONENTS, ABOUT_TYPE, primary),
            ) + licenceTexts.map { block(it, LICENCE_TYPE, dim) } +
                block(back, HudType.hint, dim)
        }
        val total = blocks.sumOf { it.size.height.toDouble() }.toFloat() + gap * (blocks.size + 2)
        Box(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .pointerInput(Unit) { detectTapGestures { onBack() } }
        ) {
            Canvas(Modifier.fillMaxWidth().height(with(density) { total.toDp() })) {
                var y = gap * 2
                blocks.forEach { layout ->
                    drawText(layout, topLeft = Offset(inset, y))
                    y += layout.size.height + gap
                }
            }
        }
    }
}

/** Joins a plain-text licence's hard-wrapped lines into paragraphs, so it wraps to the phone's width. */
internal fun rewrap(text: String): String =
    text.replace("\r", "").split(Regex("\n\\s*\n"))
        .map { paragraph -> paragraph.lines().joinToString(" ") { it.trim() }.trim() }
        .filter { it.isNotEmpty() }
        .joinToString("\n\n")

private const val CONFIRM_MS = 4_000L
private const val CHROME_ALPHA = 0.32f
private val ROW_HEIGHT = 64.dp
private val MENU_TYPE = HudType.title.copy(fontSize = 20.sp, letterSpacing = 3.sp)
private val ABOUT_TYPE = HudType.transcript.copy(fontSize = 14.sp)
private val LICENCE_TYPE = HudType.transcript.copy(fontSize = 11.sp)

private val LICENCE_FILES = listOf("licenses/apache-2.0.txt", "licenses/exo2-OFL.txt")

/** What the app is built from, and under which licence. Names, so never translated. */
private val COMPONENTS = listOf(
    "Jetpack Compose, CameraX, AndroidX Activity, Lifecycle and Core: Apache License 2.0",
    "Kotlin standard library, kotlinx.coroutines, kotlinx.serialization: Apache License 2.0",
    "OkHttp and Okio: Apache License 2.0",
    "ZXing: Apache License 2.0",
    "Exo 2 font: SIL Open Font License 1.1",
).joinToString("\n")
