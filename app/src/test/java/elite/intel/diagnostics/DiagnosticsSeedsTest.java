package elite.intel.diagnostics;

import elite.intel.ui.overlay.BuildEngineeringCard;
import elite.intel.ui.overlay.BuildPartsCard;
import elite.intel.ui.overlay.EngineersCard;
import elite.intel.ui.overlay.ShipBuildsCard;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** The diagnostics seeds fill the cards card-gated commands need, and empty them again. */
class DiagnosticsSeedsTest {

    @AfterEach
    void empty() {
        DiagnosticsSeeds.apply("none");
    }

    @Test
    void thePowerplaySeedPutsATargetListOnScreen() {
        assertTrue(DiagnosticsSeeds.apply("powerplay"));
        assertTrue(elite.intel.ui.overlay.PowerTargetsCard.getInstance().isOpen());
        DiagnosticsSeeds.apply("none");
    }

    @Test
    void theFrameShiftSeedHoldsEveryCardItsCommandsNeedAndNoneEmptiesThem() {
        assertTrue(DiagnosticsSeeds.apply("frameshift"));
        assertTrue(ShipBuildsCard.getInstance().hasBuilds());
        assertTrue(BuildPartsCard.getInstance().isShowing());
        assertTrue(BuildEngineeringCard.getInstance().isShowing());
        assertFalse(BuildEngineeringCard.getInstance().trades().isEmpty());
        assertTrue(EngineersCard.getInstance().isOpen());
        assertTrue(elite.intel.integration.FrameShiftLink.getInstance().alertDestination().isPresent());

        assertTrue(DiagnosticsSeeds.apply("none"));
        assertFalse(ShipBuildsCard.getInstance().hasBuilds());
        assertFalse(BuildPartsCard.getInstance().isShowing());
        assertFalse(BuildEngineeringCard.getInstance().isShowing());
        assertFalse(EngineersCard.getInstance().hasEngineers());
        assertTrue(elite.intel.integration.FrameShiftLink.getInstance().alertDestination().isEmpty());
        assertFalse(elite.intel.ui.overlay.PowerTargetsCard.getInstance().hasTargets());
    }

    @Test
    void anUnknownSeedIsRefused() {
        assertFalse(DiagnosticsSeeds.apply("everything"));
    }
}
