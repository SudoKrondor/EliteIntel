package elite.intel.ai.brain.actions.handlers.commands.builtin;

import com.google.gson.JsonObject;
import elite.intel.gameapi.journal.events.dto.RankAndProgressDto;
import elite.intel.i18n.Language;
import elite.intel.integration.FrameShiftLink;
import elite.intel.integration.FrameShiftLink.PowerTarget;
import elite.intel.integration.FrameShiftLink.PowerTargets;
import elite.intel.integration.FrameShiftLink.TargetPriority;
import elite.intel.integration.FrameShiftLinkAccess;
import elite.intel.session.PlayerSession;
import elite.intel.session.SystemSession;
import elite.intel.ui.overlay.EngineersCard;
import elite.intel.ui.overlay.PowerTargetsCard;
import elite.intel.ui.overlay.OverlayOnScreen;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** The Powerplay target commands: what the commander hears, and when each is offered. */
class FrameShiftPowerTargetsTest {

    private static final PowerTarget DIAGUANDRI =
            new PowerTarget("Diaguandri", 670417429889L, TargetPriority.HIGH, null, 18.7);
    private static final PowerTarget SOL = new PowerTarget("Sol", null, TargetPriority.NORMAL, null, null);

    private static PowerTargetsCard.Listed listed(int count, PowerTarget... targets) {
        return new PowerTargetsCard.Listed(new PowerTargets(count, List.of(targets)), "Aisling Duval");
    }

    @BeforeEach
    void english() {
        SystemSession.getInstance().setLanguage(Language.EN);
    }

    @AfterEach
    void empty() {
        PowerTargetsCard.getInstance().show(listed(0));
        EngineersCard.getInstance().show(new EngineersCard.Listed(
                new FrameShiftLink.FoundEngineers("", "", List.of()), null));
    }

    @Test
    void theCommanderHearsHowManyAreOnScreenAndWhenSomeWereLeftOut() {
        assertEquals("2 Powerplay targets are on screen, highest priority first, then nearest. Say navigate to power "
                + "target, and the number.", FrameShiftPowerTargets.spoken(listed(2, DIAGUANDRI, SOL)));
        assertEquals("2 Powerplay targets are on screen, highest priority first, then nearest. Say navigate to power "
                        + "target, and the number. FrameShift has 120, these are the first 2.",
                FrameShiftPowerTargets.spoken(listed(120, DIAGUANDRI, SOL)));
        assertEquals("You have no Powerplay targets saved in FrameShift.",
                FrameShiftPowerTargets.spoken(listed(0)));
    }

    @Test
    void showingIsOfferedOnlyWhileFrameShiftDeclaresTheToolAndTheCommanderIsPledged() {
        FrameShiftLink link = FrameShiftLinkAccess.newLink();
        ShowFrameShiftPowerTargetsCommand show = new ShowFrameShiftPowerTargetsCommand(link);
        link.onMessage(text -> { }, """
                {"version":1,"type":"integration.register","client":"frameshift-command",
                 "pages":[{"id":"powerplay","label":"Powerplay"}],
                 "tools":[{"name":"frameshift_list_power_targets"}]}""");
        PlayerSession session = PlayerSession.getInstance();
        RankAndProgressDto ranks = session.getRankAndProgressDto();
        String pledge = ranks.getPledgedToPower();
        try {
            ranks.setPledgedToPower(RankAndProgressDto.PLEDGE_UNKNOWN);
            session.setRankAndProgressDto(ranks);
            assertFalse(show.isVisibleForLLM(null), "not while the pledge is unknown");
            ranks.setPledgedToPower("Aisling Duval");
            session.setRankAndProgressDto(ranks);
            assertTrue(show.isVisibleForLLM(null));
            assertFalse(new ShowFrameShiftPowerTargetsCommand(FrameShiftLinkAccess.newLink()).isVisibleForLLM(null));
        } finally {
            ranks.setPledgedToPower(pledge);
            session.setRankAndProgressDto(ranks);
        }
    }

    @Test
    void theListCommandsAreOfferedWhileTheListIsHeldOrOnScreenAndStepAsideForAnother() {
        NavigateToPowerTargetCommand navigate = new NavigateToPowerTargetCommand();
        ClosePowerTargetsListCommand close = new ClosePowerTargetsListCommand();
        NextListPageCommand next = new NextListPageCommand();
        assertFalse(navigate.isVisibleForLLM(null));
        assertFalse(close.isVisibleForLLM(null));

        PowerTargetsCard.getInstance().show(listed(2, DIAGUANDRI, SOL));
        assertTrue(navigate.isVisibleForLLM(null));
        try (OverlayOnScreen ignored = OverlayOnScreen.show()) {
            assertTrue(next.isVisibleForLLM(null));
        }
        assertFalse(new NavigateToEngineerCommand().isVisibleForLLM(null));
        assertFalse(new NavigateToLocationBookmarkCommand().isVisibleForLLM(null),
                "the target card on screen owns navigate to number");

        assertNull(close.execute(null, ""));
        try (OverlayOnScreen ignored = OverlayOnScreen.show()) {
            assertFalse(next.isVisibleForLLM(null));
        }
        assertTrue(navigate.isVisibleForLLM(null), "closing keeps the numbers");
        assertTrue(new NavigateToLocationBookmarkCommand().isVisibleForLLM(null));

        EngineersCard.getInstance().show(new EngineersCard.Listed(new FrameShiftLink.FoundEngineers("x", "FSD",
                List.of(new FrameShiftLink.Engineer("Felicity Farseer", "Deciat", null, "Farseer Inc",
                        FrameShiftLink.EngineerAccess.UNLOCKED, 5, 5, 92.4))), null));
        assertFalse(navigate.isVisibleForLLM(null), "the engineer card on screen owns it now");
    }

    @Test
    void aNumberNotOnTheListIsSaidToBeMissingAndTheShipIsThereByAddressOrName() {
        PowerTargetsCard.getInstance().show(listed(2, DIAGUANDRI, SOL));
        JsonObject params = new JsonObject();
        params.addProperty(NavigateToPowerTargetCommand.PARAM_KEY, 7);
        assertEquals("There is no power target number 7.", new NavigateToPowerTargetCommand().execute(params, ""));
        assertEquals("Which target number, Commander?", new NavigateToPowerTargetCommand().execute(null, ""));

        assertTrue(NavigateToPowerTargetCommand.here(DIAGUANDRI, 670417429889L, "Elsewhere"));
        assertFalse(NavigateToPowerTargetCommand.here(DIAGUANDRI, 10477373803L, "Diaguandri"));
        assertTrue(NavigateToPowerTargetCommand.here(SOL, 10477373803L, "sol"), "no address: by name");
        assertFalse(NavigateToPowerTargetCommand.here(SOL, 0, null));
    }
}
