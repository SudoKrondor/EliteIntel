package elite.intel.ai.brain.actions.handlers.commands.builtin;

import com.google.gson.JsonObject;
import elite.intel.ai.brain.i18n.AiActionAliasTextProvider;
import elite.intel.ai.brain.vega.prompt.ReflexResolver;
import elite.intel.ai.brain.vega.prompt.ReflexResolver.CommandPhrase;
import elite.intel.i18n.Language;
import elite.intel.integration.FrameShiftLink;
import elite.intel.integration.FrameShiftLink.MirrorAction;
import elite.intel.integration.FrameShiftLink.MirrorReason;
import elite.intel.integration.FrameShiftLink.MirrorResult;
import elite.intel.integration.FrameShiftLinkAccess;
import elite.intel.util.StringUtls;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class ControlFrameShiftMirrorCommandTest {

    private final FrameShiftLink link = FrameShiftLinkAccess.newLink();
    private final ControlFrameShiftMirrorCommand command = new ControlFrameShiftMirrorCommand(link);

    @Test
    void itIsHiddenUntilFrameShiftDeclaresTheMirror() {
        assertFalse(command.isVisibleForLLM(null));
        register("frameshift_tactical_hud");
        assertFalse(command.isVisibleForLLM(null), "connected is not enough: the mirror must be enabled there");
        register("frameshift_mirror");
        assertTrue(command.isVisibleForLLM(null));
    }

    /** With the mirror and the game's own "close" both offered, as they are for a commander in VR. */
    @ParameterizedTest
    @CsvSource({"show the mirror,show", "open the mirror,show", "hide the mirror,hide", "close the mirror,hide",
            "toggle the mirror,toggle", "is the mirror on?,status"})
    void aPhraseThatNamesTheActionRunsWithoutTheModel(String said, String action) {
        ReflexResolver reflex = new ReflexResolver(() -> List.of(
                phrases(Language.EN, ControlFrameShiftMirrorCommand.ID, Set.of("action")),
                phrases(Language.EN, "exit_close", Set.of())));
        ReflexResolver.Reflex resolved = reflex.resolve(said).orElseThrow();
        assertEquals(ControlFrameShiftMirrorCommand.ID, resolved.actionId());
        assertEquals(Map.of("action", action), resolved.arguments());
    }

    /** Every language can ask for each action, and names no action FrameShift does not take. */
    @ParameterizedTest
    @EnumSource(Language.class)
    void everyLanguageNamesEveryAction(Language language) {
        String phrases = AiActionAliasTextProvider.getText(language, ControlFrameShiftMirrorCommand.ID);
        for (MirrorAction action : MirrorAction.values()) {
            assertTrue(phrases.contains("{action:" + action.wire() + "}"), language + " has no phrase for " + action);
        }
    }

    @ParameterizedTest
    @EnumSource(MirrorReason.class)
    void everyStateHasASentence(MirrorReason reason) {
        String spoken = ControlFrameShiftMirrorCommand.spoken(MirrorAction.SHOW, new MirrorResult.State(true, reason));
        assertNotNull(spoken);
        assertFalse(spoken.isBlank());
        assertFalse(spoken.startsWith("handler."), "missing bundle line " + spoken);
    }

    @Test
    void theAnswerIsHowTheMirrorStandsNotWhatWasAsked() {
        assertEquals(line("handler.frameshift.mirror.suppressed"), ControlFrameShiftMirrorCommand.spoken(
                MirrorAction.SHOW, new MirrorResult.State(true, MirrorReason.SUPPRESSED)));
        assertEquals(line("handler.frameshift.mirror.visible"), ControlFrameShiftMirrorCommand.spoken(
                MirrorAction.HIDE, new MirrorResult.State(true, MirrorReason.VISIBLE)), "it did not go");
    }

    @Test
    void aHiddenMirrorIsSimplyHiddenWhateverElseWouldKeepItAway() {
        assertEquals(line("handler.frameshift.mirror.hidden"), ControlFrameShiftMirrorCommand.spoken(
                MirrorAction.HIDE, new MirrorResult.State(false, MirrorReason.CALIBRATION_REQUIRED)));
        assertEquals(line("handler.frameshift.mirror.calibrationRequired"), ControlFrameShiftMirrorCommand.spoken(
                MirrorAction.SHOW, new MirrorResult.State(false, MirrorReason.CALIBRATION_REQUIRED)));
        assertEquals(line("handler.frameshift.mirror.shortcutBusy"), ControlFrameShiftMirrorCommand.spoken(
                MirrorAction.HIDE, new MirrorResult.State(null, MirrorReason.SHORTCUT_BUSY)));
    }

    @Test
    void refusalsOfflineAndSilenceSayWhyWithoutFrameShiftsWords() {
        assertEquals(line("handler.frameshift.hud.notReady"), spokenRefusal("not_ready"));
        assertEquals(line("handler.frameshift.mirror.failed"), spokenRefusal("mirror_failed"));
        assertEquals(line("handler.frameshift.mirror.failed"), spokenRefusal(null));
        assertEquals(line("handler.frameshift.timedOut"),
                ControlFrameShiftMirrorCommand.spoken(MirrorAction.SHOW, new MirrorResult.TimedOut()));

        JsonObject show = new JsonObject();
        show.addProperty("action", "Show");
        assertEquals(line("handler.frameshift.offline"), command.execute(show, ""));
        assertEquals(line("handler.frameshift.mirror.unknownAction"), command.execute(new JsonObject(), ""));
        assertEquals(line("handler.frameshift.mirror.unknownAction"), command.execute(null, ""));
    }

    private void register(String tool) {
        link.onMessage(text -> { }, """
                {"version":1,"type":"integration.register","client":"frameshift-command",
                 "pages":[{"id":"settings","label":"Settings"}],"tools":[{"name":"%s"}]}""".formatted(tool));
    }

    private static CommandPhrase phrases(Language language, String id, Set<String> parameters) {
        return new CommandPhrase(id, AiActionAliasTextProvider.getText(language, id), parameters);
    }

    private static String spokenRefusal(String code) {
        String spoken = ControlFrameShiftMirrorCommand.spoken(MirrorAction.SHOW, new MirrorResult.Refused(code, "secret words"));
        assertFalse(spoken.contains("secret"));
        return spoken;
    }

    private static String line(String key) {
        String text = StringUtls.localizedResponse(key);
        assertNotEquals(key, text, "missing bundle line " + key);
        return text;
    }
}
