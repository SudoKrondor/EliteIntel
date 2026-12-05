package elite.intel.junit.util;

import elite.intel.util.SpokenName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

/**
 * A name in capitals is read as a word, not spelled (#138), and nothing the commander wrote on purpose changes.
 */
class SpokenNameTest {

    @Test
    void carrierNameInCapitalsIsTitleCased() {
        assertEquals("Gray", SpokenName.of("GRAY"));
        assertEquals("Lone Wolf", SpokenName.of("LONE WOLF"));
        assertEquals("Dawntreader", SpokenName.of("DAWNTREADER"));
    }

    @Test
    void callsignAndNumbersAreKeptForSpelling() {
        assertEquals("Dawntreader JZY-4XL", SpokenName.of("DAWNTREADER JZY-4XL"));
        assertEquals("Babylon 5", SpokenName.of("BABYLON 5"));
        assertEquals("GHY-L8X", SpokenName.of("GHY-L8X"));
    }

    @Test
    void nameWithAnyLowerCaseIsAsTheCommanderWroteIt() {
        assertEquals("DawnTreader", SpokenName.of("DawnTreader"));
        assertEquals("dawnCruiser", SpokenName.of("dawnCruiser"));
        assertEquals("HMS Victory", SpokenName.of("HMS Victory"));
    }

    @Test
    void apostropheStaysInsideTheWord() {
        assertEquals("Schroter's Progress", SpokenName.of("SCHROTER'S PROGRESS"));
    }

    @Test
    void singleLetterAndEmptyPassThrough() {
        assertEquals("A", SpokenName.of("A"));
        assertEquals("", SpokenName.of(""));
        assertEquals("  ", SpokenName.of("  "));
        assertNull(SpokenName.of(null));
    }
}
