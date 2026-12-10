package elite.intel.hud.protocol

import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Every server message in the protocol's example files parses to what the document says it means, and the messages
 * this app sends are the ones the document shows.
 */
class HudMessagesTest {

    @Test
    fun theWelcomeParses() {
        assertEquals(
            ServerMessage.Welcome("2.0.0000", "DE", "Battlestation"),
            HudMessages.parse(Fixtures.read("welcome.json")),
        )
    }

    @Test
    fun thePairedAnswerCarriesTheToken() {
        assertEquals(ServerMessage.Paired("b64url-32-random-bytes"), HudMessages.parse(Fixtures.read("paired.json")))
    }

    @Test
    fun thePaletteParsesToOpaqueColours() {
        val palette = HudMessages.parse(Fixtures.read("palette.json")) as ServerMessage.Palette

        assertEquals(7, palette.colors.size)
        assertEquals(0xFFFF7100.toInt(), palette.colors["primary"])
        assertEquals(0xFF72A2B4.toInt(), palette.colors["ai"])
    }

    @Test
    fun theStateParses() {
        assertEquals(ServerMessage.GameState(true), HudMessages.parse(Fixtures.read("state.json")))
    }

    @Test
    fun theCardsParseWithEveryRowKindAndThePage() {
        val cards = HudMessages.parse(Fixtures.read("cards.json")) as ServerMessage.Cards

        assertEquals("mission", cards.live)
        assertEquals(listOf("mission", "route"), cards.cards.map { it.id })
        val mission = cards.cards[0]
        assertEquals("MASSACRE", mission.title)
        assertEquals("LHS 1234", mission.subtitle)
        assertEquals(HudRow.Value("TARGET", "Pirates", RowState.NORMAL), mission.rows[0])
        assertEquals(HudRow.Progress("KILLS", 18, 40, RowState.WARN), mission.rows[1])
        assertEquals(
            HudRow.Track("STACK", "4", listOf(RowState.GOOD, RowState.GOOD, RowState.WARN, RowState.CRITICAL),
                RowState.NORMAL),
            mission.rows[2],
        )
        assertEquals(HudPageWindow(0, 3), mission.page)
        assertNull(cards.cards[1].page)
    }

    @Test
    fun noCardsIsAnEmptyDeckWithNoLiveCard() {
        assertEquals(ServerMessage.Cards(null, emptyList()), HudMessages.parse(Fixtures.read("cards-empty.json")))
    }

    @Test
    fun theLinesParse() {
        assertEquals(
            ServerMessage.Line(HudLine(4127, Speaker.AI, "", "Docking granted at Jameson Memorial, pad 12.")),
            HudMessages.parse(Fixtures.read("line-ai.json")),
        )
        assertEquals(
            ServerMessage.Line(HudLine(4126, Speaker.USER, "CMDR", "request docking")),
            HudMessages.parse(Fixtures.read("line-user.json")),
        )
    }

    @Test
    fun thePingParses() {
        assertEquals(ServerMessage.Ping(1765000000000L), HudMessages.parse(Fixtures.read("ping.json")))
    }

    @Test
    fun theVoiceStateParses() {
        assertEquals(ServerMessage.Voice(VoiceState(pushToTalk = false, asleep = false)),
            HudMessages.parse(Fixtures.read("voice.json")))
        assertEquals(ServerMessage.Voice(VoiceState(pushToTalk = true, asleep = true)),
            HudMessages.parse(Fixtures.read("voice-ptt.json")))
        assertEquals("a mode this app does not know shows no button", ServerMessage.Unknown("hud.voice"),
            HudMessages.parse("""{"version":1,"type":"hud.voice","mode":"telepathy"}"""))
    }

    @Test
    fun theMessagesThisAppSendsAreTheOnesTheProtocolShows() {
        assertSameJson(Fixtures.read("pair.json"), HudMessages.pair("K7Q2-9XFM", "Pixel 7", "1.0.0"))
        assertSameJson(Fixtures.read("hello.json"), HudMessages.hello("b64url-32-random-bytes", "1.0.0"))
        assertSameJson(Fixtures.read("pong.json"), HudMessages.pong(1765000000000L))
        assertSameJson(Fixtures.read("sleep.json"), HudMessages.sleep(true))
        assertSameJson(Fixtures.read("ptt.json"), HudMessages.ptt(true))
    }

    @Test
    fun theDiagnosticsAPhoneSendsAreTheOnesTheProtocolShows() {
        val diagnostics = PhoneDiagnostics(
            model = "Google Pixel 7 Pro", android = "17", sdk = 37, tier = "FULL", shader = true,
            screen = "1440x3120 560dpi", network = listOf("vpn", "wifi"), localNetwork = true,
            address = "192.168.1.20", addressIndex = 1, foundBy = "rediscovered",
            failures = mapOf("BLOCKED" to 3, "LINK_LOST" to 1), failingForS = 42,
        )
        assertSameJson(Fixtures.read("hello-diagnostics.json"),
            HudMessages.hello("b64url-32-random-bytes", "1.0.0", diagnostics))
    }

    @Test
    fun whatANewerPcAddsIsIgnoredNotRefused() {
        val cards = HudMessages.parse(
            """{"version":1,"type":"hud.cards","live":"a","extra":1,"cards":[{"id":"a","title":"T","rows":[
               {"kind":"value","label":"L","value":"V","state":"plasma"},
               {"kind":"hologram","label":"?"}]}]}"""
        ) as ServerMessage.Cards

        assertEquals(listOf(HudRow.Value("L", "V", RowState.NORMAL)), cards.cards[0].rows)
        assertEquals(ServerMessage.Unknown("hud.weather"), HudMessages.parse("""{"version":1,"type":"hud.weather"}"""))
    }

    @Test
    fun textThatIsNotAMessageIsABadMessage() {
        for (text in listOf("not json {", "[1, 2]", """{"version": 1}""", """{"type":"hud.paired"}""")) {
            assertTrue(text, runCatching { HudMessages.parse(text) }.exceptionOrNull() is BadMessage)
        }
    }

    private fun assertSameJson(expected: String, actual: String) {
        assertEquals(Json.parseToJsonElement(expected), Json.parseToJsonElement(actual))
    }
}
