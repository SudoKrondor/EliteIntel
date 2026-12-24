package elite.intel.announcements;

/**
 * What an unasked line is about, as the Announcements page groups them. Named by activity and not by crew station,
 * because the page is the same whether or not a ship has a crew.
 * <p>
 * A group is a switch of its own: off, nothing in it is spoken, and what the commander chose inside it is kept.
 */
public enum AnnouncementGroup {
    COMBAT,
    EXPLORATION,
    NAVIGATION,
    TRADE_AND_MINING,
    GENERAL;

    /**
     * The key this switch is stored under. Prefixed, so a group and an announcement can never share a row.
     */
    public String storageKey() {
        return "group." + name();
    }
}
