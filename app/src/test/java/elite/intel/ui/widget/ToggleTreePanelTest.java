package elite.intel.ui.widget;

import org.junit.jupiter.api.Test;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseEvent;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;

import static elite.intel.ui.i18n.MultiLingualTextProvider.getText;
import static org.junit.jupiter.api.Assertions.*;

/**
 * The dependency rule of the toggle page: a setting under a parent that is off is greyed out, never
 * changed, and comes back exactly as it was when the parent is turned on again - at any depth.
 */
class ToggleTreePanelTest {

    /**
     * A stored setting the panel reads and writes, standing in for a manager.
     */
    private static final class Stored {
        final AtomicBoolean value;

        Stored(boolean initial) {
            value = new AtomicBoolean(initial);
        }

        SettingToggle toggle(String key, SettingToggle... dependents) {
            return SettingToggle.of(key, value::get, value::set, dependents);
        }
    }

    private final Stored route = new Stored(true);
    private final Stored arrival = new Stored(true);
    private final Stored remainingJumps = new Stored(true);
    private final Stored fuelStars = new Stored(false);
    private final Stored discovery = new Stored(true);

    private final SettingToggle fuelToggle = fuelStars.toggle("automation.announceFuelAvailable");
    private final SettingToggle remainingToggle = remainingJumps.toggle("automation.announceRemainingJumps", fuelToggle);
    private final SettingToggle arrivalToggle = arrival.toggle("automation.announceArrival");
    private final SettingToggle routeToggle = route.toggle("announcements.route", arrivalToggle, remainingToggle);
    private final SettingToggle discoveryToggle = discovery.toggle("announcements.discovery");

    private final ToggleTreePanel panel = new ToggleTreePanel(List.of(discoveryToggle, routeToggle));

    @Test
    void showsStoredValuesAndEverythingLiveWhileParentsAreOn() {
        assertTrue(panel.checkBox(routeToggle).isSelected());
        assertFalse(panel.checkBox(fuelToggle).isSelected());
        for (SettingToggle t : List.of(discoveryToggle, routeToggle, arrivalToggle, remainingToggle, fuelToggle)) {
            assertTrue(panel.checkBox(t).isEnabled(), t.labelKey());
        }
    }

    @Test
    void turningTheRootOffGreysOutEveryDescendantButChangesNothingStored() {
        click(routeToggle);

        assertFalse(route.value.get());
        assertFalse(panel.checkBox(arrivalToggle).isEnabled());
        assertFalse(panel.checkBox(remainingToggle).isEnabled());
        assertFalse(panel.checkBox(fuelToggle).isEnabled());
        // Greyed, not unticked: the tick still shows what the setting will do once the parent is back.
        assertTrue(panel.checkBox(arrivalToggle).isSelected());
        assertTrue(arrival.value.get());
        assertTrue(remainingJumps.value.get());
        // A standalone toggle is nobody's dependent.
        assertTrue(panel.checkBox(discoveryToggle).isEnabled());

        click(routeToggle);
        assertTrue(route.value.get());
        assertTrue(panel.checkBox(arrivalToggle).isEnabled());
        assertTrue(panel.checkBox(fuelToggle).isEnabled());
    }

    @Test
    void aDependentGreysOutOnlyItsOwnDependents() {
        click(remainingToggle);

        assertFalse(remainingJumps.value.get());
        assertFalse(panel.checkBox(fuelToggle).isEnabled());
        assertTrue(panel.checkBox(arrivalToggle).isEnabled());
        assertTrue(panel.checkBox(routeToggle).isEnabled());
    }

    @Test
    void aClickWritesTheSettingAndNothingElse() {
        click(fuelToggle);
        assertTrue(fuelStars.value.get());
        assertTrue(remainingJumps.value.get());
        assertTrue(route.value.get());
    }

    @Test
    void refreshPicksUpAChangeMadeBehindThePanelsBack() {
        route.value.set(false); // a voice command flipped it while the tab was hidden
        panel.refresh();

        assertFalse(panel.checkBox(routeToggle).isSelected());
        assertFalse(panel.checkBox(arrivalToggle).isEnabled());
        assertFalse(panel.checkBox(fuelToggle).isEnabled());
    }

    @Test
    void refreshDoesNotTouchALiveTogglesEnabledState() {
        // A caller may grey a standalone toggle for reasons of its own (the radio channel); refresh must
        // not switch it back on, since only dependents are the panel's to enable.
        JCheckBox discoveryBox = panel.checkBox(discoveryToggle);
        discoveryBox.setEnabled(false);
        panel.refresh();
        assertFalse(discoveryBox.isEnabled());
    }

    @Test
    void anUnknownToggleIsRefused() {
        SettingToggle stranger = new Stored(true).toggle("announcements.mining");
        try {
            panel.checkBox(stranger);
        } catch (IllegalArgumentException expected) {
            assertEquals("Not on this panel: announcements.mining", expected.getMessage());
            return;
        }
        throw new AssertionError("expected IllegalArgumentException");
    }

    @Test
    void columnsLineUpAcrossEveryLevelOfThePageWhateverTheLabelsSay() {
        SettingToggle top1 = new Stored(true).toggle("announcements.discovery");
        SettingToggle topSecondColumn = new Stored(true).toggle("announcements.mining");
        SettingToggle nested1 = new Stored(true).toggle("automation.announceJumpRoute");
        SettingToggle nestedSecondColumn = new Stored(true).toggle("automation.announceJumpDeaths");
        SettingToggle deep1 = new Stored(true).toggle("automation.announceArrival");
        SettingToggle deepSecondColumn = new Stored(true).toggle("automation.announceFuelAvailable");
        SettingToggle deepParent = new Stored(true).toggle("automation.announceRemainingJumps", deep1, deepSecondColumn);
        SettingToggle head = new Stored(true).toggle("announcements.route", nested1, nestedSecondColumn, deepParent);
        ToggleTreePanel page = new ToggleTreePanel(List.of(top1, topSecondColumn, head));
        page.setSize(1200, 600);
        layOut(page);

        int firstColumn = screenX(page, top1);
        int secondColumn = screenX(page, topSecondColumn);
        assertTrue(secondColumn > firstColumn);
        assertEquals(firstColumn, screenX(page, head), "a group head sits in the first column");
        assertEquals(secondColumn, screenX(page, nestedSecondColumn));
        assertEquals(secondColumn, screenX(page, deepSecondColumn));
        assertEquals(screenX(page, nested1) - firstColumn, screenX(page, deep1) - screenX(page, nested1),
                "each level indents by the same amount");
    }

    /**
     * The route group on a page that folds, with what the page remembers.
     */
    private final Set<String> folded = new HashSet<>();

    private ToggleTreePanel foldingPage() {
        return new ToggleTreePanel(List.of(routeToggle), new ToggleTreePanel.Folding(folded::contains,
                (key, isFolded) -> {
                    if (isFolded) folded.add(key);
                    else folded.remove(key);
                }));
    }

    @Test
    void theArrowFoldsTheGroupRemembersItAndChangesNoSetting() {
        ToggleTreePanel page = foldingPage();
        assertTrue(isShown(page, arrivalToggle), "a group nobody folded is open");

        clickArrow(page, routeToggle);

        assertFalse(isShown(page, arrivalToggle));
        assertTrue(isShown(page, routeToggle), "the group's own checkbox stays");
        assertEquals(Set.of("announcements.route"), folded);
        assertTrue(route.value.get());
        assertFalse(isShown(foldingPage(), arrivalToggle), "the next page opens as this one was left");

        clickArrow(page, routeToggle);

        assertTrue(isShown(page, arrivalToggle));
        assertEquals(Set.of(), folded);
    }

    @Test
    void switchingAGroupOffDoesNotFoldIt() {
        ToggleTreePanel page = foldingPage();

        page.checkBox(routeToggle).doClick();

        assertTrue(isShown(page, arrivalToggle));
        assertEquals(Set.of(), folded);
    }

    @Test
    void theCountIsOfWhatIsInEffect() {
        fuelStars.value.set(true);
        ToggleTreePanel page = foldingPage();
        assertEquals(getText("toggles.group.count", 3, 3), page.countText(routeToggle));

        page.checkBox(remainingToggle).doClick();
        assertEquals(getText("toggles.group.count", 1, 3), page.countText(routeToggle),
                "the fuel stars are still ticked, but nothing will say them");

        page.checkBox(routeToggle).doClick();
        assertEquals(getText("toggles.group.off"), page.countText(routeToggle));

        route.value.set(true); // a voice command, while the tab was hidden
        page.refresh();
        assertEquals(getText("toggles.group.count", 1, 3), page.countText(routeToggle));
    }

    private static boolean isShown(ToggleTreePanel page, SettingToggle toggle) {
        for (Component c = page.checkBox(toggle); c != page; c = c.getParent()) {
            if (!c.isVisible()) return false;
        }
        return true;
    }

    private static void clickArrow(ToggleTreePanel page, SettingToggle group) {
        Component arrow = page.arrow(group);
        arrow.setSize(arrow.getPreferredSize());
        for (int id : new int[]{MouseEvent.MOUSE_PRESSED, MouseEvent.MOUSE_RELEASED}) {
            arrow.dispatchEvent(new MouseEvent(arrow, id, 0, 0, 2, 2, 1, false, MouseEvent.BUTTON1));
        }
    }

    private static int screenX(ToggleTreePanel page, SettingToggle toggle) {
        return SwingUtilities.convertPoint(page.checkBox(toggle), 0, 0, page).x;
    }

    private static void layOut(Container container) {
        container.doLayout();
        for (Component child : container.getComponents()) {
            if (child instanceof Container nested) layOut(nested);
        }
    }

    private void click(SettingToggle toggle) {
        panel.checkBox(toggle).doClick();
    }
}
