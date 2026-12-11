package elite.intel.ai.brain.actions.handlers.commands.custom;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The intake keeps every command a commander's own file holds that can be stored at all: one whose key cannot be used
 * is parked, never dropped. Only an entry that is broken in itself is left out.
 */
class CustomCommandIntakeTest {

    private static final CustomCommandValidator.BuiltIns BUILT_INS =
            new CustomCommandValidator.BuiltIns(Set.of("deploy_landing_gear"), Set.of("landing gear down"));
    private static final List<CustomCommandStep> SPEAK =
            List.of(new CustomCommandStep(CustomCommandStep.Type.SPEAK, null, 0, "hello"));

    @Test
    void aCleanFileIsStoredAsItIs() {
        CustomCommandDefinition hail = command("hail_the_station", "Hail", "hail the station");
        CustomCommandDefinition greet = command("greet_the_tower", "Greet", "greet the tower");

        CustomCommandIntake.Plan plan = plan(List.of(hail, greet), List.of());

        assertEquals(List.of(hail, greet), plan.commands());
        assertEquals(0, plan.parkedCount());
        assertTrue(plan.leftOut().isEmpty());
        assertEquals(0, plan.merged());
    }

    @Test
    void theSecondOfTwoCommandsWithOneKeyIsParked() {
        // The V1.1 bug: two commands, one key, and nobody could tell which one fired. Both are kept.
        CustomCommandDefinition first = command("hail_the_station", "Hail", "hail the station");
        CustomCommandDefinition second = command("HAIL_THE_STATION", "Hail Again", "say hello to the station");

        CustomCommandIntake.Plan plan = plan(List.of(first, second), List.of());

        assertEquals(2, plan.commands().size());
        assertFalse(plan.commands().get(0).isParked());
        assertTrue(plan.commands().get(1).isParked());
        assertEquals("Hail Again", plan.commands().get(1).getName());
        assertEquals(1, plan.parkedCount());
    }

    @Test
    void anEntryIdenticalToAnEarlierOneIsStoredOnce() {
        CustomCommandDefinition first = command("hail_the_station", "Hail", "hail the station");
        CustomCommandDefinition copy = command("hail_the_station", "Hail", "hail the station");

        CustomCommandIntake.Plan plan = plan(List.of(first, copy), List.of());

        assertEquals(List.of(first), plan.commands());
        assertEquals(1, plan.merged());
    }

    @Test
    void aKeyAStoredCommandHoldsIsParked() {
        CustomCommandDefinition entry = command("hail_the_station", "Hail", "hail the station");

        CustomCommandIntake.Plan plan = plan(List.of(entry), List.of("Hail_The_Station"));

        assertTrue(plan.commands().getFirst().isParked());
    }

    @Test
    void aBadKeyIsParkedNotDropped() {
        CustomCommandDefinition builtIn = command("deploy_landing_gear", "Gear", "gear please");
        CustomCommandDefinition malformed = command("Bad Key!", "Bad", "bad phrase");
        CustomCommandDefinition keyless = command(null, "Keyless", "keyless phrase");

        CustomCommandIntake.Plan plan = plan(List.of(builtIn, malformed, keyless), List.of());

        assertEquals(3, plan.commands().size());
        assertTrue(plan.commands().stream().allMatch(CustomCommandDefinition::isParked));
    }

    @Test
    void aBuiltInPhraseDoesNotStopTheMoveOnlyTheEditor() {
        // The command still runs without that phrase; the tab flags it (CustomCommandAttention).
        CustomCommandDefinition entry = command("gear_down_custom", "Gear", "landing gear down, wheels out");

        CustomCommandIntake.Plan plan = plan(List.of(entry), List.of());

        assertEquals(List.of(entry), plan.commands());
    }

    @Test
    void aStructurallyBrokenEntryIsLeftOutWithItsReason() {
        CustomCommandDefinition nameless = command("nameless_command", " ", "nameless phrase");
        CustomCommandDefinition stepless =
                new CustomCommandDefinition(null, "stepless_command", "Stepless", "", "stepless", List.of());
        CustomCommandDefinition brokenStep = new CustomCommandDefinition(null, "broken_step_command", "Broken", "",
                "broken step", List.of(new CustomCommandStep(CustomCommandStep.Type.BINDING_TAP, null, 0, null)));

        CustomCommandIntake.Plan plan = plan(Arrays.asList(nameless, null, stepless, brokenStep), List.of());

        assertTrue(plan.commands().isEmpty());
        assertEquals(4, plan.leftOut().size());
        assertEquals("nameless_command", plan.leftOut().get(0).label(), "a nameless entry is named by its key");
        assertEquals("(empty entry)", plan.leftOut().get(1).label());
        assertEquals("Stepless", plan.leftOut().get(2).label());
        assertFalse(plan.leftOut().get(3).reason().isBlank());
    }

    @Test
    void aLaterEntryCanTakeTheKeyOfAnEntryThatWasLeftOut() {
        CustomCommandDefinition broken = command("hail_the_station", " ", "hail");
        CustomCommandDefinition good = command("hail_the_station", "Hail", "hail the station");

        CustomCommandIntake.Plan plan = plan(List.of(broken, good), List.of());

        assertEquals(List.of(good), plan.commands());
    }

    private static CustomCommandIntake.Plan plan(List<CustomCommandDefinition> entries, List<String> takenKeys) {
        return CustomCommandIntake.plan(entries, takenKeys, BUILT_INS);
    }

    private static CustomCommandDefinition command(String actionKey, String name, String phrases) {
        return new CustomCommandDefinition(null, actionKey, name, "", phrases, SPEAK);
    }
}
