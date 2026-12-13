package elite.intel.ai.brain.actions.handlers.commands.builtin;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import elite.intel.ai.brain.actions.ActionParameterSpec;
import elite.intel.ai.brain.actions.handlers.commands.IntelCommand;
import elite.intel.ai.brain.actions.handlers.commands.RegisterCommand;
import elite.intel.crew.CrewStation;
import elite.intel.gameapi.inputs.RoutePlotter;
import elite.intel.integration.FrameShiftLink.PowerTarget;
import elite.intel.session.PlayerSession;
import elite.intel.session.Status;
import elite.intel.ui.overlay.NumberedCards;
import elite.intel.ui.overlay.PowerTargetsCard;
import elite.intel.util.StringUtls;

import java.util.List;
import java.util.Optional;

/**
 * "Navigate to power target 3" - plots a route to that system on the commander's Powerplay target list (see
 * {@link ShowFrameShiftPowerTargetsCommand}).
 * <p>
 * Offered while a list is held, unless another numbered list is on screen ({@link NumberedCards}): the list in front
 * of the commander owns "navigate to number 3".
 */
@RegisterCommand(station = CrewStation.TACTICAL)
public final class NavigateToPowerTargetCommand implements IntelCommand {
    public static final String ID = "navigate_to_power_target";
    static final String PARAM_KEY = "key";

    private static final List<ActionParameterSpec> PARAMETERS = buildParameters();

    private static List<ActionParameterSpec> buildParameters() {
        ActionParameterSpec key = new ActionParameterSpec(
                PARAM_KEY, "number", true,
                "The target's number as shown on the Powerplay target list (1 is the top of the list).",
                List.of("1", "3"),
                "Extract the number the commander said, as digits.");
        key.validate();
        return List.of(key);
    }

    @Override
    public String llmDescription() {
        return "Plot a route to the Powerplay target system with number 'key' (the number shown on the Powerplay target list).";
    }

    @Override
    public String id() {
        return ID;
    }

    @Override
    public boolean isVisibleForLLM(Status status) {
        PowerTargetsCard card = PowerTargetsCard.getInstance();
        return card.hasTargets() && !NumberedCards.anotherOpen(card);
    }

    @Override
    public List<ActionParameterSpec> parameters() {
        return PARAMETERS;
    }

    @Override
    public String execute(JsonObject params, String responseText) {
        JsonElement value = params == null ? null : params.get(PARAM_KEY);
        Integer number = value == null || !value.isJsonPrimitive() ? null : StringUtls.getIntSafely(value.getAsString());
        if (number == null) return StringUtls.localizedResponse("handler.frameshift.powerTargets.invalidNumber");
        PowerTargetsCard card = PowerTargetsCard.getInstance();
        Optional<PowerTarget> found = card.byNumber(number);
        if (found.isEmpty())
            return StringUtls.localizedResponse("handler.frameshift.powerTargets.notFound", String.valueOf(number));

        PowerTarget target = found.get();
        card.close();
        PlayerSession session = PlayerSession.getInstance();
        if (here(target, session.currentSystemAddress(), session.currentStarSystem()))
            return StringUtls.localizedResponse("handler.hge.here", target.system());
        return new RoutePlotter().plotRouteAnd(StringUtls.localizedResponse("handler.hge.routeTo", target.system()),
                target.system());
    }

    /** True when the ship is in the target: by address when both are known, otherwise by name. */
    static boolean here(PowerTarget target, long hereAddress, String hereName) {
        if (target.address() != null && hereAddress != 0) return target.address() == hereAddress;
        return target.system().equalsIgnoreCase(hereName);
    }
}
