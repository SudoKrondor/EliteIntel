package elite.intel.ai.brain.actions.handlers.commands.builtin;

import com.google.gson.JsonObject;
import elite.intel.ai.brain.actions.ActionParameterSpec;
import elite.intel.ai.brain.actions.handlers.commands.IntelCommand;
import elite.intel.ai.brain.actions.handlers.commands.RegisterCommand;
import elite.intel.db.managers.TradeProfileManager;
import elite.intel.session.Status;
import elite.intel.util.StringUtls;
import elite.intel.util.TTSFriendlyNumberConverter;

import java.util.List;

/**
 * Owns its own execution: body migrated 1:1 from the legacy ChangeTradeProfileSetStartingBudgetHandler,
 * routed through CommandRegistry via the self-describing model.
 */
@RegisterCommand
public final class TradeProfileSetBudgetCommand implements IntelCommand {
    public static final String ID = "trade_profile_set_budget";

    @Override
    public String llmDescription() {
        return "Set the trade-route search starting budget (available credits) to the amount in 'key'.";
    }


    private static final String PARAM_KEY = "key";

    private static final List<ActionParameterSpec> PARAMETERS = buildParameters();

    private static List<ActionParameterSpec> buildParameters() {
        ActionParameterSpec key = new ActionParameterSpec(
                PARAM_KEY,
                "number",
                true,
                "Starting budget in credits for the trade route profile.",
                List.of("50000000", "1000000"),
                "Extract the credit amount the commander wants to set as the trade budget."
        );
        key.validate();
        return List.of(key);
    }

    @Override
    public String id() {
        return ID;
    }

    /** Touches only the app, so it is still offered with the game closed or at its main menu. */
    @Override
    public boolean needsGameLoaded() {
        return false;
    }

    /** App-side trade-profile setting (no game input); executable in any location. */
    @Override
    public boolean isVisibleForLLM(Status status) {
        return true;
    }

    @Override
    public List<ActionParameterSpec> parameters() {
        return PARAMETERS;
    }

    @Override
    public String execute(JsonObject params, String responseText) {
        Integer budget = StringUtls.getIntSafely(params.get(PARAM_KEY).getAsString());
        if (budget == null) {
            return StringUtls.localizedResponse("handler.tradeProfile.invalidBudget");
        }

        TradeProfileManager manager = TradeProfileManager.getInstance();
        if(manager.setStartingCapitol(budget)) {
            return StringUtls.localizedResponse("handler.tradeProfile.startingBudget",
                    TTSFriendlyNumberConverter.formatCreditsForSpeech(budget));
        }
        return null;
    }
}
