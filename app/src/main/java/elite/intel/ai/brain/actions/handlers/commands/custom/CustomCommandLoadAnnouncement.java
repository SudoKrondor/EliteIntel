package elite.intel.ai.brain.actions.handlers.commands.custom;

import elite.intel.ai.mouth.subscribers.events.AiVoxResponseEvent;
import elite.intel.eventbus.GameEventBus;
import elite.intel.eventbus.UiBus;
import elite.intel.session.PlayerSession;
import elite.intel.ui.event.AppLogEvent;
import elite.intel.ui.support.CustomCommandAttentionText;
import elite.intel.util.AppPaths;
import elite.intel.util.StringUtls;

import java.util.List;
import java.util.Map;

import static elite.intel.ui.i18n.MultiLingualTextProvider.getText;

/**
 * Announces the custom commands when the services start: how many are ready, and - once, on the start that moved the
 * commands file of an older version into the database - what of that move needs the commander.
 * <p>
 * The move is spoken about only when something needs them: commands flagged in the tab, entries that could not be
 * moved, a file that could not be read, a database that could not store them. A move with nothing wrong says nothing
 * more than the usual count. The app log names each command concerned.
 */
public class CustomCommandLoadAnnouncement {

    private static volatile CustomCommandLoadAnnouncement instance;

    /** WHY: the services can be stopped and started again in one run; the move happened once and is reported once. */
    private boolean moveReported;

    private CustomCommandLoadAnnouncement() {
    }

    public static synchronized CustomCommandLoadAnnouncement getInstance() {
        if (instance == null) instance = new CustomCommandLoadAnnouncement();
        return instance;
    }

    /**
     * Speaks how many custom commands are ready, and reports this start's move of an old commands file the first
     * time it is called.
     */
    public synchronized void announce() {
        String playerName = PlayerSession.getInstance().getVariablePlayerName();
        CustomCommandRegistry registry = CustomCommandRegistry.getInstance();
        int loaded = registry.all().size();
        if (loaded > 0) {
            speak(StringUtls.localizedSpeech("speech.customCommandsLoaded", playerName, loaded));
        }
        if (!moveReported) {
            moveReported = true;
            reportMove(registry.moveOutcome(), registry.all(), playerName);
        }
    }

    private static void reportMove(LegacyCustomCommandMove.Outcome outcome, List<CustomCommandDefinition> commands,
                                   String playerName) {
        switch (outcome.status()) {
            case NONE -> {
            }
            case UNREADABLE -> {
                speak(StringUtls.localizedSpeech("speech.customCommandsMoveUnreadable", playerName));
                log(getText("actions.customCommands.move.unreadable", AppPaths.LEGACY_CUSTOM_COMMANDS_FILE_NAME));
            }
            case FAILED -> {
                speak(StringUtls.localizedSpeech("speech.customCommandsMoveFailed", playerName));
                log(getText("actions.customCommands.move.failed", AppPaths.LEGACY_CUSTOM_COMMANDS_FILE_NAME));
            }
            case MOVED -> reportMoved(outcome, commands, playerName);
        }
    }

    private static void reportMoved(LegacyCustomCommandMove.Outcome outcome, List<CustomCommandDefinition> commands,
                                    String playerName) {
        if (outcome.fromBackup()) {
            speak(StringUtls.localizedSpeech("speech.customCommandsRestoredFromBackup", playerName));
            log(getText("actions.customCommands.load.corruptRestoredFromBackup",
                    AppPaths.LEGACY_CUSTOM_COMMANDS_FILE_NAME));
        }
        Map<Long, List<CustomCommandAttention.Reason>> attention = CustomCommandAttention.of(commands);
        if (!attention.isEmpty()) {
            speak(StringUtls.localizedSpeech("speech.customCommandsNeedAttention", playerName, attention.size()));
            commands.stream()
                    .filter(command -> attention.containsKey(command.getId()))
                    .forEach(command -> attention.get(command.getId()).forEach(reason ->
                            log(getText("actions.customCommands.move.flagged", command.getName(),
                                    CustomCommandAttentionText.reason(reason)))));
        }
        List<CustomCommandIntake.LeftOut> leftOut = outcome.plan().leftOut();
        if (!leftOut.isEmpty()) {
            speak(StringUtls.localizedSpeech("speech.customCommandsLeftOut", playerName, leftOut.size()));
            leftOut.forEach(entry ->
                    log(getText("actions.customCommands.move.leftOut", entry.label(), entry.reason())));
        }
    }

    private static void speak(String text) {
        GameEventBus.publish(new AiVoxResponseEvent(text));
    }

    private static void log(String line) {
        UiBus.publish(new AppLogEvent(line));
    }
}
