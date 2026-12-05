package elite.intel.ui.theme;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import javax.swing.*;
import java.awt.*;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * A colour theme applied while the app runs reaches the palette and the look and feel's defaults, so the window built
 * after it draws in the new colours ({@code docs/COLOR_THEMES.md}, Applying).
 */
class ActiveThemeTest {

    private static final Color MAGENTA = new Color(0xFF00FF);
    private static final ColorTheme MAGENTA_TEXT =
            new ColorTheme("Magenta text", "", Map.of(ThemeRole.PRIMARY_TEXT, MAGENTA, ThemeRole.DISABLED, MAGENTA));

    @AfterEach
    void backToDefault() throws Exception {
        SwingUtilities.invokeAndWait(() -> ActiveTheme.switchTo(ColorTheme.DEFAULT));
    }

    @Test
    void switchingReadsThePaletteAgain() throws Exception {
        SwingUtilities.invokeAndWait(() -> ActiveTheme.switchTo(MAGENTA_TEXT));

        assertEquals(MAGENTA, HudPalette.HUD_COLOR_ROLE_PRIMARY_TEXT);
        assertEquals(ColorTheme.DEFAULT.color(ThemeRole.SECONDARY_TEXT), HudPalette.HUD_COLOR_ROLE_SECONDARY_TEXT);
    }

    @Test
    void switchingDerivesTheDisabledIconTintFromTheNewDisabledColour() throws Exception {
        SwingUtilities.invokeAndWait(() -> ActiveTheme.switchTo(MAGENTA_TEXT));

        assertEquals(new Color(0xFF, 0x00, 0xFF, 128), HudPalette.HUD_COLOR_ROLE_DISABLED_ICON);
    }

    @Test
    void switchingDressesTheComponentsSwingBuildsInTheNewColours() throws Exception {
        SwingUtilities.invokeAndWait(() -> ActiveTheme.switchTo(MAGENTA_TEXT));

        assertEquals(MAGENTA, UIManager.getColor("Label.foreground"));
    }

    @Test
    void buildingInADraftPutsTheThemeInUseBackEvenWhenTheBuildFails() throws Exception {
        Color inUse = ColorTheme.DEFAULT.color(ThemeRole.PRIMARY_TEXT);
        Color[] duringBuild = new Color[1];

        SwingUtilities.invokeAndWait(() -> assertThrows(IllegalStateException.class,
                () -> ActiveTheme.buildIn(MAGENTA_TEXT, () -> {
                    duringBuild[0] = HudPalette.HUD_COLOR_ROLE_PRIMARY_TEXT;
                    throw new IllegalStateException("build failed");
                })));

        assertEquals(MAGENTA, duringBuild[0]);
        assertEquals(inUse, HudPalette.HUD_COLOR_ROLE_PRIMARY_TEXT);
        assertEquals(inUse, UIManager.getColor("Label.foreground"));
    }

    @Test
    void paintingInADraftChangesThePaletteButNotTheLookAndFeelDefaults() throws Exception {
        Color[] palette = new Color[1];
        Color[] label = new Color[1];

        SwingUtilities.invokeAndWait(() -> ActiveTheme.paintIn(MAGENTA_TEXT, () -> {
            palette[0] = HudPalette.HUD_COLOR_ROLE_PRIMARY_TEXT;
            label[0] = UIManager.getColor("Label.foreground");
        }));

        assertEquals(MAGENTA, palette[0]);
        assertEquals(ColorTheme.DEFAULT.color(ThemeRole.PRIMARY_TEXT), label[0]);
        assertEquals(ColorTheme.DEFAULT.color(ThemeRole.PRIMARY_TEXT), HudPalette.HUD_COLOR_ROLE_PRIMARY_TEXT);
    }

    @Test
    void switchingOffTheEventThreadIsRefused() {
        assertThrows(IllegalStateException.class, () -> ActiveTheme.switchTo(MAGENTA_TEXT));
    }
}
