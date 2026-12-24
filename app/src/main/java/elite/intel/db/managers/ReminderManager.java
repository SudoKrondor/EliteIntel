package elite.intel.db.managers;

import elite.intel.db.dao.DestinationReminderDao;
import elite.intel.db.util.Database;
import elite.intel.gameapi.ReminderContact;

/**
 * The two standing reminders: the <em>errand</em> the app leaves when it plans a trip, and the commander's own
 * <em>note</em> from "set reminder". They are apart so a search or a trade leg never overwrites what the commander
 * asked to be reminded of. Reminders on a timer are {@link TimedReminderManager}'s.
 */
public final class ReminderManager {
    private static volatile ReminderManager instance;

    private ReminderManager() {
    }

    public static ReminderManager getInstance() {
        ReminderManager result = instance;
        if (result == null) {
            synchronized (ReminderManager.class) {
                result = instance;
                if (result == null) {
                    instance = result = new ReminderManager();
                }
            }
        }
        return result;
    }


    /**
     * The errand, or null when there is none.
     */
    public DestinationReminderDao.Reminder getReminder() {
        return Database.withDao(DestinationReminderDao.class, DestinationReminderDao::get);
    }

    /**
     * A reminder about a place: a system and the sentence to speak. Use
     * {@link #setReminder(String, String, String, ReminderContact)} whenever the port and who to see
     * there are known — the HUD overlay shows them as an objective card, and it cannot take them out
     * of the sentence.
     */
    public void setReminder(String text, String starSystem) {
        setReminder(text, starSystem, null, null);
    }

    /**
     * A reminder about a contact at a port.
     *
     * @param text        the sentence to speak, already localized
     * @param starSystem  destination system
     * @param stationName destination port, or null when there is not one
     * @param contact     who to see there, or null when the reminder is for a place
     */
    public void setReminder(String text, String starSystem, String stationName, ReminderContact contact) {
        save(text, starSystem, stationName, contact, false);
    }

    /**
     * A reminder left by a trade the app is guiding: a leg of the trade route, or the trade found along a
     * plotted route. {@link #clearTradeReminder()} takes it down when the trade is done.
     */
    public void setTradeReminder(String text, String starSystem) {
        save(text, starSystem, null, null, true);
    }

    private void save(String text, String starSystem, String stationName, ReminderContact contact, boolean fromTrade) {
        Database.withDao(DestinationReminderDao.class, dao -> {
            DestinationReminderDao.Reminder data = new DestinationReminderDao.Reminder();
            data.setStarSystem(starSystem);
            data.setReminder(text);
            data.setStationName(stationName);
            data.setContact(ReminderContact.nameOrNull(contact));
            data.setFromTrade(fromTrade);
            dao.save(data);
            return null;
        });
    }

    /**
     * The commander's own reminder, or null when there is none.
     */
    public String getNote() {
        return Database.withDao(DestinationReminderDao.class, DestinationReminderDao::getNote);
    }

    public void setNote(String text) {
        Database.withDao(DestinationReminderDao.class, dao -> {
            dao.saveNote(text);
            return null;
        });
    }

    /**
     * Clears the errand and the commander's note.
     */
    public void clearAll() {
        Database.withDao(DestinationReminderDao.class, dao -> {
            dao.clearAll();
            return null;
        });
    }

    /**
     * Clears the errand; the commander's note stays.
     */
    public void clear() {
        Database.withDao(DestinationReminderDao.class, dao -> {
            dao.clear();
            return null;
        });
    }

    /**
     * Clears the errand only if a trade left it; any other errand stays, and so does the commander's note.
     */
    public void clearTradeReminder() {
        Database.withDao(DestinationReminderDao.class, dao -> {
            dao.clearFromTrade();
            return null;
        });
    }

}
