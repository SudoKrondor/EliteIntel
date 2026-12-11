package elite.intel.ai.brain.actions.handlers.commands.custom;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Two action keys are one command to the router when they differ only in filler words, word order, case, or one added
 * number. Anything else, however close in meaning, is two commands.
 */
class ActionKeySimilarityTest {

    @Test
    void theSameKeyIsTheSame() {
        assertTrue(ActionKeySimilarity.nearlySame("deploy_landing_gear", "deploy_landing_gear"));
        assertTrue(ActionKeySimilarity.nearlySame("deploy_landing_gear", "DEPLOY_LANDING_GEAR"));
    }

    @Test
    void fillerWordsAndOrderDoNotMakeAnotherCommand() {
        assertTrue(ActionKeySimilarity.nearlySame("deploy_landing_gear", "deploy_the_landing_gear"));
        assertTrue(ActionKeySimilarity.nearlySame("open_my_comms", "comms_open"));
        assertTrue(ActionKeySimilarity.nearlySame("show_me_the_map", "map_show"));
    }

    @Test
    void oneAddedNumberDoesNotMakeAnotherCommand() {
        // The "_2" keys V1.1 made for a key that was taken.
        assertTrue(ActionKeySimilarity.nearlySame("open_comms", "open_comms_2"));
        assertTrue(ActionKeySimilarity.nearlySame("open_comms_2", "open_comms"));
        assertTrue(ActionKeySimilarity.nearlySame("fire_group_1", "fire_group_1_2"));
    }

    @Test
    void differentNumbersAreDifferentCommands() {
        assertFalse(ActionKeySimilarity.nearlySame("select_fire_group_2", "select_fire_group_3"));
        assertFalse(ActionKeySimilarity.nearlySame("open_comms", "open_comms_2_3"));
    }

    @Test
    void aMeaningfulWordMakesAnotherCommand() {
        assertFalse(ActionKeySimilarity.nearlySame("lights_on", "lights_off"));
        assertFalse(ActionKeySimilarity.nearlySame("deploy_landing_gear", "retract_landing_gear"));
        assertFalse(ActionKeySimilarity.nearlySame("open_comms", "open_comms_panel"));
    }

    @Test
    void aLetterIsNotAFillerWord() {
        // Fire groups are lettered: "a" is what tells these keys apart.
        assertFalse(ActionKeySimilarity.nearlySame("select_fire_group_a", "select_fire_group"));
        assertFalse(ActionKeySimilarity.nearlySame("select_fire_group_a", "select_fire_group_b"));
    }

    @Test
    void aBlankOrMissingKeyIsLikeNoOtherKey() {
        assertFalse(ActionKeySimilarity.nearlySame(null, null));
        assertFalse(ActionKeySimilarity.nearlySame(null, "open_comms"));
        assertFalse(ActionKeySimilarity.nearlySame("", ""));
        assertFalse(ActionKeySimilarity.nearlySame("the_my", "an_the"), "nothing left after the filler words");
    }

    @Test
    void firstNearlySameNamesTheKeyAsGiven() {
        assertEquals(Optional.of("Open_The_Comms"),
                ActionKeySimilarity.firstNearlySame("open_comms", List.of("lights_on", "Open_The_Comms")));
        assertEquals(Optional.empty(), ActionKeySimilarity.firstNearlySame("open_comms", List.of("lights_on")));
    }
}
