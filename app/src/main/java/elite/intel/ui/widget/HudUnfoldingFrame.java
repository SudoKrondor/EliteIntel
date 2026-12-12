package elite.intel.ui.widget;

import elite.intel.ui.motion.HudMotion;
import elite.intel.ui.theme.HudPalette;

import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JRootPane;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Dialog;
import java.awt.Frame;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsDevice;
import java.awt.GraphicsEnvironment;
import java.awt.LayoutManager;
import java.awt.Rectangle;
import java.awt.Window;
import java.awt.event.MouseAdapter;

/**
 * A window's whole content, which opens and closes the window like a sci-fi panel (§14): the scaffold's wrapper in
 * every dialog ({@link HudDialog}) and the main window's shell. Opening: a bright line draws outward from the centre,
 * then the panel unfolds up and down from it. Closing runs the same backwards, a little faster.
 * <p>
 * WHY the window is cut to shape rather than made see-through: Java's see-through windows on Linux repaint the whole
 * window in software every frame, which flickered, and left edges round the frame's running light. A shaped window
 * stays an ordinary opaque one; only its outline follows the open part, so what is behind shows round it. A window
 * that cannot be shaped - one with the system's own frame, as the main window has on Windows - opens and closes at
 * once, and the system's own animation plays instead.
 */
public final class HudUnfoldingFrame extends JPanel implements HudMotion.Animation {

    static final long UNFOLD_MS = 450;
    static final long FOLD_MS = 300;
    /** The share of the timeline the line takes to draw out, before the panel starts to unfold. */
    static final double LINE_SHARE = 0.35;
    /** If the clock has not started the unfold by then - the window never became the active one - it just opens. */
    private static final int UNFOLD_SAFETY_MS = 1000;
    /** The timeline has not started: it starts on the clock's next tick, whenever that comes. */
    private static final long NOT_STARTED = Long.MIN_VALUE;

    private enum State { OPEN, UNFOLDING, FOLDING }

    private State state = State.OPEN;
    private long startedMs = NOT_STARTED;
    private Runnable afterFold;

    public HudUnfoldingFrame(LayoutManager layout) {
        super(layout);
    }

    /**
     * Starts the unfold, cutting the window to its first shape; call it just before the window shows, so the whole
     * window never flashes up for a frame first. WHY the timeline waits for the clock's first tick: a window opening
     * is not yet the active one, and the clock runs only while one of ours is - the main window at startup above all.
     */
    public void unfold() {
        if (!canShape()) return;
        state = State.UNFOLDING;
        startedMs = NOT_STARTED;
        HudMotion.shared().add(this);
        shapeWindow();
        Timer safety = new Timer(UNFOLD_SAFETY_MS, e -> {
            if (state == State.UNFOLDING && startedMs == NOT_STARTED) finish();
        });
        safety.setRepeats(false);
        safety.start();
    }

    /**
     * Folds the panel away, then runs {@code close}. Returns false when it cannot play - not on screen, the window
     * cannot be shaped, or the clock is not live - and the caller closes at once. A second request while folding is
     * swallowed.
     */
    public boolean fold(Runnable close) {
        if (state == State.FOLDING) return true;
        if (!isShowing() || !canShape() || !HudMotion.shared().isLive()) return false;
        blockInput();
        double openness = openness();
        HudMotion.shared().add(this);
        // WHY start part way: a close during the unfold folds from where the panel has got to, not from fully open.
        startedMs = HudMotion.shared().frameMs() - Math.round((1 - openness) * FOLD_MS);
        afterFold = close;
        state = State.FOLDING;
        shapeWindow();
        repaint();
        return true;
    }

    @Override
    public void tick() {
        if (state == State.OPEN) return;
        if (!HudMotion.shared().isLive()) {
            finish();
            return;
        }
        if (startedMs == NOT_STARTED) startedMs = HudMotion.shared().frameMs();
        if (elapsedMs() >= (state == State.UNFOLDING ? UNFOLD_MS : FOLD_MS)) {
            finish();
            return;
        }
        shapeWindow();
        repaint();
    }

    @Override
    public void paint(Graphics g) {
        if (state == State.OPEN) {
            super.paint(g);
            return;
        }
        paintPartlyOpen((Graphics2D) g, openness());
    }

    /** How far the line has drawn out, 0 to 1 of the width, at {@code openness} 0 (closed) to 1 (open). */
    static double lineReach(double openness) {
        return easeOut(clamp(openness / LINE_SHARE));
    }

    /** How far the panel has unfolded, 0 to 1 of its height, at {@code openness} 0 (closed) to 1 (open). */
    static double bandReach(double openness) {
        return easeOut(clamp((openness - LINE_SHARE) / (1 - LINE_SHARE)));
    }

    /** The part of the panel that is open: the line while it draws out, then the band. Never empty. */
    static Rectangle openArea(double openness, int width, int height, int lineHeight) {
        int middle = height / 2;
        int halfBand = (int) Math.round(bandReach(openness) * height / 2);
        if (halfBand > 0) return new Rectangle(0, middle - halfBand, width, halfBand * 2);
        int lineWidth = Math.max(1, (int) Math.round(lineReach(openness) * width));
        return new Rectangle((width - lineWidth) / 2, middle - lineHeight / 2, lineWidth, lineHeight);
    }

    private void finish() {
        HudMotion.shared().remove(this);
        boolean folded = state == State.FOLDING;
        state = State.OPEN;
        startedMs = NOT_STARTED;
        if (folded) {
            afterFold.run();
            return;
        }
        shapeWindow();
        repaint();
    }

    private void paintPartlyOpen(Graphics2D g, double openness) {
        int width = getWidth();
        int height = getHeight();
        int line = HudPalette.HUD_BORDER_THICKNESS_ACCENT;
        Rectangle open = openArea(openness, width, height, line);
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            g2.setColor(HudPalette.HUD_COLOR_ROLE_APPLICATION_BACKGROUND);
            g2.fillRect(0, 0, width, height);
            Color accent = HudPalette.HUD_COLOR_ROLE_PRIMARY_ACTION;
            g2.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue()));
            double band = bandReach(openness);
            if (band <= 0 || open.height <= line) {
                g2.fill(open);
                return;
            }
            Graphics2D content = (Graphics2D) g.create();
            content.clip(open);
            super.paint(content);
            content.dispose();
            // WHY fade the edges as the band opens: once open, the frame's own line takes their place.
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, (float) (1 - band)));
            g2.fillRect(0, open.y, width, line);
            g2.fillRect(0, open.y + open.height - line, width, line);
        } finally {
            g2.dispose();
        }
    }

    /** Cuts the window to the open part, or gives it back its whole outline once open. */
    private void shapeWindow() {
        Window window = SwingUtilities.getWindowAncestor(this);
        if (!canShape(window)) return;
        if (state == State.OPEN) {
            window.setShape(null);
            return;
        }
        window.setShape(openAreaInWindow(window));
    }

    /**
     * The open part in the window's coordinates. WHY the window's size until this panel has one: the unfold starts
     * before the window is first laid out. After that, the panel's own area, which on the main window sits inside
     * the window's frame.
     */
    private Rectangle openAreaInWindow(Window window) {
        int line = HudPalette.HUD_BORDER_THICKNESS_ACCENT;
        if (getWidth() <= 0 || getHeight() <= 0) {
            return openArea(openness(), window.getWidth(), window.getHeight(), line);
        }
        return SwingUtilities.convertRectangle(this, openArea(openness(), getWidth(), getHeight(), line), window);
    }

    /**
     * WHY: the window stays open while it folds, so a second click on OK, or Enter on the default button, would run
     * the action again. A glass pane takes the mouse, and the default button is let go.
     */
    private void blockInput() {
        JRootPane root = getRootPane();
        if (root == null) return;
        root.setDefaultButton(null);
        JComponent blocker = new JPanel();
        blocker.setOpaque(false);
        blocker.addMouseListener(new MouseAdapter() { });
        blocker.addMouseMotionListener(new MouseAdapter() { });
        root.setGlassPane(blocker);
        blocker.setVisible(true);
    }

    private double openness() {
        if (state == State.OPEN) return 1;
        if (startedMs == NOT_STARTED) return state == State.UNFOLDING ? 0 : 1;
        double t = clamp((double) elapsedMs() / (state == State.UNFOLDING ? UNFOLD_MS : FOLD_MS));
        return state == State.UNFOLDING ? t : 1 - t;
    }

    private long elapsedMs() {
        return HudMotion.shared().frameMs() - startedMs;
    }

    private boolean canShape() {
        return canShape(SwingUtilities.getWindowAncestor(this));
    }

    /** WHY the decoration check: a window with the system's own frame cannot be shaped, and says so by throwing. */
    private static boolean canShape(Window window) {
        boolean undecorated = (window instanceof Dialog dialog && dialog.isUndecorated())
                || (window instanceof Frame frame && frame.isUndecorated());
        return undecorated && GraphicsEnvironment.getLocalGraphicsEnvironment().getDefaultScreenDevice()
                .isWindowTranslucencySupported(GraphicsDevice.WindowTranslucency.PERPIXEL_TRANSPARENT);
    }

    private static double clamp(double value) {
        return Math.max(0, Math.min(1, value));
    }

    private static double easeOut(double t) {
        return 1 - Math.pow(1 - t, 3);
    }
}
