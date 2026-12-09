package elite.intel.ai.brain.actions.handlers.commands.builtin;

import elite.intel.db.util.Database;
import elite.intel.i18n.Language;
import elite.intel.integration.FrameShiftLink;
import elite.intel.integration.FrameShiftLink.AlertDestination;
import elite.intel.integration.FrameShiftLinkAccess;
import elite.intel.session.SystemSession;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** "Take me there" after a FrameShift market alert: when it is offered, and where the ship already is. */
class NavigateToFrameShiftDestinationCommandTest {

    private final FrameShiftLink link = FrameShiftLinkAccess.newLink();
    private final FrameShiftLink.Peer peer = text -> { };
    private final NavigateToFrameShiftDestinationCommand command = new NavigateToFrameShiftDestinationCommand(link);

    @BeforeEach
    void english() {
        SystemSession.getInstance().setLanguage(Language.EN);
        link.onMessage(peer, """
                {"version":1,"type":"integration.register","client":"frameshift-command",
                 "pages":[{"id":"market-alerts","label":"Market Alerts"}]}""");
    }

    private void alert(String fid) {
        link.onMessage(peer, """
                {"version":1,"type":"alert_destination","source":"frameshift-command",
                 "fid":"%s","system":"Diaguandri","address":"670417429889"}""".formatted(fid));
    }

    @Test
    void offeredOnlyWhileTheCommanderPlayingHasADestinationHeld() {
        assertFalse(command.isVisibleForLLM(null));
        assertEquals("There is no FrameShift alert to go to.", command.execute(null, ""));

        alert("Someone" + Database.currentCommander());
        assertFalse(command.isVisibleForLLM(null), "another game account's alert is not ours to fly to");

        alert(Database.currentCommander());
        assertTrue(command.isVisibleForLLM(null));
    }

    @Test
    void theShipIsThereByAddressOrByNameBeforeAnyAddressIsKnown() {
        AlertDestination diaguandri = new AlertDestination("F1", "Diaguandri", 670417429889L);
        assertTrue(NavigateToFrameShiftDestinationCommand.alreadyThere(diaguandri, 670417429889L, "Somewhere"));
        assertFalse(NavigateToFrameShiftDestinationCommand.alreadyThere(diaguandri, 10477373803L, "Diaguandri"),
                "an address known settles it");
        assertTrue(NavigateToFrameShiftDestinationCommand.alreadyThere(diaguandri, 0, "diaguandri"));
        assertFalse(NavigateToFrameShiftDestinationCommand.alreadyThere(diaguandri, 0, null));
    }
}
