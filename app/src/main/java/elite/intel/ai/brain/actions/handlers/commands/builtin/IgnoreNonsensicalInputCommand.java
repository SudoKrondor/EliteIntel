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

    /** Touches only the app, so it is still offered with the game closed or at its main menu. */
    @Override
    public boolean needsGameLoaded() {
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
