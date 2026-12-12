package elite.intel.ai.brain.actions.handlers.commands.custom;

import com.google.gson.JsonObject;
import elite.intel.ai.brain.actions.IntelAction;
import elite.intel.bindforge.io.BindingsMonitor;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class CustomCommandRegistryTest {

    private final CustomCommandRegistry registry = CustomCommandRegistry.getInstance();

    @BeforeEach
    void resetRegistry() {
        registry.setCustomCommands(List.of());
    }

    @AfterEach
    void restoreRegistry() {
        registry.setCustomCommands(List.of());
    }

    // --- all() and routable() ---

    @Test
    void allIsEmptyAfterReset() {
        assertTrue(registry.all().isEmpty());
        assertTrue(registry.routable().isEmpty());
    }

    @Test
    void setCustomCommandsReplacesExistingList() {
        registry.setCustomCommands(List.of(buildCustomCommand("custom_command_a", "alpha")));
        assertEquals(1, registry.all().size());
        assertEquals("custom_command_a", registry.all().getFirst().getActionKey());

        registry.setCustomCommands(List.of());
        assertTrue(registry.all().isEmpty());
    }

    @Test
    void allIsUnmodifiable() {
        registry.setCustomCommands(List.of(buildCustomCommand("custom_command_a", "alpha")));
        assertThrows(UnsupportedOperationException.class, () -> registry.all().add(null));
    }

    @Test
    void aParkedCommandIsListedButNeverRouted() {
        // A parked command has no key: the tab lists it so the commander can give it one, but nothing may run it.
        CustomCommandDefinition parked = buildCustomCommand(null, "parked phrase");
        registry.setCustomCommands(List.of(parked, buildCustomCommand("custom_command_b", "beta")));

        assertEquals(2, registry.all().size());
        assertEquals(List.of("custom_command_b"),
                registry.routable().stream().map(CustomCommandDefinition::getActionKey).toList());

        Map<String, String> aliases = new LinkedHashMap<>();
        registry.contributeToActionMap(aliases);
        assertFalse(aliases.containsKey("parked phrase"));
        Map<String, IntelAction> handlers = new HashMap<>();
        registry.contributeToHandlerMap(handlers);
        assertEquals(Set.of("custom_command_b"), handlers.keySet());
    }

    // --- contributeToActionMap() ---

    @Test
    void contributeToActionMapAddsAliasEntryForEachCustomCommandPhrase() {
        registry.setCustomCommands(List.of(
                buildCustomCommand("custom_command_a", "do alpha, alpha command"),
                buildCustomCommand("custom_command_b", "do beta")
        ));
        Map<String, String> map = new LinkedHashMap<>();
        registry.contributeToActionMap(map);

        assertEquals("custom_command_a", map.get("do alpha"));
        assertEquals("custom_command_a", map.get("alpha command"));
        assertEquals("custom_command_b", map.get("do beta"));
        assertEquals(3, map.size());
    }

    @Test
    void contributeToActionMapDoesNothingWhenEmpty() {
        Map<String, String> map = new LinkedHashMap<>();
        registry.contributeToActionMap(map);
        assertTrue(map.isEmpty());
    }

    @Test
    void contributeToActionMapDoesNotClearExistingEntries() {
        registry.setCustomCommands(List.of(buildCustomCommand("custom_command_x", "trigger x")));
        Map<String, String> map = new LinkedHashMap<>();
        map.put("existing_phrase", "existing_action");
        registry.contributeToActionMap(map);

        assertEquals("existing_action", map.get("existing_phrase"));
        assertEquals("custom_command_x", map.get("trigger x"));
    }

    @Test
    void contributeToActionMapDoesNotOverrideExistingPhrase() {
        registry.setCustomCommands(List.of(buildCustomCommand("custom_command_x", "existing_phrase, new phrase")));
        Map<String, String> map = new LinkedHashMap<>();
        map.put("existing_phrase", "existing_action");

        registry.contributeToActionMap(map);

        assertEquals("existing_action", map.get("existing_phrase"));
        assertEquals("custom_command_x", map.get("new phrase"));
        assertEquals(2, map.size());
    }

    @Test
    void contributeToActionMapNormalizesCustomCommandPhraseCaseForSttInput() {
        registry.setCustomCommands(List.of(buildCustomCommand("custom_command_case", "Example Custom Command")));
        Map<String, String> map = new LinkedHashMap<>();

        registry.contributeToActionMap(map);

        assertEquals("custom_command_case", map.get("example custom command"));
    }

    // --- contributeToHandlerMap() ---

    @Test
    void contributeToHandlerMapAddsCustomCommandHandlerPerCustomCommand() {
        registry.setCustomCommands(List.of(
                buildCustomCommand("custom_command_a", "phrase_a"),
                buildCustomCommand("custom_command_b", "phrase_b")
        ));
        Map<String, IntelAction> handlers = new HashMap<>();
        registry.contributeToHandlerMap(handlers);

        assertTrue(handlers.containsKey("custom_command_a"));
        assertTrue(handlers.containsKey("custom_command_b"));
        assertInstanceOf(CustomCommandHandler.class, handlers.get("custom_command_a"));
        assertInstanceOf(CustomCommandHandler.class, handlers.get("custom_command_b"));
    }

    @Test
    void contributeToHandlerMapDoesNothingWhenEmpty() {
        Map<String, IntelAction> handlers = new HashMap<>();
        registry.contributeToHandlerMap(handlers);
        assertTrue(handlers.isEmpty());
    }

    @Test
    void contributeToHandlerMapDoesNotOverrideExistingHandler() {
        registry.setCustomCommands(List.of(buildCustomCommand("existing_action", "phrase")));
        IntelAction existingHandler = new IntelAction() {
            @Override
            public String id() {
                return "existing_action";
            }

            @Override
            public JsonObject handle(String action, JsonObject params, String responseText) {
                return null;
            }
        };
        Map<String, IntelAction> handlers = new HashMap<>();
        handlers.put("existing_action", existingHandler);

        registry.contributeToHandlerMap(handlers);

        assertSame(existingHandler, handlers.get("existing_action"));
        assertEquals(1, handlers.size());
    }

    @Test
    void setNullCustomCommandsTreatedAsEmpty() {
        registry.setCustomCommands(null);
        assertTrue(registry.all().isEmpty());
    }

    // --- helpers ---

    // --- required controls ---

    @Test
    void aControlACustomCommandPressesBecomesRequired() {
        // A control a saved custom command taps is one VEGA needs bound: it joins the startup missing check, the
        // conflict report and "Auto-Assign VEGA Required Binds".
        assertFalse(BindingsMonitor.requiredControls().contains("FriendsMenu"), "precondition: not built-in");

        registry.setCustomCommands(List.of(new CustomCommandDefinition(1L, "custom_command_friends", "friends", "",
                "friends", List.of(new CustomCommandStep(CustomCommandStep.Type.BINDING_TAP, "FriendsMenu", 0, null)))));
        assertTrue(BindingsMonitor.requiredControls().contains("FriendsMenu"));
        assertTrue(BindingsMonitor.requiredControls().contains("Hyperspace"), "the built-in half stays");

        registry.setCustomCommands(List.of());
        assertFalse(BindingsMonitor.requiredControls().contains("FriendsMenu"), "a deleted command's control stays required");
    }

    private CustomCommandDefinition buildCustomCommand(String actionKey, String phrases) {
        return new CustomCommandDefinition(null, actionKey, actionKey == null ? "parked" : actionKey, "", phrases,
                List.of(new CustomCommandStep(CustomCommandStep.Type.SPEAK, null, 0, "ok")));
    }
}
