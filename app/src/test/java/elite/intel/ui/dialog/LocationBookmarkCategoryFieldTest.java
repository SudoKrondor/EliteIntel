package elite.intel.ui.dialog;

import elite.intel.gameapi.bookmarks.LocationBookmark;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.swing.text.BadLocationException;
import javax.swing.text.PlainDocument;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * The Category text box takes no more than {@link LocationBookmark#MAX_CATEGORY_LENGTH} characters, however they
 * arrive: typed one at a time, pasted, or replacing a selection.
 */
class LocationBookmarkCategoryFieldTest {

    private static final int MAX = LocationBookmark.MAX_CATEGORY_LENGTH;

    private final PlainDocument document = new PlainDocument();

    @BeforeEach
    void limited() {
        document.setDocumentFilter(new LocationBookmarkCategoryField.LengthLimit());
    }

    @Test
    void typingStopsAtTheLimit() throws BadLocationException {
        for (int i = 0; i < MAX + 5; i++) {
            document.insertString(document.getLength(), "a", null);
        }

        assertEquals("a".repeat(MAX), text());
    }

    @Test
    void aPasteThatOverflowsIsCut() throws BadLocationException {
        document.insertString(0, "Exo ", null);
        document.insertString(4, "b".repeat(MAX), null);

        assertEquals("Exo " + "b".repeat(MAX - 4), text());
    }

    @Test
    void replacingASelectionGivesBackItsRoom() throws BadLocationException {
        document.insertString(0, "a".repeat(MAX), null);

        document.replace(0, 10, "c".repeat(15), null);

        assertEquals("c".repeat(10) + "a".repeat(MAX - 10), text(), "only the 10 replaced characters are free");
    }

    @Test
    void anEmojiCountsAsOneCharacterAndIsNeverCutInHalf() throws BadLocationException {
        String rocket = "🚀";
        document.insertString(0, "a".repeat(MAX - 1), null);

        document.insertString(document.getLength(), rocket + rocket, null);

        assertEquals("a".repeat(MAX - 1) + rocket, text());
    }

    private String text() throws BadLocationException {
        return document.getText(0, document.getLength());
    }
}
