package elite.intel.ai.brain.vega.prompt;

import elite.intel.ai.brain.i18n.AiActionAliasTextProvider;
import elite.intel.ai.brain.i18n.AiActionCues;
import elite.intel.ai.brain.i18n.AliasPhrase;
import elite.intel.ai.brain.vega.model.llm.LlmToolDefinition;
import elite.intel.i18n.Language;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Guards the cue gate on {@code clear_fleet_carrier_route}. A support bundle showed "float route back to the
 * fleet carrier" (a mis-heard "plot") offered only the three carrier-route tools, and the model cleared the
 * commander's carrier route. The destructive tool must now only reach the model when a wiping verb was said.
 */
class ActionCueGateTest {

    private static final String CLEAR = "clear_fleet_carrier_route";
    private static final String NAVIGATE = "navigate_to_fleet_carrier";

    /**
     * Every authored way of clearing the route must still carry a cue, or the gate would hide the tool.
     */
    @ParameterizedTest(name = "{0}: every clear-route alias carries a cue")
    @EnumSource(Language.class)
    void everyClearAliasIsAdmitted(Language language) {
        List<String> stems = AiActionCues.stems(language, CLEAR);
        assertFalse(stems.isEmpty(), language + " has no cues for " + CLEAR);
        for (String utterance : spokenAliases(language, CLEAR)) {
            assertTrue(AiActionCues.admits(stems, utterance), () -> language + ": \"" + utterance + "\" is gated out");
        }
    }

    /**
     * Asking to fly to the carrier must never put the route-wiping tool in front of the model.
     */
    @ParameterizedTest(name = "{0}: navigating to the carrier never offers the clear")
    @EnumSource(Language.class)
    void navigateAliasesNeverAdmitTheClear(Language language) {
        List<String> stems = AiActionCues.stems(language, CLEAR);
        for (String utterance : spokenAliases(language, NAVIGATE)) {
            assertFalse(AiActionCues.admits(stems, utterance), () -> language + ": \"" + utterance + "\" admits the clear");
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"float route back to the fleet carrier", "plot route back to the fleet carrier",
            "fleet carrier route", "how many jumps left on the carrier route"})
    void supportBundleUtterancesWithholdTheClear(String utterance) {
        List<GameToolCandidates.Candidate> admitted = GameToolCandidates.admitted(candidates(), utterance);
        assertEquals(List.of("query_carrier_voyage"), admitted.stream().map(GameToolCandidates.Candidate::id).toList());
    }

    @ParameterizedTest
    @ValueSource(strings = {"cancel the carrier route", "clear fleet carrier route", "stop carrier route"})
    void aWipingVerbAdmitsTheClear(String utterance) {
        assertEquals(2, GameToolCandidates.admitted(candidates(), utterance).size());
    }

    /**
     * FrameShift's mirror shares its verbs with the game's panels, its own HUD and Elite Intel's overlay. The noun
     * keeps them apart: every mirror phrase says it, and no phrase of a neighbour does.
     */
    @ParameterizedTest(name = "{0}: only a mirror phrase offers the mirror")
    @EnumSource(Language.class)
    void onlyAMirrorPhraseOffersTheMirror(Language language) {
        List<String> stems = AiActionCues.stems(language, "control_frameshift_mirror");
        for (String utterance : spokenAliases(language, "control_frameshift_mirror")) {
            assertTrue(AiActionCues.admits(stems, utterance), () -> language + ": \"" + utterance + "\" is gated out");
        }
        for (String neighbour : List.of("exit_close", "show_frameshift_hud", "hide_frameshift_hud", "show_hud_overlay",
                "hide_hud_overlay", "move_hud_overlay_to_screen_section", "next_list_page", "previous_list_page")) {
            for (String utterance : spokenAliases(language, neighbour)) {
                assertFalse(AiActionCues.admits(stems, utterance), () -> language + ": \"" + utterance + "\" offers the mirror");
            }
        }
    }

    /**
     * Capturing the VR seat position must not be offered for the game's own head look, which presses a key, nor for
     * a question about where the ship is.
     */
    @ParameterizedTest(name = "{0}: only a seat phrase offers the seat position")
    @EnumSource(Language.class)
    void onlyASeatPhraseOffersTheSeatPosition(Language language) {
        List<String> stems = AiActionCues.stems(language, "capture_frameshift_seat_position");
        for (String utterance : spokenAliases(language, "capture_frameshift_seat_position")) {
            assertTrue(AiActionCues.admits(stems, utterance), () -> language + ": \"" + utterance + "\" is gated out");
        }
        for (String neighbour : List.of("reset_head_look_ahead", "query_current_location",
                "move_hud_overlay_to_screen_section", "control_frameshift_mirror")) {
            for (String utterance : spokenAliases(language, neighbour)) {
                if (utterance.toLowerCase().contains("frameshift") || utterance.contains("фреймшифт")) continue;
                assertFalse(AiActionCues.admits(stems, utterance), () -> language + ": \"" + utterance + "\" offers the seat position");
            }
        }
    }

    /**
     * Up, down, top and bottom are how a list and FrameShift's page scroll and how the overlay moves, so each needs
     * its own word. Naming FrameShift is what sends a scroll past an open list.
     */
    @ParameterizedTest(name = "{0}: scrolling and moving the overlay keep to their own words")
    @EnumSource(Language.class)
    void scrollingAndMovingTheOverlayKeepToTheirOwnWords(Language language) {
        String anyScroll = "scroll_list_or_frameshift_page";
        String frameShiftScroll = "scroll_frameshift_page";
        String move = "move_hud_overlay_to_screen_section";
        for (String id : List.of(anyScroll, frameShiftScroll, move)) {
            List<String> stems = AiActionCues.stems(language, id);
            for (String utterance : spokenAliases(language, id)) {
                assertTrue(AiActionCues.admits(stems, utterance), () -> language + ": \"" + utterance + "\" is gated out of " + id);
            }
        }
        assertNoneAdmit(language, frameShiftScroll, List.of(anyScroll, move, "next_list_page", "previous_list_page",
                "cycle_next_page", "cycle_previous_page"));
        assertNoneAdmit(language, move, List.of(anyScroll, frameShiftScroll, "next_list_page", "previous_list_page",
                "control_frameshift_mirror"));
        assertNoneAdmit(language, anyScroll, List.of(move, "control_frameshift_mirror"));
    }

    private static void assertNoneAdmit(Language language, String actionId, List<String> neighbours) {
        List<String> stems = AiActionCues.stems(language, actionId);
        for (String neighbour : neighbours) {
            for (String utterance : spokenAliases(language, neighbour)) {
                assertFalse(AiActionCues.admits(stems, utterance), () -> language + ": \"" + utterance + "\" offers " + actionId);
            }
        }
    }

    /**
     * An inflection still counts: the stem only has to open the word.
     */
    @Test
    void stemsMatchInflectedWords() {
        List<String> stems = AiActionCues.stems(Language.RU, CLEAR);
        assertTrue(AiActionCues.admits(stems, "сбрось маршрут авианосца"));
        assertTrue(AiActionCues.admits(stems, "отменить маршрут авианосца"));
        assertTrue(AiActionCues.admits(stems, "cancel carrier route"), "English stems apply in every language");
    }

    @Test
    void anUngatedToolAdmitsEverything() {
        assertTrue(AiActionCues.stems(Language.EN, NAVIGATE).isEmpty());
        assertTrue(AiActionCues.admits(List.of(), ""));
    }

    @Test
    void aBlankInputNeverAdmitsAGatedTool() {
        assertTrue(GameToolCandidates.admitted(candidates(), " ").stream().noneMatch(c -> c.id().equals(CLEAR)));
    }

    private static List<GameToolCandidates.Candidate> candidates() {
        return List.of(
                new GameToolCandidates.Candidate("query_carrier_voyage", "carrier route",
                        new LlmToolDefinition("query_carrier_voyage", "", "carrier route", List.of())),
                new GameToolCandidates.Candidate(CLEAR, "clear carrier route",
                        new LlmToolDefinition(CLEAR, "", "clear carrier route", List.of()),
                        AiActionCues.stems(Language.EN, CLEAR)));
    }

    private static List<String> spokenAliases(Language language, String actionId) {
        return Arrays.stream(AiActionAliasTextProvider.getText(language, actionId).split(","))
                .map(String::strip)
                .filter(phrase -> !phrase.isEmpty())
                .map(phrase -> AliasPhrase.parse(phrase).spokenText())
                .toList();
    }
}
