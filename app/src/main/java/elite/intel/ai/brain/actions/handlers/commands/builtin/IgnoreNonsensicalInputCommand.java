package elite.intel.ai.brain.actions.handlers.commands.builtin;

import com.google.gson.JsonObject;
import elite.intel.ai.brain.actions.handlers.commands.IntelCommand;
import elite.intel.ai.brain.actions.handlers.commands.RegisterCommand;
import elite.intel.session.Status;

/**
 * Stage-4b self-describing command for "ignore nonsensical input".
 * Intentional
 * no-op, matching the legacy handler 1:1.
 */
@RegisterCommand
public final class IgnoreNonsensicalInputCommand implements IntelCommand {
    public static final String ID = "ignore_nonsensical_input";

    @Override
    public String id() {
        return ID;
    }

    /** One of VEGA's own controls, so it is offered with the game closed, at its main menu or behind another window. */
    @Override
    public boolean needsGameInFocus() {
        return false;
    }

    /** Meta fallback (no game input); executable in any location. */
    @Override
    public boolean isVisibleForLLM(Status status) {
        return true;
    }

    @Override
    public String execute(JsonObject params, String responseText) {
        // do nothing
        return null;
    }
}
