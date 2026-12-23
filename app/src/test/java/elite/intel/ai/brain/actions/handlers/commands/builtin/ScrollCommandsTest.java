package elite.intel.ai.brain.actions.handlers.commands.builtin;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import elite.intel.ai.brain.i18n.AiActionAliasTextProvider;
import elite.intel.ai.brain.vega.prompt.ReflexResolver;
import elite.intel.ai.brain.vega.prompt.ReflexResolver.CommandPhrase;
import elite.intel.i18n.Language;
import elite.intel.integration.FrameShiftLink;
import elite.intel.integration.FrameShiftLink.ScrollDirection;
import elite.intel.integration.FrameShiftLink.ScrollResult;
import elite.intel.integration.FrameShiftLink.ShipBuild;
import elite.intel.integration.FrameShiftLinkAccess;
import elite.intel.session.SystemSession;
import elite.intel.ui.overlay.DisplayOnFeed;
import elite.intel.ui.overlay.OverlayOnScreen;
import elite.intel.ui.overlay.ShipBuildsCard;
import elite.intel.util.StringUtls;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;

/** "Scroll down" turns the list on the overlay or a connected phone, or else moves FrameShift's page; naming FrameShift always does. */
class ScrollCommandsTest {

    private final FrameShiftLink link = FrameShiftLinkAccess.newLink();
    private final ScrollFrameShiftPageCommand frameShift = new ScrollFrameShiftPageCommand(link);
    private final ScrollListOrFrameShiftPageCommand plain = new ScrollListOrFrameShiftPageCommand(link);
    private final List<String> asked = new ArrayList<>();

    @BeforeEach
    void english() {
        SystemSession.getInstance().setLanguage(Language.EN);
    }

    @AfterEach
    void closeTheList() {
        ShipBuildsCard.getInstance().show(List.of());
    }

    @Test
    void withNeitherAListNorFrameShiftThereIsNothingToScroll() {
        assertFalse(frameShift.isVisibleForLLM(null));
        assertFalse(plain.isVisibleForLLM(null));
        assertEquals(line("handler.frameshift.offline"), plain.execute(towards("down"), ""));
        register();
        assertTrue(frameShift.isVisibleForLLM(null));
        assertTrue(plain.isVisibleForLLM(null));
    }

    @Test
    void withoutAListAPlainScrollMovesFrameShiftsPage() {
        register();
        assertNull(plain.execute(towards(" Down "), ""), "the page moved; the commander sees it");
        assertEquals(List.of("down"), asked, "a model's stray space or capital is no reason to ask which way");
    }

    @Test
    void aListOnTheOverlayOwnsAPlainScrollAndFrameShiftKeepsItsOwn() {
        register();
        listTwentyBuilds();
        try (OverlayOnScreen ignored = OverlayOnScreen.show()) {
            assertEquals("This is the first page.", plain.execute(towards("up"), ""));
            assertNull(plain.execute(towards("down"), ""));
            assertNull(plain.execute(towards("bottom"), ""));
            assertEquals("This is the last page.", plain.execute(towards("down"), ""));
            assertNull(plain.execute(towards("top"), ""));
            assertEquals("This is the first page.", plain.execute(towards("top"), ""));
            assertEquals(List.of(), asked, "FrameShift was not touched");

            assertNull(frameShift.execute(towards("down"), ""));
            assertEquals(List.of("down"), asked);
        }
    }

    /** FrameShift beside a phone HUD and no overlay: the list on the phone scrolls, and FrameShift when it is named. */
    @Test
    void aListOnAConnectedPhoneOwnsAPlainScrollWithTheOverlayClosed() {
        register();
        listTwentyBuilds();
        try (DisplayOnFeed ignored = DisplayOnFeed.connect()) {
            assertNull(plain.execute(towards("bottom"), ""));
            assertEquals("This is the last page.", plain.execute(towards("down"), ""));
            assertEquals(List.of(), asked, "FrameShift was not touched");
            assertNull(frameShift.execute(towards("down"), ""));
            assertEquals(List.of("down"), asked);
        }
        assertNull(plain.execute(towards("up"), ""), "the phone disconnected, so FrameShift's page scrolls");
        assertEquals(List.of("down", "up"), asked);
    }

    /** The overlay hidden and no phone connected: nobody would see the list turn. */
    @Test
    void aListNoDisplayShowsLeavesTheScrollToFrameShift() {
        listTwentyBuilds();
        assertFalse(plain.isVisibleForLLM(null));
        register();
        assertNull(plain.execute(towards("down"), ""));
        assertEquals(List.of("down"), asked);
    }

    @Test
    void aListAloneCanBeScrolledWithoutFrameShift() {
        listTwentyBuilds();
        try (OverlayOnScreen ignored = OverlayOnScreen.show()) {
            assertTrue(plain.isVisibleForLLM(null));
            assertFalse(frameShift.isVisibleForLLM(null));
            assertNull(plain.execute(towards("down"), ""));
        }
    }

    /** Everything at once: list on the overlay, FrameShift connected with its mirror on, and the game's own panels. */
    @ParameterizedTest
    @CsvSource({
            "scroll down,scroll_list_or_frameshift_page,down",
            "scroll up.,scroll_list_or_frameshift_page,up",
            "scroll to the top,scroll_list_or_frameshift_page,top",
            "scroll frameshift down,scroll_frameshift_page,down",
            "scroll frameshift to the bottom,scroll_frameshift_page,bottom",
            "scroll the list down,next_list_page,",
            "scroll the list to the bottom,scroll_list_or_frameshift_page,bottom",
            "scroll the list to the top,scroll_list_or_frameshift_page,top",
            "next page,next_list_page,",
            "previous page,previous_list_page,",
            "move the overlay to the top,move_hud_overlay_to_screen_section,north",
            "show the mirror,control_frameshift_mirror,show",
            "page forward,cycle_next_page,"})
    void everyPhraseHasOneOwnerWithEverythingOffered(String said, String actionId, String argument) {
        ReflexResolver reflex = new ReflexResolver(() -> List.of(
                phrases(ScrollListOrFrameShiftPageCommand.ID, Set.of("direction")),
                phrases(ScrollFrameShiftPageCommand.ID, Set.of("direction")),
                phrases(NextListPageCommand.ID, Set.of()),
                phrases(PreviousListPageCommand.ID, Set.of()),
                phrases(MoveHudOverlayToScreenSectionCommand.ID, Set.of("direction")),
                phrases(ControlFrameShiftMirrorCommand.ID, Set.of("action")),
                phrases("cycle_next_page", Set.of()),
                phrases("cycle_previous_page", Set.of()),
                phrases("exit_close", Set.of())));
        ReflexResolver.Reflex resolved = reflex.resolve(said).orElseThrow();
        assertEquals(actionId, resolved.actionId());
        assertEquals(argument == null ? Map.of()
                : Map.of(actionId.equals(ControlFrameShiftMirrorCommand.ID) ? "action" : "direction", argument),
                resolved.arguments());
    }

    @ParameterizedTest
    @EnumSource(Language.class)
    void everyLanguageNamesEveryDirection(Language language) {
        for (String id : List.of(ScrollFrameShiftPageCommand.ID, ScrollListOrFrameShiftPageCommand.ID)) {
            String phrases = AiActionAliasTextProvider.getText(language, id);
            for (ScrollDirection direction : ScrollDirection.values()) {
                assertTrue(phrases.contains("{direction:" + direction.wire() + "}"),
                        language + " has no phrase for " + direction + " in " + id);
            }
        }
    }

    @Test
    void aPageThatDidNotMoveSaysWhy() {
        assertEquals(line("handler.frameshift.scroll.atEnd"), spoken(ScrollDirection.DOWN, new ScrollResult.Done(false)));
        assertEquals(line("handler.frameshift.scroll.atEnd"), spoken(ScrollDirection.BOTTOM, new ScrollResult.Done(false)));
        assertEquals(line("handler.frameshift.scroll.atTop"), spoken(ScrollDirection.UP, new ScrollResult.Done(false)));
        assertEquals(line("handler.frameshift.scroll.atTop"), spoken(ScrollDirection.TOP, new ScrollResult.Done(false)));
        assertEquals(line("handler.frameshift.scroll.failed"),
                spoken(ScrollDirection.UP, new ScrollResult.Refused("scroll_failed", "secret words")));
        assertEquals(line("handler.frameshift.timedOut"), spoken(ScrollDirection.UP, new ScrollResult.TimedOut()));
        assertEquals(line("handler.frameshift.scroll.whichWay"), frameShift.execute(towards("sideways"), ""));
        assertEquals(line("handler.frameshift.scroll.whichWay"), plain.execute(null, ""));
    }

    private static String spoken(ScrollDirection direction, ScrollResult result) {
        return ScrollFrameShiftPageCommand.spoken(direction, result);
    }

    private static JsonObject towards(String direction) {
        JsonObject params = new JsonObject();
        params.addProperty("direction", direction);
        return params;
    }

    private static void listTwentyBuilds() {
        ShipBuildsCard.getInstance().show(IntStream.rangeClosed(1, 20)
                .mapToObj(i -> new ShipBuild("b" + i, "Build " + i, "python", null)).toList());
    }

    /** A FrameShift whose page always moves, noting which way it was asked to. */
    private void register() {
        link.onMessage(new FrameShiftLink.Peer() {
            @Override
            public void send(String text) {
                JsonObject message = JsonParser.parseString(text).getAsJsonObject();
                if (!message.has("tool")) return;
                asked.add(message.getAsJsonObject("arguments").get("direction").getAsString());
                link.onMessage(this, """
                        {"version":1,"type":"tool_result","id":"%s","source":"frameshift-command","ok":true,
                         "data":{"moved":true}}""".formatted(message.get("id").getAsString()));
            }
        }, """
                {"version":1,"type":"integration.register","client":"frameshift-command",
                 "pages":[{"id":"settings","label":"Settings"}],"tools":[{"name":"frameshift_scroll"}]}""");
    }

    private static CommandPhrase phrases(String id, Set<String> parameters) {
        return new CommandPhrase(id, AiActionAliasTextProvider.getText(Language.EN, id), parameters);
    }

    private static String line(String key) {
        String text = StringUtls.localizedResponse(key);
        assertNotEquals(key, text, "missing bundle line " + key);
        return text;
    }
}
