package elite.intel.ui.dialog;

import elite.intel.ui.widget.HudDialog;
import elite.intel.ui.theme.AppTheme;
import elite.intel.ui.theme.HudPalette;
import elite.intel.ui.widget.HudModalSpec;
import elite.intel.ui.widget.HudSection;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.util.Optional;

import static elite.intel.ui.i18n.MultiLingualTextProvider.getText;

/**
 * Asks for the category to put the ticked bookmarks in - Set Category on the Bookmarks page. A blank answer takes
 * them out of the category they were in. Its text box is the same as the bookmark dialog's
 * ({@link LocationBookmarkCategoryField}).
 */
public final class LocationBookmarkCategoryDialog extends HudDialog {

    private final JTextField categoryField = LocationBookmarkCategoryField.create(null);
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
}
