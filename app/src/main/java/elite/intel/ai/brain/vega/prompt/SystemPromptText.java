package elite.intel.ai.brain.vega.prompt;

import elite.intel.ai.brain.vega.model.ThoughtSource;

/** Replaceable source of source-specific static rules, kept injectable for prompt-composer tests. */
public interface SystemPromptText {

    /**
     * The static, slowly-changing instruction block for a thought of the given source. The text is in
     * English by design; only the language rule names the commander's language for spoken output.
     *
     * @param source whether the turn was started by the commander or a game event (rules differ)
     * @return the assembled static instruction text, ending with a newline
     */
    String staticRules(ThoughtSource source);

    /**
     * The EVENT rules for a line spoken to {@code addressee} instead of the commander. The default keeps the
     * commander's rules, for test doubles that do not care who is spoken to.
     */
    default String narrationRulesTo(String addressee) {
        return staticRules(ThoughtSource.EVENT);
    }

    /**
     * The rules for saying one finished announcement in other words. The default is empty, for test doubles that do
     * not care how one is reworded.
     */
    default String rephraseRules() {
        return "";
    }

    /**
     * The line that closes a commander turn's system message, after the facts: the spoken-output language once
     * more. The default is empty, for test doubles that do not care which language is spoken.
     */
    default String closingLanguageRule() {
        return "";
    }

    /**
     * The line that closes a narration turn's user message, after the event data: the spoken-output language once
     * more. The default is empty, for test doubles that do not care which language is spoken.
     */
    default String closingNarrationLanguageRule() {
        return "";
    }

    /**
     * The line that closes a rephrasing turn's user message, after the announcement: the spoken-output language once
     * more. The default is empty, for test doubles that do not care which language is spoken.
     */
    default String closingRephraseLanguageRule() {
        return "";
    }
}
