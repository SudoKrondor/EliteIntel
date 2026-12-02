package elite.intel.ai.brain.actions.handlers.commands.builtin;

import com.google.gson.JsonObject;
import elite.intel.ai.brain.actions.handlers.commands.IntelCommand;
import elite.intel.ai.brain.actions.handlers.commands.RegisterCommand;
import elite.intel.db.managers.CodexEntryManager;
import elite.intel.gameapi.journal.events.dto.TargetLocation;
import elite.intel.session.PlayerSession;
import elite.intel.session.Status;
import elite.intel.util.StringUtls;

/**
 * Owns its own execution: body migrated 1:1 from the legacy DeleteCodexEntryHandler,
 * routed through CommandRegistry via the self-describing model.
 */
@RegisterCommand
public final class DeleteCodexEntryCommand implements IntelCommand {
    public static final String ID = "delete_codex_entry";

    @Override
    public String llmDescription() {
        return "Delete the currently tracked codex / bio-sample navigation entry and stop tracking it.";
    }


    private final CodexEntryManager codexEntryManager = CodexEntryManager.getInstance();
    private final PlayerSession playerSession = PlayerSession.getInstance();

    @Override
    public String id() {
        return ID;
    }

    /** Touches only the app, so it is still offered with the game closed or at its main menu. */
    @Override
    public boolean needsGameLoaded() {
        return false;
    }

    /**
     * Destroys stored state the commander cannot get back, so VEGA asks before it runs.
     */
    @Override
    public boolean isDangerous() {
        return true;
    }

    /** App-side bookkeeping (no game input); executable in any location. */
    @Override
    public boolean isVisibleForLLM(Status status) {
        return true;
    }

    @Override
    public String execute(JsonObject params, String responseText) {
        TargetLocation tracking = playerSession.getTracking();
        if (tracking != null) {
            codexEntryManager.deleteTrackedEntry(tracking);
            playerSession.setTracking(null);
            return StringUtls.localizedResponse("handler.codex.deleted");
        } else {
            return StringUtls.localizedResponse("handler.codex.noTracking");
        }
    }
}
