package elite.intel.ui.screen;

import elite.intel.announcements.Announcement;
import elite.intel.announcements.AnnouncementGroup;
import elite.intel.db.managers.AnnouncementManager;
import elite.intel.ui.widget.SettingToggle;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Every announcement has its checkbox on the Announcements page, under its own group. The compiler demands a new one
 * everywhere but there, and one left out would be a switch nobody can see.
 */
class AnnouncementTogglesTest {

    private final AnnouncementManager announcements = AnnouncementManager.getInstance();
    private final Map<Announcement, Boolean> before = new EnumMap<>(Announcement.class);

    @BeforeEach
    void everythingOn() {
        for (Announcement announcement : Announcement.values()) {
            before.put(announcement, announcements.isOn(announcement));
            announcements.setOn(announcement, true);
        }
    }

    @AfterEach
    void restore() {
        before.forEach(announcements::setOn);
        for (AnnouncementGroup group : AnnouncementGroup.values()) announcements.setOn(group, true);
    }

    @Test
    void everyAnnouncementIsOnThePageOnceUnderItsOwnGroup() {
        List<Announcement> onThePage = new ArrayList<>();
        for (SettingToggle group : CommanderTabPanel.announcementToggles()) {
            AnnouncementGroup moved = groupBehind(group);
            for (SettingToggle line : group.dependents()) {
                Announcement announcement = announcementBehind(line);
                assertEquals(moved, announcement.group(), line.labelKey());
                onThePage.add(announcement);
            }
        }

        assertEquals(List.of(Announcement.values()), onThePage.stream().sorted().toList());
    }

    private AnnouncementGroup groupBehind(SettingToggle toggle) {
        toggle.write().accept(false);
        List<AnnouncementGroup> off = Arrays.stream(AnnouncementGroup.values())
                .filter(group -> !announcements.isOn(group)).toList();
        toggle.write().accept(true);
        assertEquals(1, off.size(), toggle.labelKey());
        return off.getFirst();
    }

    private Announcement announcementBehind(SettingToggle toggle) {
        toggle.write().accept(false);
        List<Announcement> off = Arrays.stream(Announcement.values())
                .filter(announcement -> !announcements.isOn(announcement)).toList();
        toggle.write().accept(true);
        assertEquals(1, off.size(), toggle.labelKey());
        return off.getFirst();
    }
}
