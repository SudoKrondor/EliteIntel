package elite.intel.hud.ui.fx

import android.graphics.BlendMode
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.RenderEffect
import android.graphics.RuntimeShader
import android.graphics.Shader
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp

/**
 * The screen-wide light: on Android 12 a bloom (the screen blurred and added back over itself), on 13 and up the
 * same bloom and then [CRT_SHADER]. On the GLOW tier it does nothing; [glowLine] and the rest light each mark there.
 *
 * Applied to a layer that draws its own black background, so every pixel is opaque and black stays true black.
 */
@Composable
fun Modifier.hudLight(): Modifier {
    val tier = Effects.tier
    if (tier == EffectTier.GLOW || Build.VERSION.SDK_INT < 31) return this
    val radius = with(LocalDensity.current) { 5.dp.toPx() }
    val bloom = remember(radius) { bloom(radius) }
    if (tier == EffectTier.BLOOM || Build.VERSION.SDK_INT < 33) {
        val effect = remember(bloom) { bloom.asComposeRenderEffect() }
        return graphicsLayer { renderEffect = effect }
    }
    val crt = remember { crtShader() } ?: return graphicsLayer { renderEffect = bloom.asComposeRenderEffect() }
    val time = LocalHudTime.current
    val fringe = with(LocalDensity.current) { 1.2.dp.toPx() }
    return graphicsLayer {
        // Read while drawing, so the clock re-renders this layer without recomposing anything.
        crt.setFloatUniform("size", size.width, size.height)
        crt.setFloatUniform("time", time.floatValue)
        crt.setFloatUniform("fringe", fringe)
        renderEffect = RenderEffect.createChainEffect(
            RenderEffect.createRuntimeShaderEffect(crt, "content"), bloom,
        ).asComposeRenderEffect()
    }
}

/**
 * The colour split a card shows while it is swiped away: red one way, green and blue the other. Android 12 and up;
 * null below, where the swipe is only a fade and a turn.
 */
fun chromaSplit(dx: Float): androidx.compose.ui.graphics.RenderEffect? {
    if (Build.VERSION.SDK_INT < 31 || Effects.tier == EffectTier.GLOW || dx < 0.5f) return null
    return split(dx).asComposeRenderEffect()
}

@RequiresApi(31)
private fun split(dx: Float): RenderEffect {
    val red = RenderEffect.createColorFilterEffect(channels(1f, 0f, 0f), RenderEffect.createOffsetEffect(dx, 0f))
    val cyan = RenderEffect.createColorFilterEffect(channels(0f, 1f, 1f), RenderEffect.createOffsetEffect(-dx, 0f))
    return RenderEffect.createBlendModeEffect(red, cyan, BlendMode.PLUS)
}

private fun channels(r: Float, g: Float, b: Float) = ColorMatrixColorFilter(
    ColorMatrix(floatArrayOf(
        r, 0f, 0f, 0f, 0f,
        0f, g, 0f, 0f, 0f,
        0f, 0f, b, 0f, 0f,
        0f, 0f, 0f, 1f, 0f,
    ))
)

/** The screen, plus a blurred copy of itself a little dimmer: light spills around every lit mark. */
@RequiresApi(31)
private fun bloom(radius: Float): RenderEffect {
    val halo = RenderEffect.createColorFilterEffect(
        ColorMatrixColorFilter(ColorMatrix().apply { setScale(0.85f, 0.85f, 0.85f, 1f) }),
        RenderEffect.createBlurEffect(radius, radius, Shader.TileMode.DECAL),
    )
    return RenderEffect.createBlendModeEffect(halo, RenderEffect.createOffsetEffect(0f, 0f), BlendMode.PLUS)
}

/** Null, and remembered as broken, if this phone's driver will not build it: the bloom carries on alone. */
@RequiresApi(33)
private fun crtShader(): RuntimeShader? = try {
    RuntimeShader(CRT_SHADER)
} catch (e: IllegalArgumentException) {
    Effects.shaderBroken = true
    null
}

/**
 * Scanlines, a faint slow flicker, grain and colour fringing toward the edges. Everything multiplies the picture, so
 * black stays black: no grain on the true-black background of an OLED.
 */
private const val CRT_SHADER = """
uniform shader content;
uniform float2 size;
uniform float time;
uniform float fringe;

float hash(float2 p) {
    return fract(sin(dot(p, float2(12.9898, 78.233))) * 43758.5453);
}

half4 main(float2 pos) {
    float2 centre = size * 0.5;
    float2 d = (pos - centre) / centre;
    // Grows with the fourth power of the distance: nothing where the text is, a little in the far corners.
    float r2 = dot(d, d);
    float edge = r2 * r2 * 0.25;
    float2 shift = d * fringe * edge;
    half4 c = content.eval(pos);
    half r = content.eval(pos + shift).r;
    half b = content.eval(pos - shift).b;
    float3 rgb = float3(r, c.g, b);

    float scan = mod(pos.y, 3.0) < 1.0 ? 0.86 : 1.0;
    float flicker = 1.0 + 0.012 * sin(time * 1.7) + 0.008 * sin(time * 0.53 + 1.3);
    float grain = 1.0 - 0.07 * hash(floor(pos / 2.0) + floor(time * 12.0));

    rgb *= scan * flicker * grain;
    return half4(half3(rgb), c.a);
}
"""
