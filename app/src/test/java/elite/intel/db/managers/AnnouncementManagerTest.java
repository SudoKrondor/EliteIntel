package elite.intel.db.managers;

import com.google.common.eventbus.Subscribe;
import elite.intel.announcements.Announcement;
import elite.intel.announcements.AnnouncementGroup;
import elite.intel.db.util.Database;
import elite.intel.eventbus.UiBus;
import elite.intel.ui.event.RadioTransmissionStateChangedEvent;
import org.jdbi.v3.core.Handle;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The announcement switches (migration 21000): on until moved, silent under a group that is off, and given back as they
 * were when the group comes on again.
 */
class AnnouncementManagerTest {

    private final AnnouncementManager announcements = AnnouncementManager.getInstance();
    private final Map<Announcement, Boolean> before = new EnumMap<>(Announcement.class);
    private final List<Boolean> radioStates = new ArrayList<>();

    @Subscribe
    public void onRadioState(RadioTransmissionStateChangedEvent event) {
        radioStates.add(event.on());
    }

    @BeforeEach
    void everythingOn() {
        for (Announcement announcement : Announcement.values()) before.put(announcement, announcements.isOn(announcement));
        clearSwitches();
        for (Announcement announcement : Announcement.values()) announcements.setOn(announcement, true);
        UiBus.register(this);
    }

    @AfterEach
    void restore() {
        UiBus.unregister(this);
        before.forEach(announcements::setOn);
        clearSwitches();
    }

    private static void clearSwitches() {
        try (Handle handle = Database.init()) {
            handle.execute("DELETE FROM announcement_switch");
        }
    }

    @Test
    void aSwitchNobodyMovedIsOn() {
        clearSwitches();

        assertTrue(announcements.allows(Announcement.TARGETS));
        assertTrue(announcements.allows(Announcement.KILLS));
        for (AnnouncementGroup group : AnnouncementGroup.values()) assertTrue(announcements.isOn(group), group.name());
    }

    @Test
    void everySwitchIsStoredAndSilencesOnlyItself() {
        for (Announcement moved : Announcement.values()) {
            announcements.setOn(moved, false);
            for (Announcement other : Announcement.values()) {
                assertEquals(other != moved, announcements.allows(other), other + " with " + moved + " off");
            }
            announcements.setOn(moved, true);
        }
    }

    @Test
    void aGroupSilencesItsOwnAndKeepsTheirSwitches() {
        announcements.setOn(Announcement.KILLS, false);

        announcements.setOn(AnnouncementGroup.COMBAT, false);

        assertFalse(announcements.allows(Announcement.TARGETS));
        assertTrue(announcements.isOn(Announcement.TARGETS), "what the commander chose is kept");
        assertTrue(announcements.allows(Announcement.DISCOVERIES), "another group is not touched");

        announcements.setOn(AnnouncementGroup.COMBAT, true);

        assertTrue(announcements.allows(Announcement.TARGETS));
        assertFalse(announcements.allows(Announcement.KILLS));
    }

    @Test
    void allOffThenOnGivesBackWhatTheCommanderHad() {
        announcements.setOn(Announcement.TARGETS, false);

        announcements.setAll(false);
        for (Announcement announcement : Announcement.values()) assertFalse(announcements.allows(announcement));

        announcements.setAll(true);
        for (Announcement announcement : Announcement.values()) {
            assertEquals(announcement != Announcement.TARGETS, announcements.allows(announcement), announcement.name());
        }
    }

    @Test
    void allOnWithNoGroupOffTurnsOnTheOnesTurnedOffSinglyButNotTheRadio() {
        announcements.setOn(Announcement.ROUTE, false);
        announcements.setOn(Announcement.TARGETS, false);
        announcements.setOn(Announcement.RADIO, false);

        announcements.setAll(true);

        assertTrue(announcements.allows(Announcement.ROUTE));
        assertTrue(announcements.allows(Announcement.TARGETS));
        assertFalse(announcements.allows(Announcement.RADIO));
    }

    @Test
    void allOnWithOnlySomeGroupsOffTurnsOnTheSingleOnesToo() {
        announcements.setOn(AnnouncementGroup.NAVIGATION, false);
        announcements.setOn(Announcement.TARGETS, false);

        announcements.setAll(true);

        assertTrue(announcements.allows(Announcement.ROUTE));
        assertTrue(announcements.allows(Announcement.TARGETS), "VEGA has just said that all announcements are on");
    }

    @Test
    void askingForOneByNameOpensItsGroupSoItIsHeard() {
        announcements.setAll(false);

        announcements.setAudible(Announcement.MINING, true);

        assertTrue(announcements.allows(Announcement.MINING));
        assertFalse(announcements.isOn(AnnouncementGroup.COMBAT));
    }

    @Test
    void silencingOneByNameLeavesItsGroupAlone() {
        announcements.setAudible(Announcement.MINING, false);

        assertFalse(announcements.allows(Announcement.MINING));
        assertTrue(announcements.isOn(AnnouncementGroup.TRADE_AND_MINING));
    }

    @Test
    void theWordingVariesOnlyWhenChosenAndWhateverTheGroupsSay() {
        assertFalse(announcements.isWordingVaried(), "it costs tokens, so it is off until chosen");

        announcements.setWordingVaried(true);
        assertTrue(announcements.isWordingVaried());

        announcements.setOn(AnnouncementGroup.GENERAL, false);
        assertTrue(announcements.isWordingVaried(), "it stands above the groups, so none of them switches it off");
    }

    @Test
    void theRadioSliderIsToldWhenItsGroupMoves() {
        announcements.setOn(AnnouncementGroup.GENERAL, false);
        announcements.setOn(AnnouncementGroup.GENERAL, true);
        announcements.setOn(AnnouncementGroup.COMBAT, false);

        assertEquals(List.of(false, true), radioStates);
    }

    @Test
    void theRadioSliderIsToldWhenTheRadioItselfMoves() {
        announcements.setOn(Announcement.RADIO, false);
        announcements.setOn(Announcement.RADIO, true);

        assertEquals(List.of(false, true), radioStates);
    }

    @Test
    void theRadioUnderAClosedGroupIsReportedAsNotHeard() {
        announcements.setOn(AnnouncementGroup.GENERAL, false);
        radioStates.clear();

        announcements.setOn(Announcement.RADIO, true);

        assertEquals(List.of(false), radioStates);
    }
}
