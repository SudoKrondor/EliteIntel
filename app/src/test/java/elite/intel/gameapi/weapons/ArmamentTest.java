package elite.intel.gameapi.weapons;

import elite.intel.gameapi.journal.events.dto.shiploadout.ModuleDto;
import elite.intel.gameapi.journal.events.dto.shiploadout.ShipLoadOutDto;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ArmamentTest {

    private static final String REFINERY = "Int Refinery Size4 Class5";

    @Test
    void aShipWithWeaponsIsArmedWithItsDps() {
        Armament armament = Armament.of(build(weapon("Hpt Beamlaser Fixed Small"), weapon("Hpt Beamlaser Fixed Small")));

        assertEquals(Armament.Kind.ARMED, armament.kind());
        assertEquals(19.6, armament.total(), 0.01);
        assertTrue(armament.complete());
    }

    @Test
    void miningToolsAndARefineryMakeAMiningRig() {
        Armament armament = Armament.of(build(weapon("Hpt Mininglaser Fixed Medium"),
                weapon("Hpt Mining Abrblstr Turret Small"), internal(REFINERY)));

        assertEquals(Armament.Kind.MINING_RIG, armament.kind());
    }

    @Test
    void aMiningRigWithADefensiveWeaponIsArmed() {
        Armament armament = Armament.of(build(weapon("Hpt Mininglaser Fixed Medium"),
                weapon("Hpt Beamlaser Fixed Small"), internal(REFINERY)));

        assertEquals(Armament.Kind.ARMED, armament.kind());
        assertEquals(9.8, armament.total(), 0.01, "the mining laser adds nothing");
    }

    /** The Mining Lance damages ships, so a rig carrying one is armed. */
    @Test
    void aMiningLanceArmsTheShip() {
        Armament armament = Armament.of(build(weapon("Hpt Mininglaser Fixed Small Advanced"), internal(REFINERY)));

        assertEquals(Armament.Kind.ARMED, armament.kind());
    }

    @Test
    void anExplorersSamplingLaserWithoutARefineryIsCivilian() {
        assertEquals(Armament.Kind.CIVILIAN, Armament.of(build(weapon("Hpt Mininglaser Fixed Small"))).kind());
    }

    @Test
    void noWeaponsIsCivilian() {
        assertEquals(Armament.Kind.CIVILIAN, Armament.of(build(internal("Int Passengercabin Size6 Class3"))).kind());
    }

    @Test
    void anArmedShipWhoseWeaponsAreAllUnknownHasNoFigure() {
        Armament armament = Armament.of(build(weapon("Hpt Not A Weapon Large")));

        assertEquals(Armament.Kind.ARMED, armament.kind());
        assertFalse(armament.hasKnownDps());
    }

    private static ShipLoadOutDto build(ModuleDto... modules) {
        ShipLoadOutDto build = new ShipLoadOutDto();
        build.setModules(new ArrayList<>(List.of(modules)));
        return build;
    }

    private static int hardpoint;

    private static ModuleDto weapon(String item) {
        ModuleDto module = new ModuleDto();
        module.setSlot("Smallhardpoint" + (++hardpoint));
        module.setItem(item);
        module.setOn(true);
        module.setHealthPercentage(100f);
        return module;
    }

    private static ModuleDto internal(String item) {
        ModuleDto module = new ModuleDto();
        module.setSlot("Slot01 Size6");
        module.setItem(item);
        module.setOn(true);
        module.setHealthPercentage(100f);
        return module;
    }
}
