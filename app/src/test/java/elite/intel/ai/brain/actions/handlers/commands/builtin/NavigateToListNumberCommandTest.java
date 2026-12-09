package elite.intel.ai.brain.actions.handlers.commands.builtin;

import com.google.gson.JsonObject;
import elite.intel.i18n.Language;
import elite.intel.integration.FrameShiftLink.Engineer;
import elite.intel.integration.FrameShiftLink.EngineerAccess;
import elite.intel.integration.FrameShiftLink.FoundEngineers;
import elite.intel.integration.FrameShiftLink.PowerTarget;
import elite.intel.integration.FrameShiftLink.PowerTargets;
import elite.intel.integration.FrameShiftLink.TargetPriority;
import elite.intel.session.SystemSession;
import elite.intel.ui.overlay.EngineersCard;
import elite.intel.ui.overlay.NumberedCards;
import elite.intel.ui.overlay.PowerTargetsCard;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** "Navigate to number N" goes to that number on whichever numbered list is on screen. */
class NavigateToListNumberCommandTest {

    private final NavigateToListNumberCommand command = new NavigateToListNumberCommand();

    private static JsonObject number(int n) {
        JsonObject params = new JsonObject();
        params.addProperty(NavigateToListNumberCommand.PARAM_KEY, n);
        return params;
    }

    @BeforeEach
    void english() {
        SystemSession.getInstance().setLanguage(Language.EN);
    }

    @AfterEach
    void empty() {
        PowerTargetsCard.getInstance().show(new PowerTargetsCard.Listed(new PowerTargets(0, List.of()), null));
        EngineersCard.getInstance().show(new EngineersCard.Listed(
                new FoundEngineers("Int_Hyperdrive_Size5_Class5", "Frame Shift Drive", List.of()), null));
    }

    @Test
    void withNoNumberedListOnScreenABareNumberIsNotOffered() {
        assertFalse(command.isVisibleForLLM(null));
        assertEquals("There is no list on screen.", command.execute(number(1), ""));
    }

    @Test
    void theNumberGoesToTheListOnScreen() {
        PowerTargetsCard.getInstance().show(new PowerTargetsCard.Listed(new PowerTargets(1,
                List.of(new PowerTarget("Sol", null, TargetPriority.NORMAL, null, null))), null));
        assertTrue(command.isVisibleForLLM(null));
        assertEquals(NumberedCards.Navigable.POWER_TARGETS, NumberedCards.navigableOnScreen().orElseThrow());
        assertEquals("There is no power target number 7.", command.execute(number(7), ""));

        EngineersCard.getInstance().show(new EngineersCard.Listed(new FoundEngineers("Int_Hyperdrive_Size5_Class5",
                "Frame Shift Drive", List.of(new Engineer("Felicity Farseer", "Deciat", 6681123623626L, "Farseer Inc",
                EngineerAccess.UNLOCKED, 5, 5, 92.4))), 5));
        assertEquals(NumberedCards.Navigable.ENGINEERS, NumberedCards.navigableOnScreen().orElseThrow(),
                "one numbered list on screen at a time");
        assertEquals("There is no engineer number 7.", command.execute(number(7), ""));
    }
}
