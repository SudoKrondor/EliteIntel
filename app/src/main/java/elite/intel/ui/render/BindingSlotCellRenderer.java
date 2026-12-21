package elite.intel.ui.render;

import elite.intel.bindforge.model.BindingDisplayNames;
import elite.intel.ui.support.AiAccessCell;
import elite.intel.ui.support.BindingsGroupTableFactory;
import elite.intel.ui.support.OffCell;
import elite.intel.ui.support.TooltipCell;
import elite.intel.ui.widget.HudTable;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.function.Predicate;

import static elite.intel.ui.theme.HudPalette.*;

/**
 * Table renderer for binding rows.
 * <p>
 * The comparison uses the localized "Not defined" text because the table model
 * stores already formatted display values, not raw slot objects.
 * <p>
 * Column 0 holds the raw .binds XML tag - every click, selection and conflict lookup reads the
 * binding id straight out of the model - but it is <em>drawn</em> as the control's in-game name
 * ({@link BindingDisplayNames}), so the table can be read against the game's own control screen
 * without the model ever carrying a display string. Only the name is drawn: the group is the
 * sub-heading above the table, and the tooltip carries the full "group / name" and the id. The name is
 * indented about ten characters, so it reads as an item under that sub-heading.
 * <p>
 * Column 0 is also tinted by the binding's status: red when the binding is in a
 * conflict ({@code hasConflict}), cyan when it carries a soft ship/SRV-twin recommendation
 * ({@code hasRecommendation}), green otherwise. A real conflict outranks a recommendation.
 * <p>
 * An {@link AiAccessCell} is drawn in the warning colour when VEGA cannot operate the control, so the rows
 * that take a control away from VEGA stand out in a grid that otherwise looks healthy.
 */
public class BindingSlotCellRenderer extends HudTable.CellRenderer {
    private final Predicate<String> hasConflict;
    private final Predicate<String> hasRecommendation;

    private static final int VERTICAL_PADDING = 2;
    /**
     * How far a control's name sits in from its group's sub-heading, in characters of the row's font (Alan, 2026-11-21).
     */
    private static final int NAME_INDENT_CHARACTERS = 10;

    public BindingSlotCellRenderer(Predicate<String> hasConflict, Predicate<String> hasRecommendation) {
        super(VERTICAL_PADDING);
        this.hasConflict = hasConflict;
        this.hasRecommendation = hasRecommendation;
        setOpaque(true);
    }

    @Override
    public Component getTableCellRendererComponent(
            JTable table,
            Object value,
            boolean isSelected,
            boolean hasFocus,
            int row,
            int column
    ) {
        JLabel label = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
        // The name and each slot's Device and Input read from the left; AI access and the action sit at the right.
        label.setHorizontalAlignment(column == 0 || BindingsGroupTableFactory.isSlotColumn(column)
                ? SwingConstants.LEFT : SwingConstants.RIGHT);
        if (column == 0) {
            String bindingId = String.valueOf(value);
            // The name alone: the grid shows the group as a sub-heading above the row (Alan, 2026-11-21).
            label.setText(BindingDisplayNames.lookup(bindingId).name());
            label.setToolTipText(BindingDisplayNames.label(bindingId) + " (" + bindingId + ")");
            int indent = label.getFontMetrics(label.getFont()).charWidth('n') * NAME_INDENT_CHARACTERS;
            label.setBorder(new EmptyBorder(VERTICAL_PADDING, HudTable.CELL_SIDE_PADDING + indent, VERTICAL_PADDING,
                    HudTable.CELL_SIDE_PADDING));
        } else if (value instanceof TooltipCell cell) {
            label.setToolTipText(cell.tooltip());
        } else {
            label.setToolTipText(null);
        }
        boolean notDefined = elite.intel.ui.i18n.MultiLingualTextProvider
                .getText("bindings.status.notDefined")
                .equals(String.valueOf(value));
        if (!isSelected) {
            Object hoveredObj = table.getClientProperty(BindingsGroupTableFactory.HOVER_ROW_PROPERTY);
            boolean hovered = hoveredObj instanceof Integer h && h == row;
            label.setBackground(hovered ? HUD_COLOR_ROLE_TABLE_CELL_HOVER_BACKGROUND : HUD_COLOR_ROLE_TABLE_CELL_BACKGROUND);
            if (column == 0) {
                // Action name carries the conflict status for the whole row.
                label.setForeground(statusColor(String.valueOf(value)));
            } else if (value instanceof AiAccessCell cell) {
                label.setForeground(aiAccessColor(cell));
            } else if (value instanceof OffCell) {
                label.setForeground(HUD_COLOR_ROLE_DISABLED);
            } else {
                label.setForeground(notDefined ? HUD_COLOR_ROLE_DISABLED : HUD_COLOR_ROLE_VALUE_TEXT);
            }
        }
        return label;
    }

    private static Color aiAccessColor(AiAccessCell cell) {
        return switch (cell.state()) {
            case CANT_PRESS, NOT_BOUND -> HUD_COLOR_ROLE_WARNING;
            // WHY not a warning: VEGA runs without it, and only the honk is off - a choice many commanders make.
            case OPTIONAL_NO_KEY -> HUD_COLOR_ROLE_INFORMATION;
            case READY, NOT_USED -> HUD_COLOR_ROLE_SECONDARY_TEXT;
        };
    }

    private Color statusColor(String bindingId) {
        if (hasConflict != null && hasConflict.test(bindingId)) {
            return HUD_COLOR_ROLE_DANGER;
        }
        if (hasRecommendation != null && hasRecommendation.test(bindingId)) {
            return HUD_COLOR_ROLE_INFORMATION;
        }
        return HUD_COLOR_ROLE_SUCCESS;
    }
}
