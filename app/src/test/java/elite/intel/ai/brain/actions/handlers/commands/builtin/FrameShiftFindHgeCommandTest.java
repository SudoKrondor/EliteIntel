package elite.intel.ai.brain.actions.handlers.commands.builtin;

import com.google.gson.JsonObject;
import elite.intel.ai.brain.actions.ActionParameterSpec;
import elite.intel.integration.FrameShiftLink;
import elite.intel.integration.FrameShiftLinkAccess;
import elite.intel.ui.overlay.HgeCandidatesCard;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class FrameShiftFindHgeCommandTest {

    private final FrameShiftLink link = FrameShiftLinkAccess.newLink();
    private final List<String> fillers = new ArrayList<>();
    private final FrameShiftFindHgeCommand command =
            new FrameShiftFindHgeCommand(link, HgeCandidatesCard.getInstance(), () -> true, fillers::add);

    private static final String REGISTER_HGE = """
            {"version":1,"type":"integration.register","client":"frameshift-command",
             "pages":[{"id":"hge-finder","label":"HGE Finder"}],
             "tools":[{"name":"frameshift_find_hge","materials":["Pharmaceutical Isolators","Military Grade Alloys"]}]}""";

    @Test
    void hiddenUntilFrameShiftDeclaresTheSearch() {
        assertFalse(command.isVisibleForLLM(null));

        link.onMessage(text -> { }, """
                {"version":1,"type":"integration.register","client":"frameshift-command",
                 "pages":[{"id":"materials","label":"Materials"}]}""");
        assertFalse(command.isVisibleForLLM(null), "an older FrameShift with no search is not offered it");

        link.onMessage(text -> { }, REGISTER_HGE);
        assertTrue(command.isVisibleForLLM(null));
    }

    @Test
    void theMaterialIsLimitedToTheDeclaredOnesAndTheRangeIsOptional() {
        link.onMessage(text -> { }, REGISTER_HGE);

        List<ActionParameterSpec> parameters = command.parameters();
        ActionParameterSpec material = parameters.getFirst();
        assertEquals("material", material.getName());
        assertTrue(material.isRequired());
        assertEquals(List.of("Pharmaceutical Isolators", "Military Grade Alloys"), material.getEnumValues());
        ActionParameterSpec range = parameters.get(1);
        assertEquals("max_distance", range.getName());
        assertFalse(range.isRequired());
        parameters.forEach(ActionParameterSpec::validate);
    }

    @Test
    void offlineIsSpokenAfterTheAcknowledgement() {
        JsonObject params = new JsonObject();
        params.addProperty("material", "Pharmaceutical Isolators");

        String spoken = command.execute(params, "");

        assertEquals(1, fillers.size());
        assertNotNull(spoken);
        assertFalse(spoken.isBlank());
    }
}
