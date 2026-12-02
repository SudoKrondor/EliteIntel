package elite.intel.ai.brain.i18n.fr;

import elite.intel.ai.brain.i18n.AiActionAliasProvider;

import java.util.Set;

public class FrenchAiActionAliases extends AiActionAliasProvider {

    @Override
    public Set<String> wakeBypassPhrases() {
        return Set.of("réveille-toi", "réveille toi", "reveille-toi", "reveille toi", "écoute", "ecoute", "écoute commande vocale", "ecoute commande vocale", "écoute les commandes vocales", "ecoute les commandes vocales");
    }

    @Override
    public Set<String> listenBypassPrefixes() {
        return Set.of("écoute-moi", "écoute moi", "ecoute-moi", "ecoute moi", "écoute", "ecoute");
    }

    @Override
    public String defaultWakeWord() {
        return "réveille-toi";
    }

    @Override
    public String defaultSleepWord() {
        return "mode veille";
    }

    @Override
    public String defaultBypassWord() {
        return "écoute";
    }
}
