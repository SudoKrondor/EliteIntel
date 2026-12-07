package elite.intel.ui.overlay;

import elite.intel.ui.event.AiResponseLogEvent;
import org.junit.jupiter.api.Test;

import java.util.List;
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
        assertEquals(new HudLine(HudLine.Speaker.COMMANDER, "CMDR Krait", "request docking"),
                feed(List.of()).commanderLine("request docking").orElseThrow());
    }

    @Test
    void theAiSpeaksAsTheShip() {
        assertEquals(new HudLine(HudLine.Speaker.AI, "Nomad", "Docking granted."),
                feed(List.of()).aiLine("Docking granted.", null).orElseThrow());
    }

    @Test
    void radioTrafficIsNeverShown() {
        assertTrue(feed(List.of()).aiLine("Welcome to Jameson Memorial.", "Jameson Memorial traffic control").isEmpty());
    }

    @Test
    void blankLinesAreNotShown() {
        HudFeed feed = feed(List.of());

        assertTrue(feed.commanderLine("  ").isEmpty());
        assertTrue(feed.commanderLine(null).isEmpty());
        assertTrue(feed.aiLine("", null).isEmpty());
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

    private static HudFeed feed(List<HudObjectiveSource> sources) {
        return new HudFeed(sources, Optional::empty, () -> "CMDR Krait", () -> "Nomad");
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
