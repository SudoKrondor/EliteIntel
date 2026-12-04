package elite.intel.ui.firstrun;

import elite.intel.ai.brain.health.AiServiceVerdict;
import elite.intel.ai.brain.inference.lmstudio.install.GpuRequirement.Verdict;
import elite.intel.ai.brain.inference.lmstudio.install.LmStudioSetupOffer;
import elite.intel.ui.firstrun.AiPage.KeyTest;
import elite.intel.ui.firstrun.AiPage.Variant;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AiPageTest {

    @Test
    void aComputerThatCanRunTheAiIsOfferedLmStudio() {
        assertEquals(Variant.INSTALL, AiPage.variantFor(Verdict.MET_BY_NVIDIA, LmStudioSetupOffer.INSTALL, false));
        assertEquals(Variant.INSTALL, AiPage.variantFor(Verdict.MET_BY_AMD, LmStudioSetupOffer.INSTALL, false));
        assertEquals(Variant.SET_UP_EXISTING,
                AiPage.variantFor(Verdict.MET_BY_NVIDIA, LmStudioSetupOffer.SET_UP_EXISTING, false));
    }

    @Test
    void aComputerThatCannotIsOfferedAnAiOnline() {
        assertEquals(Variant.CANNOT_RUN, AiPage.variantFor(Verdict.NOT_MET, LmStudioSetupOffer.NONE, false));
    }

    @Test
    void anInstallThatStoppedPartWayIsFinishedWhateverTheCard() {
        assertEquals(Variant.CONTINUE, AiPage.variantFor(Verdict.NOT_MET, LmStudioSetupOffer.CONTINUE_SETUP, false));
        assertEquals(Variant.CONTINUE, AiPage.variantFor(Verdict.MET_BY_NVIDIA, LmStudioSetupOffer.CONTINUE_SETUP, true));
    }

    @Test
    void anAiAlreadySetUpNeedsNothing() {
        assertEquals(Variant.READY, AiPage.variantFor(Verdict.NOT_MET, LmStudioSetupOffer.NONE, true));
        assertEquals(Variant.READY, AiPage.variantFor(Verdict.MET_BY_NVIDIA, LmStudioSetupOffer.UNINSTALL, true));
    }

    @Test
    void nothingToInstallAndNoAiMeansOnline() {
        assertEquals(Variant.ONLINE, AiPage.variantFor(Verdict.MET_BY_NVIDIA, LmStudioSetupOffer.NONE, false));
        assertEquals(Variant.ONLINE, AiPage.variantFor(Verdict.MET_BY_NVIDIA, LmStudioSetupOffer.UNINSTALL, false));
    }

    @Test
    void aKeyTestSaysOnlyWhatTheWireSaw() {
        assertEquals(KeyTest.WORKS, AiPage.keyTestOf(new AiServiceVerdict.Connected("Claude", Optional.empty(), false)));
        assertEquals(KeyTest.UNREACHABLE, AiPage.keyTestOf(new AiServiceVerdict.Unreachable("Claude")));
        assertEquals(KeyTest.UNREACHABLE, AiPage.keyTestOf(new AiServiceVerdict.NoAnswer("Claude", Duration.ofSeconds(10))));
        assertEquals(KeyTest.FAILED, AiPage.keyTestOf(new AiServiceVerdict.Refused("Claude", Optional.empty(), false)));
        assertEquals(KeyTest.FAILED, AiPage.keyTestOf(new AiServiceVerdict.Refused("Claude", Optional.empty(), true)));
        assertEquals(KeyTest.FAILED, AiPage.keyTestOf(new AiServiceVerdict.MistralNeedsFunding()));
    }
}
