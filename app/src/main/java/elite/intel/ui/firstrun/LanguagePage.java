package elite.intel.ui.firstrun;

import elite.intel.i18n.Language;
import elite.intel.ui.theme.AppTheme;
import elite.intel.ui.theme.HudPalette;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.function.Consumer;

import static elite.intel.ui.i18n.MultiLingualTextProvider.getText;

/**
 * Screen 1 (docs/FIRST_RUN_WIZARD.md): one button per language, each named in its own language, never a dropdown - a
 * commander who reads only German must find "Deutsch" without reading a word of anything else. The chosen one is the
 * highlighted button; a click chooses at once.
 */
final class LanguagePage extends JPanel implements FirstRunPage {

    private static final List<Language> ORDER = List.of(
            Language.EN, Language.DE, Language.FR,
            Language.ES, Language.PT, Language.PTBZ,
            Language.IT, Language.PL, Language.RU,
            Language.UK);
    private static final int COLUMNS = 3;
    private static final Dimension BUTTON_SIZE = new Dimension(220, 52);

    LanguagePage(Language chosen, Consumer<Language> onChoose) {
        super(new BorderLayout(0, HudPalette.HUD_GAP * 3));
        setOpaque(false);
        add(PageParts.heading(getText("wizard.language.title")), BorderLayout.NORTH);
        add(buttons(chosen, onChoose), BorderLayout.CENTER);
    }

    /** A language is always chosen: the operating system's, until the commander picks another. */
    @Override
    public boolean complete() {
        return true;
    }

    private static JComponent buttons(Language chosen, Consumer<Language> onChoose) {
        int gap = HudPalette.HUD_GAP * 2;
        JPanel grid = AppTheme.transparentPanel(new GridLayout(0, COLUMNS, gap, gap));
        for (Language language : ORDER) {
            JButton button = language == chosen
                    ? AppTheme.makeButton(language.nativeName())
                    : AppTheme.makeButtonSubtle(language.nativeName());
            button.setPreferredSize(BUTTON_SIZE);
            button.addActionListener(e -> onChoose.accept(language));
            grid.add(button);
        }
        // WHY: on its own in the centre, the grid would stretch its buttons to the page's full height.
        JPanel top = AppTheme.transparentPanel(new BorderLayout());
        top.add(grid, BorderLayout.NORTH);
        return top;
    }
}
