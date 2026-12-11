package elite.intel.ai.brain.actions.handlers.commands.custom;

import elite.intel.ai.brain.actions.IntelAction;
import elite.intel.ai.brain.i18n.AiActionLocalizations;
import elite.intel.bindforge.io.BindingsMonitor;
import elite.intel.db.managers.CustomCommandManager;
import elite.intel.eventbus.UiBus;
import elite.intel.ui.event.CustomCommandsSummaryChangedEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.*;

/**
 * The running set of custom commands: read from the database ({@link CustomCommandManager}) at startup and again
 * after every change, and handed to everything that shows or runs them.
 * <p>
 * Two views of the set. {@link #all()} is every stored command, for the commands tab, export and backups.
 * {@link #routable()} leaves out the parked ones (no action key), for everything that runs a command: the handler
 * map, the action map, the LLM's tools, the reflex, and the controls VEGA needs bound. A parked command never runs.
 */
public final class CustomCommandRegistry {

    private static final Logger log = LogManager.getLogger(CustomCommandRegistry.class);
    private static final CustomCommandRegistry INSTANCE = new CustomCommandRegistry();

    private volatile List<CustomCommandDefinition> customCommands = Collections.emptyList();
    private volatile LegacyCustomCommandMove.Outcome moveOutcome = LegacyCustomCommandMove.Outcome.NONE;

    private CustomCommandRegistry() {}

    public static CustomCommandRegistry getInstance() {
        return INSTANCE;
    }

    /**
     * The app's start: moves the commands file of an older version into the database if there is one, then
     * {@linkplain #load() reads the set}. Must be called after the database is open and the built-in command registry
     * has loaded (the move parks a command whose key is a built-in's id), and before {@code ResponseRouter} (and
     * therefore {@code CommandHandlerFactory}) is first used.
     * <p>
     * WHY apart from {@link #load()}: the move renames a file in the commander's own data folder, which the database
     * settings of a test run do not redirect. A test that loads the registry must never reach it.
     */
    public void moveLegacyFileAndLoad() {
        moveOutcome = LegacyCustomCommandMove.runIfPresent();
        load();
    }

    /**
     * Reads the set from the database, touching no file.
     */
    public void load() {
        setCustomCommands(CustomCommandManager.getInstance().all());
        log.info("Custom command registry: {} command(s) loaded, {} parked", customCommands.size(),
                customCommands.stream().filter(CustomCommandDefinition::isParked).count());
    }

    /**
     * Reads the set again after a change was stored, and tells the tabs that show it.
     */
    public void reload() {
        load();
        UiBus.publish(new CustomCommandsSummaryChangedEvent(all().size()));
    }

    /** Every stored command, parked ones included, in the order they were added. Empty until {@link #load()}. */
    public List<CustomCommandDefinition> all() {
        return customCommands;
    }

    /** The commands that can run: every stored command but the parked ones. */
    public List<CustomCommandDefinition> routable() {
        return customCommands.stream().filter(command -> !command.isParked()).toList();
    }

    /** What this start's {@link #moveLegacyFileAndLoad()} did with the commands file of an older version. */
    public LegacyCustomCommandMove.Outcome moveOutcome() {
        return moveOutcome;
    }

    /**
     * Adds custom command phrase->id entries to the LLM action map.
     * Called from {@code AiActionsMap.actionMap()} so custom command trigger phrases are known to
     * every consumer of the action map (action reducer, validator, help UI).
     */
    public void contributeToActionMap(Map<String, String> map) {
        Set<String> protectedPhrases = new HashSet<>();
        for (String phrase : map.keySet()) {
            protectedPhrases.add(normalizePhrase(phrase));
        }
        for (CustomCommandDefinition customCommand : routable()) {
            for (String phrase : AiActionLocalizations.splitPhraseGroup(customCommand.getPhrases())) {
                String normalizedPhrase = normalizePhrase(phrase);
                if (protectedPhrases.contains(normalizedPhrase)) {
                    // Graceful degradation: skip conflicting phrase rather than blocking the entire customCommand.
                    // The commands tab flags it (CustomCommandAttention).
                    log.warn("CustomCommand phrase [{}] conflicts with an existing action map entry - phrase skipped", phrase);
                    continue;
                }
                map.put(normalizedPhrase, customCommand.getActionKey());
                protectedPhrases.add(normalizedPhrase);
                log.debug("CustomCommand phrase registered: [{}] -> {}", normalizedPhrase, customCommand.getActionKey());
            }
        }
    }

    /**
     * Case-folds a phrase to the lower-case form STT input is matched against (no synonym rewriting).
     */
    private static String normalizePhrase(String phrase) {
        return phrase == null ? "" : phrase.trim().toLowerCase(Locale.ROOT);
    }

    /**
     * Package-private test seam - injects a known custom command list without the database.
     */
    void setCustomCommands(List<CustomCommandDefinition> customCommands) {
        this.customCommands = customCommands == null ? List.of() : List.copyOf(customCommands);
        // A control a custom command presses is one VEGA needs bound: it joins the missing-binding check, the
        // conflict report and auto-assign. Handed over on every change so that list never trails the set. A parked
        // command presses nothing, so its controls are not needed.
        BindingsMonitor.useCustomCommandControls(routable().stream()
                .flatMap(customCommand -> customCommand.distinctBindingIds().stream())
                .toList());
    }

    /**
     * Registers a {@link CustomCommandHandler} per runnable custom command into the command handler map.
     * Called from {@code CommandHandlerFactory.registerCommandHandlers()} so that
     * {@code ResponseRouter} routes user-defined action IDs through the normal command dispatch path.
     */
    public void contributeToHandlerMap(Map<String, IntelAction> map) {
        Set<String> protectedActionIds = new HashSet<>(map.keySet());
        for (CustomCommandDefinition customCommand : routable()) {
            if (protectedActionIds.contains(customCommand.getActionKey())) {
                log.warn("Custom command actionKey '{}' conflicts with an existing command handler - custom command skipped",
                        customCommand.getActionKey());
                continue;
            }
            map.put(customCommand.getActionKey(), new CustomCommandHandler(customCommand));
            log.debug("Custom command handler registered: {}", customCommand.getActionKey());
        }
    }
}
