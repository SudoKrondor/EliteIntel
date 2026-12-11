package elite.intel.ai.brain.actions.handlers.commands.custom;

import elite.intel.ai.brain.actions.handlers.commands.CommandRegistry;
import elite.intel.ai.brain.actions.handlers.queries.QueryRegistry;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class CustomCommandValidatorTest {

    @BeforeAll
    static void loadRegistries() {
        // builtInCommandIds()/builtInPhrases() read the singleton registries; load them here so the
        // built-in collision checks do not depend on another test class having initialized them first.
        CommandRegistry.getInstance().load();
        QueryRegistry.getInstance().load();
        CustomCommandRegistry.getInstance().load();
    }

    @Test
    void validCustomCommandHasNoErrors() {
        CustomCommandDefinition customCommand = customCommand("custom_command_valid", "Valid", "valid phrase",
                List.of(new CustomCommandStep(CustomCommandStep.Type.SPEAK, null, 0, "hello")));

        assertTrue(CustomCommandValidator.validate(customCommand, List.of()).isEmpty());
    }

    @Test
    void rejectsUnsafeIdAndBuiltInCommandId() {
        CustomCommandDefinition unsafe = customCommand("bad id", "Bad", "unique phrase",
                List.of(new CustomCommandStep(CustomCommandStep.Type.SPEAK, null, 0, "hello")));
        CustomCommandDefinition builtIn = customCommand("deploy_landing_gear", "Bad", "another unique phrase",
                List.of(new CustomCommandStep(CustomCommandStep.Type.SPEAK, null, 0, "hello")));

        assertFalse(CustomCommandValidator.validate(unsafe, List.of()).isEmpty());
        assertFalse(CustomCommandValidator.validate(builtIn, List.of()).isEmpty());
    }

    @Test
    void builtInsReadOnceAreTheOnesCheckedAgainst() {
        // An import reads the built-ins once and passes them in; the validator must use those, not read its own.
        CustomCommandDefinition candidate = customCommand("custom_command_passed_in", "Passed In", "Passed Phrase",
                List.of(new CustomCommandStep(CustomCommandStep.Type.SPEAK, null, 0, "hello")));
        var builtIns = new CustomCommandValidator.BuiltIns(Set.of("custom_command_passed_in"), Set.of("passed phrase"));

        List<String> errors = CustomCommandValidator.validate(candidate, List.of(), builtIns);

        assertTrue(errors.contains("Action key collides with a built-in command."), () -> errors.toString());
        assertTrue(errors.contains("Phrase collides with a built-in action alias: Passed Phrase"), () -> errors.toString());
        assertTrue(CustomCommandValidator.validate(candidate, List.of()).isEmpty(), "not real built-ins");
    }

    @Test
    void rejectsAnotherCommandsKey() {
        CustomCommandDefinition existing = customCommand("custom_command_same", "Existing", "existing phrase",
                List.of(new CustomCommandStep(CustomCommandStep.Type.SPEAK, null, 0, "hello")));
        CustomCommandDefinition candidate = customCommand("custom_command_same", "Candidate", "candidate phrase",
                List.of(new CustomCommandStep(CustomCommandStep.Type.SPEAK, null, 0, "hello")));

        assertFalse(CustomCommandValidator.validate(candidate, List.of(existing)).isEmpty());
        // The editor passes the other commands, less the one being edited, so a command keeps its own key.
        assertTrue(CustomCommandValidator.validate(candidate, List.of()).isEmpty());
    }

    @Test
    void rejectsAKeyAlmostTheSameAsAnotherCommands() {
        CustomCommandDefinition existing = customCommand("open_cargo_hatch", "Existing", "existing phrase",
                List.of(new CustomCommandStep(CustomCommandStep.Type.SPEAK, null, 0, "hello")));
        CustomCommandDefinition reordered = customCommand("open_the_hatch_cargo", "Candidate", "candidate phrase",
                List.of(new CustomCommandStep(CustomCommandStep.Type.SPEAK, null, 0, "hello")));
        CustomCommandDefinition numbered = customCommand("open_cargo_hatch_2", "Candidate", "candidate phrase",
                List.of(new CustomCommandStep(CustomCommandStep.Type.SPEAK, null, 0, "hello")));

        List<String> errors = CustomCommandValidator.validate(reordered, List.of(existing));
        assertTrue(errors.stream().anyMatch(e -> e.contains("almost the same as the key of 'Existing'")),
                errors::toString);
        assertFalse(CustomCommandValidator.validate(numbered, List.of(existing)).isEmpty());
    }

    @Test
    void aParkedCommandHoldsNoKey() {
        CustomCommandDefinition parked = customCommand(null, "Parked", "parked phrase",
                List.of(new CustomCommandStep(CustomCommandStep.Type.SPEAK, null, 0, "hello")));
        CustomCommandDefinition candidate = customCommand("custom_command_free", "Candidate", "candidate phrase",
                List.of(new CustomCommandStep(CustomCommandStep.Type.SPEAK, null, 0, "hello")));

        assertTrue(CustomCommandValidator.validate(candidate, List.of(parked)).isEmpty());
    }

    @Test
    void aParkedCommandCannotBeSavedWithoutAKey() {
        CustomCommandDefinition parked = customCommand(null, "Parked", "parked phrase",
                List.of(new CustomCommandStep(CustomCommandStep.Type.SPEAK, null, 0, "hello")));

        assertTrue(CustomCommandValidator.validate(parked, List.of()).contains("Action key is required."));
    }

    @Test
    void rejectsAKeyAlmostTheSameAsABuiltInCommand() {
        CustomCommandDefinition candidate = customCommand("custom_command_passed_in_2", "Candidate", "candidate phrase",
                List.of(new CustomCommandStep(CustomCommandStep.Type.SPEAK, null, 0, "hello")));
        var builtIns = new CustomCommandValidator.BuiltIns(Set.of("custom_command_passed_in"), Set.of());

        List<String> errors = CustomCommandValidator.validate(candidate, List.of(), builtIns);

        assertTrue(errors.contains("Action key is almost the same as the built-in command custom_command_passed_in."),
                errors::toString);
    }

    @Test
    void keysTakenByLeavesOutParkedCommands() {
        CustomCommandDefinition keyed = customCommand("custom_command_keyed", "Keyed", "keyed phrase",
                List.of(new CustomCommandStep(CustomCommandStep.Type.SPEAK, null, 0, "hello")));
        CustomCommandDefinition parked = customCommand(null, "Parked", "parked phrase",
                List.of(new CustomCommandStep(CustomCommandStep.Type.SPEAK, null, 0, "hello")));

        List<String> taken = CustomCommandValidator.keysTakenBy(List.of(keyed, parked));

        assertTrue(taken.contains("custom_command_keyed"));
        assertFalse(taken.contains(null));
        assertTrue(taken.contains("deploy_landing_gear"), "built-in ids are taken too");
    }

    @Test
    void rejectsDuplicateCustomCommandPhrase() {
        CustomCommandDefinition existing = customCommand("custom_command_existing", "Existing", "duplicate phrase",
                List.of(new CustomCommandStep(CustomCommandStep.Type.SPEAK, null, 0, "hello")));
        CustomCommandDefinition candidate = customCommand("custom_command_candidate", "Candidate", "duplicate phrase",
                List.of(new CustomCommandStep(CustomCommandStep.Type.SPEAK, null, 0, "hello")));

        assertFalse(CustomCommandValidator.validate(candidate, List.of(existing)).isEmpty());
    }

    @Test
    void rejectsInvalidSteps() {
        CustomCommandDefinition candidate = customCommand("custom_command_candidate", "Candidate", "candidate phrase", List.of(
                new CustomCommandStep(CustomCommandStep.Type.DELAY, null, 0, null),
                new CustomCommandStep(CustomCommandStep.Type.BINDING_HOLD, "Binding", 0, null)
        ));

        assertFalse(CustomCommandValidator.validate(candidate, List.of()).isEmpty());
    }

    @Test
    void rejectsTypeTextStepWithoutText() {
        CustomCommandDefinition candidate = customCommand("custom_command_candidate", "Candidate", "candidate phrase", List.of(
                new CustomCommandStep(CustomCommandStep.Type.TYPE_TEXT, null, 0, "")
        ));

        assertEquals(List.of("Step 1: text is required."), CustomCommandValidator.validate(candidate, List.of()));
    }

    // --- actionKey format and length validation ---

    @Test
    void rejectsActionKeyWithUppercaseLetters() {
        CustomCommandDefinition customCommand = customCommand("Apply_Combat_Preset", "Test", "test phrase",
                List.of(new CustomCommandStep(CustomCommandStep.Type.SPEAK, null, 0, "hello")));

        List<String> errors = CustomCommandValidator.validate(customCommand, List.of());
        assertFalse(errors.isEmpty());
        assertTrue(errors.stream().anyMatch(e -> e.contains("lowercase")));
    }

    @Test
    void rejectsActionKeyWithHyphen() {
        CustomCommandDefinition customCommand = customCommand("apply-combat-preset", "Test", "test phrase",
                List.of(new CustomCommandStep(CustomCommandStep.Type.SPEAK, null, 0, "hello")));

        List<String> errors = CustomCommandValidator.validate(customCommand, List.of());
        assertFalse(errors.isEmpty());
        assertTrue(errors.stream().anyMatch(e -> e.contains("lowercase")));
    }

    @Test
    void rejectsActionKeyWithDotsAndColons() {
        CustomCommandDefinition customCommand = customCommand("apply.combat:preset", "Test", "test phrase",
                List.of(new CustomCommandStep(CustomCommandStep.Type.SPEAK, null, 0, "hello")));

        List<String> errors = CustomCommandValidator.validate(customCommand, List.of());
        assertFalse(errors.isEmpty());
        assertTrue(errors.stream().anyMatch(e -> e.contains("lowercase")));
    }

    @Test
    void rejectsActionKeyTooShort() {
        CustomCommandDefinition customCommand = customCommand("go", "Go", "go phrase",
                List.of(new CustomCommandStep(CustomCommandStep.Type.SPEAK, null, 0, "hello")));

        List<String> errors = CustomCommandValidator.validate(customCommand, List.of());
        assertFalse(errors.isEmpty());
        assertTrue(errors.stream().anyMatch(e -> e.contains("at least")));
    }

    @Test
    void rejectsActionKeyTooLong() {
        String longKey = "a".repeat(CustomCommandValidator.MAX_ACTION_KEY_LENGTH + 1);
        CustomCommandDefinition customCommand = customCommand(longKey, "Test", "test phrase",
                List.of(new CustomCommandStep(CustomCommandStep.Type.SPEAK, null, 0, "hello")));

        List<String> errors = CustomCommandValidator.validate(customCommand, List.of());
        assertFalse(errors.isEmpty());
        assertTrue(errors.stream().anyMatch(e -> e.contains("must not exceed")));
    }

    @Test
    void acceptsCyrillicActionKey() {
        // The key is derived from Cyrillic phrases and stays in-script for routing overlap; it must validate.
        CustomCommandDefinition customCommand = customCommand("лететь_к_миссии", "Mission", "лететь к миссии",
                List.of(new CustomCommandStep(CustomCommandStep.Type.SPEAK, null, 0, "hello")));

        assertTrue(CustomCommandValidator.validate(customCommand, List.of()).isEmpty());
    }

    @Test
    void acceptsActionKeyAtMinimumLength() {
        // "custom_command_test" is exactly MIN_ACTION_KEY_LENGTH (10) characters.
        CustomCommandDefinition customCommand = customCommand("custom_command_test", "Test", "test phrase",
                List.of(new CustomCommandStep(CustomCommandStep.Type.SPEAK, null, 0, "hello")));

        assertTrue(CustomCommandValidator.validate(customCommand, List.of()).isEmpty());
    }

    @Test
    void patternErrorSuppressesLengthError() {
        // "bad key!" is 8 chars (below minimum) AND contains invalid characters.
        // Only the pattern error must be reported — not the length error.
        CustomCommandDefinition customCommand = customCommand("bad key!", "Bad", "bad phrase",
                List.of(new CustomCommandStep(CustomCommandStep.Type.SPEAK, null, 0, "hello")));

        List<String> errors = CustomCommandValidator.validate(customCommand, List.of());
        assertTrue(errors.stream().anyMatch(e -> e.contains("lowercase")));
        assertFalse(errors.stream().anyMatch(e -> e.contains("at least")));
    }

    // --- helpers ---

    private static CustomCommandDefinition customCommand(String actionKey, String name, String phrases,
                                                         List<CustomCommandStep> steps) {
        return new CustomCommandDefinition(null, actionKey, name, "", phrases, steps);
    }
}
