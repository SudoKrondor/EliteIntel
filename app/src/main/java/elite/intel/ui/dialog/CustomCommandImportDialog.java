package elite.intel.ui.dialog;

import elite.intel.ai.brain.actions.handlers.commands.custom.CustomCommandDefinition;
import elite.intel.ai.brain.actions.handlers.commands.custom.CustomCommandExportImportService;
import elite.intel.ai.brain.actions.handlers.commands.custom.CustomCommandExportImportService.AlreadyExists;
import elite.intel.ai.brain.actions.handlers.commands.custom.CustomCommandExportImportService.DuplicateInFile;
import elite.intel.ai.brain.actions.handlers.commands.custom.CustomCommandExportImportService.ImportCandidate;
import elite.intel.ai.brain.actions.handlers.commands.custom.CustomCommandExportImportService.Invalid;
import elite.intel.ai.brain.actions.handlers.commands.custom.CustomCommandExportImportService.PhraseInFile;
import elite.intel.ai.brain.actions.handlers.commands.custom.CustomCommandExportImportService.PhraseInUse;
import elite.intel.ai.brain.actions.handlers.commands.custom.CustomCommandExportImportService.Rejection;
import elite.intel.ui.render.HudBooleanCellEditor;
import elite.intel.ui.render.HudBooleanCellRenderer;
import elite.intel.ui.render.HudCheckBoxHeaderRenderer;
import elite.intel.ui.theme.AppTheme;
import elite.intel.ui.theme.HudPalette;
import elite.intel.ui.widget.HudModalSpec;
import elite.intel.ui.widget.HudSection;
import elite.intel.ui.widget.HudTable;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.AbstractTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import static elite.intel.ui.i18n.MultiLingualTextProvider.getText;

/**
 * Modal dialog for reviewing custom commands from a JSON export file before they are added.
 * <p>
 * Importing only adds. Every entry is checked against all of the user's current commands and the entries
 * before it in the same file; an entry that already exists, reuses a phrase, is invalid or clashes within the
 * file is shown greyed out with its reason and cannot be ticked. Only conflict-free entries are selectable,
 * start ticked, and are what the checkbox header toggles. Use {@link #showImportFlow} as the entry point.
 */
public final class CustomCommandImportDialog extends JDialog {

    private final ImportTableModel tableModel;
    private List<CustomCommandDefinition> result;  // null = cancelled

    private CustomCommandImportDialog(Component parent, List<ImportCandidate> candidates) {
        super(
            SwingUtilities.getWindowAncestor(parent),
            getText("actions.customCommands.import.title"),
            ModalityType.APPLICATION_MODAL
        );
        setUndecorated(true);
        this.tableModel = new ImportTableModel(candidates);
        buildUi();
        pack();
        setMinimumSize(new Dimension(980, 420));
        setLocationRelativeTo(parent);
    }

    /**
     * Opens a file picker, classifies the chosen file against {@code existing}, then shows the review dialog.
     *
     * @param existing the user's current commands; entries conflicting with any of them are rejected
     * @return the ticked definitions and every entry the file had that could not be imported, or {@code null}
     *         if the user cancelled or the file could not be read
     */
    public static ImportSelection showImportFlow(Component parent, List<CustomCommandDefinition> existing) {
        String title = getText("actions.customCommands.import.title");
        List<CustomCommandDefinition> fromFile = chooseCommandsFile(parent, title, null);
        if (fromFile == null) {
            return null;
        }
        List<ImportCandidate> candidates = CustomCommandExportImportService.classify(fromFile, existing);
        CustomCommandImportDialog dialog = new CustomCommandImportDialog(parent, candidates);
        dialog.setVisible(true);
        if (dialog.result == null) {
            return null;
        }
        List<ImportCandidate> rejected = candidates.stream().filter(c -> !c.isAccepted()).toList();
        return new ImportSelection(dialog.result, rejected);
    }

    /**
     * Opens a file picker in {@code startDir} (when non-null) and parses the chosen custom commands file.
     * Tells the user and returns {@code null} when they cancel, the file cannot be read, or it holds no commands.
     * Shared by import and "Restore from backup", which read the same file format.
     */
    public static List<CustomCommandDefinition> chooseCommandsFile(Component parent, String title, Path startDir) {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle(title);
        chooser.setFileFilter(new FileNameExtensionFilter("JSON (*.json)", "json"));
        if (startDir != null && Files.isDirectory(startDir)) {
            chooser.setCurrentDirectory(startDir.toFile());
        }
        if (chooser.showOpenDialog(SwingUtilities.getWindowAncestor(parent)) != JFileChooser.APPROVE_OPTION) {
            return null;
        }

        List<CustomCommandDefinition> fromFile;
        try {
            String json = Files.readString(chooser.getSelectedFile().toPath(), StandardCharsets.UTF_8);
            fromFile = CustomCommandExportImportService.parse(json);
        } catch (IOException | IllegalArgumentException e) {
            HudConfirmDialog.info(parent, title, getText("actions.customCommands.import.error"), getText("button.close"));
            return null;
        }
        if (fromFile.isEmpty()) {
            HudConfirmDialog.info(parent, title, getText("actions.customCommands.import.empty"), getText("button.close"));
            return null;
        }
        return fromFile;
    }

    /** The entry's command name for messages, or a placeholder when the entry has none. */
    public static String displayName(ImportCandidate candidate) {
        CustomCommandDefinition definition = candidate.definition();
        if (definition == null || definition.getName() == null || definition.getName().isBlank()) {
            return getText("actions.customCommands.import.unnamedEntry");
        }
        return definition.getName();
    }

    /** A human-readable sentence saying why {@code rejection} keeps an entry out, naming what it conflicts with. */
    public static String describe(Rejection rejection) {
        return switch (rejection) {
            case AlreadyExists r -> getText("actions.customCommands.import.reason.exists",
                    r.existing().getName(), r.existing().getActionKey());
            case PhraseInUse r -> getText("actions.customCommands.import.reason.phraseInUse",
                    r.phrase(), r.owner().getName(), r.owner().getActionKey());
            case Invalid r -> getText("actions.customCommands.import.invalid.description",
                    String.join("; ", r.errors()));
            case DuplicateInFile r -> getText("actions.customCommands.import.reason.fileDuplicate",
                    r.entryNumber(), r.other().getName());
            case PhraseInFile r -> getText("actions.customCommands.import.reason.filePhrase",
                    r.phrase(), r.entryNumber(), r.other().getName());
        };
    }

    private static String statusText(ImportCandidate candidate) {
        if (candidate.isAccepted()) {
            return getText("actions.customCommands.import.status.ok");
        }
        Rejection rejection = candidate.rejection();
        if (rejection instanceof AlreadyExists) {
            return getText("actions.customCommands.import.status.exists");
        }
        if (rejection instanceof PhraseInUse) {
            return getText("actions.customCommands.import.status.phraseInUse");
        }
        if (rejection instanceof Invalid) {
            return getText("actions.customCommands.import.status.invalid");
        }
        return getText("actions.customCommands.import.status.fileClash");
    }

    private void buildUi() {
        HudSection importSection = HudSection.flat(
                getText("actions.customCommands.import.section.review"), new BorderLayout());
        importSection.body().add(buildScrollPane(), BorderLayout.CENTER);

        JButton importBtn = AppTheme.makeButton(getText("actions.customCommands.import.button"));
        importBtn.addActionListener(e -> doImport());
        JButton back = AppTheme.makeButtonSubtle(getText("button.back"));
        back.addActionListener(e -> dispose());

        if (!tableModel.hasAcceptedEntry()) {
            importBtn.setEnabled(false);
            JLabel nothing = AppTheme.hudReadoutValue(
                    getText("actions.customCommands.import.nothingImportable"), HudPalette.HUD_COLOR_ROLE_WARNING);
            nothing.setBorder(new EmptyBorder(0, 0, HudPalette.HUD_GAP, 0));
            importSection.body().add(nothing, BorderLayout.NORTH);
        }

        HudModalSpec spec = HudModalSpec.builder()
                .title(getText("actions.customCommands.import.title"))
                .onClose(this::dispose)
                .body(importSection)
                .scrollBody(false)            // scroll already inside the table, body is not scrolled
                .primary(importBtn)           // right side
                .dismiss(back)                // left side
                .build();

        setContentPane(AppTheme.hudModalScaffold(spec));
        setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        getRootPane().setDefaultButton(importBtn);
    }

    private JScrollPane buildScrollPane() {
        JTable table = new JTable(tableModel);
        HudTable.style(table);
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.getTableHeader().setReorderingAllowed(false);
        table.setFillsViewportHeight(true);
        table.setRowHeight(28);

        table.getColumnModel().getColumn(ImportTableModel.COL_SELECTED).setMaxWidth(40);
        table.getColumnModel().getColumn(ImportTableModel.COL_SELECTED).setPreferredWidth(40);
        table.getColumnModel().getColumn(ImportTableModel.COL_NAME).setPreferredWidth(200);
        table.getColumnModel().getColumn(ImportTableModel.COL_ACTION_KEY).setPreferredWidth(220);
        table.getColumnModel().getColumn(ImportTableModel.COL_STATUS).setPreferredWidth(130);
        table.getColumnModel().getColumn(ImportTableModel.COL_REASON).setPreferredWidth(390);

        // Checkbox column: HUD renderer and single-click editor, no native LAF checkbox.
        // The renderer draws a rejected (non-editable) row's box in the disabled colour.
        table.getColumnModel().getColumn(ImportTableModel.COL_SELECTED)
                .setCellRenderer(new HudBooleanCellRenderer());
        table.getColumnModel().getColumn(ImportTableModel.COL_SELECTED)
                .setCellEditor(new HudBooleanCellEditor());
        table.getColumnModel().getColumn(ImportTableModel.COL_SELECTED)
                .setHeaderRenderer(new HudCheckBoxHeaderRenderer(tableModel::areAllAcceptedSelected));

        // Name and action-key columns in caps; reason as written. Rejected rows are greyed out.
        table.getColumnModel().getColumn(ImportTableModel.COL_NAME).setCellRenderer(new RowCellRenderer(true));
        table.getColumnModel().getColumn(ImportTableModel.COL_ACTION_KEY).setCellRenderer(new RowCellRenderer(true));
        table.getColumnModel().getColumn(ImportTableModel.COL_REASON).setCellRenderer(new RowCellRenderer(false));
        table.getColumnModel().getColumn(ImportTableModel.COL_STATUS).setCellRenderer(new StatusCellRenderer());

        // Header checkbox click toggles all accepted rows
        table.getTableHeader().addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (table.columnAtPoint(e.getPoint()) == ImportTableModel.COL_SELECTED) {
                    tableModel.setAllSelected(!tableModel.areAllAcceptedSelected());
                    table.getTableHeader().repaint();
                }
            }
        });

        return HudTable.scrollPane(table);
    }

    private void doImport() {
        List<CustomCommandDefinition> selected = tableModel.selectedDefinitions();
        if (selected.isEmpty()) {
            HudConfirmDialog.info(this, getText("actions.customCommands.import.title"),
                    getText("actions.customCommands.import.noSelection"), getText("button.close"));
            return;
        }
        result = selected;
        dispose();
    }

    /**
     * What the user chose to import, and the entries of the file that could not be imported.
     *
     * @param selected the ticked, conflict-free definitions, in file order
     * @param rejected every entry of the file that was rejected, for the result message
     */
    public record ImportSelection(List<CustomCommandDefinition> selected, List<ImportCandidate> rejected) {
        public ImportSelection {
            selected = List.copyOf(selected);
            rejected = List.copyOf(rejected);
        }
    }

    // -------------------------------------------------------------------------

    /** Name, action key and reason cells: rejected rows in the disabled colour, the reason also as tooltip. */
    private final class RowCellRenderer extends HudTable.CellRenderer {

        private final boolean caps;

        RowCellRenderer(boolean caps) {
            this.caps = caps;
        }

        @Override
        public Component getTableCellRendererComponent(
                JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column
        ) {
            String text = value == null ? "" : value.toString();
            JLabel label = (JLabel) super.getTableCellRendererComponent(
                    table, caps ? text.toUpperCase(Locale.ROOT) : text, isSelected, hasFocus, row, column);
            ImportCandidate candidate = tableModel.candidate(row);
            label.setToolTipText(candidate.isAccepted() ? null : describe(candidate.rejection()));
            if (!isSelected && !candidate.isAccepted()) {
                label.setForeground(HudPalette.HUD_COLOR_ROLE_DISABLED);
            }
            return label;
        }
    }

    /** Status in caps: green when the entry can be imported, red when it is rejected. */
    private final class StatusCellRenderer extends HudTable.CellRenderer {

        @Override
        public Component getTableCellRendererComponent(
                JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column
        ) {
            Object display = value == null ? "" : value.toString().toUpperCase(Locale.ROOT);
            JLabel label = (JLabel) super.getTableCellRendererComponent(
                    table, display, isSelected, hasFocus, row, column);
            label.setIcon(null);
            ImportCandidate candidate = tableModel.candidate(row);
            label.setToolTipText(candidate.isAccepted() ? null : describe(candidate.rejection()));
            if (isSelected) {
                label.setForeground(HudPalette.HUD_COLOR_ROLE_SELECTED_TEXT);
            } else {
                label.setForeground(candidate.isAccepted()
                        ? HudPalette.HUD_COLOR_ROLE_SUCCESS
                        : HudPalette.HUD_COLOR_ROLE_DANGER);
            }
            return label;
        }
    }

    // -------------------------------------------------------------------------

    static final class ImportTableModel extends AbstractTableModel {
        static final int COL_SELECTED = 0;
        static final int COL_NAME = 1;
        static final int COL_ACTION_KEY = 2;
        static final int COL_STATUS = 3;
        static final int COL_REASON = 4;

        private final List<ImportCandidate> candidates;
        private final boolean[] selected;

        ImportTableModel(List<ImportCandidate> candidates) {
            this.candidates = List.copyOf(candidates);
            this.selected = new boolean[candidates.size()];
            for (int i = 0; i < selected.length; i++) {
                selected[i] = this.candidates.get(i).isAccepted();
            }
        }

        ImportCandidate candidate(int row) {
            return candidates.get(row);
        }

        boolean hasAcceptedEntry() {
            return candidates.stream().anyMatch(ImportCandidate::isAccepted);
        }

        /** True when every accepted entry is ticked and there is at least one. */
        boolean areAllAcceptedSelected() {
            boolean any = false;
            for (int i = 0; i < selected.length; i++) {
                if (!candidates.get(i).isAccepted()) continue;
                if (!selected[i]) return false;
                any = true;
            }
            return any;
        }

        /** Ticks or unticks every accepted entry; rejected entries are never ticked. */
        void setAllSelected(boolean value) {
            for (int i = 0; i < selected.length; i++) {
                if (candidates.get(i).isAccepted()) selected[i] = value;
            }
            fireTableDataChanged();
        }

        List<CustomCommandDefinition> selectedDefinitions() {
            List<CustomCommandDefinition> chosen = new ArrayList<>();
            for (int i = 0; i < selected.length; i++) {
                if (selected[i] && candidates.get(i).isAccepted()) {
                    chosen.add(candidates.get(i).definition());
                }
            }
            return chosen;
        }

        @Override public int getRowCount() { return candidates.size(); }
        @Override public int getColumnCount() { return 5; }

        @Override
        public Class<?> getColumnClass(int col) {
            return col == COL_SELECTED ? Boolean.class : String.class;
        }

        @Override
        public boolean isCellEditable(int row, int col) {
            return col == COL_SELECTED && candidates.get(row).isAccepted();
        }

        @Override
        public String getColumnName(int col) {
            return switch (col) {
                case COL_NAME       -> getText("actions.customCommands.column.name");
                case COL_ACTION_KEY -> getText("actions.customCommands.editor.actionKey");
                case COL_STATUS     -> getText("actions.customCommands.import.column.status");
                case COL_REASON     -> getText("actions.customCommands.import.column.reason");
                default -> "";
            };
        }

        @Override
        public Object getValueAt(int row, int col) {
            ImportCandidate c = candidates.get(row);
            return switch (col) {
                case COL_SELECTED   -> selected[row];
                case COL_NAME       -> displayName(c);
                case COL_ACTION_KEY -> c.definition() != null ? c.definition().getActionKey() : "";
                case COL_STATUS     -> statusText(c);
                case COL_REASON     -> c.isAccepted() ? "" : describe(c.rejection());
                default -> null;
            };
        }

        @Override
        public void setValueAt(Object value, int row, int col) {
            if (isCellEditable(row, col)) {
                selected[row] = Boolean.TRUE.equals(value);
                fireTableCellUpdated(row, col);
            }
        }
    }
}
