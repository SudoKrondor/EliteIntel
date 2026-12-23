package elite.intel.ai.brain.actions.handlers.commands.builtin;

import elite.intel.ai.brain.i18n.AiActionAliasTextProvider;
import elite.intel.i18n.Language;
import elite.intel.integration.FrameShiftLink;
import elite.intel.integration.FrameShiftLink.SeatReason;
import elite.intel.integration.FrameShiftLink.SeatResult;
import elite.intel.integration.FrameShiftLinkAccess;
import elite.intel.util.StringUtls;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Locale;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.*;

class CaptureFrameShiftSeatPositionCommandTest {

    private final FrameShiftLink link = FrameShiftLinkAccess.newLink();
    private final CaptureFrameShiftSeatPositionCommand command = new CaptureFrameShiftSeatPositionCommand(link);

    @Test
    void itIsHiddenUntilFrameShiftDeclaresIt() {
        assertFalse(command.isVisibleForLLM(null));
        register("frameshift_mirror");
        assertFalse(command.isVisibleForLLM(null), "the mirror alone does not declare it");
        register("frameshift_capture_seat_position");
        assertTrue(command.isVisibleForLLM(null));
        assertTrue(command.parameters().isEmpty(), "so its phrases run without the model");
    }

    @ParameterizedTest
    @EnumSource(SeatReason.class)
    void onlyACaptureIsSpokenAsOne(SeatReason reason) {
        String spoken = CaptureFrameShiftSeatPositionCommand.spoken(new SeatResult.State(reason));
        assertFalse(spoken.isBlank());
        assertFalse(spoken.startsWith("handler."), "missing bundle line " + spoken);
        assertEquals(reason == SeatReason.CAPTURED, spoken.equals(line("handler.frameshift.seat.captured")));
    }

    @Test
    void refusalsOfflineAndSilenceSayWhyWithoutFrameShiftsWords() {
        assertEquals(line("handler.frameshift.hud.notReady"),
                CaptureFrameShiftSeatPositionCommand.spoken(new SeatResult.Refused("not_ready", "secret words")));
        assertEquals(line("handler.frameshift.seat.failed"),
                CaptureFrameShiftSeatPositionCommand.spoken(new SeatResult.Refused(null, "secret words")));
        assertEquals(line("handler.frameshift.timedOut"),
                CaptureFrameShiftSeatPositionCommand.spoken(new SeatResult.TimedOut()));
        assertEquals(line("handler.frameshift.offline"), command.execute(null, ""));
    }

    /** The mirror tells the commander what to say when the position is missing, so that must be a phrase that works. */
    @ParameterizedTest
    @EnumSource(Language.class)
    void theMirrorNamesAPhraseThatCapturesThePosition(Language language) throws IOException {
        String suffix = language == Language.EN ? "" : "_" + language.name().toLowerCase(Locale.ROOT);
        Properties responses = new Properties();
        try (InputStream in = getClass().getResourceAsStream("/i18n/responses" + suffix + ".properties")) {
            responses.load(new InputStreamReader(in, StandardCharsets.UTF_8));
        }
        String advice = responses.getProperty("handler.frameshift.mirror.calibrationRequired");
        String named = advice.substring(advice.lastIndexOf(':') + 1).strip().replaceAll("\\.$", "").toLowerCase(Locale.ROOT);
        assertTrue(Arrays.stream(AiActionAliasTextProvider.getText(language, CaptureFrameShiftSeatPositionCommand.ID).split(","))
                .map(String::strip).anyMatch(named::equals), language + ": \"" + named + "\" is not one of its phrases");
    }

    private void register(String tool) {
        link.onMessage(text -> { }, """
                {"version":1,"type":"integration.register","client":"frameshift-command",
                 "pages":[{"id":"settings","label":"Settings"}],"tools":[{"name":"%s"}]}""".formatted(tool));
    }

    private static String line(String key) {
        String text = StringUtls.localizedResponse(key);
        assertNotEquals(key, text, "missing bundle line " + key);
        return text;
    }
}
