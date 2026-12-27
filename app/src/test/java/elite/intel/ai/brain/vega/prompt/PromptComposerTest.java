package elite.intel.ai.brain.vega.prompt;

import com.google.gson.JsonArray;
import com.google.gson.JsonParser;
import elite.intel.ai.brain.vega.clarify.PendingClarification;
import elite.intel.ai.brain.vega.llm.AnthropicLlmAdapter;
import elite.intel.ai.brain.vega.llm.GeminiLlmAdapter;
import elite.intel.ai.brain.vega.model.ThoughtSource;
import elite.intel.ai.brain.vega.model.llm.*;
import elite.intel.ai.brain.vega.model.memory.MemoryRecord;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PromptComposerTest {

    private static final String STATIC_MARKER = "<<STATIC RULES>>\n";
    private final PromptComposer composer = new PromptComposer(source -> STATIC_MARKER + source.name());

    private ComposedPrompt composeCommander(List<MemoryRecord> history) {
        return composer.compose(
                ThoughtSource.COMMANDER, "set course to Sol",
                List.of(), List.of(), history, List.of());
    }

    private static LlmMessage currentInput(ComposedPrompt prompt) {
        return prompt.messages().get(prompt.messages().size() - 1);
    }

    @Test
    void emptyHistoryProducesStablePrefixAndCurrentInput() {
        ComposedPrompt prompt = composeCommander(List.of());

        assertEquals(PromptCacheProfile.COMMANDER, prompt.profile());
        assertEquals(2, prompt.messages().size());
        assertEquals(LlmMessageRole.SYSTEM, prompt.messages().get(0).role());
        assertEquals(STATIC_MARKER + "COMMANDER", prompt.messages().get(0).content());
        assertEquals(LlmMessageRole.USER, currentInput(prompt).role());
        assertEquals("set course to Sol", currentInput(prompt).content());
    }

    @Test
    void dialogueRecordReplaysAsOneCompleteRolePair() {
        List<LlmMessage> messages = composeCommander(List.of(
                MemoryRecord.dialogue(Instant.EPOCH, "where are we", "we are in Sol"))).messages();

        assertEquals(4, messages.size());
        assertEquals(LlmMessageRole.USER, messages.get(1).role());
        assertEquals("where are we", messages.get(1).content());
        assertEquals(LlmMessageRole.ASSISTANT, messages.get(2).role());
        assertEquals("we are in Sol", messages.get(2).content());
    }

    @Test
    void queryRecordReplaysAsCompletedCommanderVegaPair() {
        List<LlmMessage> messages = composeCommander(List.of(MemoryRecord.query(
                Instant.EPOCH, "where are we", "in Sol")))
                .messages();

        assertEquals(4, messages.size());
        assertEquals(LlmMessageRole.USER, messages.get(1).role());
        assertEquals("where are we", messages.get(1).content());
        assertEquals(LlmMessageRole.ASSISTANT, messages.get(2).role());
        assertEquals("in Sol", messages.get(2).content());
        assertTrue(messages.get(2).toolCalls().isEmpty());
    }

    @Test
    void completedRecordsNeedNoSyntheticBoundaryRepair() {
        List<LlmMessage> messages = composeCommander(List.of(
                MemoryRecord.dialogue(Instant.EPOCH, "hello", "hello commander"),
                MemoryRecord.query(Instant.ofEpochSecond(1),
                        "cargo?", "empty"))).messages();

        assertEquals(List.of(
                        LlmMessageRole.SYSTEM,
                        LlmMessageRole.USER,
                        LlmMessageRole.ASSISTANT,
                        LlmMessageRole.USER,
                        LlmMessageRole.ASSISTANT,
                        LlmMessageRole.USER),
                messages.stream().map(LlmMessage::role).toList());
        assertTrue(messages.stream().map(LlmMessage::content).filter(java.util.Objects::nonNull)
                .noneMatch(content -> content.contains("<no_reply/>")));
        assertTrue(messages.stream().map(LlmMessage::content).filter(java.util.Objects::nonNull)
                .noneMatch(content -> content.contains("<processing/>")));
    }

    @Test
    void queryHistoryProducesAlternatingAnthropicAndGeminiTurns() {
        ComposedPrompt prompt = composeCommander(List.of(
                MemoryRecord.query(Instant.EPOCH, "cargo?", "empty")));
        LlmRequest request = new LlmRequest(
                "request", prompt.messages(), List.of(), PromptCacheProfile.COMMANDER);

        JsonArray anthropicMessages = JsonParser.parseString(
                        new AnthropicLlmAdapter().buildRequestBody(request))
                .getAsJsonObject().getAsJsonArray("messages");
        assertEquals(List.of("user", "assistant", "user"), roles(anthropicMessages));

        JsonArray geminiContents = JsonParser.parseString(
                        new GeminiLlmAdapter().buildRequestBody(request))
                .getAsJsonObject().getAsJsonArray("contents");
        assertEquals(List.of("user", "model", "user"), roles(geminiContents));
    }

    private static List<String> roles(JsonArray turns) {
        List<String> roles = new ArrayList<>(turns.size());
        turns.forEach(turn -> roles.add(turn.getAsJsonObject().get("role").getAsString()));
        return List.copyOf(roles);
    }

    @Test
    void factsEndTheSystemMessageWhilePendingClarificationStaysWithCurrentInput() {
        PendingClarification pending = new PendingClarification(
                "set_speed", "amount", "set speed", "By how much?", Instant.MAX);
        ComposedPrompt prompt = composer.compose(
                ThoughtSource.COMMANDER, "fifty percent",
                List.of(), List.of(), List.of(),
                List.of(new Fact("fuel is low <10%", "event")), pending);

        assertEquals(2, prompt.messages().size());
        String system = prompt.messages().getFirst().content();
        String current = currentInput(prompt).content();
        assertTrue(system.endsWith("<facts>\n"
                + "  <fact id=\"1\" source=\"event\">fuel is low &lt;10%</fact>\n"
                + "</facts>\n"));
        assertFalse(current.contains("<facts>"));
        assertTrue(current.contains("<pending_clarification>"));
        assertTrue(current.contains("<action_id>set_speed</action_id>"));
        assertTrue(current.contains("<commander_input>\nfifty percent"));
    }

    @Test
    void closingLanguageRuleEndsTheCommanderSystemMessageAfterTheFacts() {
        PromptComposer withClosing = new PromptComposer(new SystemPromptText() {
            @Override
            public String staticRules(ThoughtSource source) {
                return STATIC_MARKER + source.name();
            }

            @Override
            public String closingLanguageRule() {
                return "<<CLOSING>>\n";
            }
        });

        String withFacts = withClosing.compose(ThoughtSource.COMMANDER, "status",
                List.of(), List.of(), List.of(), List.of(new Fact("in supercruise", "situation")))
                .messages().getFirst().content();
        assertTrue(withFacts.endsWith("</facts>\n<<CLOSING>>\n"));

        String withoutFacts = withClosing.compose(ThoughtSource.COMMANDER, "status",
                List.of(), List.of(), List.of(), List.of()).messages().getFirst().content();
        assertEquals(STATIC_MARKER + "COMMANDER\n<<CLOSING>>\n", withoutFacts);

        String narration = withClosing.compose(ThoughtSource.EVENT, "fuel low",
                List.of(), List.of(), List.of(), List.of()).messages().getFirst().content();
        assertFalse(narration.contains("<<CLOSING>>"), "narration closes its user message with a rule of its own");
    }

    /**
     * The narration's last words name the spoken language, after any quote in the event data: a pirate's hail quoted
     * in the game client's language pulled the reply into that language (support bundle U6G74D).
     */
    @Test
    void closingNarrationLanguageRuleEndsTheEventUserMessage() {
        PromptComposer withClosing = new PromptComposer(new SystemPromptText() {
            @Override
            public String staticRules(ThoughtSource source) {
                return STATIC_MARKER + source.name();
            }

            @Override
            public String closingNarrationLanguageRule() {
                return "<<NARRATION CLOSING>>\n";
            }
        });
        String event = PromptXml.element("event_data", "Pirate radioed us: \"Nice cargo\"");

        ComposedPrompt toCommander = withClosing.compose(ThoughtSource.EVENT, event,
                List.of(), List.of(), List.of(), List.of());
        assertEquals(event + "\n\n<<NARRATION CLOSING>>\n", currentInput(toCommander).content());

        ComposedPrompt toPirate = withClosing.compose(ThoughtSource.EVENT, event,
                List.of(), List.of(), List.of(), List.of(), null, "RayRay");
        assertEquals(event + "\n\n<<NARRATION CLOSING>>\n", currentInput(toPirate).content());

        ComposedPrompt commanderTurn = withClosing.compose(ThoughtSource.COMMANDER, "status",
                List.of(), List.of(), List.of(), List.of());
        assertTrue(commanderTurn.messages().stream()
                .noneMatch(message -> message.content().contains("<<NARRATION CLOSING>>")));
    }

    @Test
    void factsDoNotWrapTheCommanderInput() {
        ComposedPrompt prompt = composer.compose(
                ThoughtSource.COMMANDER, "set speed to fifty percent",
                List.of(), List.of(), List.of(), List.of(new Fact("in supercruise", "situation")));

        assertEquals("set speed to fifty percent", currentInput(prompt).content());
        assertTrue(prompt.messages().getFirst().content().endsWith("</facts>\n"));
    }

    @Test
    void eventSourceUsesNarrationProfileAndOnlySystemTools() {
        LlmToolDefinition speak = new LlmToolDefinition("speak", "d", "", List.of());
        ComposedPrompt prompt = composer.compose(
                ThoughtSource.EVENT, PromptXml.element("event_data", "fuel reserve critical"),
                List.of(new LlmToolDefinition("ignored", "d", "", List.of())),
                List.of(speak), List.of(MemoryRecord.dialogue(
                        Instant.EPOCH, "invented old state", "fuel is full")), List.of());

        assertEquals(PromptCacheProfile.NARRATION, prompt.profile());
        assertEquals(2, prompt.messages().size());
        assertEquals(STATIC_MARKER + "EVENT", prompt.messages().get(0).content());
        assertEquals(PromptXml.element("event_data", "fuel reserve critical"), currentInput(prompt).content());
        assertTrue(prompt.messages().stream().noneMatch(message -> message.content().contains("fuel is full")));
        assertEquals(List.of(speak), prompt.tools());
    }

    @Test
    void factSourceIdCannotBreakTheContextMarkup() {
        assertThrows(IllegalArgumentException.class, () -> new Fact("text", "event\" injected=\"true"));
    }

    @Test
    void selectedGameToolsPrecedeSystemTools() {
        LlmToolDefinition game = new LlmToolDefinition("set_course", "d", "", List.of());
        LlmToolDefinition system = new LlmToolDefinition("speak", "d", "", List.of());

        ComposedPrompt prompt = composer.compose(
                ThoughtSource.COMMANDER, "go", List.of(game), List.of(system), List.of(), List.of());

        assertEquals(List.of(game, system), prompt.tools());
    }
}
