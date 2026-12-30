package elite.intel.db.managers;

import elite.intel.announcements.Announcement;
import elite.intel.announcements.AnnouncementGroup;
import elite.intel.db.dao.AnnouncementSwitchDao;
import elite.intel.db.util.Database;
import elite.intel.eventbus.UiBus;
import elite.intel.session.PlayerSession;
import elite.intel.ui.event.RadioTransmissionStateChangedEvent;

import java.util.Arrays;

/**
 * Which unasked lines the commander wants to hear. {@link #allows} is the one question a speaker asks: it answers for
 * the announcement and the group over it together, so no subscriber can honour one and forget the other.
 */
public final class AnnouncementManager {

    /** The one row of {@code announcement_switch} that is not a line's or a group's, and is off until turned on. */
    private static final String VARIED_WORDING_KEY = "option.VARIED_WORDING";

    private static volatile AnnouncementManager instance;

    private AnnouncementManager() {
        // Private constructor to prevent instantiation
    }

    public static AnnouncementManager getInstance() {
        if (instance == null) {
            synchronized (AnnouncementManager.class) {
                if (instance == null) {
                    instance = new AnnouncementManager();
                }
            }
        }
        return instance;
    }

    /**
     * Whether a line of this kind may be spoken now: its own switch is on, and so is its group's.
     */
    public boolean allows(Announcement announcement) {
        return isOn(announcement.group()) && isOn(announcement);
    }

    /**
     * Turns every announcement off, or back on.
     * <p>
     * Off closes the groups and leaves the choices inside them alone, so on, said while every group is closed, gives
     * the commander back exactly what they had. While any group is open "all announcements on" means just that, so the
     * ones turned off singly come on too - all but the radio, which is other people talking and has a command of its own.
     */
    public void setAll(boolean on) {
        boolean everyGroupIsOff = Arrays.stream(AnnouncementGroup.values()).noneMatch(this::isOn);
        for (AnnouncementGroup group : AnnouncementGroup.values()) setOn(group, on);
        if (!on || everyGroupIsOff) return;
        for (Announcement announcement : Announcement.values()) {
            if (announcement != Announcement.RADIO) setOn(announcement, true);
        }
    }

    /**
     * Turns one announcement on or off for a commander who asked for it by name, out of sight of the page. Turning it
     * on opens its group too: otherwise VEGA would confirm an announcement that then never came.
     */
    public void setAudible(Announcement announcement, boolean on) {
        if (on) setOn(announcement.group(), true);
        setOn(announcement, on);
    }

    public boolean isOn(AnnouncementGroup group) {
        return stored(group.storageKey());
    }

    public void setOn(AnnouncementGroup group, boolean on) {
        store(group.storageKey(), on);
        if (group == Announcement.RADIO.group()) publishRadioState();
    }

    /**
     * The announcement's own switch, whatever its group says. For the page that shows both; a speaker wants
     * {@link #allows}.
     */
    public boolean isOn(Announcement announcement) {
        PlayerSession session = PlayerSession.getInstance();
        // WHY two homes: these six had a setting before there were groups, and V2.0 reads it where it is.
        return switch (announcement) {
            case DISCOVERIES -> Boolean.TRUE.equals(session.isDiscoveryAnnouncementOn());
            case ROUTE -> Boolean.TRUE.equals(session.isRouteAnnouncementOn());
            case PLANETARY_APPROACH -> Boolean.TRUE.equals(session.isPlanetaryApproachAnnouncementOn());
            case MINING -> Boolean.TRUE.equals(session.isMiningAnnouncementOn());
            case CARGO_SCOOP_PICKUPS -> session.isCargoScoopPickupAnnouncementOn();
            case RADIO -> Boolean.TRUE.equals(session.isRadioTransmissionOn());
            case TARGETS, KILLS, CRIMES, PIRATE_ALERT, NEW_DISCOVERIES, SAMPLE_DISTANCE, TOUCHDOWN, THREAT_LEVEL,
                 CARRIER_JUMPS, GLIDE, NEUTRON_BOOST, SHIP_DISTANCE, SALES, TRADE_ROUTE, CONSTRUCTION_MARKET, MISSIONS, FINANCE, PROMOTIONS,
                 SOCIAL, WELCOME_BACK, NEW_SHIP, SHIP_INTRODUCTION ->
                    stored(announcement.storageKey());
        };
    }

    public void setOn(Announcement announcement, boolean on) {
        PlayerSession session = PlayerSession.getInstance();
        switch (announcement) {
            case DISCOVERIES -> session.setDiscoveryAnnouncementOn(on);
            case ROUTE -> session.setRouteAnnouncementOn(on);
            case PLANETARY_APPROACH -> session.setPlanetaryApproachAnnouncementOn(on);
            case MINING -> session.setMiningAnnouncementOn(on);
            case CARGO_SCOOP_PICKUPS -> session.setCargoScoopPickupAnnouncementOn(on);
            case RADIO -> {
                session.setRadioTransmissionOn(on);
                publishRadioState();
            }
            case TARGETS, KILLS, CRIMES, PIRATE_ALERT, NEW_DISCOVERIES, SAMPLE_DISTANCE, TOUCHDOWN, THREAT_LEVEL,
                 CARRIER_JUMPS, GLIDE, NEUTRON_BOOST, SHIP_DISTANCE, SALES, TRADE_ROUTE, CONSTRUCTION_MARKET, MISSIONS, FINANCE, PROMOTIONS,
                 SOCIAL, WELCOME_BACK, NEW_SHIP, SHIP_INTRODUCTION ->
                    store(announcement.storageKey(), on);
        }
    }

    /**
     * Whether announcements are to be reworded by the LLM rather than spoken as written. Above every group: it is
     * about how the lines are said, not which. Off unless chosen, for with a cloud AI each line then costs tokens.
     */
    public boolean isWordingVaried() {
        return Database.withDao(AnnouncementSwitchDao.class, dao -> dao.find(VARIED_WORDING_KEY).orElse(false));
    }

    public void setWordingVaried(boolean on) {
        store(VARIED_WORDING_KEY, on);
    }

    /**
     * Tells the radio volume slider whether the radio can be heard: its own switch and its group's together.
     */
    private void publishRadioState() {
        UiBus.publish(new RadioTransmissionStateChangedEvent(allows(Announcement.RADIO)));
    }

    /**
     * On until the commander says otherwise: every one of these lines was spoken before it had a switch.
     */
    private static boolean stored(String key) {
        return Database.withDao(AnnouncementSwitchDao.class, dao -> dao.find(key).orElse(true));
    }

    private static void store(String key, boolean on) {
        Database.withDao(AnnouncementSwitchDao.class, dao -> {
            dao.save(key, on);
            return Void.TYPE;
        });
    }
}
