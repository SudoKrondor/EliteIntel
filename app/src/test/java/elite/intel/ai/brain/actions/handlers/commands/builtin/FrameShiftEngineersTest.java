package elite.intel.ai.brain.actions.handlers.commands.builtin;

import elite.intel.i18n.Language;
import elite.intel.integration.FrameShiftLink;
import elite.intel.integration.FrameShiftLink.Engineer;
import elite.intel.integration.FrameShiftLink.EngineerAccess;
import elite.intel.integration.FrameShiftLink.FoundEngineers;
import elite.intel.integration.FrameShiftLinkAccess;
import elite.intel.session.SystemSession;
import elite.intel.ui.overlay.EngineersCard;
import elite.intel.ui.overlay.OverlayOnScreen;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Finding an engineer through FrameShift: what the commander hears, and when each command is offered. */
class FrameShiftEngineersTest {

    private static final Engineer FARSEER = new Engineer("Felicity Farseer", "Deciat", 6681123623626L, "Farseer Inc",
            EngineerAccess.UNLOCKED, 5, 5, 92.4);
    private static final Engineer BRANDON = new Engineer("Mel Brandon", "Luchtaine", null, "The Brig",
            EngineerAccess.KNOWN, null, 5, 21.7);

    private static EngineersCard.Listed listed(Integer grade, Engineer... engineers) {
        return new EngineersCard.Listed(new FoundEngineers("Int_Hyperdrive_Size5_Class5", "Frame Shift Drive",
                List.of(engineers)), grade);
    }

    @BeforeEach
    void english() {
        SystemSession.getInstance().setLanguage(Language.EN);
    }

    @AfterEach
    void empty() {
        EngineersCard.getInstance().show(listed(null));
    }

    @Test
    void theCommanderHearsHowManyTheNearestUnlockedOneAndHowToPick() {
        assertEquals("2 engineers offer the Frame Shift Drive at grade 5. The nearest one you have unlocked is "
                        + "Felicity Farseer, in Deciat. They are on screen. Say navigate to engineer, and the number.",
                FrameShiftEngineers.spoken(listed(5, FARSEER, BRANDON)));
        assertEquals("2 engineers can work on the Frame Shift Drive. None of them is unlocked yet. The unlock tree "
                        + "in FrameShift shows how. They are on screen. Say navigate to engineer, and the number.",
                FrameShiftEngineers.spoken(listed(null, BRANDON, BRANDON)));
    }

    @Test
    void findingIsOfferedOnlyWhileFrameShiftDeclaresTheTool() {
        FrameShiftLink link = FrameShiftLinkAccess.newLink();
        FindFrameShiftEngineerCommand find = new FindFrameShiftEngineerCommand(link);
        assertFalse(find.isVisibleForLLM(null));
        link.onMessage(text -> { }, """
                {"version":1,"type":"integration.register","client":"frameshift-command",
                 "pages":[{"id":"engineering","label":"Engineering"}],
                 "tools":[{"name":"frameshift_find_engineer"}]}""");
        assertTrue(find.isVisibleForLLM(null));
    }

    @Test
    void theListCommandsAreOfferedWhileTheListIsHeldOrOnScreen() {
        NavigateToEngineerCommand navigate = new NavigateToEngineerCommand();
        CloseEngineersListCommand close = new CloseEngineersListCommand();
        NextListPageCommand next = new NextListPageCommand();
        assertFalse(navigate.isVisibleForLLM(null));
        assertFalse(close.isVisibleForLLM(null));

        EngineersCard.getInstance().show(listed(5, FARSEER, BRANDON));
        assertTrue(navigate.isVisibleForLLM(null));
        assertTrue(close.isVisibleForLLM(null));
        try (OverlayOnScreen ignored = OverlayOnScreen.show()) {
            assertTrue(next.isVisibleForLLM(null));
        }
        assertFalse(new NavigateToLocationBookmarkCommand().isVisibleForLLM(null),
                "the engineer card on screen owns navigate to number");
        assertFalse(new NavigateToHgeCandidateCommand().isVisibleForLLM(null));

        assertNull(close.execute(null, ""));
        try (OverlayOnScreen ignored = OverlayOnScreen.show()) {
            assertFalse(next.isVisibleForLLM(null));
        }
        assertTrue(navigate.isVisibleForLLM(null), "closing keeps the numbers");
        assertTrue(new NavigateToLocationBookmarkCommand().isVisibleForLLM(null));
    }

    @Test
    void aNumberNotOnTheListIsSaidToBeMissing() {
        EngineersCard.getInstance().show(listed(5, FARSEER, BRANDON));
        com.google.gson.JsonObject params = new com.google.gson.JsonObject();
        params.addProperty(NavigateToEngineerCommand.PARAM_KEY, 7);
        assertEquals("There is no engineer number 7.", new NavigateToEngineerCommand().execute(params, ""));
        assertEquals("Which engineer number, Commander?", new NavigateToEngineerCommand().execute(null, ""));
    }
}
