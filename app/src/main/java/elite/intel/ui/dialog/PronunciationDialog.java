package elite.intel.ui.dialog;

import elite.intel.ui.widget.HudDialog;
import elite.intel.ai.mouth.Pronunciation;
import elite.intel.ai.mouth.subscribers.events.LocalVoiceAuditionEvent;
import elite.intel.db.managers.PronunciationManager;
import elite.intel.eventbus.GameEventBus;
import elite.intel.i18n.Language;
import elite.intel.session.SystemSession;
import elite.intel.ui.theme.AppTheme;
import elite.intel.ui.theme.HudPalette;
import elite.intel.ui.widget.HudBanner;
import elite.intel.ui.widget.HudComboBox;
import elite.intel.ui.widget.HudModalSpec;
import elite.intel.ui.widget.HudSearchToolbar;
import elite.intel.ui.widget.HudTable;
import elite.intel.ui.widget.StatusBadge;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

import static elite.intel.ui.i18n.MultiLingualTextProvider.getText;

/**
 * The commander's pronunciation list: words the local voice says wrong, and how to say them (see
 * {@code docs/PRONUNCIATION.md}). One voice language's list at a time, opening on the app language.
 * <p>
 * The table only shows; a row is edited in the fields below it. There is no Save for the dialog as a whole: each
 * Save writes its entry at once, like the Voice Tuning sliders. Only what {@link Pronunciation#isTypable} allows
 * can be typed or pasted, so there is never a character to complain about.
 */
public final class PronunciationDialog extends HudDialog {

    private static final int BODY_WIDTH = 640;
    private static final int VISIBLE_ROWS = 8;

    private final PronunciationManager pronunciations = PronunciationManager.getInstance();

    private final HudComboBox<Language> languageCombo = new HudComboBox<>(Language.values(), Language::nativeName);
    private final DefaultTableModel tableModel = new DefaultTableModel(new Object[]{
            getText("pronunciation.column.word"), getText("pronunciation.column.respelling")}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(tableModel);
    private final JTextField wordField = AppTheme.makeTextField();
    private final JTextField respellingField = AppTheme.makeTextField();
    private final JButton deleteButton = AppTheme.makeButtonSubtle(getText("pronunciation.delete"));
    private final JPanel messageHolder = AppTheme.transparentPanel(new BorderLayout());
    private JTextField searchField;

    /**
     * The entries in the table, row for row.
     */
    private List<Pronunciation> shown = List.of();
    /**
     * The entry the fields are editing, or null for a new one.
     */
    private Pronunciation editing;
    /**
     * Set while a row is selected for the commander, to leave what they typed in the fields.
     */
    private boolean keepTypedText;

    private PronunciationDialog(Component parent) {
        super(SwingUtilities.getWindowAncestor(parent), getText("pronunciation.title"), ModalityType.APPLICATION_MODAL);
        buildUi();
        languageCombo.setSelectedItem(SystemSession.getInstance().getLanguage());
        startNew();
        refill();
        // WHY last: the hint banner is part of the height, and it is only there once startNew has put it in.
        pack();
        setMinimumSize(new Dimension(BODY_WIDTH, getPreferredSize().height));
        setLocationRelativeTo(getOwner());
    }

    public static void open(Component parent) {
        PronunciationDialog dialog = new PronunciationDialog(parent);
        AppTheme.runWithModalScrim(SwingUtilities.getWindowAncestor(parent), () -> dialog.setVisible(true));
    }

    private void buildUi() {
        setUndecorated(true);

        JPanel body = AppTheme.transparentPanel(new BorderLayout(0, HudPalette.HUD_GAP));
        body.add(buildToolbar(), BorderLayout.NORTH);
        body.add(HudTable.dataPlaneScrollPane(buildTable()), BorderLayout.CENTER);
        body.add(buildEditor(), BorderLayout.SOUTH);

        JButton close = AppTheme.makeButton(getText("button.close"));
        close.addActionListener(e -> dispose());

        HudModalSpec spec = HudModalSpec.builder()
                .title(getText("pronunciation.title"))
                .onClose(this::dispose)
                .body(body)
                .scrollBody(false)
                .primary(close)
                .build();
        setContentPane(AppTheme.hudModalScaffold(spec));

        getRootPane().registerKeyboardAction(e -> dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
        setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
    }

    private JComponent buildToolbar() {
        languageCombo.addActionListener(e -> {
            startNew();
            refill();
        });
        JPanel trailing = AppTheme.transparentPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        trailing.add(languageCombo);
        HudSearchToolbar toolbar = HudSearchToolbar.tableFilter(
                getText("pronunciation.search.placeholder"), getText("pronunciation.search.clearTooltip"), trailing);
        searchField = toolbar.textField();
        searchField.getDocument().addDocumentListener(onChange(this::refill));
        return toolbar;
    }

    private JTable buildTable() {
        HudTable.style(table);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) editSelectedRow();
        });
        table.setPreferredScrollableViewportSize(new Dimension(BODY_WIDTH, table.getRowHeight() * VISIBLE_ROWS));
        return table;
    }

    private JComponent buildEditor() {
        acceptOnlyTypable(wordField, Pronunciation.MAX_WORD_LENGTH);
        acceptOnlyTypable(respellingField, Pronunciation.MAX_RESPELLING_LENGTH);
        // WHY Enter saves: it is where the commander's hands are once the respelling is typed.
        wordField.addActionListener(e -> save());
        respellingField.addActionListener(e -> save());

        JPanel editor = AppTheme.transparentPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridy = 0;
        addFieldRow(editor, gbc, getText("pronunciation.word"), wordField, this::hearWord);
        addFieldRow(editor, gbc, getText("pronunciation.respelling"), respellingField, this::hearRespelling);

        JButton newButton = AppTheme.makeButtonSubtle(getText("pronunciation.new"));
        newButton.addActionListener(e -> {
            startNew();
            wordField.requestFocusInWindow();
        });
        deleteButton.addActionListener(e -> delete());
        JButton saveButton = AppTheme.makeButton(getText("pronunciation.save"));
        saveButton.addActionListener(e -> save());
        JPanel actions = AppTheme.transparentPanel(new FlowLayout(FlowLayout.RIGHT, HudPalette.HUD_GAP, 0));
        actions.add(newButton);
        actions.add(deleteButton);
        actions.add(saveButton);

        gbc.gridx = 0;
        gbc.gridwidth = 3;
        gbc.weightx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(HudPalette.HUD_GAP, 0, 0, 0);
        editor.add(actions, gbc);
        gbc.gridy++;
        editor.add(messageHolder, gbc);
        return editor;
    }

    private static void addFieldRow(JPanel panel, GridBagConstraints gbc, String label, JTextField field,
                                    Runnable hear) {
        JButton hearButton = AppTheme.makeButtonSubtle(getText("pronunciation.hear"));
        hearButton.addActionListener(e -> hear.run());
        gbc.gridwidth = 1;
        gbc.insets = new Insets(HudPalette.HUD_GAP / 2, 0, HudPalette.HUD_GAP / 2, HudPalette.HUD_GAP);
        gbc.gridx = 0;
        gbc.weightx = 0;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.WEST;
        panel.add(AppTheme.hudReadoutLabel(label), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        panel.add(field, gbc);
        gbc.gridx = 2;
        gbc.weightx = 0;
        gbc.fill = GridBagConstraints.NONE;
        gbc.insets = new Insets(HudPalette.HUD_GAP / 2, 0, HudPalette.HUD_GAP / 2, 0);
        panel.add(hearButton, gbc);
        gbc.gridy++;
    }

    private void save() {
        Optional<Pronunciation.Problem> problem = Pronunciation.problemWith(wordField.getText(), respellingField.getText());
        if (problem.isPresent()) {
            warn(problemText(problem.get()));
            return;
        }
        Pronunciation entry = Pronunciation.of(language(), wordField.getText(), respellingField.getText());
        Optional<Pronunciation> sameWord = pronunciations.find(language(), entry.written());
        if (sameWord.isPresent() && (editing == null || !sameWord.get().key().equals(editing.key()))) {
            // WHY select it and keep the text: the commander meant to change that word, so a second Save does.
            selectKeepingTypedText(sameWord.get());
            warn(getText("pronunciation.alreadyListed"));
            return;
        }
        if (editing == null) {
            pronunciations.save(entry);
        } else {
            pronunciations.replace(editing, entry);
        }
        editing = entry;
        refill();
        wordField.setText(entry.written());
        respellingField.setText(entry.spoken());
        inform(getText("pronunciation.saved"), StatusBadge.State.OK);
    }

    /**
     * WHY the fields keep their text: Save puts the entry straight back, should Delete have been a slip.
     */
    private void delete() {
        if (editing == null) return;
        pronunciations.delete(editing);
        editing = null;
        refill();
        deleteButton.setEnabled(false);
        inform(getText("pronunciation.deleted"), StatusBadge.State.INFO);
    }

    private void hearWord() {
        String word = Pronunciation.clean(wordField.getText());
        if (!Pronunciation.hasLetter(word)) {
            warn(getText("pronunciation.problem.noLetterInWord"));
            return;
        }
        audition(word);
    }

    private void hearRespelling() {
        Optional<Pronunciation.Problem> problem = Pronunciation.problemWith(wordField.getText(), respellingField.getText());
        if (problem.isPresent()) {
            warn(problemText(problem.get()));
            return;
        }
        Pronunciation entry = Pronunciation.of(language(), wordField.getText(), respellingField.getText());
        audition(entry.spokenAs(entry.written()));
    }

    /**
     * Plays the text exactly as written, in VEGA's local voice and the list's language.
     */
    private void audition(String text) {
        String voice = SystemSession.getInstance().getSupertonicVoice().name();
        GameEventBus.publish(new LocalVoiceAuditionEvent(text, voice, language()));
    }

    private void startNew() {
        editing = null;
        table.clearSelection();
        wordField.setText("");
        respellingField.setText("");
        deleteButton.setEnabled(false);
        inform(getText("pronunciation.hint"), StatusBadge.State.INFO);
    }

    private void editSelectedRow() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        editing = shown.get(row);
        deleteButton.setEnabled(true);
        if (keepTypedText) return;
        wordField.setText(editing.written());
        respellingField.setText(editing.spoken());
        inform(getText("pronunciation.hint"), StatusBadge.State.INFO);
    }

    /**
     * Fills the table with the language's entries that match the search, keeping the edited one selected.
     */
    private void refill() {
        String query = searchField.getText().trim().toLowerCase(Locale.ROOT);
        shown = pronunciations.entries(language()).stream()
                .filter(entry -> query.isEmpty()
                        || entry.written().toLowerCase(Locale.ROOT).contains(query)
                        || entry.spoken().toLowerCase(Locale.ROOT).contains(query))
                .toList();
        boolean keeping = keepTypedText;
        keepTypedText = true;
        try {
            tableModel.setRowCount(0);
            shown.forEach(entry -> tableModel.addRow(new Object[]{entry.written(), entry.spoken()}));
            if (editing != null) select(editing);
        } finally {
            keepTypedText = keeping;
        }
    }

    private void selectKeepingTypedText(Pronunciation entry) {
        keepTypedText = true;
        try {
            // WHY: a search that hides the row would leave nothing selected to show the commander.
            if (!shown.contains(entry)) searchField.setText("");
            select(entry);
            editing = entry;
            deleteButton.setEnabled(true);
        } finally {
            keepTypedText = false;
        }
    }

    private void select(Pronunciation entry) {
        int row = shown.indexOf(entry);
        if (row < 0) return;
        table.setRowSelectionInterval(row, row);
        table.scrollRectToVisible(table.getCellRect(row, 0, true));
    }

    private Language language() {
        return (Language) languageCombo.getSelectedItem();
    }

    private void warn(String text) {
        inform(text, StatusBadge.State.STANDBY);
    }

    private void inform(String text, StatusBadge.State state) {
        HudBanner banner = HudBanner.multiline(text, state);
        // WHY sized first: a wrapping banner works out its height from its width, and a new one has none yet, so
        // it would be laid out one line tall and cut off.
        int width = messageHolder.getWidth();
        if (width > 0) {
            banner.setSize(width, Short.MAX_VALUE);
            banner.doLayout();
        }
        messageHolder.removeAll();
        messageHolder.add(banner, BorderLayout.CENTER);
        messageHolder.revalidate();
        messageHolder.repaint();
    }

    private static String problemText(Pronunciation.Problem problem) {
        return switch (problem) {
            case NO_LETTER_IN_WORD -> getText("pronunciation.problem.noLetterInWord");
            case NO_LETTER_IN_RESPELLING -> getText("pronunciation.problem.noLetterInRespelling");
        };
    }

    private static DocumentListener onChange(Runnable action) {
        return new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                action.run();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                action.run();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                action.run();
            }
        };
    }

    private static void acceptOnlyTypable(JTextField field, int maxLength) {
        ((AbstractDocument) field.getDocument()).setDocumentFilter(new TypableOnly(maxLength));
    }

    /**
     * Lets into a field only what {@link Pronunciation#isTypable} allows, up to its length: anything else typed is
     * ignored, and anything else pasted is dropped (a line break or tab becomes a space).
     */
    private static final class TypableOnly extends DocumentFilter {

        private final int maxLength;

        private TypableOnly(int maxLength) {
            this.maxLength = maxLength;
        }

        @Override
        public void insertString(FilterBypass bypass, int offset, String text, AttributeSet attributes)
                throws BadLocationException {
            replace(bypass, offset, 0, text, attributes);
        }

        @Override
        public void replace(FilterBypass bypass, int offset, int length, String text, AttributeSet attributes)
                throws BadLocationException {
            int room = maxLength - (bypass.getDocument().getLength() - length);
            bypass.replace(offset, length, upTo(typable(text), room), attributes);
        }

        private static String typable(String text) {
            if (text == null) return "";
            StringBuilder kept = new StringBuilder(text.length());
            text.codePoints().forEach(codePoint -> {
                if (Character.isWhitespace(codePoint)) {
                    kept.append(' ');
                } else if (Pronunciation.isTypable(codePoint)) {
                    kept.appendCodePoint(codePoint);
                }
            });
            return kept.toString();
        }

        private static String upTo(String text, int room) {
            if (room <= 0) return "";
            if (text.length() <= room) return text;
            int end = Character.isHighSurrogate(text.charAt(room - 1)) ? room - 1 : room;
            return text.substring(0, end);
        }
    }
}
