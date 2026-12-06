package elite.intel.ui.screen;

import elite.intel.ai.brain.actions.catalog.CommandCatalog;
import elite.intel.ai.brain.actions.catalog.CommandCatalogEntry;
import elite.intel.ai.brain.actions.handlers.CommandHandlerFactory;
import elite.intel.ai.brain.actions.handlers.commands.custom.*;
import elite.intel.ai.brain.i18n.AiActionLocalizations;
import elite.intel.bindforge.io.BindingsMonitor;
import elite.intel.ui.dialog.*;
import elite.intel.ui.dialog.HudConfirmDialog;
import elite.intel.ui.render.HudCommandNameCellRenderer;
import elite.intel.ui.support.BindingSlotDisplayFormatter;
import elite.intel.ui.support.CustomCommandImportText;
import elite.intel.ui.support.CustomCommandStepPickerItem;
import elite.intel.ui.theme.AppTheme;
import elite.intel.ui.theme.HudPalette;
import elite.intel.ui.widget.HudSearchToolbar;
import elite.intel.ui.widget.HudTable;
import elite.intel.io.AtomicFiles;
import elite.intel.util.AppPaths;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

import static elite.intel.ui.i18n.MultiLingualTextProvider.getText;

/**
 * Read-only customCommand catalog view backed by the loaded customCommand
 * registry.
 */
public class CustomCommandsTabPanel extends JPanel {

    private static final Logger log = LogManager.getLogger(CustomCommandsTabPanel.class);
    /**
     * How many timestamped backups (taken before an import or a restore) to retain; older ones are pruned.
     */
    private static final int MAX_BACKUPS = 10;
    private static final DateTimeFormatter BACKUP_STAMP = DateTimeFormatter.ofPattern("yyyy-MM-dd_HHmmss");
    /**
     * How many rejected entries the import result names one by one before summarising the rest.
     */
    private static final int MAX_REJECTED_LISTED = 10;

    private final CommandCatalog commandCatalog = new CommandCatalog();
    private final CustomCommandRepository customCommandRepository = new CustomCommandRepository();
    private List<CustomCommandRow> visibleRows = List.of();
    private JTextField searchField;
    private JTable table;
    private DefaultTableModel tableModel;

    public CustomCommandsTabPanel() {
        buildUi();
        initData();
    }

    @Override
    public void addNotify() {
        super.addNotify();
        SwingUtilities.invokeLater(() -> styleTable(table));
    }

    private void buildUi() {
        setLayout(new BorderLayout(0, 0));
        setBorder(AppTheme.hudSubtabContentBorder());
        setBackground(HudPalette.HUD_COLOR_ROLE_APPLICATION_BACKGROUND);

        tableModel = new ReadOnlyTableModel(columnNames(), 0);
        table = new JTable(tableModel);
        styleTable(table);
        installRowHover(table);
        table.addMouseListener(new CustomCommandTableMouseListener());
        table.getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT)
                .put(KeyStroke.getKeyStroke("ENTER"), "openCustomCommandDetails");
        table.getActionMap().put("openCustomCommandDetails", new AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent event) {
                openCustomCommandDetailsAtViewRow(table.getSelectedRow());
            }
        });

        JScrollPane scrollPane = HudTable.dataPlaneScrollPane(table);

        add(controlsToolbar(), BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
    }

    /**
     * Builds the connected toolbar row: search field on the left, action buttons on
     * the right.
     */
    private JPanel controlsToolbar() {
        // Shared full-width filter bar (search box owns its TABLE_FILTER frame) with the
        // import/export/new buttons as trailing actions beside it, outside the frame. The shared
        // bar owns the field height so it matches the buttons and the other command tab.
        HudSearchToolbar toolbar = HudSearchToolbar.tableFilter(
                getText("actions.customCommands.search.placeholder"),
                getText("actions.commands.search.clearTooltip"),
                actionPanel());
        searchField = toolbar.textField();
        searchField.getDocument().addDocumentListener(new SearchDocumentListener());
        return toolbar;
    }

    public void initData() {
        tableModel.setRowCount(0);
        visibleRows = filteredRows();
        for (CustomCommandRow row : visibleRows) {
            tableModel.addRow(new Object[] {
                    new CustomCommandNameCell(row.entry().name(), row.entry().id()),
                    row.phrasesText()
            });
        }
    }

    private JPanel actionPanel() {
        JPanel panel = AppTheme.transparentPanel(new FlowLayout(FlowLayout.RIGHT, HudPalette.HUD_GAP, 0));
        panel.add(secondaryButton("actions.customCommands.action.restore", this::restoreFromBackup));
        panel.add(secondaryButton("actions.customCommands.action.import", this::importCustomCommands));
        panel.add(secondaryButton("actions.customCommands.action.export", this::exportCustomCommands));
        panel.add(primaryButton("actions.customCommands.action.new", this::newCustomCommand));
        return panel;
    }

    private JButton primaryButton(String key, Runnable action) {
        JButton btn = AppTheme.makeButton(getText(key));
        btn.addActionListener(e -> action.run());
        return btn;
    }

    private JButton secondaryButton(String key, Runnable action) {
        JButton btn = AppTheme.makeButtonSubtle(getText(key));
        btn.addActionListener(e -> action.run());
        return btn;
    }

    private String[] columnNames() {
        return new String[] {
                getText("actions.customCommands.column.name"),
                getText("actions.customCommands.column.phrases")
        };
    }

    private List<CustomCommandRow> sortedRows() {
        List<CustomCommandDefinition> customCommands = CustomCommandRegistry.getInstance().getCustomCommands();
        Map<String, CustomCommandDefinition> customCommandsById = customCommands.stream()
                .collect(Collectors.toMap(
                        CustomCommandDefinition::getActionKey,
                        Function.identity(),
                        (first, second) -> second,
                        LinkedHashMap::new));

        return commandCatalog.entries(customCommands).stream()
                .filter(CommandCatalogEntry::isCustomCommand)
                .map(entry -> new CustomCommandRow(entry, customCommandsById.get(entry.id())))
                .filter(row -> row.customCommand() != null)
                .sorted(Comparator
                        .comparing((CustomCommandRow row) -> row.entry().name(), String.CASE_INSENSITIVE_ORDER)
                        .thenComparing(row -> row.entry().id()))
                .toList();
    }

    private List<CustomCommandRow> filteredRows() {
        String query = normalizedSearchText();
        return sortedRows().stream()
                .filter(row -> query.isBlank() || matchesSearch(row, query))
                .toList();
    }

    private boolean matchesSearch(CustomCommandRow row, String query) {
        return row.entry().name().toLowerCase(Locale.ROOT).contains(query)
                || row.entry().id().toLowerCase(Locale.ROOT).contains(query)
                || row.entry().description().toLowerCase(Locale.ROOT).contains(query)
                || row.phrasesText().toLowerCase(Locale.ROOT).contains(query);
    }

    private String normalizedSearchText() {
        if (searchField == null) {
            return "";
        }
        return searchField.getText().trim().toLowerCase(Locale.ROOT);
    }

    private void resetSearch() {
        searchField.setText("");
        initData();
    }

    private void openCustomCommandDetailsAtViewRow(int viewRow) {
        if (viewRow < 0) {
            return;
        }
        int modelRow = table.convertRowIndexToModel(viewRow);
        if (modelRow < 0 || modelRow >= visibleRows.size()) {
            return;
        }

        CustomCommandRow row = visibleRows.get(modelRow);
        AppTheme.runWithModalScrim(
                SwingUtilities.getWindowAncestor(this),
                () -> new CommandDetailsDialog(
                        this,
                        row.entry(),
                        row.phrases(),
                        false,
                        row.sequenceText(),
                        new CommandDetailsDialog.CustomCommandActions(
                                () -> editCustomCommand(row),
                                () -> duplicateCustomCommand(row),
                                () -> deleteCustomCommand(row))).showDialog());
    }

    private void exportCustomCommands() {
        List<CustomCommandDefinition> commands = CustomCommandRegistry.getInstance().getCustomCommands();
        if (commands.isEmpty()) {
            HudConfirmDialog.info(this, getText("actions.customCommands.export.title"),
                    getText("actions.customCommands.export.noSelection"), getText("button.close"));
            return;
        }
        new CustomCommandExportDialog(this, commands).showDialog();
    }

    /**
     * Adds the commands of an export file to the current set. Never changes or removes an existing command:
     * an entry that already exists or conflicts with one is rejected and reported. The selection is checked
     * again against the live set just before saving, in case it changed while the review dialog was open.
     */
    private void importCustomCommands() {
        CustomCommandImportDialog.ImportSelection selection = CustomCommandImportDialog.showImportFlow(
                this, CustomCommandRegistry.getInstance().getCustomCommands());
        if (selection == null) {
            return;
        }
        List<CustomCommandDefinition> current = CustomCommandRegistry.getInstance().getCustomCommands();
        List<CustomCommandExportImportService.ImportCandidate> recheck =
                CustomCommandExportImportService.classify(selection.selected(), current);
        List<CustomCommandDefinition> accepted = acceptedDefinitions(recheck);
        List<CustomCommandExportImportService.ImportCandidate> rejected = new ArrayList<>(selection.rejected());
        recheck.stream().filter(candidate -> !candidate.isAccepted()).forEach(rejected::add);

        Path backup = null;
        if (!accepted.isEmpty()) {
            backup = backupCurrentSet(current);
            List<CustomCommandDefinition> merged = new ArrayList<>(current);
            merged.addAll(accepted);
            if (!persistAndRefresh(merged)) {
                return;
            }
        }
        showImportResult(accepted.size(), rejected, backup);
        warnAboutUnboundControls(accepted);
    }

    /**
     * Restores a backed-up set in full, <em>replacing</em> the current one after a confirmation. This is a
     * restore, not an import: the backup is taken as the whole set rather than merged. The current set is
     * itself backed up first, so a regretted restore can be undone the same way.
     */
    private void restoreFromBackup() {
        String title = getText("actions.customCommands.restore.title");
        List<CustomCommandDefinition> fromFile = CustomCommandImportDialog.chooseCommandsFile(
                this, title, backupsDirOrNull());
        if (fromFile == null) {
            return;
        }
        // WHY: classified against no existing commands - the backup replaces the set, so only its own
        // validity and internal clashes can keep an entry out.
        List<CustomCommandExportImportService.ImportCandidate> candidates =
                CustomCommandExportImportService.classify(fromFile, List.of());
        List<CustomCommandDefinition> restored = acceptedDefinitions(candidates);
        List<CustomCommandExportImportService.ImportCandidate> rejected =
                candidates.stream().filter(candidate -> !candidate.isAccepted()).toList();
        if (restored.isEmpty()) {
            HudConfirmDialog.info(this, title,
                    joinParagraphs(getText("actions.customCommands.restore.nothing"), rejectedSummary(rejected)),
                    getText("button.close"));
            return;
        }
        List<CustomCommandDefinition> current = CustomCommandRegistry.getInstance().getCustomCommands();
        if (!confirmRestore(title, current.size(), restored.size(), rejected)) {
            return;
        }
        Path backup = backupCurrentSet(current);
        if (persistAndRefresh(restored)) {
            showRestoreResult(title, restored.size(), rejected, backup);
            warnAboutUnboundControls(restored);
        }
    }

    private Path backupsDirOrNull() {
        try {
            return AppPaths.getCustomCommandsBackupDir();
        } catch (IOException e) {
            log.warn("Could not resolve custom command backups folder for restore", e);
            return null;
        }
    }

    private static List<CustomCommandDefinition> acceptedDefinitions(
            List<CustomCommandExportImportService.ImportCandidate> candidates) {
        return candidates.stream()
                .filter(CustomCommandExportImportService.ImportCandidate::isAccepted)
                .map(CustomCommandExportImportService.ImportCandidate::definition)
                .toList();
    }

    /**
     * Confirms replacing the current set with a backup, stating the counts and naming each backup entry that
     * will be left out, with its reason, so the commander knows before their set is replaced. Skips the prompt
     * when there is nothing to lose (no existing commands); the result message still names what was left out.
     */
    private boolean confirmRestore(String title, int currentCount, int restoreCount,
                                   List<CustomCommandExportImportService.ImportCandidate> rejected) {
        if (currentCount == 0) {
            return true;
        }
        String message = joinParagraphs(
                rejectedSummary(rejected),
                getText("actions.customCommands.restore.confirm", currentCount, restoreCount));
        return HudConfirmDialog.confirm(this, title, message,
                getText("button.continue"), getText("button.cancel"));
    }

    /**
     * Writes a durable, timestamped copy of {@code current} to the backups folder, then prunes old ones.
     * Returns the backup file, or {@code null} when there was nothing to back up or the write failed.
     * <p>
     * WHY the import or restore still proceeds without a backup: the backup is a safety net for undoing the
     * change, not part of it, and the result message only offers "Restore from backup" when one was written.
     */
    private Path backupCurrentSet(List<CustomCommandDefinition> current) {
        if (current == null || current.isEmpty()) {
            return null;
        }
        Path dir;
        Path file;
        try {
            dir = AppPaths.getCustomCommandsBackupDir();
            file = dir.resolve("custom_commands_" + LocalDateTime.now().format(BACKUP_STAMP) + ".json");
            // WHY atomic: a crash mid-write must not leave a truncated file that looks like a backup to restore.
            AtomicFiles.write(file, CustomCommandExportImportService.toJson(current).getBytes(StandardCharsets.UTF_8));
        } catch (IOException e) {
            log.error("Could not back up {} custom command(s); continuing without a backup", current.size(), e);
            return null;
        }
        try {
            pruneBackups(dir);
        } catch (IOException e) {
            // WHY not a failed backup: the new one is written; an old one left over only costs disk space.
            log.error("Backed up custom commands to {}, but could not prune old backups in {}", file, dir, e);
        }
        return file;
    }

    /**
     * Keeps only the newest {@link #MAX_BACKUPS} backups (timestamped names sort chronologically).
     */
    private void pruneBackups(Path dir) throws IOException {
        try (var stream = Files.list(dir)) {
            List<Path> backups = stream
                    .filter(p -> {
                        String name = p.getFileName().toString();
                        return name.startsWith("custom_commands_") && name.endsWith(".json");
                    })
                    .sorted(Comparator.comparing(p -> p.getFileName().toString()))
                    .collect(Collectors.toList());
            for (int i = 0; i < backups.size() - MAX_BACKUPS; i++) {
                Files.deleteIfExists(backups.get(i));
            }
        }
    }

    /**
     * Tells the user how many commands were added and how many were rejected, naming each rejected one with
     * its reason, plus the backup note when a backup was written.
     */
    private void showImportResult(int added, List<CustomCommandExportImportService.ImportCandidate> rejected,
                                  Path backup) {
        String message = joinParagraphs(
                getText("actions.customCommands.import.result", added, rejected.size()),
                rejectedSummary(rejected),
                backup == null ? "" : getText("actions.customCommands.import.result.backup"));
        showWithBackupFolderOption(getText("actions.customCommands.import.title"), message, backup);
    }

    private void showRestoreResult(String title, int restored,
                                   List<CustomCommandExportImportService.ImportCandidate> rejected, Path backup) {
        String message = joinParagraphs(
                getText(backup == null
                        ? "actions.customCommands.restore.success"
                        : "actions.customCommands.restore.successBackup", restored),
                rejectedSummary(rejected));
        showWithBackupFolderOption(title, message, backup);
    }

    /** Shows {@code message}, offering to open the backups folder when {@code backup} was written. */
    private void showWithBackupFolderOption(String title, String message, Path backup) {
        if (backup == null) {
            HudConfirmDialog.info(this, title, message, getText("button.close"));
            return;
        }
        HudConfirmDialog.Result choice = HudConfirmDialog.show(this, title, message, getText("button.close"),
                getText("actions.customCommands.backup.openFolder"), null);
        if (choice == HudConfirmDialog.Result.EXTRA) {
            openBackupsFolder();
        }
    }

    /**
     * One line per rejected entry, "name: reason", capped at {@link #MAX_REJECTED_LISTED} so a large file
     * cannot push the dialog off screen. Empty when nothing was rejected.
     */
    private static String rejectedSummary(List<CustomCommandExportImportService.ImportCandidate> rejected) {
        if (rejected.isEmpty()) {
            return "";
        }
        String lines = rejected.stream()
                .limit(MAX_REJECTED_LISTED)
                .map(candidate -> "- " + CustomCommandImportText.displayName(candidate) + ": "
                        + CustomCommandImportText.reason(candidate.rejection()))
                .collect(Collectors.joining("\n"));
        if (rejected.size() > MAX_REJECTED_LISTED) {
            lines += "\n" + getText("actions.customCommands.import.result.more", rejected.size() - MAX_REJECTED_LISTED);
        }
        return getText("actions.customCommands.import.result.rejected", lines);
    }

    private static String joinParagraphs(String... paragraphs) {
        return Arrays.stream(paragraphs).filter(p -> !p.isBlank()).collect(Collectors.joining("\n\n"));
    }

    private void openBackupsFolder() {
        try {
            Path dir = AppPaths.getCustomCommandsBackupDir();
            if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.OPEN)) {
                Desktop.getDesktop().open(dir.toFile());
            }
        } catch (Exception e) {
            log.warn("Could not open custom command backups folder", e);
        }
    }

    private void newCustomCommand() {
        addCustomCommand(new CustomCommandEditorDialog(this, null,
                CustomCommandRegistry.getInstance().getCustomCommands()).showDialog());
    }

    private void duplicateCustomCommand(CustomCommandRow row) {
        addCustomCommand(CustomCommandEditorDialog.duplicateOf(this, row.customCommand(),
                CustomCommandRegistry.getInstance().getCustomCommands()).showDialog());
    }

    /**
     * Appends a command the editor returned; {@code null} means the commander backed out of the editor.
     */
    private void addCustomCommand(CustomCommandDefinition saved) {
        if (saved == null) {
            return;
        }
        List<CustomCommandDefinition> customCommands = new java.util.ArrayList<>(
                CustomCommandRegistry.getInstance().getCustomCommands());
        customCommands.add(saved);
        if (persistAndRefresh(customCommands)) {
            warnAboutUnboundControls(List.of(saved));
        }
    }

    private void editCustomCommand(CustomCommandRow row) {
        CustomCommandDefinition saved = new CustomCommandEditorDialog(this, row.customCommand(),
                CustomCommandRegistry.getInstance().getCustomCommands()).showDialog();
        if (saved == null) {
            return;
        }
        List<CustomCommandDefinition> customCommands = CustomCommandRegistry.getInstance().getCustomCommands().stream()
                .map(customCommand -> customCommand.getId().equalsIgnoreCase(row.customCommand().getId()) ? saved
                        : customCommand)
                .toList();
        if (persistAndRefresh(customCommands)) {
            warnAboutUnboundControls(List.of(saved));
        }
    }

    private void deleteCustomCommand(CustomCommandRow row) {
        if (!HudConfirmDialog.confirm(this, getText("actions.customCommands.delete.title"),
                getText("actions.customCommands.delete.confirm", row.entry().name()),
                getText("actions.customCommands.delete.button"), getText("button.back"))) {
            return;
        }

        List<CustomCommandDefinition> customCommands = CustomCommandRegistry.getInstance().getCustomCommands().stream()
                .filter(customCommand -> !customCommand.getId().equalsIgnoreCase(row.customCommand().getId()))
                .toList();
        persistAndRefresh(customCommands);
    }

    /**
     * Saves the set and makes it live. Returns false (after telling the commander) when the file could not be written.
     */
    private boolean persistAndRefresh(List<CustomCommandDefinition> customCommands) {
        if (!customCommandRepository.trySave(customCommands)) {
            HudConfirmDialog.info(this, getText("actions.customCommands.title"),
                    getText("actions.customCommands.save.error", AppPaths.CUSTOM_COMMANDS_FILE_NAME), getText("button.close"));
            return false;
        }
        CustomCommandRegistry.getInstance().replaceCustomCommands(customCommands);
        CommandHandlerFactory.getInstance().refreshCustomCommandHandlers();
        initData();
        return true;
    }

    /**
     * Names every control the just-saved commands tap or hold that has no keyboard binding VEGA can press.
     * <p>
     * WHY at save time: until now the commander learned it only when the command ran and a step found nothing
     * to press. Saving made each of those controls required ({@link BindingsMonitor#requiredControls()}), so
     * "Auto-Assign VEGA Required Binds" fills them - the warning says so while the commander is still here.
     * Silent when the binds file has not been read yet: nothing can be judged then.
     */
    private void warnAboutUnboundControls(List<CustomCommandDefinition> saved) {
        List<String> controls = saved.stream()
                .flatMap(customCommand -> customCommand.distinctBindingIds().stream())
                .toList();
        List<String> unbound = BindingsMonitor.getInstance().unboundAmong(controls);
        if (unbound.isEmpty()) {
            return;
        }
        String names = unbound.stream()
                .map(id -> "- " + CustomCommandStepPickerItem.inGameLabel(id))
                .collect(Collectors.joining("\n"));
        HudConfirmDialog.info(this, getText("actions.customCommands.unboundControls.title"),
                getText("actions.customCommands.unboundControls.text", names), getText("button.close"));
    }

    private void styleTable(JTable table) {
        HudTable.style(table);
        table.setRowHeight(48);
        table.setAutoCreateRowSorter(true);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowSelectionAllowed(true);
        table.setColumnSelectionAllowed(false);
        table.setDefaultRenderer(Object.class, new CellRenderer());
        table.putClientProperty(AppTheme.HUD_TABLE_STYLE_LOCKED, Boolean.TRUE);

        table.getColumnModel().getColumn(0).setPreferredWidth(220);
        table.getColumnModel().getColumn(1).setPreferredWidth(520);
    }

    private record CustomCommandRow(CommandCatalogEntry entry, CustomCommandDefinition customCommand) {
        private List<String> phrases() {
            return AiActionLocalizations.splitPhraseGroup(customCommand.getPhrases());
        }

        private String phrasesText() {
            return String.join(", ", phrases());
        }

        private String sequenceText() {
            if (customCommand.getSteps() == null || customCommand.getSteps().isEmpty()) {
                return "";
            }

            StringBuilder text = new StringBuilder();
            for (int i = 0; i < customCommand.getSteps().size(); i++) {
                if (!text.isEmpty()) {
                    text.append(System.lineSeparator());
                }
                text.append(i + 1)
                        .append(". ")
                        .append(stepText(customCommand.getSteps().get(i)));
            }
            return text.toString();
        }

        private static String stepText(CustomCommandStep step) {
            if (step == null || step.getType() == null) {
                return "INVALID_STEP";
            }
            String label = CustomCommandStepEditorDialog.stepTypeLabel(step.getType()) + ": ";
            return switch (step.getType()) {
                case SPEAK, TYPE_TEXT -> label + "\"" + step.getText() + "\"";
                case DELAY -> label + step.getDurationMs() + " ms";
                case BINDING_TAP -> label + step.getBindingId();
                case BINDING_HOLD -> label + step.getBindingId() + " (" + step.getDurationMs() + " ms)";
                case RAW_KEY -> {
                    String combo = new BindingSlotDisplayFormatter().formatRawKeyStep(step.getRawKey(),
                            step.getRawKeyModifier());
                    yield label + combo + (step.getDurationMs() > 0 ? " (" + step.getDurationMs() + " ms)" : "");
                }
            };
        }

    }

    private void installRowHover(JTable table) {
        table.putClientProperty(HudTable.HOVER_ROW_PROPERTY, -1);
        table.addMouseMotionListener(new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent event) {
                setHoveredRow(table, rowUnderPoint(table, event.getPoint()));
            }
        });
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseExited(MouseEvent event) {
                setHoveredRow(table, -1);
            }
        });
    }

    private int rowUnderPoint(JTable table, Point point) {
        int row = table.rowAtPoint(point);
        if (row >= 0) {
            return row;
        }
        Point up = new Point(point.x, point.y - 2);
        row = table.rowAtPoint(up);
        if (row >= 0) {
            return row;
        }
        Point down = new Point(point.x, point.y + 2);
        return table.rowAtPoint(down);
    }

    private void setHoveredRow(JTable table, int row) {
        Object current = table.getClientProperty(HudTable.HOVER_ROW_PROPERTY);
        int currentRow = current instanceof Integer value ? value : -1;
        if (currentRow == row) {
            return;
        }
        table.putClientProperty(HudTable.HOVER_ROW_PROPERTY, row);
        repaintTableRow(table, currentRow);
        repaintTableRow(table, row);
    }

    private void repaintTableRow(JTable table, int row) {
        if (row < 0 || row >= table.getRowCount()) {
            return;
        }
        Rectangle rect = table.getCellRect(row, 0, true);
        rect.width = table.getWidth();
        table.repaint(rect);
    }

    private static final class ReadOnlyTableModel extends DefaultTableModel {
        private ReadOnlyTableModel(Object[] columnNames, int rowCount) {
            super(columnNames, rowCount);
        }

        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    }

    private static final class CellRenderer extends HudTable.CellRenderer {
        private final HudCommandNameCellRenderer commandNameRenderer = new HudCommandNameCellRenderer();

        private CellRenderer() {
            setOpaque(true);
        }

        @Override
        public Component getTableCellRendererComponent(
                JTable table,
                Object value,
                boolean isSelected,
                boolean hasFocus,
                int row,
                int column) {
            if (value instanceof CustomCommandNameCell customCommandNameCell) {
                Component component = commandNameRenderer.getTableCellRendererComponent(
                        table, customCommandNameCell, isSelected, hasFocus, row, column);
                if (component instanceof JComponent jComponent) {
                    jComponent.setToolTipText(customCommandNameCell.toString());
                }
                return component;
            }

            JLabel label = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row,
                    column);
            String text = String.valueOf(value);
            label.setText(text);
            label.setToolTipText(text);
            return label;
        }
    }

    private record CustomCommandNameCell(String name, String id) implements HudCommandNameCellRenderer.Value {
        @Override
        public String toString() {
            return name + " " + id;
        }
    }

    private final class SearchDocumentListener implements DocumentListener {
        @Override
        public void insertUpdate(DocumentEvent e) {
            initData();
        }

        @Override
        public void removeUpdate(DocumentEvent e) {
            initData();
        }

        @Override
        public void changedUpdate(DocumentEvent e) {
            initData();
        }
    }

    private final class CustomCommandTableMouseListener extends MouseAdapter {
        @Override
        public void mousePressed(MouseEvent event) {
            if (!SwingUtilities.isLeftMouseButton(event)) {
                return;
            }
            int row = table.rowAtPoint(event.getPoint());
            if (row < 0) {
                return;
            }
            table.setRowSelectionInterval(row, row);
            table.requestFocusInWindow();
        }

        @Override
        public void mouseClicked(MouseEvent event) {
            if (!SwingUtilities.isLeftMouseButton(event)) {
                return;
            }
            int row = table.rowAtPoint(event.getPoint());
            if (row >= 0) {
                openCustomCommandDetailsAtViewRow(row);
            }
        }
    }
}
