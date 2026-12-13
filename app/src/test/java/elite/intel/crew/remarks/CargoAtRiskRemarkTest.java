package elite.intel.crew.remarks;

import elite.intel.gameapi.search.edsm.dto.DeathsDto;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** The XO warns only with cargo aboard, and only past ten ships lost in the system in the last day. */
class CargoAtRiskRemarkTest {

    @Test
    void moreThanTenLostWithCargoAboardWarns() {
        assertTrue(CargoAtRiskRemark.warns(11, 4));
        assertFalse(CargoAtRiskRemark.warns(10, 4), "ten is not above ten");
    }

    @Test
    void anEmptyHoldHasNothingToLose() {
        assertFalse(CargoAtRiskRemark.warns(80, 0));
    }

    @Test
    void anAnswerThatArrivesAfterTheNextJumpIsNotSaid() {
        assertTrue(CargoAtRiskRemark.stillIn("Shinrarta Dezhra", "shinrarta dezhra"));
        assertFalse(CargoAtRiskRemark.stillIn("Shinrarta Dezhra", "Sol"), "already jumped on");
        assertFalse(CargoAtRiskRemark.stillIn("Shinrarta Dezhra", null), "no longer placed anywhere");
    }

    @Test
    void noFigureFromEdsmIsNoReasonToWarn() {
        assertEquals(0, CargoAtRiskRemark.lostToday(null));
        assertEquals(0, CargoAtRiskRemark.lostToday(new DeathsDto()));
    }
}
