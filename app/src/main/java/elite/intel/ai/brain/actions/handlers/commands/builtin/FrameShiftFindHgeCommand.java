package elite.intel.ai.brain.actions.handlers.commands.builtin;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import elite.intel.ai.brain.actions.ActionParameterSpec;
import elite.intel.ai.brain.actions.handlers.commands.IntelCommand;
import elite.intel.ai.brain.actions.handlers.commands.RegisterCommand;
import elite.intel.ai.brain.vega.VegaRuntime;
import elite.intel.crew.CrewStation;
import elite.intel.integration.FrameShiftLink;
import elite.intel.integration.FrameShiftLink.HgeResult;
import elite.intel.integration.FrameShiftLink.HgeSearch;
import elite.intel.session.Status;
import elite.intel.ui.overlay.HgeCandidatesCard;
import elite.intel.ui.overlay.HudFeed;
import elite.intel.util.SpokenNumbers;
import elite.intel.util.StringUtls;

import java.util.List;
import java.util.OptionalInt;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

/**
 * "Use FrameShift to find pharmaceutical isolators within 200 light years" - FrameShift Command runs the search on
 * its HGE Finder page, where the commander sees it as if typed by hand, and answers with the candidate systems. They
 * go on the overlay numbered in FrameShift's order, for {@link NavigateToHgeCandidateCommand}.
 * <p>
 * Offered only while FrameShift is connected and declares the search, with the materials it declared as the
 * parameter's allowed values. The answer is spoken from the reply, never the list itself (see
 * {@link HgeCandidatesCard}).
 */
@RegisterCommand(station = CrewStation.SCIENCE)
public final class FrameShiftFindHgeCommand implements IntelCommand {

    public static final String ID = "frameshift_find_hge";
    static final String PARAM_MATERIAL = "material";
    static final String PARAM_MAX_DISTANCE = "max_distance";

    private final FrameShiftLink link;
    private final HgeCandidatesCard card;
    private final BooleanSupplier hudShowing;
    private final Consumer<String> filler;

    public FrameShiftFindHgeCommand() {
        this(FrameShiftLink.getInstance(), HgeCandidatesCard.getInstance(), HudFeed::anyDisplayShowing,
                text -> VegaRuntime.narrator().filler(text, false));
    }

    FrameShiftFindHgeCommand(FrameShiftLink link, HgeCandidatesCard card, BooleanSupplier hudShowing,
                             Consumer<String> filler) {
        this.link = link;
        this.card = card;
        this.hudShowing = hudShowing;
        this.filler = filler;
    }

    @Override
    public String id() {
        return ID;
    }

    @Override
    public String llmDescription() {
        return "Use the FrameShift Command companion app to find star systems likely to have High Grade Emissions "
                + "(HGE) of a manufactured material, within 'max_distance' ly.";
    }

    @Override
    public boolean isVisibleForLLM(Status status) {
        return !link.hgeMaterials().isEmpty();
    }

    /** Read per turn: the allowed materials are whatever FrameShift declared last. */
    @Override
    public List<ActionParameterSpec> parameters() {
        ActionParameterSpec material = new ActionParameterSpec(
                PARAM_MATERIAL, "string", true,
                "The manufactured material to find High Grade Emissions for.",
                List.of(),
                "Match the material the commander names, in any language, to one of the allowed values.",
                link.hgeMaterials());
        ActionParameterSpec maxDistance = new ActionParameterSpec(
                PARAM_MAX_DISTANCE, "number", false,
                "Search range in light years (ly). If omitted, FrameShift's own setting is used.",
                List.of("100", "250"),
                "Extract the distance limit in light years if the commander states one, as digits.");
        return List.of(material, maxDistance);
    }

    @Override
    public String execute(JsonObject params, String responseText) {
        String material = text(params, PARAM_MATERIAL);
        filler.accept(StringUtls.localizedResponse("handler.frameshift.hge.searching"));
        return switch (link.findHge(material, range(params))) {
            case HgeResult.Found found -> found(found.search());
            case HgeResult.Refused refused -> refused(refused.code());
            case HgeResult.Offline ignored -> StringUtls.localizedResponse("handler.frameshift.offline");
            case HgeResult.TimedOut ignored -> StringUtls.localizedResponse("handler.frameshift.timedOut");
            case HgeResult.UnknownMaterial ignored -> StringUtls.localizedResponse("handler.frameshift.hge.unknownMaterial");
        };
    }

    private String found(HgeSearch search) {
        card.show(search);
        String range = String.valueOf(search.rangeLy());
        if (search.systems().isEmpty()) return StringUtls.localizedResponse("handler.frameshift.hge.none", range);
        // WHY the search still counts with the overlay off: FrameShift shows the list on its own page, and the
        // numbers still pick from it.
        return hudShowing.getAsBoolean()
                ? StringUtls.localizedResponse("handler.frameshift.hge.found", range)
                : StringUtls.localizedResponse("handler.frameshift.hge.foundOverlayOff", range);
    }

    /** The two refusals the commander can fix get their own line; the rest are logged by the link. */
    private static String refused(String code) {
        return switch (code == null ? "" : code) {
            case "searches_disabled" -> StringUtls.localizedResponse("handler.frameshift.hge.searchesOff");
            case "location_unknown" -> StringUtls.localizedResponse("handler.frameshift.hge.locationUnknown");
            default -> StringUtls.localizedResponse("handler.frameshift.hge.refused");
        };
    }

    private static OptionalInt range(JsonObject params) {
        String stated = text(params, PARAM_MAX_DISTANCE);
        Integer range = stated.isEmpty() ? null : SpokenNumbers.parse(stated);
        return range == null || range < 1 ? OptionalInt.empty() : OptionalInt.of(range);
    }

    private static String text(JsonObject params, String name) {
        JsonElement value = params == null ? null : params.get(name);
        return value != null && value.isJsonPrimitive() ? value.getAsString().strip() : "";
    }
}
