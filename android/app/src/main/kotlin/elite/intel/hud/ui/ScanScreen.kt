package elite.intel.hud.ui

import android.Manifest
import android.content.pm.PackageManager
import android.util.Size
import androidx.activity.compose.BackHandler
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.core.resolutionselector.ResolutionSelector
import androidx.camera.core.resolutionselector.ResolutionStrategy
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.LocalLifecycleOwner
import elite.intel.hud.R
import elite.intel.hud.hud.HudPalette
import elite.intel.hud.hud.PaletteRole
import elite.intel.hud.scan.QrAnalyzer
import java.util.concurrent.Executors

/**
 * The camera, with a frame to aim the PC's pairing code into. The phone's own camera app can scan the code too: it
 * opens this app through the code's `eliteintel-hud://` link.
 */
@Composable
fun ScanScreen(problem: ScanProblem?, canGoBack: Boolean, onCode: (String) -> Unit, onBack: () -> Unit) {
    val context = LocalContext.current
    val palette = HudPalette()
    var granted by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        )
    }
    val askCamera = rememberPermissionAsker(Manifest.permission.CAMERA) { ok -> granted = ok }
    // Back from the app's settings page, where the commander may have allowed it.
    LifecycleResumeEffect(Unit) {
        granted = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        onPauseOrDispose { }
    }
    LaunchedEffect(Unit) { if (!granted) askCamera.ask() }
    BackHandler(enabled = canGoBack, onBack = onBack)

    val instructions = stringResource(R.string.scan_instructions)
    val noCamera = stringResource(R.string.scan_camera_needed)
    val problemText = when (problem) {
        ScanProblem.NOT_OURS -> stringResource(R.string.scan_not_ours)
        ScanProblem.UPDATE_APP -> stringResource(R.string.scan_update_app)
        null -> null
    }
    val backHint = if (canGoBack) stringResource(R.string.scan_back) else null
    val measurer = rememberTextMeasurer()

    Box(Modifier.fillMaxSize()) {
        if (granted) CameraPreview(onCode)
        Canvas(
            Modifier.fillMaxSize().pointerInput(granted) {
                detectTapGestures { if (!granted) askCamera.askOrOpenSettings() }
            }
        ) {
            val primary = palette[PaletteRole.PRIMARY].asColor()
            val side = minOf(size.width, size.height) * 0.68f
            val frame = Rect(Offset((size.width - side) / 2, (size.height - side) / 2 - 40.dp.toPx()),
                androidx.compose.ui.geometry.Size(side, side))
            val shade = Color.Black.copy(alpha = 0.55f)
            drawRect(shade, Offset.Zero, androidx.compose.ui.geometry.Size(size.width, frame.top))
            drawRect(shade, Offset(0f, frame.bottom), androidx.compose.ui.geometry.Size(size.width, size.height - frame.bottom))
            drawRect(shade, Offset(0f, frame.top), androidx.compose.ui.geometry.Size(frame.left, side))
            drawRect(shade, Offset(frame.right, frame.top), androidx.compose.ui.geometry.Size(size.width - frame.right, side))
            val arm = side * 0.14f
            val stroke = 3.dp.toPx()
            for ((corner, dx, dy) in listOf(
                Triple(frame.topLeft, 1f, 1f), Triple(frame.topRight, -1f, 1f),
                Triple(frame.bottomLeft, 1f, -1f), Triple(frame.bottomRight, -1f, -1f),
            )) {
                drawLine(primary, corner, Offset(corner.x + dx * arm, corner.y), stroke)
                drawLine(primary, corner, Offset(corner.x, corner.y + dy * arm), stroke)
            }
            val width = size.width - 48.dp.toPx()
            var y = frame.bottom + 24.dp.toPx()
            y += text(measurer, if (granted) instructions else noCamera, HudType.body, primary, size.width / 2, y,
                Anchor.CENTER, width, maxLines = 6) + 12.dp.toPx()
            if (problemText != null) {
                text(measurer, problemText, HudType.body, palette[PaletteRole.WARNING].asColor(), size.width / 2, y,
                    Anchor.CENTER, width, maxLines = 4)
            }
            if (backHint != null) {
                text(measurer, backHint, HudType.hint, palette[PaletteRole.DISABLED].asColor(), size.width / 2,
                    size.height - 56.dp.toPx(), Anchor.CENTER, width)
            }
        }
    }
}

@Composable
private fun CameraPreview(onCode: (String) -> Unit) {
    val context = LocalContext.current
    val owner = LocalLifecycleOwner.current
    val latestOnCode by rememberUpdatedState(onCode)
    val executor = remember { Executors.newSingleThreadExecutor() }
    val providerFuture = remember { ProcessCameraProvider.getInstance(context) }
    DisposableEffect(Unit) {
        onDispose {
            // Leaving the scan screen gives the camera back at once, not when the app stops.
            if (providerFuture.isDone) providerFuture.get().unbindAll()
            executor.shutdown()
        }
    }
    AndroidView(
        modifier = Modifier.fillMaxSize(),
        factory = { viewContext ->
            PreviewView(viewContext).also { view ->
                providerFuture.addListener({
                    val provider = providerFuture.get()
                    val preview = Preview.Builder().build().also { it.setSurfaceProvider(view.surfaceProvider) }
                    val analysis = ImageAnalysis.Builder()
                        // A code on a monitor across the desk needs more pixels than the default 640x480.
                        .setResolutionSelector(
                            ResolutionSelector.Builder().setResolutionStrategy(
                                ResolutionStrategy(Size(1280, 720), ResolutionStrategy.FALLBACK_RULE_CLOSEST_HIGHER_THEN_LOWER)
                            ).build()
                        )
                        .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                        .build()
                        .also { it.setAnalyzer(executor, QrAnalyzer { text -> view.post { latestOnCode(text) } }) }
                    provider.unbindAll()
                    provider.bindToLifecycle(owner, CameraSelector.DEFAULT_BACK_CAMERA, preview, analysis)
                }, ContextCompat.getMainExecutor(viewContext))
            }
        },
    )
}
