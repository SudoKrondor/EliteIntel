package elite.intel.hud.hud

import elite.intel.hud.protocol.HudLine
import elite.intel.hud.protocol.RowState
import elite.intel.hud.protocol.ServerMessage
import elite.intel.hud.protocol.Speaker
import elite.intel.hud.protocol.VoiceState
import org.junit.Assert.assertEquals
import org.junit.Test

class HudSnapshotTest {

    @Test
    fun aPaletteMessageChangesOnlyTheRolesItCarries() {
        val hud = HudSnapshot().apply(ServerMessage.Palette(mapOf("primary" to 0xFFFFFFFF.toInt(), "plasma" to 1)))

        assertEquals(0xFFFFFFFF.toInt(), hud.palette[PaletteRole.PRIMARY])
        assertEquals(PaletteRole.AI.default, hud.palette[PaletteRole.AI])
        assertEquals(0xFFFFFFFF.toInt(), hud.palette.of(RowState.NORMAL))
    }

    @Test
    fun replayedLinesAreNotShownTwiceAndOnlyTheLastFewAreKept() {
        var hud = HudSnapshot()
        for (i in 1..8L) hud = hud.apply(ServerMessage.Line(HudLine(i, Speaker.AI, "Nomad", "Line $i")))
        hud = hud.apply(ServerMessage.Line(HudLine(8, Speaker.AI, "Nomad", "Line 8")))

        assertEquals((3..8).map { "Line $it" }, hud.lines.map { it.text })
    }

    @Test
    fun aRestartedPcsNewLinesAreKeptEvenWhenTheirIdsComeAgain() {
        val hud = HudSnapshot()
            .apply(ServerMessage.Line(HudLine(1, Speaker.AI, "Nomad", "Before the restart")))
            .apply(ServerMessage.Line(HudLine(1, Speaker.USER, "CMDR", "after the restart")))

        assertEquals(2, hud.lines.size)
    }

    @Test
    fun theGameStateIsUnknownUntilThePcSays() {
        assertEquals(null, HudSnapshot().inGame)
        assertEquals(false, HudSnapshot().apply(ServerMessage.GameState(false)).inGame)
    }

    @Test
    fun thereIsNoVoiceButtonUntilThePcSaysWhichOne() {
        assertEquals("a PC too old to say shows no button", null, HudSnapshot().voice)
        val told = HudSnapshot().apply(ServerMessage.Voice(VoiceState(pushToTalk = true, asleep = false)))
        assertEquals(VoiceState(pushToTalk = true, asleep = false), told.voice)
    }
}
