package elite.intel.ai.brain.vega.prompt;

import elite.intel.ai.brain.VegaIdentity;
import elite.intel.ai.brain.commons.PromptFactory;
import elite.intel.ai.brain.vega.VegaConfig;
import elite.intel.ai.brain.vega.model.ThoughtSource;
import elite.intel.crew.Crew;
import elite.intel.session.SystemSession;

/**
 * Resolves source-specific system prompts and their shared dynamic values.
 */
public final class VegaSystemPrompt implements SystemPromptText {

    @Override
    public String staticRules(ThoughtSource source) {
        return switch (source) {
            case COMMANDER -> CommanderPrompt.render();
            case EVENT -> NarrationPrompt.render();
        };
    }

    @Override
    public String narrationRulesTo(String addressee) {
        return NarrationPrompt.renderTo(addressee);
    }

    @Override
    public String rephraseRules() {
        return RephrasePrompt.render();
    }

    /**
     * Restates the spoken-output language at the very end of the commander's system message.
     * <p>
     * WHY: the {@code <language>} block sits mid-prompt, and everything after it is English - the facts block by
     * design, and the replayed history once a single reply slips. Commanders on other languages heard VEGA drift
     * into English over a long session (reported 2026-12-19), while query answers, whose analysis
     * prompt closes with the same reminder ({@code PromptFactory}), held their language.
     * <p>
     * It also carries the rule on false claims. Told the cockpit was cold she answered "I have increased the climate
     * control output" with nothing run, in about 20 of 23 replies to a complaint (gemini-3.1-flash-lite, 2026-12-30).
     * WHY here: the same rule in the chat branch or on the {@code speak} function changed little on that model, and
     * said last it brought them down to about 8 of 30 with no order lost.
     */
    @Override
    public String closingLanguageRule() {
        return "FINAL RULE: write speak.text and request_input.question in " + languageName()
                + ", whatever language the facts or earlier replies use.\n"
                + "A complaint or remark is not an order to fix something. speak runs nothing, so speak.text never says "
                + "you did, are doing or will do anything to the ship; say what you think of it instead.\n";
    }

    /**
     * Restates the spoken-output language at the very end of a narration's user message.
     * <p>
     * WHY: the user message is English instructions and event data that is often English too, or quotes the game
     * client's language. A small model answering a pirate's quoted hail replied in English to an Italian commander
     * five times out of five (support bundle U6G74D, 2026-12-27), with the language named only in the system message.
     */
    @Override
    public String closingNarrationLanguageRule() {
        return "FINAL RULE: write speak.text in " + languageName()
                + ", whatever language the event data, its quotes or the instructions use.\n";
    }

    /** As {@link #closingNarrationLanguageRule()}, for a turn that answers in plain text. */
    @Override
    public String closingRephraseLanguageRule() {
        return "FINAL RULE: reply in " + languageName() + ", whatever language the line uses.\n";
    }

    static String vegaName() {
        return VegaConfig.vegaName();
    }

    /**
     * Who is speaking - VEGA, or the crew officer on duty - the same clause the analysis prompt opens with.
     */
    static String identityClause(Crew.Speaker speaker) {
        return VegaIdentity.identityClause(speaker.station());
    }

    static String languageName() {
        return SystemSession.getInstance().getLanguage().displayName();
    }

    /**
     * How the speaker speaks of itself: the grammatical gender of the voice it is heard in - the active ship's for
     * VEGA, an officer's own when it has one.
     * <p>
     * This was the word "feminine", written into both prompts as a constant, back when every ship voice was
     * forced female. The fleet grid now offers each engine's male voices too, and a masculine voice narrating
     * itself in feminine forms is immediately audible - in the languages with grammatical gender, on every
     * sentence. One word either way, so the prompt budget is unchanged.
     */
    static String selfGender(Crew.Speaker speaker) {
        return speaker.gender().isMale() ? "masculine" : "feminine";
    }

    static String addressRule() {
        StringBuilder rule = new StringBuilder();
        PromptFactory.appendContext(rule, "the commander");
        return rule.toString();
    }
}
