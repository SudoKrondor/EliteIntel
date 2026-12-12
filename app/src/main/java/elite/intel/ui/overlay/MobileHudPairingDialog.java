package elite.intel.ui.overlay;

import elite.intel.ui.widget.HudDialog;
import elite.intel.mobilehud.MobileHudServer;
import elite.intel.ui.theme.AppTheme;
import elite.intel.ui.theme.HudPalette;
import elite.intel.ui.widget.HudModalSpec;
import io.nayuki.qrcodegen.QrCode;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.util.Optional;

import static elite.intel.ui.i18n.MultiLingualTextProvider.getText;

/**
 * Shows the QR code a phone scans to pair. The code inside it works once, and only while this dialog is open: closing
 * it withdraws the code. After a phone pairs, a new code is shown at once, so a second phone can pair without the
 * dialog being opened again.
 */
final class MobileHudPairingDialog extends HudDialog {

    private static final int REFRESH_MS = 1000;
    /**
     * Big enough for a phone camera at arm's length from a monitor.
     */
    private static final int QR_PIXELS = 280;
    /**
     * The blank margin a QR code needs around it, in modules. The standard asks for four.
     */
    private static final int QUIET_ZONE = 4;
    /**
     * The settings dialog's width, which the notes are wrapped to.
     */
    private static final int DIALOG_WIDTH = 560;

    private final MobileHudServer server;
    private final JLabel qr = new JLabel();
    private final JLabel code = AppTheme.hudReadoutLabel("");
    private final JTextArea status = HudOverlaySettingsDialog.wrappedNote("");
    private final Timer refresh = new Timer(REFRESH_MS, e -> watchForPairing());
    private int pairedBefore;
    private long shownRevision;

    private MobileHudPairingDialog(Window owner, MobileHudServer server) {
        super(owner, getText("overlay.mobile.pair.title"), ModalityType.APPLICATION_MODAL);
        this.server = server;
        setUndecorated(true);
        setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        buildUi();
        pairedBefore = server.devices().size();
        shownRevision = server.state().devicesRevision();
        showNewCode();
        pack();
        setSize(DIALOG_WIDTH, getHeight());
        setLocationRelativeTo(owner);
        refresh.start();
    }

    static void open(Window owner, MobileHudServer server) {
        new MobileHudPairingDialog(owner, server).setVisible(true);
    }

    private void buildUi() {
        JButton close = AppTheme.makeButtonSubtle(getText("button.close"));
        close.addActionListener(e -> dispose());

        JPanel body = AppTheme.transparentPanel(new BorderLayout(0, HudPalette.HUD_GAP));
        body.add(HudOverlaySettingsDialog.wrappedNote(getText("overlay.mobile.pair.instructions")),
                BorderLayout.NORTH);
        qr.setHorizontalAlignment(SwingConstants.CENTER);
        body.add(qr, BorderLayout.CENTER);
        JPanel south = AppTheme.transparentPanel(new BorderLayout(0, HudPalette.HUD_GAP_TIGHT));
        code.setHorizontalAlignment(SwingConstants.CENTER);
        south.add(code, BorderLayout.NORTH);
        south.add(status, BorderLayout.CENTER);
        body.add(south, BorderLayout.SOUTH);

        HudModalSpec spec = HudModalSpec.builder()
                .title(getText("overlay.mobile.pair.title"))
                .onClose(this::dispose)
                .body(body)
                .dismiss(close)
                .build();
        setContentPane(AppTheme.hudModalScaffold(spec));
        getRootPane().registerKeyboardAction(e -> dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
        getRootPane().setDefaultButton(close);
    }

    private void showNewCode() {
        Optional<MobileHudServer.PairingOffer> offer = server.beginPairing();
        if (offer.isEmpty()) {
            qr.setIcon(null);
            code.setText("");
            setStatus(getText("overlay.mobile.pair.unavailable"));
            return;
        }
        qr.setIcon(new ImageIcon(render(offer.get().uri())));
        code.setText(getText("overlay.mobile.pair.code", offer.get().code()));
        if (status.getText().isEmpty()) setStatus(getText("overlay.mobile.pair.waiting"));
    }

    private void setStatus(String text) {
        int before = status.getPreferredSize().height;
        MobileHudSection.setNote(status, text);
        if (isDisplayable() && status.getPreferredSize().height != before) {
            pack();
            setSize(DIALOG_WIDTH, getHeight());
        }
    }

    /**
     * A phone paired when the list grew: say which, and offer a fresh code for the next phone.
     */
    private void watchForPairing() {
        long revision = server.state().devicesRevision();
        if (revision == shownRevision) return;
        shownRevision = revision;
        var devices = server.devices();
        if (devices.size() <= pairedBefore) {
            // A phone was forgotten or connected, not paired. Keep the count honest for the next one.
            pairedBefore = devices.size();
            return;
        }
        pairedBefore = devices.size();
        setStatus(getText("overlay.mobile.pair.done", devices.getLast().name()));
        showNewCode();
    }

    /**
     * Dark modules on white, as every scanner expects, with the quiet zone around them, scaled by whole pixels so
     * no module blurs.
     */
    static BufferedImage render(String text) {
        QrCode code = QrCode.encodeText(text, QrCode.Ecc.MEDIUM);
        int modules = code.size + 2 * QUIET_ZONE;
        int scale = Math.max(1, QR_PIXELS / modules);
        BufferedImage image = new BufferedImage(modules * scale, modules * scale, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        try {
            g.setColor(Color.WHITE);
            g.fillRect(0, 0, image.getWidth(), image.getHeight());
            g.setColor(Color.BLACK);
            for (int y = 0; y < code.size; y++) {
                for (int x = 0; x < code.size; x++) {
                    if (code.getModule(x, y)) {
                        g.fillRect((x + QUIET_ZONE) * scale, (y + QUIET_ZONE) * scale, scale, scale);
                    }
                }
            }
        } finally {
            g.dispose();
        }
        return image;
    }

    @Override
    public void dispose() {
        refresh.stop();
        server.endPairing();
        super.dispose();
    }
}
