package elite.intel.ui.overlay;

import elite.intel.crew.CrewStation;
import elite.intel.ui.event.AiResponseLogEvent;
import elite.intel.ui.i18n.CrewStationLabel;
import org.junit.jupiter.api.Test;

import java.awt.Color;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The feed every HUD display draws from: all the cards with the live one first, and the conversation without the
 * radio.
 */
class HudFeedTest {

    // -- ranking ---------------------------------------------------------------

    @Test
    void theCardsAreRankedHighestPriorityFirst() {
        HudDeck cards = HudFeed.rank(Optional.empty(), List.of(
                source(card("exobiology", HudObjective.PRIORITY_AMBIENT)),
                source(card("massacre", HudObjective.PRIORITY_SPECIALISED)),
                source(card("mission", HudObjective.PRIORITY_STANDING))));

        assertEquals(List.of("massacre", "mission", "exobiology"), ids(cards));
        assertEquals("massacre", cards.live().orElseThrow().id());
    }

    @Test
    void equalPrioritiesKeepTheOrderOfTheSources() {
        HudDeck cards = HudFeed.rank(Optional.empty(), List.of(
                source(card("discovery", HudObjective.PRIORITY_AMBIENT)),
                source(card("exobiology", HudObjective.PRIORITY_AMBIENT))));

        assertEquals(List.of("discovery", "exobiology"), ids(cards));
    }

    @Test
    void aCardCalledUpByVoiceIsLiveAndComesFirst() {
        HudDeck cards = HudFeed.rank(Optional.of(card("bookmarks", HudObjective.PRIORITY_ACTIVE)), List.of(
                source(card("mission", HudObjective.PRIORITY_STANDING))));

        assertEquals(List.of("bookmarks", "mission"), ids(cards));
        assertEquals("bookmarks", cards.live().orElseThrow().id());
    }

    @Test
    void sourcesWithNothingToShowAreLeftOut() {
        HudDeck cards = HudFeed.rank(Optional.empty(), List.of(source(null), source(null)));

        assertEquals(HudDeck.NONE, cards);
        assertTrue(cards.live().isEmpty());
    }

    // -- conversation ----------------------------------------------------------

    @Test
    void theCommandersLineIsLabelledWithTheirName() {
        HudLine line = feed(List.of()).commanderLine("request docking").orElseThrow();

        assertEquals(HudLine.Speaker.COMMANDER, line.speaker());
        assertEquals("CMDR Krait", line.name());
        assertEquals("request docking", line.text());
    }

    @Test
    void theAiSpeaksAsTheShip() {
        HudLine line = feed(List.of()).aiLine("Docking granted.", null, CrewStation.VEGA).orElseThrow();

        assertEquals(HudLine.Speaker.AI, line.speaker());
        assertEquals("Nomad", line.name());
    }

    @Test
    void aCrewOfficerIsLabelledWithItsRole() {
        HudFeed feed = feed(List.of());

        feed.onAiResponse(new AiResponseLogEvent("Three biological signals.", null, CrewStation.SCIENCE));

        HudLine line = feed.recentLines().getLast();
        assertEquals(HudLine.Speaker.AI, line.speaker(), "an officer is coloured as the ship's AI");
        assertEquals(CrewStationLabel.of(CrewStation.SCIENCE), line.name());
        assertNotEquals("Nomad", line.name());
    }

    @Test
    void radioTrafficIsNeverShown() {
        assertTrue(feed(List.of()).aiLine("Welcome to Jameson Memorial.", "Jameson Memorial traffic control", CrewStation.VEGA).isEmpty());
    }

    @Test
    void blankLinesAreNotShown() {
        HudFeed feed = feed(List.of());

        assertTrue(feed.commanderLine("  ").isEmpty());
        assertTrue(feed.commanderLine(null).isEmpty());
        assertTrue(feed.aiLine("", null, CrewStation.VEGA).isEmpty());
    }

    // -- delivery --------------------------------------------------------------

    @Test
    void aDisplayGetsTheCardsAtOnceThenOnlyChanges() throws InterruptedException {
        AtomicReference<HudObjective> mission = new AtomicReference<>(card("mission", HudObjective.PRIORITY_STANDING));
        HudObjectiveSource missions = () -> Optional.ofNullable(mission.get());
        HudFeed feed = feed(List.of(missions));
        Recorder first = new Recorder();
        Recorder second = new Recorder();
        try {
            feed.subscribe(first);
            assertEquals(List.of("mission"), ids(first.nextCards()), "a display that has just opened is not left empty");

            feed.subscribe(second);
            assertEquals(List.of("mission"), ids(second.nextCards()),
                    "a second display gets the cards as they stand, though nothing changed");
            assertNull(first.cards.poll(1500, TimeUnit.MILLISECONDS), "nothing changed, so nothing is sent again");

            mission.set(null);
            assertEquals(HudDeck.NONE, first.nextCards());
            assertEquals(HudDeck.NONE, second.nextCards());
        } finally {
            feed.unsubscribe(first);
            feed.unsubscribe(second);
        }
    }

    @Test
    void theFeedKnowsWhetherAnyDisplayIsShowingItsCards() {
        HudFeed feed = feed(List.of());
        Recorder overlay = new Recorder();
        Recorder phone = new Recorder();
        assertFalse(feed.hasDisplays());
        try {
            feed.subscribe(phone);
            assertTrue(feed.hasDisplays(), "a connected phone alone is a display, so a list card is worth opening");
            feed.subscribe(overlay);
            feed.unsubscribe(phone);
            assertTrue(feed.hasDisplays());
        } finally {
            feed.unsubscribe(overlay);
            feed.unsubscribe(phone);
        }
        assertFalse(feed.hasDisplays());
    }

    @Test
    void linesReachEveryDisplayButRadioReachesNone() throws InterruptedException {
        HudFeed feed = feed(List.of());
        Recorder display = new Recorder();
        try {
            feed.subscribe(display);
            feed.onAiResponse(new AiResponseLogEvent("Welcome to Jameson Memorial.", "Jameson Memorial traffic control"));
            feed.onAiResponse(new AiResponseLogEvent("Docking granted."));

            assertEquals("Docking granted.", display.lines.poll(2, TimeUnit.SECONDS).text());
            assertTrue(display.lines.isEmpty());
        } finally {
            feed.unsubscribe(display);
        }
    }

    @Test
    void aDisplayThatLeftHearsNothingMore() throws InterruptedException {
        HudFeed feed = feed(List.of());
        Recorder display = new Recorder();
        feed.subscribe(display);
        display.nextCards();
        feed.unsubscribe(display);

        feed.onAiResponse(new AiResponseLogEvent("Docking granted."));

        assertTrue(display.lines.isEmpty());
    }

    @Test
    void aDisplayThatOpensLateGetsTheLastFewLinesWithRisingIds() {
        HudFeed feed = feed(List.of());
        Recorder display = new Recorder();
        try {
            feed.subscribe(display);
            for (int i = 1; i <= HudFeed.RECENT_LINES + 2; i++) feed.onAiResponse(new AiResponseLogEvent("Line " + i));
        } finally {
            feed.unsubscribe(display);
        }

        List<HudLine> recent = feed.recentLines();
        assertEquals(HudFeed.RECENT_LINES, recent.size());
        assertEquals("Line 3", recent.getFirst().text(), "the oldest lines make room");
        assertEquals("Line " + (HudFeed.RECENT_LINES + 2), recent.getLast().text());
        assertTrue(recent.getFirst().id() < recent.getLast().id());
    }

    @Test
    void thePaletteNamesEveryRoleAndFollowsTheCommandersChanges() throws InterruptedException {
        HudFeed feed = new HudFeed(List.of(), Optional::empty, () -> "", () -> "",
                () -> Map.of(HudOverlayColor.AI, new Color(0x102030)));
        assertEquals(new Color(0x102030), feed.palette().get(HudOverlayColor.AI), "the stored choice");
        assertEquals(HudOverlayColor.PRIMARY.defaultColor(), feed.palette().get(HudOverlayColor.PRIMARY),
                "the shipped colour where there is no choice");

        Recorder display = new Recorder();
        try {
            feed.subscribe(display);
            feed.publishPalette(Map.of(HudOverlayColor.PRIMARY, Color.WHITE));
        } finally {
            feed.unsubscribe(display);
        }

        Map<HudOverlayColor, Color> told = display.palettes.poll(2, TimeUnit.SECONDS);
        assertNotNull(told);
        assertEquals(HudOverlayColor.values().length, told.size());
        assertEquals(Color.WHITE, told.get(HudOverlayColor.PRIMARY));
        assertEquals(HudOverlayColor.AI.defaultColor(), told.get(HudOverlayColor.AI), "a reset role is back to its default");
        assertEquals(told, feed.palette());
    }

    private static HudFeed feed(List<HudObjectiveSource> sources) {
        return new HudFeed(sources, Optional::empty, () -> "CMDR Krait", () -> "Nomad", Map::of);
    }

    private static HudObjectiveSource source(HudObjective objective) {
        return () -> Optional.ofNullable(objective);
    }

    private static HudObjective card(String id, int priority) {
        return new HudObjective(id, id.toUpperCase(), null, List.of(), priority);
    }

    private static List<String> ids(HudDeck cards) {
        return cards.cards().stream().map(HudObjective::id).toList();
    }

    private static final class Recorder implements HudFeed.Listener {
        final BlockingQueue<HudDeck> cards = new LinkedBlockingQueue<>();
        final BlockingQueue<HudLine> lines = new LinkedBlockingQueue<>();
        final BlockingQueue<Map<HudOverlayColor, Color>> palettes = new LinkedBlockingQueue<>();

        @Override
        public void paletteChanged(Map<HudOverlayColor, Color> palette) {
            palettes.add(palette);
        }

        @Override
        public void cardsChanged(HudDeck delivered) {
            cards.add(delivered);
        }

        @Override
        public void lineSaid(HudLine line) {
            lines.add(line);
        }

        HudDeck nextCards() throws InterruptedException {
            HudDeck next = cards.poll(3, TimeUnit.SECONDS);
            assertNotNull(next, "no cards arrived");
            return next;
        }
    }
}
