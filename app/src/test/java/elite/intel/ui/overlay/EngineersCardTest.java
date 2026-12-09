package elite.intel.ui.overlay;

import elite.intel.i18n.Language;
import elite.intel.integration.FrameShiftLink.Engineer;
import elite.intel.integration.FrameShiftLink.EngineerAccess;
import elite.intel.integration.FrameShiftLink.FoundEngineers;
import elite.intel.session.SystemSession;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The engineers FrameShift found for a module, numbered the way "navigate to engineer N" reads them.
 */
class EngineersCardTest {

    private final AtomicLong clock = new AtomicLong();
    private final EngineersCard card = new EngineersCard(new TemporaryHudCard(clock::get));

    @BeforeEach
    void english() {
        SystemSession.getInstance().setLanguage(Language.EN);
    }

    @AfterEach
    void restore() {
        SystemSession.getInstance().setLanguage(Language.EN);
    }

    @Test
    void eachRowIsTheNumberTheEngineerTheirGradeSystemAndDistanceAndLockedWhenLocked() {
        EngineersCard.Listed listed = new EngineersCard.Listed(new FoundEngineers("Int_Hyperdrive_Size5_Class5",
                "Frame Shift Drive", List.of(
                engineer("Felicity Farseer", EngineerAccess.UNLOCKED, 92.4),
                engineer("Mel Brandon", EngineerAccess.KNOWN, null))), 5);
        HudObjective objective = HudPage.overlayView(EngineersCard.card(listed, 0).orElseThrow());

        assertEquals("ENGINEERS", objective.title());
        assertEquals("FRAME SHIFT DRIVE G5 - PAGE 1 OF 1", objective.subtitle());
        assertEquals("1", objective.rows().getFirst().label());
        assertEquals("Felicity Farseer  G5  Deciat  92.4 LY", objective.rows().getFirst().value());
        assertEquals("Mel Brandon  G5  Deciat  LOCKED", objective.rows().get(1).value());
    }

    @Test
    void numbersPickEngineersAndPagesStopAtBothEnds() {
        card.show(listed(10));

        assertEquals("Engineer 3", card.byNumber(3).orElseThrow().name());
        assertTrue(card.byNumber(0).isEmpty());
        assertTrue(card.byNumber(11).isEmpty());
        assertFalse(card.previousPage());
        assertTrue(card.nextPage());
        assertFalse(card.nextPage());
    }

    @Test
    void anEmptyListShowsNothingAndClosingKeepsTheNumbers() {
        card.show(listed(0));
        assertFalse(card.isOpen());
        assertFalse(card.hasEngineers());

        card.show(listed(3));
        assertTrue(card.isOpen());
        card.close();
        assertFalse(card.isOpen());
        assertTrue(card.byNumber(2).isPresent());
    }

    private static EngineersCard.Listed listed(int count) {
        return new EngineersCard.Listed(new FoundEngineers("Int_Hyperdrive_Size5_Class5", "Frame Shift Drive",
                IntStream.rangeClosed(1, count)
                        .mapToObj(i -> engineer("Engineer " + i, EngineerAccess.UNLOCKED, (double) i))
                        .toList()), null);
    }

    private static Engineer engineer(String name, EngineerAccess access, Double distance) {
        return new Engineer(name, "Deciat", 6681123623626L, "Farseer Inc", access, null, 5, distance);
    }
}
