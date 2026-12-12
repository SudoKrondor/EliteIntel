package elite.intel.ui.widget;

import javax.swing.JDialog;
import java.awt.Window;

/**
 * Every HUD dialog's window (§10.1): a {@link JDialog} that unfolds like a panel as it opens and folds away as it
 * closes (§14), when its content is the scaffold's frame. The dialog is really disposed once the fold ends, a fraction
 * of a second after {@link #dispose()}; until then it stays open and takes no clicks.
 */
public class HudDialog extends JDialog {

    protected HudDialog(Window owner, ModalityType modality) {
        super(owner, modality);
        ScreenChangeRelayout.install(this);
    }

    protected HudDialog(Window owner, String title, ModalityType modality) {
        super(owner, title, modality);
        ScreenChangeRelayout.install(this);
    }

    @Override
    public void setVisible(boolean visible) {
        // WHY before showing: the window must already have the unfold's first shape when it reaches the screen, or
        // the whole dialog flashes up for a frame first. A modal dialog's setVisible(true) returns only when it closes.
        if (visible && !isVisible() && getContentPane() instanceof HudUnfoldingFrame frame) frame.unfold();
        super.setVisible(visible);
    }

    @Override
    public void dispose() {
        if (getContentPane() instanceof HudUnfoldingFrame frame && frame.fold(super::dispose)) return;
        super.dispose();
    }
}
