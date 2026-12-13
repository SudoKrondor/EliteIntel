package elite.intel.ai.brain.actions.handlers.commands.builtin;

import com.google.gson.JsonObject;
import elite.intel.ai.brain.actions.ActionParameterSpec;
import elite.intel.integration.FrameShiftLink;
import elite.intel.integration.FrameShiftLink.HudLayout;
import elite.intel.integration.FrameShiftLink.HudLayoutResult;
import elite.intel.integration.FrameShiftLinkAccess;
import elite.intel.util.StringUtls;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class FrameShiftHudLayoutsTest {

    private final FrameShiftLink link = FrameShiftLinkAccess.newLink();

    @Test
    void bothCommandsAreHiddenUntilFrameShiftDeclaresTheLayouts() {
        var set = new SetFrameShiftHudLayoutCommand(link);
        var minute = new ShowFrameShiftHudLayoutForAMinuteCommand(link);
        assertFalse(set.isVisibleForLLM(null));
        assertFalse(minute.isVisibleForLLM(null));

        link.onMessage(text -> { }, """
                {"version":1,"type":"integration.register","client":"frameshift-command",
                 "pages":[{"id":"settings","label":"Settings"}],"tools":[{"name":"frameshift_tactical_hud"}]}""");
        assertFalse(set.isVisibleForLLM(null), "the on/off switch alone does not offer layouts");

        link.onMessage(text -> { }, """
                {"version":1,"type":"integration.register","client":"frameshift-command",
                 "pages":[{"id":"settings","label":"Settings"}],"tools":[{"name":"frameshift_set_hud_mode"}]}""");
        assertTrue(set.isVisibleForLLM(null));
        assertTrue(minute.isVisibleForLLM(null));
        assertTrue(set.needsGameInFocus());
    }

    @Test
    void onlyASavedLayoutCanBeAutomatic() {
        ActionParameterSpec saved = new SetFrameShiftHudLayoutCommand(link).parameters().getFirst();
        ActionParameterSpec minute = new ShowFrameShiftHudLayoutForAMinuteCommand(link).parameters().getFirst();

        assertEquals(List.of("automatic", "mining", "exobiology", "combat", "notifications", "minimal"),
                saved.getEnumValues());
        assertEquals(List.of("mining", "exobiology", "combat", "notifications", "minimal"), minute.getEnumValues());
        assertTrue(saved.isRequired());
        assertTrue(minute.isRequired());
    }

    @Test
    void aLayoutTheModelMadeUpIsNotSent() {
        JsonObject params = new JsonObject();
        params.addProperty("layout", "exploration");
        assertEquals(line("handler.frameshift.hudLayout.unknown"),
                new SetFrameShiftHudLayoutCommand(link).execute(params, ""));

        params.addProperty("layout", "automatic");
        assertEquals(line("handler.frameshift.hudLayout.unknown"),
                new ShowFrameShiftHudLayoutForAMinuteCommand(link).execute(params, ""));
        assertEquals(line("handler.frameshift.hudLayout.unknown"),
                new ShowFrameShiftHudLayoutForAMinuteCommand(link).execute(null, ""));
    }

    @Test
    void aVisibleSavedLayoutIsSaidByName() {
        assertEquals(line("handler.frameshift.hudLayout.saved", name("mining")),
                spoken(selected(true, HudLayout.MINING, null), false));
    }

    @Test
    void automaticIsSaidAsAutomatic() {
        assertEquals(line("handler.frameshift.hudLayout.automatic"),
                spoken(selected(true, HudLayout.AUTOMATIC, null), false));
    }

    @Test
    void aLayoutForAMinuteIsSaidAsTheOverrideNotTheSavedOne() {
        assertEquals(line("handler.frameshift.hudLayout.forAMinute", name("combat")),
                spoken(selected(true, HudLayout.AUTOMATIC, HudLayout.COMBAT), true));
    }

    @Test
    void aHiddenHudIsSelectedButSaidToBeHidden() {
        assertEquals(line("handler.frameshift.hudLayout.saved", name("exobiology")) + " "
                        + line("handler.frameshift.hudLayout.hidden"),
                spoken(selected(false, HudLayout.EXOBIOLOGY, null), false));
    }

    @Test
    void anUnknownVisibilityIsNotClaimed() {
        assertEquals(line("handler.frameshift.hudLayout.automatic") + " "
                        + line("handler.frameshift.hudLayout.visibilityUnknown"),
                spoken(selected(null, HudLayout.AUTOMATIC, null), false));
    }

    @Test
    void theRefusalsTheCommanderCanFixHaveTheirOwnLine() {
        assertEquals(line("handler.frameshift.hudLayout.hudOff"),
                spoken(new HudLayoutResult.Refused("hud_disabled", "Enable the FrameShift HUD."), true));
        assertEquals(line("handler.frameshift.hudLayout.notLive"),
                spoken(new HudLayoutResult.Refused("not_ready", "A temporary layout requires a live game session."), true));
        assertEquals(line("handler.frameshift.hud.notReady"),
                spoken(new HudLayoutResult.Refused("not_ready", "Settings are loading."), false));
    }

    @Test
    void anyOtherRefusalUsesFrameShiftsOwnSentence() {
        assertEquals(line("handler.frameshift.hudLayout.refusedBecause", "The layout could not be saved."),
                spoken(new HudLayoutResult.Refused("hud_failed", "The layout could not be saved."), false));
        assertEquals(line("handler.frameshift.hudLayout.refused"),
                spoken(new HudLayoutResult.Refused("invalid_result", ""), false));
        assertEquals(line("handler.frameshift.hudLayout.refused"), spoken(new HudLayoutResult.Refused(null, null), false));
    }

    @Test
    void offlineAndSilenceSayWhy() {
        assertEquals(line("handler.frameshift.offline"), spoken(new HudLayoutResult.Offline(), false));
        assertEquals(line("handler.frameshift.timedOut"), spoken(new HudLayoutResult.TimedOut(), true));
        JsonObject params = new JsonObject();
        params.addProperty("layout", "mining");
        assertEquals(line("handler.frameshift.offline"), new SetFrameShiftHudLayoutCommand(link).execute(params, ""));
    }

    @Test
    void everyLayoutHasASpokenName() {
        Arrays.stream(HudLayout.values()).filter(l -> l != HudLayout.AUTOMATIC).forEach(l -> name(l.wire()));
    }

    private static HudLayoutResult.Selected selected(Boolean visible, HudLayout saved, HudLayout temporary) {
        return new HudLayoutResult.Selected(true, visible, saved, Optional.of(temporary == null ? saved : temporary),
                Optional.ofNullable(temporary));
    }

    private static String spoken(HudLayoutResult result, boolean temporary) {
        return FrameShiftHudLayouts.spoken(result, temporary);
    }

    private static String name(String wire) {
        return line("handler.frameshift.hudLayout.name." + wire);
    }

    private static String line(String key, Object... args) {
        String text = StringUtls.localizedResponse(key, args);
        assertNotNull(text);
        assertFalse(text.isBlank());
        assertNotEquals(key, text, "missing bundle line " + key);
        return text;
    }
}
