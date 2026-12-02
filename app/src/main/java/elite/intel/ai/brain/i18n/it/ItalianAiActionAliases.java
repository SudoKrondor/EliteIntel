package elite.intel.ai.brain.i18n.it;

import elite.intel.ai.brain.i18n.AiActionAliasProvider;

import java.util.Set;

public class ItalianAiActionAliases extends AiActionAliasProvider {

    @Override
    public Set<String> wakeBypassPhrases() {
        return Set.of("riattivati", "svegliati", "ascoltami");
    }

    @Override
    public Set<String> listenBypassPrefixes() {
        return Set.of("riattivati", "svegliati", "senti", "ascolta", "ascoltami");
    }

    @Override
    public String defaultWakeWord() {
        return "svegliati";
    }

    @Override
    public String defaultSleepWord() {
        return "vai in standby";
    }

    @Override
    public String defaultBypassWord() {
        return "ascolta";
    }
}
