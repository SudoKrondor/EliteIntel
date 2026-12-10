package elite.intel.mobilehud;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import elite.intel.ui.overlay.HudDeck;
import elite.intel.ui.overlay.HudLine;
import elite.intel.ui.overlay.HudObjective;
import elite.intel.ui.overlay.HudOverlayColor;
import elite.intel.ui.overlay.HudPage;
import elite.intel.ui.overlay.HudRow;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Every message is checked against the example file the protocol document shows and the Android app's tests read,
 * so the PC and the phone cannot drift apart without a test failing on one side.
 */
class MobileHudMessagesTest {

    @Test
    void theWelcomeMatchesTheProtocol() {
        assertMatches("welcome.json", MobileHudMessages.welcome("2.0.0000", "DE", "Battlestation"));
    }

    @Test
    void thePairedAnswerMatchesTheProtocol() {
        assertMatches("paired.json", MobileHudMessages.paired("b64url-32-random-bytes"));
    }

    @Test
    void theShippedPaletteMatchesTheProtocol() {
        Map<HudOverlayColor, java.awt.Color> palette = new EnumMap<>(HudOverlayColor.class);
        for (HudOverlayColor role : HudOverlayColor.values()) palette.put(role, role.defaultColor());

        assertMatches("palette.json", MobileHudMessages.palette(palette));
    }

    @Test
    void theStateMatchesTheProtocol() {
        assertMatches("state.json", MobileHudMessages.state(true));
    }

    @Test
    void theCardsMatchTheProtocol() {
        HudObjective mission = new HudObjective("mission", "MASSACRE", "LHS 1234", List.of(
                HudRow.of("TARGET", "Pirates", HudRow.State.NORMAL),
                HudRow.progress("KILLS", 18, 40, HudRow.State.WARN),
                HudRow.track("STACK", "4", List.of(HudRow.State.GOOD, HudRow.State.GOOD, HudRow.State.WARN,
                        HudRow.State.CRITICAL))),
                HudObjective.PRIORITY_STANDING, new HudPage(0));
        HudObjective route = new HudObjective("route", "ROUTE", null,
                List.of(HudRow.of("NEXT", "Shinrarta Dezhra")));

        assertMatches("cards.json", MobileHudMessages.cards(new HudDeck(List.of(mission, route))));
    }

    @Test
    void noCardsIsAnEmptyListWithNoLiveCard() {
        assertMatches("cards-empty.json", MobileHudMessages.cards(HudDeck.NONE));
    }

    @Test
    void aPagedCardSaysWhichRowsTheOverlayShowsNow() {
        List<HudRow> rows = java.util.stream.IntStream.range(0, 19).mapToObj(i -> HudRow.of("R" + i, "")).toList();
        HudObjective card = new HudObjective("bookmarks", "BOOKMARKS", null, rows, 0, new HudPage(2));

        JsonElement json = JsonParser.parseString(MobileHudMessages.cards(new HudDeck(List.of(card))));
        var sent = json.getAsJsonObject().getAsJsonArray("cards").get(0).getAsJsonObject();

        assertEquals(19, sent.getAsJsonArray("rows").size(), "every row, not the page");
        assertEquals(16, sent.getAsJsonObject("page").get("first").getAsInt());
        assertEquals(3, sent.getAsJsonObject("page").get("size").getAsInt(), "what is left on the last page");
    }

    @Test
    void theLinesMatchTheProtocol() {
        assertMatches("line-ai.json", MobileHudMessages.line(
                new HudLine(4127, HudLine.Speaker.AI, "", "Docking granted at Jameson Memorial, pad 12.")));
        assertMatches("line-user.json", MobileHudMessages.line(
                new HudLine(4126, HudLine.Speaker.COMMANDER, "CMDR", "request docking")));
    }

    @Test
    void theVoiceStateMatchesTheProtocol() {
        assertMatches("voice.json", MobileHudMessages.voice(false, false));
        assertMatches("voice-ptt.json", MobileHudMessages.voice(true, true));
    }

    @Test
    void thePingMatchesTheProtocol() {
        assertMatches("ping.json", MobileHudMessages.ping(1765000000000L));
    }

    @Test
    void aLongLineIsCutToFitWithAnEllipsisWithoutSplittingACharacter() {
        String russian = "Стыковка разрешена. ".repeat(60);

        String sent = MobileHudMessages.cut(russian, MobileHudMessages.LINE_TEXT_MAX_BYTES);

        assertTrue(sent.getBytes(StandardCharsets.UTF_8).length <= MobileHudMessages.LINE_TEXT_MAX_BYTES);
        assertTrue(sent.endsWith("…"));
        assertTrue(russian.startsWith(sent.substring(0, sent.length() - 1)), "only whole characters are kept");
        assertEquals("short", MobileHudMessages.cut("short", MobileHudMessages.LINE_TEXT_MAX_BYTES));
    }

    @Test
    void thePhoneMessagesInTheProtocolParse() throws Exception {
        MobileHudMessages.ClientMessage pair = MobileHudMessages.parse(fixture("pair.json"));
        assertEquals(new MobileHudMessages.ClientMessage(1, "hud.pair", "K7Q2-9XFM", null, "Pixel 7",
                "elite-intel-android", "1.0.0", null, null, null), pair);

        MobileHudMessages.ClientMessage hello = MobileHudMessages.parse(fixture("hello.json"));
        assertEquals("hud.hello", hello.type());
        assertEquals("b64url-32-random-bytes", hello.token());

        assertEquals("hud.pong", MobileHudMessages.parse(fixture("pong.json")).type());
        assertEquals(Boolean.TRUE, MobileHudMessages.parse(fixture("sleep.json")).asleep());
        assertEquals(Boolean.TRUE, MobileHudMessages.parse(fixture("ptt.json")).held());
        assertNull(MobileHudMessages.parse("{\"version\": 1, \"type\": \"hud.ptt\", \"held\": \"yes\"}").held(),
                "only a real boolean counts");

        MobileHudMessages.ClientMessage told = MobileHudMessages.parse(fixture("hello-diagnostics.json"));
        assertEquals("Google Pixel 7 Pro", told.diagnostics().get("model").getAsString());
        assertEquals(3, told.diagnostics().getAsJsonObject("failures").get("BLOCKED").getAsInt());
    }

    @Test
    void diagnosticsThatAreNotAShortObjectAreDropped() throws Exception {
        String hello = "{\"version\": 1, \"type\": \"hud.hello\", \"token\": \"t\", \"diagnostics\": ";
        assertNull(MobileHudMessages.parse(hello + "\"text\"}").diagnostics());
        String huge = "{\"model\": \"" + "x".repeat(MobileHudMessages.DIAGNOSTICS_MAX_CHARS) + "\"}";
        assertNull(MobileHudMessages.parse(hello + huge + "}").diagnostics());
        assertEquals("hud.hello", MobileHudMessages.parse(hello + huge + "}").type(), "the hello itself still counts");
    }

    @Test
    void textThatIsNotAMessageIsRefused() {
        assertThrows(MobileHudMessages.BadMessage.class, () -> MobileHudMessages.parse("not json {"));
        assertThrows(MobileHudMessages.BadMessage.class, () -> MobileHudMessages.parse("[1, 2]"));
        assertThrows(MobileHudMessages.BadMessage.class, () -> MobileHudMessages.parse("{\"version\": 1}"));
        assertThrows(MobileHudMessages.BadMessage.class,
                () -> MobileHudMessages.parse("{\"version\": \"one\", \"type\": \"hud.hello\"}"));
    }

    @Test
    void aMessageWithNoVersionParsesAsVersionMinusOneSoTheServerRefusesIt() throws Exception {
        assertEquals(-1, MobileHudMessages.parse("{\"type\": \"hud.hello\"}").version());
        assertNull(MobileHudMessages.parse("{\"type\": \"hud.hello\", \"token\": {}}").token());
    }

    static String fixture(String name) throws IOException {
        String folder = System.getProperty("elite.intel.mobilehud.fixtures");
        assertTrue(folder != null, "the test task names the fixture folder");
        return Files.readString(Path.of(folder, name), StandardCharsets.UTF_8);
    }

    private static void assertMatches(String fixture, String sent) {
        try {
            assertEquals(JsonParser.parseString(fixture(fixture)), JsonParser.parseString(sent),
                    "the message differs from " + fixture + ": " + sent);
        } catch (IOException e) {
            throw new AssertionError("Cannot read " + fixture, e);
        }
    }
}
