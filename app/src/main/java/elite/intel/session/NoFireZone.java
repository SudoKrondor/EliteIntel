package elite.intel.session;

import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Whether the ship is inside a station's no-fire zone, as the journal last said.
 * <p>
 * <b>Where it comes from.</b> Status.json has no flag for it. The journal does: station traffic control sends
 * {@code ReceiveText} {@code $STATION_NoFireZone_entered;} (or {@code _entered_deployed;} when the hardpoints
 * are already out) on the way in and {@code $STATION_NoFireZone_exited;} on the way out, in every client
 * language, from every station, port, megaship and fleet carrier. The game also re-sends the entry on load
 * when the commander logged out in space inside a zone.
 * <p>
 * <b>What the messages miss</b>, measured on a 2017-2026 journal archive, and what stands in for them:
 * <ul>
 *     <li>Loading the game docked sends no entry, yet the ship that then undocks is inside the zone until
 *     the exit arrives - so {@code Undocked} enters it, for every port that has one.</li>
 *     <li>Leaving by supercruise or a jump, dying, or reloading often sends no exit - those leave it.</li>
 * </ul>
 * In memory only: it describes where the ship is right now, and a restart forgets it until the next message
 * or undocking, which callers must read as "outside".
 */
public final class NoFireZone {

    private static final NoFireZone INSTANCE = new NoFireZone();

    private final AtomicBoolean inside = new AtomicBoolean(false);

    private NoFireZone() {
    }

    public static NoFireZone getInstance() {
        return INSTANCE;
    }

    public void entered() {
        inside.set(true);
    }

    public void left() {
        inside.set(false);
    }

    /**
     * True while the journal says the ship is inside a station's no-fire zone.
     */
    public boolean isInside() {
        return inside.get();
    }
}
