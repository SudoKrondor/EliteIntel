package elite.intel.ai.brain.actions.handlers.commands.builtin;

import elite.intel.ai.brain.actions.handlers.commands.builtin.LeftPanelDockingRequest.AfterBack;
import elite.intel.ai.brain.actions.handlers.commands.builtin.LeftPanelDockingRequest.Outcome;
import elite.intel.session.ui.LeftPanel;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Drives the request against a left panel that behaves as issue #137 describes the game's: it reopens on the tab
 * it was left on, and a select on any tab but Contacts opens a card there.
 */
class LeftPanelDockingRequestTest {

    @Test
    void anUntouchedPanelGoesStraightToContacts() {
        FakeLeftPanel panel = new FakeLeftPanel(LeftPanel.NAVIGATION, true);

        assertEquals(Outcome.SENT, new LeftPanelDockingRequest(panel).run());
        assertEquals(1, panel.selects);
        assertTrue(panel.closedOnContacts);
    }

    @Test
    void aPanelTheCommanderLeftOnNavigationWorksWithoutAsking() {
        FakeLeftPanel panel = new FakeLeftPanel(LeftPanel.NAVIGATION, false);

        assertEquals(Outcome.SENT, new LeftPanelDockingRequest(panel).run());
        assertEquals(1, panel.selects);
        assertTrue(panel.assumedWhileOpen, "the assumption is made once the panel is open");
        assertTrue(panel.closedOnContacts, "a proven request makes the tab known again");
    }

    @ParameterizedTest
    @EnumSource(value = LeftPanel.class, names = {"SYSTEM", "TRANSACTIONS", "CONTACTS"})
    void aPanelLeftElsewhereCostsOneSelectThenSaysSo(LeftPanel leftOn) {
        FakeLeftPanel panel = new FakeLeftPanel(leftOn, false);

        assertEquals(Outcome.NOT_SENT_TAB_ASSUMED, new LeftPanelDockingRequest(panel).run());
        assertEquals(1, panel.selects);
        assertFalse(panel.cardOpen, "the card the select opened is backed out of");
        assertFalse(panel.open);
        assertTrue(panel.closedOnUnknownTab);
    }

    @Test
    void aMissOnATrackedTabKeepsTheTabKnown() {
        FakeLeftPanel panel = new FakeLeftPanel(LeftPanel.NAVIGATION, true);
        panel.stationAnswers = false;

        assertEquals(Outcome.NOT_SENT, new LeftPanelDockingRequest(panel).run());
        assertEquals(1, panel.selects);
        assertTrue(panel.closedOnContacts, "out of range is no reason to forget the tab");
    }

    @Test
    void stopsWhenThePanelWillNotOpen() {
        FakeLeftPanel panel = new FakeLeftPanel(LeftPanel.NAVIGATION, true);
        panel.opens = false;

        assertEquals(Outcome.LOST_THE_PANEL, new LeftPanelDockingRequest(panel).run());
        assertEquals(0, panel.selects);
    }

    @Test
    void stopsWhenTheCommanderTakesThePanelBeforeTheTabSteps() {
        FakeLeftPanel panel = new FakeLeftPanel(LeftPanel.NAVIGATION, true);
        panel.tabLostOnOpen = true;

        assertEquals(Outcome.LOST_THE_PANEL, new LeftPanelDockingRequest(panel).run());
        assertEquals(0, panel.selects);
        assertFalse(panel.open);
    }

    private static final class FakeLeftPanel implements LeftPanelDockingRequest.LeftPanelControls {
        private static final int TABS = LeftPanel.values().length;

        private final boolean tracked;
        private int tab;
        // Where the request believes the panel is; Elite-Intel always closes it on Navigation.
        private LeftPanel believed;
        boolean opens = true;
        boolean stationAnswers = true;
        boolean tabLostOnOpen;

        boolean open;
        boolean cardOpen;
        boolean replyPending;
        boolean assumedWhileOpen;
        boolean closedOnContacts;
        boolean closedOnUnknownTab;
        int selects;

        /** @param leftOn where the panel really is; @param tracked whether Elite-Intel was the last to have it */
        FakeLeftPanel(LeftPanel leftOn, boolean tracked) {
            this.tab = leftOn.getIndex();
            this.tracked = tracked;
            this.believed = tracked ? LeftPanel.NAVIGATION : null;
        }

        @Override
        public boolean isTabTracked() {
            return tracked;
        }

        @Override
        public boolean open() {
            open = opens;
            return opens;
        }

        @Override
        public void assumeNavigation() {
            assumedWhileOpen = open;
            believed = LeftPanel.NAVIGATION;
        }

        @Override
        public boolean goToContacts() {
            assertTrue(open);
            assertNotNull(believed, "stepped from a tab nobody knows or assumed");
            if (tabLostOnOpen) {
                return false;
            }
            int steps = (LeftPanel.CONTACTS.getIndex() - believed.getIndex() + TABS) % TABS;
            tab = (tab + steps) % TABS;
            return true;
        }

        @Override
        public void forgetEarlierReplies() {
            replyPending = false;
        }

        @Override
        public void pressRequestDocking() {
            assertTrue(open, "keys pressed into a closed panel");
            assertFalse(cardOpen, "select pressed with a card open");
            selects++;
            if (tab == LeftPanel.CONTACTS.getIndex()) {
                replyPending = stationAnswers;
            } else {
                cardOpen = true;
            }
        }

        @Override
        public boolean awaitReply() {
            return replyPending;
        }

        @Override
        public AfterBack back() {
            if (cardOpen) {
                cardOpen = false;
                return AfterBack.PANEL_STILL_OPEN;
            }
            open = false;
            return AfterBack.PANEL_CLOSED;
        }

        @Override
        public void closeOnContacts() {
            assertEquals(LeftPanel.CONTACTS.getIndex(), tab);
            closedOnContacts = true;
            open = false;
        }

        @Override
        public void closeOnUnknownTab() {
            closedOnUnknownTab = true;
            open = false;
        }
    }
}
