package elite.intel.ui.screen.colorthemes;

import elite.intel.i18n.Language;
import elite.intel.ui.theme.ActiveTheme;
import elite.intel.ui.theme.ColorTheme;
import elite.intel.ui.theme.HudPalette;
import elite.intel.ui.theme.ThemeRole;
import elite.intel.ui.theme.preview.ColorVisionSimulation;
import elite.intel.ui.theme.preview.RoleMap;
import elite.intel.ui.theme.preview.ThemePreviewSample;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javax.swing.*;
import javax.swing.plaf.LayerUI;
import java.awt.*;
import java.awt.event.HierarchyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.stream.Collectors;

import static elite.intel.ui.i18n.MultiLingualTextProvider.getText;

/**
 * The theme preview: the app's own components ({@link ThemePreviewSample}, sample data only) shown in the theme being
 * edited, while the rest of the app stays in the theme in use.
 * <p>
 * The components sit in a {@link JLayer}, which every repaint of theirs goes through ({@code isPaintingOrigin}), so the
 * layer paints them in the draft's palette and puts the app's back after ({@link ActiveTheme#paintIn}). They took the
 * draft's other colours when they were built. The layer's glass pane keeps the mouse: the sample is shown, not used.
 * <p>
 * A click reports the colour role that painted the pixel under it - a frame's line, a tab's underline, a glyph - read
 * from the role map ({@link ThemePreviewSample#roleMap}), not from the component under the pointer. The map is the same
 * sample at the same size, so a point means the same part on both. Pointing at a part dims everything not painted in
 * the same role, and pointing at a swatch hides everything not painted in its colour.
 * <p>
 * Building the sample takes some tens of milliseconds on the event thread. A burst of changes builds it once, for the
 * latest draft.
 */
final class ThemePreviewPane extends JComponent {

    private static final Logger log = LogManager.getLogger(ThemePreviewPane.class);

    private static final Dimension PLACEHOLDER_SIZE = new Dimension(900, 660);
    /**
     * How far from the pointer, in screen pixels before scaling, a part still counts as pointed at
     * ({@link RoleMap#roleAt(int, int, int)}). WHY 5: wide enough to land on a glyph from the gap beside it, narrow
     * enough that the fill of a button stays reachable between its frame and its text.
     */
    private static final int POINTER_REACH = 5;

    private final Language language;
    private final Consumer<ThemeRole> onRolePicked;
    private final DraftLayer layerUi = new DraftLayer();

    /** The sample in its layer, once built; null before, and after a build failed. */
    private JLayer<JComponent> layer;
    private RoleMap roleMap;
    /** The screen scale {@link #roleMap} was drawn at. */
    private double roleMapScale;
    private ColorVisionSimulation simulation = ColorVisionSimulation.NORMAL;
    /** The sample as {@link #simulation} sees it, made whenever either changes; null for normal vision. */
    private BufferedImage simulated;
    private BufferedImage highlight;
    /**
     * While a swatch whose roles the preview cannot show is pointed at, what the preview says instead - naming those
     * parts, since there is nothing to point at - or null.
     */
    private String notShown;
    private ColorTheme wanted;
    /** The theme the sample was built in, and so is painted in. */
    private ColorTheme built;
    private boolean buildQueued;
    private String message;

    /**
     * @param language     the app's language, for the sample's text
     * @param onRolePicked called on the event thread with the role a click landed on
     */
    ThemePreviewPane(Language language, Consumer<ThemeRole> onRolePicked) {
        this.language = language;
        this.onRolePicked = onRolePicked;
        setLayout(null);
        setOpaque(true);
        addHierarchyListener(e -> {
            if ((e.getChangeFlags() & HierarchyEvent.SHOWING_CHANGED) != 0) buildIfDue();
        });
    }

    /** Shows the preview in {@code theme}, once the changes in progress settle. */
    void show(ColorTheme theme) {
        wanted = theme;
        buildIfDue();
    }

    /**
     * Dims everything but the parts painted in one of {@code roles}, or clears that for an empty collection.
     * Surfaces - backgrounds - are left out ({@link RoleMap#isSurface}): spotlighting one would dim every widget on
     * it. Pointing at a background therefore dims nothing, and the hand cursor alone says it can be changed.
     */
    void highlight(Collection<ThemeRole> roles) {
        List<ThemeRole> parts = roleMap == null ? List.of()
                : roles.stream().filter(role -> !roleMap.isSurface(role)).toList();
        highlight = parts.isEmpty() ? null : roleMap.spotlight(parts, HudPalette.HUD_COLOR_ROLE_MODAL_SCRIM);
        notShown = null;
        repaint();
    }

    /**
     * Hides everything but the parts painted in one of {@code roles}, backgrounds included, for a swatch: the
     * commander pointing at a colour asks what it paints, and a dimmed rest left thin parts hard to find. When the
     * preview shows none of them, it names them instead ({@code themes.part.<wireName>}): the one place a part gets
     * a name, because it is the one place the commander has no picture to find it by.
     *
     * @param color the colour those roles share, so the cover stands off it
     */
    void isolate(Collection<ThemeRole> roles, Color color) {
        if (roleMap == null) return;
        boolean shown = roles.stream().anyMatch(roleMap::paints);
        notShown = shown ? null : getText("themes.preview.notShown", roles.stream()
                .map(role -> getText("themes.part." + role.wireName()))
                .collect(Collectors.joining(", ")));
        highlight = shown ? roleMap.isolate(roles, color) : null;
        repaint();
    }

    /** Shows the preview as a kind of colour vision sees it. The role map and clicks are unaffected. */
    void simulate(ColorVisionSimulation vision) {
        simulation = vision;
        simulate();
        repaint();
    }

    /**
     * WHY only while showing: the Commander screen builds every tab at startup, and building the sample then would
     * slow every start for a tab the commander may never open. The screen's scale is known only once the pane is on
     * one, too. WHY later: a burst of changes - an import, a revert - then builds once, for the last of them.
     */
    private void buildIfDue() {
        if (buildQueued || !isShowing() || wanted == null || wanted == built) return;
        buildQueued = true;
        SwingUtilities.invokeLater(this::build);
    }

    private void build() {
        buildQueued = false;
        if (!isShowing() || wanted == null || wanted == built) return;
        ColorTheme theme = wanted;
        built = theme;
        try {
            showSample(ThemePreviewSample.build(theme, language));
            // WHY now: the role map and a simulated picture are drawn from the sample as Swing lays it out in the window.
            validate();
            double scale = scale();
            if (roleMap == null || roleMapScale != scale) {
                roleMap = drawRoleMap(scale);
                roleMapScale = scale;
            }
            simulate();
            message = null;
        } catch (RuntimeException e) {
            log.error("Could not draw the colour theme preview", e);
            removeSample();
            simulated = null;
            message = getText("themes.preview.failed");
        }
        highlight = null;
        notShown = null;
        revalidate();
        repaint();
    }

    private void showSample(JComponent sample) {
        if (layer == null) {
            layer = new JLayer<>(sample, layerUi);
            installMouse(layer.getGlassPane());
            add(layer);
        } else {
            layer.setView(sample);
        }
        layer.setBounds(new Rectangle(new Point(0, 0), layer.getPreferredSize()));
    }

    /**
     * Draws the role map from a sample put in the window beside the one shown, hidden and at the same place, so Swing
     * sets both up and lays both out alike ({@link ThemePreviewSample#buildRoleMapSample}). Taken out again after.
     */
    private RoleMap drawRoleMap(double scale) {
        JComponent codes = ThemePreviewSample.buildRoleMapSample(language);
        codes.setVisible(false);
        add(codes);
        try {
            codes.setBounds(layer.getBounds());
            validate();
            return ThemePreviewSample.roleMap(codes, scale);
        } finally {
            remove(codes);
        }
    }

    private void removeSample() {
        if (layer == null) return;
        remove(layer);
        layer = null;
    }

    @Override
    public Dimension getPreferredSize() {
        return layer == null ? PLACEHOLDER_SIZE : layer.getPreferredSize();
    }

    /**
     * WHY pinned at its preferred size, whatever room the pane is given: the role map was drawn at that size, and a
     * sample stretched wider would put its parts where the map has others.
     */
    @Override
    public void doLayout() {
        for (Component child : getComponents()) child.setBounds(new Rectangle(new Point(0, 0), child.getPreferredSize()));
    }

    @Override
    protected void paintComponent(Graphics g) {
        g.setColor(HudPalette.HUD_COLOR_ROLE_APPLICATION_BACKGROUND);
        g.fillRect(0, 0, getWidth(), getHeight());
        if (layer == null) paintMessage(g);
    }

    /**
     * The sample as {@link #simulation} sees it: drawn onto an image in the draft, every pixel then simulated. WHY made
     * here and not as the layer paints: a picture cannot be drawn while Swing paints ({@link ThemePreviewSample#picture}).
     */
    private void simulate() {
        simulated = null;
        if (simulation == ColorVisionSimulation.NORMAL || layer == null) return;
        double scale = roleMapScale > 0 ? roleMapScale : 1.0;
        BufferedImage[] picture = new BufferedImage[1];
        ActiveTheme.paintIn(built, () -> picture[0] = ThemePreviewSample.picture(layer.getView(), scale));
        simulated = simulation.apply(picture[0]);
    }

    private void installMouse(Component glass) {
        MouseAdapter mouse = new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (SwingUtilities.isLeftMouseButton(e)) roleAt(e).ifPresent(onRolePicked);
            }

            @Override
            public void mouseMoved(MouseEvent e) {
                Optional<ThemeRole> role = roleAt(e);
                glass.setCursor(Cursor.getPredefinedCursor(role.isPresent() ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
                highlight(role.map(List::of).orElse(List.of()));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                highlight(List.of());
            }
        };
        glass.addMouseListener(mouse);
        glass.addMouseMotionListener(mouse);
        // WHY: Swing gives a wheel event to the innermost pane that scrolls, and the sample's table and chat are in
        // scroll panes of their own. The wheel over the preview scrolls the preview, as everywhere else.
        glass.addMouseWheelListener(e -> {
            Component scroll = SwingUtilities.getAncestorOfClass(JScrollPane.class, this);
            if (scroll != null) scroll.dispatchEvent(SwingUtilities.convertMouseEvent(glass, e, scroll));
        });
        glass.setVisible(true);
    }

    private Optional<ThemeRole> roleAt(MouseEvent e) {
        if (roleMap == null || layer == null) return Optional.empty();
        return roleMap.roleAt((int) (e.getX() * roleMapScale), (int) (e.getY() * roleMapScale),
                (int) Math.round(POINTER_REACH * roleMapScale));
    }

    private double scale() {
        GraphicsConfiguration screen = getGraphicsConfiguration();
        return screen == null ? 1.0 : screen.getDefaultTransform().getScaleX();
    }

    private void paintMessage(Graphics g) {
        if (message == null) return;
        smoothText(g);
        g.setColor(HudPalette.HUD_COLOR_ROLE_SECONDARY_TEXT);
        FontMetrics metrics = g.getFontMetrics();
        g.drawString(message, HudPalette.HUD_GAP * 2, HudPalette.HUD_GAP * 2 + metrics.getAscent());
    }

    /**
     * Text drawn straight onto the pane, as the app's widgets draw theirs: with the anti-aliasing
     * {@code HudLookAndFeel} chose for this desktop. A bare {@code drawString} gets none and looks jagged.
     */
    private static void smoothText(Graphics g) {
        Object hint = UIManager.get(RenderingHints.KEY_TEXT_ANTIALIASING);
        ((Graphics2D) g).setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                hint != null ? hint : RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
    }

    /**
     * Paints the sample in the draft, then the pointing overlay over it. Every repaint of a sample component comes
     * through here, so none of them paints in the app's own palette.
     */
    private final class DraftLayer extends LayerUI<JComponent> {
        @Override
        public void paint(Graphics g, JComponent c) {
            if (notShown != null) {
                paintNotShown(g, c);
                return;
            }
            if (simulated == null) {
                ActiveTheme.paintIn(built, () -> super.paint(g, c));
            } else {
                g.drawImage(simulated, 0, 0, c.getWidth(), c.getHeight(), null);
            }
            if (highlight != null) g.drawImage(highlight, 0, 0, c.getWidth(), c.getHeight(), null);
        }

        private void paintNotShown(Graphics g, JComponent c) {
            g.setColor(HudPalette.HUD_COLOR_ROLE_APPLICATION_BACKGROUND);
            g.fillRect(0, 0, c.getWidth(), c.getHeight());
            smoothText(g);
            g.setColor(HudPalette.HUD_COLOR_ROLE_SECONDARY_TEXT);
            FontMetrics metrics = g.getFontMetrics();
            g.drawString(notShown, Math.max(0, (c.getWidth() - metrics.stringWidth(notShown)) / 2), c.getHeight() / 2);
        }
    }
}
