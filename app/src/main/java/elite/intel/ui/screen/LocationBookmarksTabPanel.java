package elite.intel.ui.screen;

import com.google.common.eventbus.Subscribe;
import elite.intel.db.managers.LocationBookmarkManager;
import elite.intel.eventbus.UiBus;
import elite.intel.gameapi.bookmarks.LocationBookmark;
import elite.intel.gameapi.bookmarks.LocationBookmarkFile;
import elite.intel.ui.dialog.HudConfirmDialog;
import elite.intel.ui.dialog.LocationBookmarkCategoryDialog;
import elite.intel.ui.dialog.LocationBookmarkDialog;
import elite.intel.ui.dialog.LocationBookmarkImportDialog;
import elite.intel.ui.event.CommanderChangedEvent;
import elite.intel.ui.event.LocationBookmarksChangedEvent;
import elite.intel.ui.overlay.HudPage;
import elite.intel.ui.overlay.LocationBookmarkCard;
import elite.intel.ui.render.HudBooleanCellEditor;
import elite.intel.ui.render.HudBooleanCellRenderer;
import elite.intel.ui.render.HudCheckBoxHeaderRenderer;
import elite.intel.ui.theme.AppTheme;
import elite.intel.ui.theme.HudPalette;
import elite.intel.ui.widget.HudSearchField;
import elite.intel.ui.widget.HudTable;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.AbstractTableModel;
import java.awt.*;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.IntStream;

import static elite.intel.ui.i18n.MultiLingualTextProvider.getText;
import static elite.intel.ui.theme.HudPalette.HUD_GAP;

/**
 * The Bookmarks page of the Commander tab: every bookmark in the order the overlay numbers them, with a
 * tick box for choosing which to export or delete.
 * <p>
 * The commander arranges the list here: Move Up / Move Down (or Alt+Up / Alt+Down) moves the highlighted row
 * one place, and a line between rows marks where one overlay page ends and the next begins. The tick boxes
 * play no part in it - a move is one row at a time.
 * <p>
 * Each bookmark can carry one category, shown in its own column. It is set in the bookmark's dialog, or on every
 * ticked row that is showing at once with Set Category.
 * <p>
 * The search box in the button bar narrows the table to the bookmarks whose name, star system, kind and category
 * hold every word typed (see {@code docs/LOCATION_BOOKMARKS.md}). A row keeps its list number while hidden rows
 * are left out, so the number is still the one "navigate to bookmark N" takes. Moving is off while a search is
 * active, and Set Category, Export and Delete act only on the ticked rows that are showing.
 * <p>
 * Double-clicking a row shows everything known about the place and lets the commander rename it - the name
 * the overlay shows, and the one VEGA uses. Import adds bookmarks from a file to the bottom of the list and
 * never replaces it.
 * <p>
 * The list re-reads when a bookmark is saved or deleted by voice, and when another commander loads, since
 * bookmarks live in each commander's own database.
 */
public class LocationBookmarksTabPanel extends JPanel {

    private static final Logger log = LogManager.getLogger(LocationBookmarksTabPanel.class);

    private final LocationBookmarkManager bookmarks = LocationBookmarkManager.getInstance();
    private final BookmarkTableModel tableModel = new BookmarkTableModel();
    private JTable table;
    private JButton exportButton;
    private JButton deleteButton;
    private JButton setCategoryButton;
    private JButton moveUpButton;
    private JButton moveDownButton;
    private JTextField searchField;

    public LocationBookmarksTabPanel() {
        buildUi();
        UiBus.register(this);
        initData();
    }

    /** Leaves the UI bus: the window is being rebuilt (a language or colour theme change). On the EDT. */
    public void dispose() {
        UiBus.unregister(this);
    }

    @Subscribe
    public void onBookmarksChanged(LocationBookmarksChangedEvent event) {
        initData();
    }

    @Subscribe
    public void onCommanderChanged(CommanderChangedEvent event) {
        // WHY: another commander's bookmarks are a different list; a search typed for the last one would hide them.
        SwingUtilities.invokeLater(() -> searchField.setText(""));
        initData();
    }

    /**
     * Reads the list off the EDT and shows it, keeping the ticks on bookmarks that are still there.
     */
    public void initData() {
        Thread.ofVirtual().start(() -> {
            List<LocationBookmark> all = bookmarks.inOrder();
            SwingUtilities.invokeLater(() -> {
                if (table.isEditing()) table.getCellEditor().cancelCellEditing();
                Long highlighted = highlightedId();
                tableModel.setRows(all);
                highlight(highlighted);
                table.getTableHeader().repaint();
                updateButtons();
            });
        });
    }

    private void buildUi() {
        setLayout(new BorderLayout(0, HUD_GAP));
        setOpaque(false);
        setBorder(new EmptyBorder(HUD_GAP, 0, 0, 0));

        table = new JTable(tableModel) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                // WHY: the lines mark overlay pages of the full list; between filtered rows they would mark nothing.
                if (!tableModel.isSearching()) paintPageBreaks(this, g);
            }
        };
        HudTable.style(table);
        table.getTableHeader().setReorderingAllowed(false);
        table.setFillsViewportHeight(true);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        var selectColumn = table.getColumnModel().getColumn(BookmarkTableModel.COL_SELECTED);
        selectColumn.setMaxWidth(60);
        selectColumn.setPreferredWidth(60);
        selectColumn.setCellRenderer(new HudBooleanCellRenderer());
        selectColumn.setCellEditor(new HudBooleanCellEditor());
        selectColumn.setHeaderRenderer(new HudCheckBoxHeaderRenderer(tableModel::areAllSelected));
        var numberColumn = table.getColumnModel().getColumn(BookmarkTableModel.COL_NUMBER);
        numberColumn.setMaxWidth(60);
        numberColumn.setPreferredWidth(50);
        numberColumn.setCellRenderer(new HudTable.ValueCellRenderer(null, SwingConstants.RIGHT));
        table.getColumnModel().getColumn(BookmarkTableModel.COL_NAME).setPreferredWidth(360);
        table.getColumnModel().getColumn(BookmarkTableModel.COL_SYSTEM).setPreferredWidth(240);
        table.getColumnModel().getColumn(BookmarkTableModel.COL_CATEGORY).setPreferredWidth(180);
        table.getColumnModel().getColumn(BookmarkTableModel.COL_NAME).setCellRenderer(new HudTable.ValueCellRenderer());

        // Header tick box: select all / none.
        table.getTableHeader().addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (table.columnAtPoint(e.getPoint()) == BookmarkTableModel.COL_SELECTED) {
                    tableModel.setAllSelected(!tableModel.areAllSelected());
                    table.getTableHeader().repaint();
                }
            }
        });
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() != 2 || !SwingUtilities.isLeftMouseButton(e)) return;
                int row = table.rowAtPoint(e.getPoint());
                if (row >= 0 && table.columnAtPoint(e.getPoint()) != BookmarkTableModel.COL_SELECTED) {
                    openDetails(tableModel.bookmark(table.convertRowIndexToModel(row)));
                }
            }
        });
        tableModel.addTableModelListener(e -> {
            updateButtons();
            table.getTableHeader().repaint();
        });
        table.getSelectionModel().addListSelectionListener(e -> updateButtons());
        bindMoveKey(KeyEvent.VK_UP, "bookmarks.moveUp", true);
        bindMoveKey(KeyEvent.VK_DOWN, "bookmarks.moveDown", false);

        add(HudTable.dataPlaneScrollPane(table), BorderLayout.CENTER);
        add(buttonBar(), BorderLayout.SOUTH);
    }

    private void bindMoveKey(int key, String actionName, boolean up) {
        table.getInputMap(JComponent.WHEN_FOCUSED).put(KeyStroke.getKeyStroke(key, InputEvent.ALT_DOWN_MASK), actionName);
        table.getActionMap().put(actionName, new AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                moveHighlighted(up);
            }
        });
    }

    /**
     * The move buttons sit on the left, apart from the tick-box actions on the right: they act on the
     * highlighted row, not the ticked ones. The search box sits between them.
     */
    private JPanel buttonBar() {
        JPanel bar = AppTheme.transparentPanel(new BorderLayout());
        JPanel arrange = AppTheme.transparentPanel(new FlowLayout(FlowLayout.LEFT, HudPalette.HUD_GAP, 0));
        moveUpButton = AppTheme.makeButtonSubtle(getText("bookmarks.action.moveUp"));
        moveUpButton.addActionListener(e -> moveHighlighted(true));
        moveDownButton = AppTheme.makeButtonSubtle(getText("bookmarks.action.moveDown"));
        moveDownButton.addActionListener(e -> moveHighlighted(false));
        arrange.add(moveUpButton);
        arrange.add(moveDownButton);

        JPanel ticked = AppTheme.transparentPanel(new FlowLayout(FlowLayout.RIGHT, HudPalette.HUD_GAP, 0));
        exportButton = AppTheme.makeButtonSubtle(getText("bookmarks.action.export"));
        exportButton.addActionListener(e -> exportSelected());
        setCategoryButton = AppTheme.makeButtonSubtle(getText("bookmarks.action.setCategory"));
        setCategoryButton.addActionListener(e -> setCategoryOfSelected());
        JButton importButton = AppTheme.makeButtonSubtle(getText("bookmarks.action.import"));
        importButton.addActionListener(e -> importFromFile());
        deleteButton = AppTheme.makeButtonSubtle(getText("bookmarks.action.delete"));
        deleteButton.addActionListener(e -> deleteSelected());
        ticked.add(setCategoryButton);
        ticked.add(exportButton);
        ticked.add(importButton);
        ticked.add(deleteButton);
        bar.add(arrange, BorderLayout.WEST);
        bar.add(searchBox(), BorderLayout.CENTER);
        bar.add(ticked, BorderLayout.EAST);
        updateButtons();
        return bar;
    }

    /**
     * Every edit narrows the table at once; the × clears it.
     */
    private HudSearchField searchBox() {
        HudSearchField search = new HudSearchField(getText("bookmarks.search.placeholder"),
                getText("actions.commands.search.clearTooltip"));
        searchField = search.textField();
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                tableModel.setSearch(searchField.getText());
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                tableModel.setSearch(searchField.getText());
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                tableModel.setSearch(searchField.getText());
            }
        });
        return search;
    }

    private void updateButtons() {
        boolean any = !tableModel.selectedBookmarks().isEmpty();
        setCategoryButton.setEnabled(any);
        exportButton.setEnabled(any);
        deleteButton.setEnabled(any);
        // WHY: a move shifts overlay numbers and pages across rows a search is hiding, so moves wait for the full list.
        boolean canMove = !tableModel.isSearching();
        int row = table.getSelectedRow();
        moveUpButton.setEnabled(canMove && row > 0);
        moveDownButton.setEnabled(canMove && row >= 0 && row < tableModel.getRowCount() - 1);
    }

    /**
     * Moves the highlighted bookmark one place and keeps it highlighted, so pressing again carries on moving
     * the same one.
     */
    private void moveHighlighted(boolean up) {
        if (tableModel.isSearching()) return;
        Long id = highlightedId();
        if (id == null) return;
        Thread.ofVirtual().start(() -> {
            if (!bookmarks.move(id, up)) return;
            // Every number from the old place to the new one has changed under an open card.
            LocationBookmarkCard.getInstance().close();
            initData();
        });
    }

    private Long highlightedId() {
        int row = table.getSelectedRow();
        return row < 0 ? null : tableModel.bookmark(table.convertRowIndexToModel(row)).id();
    }

    private void highlight(Long id) {
        if (id == null) return;
        int row = tableModel.rowOf(id);
        if (row < 0) return;
        table.setRowSelectionInterval(row, row);
        table.scrollRectToVisible(table.getCellRect(row, 0, true));
    }

    /**
     * Draws a line above the first row of each overlay page after the first, across the whole table, so the
     * commander sees what lands on which page of the card without counting rows.
     */
    private static void paintPageBreaks(JTable table, Graphics g) {
        // The line drawn between overlay pages.
        g.setColor(HudPalette.HUD_COLOR_ROLE_PRIMARY_ACTION);
        for (int row = HudPage.ROWS; row < table.getRowCount(); row += HudPage.ROWS) {
            int y = table.getCellRect(row, 0, true).y;
            g.fillRect(0, y - 1, table.getWidth(), 2);
        }
    }

    private void openDetails(LocationBookmark bookmark) {
        LocationBookmarkDialog.edit(this, bookmark).ifPresent(changes -> saveInBackground(
                () -> bookmarks.update(bookmark.id(), changes.displayName(), changes.category())));
    }

    private void setCategoryOfSelected() {
        List<LocationBookmark> selected = tableModel.selectedBookmarks();
        if (selected.isEmpty()) return;
        List<Long> ids = selected.stream().map(LocationBookmark::id).toList();
        LocationBookmarkCategoryDialog.ask(this, selected.size())
                .ifPresent(category -> saveInBackground(() -> bookmarks.setCategory(ids, category)));
    }

    /**
     * Saves off the EDT, as a move does, then re-reads the list. Each save is one transaction, so a failure changes
     * nothing: it is logged and the user is told, and the list is re-read anyway so it shows what is really saved.
     */
    private void saveInBackground(Runnable save) {
        Thread.ofVirtual().start(() -> {
            try {
                save.run();
            } catch (RuntimeException e) {
                // WHY: the edge of this thread - Database.withDao wraps every failure in a RuntimeException, and an
                // uncaught one would end the thread silently with the table left as it was.
                log.error("Could not save bookmark changes: {}", e.getMessage(), e);
                SwingUtilities.invokeLater(() -> HudConfirmDialog.info(this, getText("bookmarks.dialog.title"),
                        getText("bookmarks.save.error"), getText("button.ok")));
            }
            initData();
        });
    }

    private void exportSelected() {
        List<LocationBookmark> selected = tableModel.selectedBookmarks();
        if (selected.isEmpty()) return;

        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle(getText("bookmarks.export.title"));
        chooser.setSelectedFile(new File("bookmarks_export.json"));
        chooser.setFileFilter(new FileNameExtensionFilter("JSON (*.json)", "json"));
        if (chooser.showSaveDialog(SwingUtilities.getWindowAncestor(this)) != JFileChooser.APPROVE_OPTION) return;

        File file = chooser.getSelectedFile();
        if (!file.getName().toLowerCase().endsWith(".json")) file = new File(file.getAbsolutePath() + ".json");
        try {
            Files.writeString(file.toPath(), LocationBookmarkFile.toJson(selected), StandardCharsets.UTF_8);
            HudConfirmDialog.info(this, getText("bookmarks.export.title"),
                    getText("bookmarks.export.success", selected.size()), getText("button.ok"));
        } catch (IOException e) {
            log.warn("Could not export bookmarks to {}: {}", file, e.getMessage());
            HudConfirmDialog.info(this, getText("bookmarks.export.title"), getText("bookmarks.export.error"),
                    getText("button.ok"));
        }
    }

    private void importFromFile() {
        List<LocationBookmark> chosen = LocationBookmarkImportDialog.showImportFlow(this, bookmarks.inOrder());
        if (chosen == null || chosen.isEmpty()) return;
        int added = bookmarks.importAll(chosen);
        initData();
        HudConfirmDialog.info(this, getText("bookmarks.import.title"),
                getText("bookmarks.import.success", added), getText("button.ok"));
    }

    private void deleteSelected() {
        List<LocationBookmark> selected = tableModel.selectedBookmarks();
        if (selected.isEmpty()) return;
        boolean confirmed = HudConfirmDialog.confirm(this,
                getText("bookmarks.delete.title"),
                getText("bookmarks.delete.confirm", selected.size()),
                getText("bookmarks.action.delete"),
                getText("button.cancel"));
        if (!confirmed) return;
        bookmarks.deleteAll(selected.stream().map(LocationBookmark::id).toList());
        // The bookmarks after a deleted one have moved up a number, as when one is deleted by voice.
        LocationBookmarkCard.getInstance().close();
        initData();
    }

    // -------------------------------------------------------------------------

    static final class BookmarkTableModel extends AbstractTableModel {
        static final int COL_SELECTED = 0;
        static final int COL_NUMBER = 1;
        static final int COL_NAME = 2;
        static final int COL_SYSTEM = 3;
        static final int COL_CATEGORY = 4;

        private List<LocationBookmark> rows = List.of();
        /**
         * What a search looks through for each row, built once per list rather than on every keystroke.
         */
        private List<String> searchTexts = List.of();
        /**
         * Places in {@link #rows} of the rows the search leaves showing, in list order. A row's number is its
         * place plus one, whatever is hidden around it.
         */
        private List<Integer> shown = List.of();
        private String search = "";
        /**
         * Ticks by row id, so a re-read of the list keeps them on the bookmarks that are still there, and a
         * search keeps them on the rows it hides.
         */
        private final Set<Long> selected = new HashSet<>();

        void setRows(List<LocationBookmark> bookmarks) {
            rows = List.copyOf(bookmarks);
            searchTexts = rows.stream().map(BookmarkTableModel::searchText).toList();
            Set<Long> present = new HashSet<>();
            rows.forEach(b -> present.add(b.id()));
            selected.retainAll(present);
            applySearch();
        }

        void setSearch(String text) {
            search = text == null ? "" : text;
            applySearch();
        }

        boolean isSearching() {
            return !search.isBlank();
        }

        private void applySearch() {
            shown = IntStream.range(0, rows.size())
                    .filter(i -> matches(searchTexts.get(i), search))
                    .boxed()
                    .toList();
            fireTableDataChanged();
        }

        /**
         * Whether every word of the search appears somewhere in the row's search text, in any order. Case is
         * ignored and part of a word is enough; a blank search matches every row.
         * <p>
         * Not the one literal phrase the command searches take: a bookmark's place is split across its name,
         * system, kind and category, so "nut babcock" names one bookmark in two of them.
         */
        static boolean matches(String searchText, String search) {
            String haystack = searchText.toLowerCase(Locale.ROOT);
            return Arrays.stream(search.toLowerCase(Locale.ROOT).split("\\s+"))
                    .filter(word -> !word.isEmpty())
                    .allMatch(haystack::contains);
        }

        /**
         * The text a search looks through, as the user sees it: the Name column, the star system, the
         * kind in the app's language and the category.
         */
        static String searchText(LocationBookmark bookmark) {
            return LocationBookmarkCard.label(bookmark) + " " + bookmark.starSystem() + " "
                    + getText("bookmarks.kind." + bookmark.kind().name()) + " " + categoryText(bookmark);
        }

        private static String categoryText(LocationBookmark bookmark) {
            return bookmark.category() == null ? "" : bookmark.category();
        }

        LocationBookmark bookmark(int row) {
            return rows.get(shown.get(row));
        }

        int rowOf(long id) {
            for (int row = 0; row < shown.size(); row++) {
                if (bookmark(row).id() == id) return row;
            }
            return -1;
        }

        /**
         * Whether every showing row is ticked - what the header tick box shows.
         */
        boolean areAllSelected() {
            return !shown.isEmpty() && shownBookmarks().stream().allMatch(b -> selected.contains(b.id()));
        }

        /**
         * Ticks or unticks the showing rows; ticks on rows a search hides are left as they are.
         */
        void setAllSelected(boolean value) {
            for (LocationBookmark bookmark : shownBookmarks()) {
                if (value) selected.add(bookmark.id());
                else selected.remove(bookmark.id());
            }
            fireTableDataChanged();
        }

        /**
         * The ticked bookmarks the table is showing, in list order - what Export and Delete act on, so nothing
         * a search hides is exported or deleted unseen.
         */
        List<LocationBookmark> selectedBookmarks() {
            return shownBookmarks().stream().filter(b -> selected.contains(b.id())).toList();
        }

        private List<LocationBookmark> shownBookmarks() {
            return shown.stream().map(rows::get).toList();
        }

        @Override
        public int getRowCount() {
            return shown.size();
        }

        @Override
        public int getColumnCount() {
            return 5;
        }

        @Override
        public Class<?> getColumnClass(int col) {
            return col == COL_SELECTED ? Boolean.class : String.class;
        }

        @Override
        public boolean isCellEditable(int row, int col) {
            return col == COL_SELECTED;
        }

        @Override
        public String getColumnName(int col) {
            return switch (col) {
                case COL_SELECTED -> getText("bookmarks.column.select");
                case COL_NUMBER -> getText("bookmarks.column.number");
                case COL_NAME -> getText("bookmarks.column.displayName");
                case COL_SYSTEM -> getText("bookmarks.column.starSystem");
                case COL_CATEGORY -> getText("bookmarks.column.category");
                default -> "";
            };
        }

        @Override
        public Object getValueAt(int row, int col) {
            LocationBookmark bookmark = bookmark(row);
            return switch (col) {
                case COL_SELECTED -> selected.contains(bookmark.id());
                case COL_NUMBER -> String.valueOf(shown.get(row) + 1);
                case COL_NAME -> LocationBookmarkCard.label(bookmark);
                case COL_SYSTEM -> bookmark.starSystem();
                case COL_CATEGORY -> categoryText(bookmark);
                default -> null;
            };
        }

        @Override
        public void setValueAt(Object value, int row, int col) {
            if (col != COL_SELECTED) return;
            long id = bookmark(row).id();
            if (Boolean.TRUE.equals(value)) selected.add(id);
            else selected.remove(id);
            fireTableCellUpdated(row, col);
        }
    }
}
