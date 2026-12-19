package elite.intel.ui.screen.settings;

import com.formdev.flatlaf.FlatLightLaf;
import elite.intel.bindforge.rules.KeyAccess;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import static elite.intel.ui.i18n.MultiLingualTextProvider.getText;
import static elite.intel.ui.theme.HudPalette.HUD_COLOR_ROLE_INFORMATION;
import static elite.intel.ui.theme.HudPalette.HUD_COLOR_ROLE_WARNING;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The honk row of the ship settings with a trigger VEGA cannot press: Honk system on entry is shown off and cannot be
 * ticked, a line says why, and the trigger stays open so the commander can pick one that works. The stored setting is
 * left as it was, so it comes back by itself once the trigger can be pressed (Krondor, 2026-12-19). The fire group and
 * trigger stay open with the box unticked too: the voice command's honk uses them.
 */
class HonkSystemSettingsPanelTest {

    private static LookAndFeel previousLookAndFeel;

    /** The look and feel {@code App} starts with: a HUD combo box asks it for its cell padding when its pick changes. */
    @BeforeAll
    static void useTheAppsLookAndFeel() {
        previousLookAndFeel = UIManager.getLookAndFeel();
        FlatLightLaf.setup();
    }

    @AfterAll
    static void restoreLookAndFeel() throws UnsupportedLookAndFeelException {
        UIManager.setLookAndFeel(previousLookAndFeel);
    }

    private final AtomicBoolean honkOnJump = new AtomicBoolean(true);
    private final AtomicInteger trigger = new AtomicInteger(1);
    private final AtomicReference<String> fireGroup = new AtomicReference<>("A");

    @Test
    void aClashingTriggerTurnsTheHonkOffAndSaysWhy() {
        JPanel row = build(Map.of(1, KeyAccess.CLASHES, 2, KeyAccess.PRESSABLE));

        assertFalse(checkBox(row).isEnabled());
        assertFalse(checkBox(row).isSelected());
        assertTrue(triggerBox(row).isEnabled(), "picking the other trigger is the fix");
        assertEquals(getText("automation.honk.triggerClashes"), reason(row).getText());
        assertTrue(reason(row).isVisible());
        assertEquals(HUD_COLOR_ROLE_WARNING, reason(row).getForeground(), "a clash is a fault");
        assertTrue(honkOnJump.get(), "shown off, not stored off");
    }

    @Test
    void aTriggerWithNoKeySaysSo() {
        JPanel row = build(Map.of(1, KeyAccess.NO_KEY, 2, KeyAccess.PRESSABLE));

        assertFalse(checkBox(row).isEnabled());
        assertEquals(getText("automation.honk.noTriggerKey"), reason(row).getText());
        assertTrue(reason(row).isVisible());
        assertEquals(HUD_COLOR_ROLE_INFORMATION, reason(row).getForeground(),
                "no key is a choice, as BindForge's AI ACCESS column shows it");
    }

    /** With the box unticked the voice command still honks, on this fire group and trigger, so both can be changed. */
    @Test
    void theFireGroupAndTriggerStayOpenWithTheHonkOnEntryOff() {
        honkOnJump.set(false);
        JPanel row = build(Map.of(1, KeyAccess.PRESSABLE, 2, KeyAccess.PRESSABLE));

        assertTrue(fireGroupBox(row).isEnabled());
        assertTrue(triggerBox(row).isEnabled());

        fireGroupBox(row).setSelectedItem("B");
        triggerBox(row).setSelectedItem(2);

        assertEquals("B", fireGroup.get());
        assertEquals(2, trigger.get());
        assertFalse(honkOnJump.get());
    }

    @Test
    void aTriggerVegaCanPressLeavesTheHonkAsStored() {
        JPanel row = build(Map.of(1, KeyAccess.PRESSABLE, 2, KeyAccess.NO_KEY));

        assertTrue(checkBox(row).isEnabled());
        assertTrue(checkBox(row).isSelected());
        assertFalse(reason(row).isVisible());
    }

    @Test
    void pickingATriggerVegaCanPressBringsTheHonkBack() {
        JPanel row = build(Map.of(1, KeyAccess.CLASHES, 2, KeyAccess.PRESSABLE));

        triggerBox(row).setSelectedItem(2);

        assertEquals(2, trigger.get());
        assertTrue(checkBox(row).isEnabled());
        assertTrue(checkBox(row).isSelected(), "the stored setting comes back by itself");
        assertFalse(reason(row).isVisible());
    }

    /**
     * Moving to a trigger VEGA cannot press shows the honk off without storing it off - the guard on the check box's
     * listener: one that heard the row's own setSelected would write false here.
     */
    @Test
    void pickingATriggerVegaCannotPressLeavesTheStoredSettingAlone() {
        JPanel row = build(Map.of(1, KeyAccess.PRESSABLE, 2, KeyAccess.CLASHES));

        triggerBox(row).setSelectedItem(2);

        assertFalse(checkBox(row).isSelected());
        assertTrue(honkOnJump.get(), "shown off, not stored off");
    }

    private JPanel build(Map<Integer, KeyAccess> access) {
        return new HonkSystemSettingsPanel("Honk", honkOnJump::get, honkOnJump::set,
                List.of("A", "B"), fireGroup::get, fireGroup::set,
                List.of(1, 2), trigger::get, trigger::set,
                access::get).build();
    }

    private static JCheckBox checkBox(JPanel row) {
        return descendants(row, JCheckBox.class).getFirst();
    }

    /** The fire group box: the one listing the group letters. */
    private static JComboBox<?> fireGroupBox(JPanel row) {
        return descendants(row, JComboBox.class).stream()
                .filter(box -> box.getItemAt(0) instanceof String)
                .findFirst().orElseThrow();
    }

    /** The trigger box: the one listing 1 and 2, not the fire groups. */
    private static JComboBox<?> triggerBox(JPanel row) {
        return descendants(row, JComboBox.class).stream()
                .filter(box -> box.getItemAt(0) instanceof Integer)
                .findFirst().orElseThrow();
    }

    /** The line under the row, the only label that is not the fire group's or the trigger's. */
    private static JLabel reason(JPanel row) {
        List<String> captions = List.of(getText("automation.fireGroup"), getText("automation.trigger"));
        return descendants(row, JLabel.class).stream()
                .filter(label -> !captions.contains(label.getText()))
                .filter(label -> label.getParent() == row)
                .findFirst().orElseThrow();
    }

    private static <T> List<T> descendants(Container parent, Class<T> type) {
        List<T> found = new ArrayList<>();
        for (Component child : parent.getComponents()) {
            if (type.isInstance(child)) found.add(type.cast(child));
            if (child instanceof Container container) found.addAll(descendants(container, type));
        }
        return found;
    }
}
