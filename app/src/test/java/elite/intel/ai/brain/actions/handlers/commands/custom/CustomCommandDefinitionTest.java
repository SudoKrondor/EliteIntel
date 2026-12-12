package elite.intel.ai.brain.actions.handlers.commands.custom;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CustomCommandDefinitionTest {

    // --- validate() ---

    @Test
    void validCustomCommandPassesValidation() {
        CustomCommandDefinition customCommand = deserialize("""
                {
                  "id": "custom_command_test",
                  "name": "Test",
                  "phrases": "test me",
                  "steps": [{"type": "SPEAK", "text": "hi"}]
                }
                """);
        assertDoesNotThrow(customCommand::validate);
    }

    @Test
    void aBlankKeyParksTheCommandRatherThanBreakingIt() {
        // A command with no key is kept and shown, and never runs, until the commander gives it one.
        CustomCommandDefinition customCommand = deserialize("""
                {"id": "", "name": "T", "phrases": "p", "steps": [{"type":"SPEAK","text":"x"}]}
                """);
        assertDoesNotThrow(customCommand::validate);
        assertTrue(customCommand.isParked());
        assertNull(customCommand.getActionKey());
    }

    @Test
    void sameContentIgnoresTheIdOnly() {
        List<CustomCommandStep> steps = List.of(new CustomCommandStep(CustomCommandStep.Type.SPEAK, null, 0, "x"));
        CustomCommandDefinition stored = new CustomCommandDefinition(3L, "hail_the_station", "Hail", "", "hail", steps);

        assertTrue(stored.sameContentAs(new CustomCommandDefinition(null, "hail_the_station", "Hail", "", "hail",
                List.of(new CustomCommandStep(CustomCommandStep.Type.SPEAK, null, 0, "x")))));
        assertFalse(stored.sameContentAs(new CustomCommandDefinition(3L, "hail_the_station", "Hail", "", "hail",
                List.of(new CustomCommandStep(CustomCommandStep.Type.SPEAK, null, 0, "y")))));
        assertFalse(stored.sameContentAs(stored.parked()));
    }

    @Test
    void parkingKeepsEverythingButTheKey() {
        List<CustomCommandStep> steps = List.of(new CustomCommandStep(CustomCommandStep.Type.SPEAK, null, 0, "x"));
        CustomCommandDefinition parked =
                new CustomCommandDefinition(3L, "hail_the_station", "Hail", "Hi", "hail", steps).parked();

        assertTrue(parked.isParked());
        assertEquals(3L, parked.getId());
        assertEquals("Hail", parked.getName());
        assertEquals("Hi", parked.getDescription());
        assertEquals(steps, parked.getSteps());
    }

    @Test
    void blankNameIsRejected() {
        CustomCommandDefinition customCommand = deserialize("""
                {"id": "custom_command_x", "name": "", "phrases": "p", "steps": [{"type":"SPEAK","text":"x"}]}
                """);
        assertThrows(IllegalArgumentException.class, customCommand::validate);
    }

    @Test
    void blankPhrasesIsRejected() {
        CustomCommandDefinition customCommand = deserialize("""
                {"id": "custom_command_x", "name": "T", "phrases": "", "steps": [{"type":"SPEAK","text":"x"}]}
                """);
        assertThrows(IllegalArgumentException.class, customCommand::validate);
    }

    @Test
    void emptyStepsIsRejected() {
        CustomCommandDefinition customCommand = deserialize("""
                {"id": "custom_command_x", "name": "T", "phrases": "p", "steps": []}
                """);
        assertThrows(IllegalArgumentException.class, customCommand::validate);
    }

    @Test
    void nullStepInsideListIsRejected() {
        CustomCommandDefinition customCommand = deserialize("""
                {"id": "custom_command_x", "name": "T", "phrases": "p", "steps": [null]}
                """);
        assertThrows(IllegalArgumentException.class, customCommand::validate);
    }

    @Test
    void bindingTapStepWithoutBindingIdIsRejected() {
        CustomCommandDefinition customCommand = deserialize("""
                {"id": "custom_command_x", "name": "T", "phrases": "p",
                 "steps": [{"type":"BINDING_TAP"}]}
                """);
        assertThrows(IllegalArgumentException.class, customCommand::validate);
    }

    @Test
    void speakStepWithoutTextIsRejected() {
        CustomCommandDefinition customCommand = deserialize("""
                {"id": "custom_command_x", "name": "T", "phrases": "p",
                 "steps": [{"type":"SPEAK"}]}
                """);
        assertThrows(IllegalArgumentException.class, customCommand::validate);
    }

    @Test
    void typeTextStepWithBlankTextIsRejected() {
        CustomCommandDefinition customCommand = deserialize("""
                {"id": "custom_command_x", "name": "T", "phrases": "p",
                 "steps": [{"type":"TYPE_TEXT","text":"   "}]}
                """);
        assertThrows(IllegalArgumentException.class, customCommand::validate);
    }

    @Test
    void descriptionIsOptionalAndDefaultsToEmpty() {
        CustomCommandDefinition customCommand = deserialize("""
                {"id": "custom_command_x", "name": "T", "phrases": "p",
                 "steps": [{"type":"SPEAK","text":"ok"}]}
                """);
        assertDoesNotThrow(customCommand::validate);
        assertEquals("", customCommand.getDescription());
    }

    // --- distinctBindingIds() ---

    @Test
    void distinctBindingIdsForBindingTapAndHold() {
        CustomCommandDefinition customCommand = deserialize("""
                {"id":"m","name":"N","phrases":"p","steps":[
                  {"type":"BINDING_TAP","bindingId":"A"},
                  {"type":"BINDING_HOLD","bindingId":"B","durationMs":200}
                ]}""");
        assertEquals(List.of("A", "B"), customCommand.distinctBindingIds());
    }

    @Test
    void distinctBindingIdsDeduplicates() {
        CustomCommandDefinition customCommand = deserialize("""
                {"id":"m","name":"N","phrases":"p","steps":[
                  {"type":"BINDING_TAP","bindingId":"A"},
                  {"type":"BINDING_TAP","bindingId":"A"},
                  {"type":"BINDING_HOLD","bindingId":"B","durationMs":100}
                ]}""");
        assertEquals(List.of("A", "B"), customCommand.distinctBindingIds());
    }

    @Test
    void distinctBindingIdsExcludesDelayAndSpeakAndRunCommand() {
        CustomCommandDefinition customCommand = deserialize("""
                {"id":"m","name":"N","phrases":"p","steps":[
                  {"type":"DELAY","durationMs":500},
                  {"type":"SPEAK","text":"hi"},
                  {"type":"RUN_COMMAND","actionId":"deploy_landing_gear"}
                ]}""");
        assertTrue(customCommand.distinctBindingIds().isEmpty());
    }

    @Test
    void distinctBindingIdsReturnsEmptyWhenNoBindingSteps() {
        CustomCommandDefinition customCommand = deserialize("""
                {"id":"m","name":"N","phrases":"p","steps":[
                  {"type":"SPEAK","text":"hello"}
                ]}""");
        assertTrue(customCommand.distinctBindingIds().isEmpty());
    }

    @Test
    void distinctBindingIdsPreservesFirstOccurrenceOrder() {
        CustomCommandDefinition customCommand = deserialize("""
                {"id":"m","name":"N","phrases":"p","steps":[
                  {"type":"BINDING_TAP","bindingId":"B"},
                  {"type":"BINDING_TAP","bindingId":"A"},
                  {"type":"BINDING_TAP","bindingId":"B"}
                ]}""");
        assertEquals(List.of("B", "A"), customCommand.distinctBindingIds());
    }

    // --- helpers ---

    private CustomCommandDefinition deserialize(String json) {
        // The file format's reader: an old file's "id" stands in for a missing "actionKey".
        return CustomCommandExportImportService.parse("[" + json + "]").getFirst();
    }
}
