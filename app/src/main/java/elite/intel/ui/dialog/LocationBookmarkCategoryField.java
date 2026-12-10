package elite.intel.ui.dialog;

import elite.intel.gameapi.bookmarks.LocationBookmark;
import elite.intel.ui.theme.AppTheme;

import javax.swing.*;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.Document;
import javax.swing.text.DocumentFilter;

/**
 * The Category text box of the bookmark dialog and of Set Category. It holds no more than
 * {@link LocationBookmark#MAX_CATEGORY_LENGTH} characters, so there is never a category too long to complain about.
 */
final class LocationBookmarkCategoryField {

    private LocationBookmarkCategoryField() {
    }

    /**
     * A Category text box, opening on {@code category} (empty when null).
     */
    static JTextField create(String category) {
        JTextField field = AppTheme.makeTextField();
        ((AbstractDocument) field.getDocument()).setDocumentFilter(new LengthLimit());
        field.setText(category == null ? "" : category);
        return field;
    }

    /**
     * Lets no more than {@link LocationBookmark#MAX_CATEGORY_LENGTH} characters into a document: past that, typing
     * does nothing and a paste is cut. Counted in code points, so an emoji is one character and is never cut in half.
     */
    static final class LengthLimit extends DocumentFilter {
        @Override
        public void insertString(FilterBypass bypass, int offset, String text, AttributeSet attributes)
                throws BadLocationException {
            replace(bypass, offset, 0, text, attributes);
        }

        @Override
        public void replace(FilterBypass bypass, int offset, int length, String text, AttributeSet attributes)
                throws BadLocationException {
            Document document = bypass.getDocument();
            String current = document.getText(0, document.getLength());
            String replaced = current.substring(offset, offset + length);
            int kept = codePoints(current) - codePoints(replaced);
            int room = Math.max(0, LocationBookmark.MAX_CATEGORY_LENGTH - kept);
            bypass.replace(offset, length, upTo(text == null ? "" : text, room), attributes);
        }

        private static String upTo(String text, int codePoints) {
            if (codePoints(text) <= codePoints) return text;
            return text.substring(0, text.offsetByCodePoints(0, codePoints));
        }

        private static int codePoints(String text) {
            return text.codePointCount(0, text.length());
        }
    }
}
