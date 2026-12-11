package elite.intel.ai.brain.vega.llm;

import elite.intel.ai.brain.vega.model.llm.LlmRequest;
import elite.intel.ai.brain.vega.model.llm.LlmResult;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeoutException;
import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.*;

class CustomCommandKeyGeneratorTest {

    /**
     * Fake gateway: only the plain-text compression turn is used by the generator.
     */
    private static LlmGateway gatewayReturning(Function<LlmRequest, String> text) {
        return new LlmGateway() {
            @Override
            public CompletableFuture<LlmResult> submit(LlmRequest request) {
                throw new UnsupportedOperationException("not used");
            }

            @Override
            public CompletableFuture<String> completePlainText(LlmRequest request) {
                return CompletableFuture.completedFuture(text.apply(request));
            }
        };
    }

    @Test
    void mapsModelOutputToSanitizedSnakeCaseKey() throws Exception {
        LlmGateway gateway = gatewayReturning(request -> "select_suit_specific_tool");
        String key = CustomCommandKeyGenerator.generate(gateway,
                "выбрать специальный инструмент скафандра, выбрать инструмент", List.of());
        assertEquals("select_suit_specific_tool", key);
    }

    @Test
    void sanitizesNoisyModelOutput() throws Exception {
        // The model wrapped the key in quotes / a sentence despite instructions; sanitize folds it clean.
        LlmGateway gateway = gatewayReturning(request -> "\"Navigate To Mission\".");
        String key = CustomCommandKeyGenerator.generate(gateway, "лететь к миссии", List.of());
        assertEquals("navigate_to_mission", key);
    }

    /**
     * A key the model has already given another command means the phrases name the same intent; a suffixed
     * twin ("go_to_mission_2") would be a sibling tool the router cannot tell apart, so it is refused.
     */
    @Test
    void refusesAKeyAnotherCommandAlreadyOwns() {
        LlmGateway gateway = gatewayReturning(request -> "go_to_mission");
        CustomCommandKeyGenerator.KeyGenerationException failure = assertThrows(
                CustomCommandKeyGenerator.KeyGenerationException.class,
                () -> CustomCommandKeyGenerator.generate(gateway, "go to the mission", List.of("GO_TO_MISSION")));
        // Named as the commander's own command holds it.
        assertTrue(failure.getMessage().contains("'GO_TO_MISSION'"), failure.getMessage());
    }

    @Test
    void refusesAKeyAlmostTheSameAsOneAnotherCommandOwns() {
        LlmGateway reordered = gatewayReturning(request -> "mission_go_to_the");
        LlmGateway numbered = gatewayReturning(request -> "go_to_mission_2");

        assertThrows(CustomCommandKeyGenerator.KeyGenerationException.class,
                () -> CustomCommandKeyGenerator.generate(reordered, "go to the mission", List.of("go_to_mission")));
        assertThrows(CustomCommandKeyGenerator.KeyGenerationException.class,
                () -> CustomCommandKeyGenerator.generate(numbered, "go to the mission", List.of("go_to_mission")));
    }

    @Test
    void acceptsAKeyThatDiffersInAMeaningfulWord() {
        LlmGateway gateway = gatewayReturning(request -> "lights_off");

        assertDoesNotThrow(() -> CustomCommandKeyGenerator.generate(gateway, "lights off", List.of("lights_on")));
    }

    @Test
    void sendsThePhrasesAsTheUserMessage() throws Exception {
        String[] seen = new String[1];
        LlmGateway gateway = gatewayReturning(request -> {
            seen[0] = request.messages().get(request.messages().size() - 1).content();
            return "test_key";
        });
        CustomCommandKeyGenerator.generate(gateway, "жечь топливо, форсаж", List.of());
        assertEquals("жечь топливо, форсаж", seen[0]);
    }

    @Test
    void blankModelOutputRaisesKeyGenerationException() {
        LlmGateway gateway = gatewayReturning(request -> "   ");
        assertThrows(CustomCommandKeyGenerator.KeyGenerationException.class,
                () -> CustomCommandKeyGenerator.generate(gateway, "go to mission", List.of()));
    }

    @Test
    void nullModelOutputRaisesKeyGenerationException() {
        // A provider/transport error surfaces as null from the plain-text turn; must not yield a fallback key.
        LlmGateway gateway = gatewayReturning(request -> null);
        assertThrows(CustomCommandKeyGenerator.KeyGenerationException.class,
                () -> CustomCommandKeyGenerator.generate(gateway, "go to mission", List.of()));
    }

    @Test
    void gatewayDeadlineKeepsTheSpecificTimeoutMessage() {
        LlmGateway gateway = new LlmGateway() {
            @Override
            public CompletableFuture<LlmResult> submit(LlmRequest request) {
                throw new UnsupportedOperationException("not used");
            }

            @Override
            public CompletableFuture<String> completePlainText(LlmRequest request) {
                return CompletableFuture.failedFuture(new TimeoutException("logical deadline"));
            }
        };

        CustomCommandKeyGenerator.KeyGenerationException failure = assertThrows(
                CustomCommandKeyGenerator.KeyGenerationException.class,
                () -> CustomCommandKeyGenerator.generate(gateway, "go to mission", List.of()));
        assertTrue(failure.getMessage().contains("did not respond in time"));
    }

    @Test
    void blankPhrasesRaiseWithoutCallingTheModel() {
        LlmGateway gateway = gatewayReturning(request -> {
            throw new AssertionError("model must not be called for blank phrases");
        });
        assertThrows(CustomCommandKeyGenerator.KeyGenerationException.class,
                () -> CustomCommandKeyGenerator.generate(gateway, "   ", List.of()));
    }
}
