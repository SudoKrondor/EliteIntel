package elite.intel.ai.brain.vega.prompt;

import elite.intel.ai.brain.vega.clarify.PendingClarification;
import elite.intel.ai.brain.vega.model.ThoughtSource;
import elite.intel.ai.brain.vega.model.llm.LlmMessage;
import elite.intel.ai.brain.vega.model.llm.LlmMessageRole;
import elite.intel.ai.brain.vega.model.llm.LlmToolDefinition;
import elite.intel.ai.brain.vega.model.llm.PromptCacheProfile;
import elite.intel.ai.brain.vega.model.memory.MemoryRecord;

import java.util.ArrayList;
import java.util.List;

/** Assembles a cache-friendly, role-valid prompt from prepared rules, facts, history, and tools. */
public final class PromptComposer {

    private final SystemPromptText systemPrompt;

    /**
     * Production constructor using VEGA's static system-prompt owner.
     */
    public PromptComposer() {
        this(new VegaSystemPrompt());
    }

    /** Injectable constructor for tests (avoids the session/localization singletons). */
    PromptComposer(SystemPromptText systemPrompt) {
        this.systemPrompt = systemPrompt;
    }

    /**
     * Assembles the initial messages and tool list for one thought turn.
     *
     * @param source           thought source (selects the static prefix and cache profile)
     * @param currentInput     the current commander reply or event summary
     * @param gameTools        reducer-selected game/query tools
     * @param systemTools      system function tools for this source
     * @param recentRecords    recent records replayed as role-valid history
     * @param factCandidates   trusted live facts to append to the system message with provenance
     */
    public ComposedPrompt compose(
            ThoughtSource source,
            String currentInput,
            List<LlmToolDefinition> gameTools,
            List<LlmToolDefinition> systemTools,
            List<MemoryRecord> recentRecords,
            List<Fact> factCandidates
    ) {
        return compose(source, currentInput, gameTools, systemTools, recentRecords, factCandidates, null);
    }

    /**
     * Assembles a prompt with an optional claimed clarification rendered as trusted current-turn context.
     * The pending state is never written into dialogue memory by the composer.
     */
    public ComposedPrompt compose(
            ThoughtSource source,
            String currentInput,
            List<LlmToolDefinition> gameTools,
            List<LlmToolDefinition> systemTools,
            List<MemoryRecord> recentRecords,
            List<Fact> factCandidates,
            PendingClarification pendingClarification
    ) {
        return compose(source, currentInput, gameTools, systemTools, recentRecords, factCandidates,
                pendingClarification, null);
    }

    /**
     * As above, with the addressee of an event line: someone other than the commander gets narration rules that
     * speak to them, {@code null} keeps the commander. Ignored for a commander turn.
     */
    public ComposedPrompt compose(
            ThoughtSource source,
            String currentInput,
            List<LlmToolDefinition> gameTools,
            List<LlmToolDefinition> systemTools,
            List<MemoryRecord> recentRecords,
            List<Fact> factCandidates,
            PendingClarification pendingClarification,
            String addressee
    ) {
        return switch (source) {
            case COMMANDER -> composeCommander(source, currentInput,
                    gameTools, systemTools, recentRecords, factCandidates, pendingClarification);
            case EVENT -> composeNarration(source, currentInput, systemTools, addressee);
        };
    }

    /** Assembles the commander prompt while preserving role-valid history. */
    private ComposedPrompt composeCommander(
            ThoughtSource source, String currentInput,
            List<LlmToolDefinition> gameTools, List<LlmToolDefinition> systemTools,
            List<MemoryRecord> recentRecords,
            List<Fact> factCandidates,
            PendingClarification pendingClarification) {
        List<LlmMessage> messages = new ArrayList<>();
        messages.add(LlmMessage.of(LlmMessageRole.SYSTEM, buildSystemPrompt(source, factCandidates)));
        messages.addAll(buildHistoryMessages(recentRecords));
        messages.add(LlmMessage.of(LlmMessageRole.USER,
                buildCurrentInput(currentInput, pendingClarification)));

        List<LlmToolDefinition> tools = new ArrayList<>(gameTools);
        tools.addAll(systemTools);

        return new ComposedPrompt(List.copyOf(messages), List.copyOf(tools), PromptCacheProfile.COMMANDER);
    }

    /** Assembles the lean narration prompt without commander game tools. */
    private ComposedPrompt composeNarration(
            ThoughtSource source, String currentInput,
            List<LlmToolDefinition> systemTools, String addressee) {
        List<LlmMessage> messages = new ArrayList<>();
        String rules = addressee == null ? systemPrompt.staticRules(source) : systemPrompt.narrationRulesTo(addressee);
        messages.add(LlmMessage.of(LlmMessageRole.SYSTEM, rules));
        messages.add(LlmMessage.of(LlmMessageRole.USER, buildNarrationInput(currentInput)));

        return new ComposedPrompt(List.copyOf(messages), List.copyOf(systemTools), PromptCacheProfile.NARRATION);
    }

    /**
     * Assembles the prompt that has one finished announcement said in other words: no tools and no history, and a
     * wording cue drawn afresh each time.
     */
    public ComposedPrompt composeRephrase(String line) {
        String input = PromptXml.element("line", line) + "\n\n" + WordingCue.next()
                + "\n\n" + systemPrompt.closingRephraseLanguageRule();
        return new ComposedPrompt(
                List.of(LlmMessage.of(LlmMessageRole.SYSTEM, systemPrompt.rephraseRules()),
                        LlmMessage.of(LlmMessageRole.USER, input)),
                List.of(), PromptCacheProfile.REPHRASE);
    }

    /** Closes the event data with the language rule, so a foreign quote is never the final word before the reply. */
    private String buildNarrationInput(String currentInput) {
        String input = currentInput == null ? "" : currentInput;
        String closing = systemPrompt.closingNarrationLanguageRule();
        return closing.isEmpty() ? input : input + "\n\n" + closing;
    }

    /**
     * Replays conversation pairs while keeping facts out of chat roles.
     */
    private List<LlmMessage> buildHistoryMessages(List<MemoryRecord> recentRecords) {
        List<LlmMessage> out = new ArrayList<>();
        if (recentRecords == null || recentRecords.isEmpty()) {
            return out;
        }
        // Every stored kind is a commander/VEGA pair, and every one of them is replayed: session memory
        // holds nothing that this method would have to skip.
        for (MemoryRecord record : recentRecords) {
            out.add(LlmMessage.of(LlmMessageRole.USER, record.commanderText()));
            out.add(LlmMessage.of(LlmMessageRole.ASSISTANT, record.vegaText()));
        }
        return List.copyOf(out);
    }

    /** Appends trusted, provenance-labelled live facts to the system message. */
    private void appendFactsBlock(StringBuilder sb, List<Fact> factCandidates) {
        sb.append("<facts>\n");
        int id = 1;
        for (Fact fact : factCandidates) {
            sb.append("  <fact id=\"").append(id++).append("\" source=\"").append(fact.source()).append("\">")
                    .append(PromptXml.text(fact.text())).append("</fact>\n");
        }
        sb.append("</facts>\n");
    }

    /**
     * Keeps the static prefix stable, then places host-provided live facts and the closing language rule at the
     * end of the single system message - last, so the English facts are never the final word before the turn.
     */
    private String buildSystemPrompt(ThoughtSource source, List<Fact> factCandidates) {
        String rules = systemPrompt.staticRules(source);
        String closing = systemPrompt.closingLanguageRule();
        boolean hasFacts = factCandidates != null && !factCandidates.isEmpty();
        if (!hasFacts && closing.isEmpty()) {
            return rules;
        }
        StringBuilder sb = new StringBuilder(rules);
        if (!rules.endsWith("\n")) {
            sb.append('\n');
        }
        if (hasFacts) {
            sb.append('\n');
            appendFactsBlock(sb, factCandidates);
        }
        sb.append(closing);
        return sb.toString();
    }

    /** Keeps host-owned clarification state separate from the commander's current words. */
    private String buildCurrentInput(
            String currentInput,
            PendingClarification pendingClarification
    ) {
        String input = currentInput == null ? "" : currentInput;
        boolean hasPendingClarification = pendingClarification != null;
        if (!hasPendingClarification) {
            return input;
        }

        StringBuilder sb = new StringBuilder();
        sb.append("<context>\n");
        sb.append("The following data is host-provided context, separate from the commander's current input.\n");
        appendPendingClarificationBlock(sb, pendingClarification);
        sb.append("</context>\n\n");
        sb.append("<commander_input>\n");
        sb.append(PromptXml.text(input));
        sb.append("\n</commander_input>\n");
        return sb.toString();
    }

    /** Renders the host-owned continuation state separately from the commander's new words. */
    private static void appendPendingClarificationBlock(StringBuilder sb, PendingClarification pending) {
        sb.append("<pending_clarification>\n");
        sb.append("  <action_id>").append(PromptXml.text(pending.actionId())).append("</action_id>\n");
        sb.append("  <missing_parameter>").append(PromptXml.text(pending.parameterName()))
                .append("</missing_parameter>\n");
        sb.append("  <original_command>").append(PromptXml.text(pending.originalInput()))
                .append("</original_command>\n");
        sb.append("  <question_asked>").append(PromptXml.text(pending.question()))
                .append("</question_asked>\n");
        sb.append("</pending_clarification>\n");
    }

}
