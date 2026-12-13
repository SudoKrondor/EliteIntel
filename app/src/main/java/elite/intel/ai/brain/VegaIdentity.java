package elite.intel.ai.brain;

import elite.intel.crew.CrewStation;

/**
 * The single source of who VEGA is: its name and the identity clause that opens every prompt
 * whose output the commander hears.
 * <p>
 * It is an AI and says so. Earlier prompts pulled in two directions - VEGA prompts called it
 * "the AI serving the commander", while the analysis prompt told the model it <em>was</em> the ship
 * ("You are {shipName}, a ship in Elite Dangerous") - so the same session could answer as a person-shaped
 * crew member in one turn and as the hull in the next. Both now open with this clause: one identity,
 * stated plainly, never hedged and never hidden.
 * <p>
 * Identity is not personality, and neither one is gender. This clause says <em>what it is</em>;
 * {@link ShipPersonality} says how it sounds; the voice the active ship carries decides whether it speaks of
 * itself in feminine or masculine forms ({@code SystemSession.getVoiceGender()}), so nothing here is
 * gendered. Identity and personality are always emitted together - see
 * {@link #identityAndPersonality(CrewStation, ShipPersonality)} - because a personality clause on its own leaves the model
 * to invent the speaker.
 * <p>
 * Aboard a ship whose crew is on, a line one of the AI officers speaks opens with that officer's clause instead
 * ({@link #identityClause(CrewStation)}); the commander's conversation is always VEGA's.
 * <p>
 * Classification-only prompts (the reducers, {@code CustomCommandKeyGenerator}, memory compression) take no
 * identity: nothing they produce is ever spoken.
 */
public final class VegaIdentity {

    // TODO: back VEGA name by GUI/DB settings (see VegaConfig).
    private static final String NAME = "Vega";

    private VegaIdentity() {
    }

    /**
     * VEGA's own name, as written into every prompt.
     * <p>
     * Mixed case on purpose: TTS engines spell out an all-caps token letter by letter.
     */
    public static String name() {
        return NAME;
    }

    /**
     * Who it is, in one sentence pair: an AI, named, placed in the Elite Dangerous galaxy, unembarrassed.
     */
    public static String identityClause() {
        return "You are " + NAME + ", an artificial intelligence: VEGA AI of an independent commander in the Elite Dangerous galaxy.";
    }

    /**
     * Who is speaking for {@code station}: VEGA's own clause for {@link CrewStation#VEGA}, otherwise one of the
     * ship's AI officers, named by its role and never human. The role is the officer's only name. It is told it is
     * not Vega, because the commander calls Vega by name and an officer answering to it would be a second VEGA.
     * <p>
     * The station passed here is the one on duty (see {@code Crew.speaker}): on a ship whose crew is off every
     * station is VEGA, so this is VEGA's clause, word for word.
     */
    public static String identityClause(CrewStation station) {
        if (station.isVega()) {
            return identityClause();
        }
        return "You are " + station.role() + ", an artificial intelligence: one of the AI officers aboard the ship of"
                + " an independent commander in the Elite Dangerous galaxy, serving alongside " + NAME + ". You are not "
                + NAME + ".";
    }

    /**
     * The identity clause followed by the personality clause, in that order.
     */
    public static String identityAndPersonality(CrewStation station, ShipPersonality personality) {
        return identityClause(station) + "\n" + personality.getPersonalityClause();
    }
}
