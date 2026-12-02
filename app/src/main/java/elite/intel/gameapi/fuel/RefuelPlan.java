package elite.intel.gameapi.fuel;

import elite.intel.gameapi.search.spansh.station.refuel.RefuelStation;

/**
 * What a ship without a fuel scoop has to do about fuel on its route.
 */
public sealed interface RefuelPlan {

    /**
     * Nothing to say: the ship arrives with fuel to spare, or arrives short of the margin with no station
     * found to do better.
     */
    record NoStop() implements RefuelPlan {
    }

    /**
     * Refuel at a station in a system the route passes through.
     *
     * @param jump the jump that arrives there; 0 is the system the ship is in now
     */
    record OnRoute(RefuelStation station, int jump, int totalJumps) implements RefuelPlan {
    }

    /**
     * Refuel at a station one jump off the route.
     *
     * @param afterJump  the jump after which to leave the route; 0 is from where the ship is now
     * @param fromSystem the route system the detour leaves from
     */
    record Detour(RefuelStation station, int afterJump, String fromSystem, int totalJumps) implements RefuelPlan {
    }

    /**
     * The ship runs out of fuel on the way and no station was found within its reach.
     *
     * @param jumpsPossible how many of the route's jumps it can make; 0 means not even the next one
     */
    record Unreachable(int jumpsPossible, int totalJumps) implements RefuelPlan {
    }
}
