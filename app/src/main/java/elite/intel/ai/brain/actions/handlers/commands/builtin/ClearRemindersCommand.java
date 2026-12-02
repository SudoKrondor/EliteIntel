package elite.intel.ai.brain.actions.handlers.commands.builtin;

import com.google.gson.JsonObject;
import elite.intel.ai.brain.actions.handlers.commands.IntelCommand;
import elite.intel.ai.brain.actions.handlers.commands.RegisterCommand;
import elite.intel.db.managers.CommoditySearchResultManager;
import elite.intel.db.managers.MonetizeRouteManager;
import elite.intel.db.managers.ReminderManager;
import elite.intel.db.managers.TimedReminderManager;
import elite.intel.session.Status;
import elite.intel.util.StringUtls;

/**
 * Owns its own execution: body migrated 1:1 from the legacy ClearReminderHandler,
 * routed through CommandRegistry via the self-describing model.
 */
@RegisterCommand
public final class ClearRemindersCommand implements IntelCommand {
    public static final String ID = "clear_reminders";

    @Override
    public String llmDescription() {
        return "Delete every reminder: the saved destination/target reminder, all timed reminders, the "
                + "monetize-route reminder, and the last commodity search result.";
    }


    private final ReminderManager destinationReminder = ReminderManager.getInstance();
    private final MonetizeRouteManager monetizeRouteManager = MonetizeRouteManager.getInstance();
    private final CommoditySearchResultManager commoditySearchResult = CommoditySearchResultManager.getInstance();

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
        destinationReminder.clear();
        monetizeRouteManager.clear();
        // The twin of the destination reminder: written by the same search, and its overlay card would
        // otherwise outlive the sentence the commander just asked to be rid of.
        commoditySearchResult.clear();
        TimedReminderManager.getInstance().clearAll();
        return StringUtls.localizedResponse("handler.reminder.cleared");
    }
}
