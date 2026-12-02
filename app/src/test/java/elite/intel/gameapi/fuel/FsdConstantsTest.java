package elite.intel.gameapi.fuel;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FsdConstantsTest {

    @Test
    void readsTheJournalSpellingAndTheStoredOne() {
        assertEquals(2.45, FsdConstants.powerConstant("int_hyperdrive_size5_class5").orElseThrow());
        assertEquals(2.45, FsdConstants.powerConstant("Int Hyperdrive Size5 Class5").orElseThrow());
        assertEquals(5.0, FsdConstants.stockMaxFuel("Int Hyperdrive Size5 Class5").orElseThrow());
        assertEquals(10.5, FsdConstants.boosterBonusLy("Int Guardianfsdbooster Size5"));
    }

    @Test
    void scoDrivesHaveTheirOwnFuelButTheSamePower() {
        assertEquals(2.75, FsdConstants.powerConstant("int_hyperdrive_overcharge_size7_class5").orElseThrow());
        assertEquals(13.1, FsdConstants.stockMaxFuel("int_hyperdrive_overcharge_size7_class5").orElseThrow());
        assertEquals(12.8, FsdConstants.stockMaxFuel("int_hyperdrive_size7_class5").orElseThrow());
    }

    @Test
    void theSize8MkIIBreaksThePattern() {
        String mk2 = "int_hyperdrive_overcharge_size8_class5_overchargebooster_mkii";
        assertEquals(2.50, FsdConstants.powerConstant(mk2).orElseThrow());
        assertEquals(6.8, FsdConstants.stockMaxFuel(mk2).orElseThrow());
    }

    @Test
    void anUnknownDriveHasNoGuessedFuel() {
        assertTrue(FsdConstants.stockMaxFuel("int_hyperdrive_overcharge_size3_class1").isEmpty());
        assertTrue(FsdConstants.powerConstant("int_fuelscoop_size5_class5").isEmpty());
        assertEquals(0, FsdConstants.boosterBonusLy("int_fuelscoop_size5_class5"));
    }

    @Test
    void tellsTheDriveAndTheBoosterApart() {
        assertTrue(FsdConstants.isFrameShiftDrive("Int Hyperdrive Size6 Class5"));
        assertFalse(FsdConstants.isFrameShiftDrive("Int Guardianfsdbooster Size5"));
        assertTrue(FsdConstants.isGuardianBooster("Int Guardianfsdbooster Size5"));
    }
}
