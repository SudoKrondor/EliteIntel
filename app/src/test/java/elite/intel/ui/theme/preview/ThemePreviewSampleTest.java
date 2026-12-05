package elite.intel.ui.theme.preview;

import elite.intel.i18n.Language;
import elite.intel.ui.theme.ActiveTheme;
import elite.intel.ui.theme.ColorTheme;
import elite.intel.ui.theme.HudLookAndFeel;
import elite.intel.ui.theme.HudPalette;
import elite.intel.ui.theme.ThemeRole;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The preview's sample, built and painted in the app's own process: a draft colour reaches it, the role map finds
 * what painted each pixel, and the app's own palette is untouched around it.
 */
class ThemePreviewSampleTest {

    private static final int DRAFT_DANGER = 0x123456;
    private static final ColorTheme DRAFT =
            new ColorTheme("Draft", "", Map.of(ThemeRole.DANGER, new Color(DRAFT_DANGER)));

    @BeforeAll
    static void lookAndFeel() throws Exception {
        SwingUtilities.invokeAndWait(HudLookAndFeel::install);
    }

    @Test
    void aDraftColourIsDrawnAndTheRoleMapFindsItsRole() throws Exception {
        BufferedImage preview = onEventThread(() -> pictureOf(DRAFT));
        RoleMap roleMap = onEventThread(() -> roleMap());

        int painted = 0;
        int foundAsDanger = 0;
        for (int y = 0; y < preview.getHeight(); y++) {
            for (int x = 0; x < preview.getWidth(); x++) {
                if ((preview.getRGB(x, y) & 0xFFFFFF) != DRAFT_DANGER) continue;
                painted++;
                if (roleMap.roleAt(x, y).equals(Optional.of(ThemeRole.DANGER))) foundAsDanger++;
            }
        }
        assertTrue(painted > 0, "the draft danger colour appears nowhere in the preview");
        // WHY most, not all: the preview's text is anti-aliased and the role map's is not, so a glyph's edge can
        // fall a pixel apart between the two.
        assertTrue(foundAsDanger * 2 > painted, foundAsDanger + " of " + painted + " danger pixels map to DANGER");
    }

    /**
     * A click is read off the role map, never off the component under the pointer, so a frame's line or a tab's
     * underline finds its role. That holds only while the components shown and the map are laid out alike.
     */
    @Test
    void theSampleShownIsLaidOutAsTheRoleMap() throws Exception {
        Dimension shown = onEventThread(() -> ThemePreviewSample.build(DRAFT, Language.EN).getSize());
        Dimension mapped = onEventThread(() -> roleMap().size());

        assertEquals(mapped, shown);
    }

    /**
     * The preview paints the sample with the draft's palette alone ({@link ActiveTheme#paintIn}): the look and feel's
     * defaults stay the app's. A part that read one of those defaults as it painted would show the app's colour, so
     * the picture must match one painted with the whole draft in place.
     */
    @Test
    void paintingWithTheDraftPaletteAloneDrawsTheWholeDraft() throws Exception {
        ColorTheme everyRole = RoleMap.codeTheme();
        int[] paletteOnly = onEventThread(() -> pixels(pictureOf(everyRole)));
        int[] wholeTheme = onEventThread(() -> {
            JComponent sample = ThemePreviewSample.build(everyRole, Language.EN);
            return pixels(ActiveTheme.buildIn(everyRole, () -> ThemePreviewSample.picture(sample, 1.0)));
        });

        assertArrayEquals(wholeTheme, paletteOnly);
    }

    /**
     * The role map is a picture, and the commander sees the table painted, selection included. A printed table leaves
     * its selection out, which put no selected row in the map under the one on screen (2026-12-05).
     */
    @Test
    void aPictureShowsATablesSelectionAsTheWindowDoes() throws Exception {
        ColorTheme codes = RoleMap.codeTheme();
        int selectionFill = codes.color(ThemeRole.ACCENT_FILL).getRGB() & 0xFFFFFF;

        int[] picture = onEventThread(() -> ActiveTheme.buildIn(codes, () -> {
            JTable table = new JTable(new Object[][]{{"Sol"}, {"Achenar"}}, new Object[]{"System"});
            elite.intel.ui.theme.AppTheme.styleTable(table);
            table.setRowSelectionInterval(1, 1);
            table.setSize(table.getPreferredSize());
            return pixels(ThemePreviewSample.picture(table, 1.0));
        }));

        assertTrue(Arrays.stream(picture).anyMatch(rgb -> (rgb & 0xFFFFFF) == selectionFill),
                "the selected row is not in the picture");
    }

    @Test
    void theAppKeepsItsOwnColoursAroundThePreview() throws Exception {
        Color before = onEventThread(() -> HudPalette.HUD_COLOR_ROLE_DANGER);
        Color labelBefore = onEventThread(() -> UIManager.getColor("Label.foreground"));

        onEventThread(() -> pictureOf(RoleMap.codeTheme()));
        onEventThread(() -> roleMap());

        assertEquals(before, onEventThread(() -> HudPalette.HUD_COLOR_ROLE_DANGER));
        assertEquals(labelBefore, onEventThread(() -> UIManager.getColor("Label.foreground")));
    }

    /**
     * A swatch whose parts the preview cannot show names them instead ({@code themes.part.<wireName>}): a part the
     * preview stops drawing, after a change to the sample, must get a name or its swatch would show a bare key.
     */
    @Test
    void everyPartThePreviewCannotShowHasAName() throws Exception {
        RoleMap roleMap = onEventThread(() -> roleMap());
        ResourceBundle english = ResourceBundle.getBundle("i18n.gui", Locale.ROOT);

        List<String> unnamed = Arrays.stream(ThemeRole.values())
                .filter(role -> !roleMap.paints(role))
                .map(role -> "themes.part." + role.wireName())
                .filter(key -> !english.containsKey(key))
                .toList();

        assertEquals(List.of(), unnamed);
    }

    /** The role map, drawn as the preview draws it, from a sample of its own. */
    private static RoleMap roleMap() {
        return ThemePreviewSample.roleMap(ThemePreviewSample.buildRoleMapSample(Language.EN), 1.0);
    }

    /** The sample built in {@code theme} and painted as the preview paints it: the draft's palette alone. */
    private static BufferedImage pictureOf(ColorTheme theme) {
        JComponent sample = ThemePreviewSample.build(theme, Language.EN);
        AtomicReference<BufferedImage> picture = new AtomicReference<>();
        ActiveTheme.paintIn(theme, () -> picture.set(ThemePreviewSample.picture(sample, 1.0)));
        return picture.get();
    }

    private static int[] pixels(BufferedImage image) {
        return image.getRGB(0, 0, image.getWidth(), image.getHeight(), null, 0, image.getWidth());
    }

    private static <T> T onEventThread(Supplier<T> task) throws Exception {
        AtomicReference<T> result = new AtomicReference<>();
        SwingUtilities.invokeAndWait(() -> result.set(task.get()));
        return result.get();
    }
}
