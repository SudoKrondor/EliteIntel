package elite.intel.ui.screen;

import elite.intel.gameapi.journal.events.dto.shiploadout.ModuleDto;
import elite.intel.gameapi.journal.events.dto.shiploadout.ShipLoadOutDto;
import org.junit.jupiter.api.Test;

import java.util.List;

import static elite.intel.ui.i18n.MultiLingualTextProvider.getText;
import static org.junit.jupiter.api.Assertions.assertEquals;

class FleetArmamentCellTest {

    @Test
    void aShipNotBoardedSinceShowsNothing() {
        assertEquals("", CommanderTabPanel.armamentCell(null));
    }

    @Test
    void anArmedShipShowsItsRoundedDps() {
        assertEquals("10", CommanderTabPanel.armamentCell(build(weapon("Hpt Beamlaser Fixed Small"))));
    }

    @Test
    void aFigureMissingAWeaponIsAFloor() {
        assertEquals("10+", CommanderTabPanel.armamentCell(build(
                weapon("Hpt Beamlaser Fixed Small"), weapon("Hpt Not A Weapon Large"))));
    }

    @Test
    void anArmedShipWithNoKnownFigureIsAQuestion() {
        assertEquals("?", CommanderTabPanel.armamentCell(build(weapon("Hpt Not A Weapon Large"))));
    }

    @Test
    void aShipWithoutWeaponsSaysWhatItIs() {
        assertEquals(getText("player.fleet.dps.civilian"), CommanderTabPanel.armamentCell(build()));
        assertEquals(getText("player.fleet.dps.miningRig"), CommanderTabPanel.armamentCell(build(
                weapon("Hpt Mininglaser Fixed Small"), internal("Int Refinery Size4 Class5"))));
    }

    private static ShipLoadOutDto build(ModuleDto... modules) {
        ShipLoadOutDto build = new ShipLoadOutDto();
        build.setModules(List.of(modules));
        return build;
    }

    private static int slot;

    private static ModuleDto internal(String item) {
        ModuleDto module = weapon(item);
        module.setSlot("Slot0" + (++slot) + "_size4");
        return module;
    }

    private static ModuleDto weapon(String item) {
        ModuleDto module = new ModuleDto();
        module.setSlot("Mediumhardpoint" + (++slot));
        module.setItem(item);
        module.setOn(true);
        module.setHealthPercentage(100f);
        return module;
    }
}
