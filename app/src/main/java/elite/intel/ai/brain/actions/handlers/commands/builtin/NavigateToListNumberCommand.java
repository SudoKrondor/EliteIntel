package elite.intel.ai.brain.actions.handlers.commands.builtin;

import com.google.gson.JsonObject;
import elite.intel.ai.brain.actions.ActionParameterSpec;
import elite.intel.ai.brain.actions.handlers.commands.IntelCommand;
import elite.intel.ai.brain.actions.handlers.commands.RegisterCommand;
import elite.intel.crew.CrewStation;
import elite.intel.session.Status;
import elite.intel.ui.overlay.NumberedCards;
import elite.intel.util.StringUtls;

import java.util.List;

/**
 * "Navigate to number 3" - goes to that number on whichever numbered list is on the overlay: a bookmark, an HGE
 * candidate, an engineer or a Powerplay target (see {@link NumberedCards#navigableOnScreen()}). The list's own command
 * does the work, so the number means exactly what "navigate to engineer 3" would.
 */
@RegisterCommand(station = CrewStation.NAVIGATION)
public final class NavigateToListNumberCommand implements IntelCommand {
    public static final String ID = "navigate_to_list_number";
    static final String PARAM_KEY = "key";

    private static final List<ActionParameterSpec> PARAMETERS = buildParameters();

    private static List<ActionParameterSpec> buildParameters() {
        ActionParameterSpec key = new ActionParameterSpec(
                PARAM_KEY, "number", true,
                "The number as shown on the numbered list on the overlay (1 is the top of the list).",
                List.of("1", "3"),
                "Extract the number the commander said, as digits.");
        key.validate();
        return List.of(key);
    }

    @Override
    public String llmDescription() {
        return "Plot a route to number 'key' on the numbered list on the overlay (bookmarks, HGE candidates, engineers or Powerplay targets), when the commander says only the number.";
    }

    @Override
    public String id() {
        return ID;
    }

    /** Only while such a list is on screen: a bare number means nothing otherwise. */
    @Override
    public boolean isVisibleForLLM(Status status) {
        return NumberedCards.navigableOnScreen().isPresent();
    }

    @Override
    public List<ActionParameterSpec> parameters() {
        return PARAMETERS;
    }

    @Override
    public String execute(JsonObject params, String responseText) {
        return NumberedCards.navigableOnScreen()
                .map(list -> owner(list).execute(params, responseText))
                .orElseGet(() -> StringUtls.localizedResponse("handler.list.notOpen"));
    }

    private static IntelCommand owner(NumberedCards.Navigable list) {
        return switch (list) {
            case BOOKMARKS -> new NavigateToLocationBookmarkCommand();
            case HGE_CANDIDATES -> new NavigateToHgeCandidateCommand();
            case ENGINEERS -> new NavigateToEngineerCommand();
            case POWER_TARGETS -> new NavigateToPowerTargetCommand();
        };
    }
}
