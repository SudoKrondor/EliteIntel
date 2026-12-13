package elite.intel.ai.brain.actions.handlers.commands.builtin;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import elite.intel.ai.brain.actions.ActionParameterSpec;
import elite.intel.ai.brain.actions.handlers.commands.IntelCommand;
import elite.intel.ai.brain.actions.handlers.commands.RegisterCommand;
import elite.intel.crew.CrewStation;
import elite.intel.integration.FrameShiftLink;
import elite.intel.integration.FrameShiftLink.ShipBuild;
import elite.intel.session.Status;
import elite.intel.ui.overlay.ShipBuildsCard;
import elite.intel.util.StringUtls;

import java.util.List;
import java.util.Optional;

/**
 * "Get parts for build 3" - shops for the build with that number on the ship-builds list (see
 * {@link ShowFrameShiftShipBuildsCommand}): where to buy what it still needs, the route to the first stop, and the
 * shopping list on the overlay.
 * <p>
 * Offered while a builds list is held and FrameShift still declares its ship builds.
 */
@RegisterCommand(station = CrewStation.LOGISTICS)
public final class GetPartsForFrameShiftBuildCommand implements IntelCommand {
    public static final String ID = "get_parts_for_frameshift_build";
    static final String PARAM_KEY = "key";

    private static final List<ActionParameterSpec> PARAMETERS = buildParameters();

    private static List<ActionParameterSpec> buildParameters() {
        ActionParameterSpec key = new ActionParameterSpec(
                PARAM_KEY, "number", true,
                "The build's number as shown on the ship builds list (1 is the top of the list).",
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
        return "Find where to buy the parts still missing for the ship build with number 'key' on the FrameShift ship builds list, and plot a route to the first shop.";
    }

    @Override
    public boolean isVisibleForLLM(Status status) {
        return ShipBuildsCard.getInstance().hasBuilds() && FrameShiftLink.getInstance().offersShipBuilds();
    }

    @Override
    public List<ActionParameterSpec> parameters() {
        return PARAMETERS;
    }

    @Override
    public String execute(JsonObject params, String responseText) {
        JsonElement value = params == null ? null : params.get(PARAM_KEY);
        Integer number = value == null || !value.isJsonPrimitive() ? null : StringUtls.getIntSafely(value.getAsString());
        if (number == null) return StringUtls.localizedResponse("handler.frameshift.builds.invalidNumber");
        ShipBuildsCard card = ShipBuildsCard.getInstance();
        Optional<ShipBuild> build = card.byNumber(number);
        if (build.isEmpty()) return StringUtls.localizedResponse("handler.frameshift.builds.notFoundNumber", String.valueOf(number));
        card.close();
        return FrameShiftBuildShopping.shop(FrameShiftLink.getInstance(), build.get());
    }
}
