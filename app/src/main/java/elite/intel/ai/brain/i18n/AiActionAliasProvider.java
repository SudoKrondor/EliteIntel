package elite.intel.ai.brain.i18n;

import java.util.Set;

public abstract class AiActionAliasProvider {

    public abstract Set<String> wakeBypassPhrases();

    /**
     * Listen-type prefixes that can be stripped before forwarding to the AI.
     * E.g. "listen open galaxy map" → "open galaxy map".
     * Pure wake phrases (no content follows) are NOT in this set.
     */
    public abstract Set<String> listenBypassPrefixes();

    /**
     * The wake, sleep and bypass words the Services tab shows when the commander has not set their own: one
     * phrase of each built-in set, the one most worth suggesting. Each must stay in its set.
     */
    public abstract String defaultWakeWord();

    public abstract String defaultSleepWord();

    public abstract String defaultBypassWord();
}
