package elite.intel.ui.screen;

import elite.intel.ai.brain.actions.catalog.CommandCatalogEntry;
import elite.intel.ai.brain.actions.catalog.CommandCatalogEntryType;
import elite.intel.ai.brain.actions.handlers.CommandHandlerFactory;
import elite.intel.ai.brain.actions.handlers.commands.custom.*;
import elite.intel.ai.brain.i18n.AiActionLocalizations;
import elite.intel.bindforge.io.BindingsMonitor;
import elite.intel.db.managers.CustomCommandManager;
import elite.intel.ui.dialog.*;
import elite.intel.ui.dialog.HudConfirmDialog;
import elite.intel.ui.render.HudCommandNameCellRenderer;
import elite.intel.ui.support.BindingSlotDisplayFormatter;
import elite.intel.ui.support.CustomCommandAttentionText;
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
import java.util.stream.Collectors;

import static elite.intel.ui.i18n.MultiLingualTextProvider.getText;

/**
 * The Custom Commands tab: every stored command, the ones that need the commander flagged, and the actions that add,
 * change, delete, import, export and restore them. Each change goes to the database through
 * {@link CustomCommandManager}, to one command by its id, and the registry then reads the set back.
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

    /**
     * Every stored command as a row, built by {@link #initData()}. WHY kept: building a row works out why its command
     * needs attention, which reads every built-in action and its aliases; the search only filters these.
     */
    private List<CustomCommandRow> allRows = List.of();
    private List<CustomCommandRow> visibleRows = List.of();
    private JTextField searchField;
    /** "N custom commands need your attention", above the table; hidden when none do. */
    private final JLabel attentionLabel = new JLabel();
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

        JPanel top = AppTheme.transparentPanel(new BorderLayout(0, HudPalette.HUD_GAP));
        top.add(controlsToolbar(), BorderLayout.NORTH);
        attentionLabel.setForeground(HudPalette.HUD_COLOR_ROLE_WARNING);
        attentionLabel.setVisible(false);
        top.add(attentionLabel, BorderLayout.SOUTH);
        add(top, BorderLayout.NORTH);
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

    /**
     * Reads the commands again and shows them through the current search. Called when the set or the app language
     * changes; typing in the search field only {@linkplain #applySearch() filters} what this read.
     */
    public void initData() {
        allRows = sortedRows();
        long flagged = allRows.stream().filter(CustomCommandRow::needsAttention).count();
        attentionLabel.setText(getText("actions.customCommands.attention.count", flagged));
        attentionLabel.setVisible(flagged > 0);
        applySearch();
    }

    /**
     * Shows the rows {@link #initData()} built that match the search field.
     */
    private void applySearch() {
        tableModel.setRowCount(0);
        visibleRows = filteredRows(allRows);
        for (CustomCommandRow row : visibleRows) {
            tableModel.addRow(new Object[] {
                    new CustomCommandNameCell(row.entry().name(), row.entry().id()),
                    row.needsAttention() ? new AttentionCell(row.attentionText()) : row.phrasesText()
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

    /**
     * One row per stored command, parked ones included, sorted by name. WHY built from the commands and not through
     * {@code CommandCatalog}: the catalog keys commands by action key, which a parked command does not have, and
     * which once let two commands with one key show as the same command twice.
     */
    private List<CustomCommandRow> sortedRows() {
        List<CustomCommandDefinition> customCommands = CustomCommandRegistry.getInstance().all();
        Map<Long, List<CustomCommandAttention.Reason>> attention = CustomCommandAttention.of(customCommands);
        return customCommands.stream()
                .map(command -> new CustomCommandRow(catalogEntry(command), command,
                        attention.getOrDefault(command.getId(), List.of())))
                .sorted(Comparator
                        .comparing((CustomCommandRow row) -> row.entry().name(), String.CASE_INSENSITIVE_ORDER)
                        .thenComparing(row -> row.customCommand().getId()))
                .toList();
    }

    /**
     * The command as the details dialog shows it. A parked command has no key, so its key line says so.
     */
    private static CommandCatalogEntry catalogEntry(CustomCommandDefinition command) {
        String description = command.getDescription().isBlank()
                ? "User custom command: " + command.getName()
                : command.getDescription();
        String key = command.isParked() ? getText("actions.customCommands.noKey") : command.getActionKey();
        return new CommandCatalogEntry(key, command.getName(), description, CommandCatalogEntryType.CUSTOM_COMMAND);
    }

    private List<CustomCommandRow> filteredRows(List<CustomCommandRow> rows) {
        String query = normalizedSearchText();
        return rows.stream()
                .filter(row -> query.isBlank() || matchesSearch(row, query))
                .toList();
    }

    private boolean matchesSearch(CustomCommandRow row, String query) {
        return row.entry().name().toLowerCase(Locale.ROOT).contains(query)
                || row.entry().id().toLowerCase(Locale.ROOT).contains(query)
                || row.entry().description().toLowerCase(Locale.ROOT).contains(query)
                || row.phrasesText().toLowerCase(Locale.ROOT).contains(query)
                || (row.needsAttention() && row.attentionText().toLowerCase(Locale.ROOT).contains(query));
    }

    private String normalizedSearchText() {
        if (searchField == null) {
            return "";
        }
        return searchField.getText().trim().toLowerCase(Locale.ROOT);
    }

    private void resetSearch() {
        searchField.setText("");
        applySearch();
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

    /**
     * Exports what can be shared. WHY parked commands are left out: a command with no key is not one anybody else
     * can import. The dialog says how many were left out.
     */
    private void exportCustomCommands() {
        List<CustomCommandDefinition> all = CustomCommandRegistry.getInstance().all();
        List<CustomCommandDefinition> commands = all.stream().filter(command -> !command.isParked()).toList();
        int parked = all.size() - commands.size();
        if (commands.isEmpty()) {
            // WHY the parked note here too: with every command parked the export dialog never opens, and this is
            // the one place left to say why there is nothing to export.
            String message = parked > 0
                    ? getText("actions.customCommands.export.parkedLeftOut", parked)
                    : getText("actions.customCommands.export.noSelection");
            HudConfirmDialog.info(this, getText("actions.customCommands.export.title"), message,
                    getText("button.close"));
            return;
        }
        new CustomCommandExportDialog(this, commands, parked).showDialog();
    }

    /**
     * Adds the commands of an export file to the current set. Never changes or removes an existing command:
     * an entry that already exists or conflicts with one is rejected and reported. The selection is checked
     * again against the live set just before saving, in case it changed while the review dialog was open.
     */
    private void importCustomCommands() {
        CustomCommandImportDialog.ImportSelection selection = CustomCommandImportDialog.showImportFlow(
                this, CustomCommandRegistry.getInstance().all());
        if (selection == null) {
            return;
        }
        List<CustomCommandDefinition> current = CustomCommandRegistry.getInstance().all();
        List<CustomCommandExportImportService.ImportCandidate> recheck =
                CustomCommandExportImportService.classify(selection.selected(), current);
        List<CustomCommandDefinition> accepted = acceptedDefinitions(recheck);
        List<String> rejected = new ArrayList<>(rejectedLines(selection.rejected()));
        rejected.addAll(rejectedLines(recheck.stream().filter(candidate -> !candidate.isAccepted()).toList()));

        Path backup = null;
        if (!accepted.isEmpty()) {
            backup = backupCurrentSet(current);
            if (!store(() -> CustomCommandManager.getInstance().addAll(accepted))) {
                return;
            }
        }
        showImportResult(accepted.size(), rejected, backup);
        warnAboutUnboundControls(accepted);
    }

    /**
     * Restores a backed-up set in full, <em>replacing</em> the current one after a confirmation. This is a
     * restore, not an import: the backup is taken as the whole set rather than merged, and it is held to the rules
     * of the commander's own commands ({@link CustomCommandIntake}) rather than an import's, so a backup comes back
     * whole - a command whose key cannot be used comes back parked, and a clash is flagged in the tab. Only an entry
     * missing its name, phrases or steps is left out. The current set is itself backed up first, so a regretted
     * restore can be undone the same way.
     */
    private void restoreFromBackup() {
        String title = getText("actions.customCommands.restore.title");
        List<CustomCommandDefinition> fromFile = CustomCommandImportDialog.chooseCommandsFile(
                this, title, backupsDirOrNull());
        if (fromFile == null) {
            return;
        }
        // WHY no taken keys: the backup replaces the set, so only its own entries can clash with each other.
        CustomCommandIntake.Plan plan = CustomCommandIntake.plan(fromFile, List.of());
        List<CustomCommandDefinition> restored = plan.commands();
        List<String> leftOut = plan.leftOut().stream()
                .map(entry -> "- " + entry.label() + ": " + entry.reason())
                .toList();
        if (restored.isEmpty()) {
            HudConfirmDialog.info(this, title,
                    joinParagraphs(getText("actions.customCommands.restore.nothing"), rejectedSummary(leftOut)),
                    getText("button.close"));
            return;
        }
        List<CustomCommandDefinition> current = CustomCommandRegistry.getInstance().all();
        if (!confirmRestore(title, current.size(), restored.size(), leftOut)) {
            return;
        }
        Path backup = backupCurrentSet(current);
        if (store(() -> CustomCommandManager.getInstance().replaceAll(restored))) {
            showRestoreResult(title, restored.size(), leftOut, backup);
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
    private boolean confirmRestore(String title, int currentCount, int restoreCount, List<String> rejected) {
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
    private void showImportResult(int added, List<String> rejected, Path backup) {
        String message = joinParagraphs(
                getText("actions.customCommands.import.result", added, rejected.size()),
                rejectedSummary(rejected),
                backup == null ? "" : getText("actions.customCommands.import.result.backup"));
        showWithBackupFolderOption(getText("actions.customCommands.import.title"), message, backup);
    }

    private void showRestoreResult(String title, int restored, List<String> rejected, Path backup) {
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

    /** One line per rejected import entry: "- name: reason". */
    private static List<String> rejectedLines(List<CustomCommandExportImportService.ImportCandidate> rejected) {
        return rejected.stream()
                .map(candidate -> "- " + CustomCommandImportText.displayName(candidate) + ": "
                        + CustomCommandImportText.reason(candidate.rejection()))
                .toList();
    }

    /**
     * The rejected entries' lines, capped at {@link #MAX_REJECTED_LISTED} so a large file cannot push the dialog off
     * screen. Empty when nothing was rejected.
     */
    private static String rejectedSummary(List<String> rejected) {
        if (rejected.isEmpty()) {
            return "";
        }
        String lines = rejected.stream()
                .limit(MAX_REJECTED_LISTED)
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
        addCustomCommand(CustomCommandEditorDialog.newCommand(this,
                CustomCommandRegistry.getInstance().all()).showDialog());
    }

    private void duplicateCustomCommand(CustomCommandRow row) {
        addCustomCommand(CustomCommandEditorDialog.duplicateOf(this, row.customCommand(),
                CustomCommandRegistry.getInstance().all()).showDialog());
    }

    /**
     * Stores a command the editor returned; {@code null} means the commander backed out of the editor.
     */
    private void addCustomCommand(CustomCommandDefinition saved) {
        if (saved == null) {
            return;
        }
        if (store(() -> CustomCommandManager.getInstance().add(saved))) {
            warnAboutUnboundControls(List.of(saved));
        }
    }

    private void editCustomCommand(CustomCommandRow row) {
        CustomCommandDefinition saved = CustomCommandEditorDialog.edit(this, row.customCommand(), row.attention(),
                CustomCommandRegistry.getInstance().all()).showDialog();
        if (saved == null) {
            return;
        }
        if (store(() -> CustomCommandManager.getInstance().update(saved))) {
            warnAboutUnboundControls(List.of(saved));
        }
    }

    private void deleteCustomCommand(CustomCommandRow row) {
        if (!HudConfirmDialog.confirm(this, getText("actions.customCommands.delete.title"),
                getText("actions.customCommands.delete.confirm", row.entry().name()),
                getText("actions.customCommands.delete.button"), getText("button.back"))) {
            return;
        }
        store(() -> CustomCommandManager.getInstance().delete(row.customCommand().getId()));
    }

    /**
     * Stores a change and makes it live. Returns false (after telling the commander) when it could not be stored.
     * <p>
     * WHY the registry is read back rather than patched: the database gives a new command its id, and the set every
     * part of the app runs from must be exactly what is stored.
     */
    private boolean store(Runnable change) {
        try {
            change.run();
        } catch (RuntimeException e) {
            log.error("Could not store a custom command change", e);
            HudConfirmDialog.info(this, getText("actions.customCommands.title"),
                    getText("actions.customCommands.save.error"), getText("button.close"));
            return false;
        }
        CustomCommandRegistry.getInstance().reload();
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

    /**
     * @param attention why the command needs the commander; empty when it does not
     */
    private record CustomCommandRow(CommandCatalogEntry entry, CustomCommandDefinition customCommand,
                                    List<CustomCommandAttention.Reason> attention) {
        private boolean needsAttention() {
            return !attention.isEmpty();
        }

        /** The first reason, which the row shows in place of its phrases. The editor lists them all. */
        private String attentionText() {
            return CustomCommandAttentionText.reason(attention.getFirst());
        }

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
            // WHY not on the selected row: it is drawn in the accent fill, which the selected-text colour is made for.
            if (value instanceof AttentionCell && !isSelected) {
                label.setForeground(HudPalette.HUD_COLOR_ROLE_WARNING);
            }
            return label;
        }
    }

    /** The phrases cell of a command that needs attention: the reason, drawn in the warning colour. */
    private record AttentionCell(String text) {
        @Override
        public String toString() {
            return text;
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
            applySearch();
        }

        @Override
        public void removeUpdate(DocumentEvent e) {
            applySearch();
        }

        @Override
        public void changedUpdate(DocumentEvent e) {
            applySearch();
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
