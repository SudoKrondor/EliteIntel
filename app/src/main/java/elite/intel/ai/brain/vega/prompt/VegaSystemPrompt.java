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
     * The personality's clause, followed by the voice-cue line when this personality may emote and the voice can
     * make the sound. Both prompts take it here, so a spoken reply and a narrated event follow the same rule.
     */
    static String personalityClause(Crew.Speaker speaker) {
        return speaker.personality().getPersonalityClause() + VoiceCues.rule(speaker.personality());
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
