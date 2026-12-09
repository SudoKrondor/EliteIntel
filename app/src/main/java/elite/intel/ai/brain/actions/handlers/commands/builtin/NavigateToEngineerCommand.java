package elite.intel.ai.brain.actions.handlers.commands.builtin;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import elite.intel.ai.brain.actions.ActionParameterSpec;
import elite.intel.ai.brain.actions.handlers.commands.IntelCommand;
import elite.intel.ai.brain.actions.handlers.commands.RegisterCommand;
import elite.intel.integration.FrameShiftLink.Engineer;
import elite.intel.session.Status;
import elite.intel.ui.overlay.EngineersCard;
import elite.intel.ui.overlay.HgeCandidatesCard;
import elite.intel.ui.overlay.LocationBookmarkCard;
import elite.intel.util.StringUtls;

import java.util.List;
import java.util.Optional;

/**
 * "Navigate to engineer 2" - plots a route to that engineer on the list FrameShift found (see
 * {@link FindFrameShiftEngineerCommand}) and sets the reminder.
 * <p>
 * Offered while a list is held, unless the bookmark or HGE card is on screen: a numbered list in front of the
 * commander owns "navigate to number 3", and those cards' commands step aside for this one the same way.
 */
@RegisterCommand
public final class NavigateToEngineerCommand implements IntelCommand {
    public static final String ID = "navigate_to_engineer";
    static final String PARAM_KEY = "key";

    private static final List<ActionParameterSpec> PARAMETERS = buildParameters();

    private static List<ActionParameterSpec> buildParameters() {
        ActionParameterSpec key = new ActionParameterSpec(
                PARAM_KEY, "number", true,
                "The engineer's number as shown on the engineer list (1 is the top of the list).",
                List.of("1", "3"),
                "Extract the number the commander said, as digits.");
        key.validate();
        return List.of(key);
    }

    @Override
    public String llmDescription() {
        return "Plot a route to the engineer with number 'key' on the engineer list FrameShift found, and set a reminder there.";
    }

    @Override
    public String id() {
        return ID;
    }

    @Override
    public boolean isVisibleForLLM(Status status) {
        return EngineersCard.getInstance().hasEngineers() && !LocationBookmarkCard.getInstance().isOpen()
                && !HgeCandidatesCard.getInstance().isOpen();
    }

    @Override
    public List<ActionParameterSpec> parameters() {
        return PARAMETERS;
    }

    @Override
    public String execute(JsonObject params, String responseText) {
        JsonElement value = params == null ? null : params.get(PARAM_KEY);
        Integer number = value == null || !value.isJsonPrimitive() ? null : StringUtls.getIntSafely(value.getAsString());
        if (number == null) return StringUtls.localizedResponse("handler.frameshift.findEngineer.invalidNumber");
        EngineersCard card = EngineersCard.getInstance();
        Optional<Engineer> found = card.byNumber(number);
        Optional<EngineersCard.Listed> listed = card.listed();
        if (found.isEmpty() || listed.isEmpty())
            return StringUtls.localizedResponse("handler.frameshift.findEngineer.notFound", String.valueOf(number));
        return FrameShiftEngineers.navigate(found.get(), listed.get());
    }
}
