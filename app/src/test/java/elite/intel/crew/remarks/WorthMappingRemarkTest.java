package elite.intel.crew.remarks;

import elite.intel.gameapi.cartography.CartographicBody;
import elite.intel.i18n.Language;
import elite.intel.session.SystemSession;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The science officer names what a commander maps for money - Earth-likes, water worlds, ammonia worlds,
 * terraformables - and never the rocks, icy bodies, gas giants and stars that pay too little or cannot be mapped,
 * nor a body already mapped.
 */
class WorthMappingRemarkTest {

    private static final String SYSTEM = "Col 285 Sector AB-C d12";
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
    void onlyUnmappedPlanetsThatPayAreNamedTheRichestFirst() {
        List<CartographicBody> bodies = List.of(
                star("A"),
                planet("A 1", "Icy body", false, 0.3, false),
                planet("A 2", "High metal content body", true, 0.5, false),
                planet("A 3", "Earthlike body", false, 1.0, false),
                planet("A 4", "High metal content body", false, 2.0, false),
                planet("A 5", "Water world", true, 0.8, true));

        List<WorthMappingRemark.Candidate> worth = WorthMappingRemark.worthMapping(bodies, SYSTEM);

        assertEquals(List.of("A 3", "A 2"), worth.stream().map(WorthMappingRemark.Candidate::name).toList(),
                "the Earth-like before the terraformable, the rest left out");
        assertTrue(worth.stream().allMatch(c -> c.valueMapped() >= WorthMappingRemark.WORTH_MAPPING));
    }

    @Test
    void aSystemWithNothingWorthMappingSaysNothing() {
        assertEquals(Optional.empty(), WorthMappingRemark.line(List.of(star("A"),
                planet("A 1", "Rocky body", false, 0.1, false),
                planet("A 2", "Sudarsky class I gas giant", false, 300, false)), SYSTEM));
    }

    @Test
    void twoBodiesAreNamedAndTheRestSummedIntoTheTotal() {
        String one = WorthMappingRemark.line(List.of(planet("A 3", "Earthlike body", false, 1.0, false)), SYSTEM)
                .orElseThrow();
        String more = WorthMappingRemark.line(List.of(
                planet("A 3", "Earthlike body", false, 1.0, false),
                planet("A 2", "High metal content body", true, 0.5, false),
                planet("B 1", "Ammonia world", false, 1.0, false)), SYSTEM).orElseThrow();

        assertTrue(one.startsWith("Mapping A 3 would pay about "), one);
        // A terraformable high-metal world maps for more than an ammonia world of twice its mass.
        assertTrue(more.startsWith("Mapping A 3, A 2 and the other bodies worth it would pay about "), more);
        assertFalse(more.contains("B 1"), "a third body is in the total, not named");
        assertFalse(more.contains(SYSTEM), "the system is where we are");
    }

    @Test
    void aBodyNotNamedAfterItsSystemKeepsItsName() {
        assertEquals("Hutton's Moon", WorthMappingRemark.shortName("Hutton's Moon", SYSTEM));
        assertEquals("A 3", WorthMappingRemark.shortName(SYSTEM + " A 3", SYSTEM));
    }

    private static CartographicBody planet(String shortName, String planetClass, boolean terraformable, double massEM,
                                           boolean mapped) {
        return new CartographicBody(SYSTEM + " " + shortName, false, null, 0, planetClass, terraformable, massEM,
                true, true, mapped, false);
    }

    private static CartographicBody star(String shortName) {
        return new CartographicBody(SYSTEM + " " + shortName, true, "K", 0.8, null, false, 0, true, true, false, false);
    }
}
