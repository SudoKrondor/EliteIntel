package elite.intel.ui.screen.settings;

import elite.intel.bindforge.rules.KeyAccess;
import elite.intel.ui.widget.HudCheckBox;
import elite.intel.ui.widget.HudComboBox;


import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.IntFunction;
import java.util.function.Supplier;

import static elite.intel.ui.theme.AppTheme.*;
import static elite.intel.ui.i18n.MultiLingualTextProvider.getText;
import static elite.intel.ui.theme.HudPalette.*;

/**
 * The honk row of the ship settings: honk on arriving in a system, with the fire group and trigger the honk uses - the
 * voice command's too, so both stay open whether the box is ticked or not. A trigger VEGA cannot press - no keyboard
 * key, or a key that clashes with another control - turns the honk off: the box cannot be ticked and a line says why,
 * and picking a trigger VEGA can press brings it back (Krondor, 2026-12-19).
 */
public class HonkSystemSettingsPanel implements SettingRow {

    private final String checkLabel;
    private final BooleanSupplier checkGetter;
    private final Consumer<Boolean> checkSetter;

    private final List<String> fireGroupOptions;
    private final Supplier<String> fireGroupGetter;
    private final Consumer<String> fireGroupSetter;

    private final List<Integer> triggerOptions;
    private final Supplier<Integer> triggerGetter;
    private final Consumer<Integer> triggerSetter;
    private final IntFunction<KeyAccess> triggerAccess;

    /**
     * @param triggerAccess whether VEGA can press a trigger option's fire control - {@link KeyAccess}
     */
    public HonkSystemSettingsPanel(String checkLabel,
                                   BooleanSupplier checkGetter,
                                   Consumer<Boolean> checkSetter,

                                   List<String> fireGroupOptions,
                                   Supplier<String> fireGroupGetter,
                                   Consumer<String> fireGroupSetter,

                                   List<Integer> triggerOptions,
                                   Supplier<Integer> triggerGetter,
                                   Consumer<Integer> triggerSetter,
                                   IntFunction<KeyAccess> triggerAccess
    ) {
        this.checkLabel = checkLabel;
        this.checkGetter = checkGetter;
        this.checkSetter = checkSetter;

        this.fireGroupOptions = fireGroupOptions;
        this.fireGroupGetter = fireGroupGetter;
        this.fireGroupSetter = fireGroupSetter;

        this.triggerOptions = triggerOptions;
        this.triggerGetter = triggerGetter;
        this.triggerSetter = triggerSetter;
        this.triggerAccess = triggerAccess;
    }

    @Override
    public JPanel build() {
        JPanel row = transparentPanel(new FlowLayout(FlowLayout.LEFT, HUD_GAP, 4));

        HudCheckBox cb = new HudCheckBox(checkLabel, checkGetter.getAsBoolean());

        HudComboBox<String> fireGroupComboBox = new HudComboBox<>(fireGroupOptions.toArray(new String[0]));
        HudComboBox<Integer> triggerGroupComboBox = new HudComboBox<>(triggerOptions.toArray(new Integer[0]));

        String currentFireGroup = fireGroupGetter.get();
        if (currentFireGroup != null) fireGroupComboBox.setSelectedItem(currentFireGroup);

        Integer currentTrigger = triggerGetter.get();
        if (currentTrigger != null) triggerGroupComboBox.setSelectedItem(currentTrigger);

        JLabel fgLabel  = hudReadoutLabel(getText("automation.fireGroup"));
        JLabel trgLabel = hudReadoutLabel(getText("automation.trigger"));
        JLabel noKey = hudReadoutLabel("");
        noKey.setBorder(BorderFactory.createEmptyBorder(0, HUD_GAP, 4, 0));
        noKey.setAlignmentX(Component.LEFT_ALIGNMENT);

        Runnable applyEnabled = () -> {
            Integer trigger = (Integer) triggerGroupComboBox.getSelectedItem();
            KeyAccess access = trigger == null ? KeyAccess.NO_KEY : triggerAccess.apply(trigger);
            boolean hasKey = access == KeyAccess.PRESSABLE;
            // WHY shown off rather than stored off: the setting comes back by itself once the trigger has a key.
            cb.setEnabled(hasKey);
            cb.setSelected(hasKey && checkGetter.getAsBoolean());
            noKey.setText(switch (access) {
                case PRESSABLE -> "";
                case NO_KEY -> getText("automation.honk.noTriggerKey");
                case CLASHES -> getText("automation.honk.triggerClashes");
            });
            // WHY two colours: no key is a choice many commanders make, shown in the information colour as in BindForge's
            // AI ACCESS column; a clash is a fault, red there in Anomalies too.
            noKey.setForeground(access == KeyAccess.CLASHES ? HUD_COLOR_ROLE_WARNING : HUD_COLOR_ROLE_INFORMATION);
            noKey.setVisible(!hasKey);
        };
        applyEnabled.run();

        // WHY an ActionListener, never an ItemListener: applyEnabled shows the honk off with setSelected, which fires item
        // events but no action event - an ItemListener would store the shown-off state, and the setting would not come
        // back once the trigger can be pressed. Only the commander's own click stores it.
        cb.addActionListener(e -> { checkSetter.accept(cb.isSelected()); applyEnabled.run(); });

        fireGroupComboBox.addActionListener(e -> {
            String val = (String) fireGroupComboBox.getSelectedItem();
            if (val != null) fireGroupSetter.accept(val);
        });

        triggerGroupComboBox.addActionListener(e -> {
            Integer val = (Integer) triggerGroupComboBox.getSelectedItem();
            if (val != null) triggerSetter.accept(val);
            applyEnabled.run();
        });

        row.add(cb);
        row.add(fgLabel);
        row.add(fireGroupComboBox);
        row.add(trgLabel);
        row.add(triggerGroupComboBox);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel panel = transparentPanel(null);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.add(row);
        panel.add(noKey);
        return panel;
    }
}
