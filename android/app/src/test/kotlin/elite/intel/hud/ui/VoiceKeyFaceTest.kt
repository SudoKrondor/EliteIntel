package elite.intel.hud.ui

import elite.intel.hud.hud.HudPalette
import elite.intel.hud.hud.PaletteRole
import elite.intel.hud.protocol.VoiceState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** What the voice button shows in each of VEGA's states. */
class VoiceKeyFaceTest {

    private val palette = HudPalette()
    private val words = VoiceWords("SLEEP", "WAKE UP", "TALK", "LISTENING", "SLEEPING", "PUSH TO TALK")

    private fun face(pushToTalk: Boolean, asleep: Boolean, enabled: Boolean = true, holding: Boolean = false,
                     busy: Boolean = false) =
        VoiceKeyFace.of(VoiceState(pushToTalk, asleep), enabled, holding, busy, palette, words)

    @Test
    fun handsFreeTheLabelIsWhatATapDoesAndTheStatusIsHowVegaIs() {
        val awake = face(pushToTalk = false, asleep = false)
        assertEquals("SLEEP", awake.label)
        assertEquals("LISTENING", awake.status)
        assertEquals(VoiceGlyph.MIC_OPEN, awake.glyph)

        val asleep = face(pushToTalk = false, asleep = true)
        assertEquals("WAKE UP", asleep.label)
        assertEquals("SLEEPING", asleep.status)
        assertEquals(VoiceGlyph.MOON, asleep.glyph)
        assertTrue("asleep, it breathes slowly", asleep.breath > 0f)
        assertTrue("and is dimmer than awake", asleep.lit < awake.lit)
    }

    @Test
    fun pushToTalkOpensOnlyWhileHeldInTheCommandersOwnColour() {
        val idle = face(pushToTalk = true, asleep = true)
        assertEquals("TALK", idle.label)
        assertEquals("PUSH TO TALK", idle.status)
        assertEquals("sleep means nothing under push-to-talk", VoiceGlyph.MIC_CLOSED, idle.glyph)

        val held = face(pushToTalk = true, asleep = false, holding = true)
        assertEquals("LISTENING", held.status)
        assertEquals(VoiceGlyph.MIC_OPEN, held.glyph)
        assertEquals(palette[PaletteRole.USER].asColor(), held.color)
        assertTrue(held.on)
    }

    @Test
    fun aTapWaitingForThePcShowsBusyAndAButtonThatCannotReachThePcSaysNothing() {
        assertTrue(face(pushToTalk = false, asleep = false, busy = true).busy)

        val cut = face(pushToTalk = false, asleep = false, enabled = false, busy = true)
        assertEquals("", cut.status)
        assertFalse(cut.busy)
        assertEquals(palette[PaletteRole.DISABLED].asColor(), cut.color)
    }
}
