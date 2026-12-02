package elite.intel.ai.ears;

import elite.intel.ai.brain.i18n.AiActionLocalizations;
import elite.intel.session.SystemSession;

import java.util.Locale;
import java.util.regex.Pattern;

/**
 * The commander's own wake, sleep and bypass words, set on Services' Push To Talk and Other Settings tab.
 * <p>
 * Each one is a word of the user's, not of a commander, and each is empty while the app language's built-in
 * phrases apply. A word set here <b>replaces</b> the built-in ones for its role:
 * <ul>
 *   <li><b>wake</b> - the only phrase that wakes a sleeping VEGA. It wakes her directly, never through the model,
 *       since no model knows that "computer" means wake up;</li>
 *   <li><b>sleep</b> - the only phrase that puts her to sleep, directly as well; the model's sleep tool is withheld
 *       so "go to sleep" no longer does it;</li>
 *   <li><b>bypass</b> - the only prefix, beside VEGA's own name, that passes an order to a sleeping VEGA.</li>
 * </ul>
 * There is never an empty word in force: a blank field means the built-in set, so the gate always has a way open.
 * None of this applies under push-to-talk, where there is no sleep.
 */
public record VoiceGateWords(String wake, String sleep, String bypass) {

    // Everything but letters, digits, marks (the stress accent Russian may carry), apostrophes, hyphens and spaces.
    private static final Pattern NOT_A_WORD_CHARACTER = Pattern.compile("[^\\p{L}\\p{N}\\p{M}'\\- ]");
    private static final Pattern RUNS_OF_SPACE = Pattern.compile("\\s+");

    public VoiceGateWords {
        wake = clean(wake);
        sleep = clean(sleep);
        bypass = clean(bypass);
    }

    /**
     * The words as stored, read from the database each time: a word saved on the Services tab is in force for the
     * very next utterance.
     */
    public static VoiceGateWords current() {
        return SystemSession.getInstance().getStoredVoiceGateWords();
    }

    public boolean hasCustomWake() {
        return !wake.isEmpty();
    }

    public boolean hasCustomSleep() {
        return !sleep.isEmpty();
    }

    public boolean hasCustomBypass() {
        return !bypass.isEmpty();
    }

    /**
     * The wake word in force: the commander's own, or the one of the built-in set the app language suggests.
     */
    public String effectiveWake() {
        return hasCustomWake() ? wake : AiActionLocalizations.defaultWakeWord();
    }

    public String effectiveSleep() {
        return hasCustomSleep() ? sleep : AiActionLocalizations.defaultSleepWord();
    }

    public String effectiveBypass() {
        return hasCustomBypass() ? bypass : AiActionLocalizations.defaultBypassWord();
    }

    /**
     * True when the transcript is the commander's own wake word and nothing else.
     */
    public boolean isCustomWake(String transcript) {
        return hasCustomWake() && matches(wake, transcript);
    }

    /**
     * True when the transcript is the commander's own sleep word and nothing else.
     */
    public boolean isCustomSleep(String transcript) {
        return hasCustomSleep() && matches(sleep, transcript);
    }

    /**
     * Whether a phrase the commander said is the word, ignoring case, punctuation and spacing - what Parakeet writes
     * for "Computer." and what the commander typed as "computer" are the same word.
     */
    public static boolean matches(String word, String transcript) {
        if (transcript == null) return false;
        String spoken = spokenForm(transcript);
        return !spoken.isEmpty() && spoken.equals(spokenForm(word));
    }

    /**
     * The form a word is compared in: lower case, punctuation gone, single spaces.
     */
    public static String spokenForm(String text) {
        return clean(text).toLowerCase(Locale.ROOT);
    }

    private static String clean(String text) {
        if (text == null) return "";
        String kept = NOT_A_WORD_CHARACTER.matcher(text).replaceAll(" ");
        return RUNS_OF_SPACE.matcher(kept).replaceAll(" ").trim();
    }
}
