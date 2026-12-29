package elite.intel.ai.brain.i18n.pl;

import elite.intel.ai.brain.i18n.AiActionAliasProvider;

import java.util.Set;

public class PolishAiActionAliases extends AiActionAliasProvider {

    @Override
    public Set<String> wakeBypassPhrases() {
        return Set.of("obudź się", "pobudka", "słuchaj", "słuchaj mnie", "aktywuj się");
    }

    @Override
    public Set<String> listenBypassPrefixes() {
        return Set.of("słuchaj mnie", "słuchaj");
    }

    @Override
    public String defaultWakeWord() {
        return "obudź się";
    }

    @Override
    public String defaultSleepWord() {
        return "idź spać";
    }

    @Override
    public String defaultBypassWord() {
        return "słuchaj";
    }
}
