package elite.intel.ai.brain.actions.handlers.commands.builtin;

import elite.intel.i18n.Language;
import elite.intel.integration.FrameShiftLink.PowerTarget;
import elite.intel.integration.FrameShiftLink.PowerTargets;
import elite.intel.integration.FrameShiftLink.ShipBuild;
import elite.intel.integration.FrameShiftLink.TargetPriority;
import elite.intel.session.SystemSession;
import elite.intel.ui.overlay.DisplayOnFeed;
import elite.intel.ui.overlay.NumberedCards;
import elite.intel.ui.overlay.OverlayOnScreen;
import elite.intel.ui.overlay.PowerTargetsCard;
import elite.intel.ui.overlay.ShipBuildsCard;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;

/** One "next page" and "previous page" for every numbered list: they turn whichever one is on screen. */
class ListPageCommandsTest {

    private final NextListPageCommand next = new NextListPageCommand();
    private final PreviousListPageCommand previous = new PreviousListPageCommand();
    private OverlayOnScreen overlay;

    @BeforeEach
    void english() {
        SystemSession.getInstance().setLanguage(Language.EN);
        overlay = OverlayOnScreen.show();
    }

    @AfterEach
    void empty() {
        overlay.close();
        PowerTargetsCard.getInstance().show(new PowerTargetsCard.Listed(new PowerTargets(0, List.of()), null));
        ShipBuildsCard.getInstance().show(List.of());
    }

    @Test
    void withNoListOnScreenThereIsNoPageToTurn() {
        assertFalse(next.isVisibleForLLM(null));
        assertFalse(previous.isVisibleForLLM(null));
        assertEquals(NumberedCards.Turn.NO_LIST, NumberedCards.turn(true));
        assertEquals("There is no list on screen.", next.execute(null, ""));
    }

    @Test
    void theListOnScreenIsTurnedWhicheverItIs() {
        PowerTargetsCard.getInstance().show(new PowerTargetsCard.Listed(new PowerTargets(10,
                IntStream.rangeClosed(1, 10)
                        .mapToObj(i -> new PowerTarget("System " + i, null, TargetPriority.NORMAL, null, null))
                        .toList()), null));
        assertTrue(next.isVisibleForLLM(null));
        assertEquals("This is the first page.", previous.execute(null, ""));
        assertNull(next.execute(null, ""), "the page turned; the card is the answer");
        assertEquals("This is the last page.", next.execute(null, ""));

        ShipBuildsCard.getInstance().show(IntStream.rangeClosed(1, 10)
                .mapToObj(i -> new ShipBuild("b" + i, "Build " + i, "python", null)).toList());
        assertFalse(PowerTargetsCard.getInstance().isOpen(), "one numbered list on screen at a time");
        assertNull(next.execute(null, ""), "the builds list turns now");
        assertNull(previous.execute(null, ""));
    }

    /** With the overlay closed a connected phone still follows the page; with neither, nobody would see it turn. */
    @Test
    void aListNoDisplayShowsHasNoPageToTurn() {
        ShipBuildsCard.getInstance().show(List.of(new ShipBuild("b1", "Build 1", "python", null)));
        assertTrue(next.isVisibleForLLM(null));
        overlay.close();
        assertFalse(next.isVisibleForLLM(null));
        assertFalse(previous.isVisibleForLLM(null));
        try (DisplayOnFeed ignored = DisplayOnFeed.connect()) {
            assertTrue(next.isVisibleForLLM(null));
            assertTrue(previous.isVisibleForLLM(null));
        }
        assertFalse(next.isVisibleForLLM(null), "the phone disconnected");
    }
}
