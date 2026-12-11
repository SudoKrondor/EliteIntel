package elite.intel.ai.brain.actions.handlers.commands.custom;

import elite.intel.ai.brain.actions.handlers.commands.custom.CustomCommandAttention.KeyLike;
import elite.intel.ai.brain.actions.handlers.commands.custom.CustomCommandAttention.Parked;
import elite.intel.ai.brain.actions.handlers.commands.custom.CustomCommandAttention.PhraseIsBuiltIn;
import elite.intel.ai.brain.actions.handlers.commands.custom.CustomCommandAttention.PhraseTaken;
import elite.intel.ai.brain.actions.handlers.commands.custom.CustomCommandAttention.Reason;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * What the commands tab flags: each reason a stored command does not do all its phrases say, worked out from the set
 * as it stands.
 */
class CustomCommandAttentionTest {

    private static final CustomCommandValidator.BuiltIns BUILT_INS =
            new CustomCommandValidator.BuiltIns(Set.of("deploy_landing_gear"), Set.of("landing gear down"));
    private static final List<CustomCommandStep> SPEAK =
            List.of(new CustomCommandStep(CustomCommandStep.Type.SPEAK, null, 0, "hello"));

    @Test
    void aCleanSetNeedsNothing() {
        Map<Long, List<Reason>> attention = CustomCommandAttention.of(List.of(
                command(1, "hail_the_station", "Hail", "hail the station"),
                command(2, "greet_the_tower", "Greet", "greet the tower")), BUILT_INS);

        assertTrue(attention.isEmpty(), attention::toString);
    }

    @Test
    void aParkedCommandNeedsAKey() {
        Map<Long, List<Reason>> attention = CustomCommandAttention.of(List.of(
                command(1, null, "Hail", "hail the station")), BUILT_INS);

        assertEquals(List.of(new Parked()), attention.get(1L));
    }

    @Test
    void aBuiltInPhraseIsFlaggedOnTheCommandThatHasIt() {
        Map<Long, List<Reason>> attention = CustomCommandAttention.of(List.of(
                command(1, "gear_down_custom", "Gear", "Landing Gear Down, wheels out")), BUILT_INS);

        assertEquals(List.of(new PhraseIsBuiltIn("Landing Gear Down")), attention.get(1L));
    }

    @Test
    void aSharedPhraseIsFlaggedOnTheLaterCommandOnlyNamingTheOwner() {
        Map<Long, List<Reason>> attention = CustomCommandAttention.of(List.of(
                command(1, "hail_the_station", "Hail", "hail the station"),
                command(2, "greet_the_tower", "Greet", "greet the tower, Hail The Station")), BUILT_INS);

        assertNull(attention.get(1L));
        assertEquals(List.of(new PhraseTaken("Hail The Station", "Hail")), attention.get(2L));
    }

    @Test
    void aParkedCommandOwnsNoPhrase() {
        // It never runs, so the running command with the same phrase is the one that gets it.
        Map<Long, List<Reason>> attention = CustomCommandAttention.of(List.of(
                command(1, null, "Parked", "hail the station"),
                command(2, "hail_the_station", "Hail", "hail the station")), BUILT_INS);

        assertNull(attention.get(2L));
        assertEquals(List.of(new Parked(), new PhraseTaken("hail the station", "Hail")), attention.get(1L));
    }

    @Test
    void almostTheSameKeysAreFlaggedOnBothCommands() {
        Map<Long, List<Reason>> attention = CustomCommandAttention.of(List.of(
                command(1, "open_comms", "Comms", "open comms"),
                command(2, "open_comms_2", "Comms Again", "comms please")), BUILT_INS);

        assertEquals(List.of(new KeyLike("Comms Again")), attention.get(1L));
        assertEquals(List.of(new KeyLike("Comms")), attention.get(2L));
    }

    @Test
    void aKeyAlmostTheSameAsABuiltInNamesTheBuiltIn() {
        Map<Long, List<Reason>> attention = CustomCommandAttention.of(List.of(
                command(1, "deploy_the_landing_gear", "Gear", "gear please")), BUILT_INS);

        assertEquals(List.of(new KeyLike("deploy_landing_gear")), attention.get(1L));
    }

    private static CustomCommandDefinition command(long id, String actionKey, String name, String phrases) {
        return new CustomCommandDefinition(id, actionKey, name, "", phrases, SPEAK);
    }
}
