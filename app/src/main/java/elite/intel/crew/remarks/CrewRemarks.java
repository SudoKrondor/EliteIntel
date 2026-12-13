package elite.intel.crew.remarks;

import elite.intel.crew.CrewStation;

import java.util.Set;

/**
 * The crew's remarks: an officer speaking up unasked about its own station, with something the commander can act on.
 * Each remark is deterministic - a fixed line from the events bundle, filled from journal and ledger data - never
 * free talk from the LLM. Each is off until the commander ticks Remarks on that officer's row in the ship settings
 * dialog, and is said only while the ship's crew is on ({@code Crew.remarksOn}), so a ship whose crew is off sounds
 * exactly as it did before the crew. See docs/CREW_STATIONS.md.
 * <p>
 * Unrequested speech is the fastest way to make people turn a crew off, so each remark is said once per thing it is
 * about - a system, a market - and only when it has something worth hearing.
 */
public final class CrewRemarks {

    /**
     * The officers that have a remark to make; the ship settings dialog offers Remarks only on their rows. The
     * navigator has none: fuel, refuel stops, arrivals and the road ahead are already announcements of its own.
     */
    public static final Set<CrewStation> STATIONS = Set.of(CrewStation.SCIENCE, CrewStation.TACTICAL, CrewStation.LOGISTICS);

    private CrewRemarks() {
    }
}
