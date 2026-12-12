package elite.intel.ui.support;

import elite.intel.ai.brain.actions.handlers.commands.custom.CustomCommandAttention;
import elite.intel.ai.brain.actions.handlers.commands.custom.CustomCommandDefinition;
import elite.intel.ai.brain.actions.handlers.commands.custom.CustomCommandStep;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * The bundle's list of custom commands: each with its database id, its key or that it is parked, and why it needs
 * attention - what a report about the move from an older version's file is answered from.
 */
class CustomCommandsReportTest {

    @Test
    void writesEveryCommandWithItsKeyStepsAndAttention() {
        CustomCommandDefinition keyed = new CustomCommandDefinition(1L, "gear_down_custom", "Gear", "", "gear down",
                List.of(new CustomCommandStep(CustomCommandStep.Type.BINDING_HOLD, "LandingGearToggle", 250, null),
                        new CustomCommandStep(CustomCommandStep.Type.RAW_KEY, null, 0, null, "KEY_ENTER", "LeftShift")));
        CustomCommandDefinition parked = new CustomCommandDefinition(2L, null, "Hail", "", "hail",
                List.of(new CustomCommandStep(CustomCommandStep.Type.SPEAK, null, 0, "hello")));

        String report = CustomCommandsReport.describe(List.of(keyed, parked),
                Map.of(2L, List.of(new CustomCommandAttention.Parked())));

        assertEquals("""
                Custom commands (Commands > Custom Commands): 2

                #1 gear_down_custom - Gear
                  phrases: gear down
                  step 1: BINDING_HOLD LandingGearToggle 250 ms
                  step 2: RAW_KEY LeftShift+KEY_ENTER

                #2 PARKED (no key) - Hail
                  phrases: hail
                  step 1: SPEAK "hello"
                  needs attention: Needs a new key before it can run. Open it and press Generate. If a phrase is \
                flagged as another command's, change it first.
                """, report);
    }
}
