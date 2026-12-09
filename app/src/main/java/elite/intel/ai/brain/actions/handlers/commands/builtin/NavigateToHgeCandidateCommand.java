package elite.intel.ai.brain.actions.handlers.commands.builtin;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import elite.intel.ai.brain.actions.ActionParameterSpec;
import elite.intel.ai.brain.actions.handlers.commands.IntelCommand;
import elite.intel.ai.brain.actions.handlers.commands.RegisterCommand;
import elite.intel.gameapi.inputs.RoutePlotter;
import elite.intel.integration.FrameShiftLink.HgeSystem;
import elite.intel.session.PlayerSession;
import elite.intel.session.Status;
import elite.intel.ui.overlay.EngineersCard;
import elite.intel.ui.overlay.HgeCandidatesCard;
import elite.intel.ui.overlay.LocationBookmarkCard;
import elite.intel.util.StringUtls;

import java.util.List;
import java.util.Optional;

/**
 * "Navigate to HGE candidate 3" - plots a route to that system on the list FrameShift found (see
 * {@link FrameShiftFindHgeCommand}).
 * <p>
 * Offered while a list is held, unless the bookmark or engineer card is on screen: a numbered list in front of the
 * commander owns "navigate to number 3", and {@link NavigateToLocationBookmarkCommand} and
 * {@link NavigateToEngineerCommand} step aside the same way.
 */
@RegisterCommand
public final class NavigateToHgeCandidateCommand implements IntelCommand {
    public static final String ID = "navigate_to_hge_candidate";
    static final String PARAM_KEY = "key";

    private static final List<ActionParameterSpec> PARAMETERS = buildParameters();

    private static List<ActionParameterSpec> buildParameters() {
        ActionParameterSpec key = new ActionParameterSpec(
                PARAM_KEY, "number", true,
                "The candidate system's number as shown on the HGE candidate list (1 is the top of the list).",
                List.of("1", "3"),
                "Extract the number the commander said, as digits.");
        key.validate();
        return List.of(key);
    }

    @Override
    public String llmDescription() {
        return "Plot a route to the High Grade Emissions candidate system with number 'key' (the number shown on the HGE candidate list).";
    }

    @Override
    public String id() {
        return ID;
    }

    @Override
    public boolean isVisibleForLLM(Status status) {
        return HgeCandidatesCard.getInstance().hasCandidates() && !LocationBookmarkCard.getInstance().isOpen()
                && !EngineersCard.getInstance().isOpen();
    }

    @Override
    public List<ActionParameterSpec> parameters() {
        return PARAMETERS;
    }

    @Override
    public String execute(JsonObject params, String responseText) {
        JsonElement value = params == null ? null : params.get(PARAM_KEY);
        Integer number = value == null || !value.isJsonPrimitive() ? null : StringUtls.getIntSafely(value.getAsString());
        if (number == null) return StringUtls.localizedResponse("handler.hge.invalidNumber");
        HgeCandidatesCard card = HgeCandidatesCard.getInstance();
        Optional<HgeSystem> found = card.byNumber(number);
        if (found.isEmpty()) return StringUtls.localizedResponse("handler.hge.notFound", String.valueOf(number));

        String system = found.get().name();
        card.close();
        if (system.equalsIgnoreCase(PlayerSession.getInstance().currentStarSystem()))
            return StringUtls.localizedResponse("handler.hge.here", system);
        return new RoutePlotter().plotRouteAnd(StringUtls.localizedResponse("handler.hge.routeTo", system), system);
    }
}
