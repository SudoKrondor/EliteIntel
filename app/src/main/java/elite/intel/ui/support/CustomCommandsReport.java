package elite.intel.ui.support;

import elite.intel.ai.brain.actions.handlers.commands.custom.CustomCommandAttention;
import elite.intel.ai.brain.actions.handlers.commands.custom.CustomCommandDefinition;
import elite.intel.ai.brain.actions.handlers.commands.custom.CustomCommandStep;
import elite.intel.db.managers.CustomCommandManager;
import elite.intel.i18n.Language;

import java.util.List;
import java.util.Map;

/**
 * The commander's custom commands as the database holds them, carried in the support bundle as
 * {@value #REPORT_ENTRY}.
 * <p>
 * WHY: a command that does the wrong thing, or nothing, is often the commander's own command at work, and the
 * database that holds it is not in the bundle. Each command is written with its id, its key or that it is parked,
 * its phrases and steps, and why it needs attention, so a report about the move from an older version's file can be
 * answered from the bundle alone.
 */
public final class CustomCommandsReport {

    public static final String REPORT_ENTRY = "custom_commands.txt";

    private CustomCommandsReport() {
    }

    /**
     * Reads the commands from the database, so the bundle worker calls it, not the EDT.
     */
    public static String render() {
        List<CustomCommandDefinition> commands = CustomCommandManager.getInstance().all();
        return describe(commands, CustomCommandAttention.of(commands));
    }

    static String describe(List<CustomCommandDefinition> commands,
                           Map<Long, List<CustomCommandAttention.Reason>> attention) {
        StringBuilder text = new StringBuilder("Custom commands (Commands > Custom Commands): ")
                .append(commands.size()).append('\n');
        for (CustomCommandDefinition command : commands) {
            text.append('\n')
                    .append('#').append(command.getId()).append(' ')
                    .append(command.isParked() ? "PARKED (no key)" : command.getActionKey())
                    .append(" - ").append(command.getName()).append('\n')
                    .append("  phrases: ").append(command.getPhrases()).append('\n');
            List<CustomCommandStep> steps = command.getSteps();
            for (int i = 0; i < steps.size(); i++) {
                text.append("  step ").append(i + 1).append(": ").append(step(steps.get(i))).append('\n');
            }
            for (CustomCommandAttention.Reason reason : attention.getOrDefault(command.getId(), List.of())) {
                // WHY English: the bundle is read by whoever answers the support case, not by the commander.
                text.append("  needs attention: ").append(CustomCommandAttentionText.reason(Language.EN, reason))
                        .append('\n');
            }
        }
        return text.toString();
    }

    private static String step(CustomCommandStep step) {
        return switch (step.getType()) {
            case BINDING_TAP -> "BINDING_TAP " + step.getBindingId();
            case BINDING_HOLD -> "BINDING_HOLD " + step.getBindingId() + " " + step.getDurationMs() + " ms";
            case DELAY -> "DELAY " + step.getDurationMs() + " ms";
            case SPEAK -> "SPEAK \"" + step.getText() + "\"";
            case TYPE_TEXT -> "TYPE_TEXT \"" + step.getText() + "\"";
            case RAW_KEY -> "RAW_KEY " + (step.getRawKeyModifier() == null ? "" : step.getRawKeyModifier() + "+")
                    + step.getRawKey() + (step.getDurationMs() > 0 ? " " + step.getDurationMs() + " ms" : "");
        };
    }
}
