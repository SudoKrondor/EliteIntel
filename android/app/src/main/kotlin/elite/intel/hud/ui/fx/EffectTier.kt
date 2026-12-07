package elite.intel.hud.ui.fx

import android.os.Build

/**
 * How much light the phone can afford. Each tier is the fallback of the one above it, so an older phone shows the
 * same screen with less light on it.
 */
enum class EffectTier {
    /** Android 9 to 11: the glow is drawn into each letter and line (text shadows, `BlurMaskFilter`). */
    GLOW,

    /** Android 12: the whole screen blooms (`RenderEffect` blur), with no shader pass. */
    BLOOM,

    /** Android 13 and up: bloom, then an AGSL pass for scanlines, flicker, noise and colour fringing. */
    FULL;

    companion object {
        fun forSdk(sdk: Int): EffectTier = when {
            sdk >= 33 -> FULL
            sdk >= 31 -> BLOOM
            else -> GLOW
        }

        /**
         * A tier asked for by name, so a developer can see the fallbacks on a new phone; never one above what the
         * phone can do, and anything unknown is ignored.
         */
        fun capped(best: EffectTier, asked: String?): EffectTier {
            val wanted = entries.firstOrNull { it.name.equals(asked, ignoreCase = true) } ?: return best
            return if (wanted.ordinal < best.ordinal) wanted else best
        }
    }
}

/**
 * The tier this run draws with. Chosen once, before the first frame (`MainActivity`), and read by the drawing code,
 * which runs outside composition and so cannot take it from a composition local.
 */
object Effects {
    var tier: EffectTier = EffectTier.forSdk(Build.VERSION.SDK_INT)
        private set

    /** Set when the shader pass failed to build on this phone: the bloom still works without it. */
    var shaderBroken: Boolean = false
        internal set

    fun choose(asked: String?) {
        tier = EffectTier.capped(EffectTier.forSdk(Build.VERSION.SDK_INT), asked)
    }
}
