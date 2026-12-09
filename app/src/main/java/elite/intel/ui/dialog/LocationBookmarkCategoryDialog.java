package elite.intel.ui.dialog;

import elite.intel.gameapi.bookmarks.LocationBookmark;
import elite.intel.ui.theme.AppTheme;
import elite.intel.ui.theme.HudPalette;
import elite.intel.ui.widget.HudModalSpec;
import elite.intel.ui.widget.HudSection;

import javax.swing.*;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.util.Optional;

import static elite.intel.ui.i18n.MultiLingualTextProvider.getText;

/**
 * Asks for the category to put the ticked bookmarks in - Set Category on the Bookmarks page. A blank answer takes
 * them out of the category they were in.
 * <p>
 * Its field is also the bookmark dialog's: no more than {@link LocationBookmark#MAX_CATEGORY_LENGTH} characters
 * can be typed or pasted into it, so there is never a category too long to complain about.
 */
public final class LocationBookmarkCategoryDialog extends JDialog {

    private final JTextField categoryField = categoryField(null);
    private boolean saved;

    private LocationBookmarkCategoryDialog(Component parent, int count) {
        super(SwingUtilities.getWindowAncestor(parent), getText("bookmarks.setCategory.title"),
                ModalityType.APPLICATION_MODAL);
        buildUi(count);
    }

    /**
     * Shows the dialog and waits for it.
     *
     * @param count how many bookmarks the category goes on, for the prompt
     * @return the category typed, blank for none; empty when the user cancelled
     */
    public static Optional<String> ask(Component parent, int count) {
        LocationBookmarkCategoryDialog dialog = new LocationBookmarkCategoryDialog(parent, count);
        AppTheme.runWithModalScrim(SwingUtilities.getWindowAncestor(parent), () -> dialog.setVisible(true));
        return dialog.saved ? Optional.of(dialog.categoryField.getText()) : Optional.empty();
    }

    /**
     * A text field for a category, opening on {@code category} (none when null).
     */
    static JTextField categoryField(String category) {
        JTextField field = AppTheme.makeTextField();
        ((AbstractDocument) field.getDocument()).setDocumentFilter(new LengthLimit());
        field.setText(category == null ? "" : category);
        return field;
    }

    private void buildUi(int count) {
        setUndecorated(true);

        HudSection section = HudSection.flat(getText("bookmarks.column.category"),
                new BorderLayout(0, HudPalette.HUD_GAP));
        section.body().add(AppTheme.hudReadoutLabel(getText("bookmarks.setCategory.prompt", count)),
                BorderLayout.NORTH);
        section.body().add(categoryField, BorderLayout.CENTER);

        JButton save = AppTheme.makeButton(getText("button.save"));
        save.addActionListener(e -> save());
        JButton cancel = AppTheme.makeButtonSubtle(getText("button.cancel"));
        cancel.addActionListener(e -> dispose());

        HudModalSpec spec = HudModalSpec.builder()
                .title(getText("bookmarks.setCategory.title"))
                .onClose(this::dispose)
                .body(section)
                .primary(save)
                .dismiss(cancel)
                .build();
        setContentPane(AppTheme.hudModalScaffold(spec));

        getRootPane().registerKeyboardAction(e -> dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
        setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        getRootPane().setDefaultButton(save);
        pack();
        setMinimumSize(new Dimension(420, getPreferredSize().height));
        setLocationRelativeTo(getOwner());
    }

    private void save() {
        saved = true;
        dispose();
    }

    /**
     * Lets no more than {@link LocationBookmark#MAX_CATEGORY_LENGTH} characters into a field: past that, typing
     * does nothing and a paste is cut.
     */
    private static final class LengthLimit extends DocumentFilter {
        @Override
        public void insertString(FilterBypass bypass, int offset, String text, AttributeSet attributes)
                throws BadLocationException {
            replace(bypass, offset, 0, text, attributes);
        }

        @Override
        public void replace(FilterBypass bypass, int offset, int length, String text, AttributeSet attributes)
                throws BadLocationException {
            String insert = text == null ? "" : text;
            int room = LocationBookmark.MAX_CATEGORY_LENGTH - (bypass.getDocument().getLength() - length);
            bypass.replace(offset, length, insert.substring(0, Math.clamp(room, 0, insert.length())),
                    attributes);
        }
    }
}
