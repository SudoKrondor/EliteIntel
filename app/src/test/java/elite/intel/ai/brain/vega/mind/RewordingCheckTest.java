package elite.intel.ai.brain.vega.mind;

import elite.intel.i18n.Language;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Which rewordings carry what the line carries, whatever way each language writes a figure.
 */
class RewordingCheckTest {

    @Test
    void largeFiguresReachTheModelInDigits() {
        assertEquals("Kopfgeld: etwa 287.000 Credits.", new RewordingCheck(
                "Kopfgeld: etwa zweihundertsiebenundachtzigtausend Credits.", List.of(), Language.DE).lineForModel());
    }

    @Test
    void aFigureMayChangeItsSeparatorsAndItsSpelling() {
        assertGood(Language.DE, "1.320 Einheiten, 45,1 Millionen", "45,1 Millionen für 1320 Einheiten");
        assertGood(Language.EN, "about one point three million credits", "roughly 1.3 million credits");
        assertGood(Language.EN, "3 bio signals discovered", "Three bio signals found.");
        assertGood(Language.EN, "Carrier is departing in three minutes.", "3 minutes until the carrier leaves.");
        assertGood(Language.EN, "Prospector detected 32 percent Gold.", "Thirty-two percent Gold.");
        assertGood(Language.UK, "Нагорода: пʼять тисяч кредитів", "5 000 кредитів нагороди");
        assertGood(Language.UK, "3 біологічних сигнали виявлено", "Маємо три біосигнали.");
    }

    /** Polish numbers take the case of the sentence, and a rewording puts them in another one. */
    @Test
    void aPolishFigureMayChangeItsCase() {
        assertGood(Language.PL, "Nagroda: dwieście osiemdziesiąt siedem tysięcy kredytów",
                "Nagroda w wysokości dwustu osiemdziesięciu siedmiu tysięcy kredytów");
        assertGood(Language.PL, "Nagroda: pięć tysięcy kredytów", "5 000 kredytów nagrody");
        assertGood(Language.PL, "Tarcze: 42 procent.", "Tarcze na czterdziestu dwóch procentach.");
        assertGood(Language.PL, "Sygnały biologiczne: 3", "Mamy trzy sygnały biologiczne.");
        assertGood(Language.PL, "Wykryto 3 sygnały", "Skan pokazał obecność trzech sygnałów.");
        assertGood(Language.PL, "45,1 miliona kredytów", "Czterdzieści pięć przecinek jeden miliona kredytów");
        assertGood(Language.PL, "Odkryto nowy system!", "Jeszcze jeden system, którego nikt nie widział.");
        assertBad(Language.PL, "Wykryto 3 sygnały", "Skan pokazał obecność czterech sygnałów.");
        assertBad(Language.PL, "Nagroda: pięć tysięcy kredytów", "Nagroda: sześć tysięcy kredytów");
    }

    @Test
    void aChangedInventedOrMissingFigureIsAProblem() {
        assertBad(Language.DE, "etwa zweihundertsiebenundachtzigtausend Credits", "etwa 278.000 Credits");
        assertBad(Language.EN, "7 jumps left", "a few jumps left");
        assertBad(Language.EN, "7 jumps left", "7 jumps left, about 20 minutes");
        assertBad(Language.EN, "fourteen ships were lost", "fifteen ships were lost");
        assertBad(Language.EN, "Iron Duchess is ready.", "Iron Duchess is ready. Calibrate the dampeners by 04:30.");
    }

    @Test
    void aWordThatIsOnlySometimesANumberIsNeitherLostNorAdded() {
        assertGood(Language.EN, "New System discovered!", "Nobody has seen this one before.");
        assertGood(Language.IT, "Sei a 1.850 metri dalla tua nave", "La nave è a 1.850 metri da te");
        assertGood(Language.FR, "Système découvert", "Un système tout neuf");
    }

    @Test
    void aNameComesBackLetterForLetter() {
        RewordingCheck friend = new RewordingCheck("Bishop Alpha тепер не в мережі.", List.of("Bishop Alpha"), Language.UK);
        assertEquals(Optional.empty(), friend.problemWith("Зв'язок із Bishop Alpha втрачено."));
        assertTrue(friend.problemWith("Бішоп Альфа вийшов з мережі.").isPresent());

        RewordingCheck planet = new RewordingCheck("New planet: Col 285 Sector AB-C d12-3 A 4.",
                List.of("Col 285 Sector AB-C d12-3 A 4"), Language.EN);
        assertEquals(Optional.empty(), planet.problemWith("Col 285 Sector AB-C d12-3 A 4 is a new planet."));
        assertTrue(planet.problemWith("Col 285 Sector AB-C d12-3 A 5 is a new planet.").isPresent());
    }

    @Test
    void aNameTheLineLeavesOutIsNotAskedFor() {
        assertEquals(Optional.empty(), new RewordingCheck("Buy Gold.", List.of("Ray Gateway"), Language.EN)
                .problemWith("Get us some Gold."));
    }

    @Test
    void aPlaceholderIsAProblem() {
        assertBad(Language.EN, "New System discovered!", "Sector [data omitted] is charted: a new system.");
    }

    @Test
    void aStoryAroundTheLineIsAProblem() {
        assertBad(Language.EN, "Touchdown!", "We are down. " + "And another thing about the last place we landed. ".repeat(4));
    }

    private static void assertGood(Language language, String line, String reworded) {
        assertEquals(Optional.empty(), new RewordingCheck(line, List.of(), language).problemWith(reworded), reworded);
    }

    private static void assertBad(Language language, String line, String reworded) {
        assertTrue(new RewordingCheck(line, List.of(), language).problemWith(reworded).isPresent(), reworded);
    }
}
