package elite.intel.ai.brain.actions.handlers.commands.builtin;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import elite.intel.ai.brain.actions.ActionParameterSpec;
import elite.intel.ai.brain.actions.handlers.commands.IntelCommand;
import elite.intel.ai.brain.actions.handlers.commands.RegisterCommand;
import elite.intel.crew.CrewStation;
import elite.intel.integration.FrameShiftLink;
import elite.intel.session.Status;
import elite.intel.util.StringUtls;

import java.util.List;

/**
 * "Who can engineer my FSD to grade 5?" - asks FrameShift which engineers offer a module fitted on the ship, numbers
 * them on the overlay, and flies straight to the only one when there is one (see {@link FrameShiftEngineers}).
 * <p>
 * Offered while FrameShift declares its find-engineer tool.
 */
@RegisterCommand(station = CrewStation.LOGISTICS)
public final class FindFrameShiftEngineerCommand implements IntelCommand {
    public static final String ID = "find_frameshift_engineer";
    static final String PARAM_MODULE = "module";
    static final String PARAM_GRADE = "grade";

    private static final List<ActionParameterSpec> PARAMETERS = buildParameters();

    private static List<ActionParameterSpec> buildParameters() {
        ActionParameterSpec module = new ActionParameterSpec(
                PARAM_MODULE, "string", true,
                "The ship module the commander wants engineered, as its full English name where possible.",
                List.of("Frame Shift Drive", "Shield Generator", "Thrusters"),
                "Extract the module the commander named. Spell out short forms: FSD is Frame Shift Drive, shields is Shield Generator.");
        ActionParameterSpec grade = new ActionParameterSpec(
                PARAM_GRADE, "number", false,
                "The engineering grade wanted, 1 to 5, only when the commander says one.",
                List.of("5", "3"),
                "Extract the grade the commander said, as digits. Leave it out when they name none.");
        module.validate();
        grade.validate();
        return List.of(module, grade);
    }

    private final FrameShiftLink link;

    public FindFrameShiftEngineerCommand() {
        this(FrameShiftLink.getInstance());
    }

    FindFrameShiftEngineerCommand(FrameShiftLink link) {
        this.link = link;
    }

    @Override
    public String id() {
        return ID;
    }

    @Override
    public String llmDescription() {
        return "Use FrameShift to find which engineers can engineer a module fitted on this ship, optionally to a grade, list them on the overlay and plot a route when there is only one.";
    }

    @Override
    public boolean isVisibleForLLM(Status status) {
        return link.offersFindEngineer();
    }

    @Override
    public List<ActionParameterSpec> parameters() {
        return PARAMETERS;
    }

    @Override
    public String execute(JsonObject params, String responseText) {
        JsonElement module = params == null ? null : params.get(PARAM_MODULE);
        if (module == null || !module.isJsonPrimitive() || module.getAsString().isBlank())
            return StringUtls.localizedResponse("handler.frameshift.findEngineer.whichModule");
        JsonElement value = params.get(PARAM_GRADE);
        Integer grade = value == null || !value.isJsonPrimitive() ? null : StringUtls.getIntSafely(value.getAsString());
        if (grade != null && (grade < 1 || grade > 5)) grade = null;
        return FrameShiftEngineers.find(link, module.getAsString().strip(), grade);
    }
}
