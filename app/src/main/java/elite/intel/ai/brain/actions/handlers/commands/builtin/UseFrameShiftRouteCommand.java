package elite.intel.ai.brain.actions.handlers.commands.builtin;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import elite.intel.ai.brain.actions.ActionParameterSpec;
import elite.intel.ai.brain.actions.handlers.commands.IntelCommand;
import elite.intel.ai.brain.actions.handlers.commands.RegisterCommand;
import elite.intel.crew.CrewStation;
import elite.intel.integration.FrameShiftLink;
import elite.intel.integration.FrameShiftLink.SavedRoute;
import elite.intel.session.Status;
import elite.intel.ui.overlay.FrameShiftRoutesCard;
import elite.intel.util.StringUtls;

import java.util.List;
import java.util.Optional;

/**
 * "Use FrameShift route 3" - flies the route with that number on the routes list (see
 * {@link ShowFrameShiftRoutesCommand}): a carrier route becomes the fleet carrier's route, a neutron route the ship's,
 * and FrameShift is asked to track it. See {@link FrameShiftRouteFlight}.
 * <p>
 * Offered while a routes list is held and FrameShift still declares its routes.
 */
@RegisterCommand(station = CrewStation.NAVIGATION)
public final class UseFrameShiftRouteCommand implements IntelCommand {
    public static final String ID = "use_frameshift_route";
    static final String PARAM_KEY = "key";

    private static final List<ActionParameterSpec> PARAMETERS = buildParameters();

    private static List<ActionParameterSpec> buildParameters() {
        ActionParameterSpec key = new ActionParameterSpec(
                PARAM_KEY, "number", true,
                "The route's number as shown on the FrameShift routes list (1 is the top of the list).",
                List.of("1", "3"),
                "Extract the number the commander said, as digits.");
        key.validate();
        return List.of(key);
    }

    @Override
    public String id() {
        return ID;
    }

    @Override
    public String llmDescription() {
        return "Fly the saved route with number 'key' on the FrameShift routes list: load it as the fleet carrier route or the neutron route, replacing the one plotted.";
    }

    @Override
    public boolean isVisibleForLLM(Status status) {
        return FrameShiftRoutesCard.getInstance().hasRoutes() && FrameShiftLink.getInstance().offersRoutes();
    }

    @Override
    public List<ActionParameterSpec> parameters() {
        return PARAMETERS;
    }

    @Override
    public String execute(JsonObject params, String responseText) {
        JsonElement value = params == null ? null : params.get(PARAM_KEY);
        Integer number = value == null || !value.isJsonPrimitive() ? null : StringUtls.getIntSafely(value.getAsString());
        if (number == null) return StringUtls.localizedResponse("handler.frameshift.routes.invalidNumber");
        FrameShiftRoutesCard card = FrameShiftRoutesCard.getInstance();
        Optional<SavedRoute> route = card.byNumber(number);
        if (route.isEmpty()) return StringUtls.localizedResponse("handler.frameshift.routes.notFoundNumber", String.valueOf(number));
        card.close();
        return FrameShiftRouteFlight.fly(FrameShiftLink.getInstance(), route.get());
    }
}
