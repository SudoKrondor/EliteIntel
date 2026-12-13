package elite.intel.crew;

import java.util.List;

/**
 * Who speaks a line aboard a ship whose crew is on: VEGA, or one of the four AI officers, each speaking for its own
 * part of the game. The brain stays one - VEGA hears every sentence and picks every tool - and the station only
 * decides whose voice and personality say the reply. See docs/CREW_STATIONS.md.
 * <p>
 * {@link #VEGA} is not a station but the speaker of everything that belongs to none of them, and the only speaker on
 * a ship whose crew is off. It is the default everywhere a station is declared, so an action nobody tagged sounds
 * exactly as it did before the crew existed.
 */
public enum CrewStation {
    VEGA(null),
    /** FSS and DSS, exobiology, Exo-Mastery, cartographic data, codex, HGE, finding mining sites. */
    SCIENCE("the science officer"),
    /** Routes, jumps, arrivals, star system status, fuel and refuel stops, bookmarks, carrier jumps. */
    NAVIGATION("the navigator"),
    /** Combat, targets and subsystems, massacre sets, hunting grounds, conflict zones, bounties, Powerplay. */
    TACTICAL("the tactical officer and XO"),
    /** Markets, commodities, materials, mining cargo, colonisation, ship builds and parts, engineers, trade. */
    LOGISTICS("the quartermaster");

    /**
     * The officer's role as the prompt names it, in English like the rest of the prompt, or null for VEGA. The role
     * is the officer's only name: there are no custom names, so nothing can collide with the wake word.
     */
    private final String role;

    CrewStation(String role) {
        this.role = role;
    }

    /** The four officers, in the order the ship settings dialog lists them. */
    public static final List<CrewStation> OFFICERS = List.of(SCIENCE, NAVIGATION, TACTICAL, LOGISTICS);

    public boolean isVega() {
        return this == VEGA;
    }

    /**
     * The role the identity clause names, for an officer only.
     *
     * @throws IllegalStateException for {@link #VEGA}, which is named, not a role
     */
    public String role() {
        if (role == null) {
            throw new IllegalStateException("VEGA has a name, not a role");
        }
        return role;
    }

    /**
     * A stored station name read back, or null for anything this build does not know (a row written by a newer
     * version). Never {@link #VEGA}: VEGA is never stored, because it is what no row means.
     */
    public static CrewStation fromStored(String stored) {
        if (stored == null) return null;
        for (CrewStation station : OFFICERS) {
            if (station.name().equals(stored)) return station;
        }
        return null;
    }
}
