package elite.intel.announcements;

/**
 * A kind of line the app speaks without being asked, that the commander can turn off.
 * <p>
 * A subscriber asks {@link elite.intel.db.managers.AnnouncementManager#allows} before it speaks one, and only before it
 * speaks: whatever else the event means to the app is recorded either way.
 * <p>
 * Deliberately not here, because they are always spoken: low fuel, oxygen and health, refuel warnings, the commander's
 * reminders, setup and binding warnings, and the answer to anything the commander asked for.
 * <p>
 * Not here either, because each is controlled elsewhere: the high grade emissions alert (a setting of each ship), the
 * crew officers' remarks (the crew editor, per ship), and the lines FrameShift Command sends.
 */
public enum Announcement {
    TARGETS(AnnouncementGroup.COMBAT),
    KILLS(AnnouncementGroup.COMBAT),
    /**
     * Crimes as they are committed, the reckoning after a spree, and a change of legal status.
     */
    CRIMES(AnnouncementGroup.COMBAT),
    /**
     * A pirate hailing a loaded ship. Only spoken while the radio is off, since the radio plays the hail itself.
     */
    PIRATE_ALERT(AnnouncementGroup.COMBAT),

    DISCOVERIES(AnnouncementGroup.EXPLORATION),
    /**
     * A system nobody had been to, or a new terraformable or valuable planet in it. Apart from {@link #DISCOVERIES},
     * which many commanders have off, because these were always spoken before there were switches.
     */
    NEW_DISCOVERIES(AnnouncementGroup.EXPLORATION),
    /**
     * Whether we are far enough from the last sample to take the next one.
     */
    SAMPLE_DISTANCE(AnnouncementGroup.EXPLORATION),

    ROUTE(AnnouncementGroup.NAVIGATION),
    PLANETARY_APPROACH(AnnouncementGroup.NAVIGATION),
    TOUCHDOWN(AnnouncementGroup.NAVIGATION),
    /**
     * The threat level of a signal source we dropped at.
     */
    THREAT_LEVEL(AnnouncementGroup.NAVIGATION),
    CARRIER_JUMPS(AnnouncementGroup.NAVIGATION),
    GLIDE(AnnouncementGroup.NAVIGATION),
    /**
     * The warning that a neutron boost is about to plot the next waypoint, and the word when it then did not. The
     * plotting itself has its own setting, and goes ahead unannounced while this is off.
     */
    NEUTRON_BOOST(AnnouncementGroup.NAVIGATION),
    /**
     * The SRV nearing the distance at which the ship leaves on its own.
     */
    SHIP_DISTANCE(AnnouncementGroup.NAVIGATION),

    MINING(AnnouncementGroup.TRADE_AND_MINING),
    CARGO_SCOOP_PICKUPS(AnnouncementGroup.TRADE_AND_MINING),
    SALES(AnnouncementGroup.TRADE_AND_MINING),
    /**
     * The next stop of a trade route, or of a route being monetized.
     */
    TRADE_ROUTE(AnnouncementGroup.TRADE_AND_MINING),
    /**
     * A market has nothing left that the construction build still needs.
     */
    CONSTRUCTION_MARKET(AnnouncementGroup.TRADE_AND_MINING),

    RADIO(AnnouncementGroup.GENERAL),
    MISSIONS(AnnouncementGroup.GENERAL),
    FINANCE(AnnouncementGroup.GENERAL),
    PROMOTIONS(AnnouncementGroup.GENERAL),
    /**
     * Friends coming and going, and wing invites.
     */
    SOCIAL(AnnouncementGroup.GENERAL),
    /**
     * Coming home: to our own carrier, or from the SRV to the ship.
     */
    WELCOME_BACK(AnnouncementGroup.GENERAL),
    /**
     * A ship joining the fleet. What it cost is {@link #FINANCE}'s.
     */
    NEW_SHIP(AnnouncementGroup.GENERAL),
    /**
     * VEGA introducing the ship we just switched to.
     */
    SHIP_INTRODUCTION(AnnouncementGroup.GENERAL);

    private final AnnouncementGroup group;

    Announcement(AnnouncementGroup group) {
        this.group = group;
    }

    public AnnouncementGroup group() {
        return group;
    }

    /**
     * The key this switch is stored under, for the ones {@code announcement_switch} holds.
     */
    public String storageKey() {
        return name();
    }
}
