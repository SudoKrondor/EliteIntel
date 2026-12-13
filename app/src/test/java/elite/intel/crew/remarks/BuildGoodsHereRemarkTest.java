package elite.intel.crew.remarks;

import elite.intel.i18n.Language;
import elite.intel.session.SystemSession;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * The quartermaster names at most two goods in each sentence (the commander's call): a build wants a dozen, and the
 * whole list would take longer to say than the HUD card takes to read.
 */
class BuildGoodsHereRemarkTest {

    private Language previous;

    @BeforeEach
    void english() {
        previous = SystemSession.getInstance().getLanguage();
        SystemSession.getInstance().setLanguage(Language.EN);
    }

    @AfterEach
    void restore() {
        SystemSession.getInstance().setLanguage(previous);
    }

    @Test
    void aMarketWithNothingTheBuildStillNeedsSaysNothing() {
        assertEquals(Optional.empty(), BuildGoodsHereRemark.line(List.of(), List.of("Steel")));
    }

    @Test
    void aMarketWithEverythingLeftSaysOnlyWhatItHas() {
        assertEquals(Optional.of("This market has Steel and Aluminium for the build."),
                BuildGoodsHereRemark.line(List.of("Steel", "Aluminium"), List.of()));
    }

    @Test
    void longListsAreCutToTwoNamedGoods() {
        assertEquals(Optional.of("This market has Steel, Aluminium and more of what the build needs. "
                        + "Water, Liquid oxygen and other construction materials still need to be bought elsewhere."),
                BuildGoodsHereRemark.line(List.of("Steel", "Aluminium", "Titanium"),
                        List.of("Water", "Liquid oxygen", "Polymers")));
    }

    @Test
    void oneGoodElsewhereIsNamed() {
        assertEquals(Optional.of("This market has Steel for the build. Water still needs to be bought elsewhere."),
                BuildGoodsHereRemark.line(List.of("Steel"), List.of("Water")));
    }
}
