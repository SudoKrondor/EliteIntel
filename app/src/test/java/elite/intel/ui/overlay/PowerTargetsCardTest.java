package elite.intel.ui.overlay;

import elite.intel.i18n.Language;
import elite.intel.integration.FrameShiftLink.PowerTarget;
import elite.intel.integration.FrameShiftLink.PowerTargets;
import elite.intel.integration.FrameShiftLink.TargetPriority;
import elite.intel.integration.FrameShiftLink.TargetType;
import elite.intel.session.SystemSession;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;

/** The commander's Powerplay targets, numbered the way "navigate to power target N" reads them. */
class PowerTargetsCardTest {

    private final AtomicLong clock = new AtomicLong();
    private final PowerTargetsCard card = new PowerTargetsCard(new TemporaryHudCard(clock::get));

    @BeforeEach
    void english() {
        SystemSession.getInstance().setLanguage(Language.EN);
    }

    @AfterEach
    void restore() {
        SystemSession.getInstance().setLanguage(Language.EN);
    }

    @Test
    void eachRowIsTheNumberTheSystemAMarkedPriorityItsPurposeAndDistance() {
        PowerTargetsCard.Listed listed = new PowerTargetsCard.Listed(new PowerTargets(3, List.of(
                new PowerTarget("Diaguandri", 670417429889L, TargetPriority.HIGH, TargetType.ACQUISITION, 18.7),
                new PowerTarget("Sol", null, TargetPriority.NORMAL, null, null),
                new PowerTarget("Lave", null, TargetPriority.LOW, TargetType.DEFENCE, 120.0))), "Aisling Duval");
        HudObjective objective = HudPage.overlayView(PowerTargetsCard.card(listed, 0).orElseThrow());

        assertEquals("POWERPLAY TARGETS", objective.title());
        assertEquals("AISLING DUVAL - PAGE 1 OF 1", objective.subtitle());
        assertEquals("1", objective.rows().getFirst().label());
        assertEquals("Diaguandri  HIGH  ACQUISITION  18.7 LY", objective.rows().getFirst().value());
        assertEquals("Sol", objective.rows().get(1).value());
        assertEquals("Lave  LOW  DEFENCE  120.0 LY", objective.rows().get(2).value());
    }

    @Test
    void numbersPickTargetsAndPagesStopAtBothEnds() {
        card.show(listed(10));

        assertEquals("System 3", card.byNumber(3).orElseThrow().system());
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
        assertFalse(card.hasTargets());

        card.show(listed(3));
        assertTrue(card.isOpen());
        card.close();
        assertFalse(card.isOpen());
        assertTrue(card.byNumber(2).isPresent());
    }

    private static PowerTargetsCard.Listed listed(int count) {
        return new PowerTargetsCard.Listed(new PowerTargets(count, IntStream.rangeClosed(1, count)
                .mapToObj(i -> new PowerTarget("System " + i, null, TargetPriority.NORMAL, null, (double) i))
                .toList()), null);
    }
}
