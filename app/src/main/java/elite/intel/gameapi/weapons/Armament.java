package elite.intel.gameapi.weapons;

import elite.intel.gameapi.journal.events.dto.shiploadout.ModuleDto;
import elite.intel.gameapi.journal.events.dto.shiploadout.ShipLoadOutDto;

import java.util.Locale;

/**
 * What a build can do in a fight, for the fleet grid: its raw DPS when it carries anything that damages a ship,
 * otherwise whether it is a mining rig or a civilian ship. A mining build with a defensive weapon counts as armed.
 *
 * @param total    the known weapons' summed DPS; zero unless {@link Kind#ARMED}
 * @param complete false when some weapon's DPS cannot be told, so {@code total} leaves it out
 */
public record Armament(Kind kind, double total, boolean complete) {

    public enum Kind {
        /** At least one fitted weapon damages ships. */
        ARMED,
        /** No weapon, but a refinery and a mining tool: it mines. */
        MINING_RIG,
        /** No weapon: an explorer, a trader, a passenger liner. */
        CIVILIAN
    }

    /**
     * Whether any weapon's DPS is known. False for an armed ship whose every weapon is unknown, which has a weapon
     * but no figure to show.
     */
    public boolean hasKnownDps() {
        return kind == Kind.ARMED && (complete || total > 0);
    }

    public static Armament of(ShipLoadOutDto build) {
        ShipDps.Result dps = ShipDps.of(build);
        boolean armed = dps.weapons().stream().anyMatch(w -> w.source() != ShipDps.Source.NO_SHIP_DAMAGE);
        if (armed) {
            return new Armament(Kind.ARMED, dps.total(), dps.complete());
        }
        boolean miningTool = dps.weapons().stream().anyMatch(w -> w.source() == ShipDps.Source.NO_SHIP_DAMAGE);
        return new Armament(miningTool && hasRefinery(build) ? Kind.MINING_RIG : Kind.CIVILIAN, 0, true);
    }

    /*
     * WHY a refinery as well as a mining tool, as the loadout query's classification has it: an explorer may carry
     * a mining laser for surface materials, but nothing is mined for profit without a refinery.
     */
    private static boolean hasRefinery(ShipLoadOutDto build) {
        if (build.getModules() == null) {
            return false;
        }
        for (ModuleDto module : build.getModules()) {
            String item = module.getItem();
            if (item != null && item.toLowerCase(Locale.ROOT).contains("refinery")) {
                return true;
            }
        }
        return false;
    }
}
