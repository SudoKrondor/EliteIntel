package elite.intel.ai.brain.actions.handlers.commands.builtin;

import elite.intel.integration.FrameShiftLink;
import elite.intel.integration.FrameShiftLink.HudResult;
import elite.intel.integration.FrameShiftLinkAccess;
import elite.intel.util.StringUtls;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class FrameShiftTacticalHudTest {

    private final FrameShiftLink link = FrameShiftLinkAccess.newLink();

    @Test
    void bothCommandsAreHiddenUntilFrameShiftDeclaresTheSwitch() {
        var hide = new HideFrameShiftHudCommand(link);
        var show = new ShowFrameShiftHudCommand(link);
        assertFalse(hide.isVisibleForLLM(null));
        assertFalse(show.isVisibleForLLM(null));

        link.onMessage(text -> { }, """
                {"version":1,"type":"integration.register","client":"frameshift-command",
                 "pages":[{"id":"settings","label":"Settings"}]}""");
        assertFalse(hide.isVisibleForLLM(null), "connected is not enough: the switch must be declared");

        link.onMessage(text -> { }, """
                {"version":1,"type":"integration.register","client":"frameshift-command",
                 "pages":[{"id":"settings","label":"Settings"}],"tools":[{"name":"frameshift_tactical_hud"}]}""");
        assertTrue(hide.isVisibleForLLM(null));
        assertTrue(show.isVisibleForLLM(null));
        assertTrue(hide.needsGameInFocus());
        assertTrue(hide.parameters().isEmpty());
    }

    @Test
    void theHudsOwnStatePicksTheSentence() {
        assertEquals(line("handler.frameshift.hud.off"), FrameShiftTacticalHud.spoken(new HudResult.Switched(false, false)));
        assertEquals(line("handler.frameshift.hud.on"), FrameShiftTacticalHud.spoken(new HudResult.Switched(true, true)));
        assertEquals(line("handler.frameshift.hud.onWhenAllowed"),
                FrameShiftTacticalHud.spoken(new HudResult.Switched(true, false)));
    }

    @Test
    void refusalsAreSpokenByCodeNeverByFrameShiftsWords() {
        assertEquals(line("handler.frameshift.hud.notReady"),
                FrameShiftTacticalHud.spoken(new HudResult.Refused("not_ready", "secret words")));
        assertEquals(line("handler.frameshift.hud.emergencyHidden"),
                FrameShiftTacticalHud.spoken(new HudResult.Refused("emergency_hidden", "secret words")));
        String other = FrameShiftTacticalHud.spoken(new HudResult.Refused("hud_failed", "secret words"));
        assertEquals(line("handler.frameshift.hud.refused"), other);
        assertFalse(other.contains("secret"));
        assertEquals(line("handler.frameshift.hud.refused"), FrameShiftTacticalHud.spoken(new HudResult.Refused(null, null)));
    }

    @Test
    void offlineAndSilenceSayWhy() {
        assertEquals(line("handler.frameshift.offline"), FrameShiftTacticalHud.spoken(new HudResult.Offline()));
        assertEquals(line("handler.frameshift.timedOut"), FrameShiftTacticalHud.spoken(new HudResult.TimedOut()));
        assertEquals(line("handler.frameshift.offline"), new HideFrameShiftHudCommand(link).execute(null, ""));
    }

    private static String line(String key) {
        String text = StringUtls.localizedResponse(key);
        assertNotNull(text);
        assertFalse(text.isBlank());
        assertNotEquals(key, text, "missing bundle line " + key);
        return text;
    }
}
