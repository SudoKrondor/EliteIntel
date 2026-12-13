package elite.intel.ui.overlay;

import elite.intel.db.dao.MobileHudDao.Device;
import elite.intel.mobilehud.MobileHudServer;
import elite.intel.ui.theme.AppTheme;
import elite.intel.ui.theme.HudForms;
import elite.intel.ui.theme.HudPalette;
import elite.intel.util.BrowserUtil;
import elite.intel.util.OsDetector;

import javax.swing.*;
import java.awt.*;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Set;

import static elite.intel.ui.i18n.MultiLingualTextProvider.getText;

/**
 * The Mobile App rows of the overlay settings dialog: the switch, what the phone link can see, a way to pair a phone,
 * where to get the phone app, and the paired phones with a way to forget each one. See {@code docs/MOBILE_HUD.md}.
 * <p>
 * It reads the server's state once a second while the dialog is open, so a phone that pairs or connects shows up
 * without the commander doing anything.
 */
final class MobileHudSection {

    private static final int REFRESH_MS = 1000;
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm");
    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final Window owner;
    private final Runnable refit;
    private final MobileHudServer server = MobileHudServer.getInstance();

    private JCheckBox toggle;
    private JTextArea firewallNote;
    private JTextArea statusNote;
    private JButton pairButton;
    private Component pairGap;
    private JPanel buttons;
    private JPanel devicesPanel;
    private final Timer refresh = new Timer(REFRESH_MS, e -> showState(true));

    private long shownRevision = Long.MIN_VALUE;
    /**
     * True while the switch is being applied off the Swing thread, so it cannot be clicked again meanwhile.
     */
    private boolean switching;

    /**
     * @param refit run when the section's height changed, so the dialog can fit it
     */
    MobileHudSection(Window owner, Runnable refit) {
        this.owner = owner;
        this.refit = refit;
    }

    void addTo(JPanel root, GridBagConstraints gbc) {
        toggle = AppTheme.makeCheckBox(getText("overlay.settings.mobile.enable"), server.isEnabled());
        toggle.setToolTipText(getText("overlay.settings.mobile.enable.tooltip"));
        toggle.addActionListener(e -> setEnabled(toggle.isSelected()));
        gbc.gridy++;
        HudForms.addLabel(root, getText("overlay.settings.mobile"), gbc);
        HudForms.addField(root, toggle, gbc, 1, 1.0);

        // WHY only on Windows, and only while off: it is said once, before the moment Windows asks, so a commander
        // who clicks Cancel on the prompt knew what it was for.
        firewallNote = HudOverlaySettingsDialog.wrappedNote(getText("overlay.settings.mobile.firewall"));
        gbc.gridy++;
        HudForms.addSpanComponent(root, firewallNote, gbc);

        statusNote = HudOverlaySettingsDialog.wrappedNote("");
        gbc.gridy++;
        HudForms.addSpanComponent(root, statusNote, gbc);

        pairButton = AppTheme.makeButtonSubtle(getText("overlay.settings.mobile.pair"));
        pairButton.setToolTipText(getText("overlay.settings.mobile.pair.tooltip"));
        pairButton.addActionListener(e -> MobileHudPairingDialog.open(owner, server));
        // WHY the website and not the store: until Google Play lets the app out of its closed test, getting it
        // means joining the tester group first. The page says whichever is true today, with no update here.
        JButton getApp = AppTheme.makeButtonSubtle(getText("overlay.settings.mobile.getApp"));
        getApp.setToolTipText(getText("overlay.settings.mobile.getApp.tooltip"));
        getApp.addActionListener(e -> BrowserUtil.openUrl(getText("overlay.settings.mobile.getApp.url")));
        pairGap = Box.createHorizontalStrut(HudPalette.HUD_GAP);
        buttons = AppTheme.transparentPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        buttons.add(pairButton);
        buttons.add(pairGap);
        buttons.add(getApp);
        gbc.gridy++;
        HudForms.addSpanComponent(root, buttons, gbc);

        devicesPanel = AppTheme.transparentPanel(new GridBagLayout());
        gbc.gridy++;
        HudForms.addSpanComponent(root, devicesPanel, gbc);

        showState(false);
        refresh.start();
    }

    void dispose() {
        refresh.stop();
    }

    private void setEnabled(boolean on) {
        switching = true;
        toggle.setEnabled(false);
        // Off the Swing thread: turning off waits for the socket to close, turning on may make a certificate.
        Thread.ofVirtual().name("mobile-hud-switch").start(() -> {
            try {
                server.setEnabled(on);
            } finally {
                SwingUtilities.invokeLater(() -> {
                    switching = false;
                    showState(true);
                });
            }
        });
    }

    /**
     * @param refit whether to fit the dialog to a change of height; false while the dialog is still being built
     */
    private void showState(boolean refit) {
        MobileHudServer.State state = server.state();
        boolean on = state.enabled();
        int heightBefore = sectionHeight();

        if (!switching) {
            toggle.setEnabled(true);
            toggle.setSelected(on);
        }
        firewallNote.setVisible(!on && OsDetector.getOs() == OsDetector.OS.WINDOWS);
        setNote(statusNote, on ? statusText(state) : "");
        statusNote.setVisible(on);
        pairButton.setVisible(on);
        pairGap.setVisible(on);
        pairButton.setEnabled(state.listening());

        if (state.devicesRevision() != shownRevision) {
            shownRevision = state.devicesRevision();
            showDevices(server.devices(), state.connectedDevices());
        }
        if (refit && sectionHeight() != heightBefore) this.refit.run();
    }

    private static String statusText(MobileHudServer.State state) {
        StringBuilder text = new StringBuilder();
        if (!state.servicesRunning()) {
            // WHY first: a problem left from the last start is not what stops a phone now.
            return getText("overlay.settings.mobile.status.servicesStopped");
        }
        if (state.problem() == MobileHudServer.Problem.PORT_IN_USE) {
            text.append(getText("overlay.settings.mobile.status.portInUse", String.valueOf(state.port())));
        } else if (state.problem() == MobileHudServer.Problem.FAILED) {
            text.append(getText("overlay.settings.mobile.status.failed"));
        } else if (!state.listening()) {
            text.append(getText("overlay.settings.mobile.status.starting"));
        } else if (state.addresses().isEmpty()) {
            text.append(getText("overlay.settings.mobile.status.noAddress", String.valueOf(state.port())));
        } else {
            text.append(getText("overlay.settings.mobile.status.listening", String.join(", ", state.addresses()),
                    String.valueOf(state.port())));
        }
        if (!state.connected().isEmpty()) {
            text.append(' ').append(getText("overlay.settings.mobile.status.connected",
                    String.join(", ", state.connected())));
        }
        state.refusal().ifPresent(refusal -> text.append(' ').append(getText("overlay.settings.mobile.status.refused",
                refusal.from(), when(refusal.at()), getText(refusalKey(refusal.code())))));
        if (!state.publicNetworks().isEmpty()) {
            text.append(' ').append(getText("overlay.settings.mobile.status.publicNetwork",
                    String.join(", ", state.publicNetworks())));
        }
        return text.toString();
    }

    private static String refusalKey(int code) {
        return switch (code) {
            case MobileHudServer.CLOSE_UNKNOWN_TOKEN -> "overlay.settings.mobile.refused.unknownToken";
            case MobileHudServer.CLOSE_PAIRING_EXPIRED -> "overlay.settings.mobile.refused.pairingExpired";
            case MobileHudServer.CLOSE_VERSION -> "overlay.settings.mobile.refused.version";
            default -> "overlay.settings.mobile.refused.badMessage";
        };
    }

    private void showDevices(List<Device> devices, Set<String> connected) {
        devicesPanel.removeAll();
        GridBagConstraints gbc = HudForms.baseGbc();
        gbc.insets = new Insets(0, 0, HudPalette.HUD_GAP_TIGHT, HudPalette.HUD_GAP);
        if (devices.isEmpty()) {
            devicesPanel.add(AppTheme.hudReadoutLabel(getText("overlay.settings.mobile.devices.none")), gbc);
        }
        for (Device device : devices) {
            gbc.gridx = 0;
            gbc.weightx = 0;
            gbc.fill = GridBagConstraints.NONE;
            devicesPanel.add(AppTheme.hudReadoutValue(device.name(), HudPalette.HUD_COLOR_ROLE_PRIMARY_TEXT), gbc);

            gbc.gridx = 1;
            gbc.weightx = 1.0;
            gbc.fill = GridBagConstraints.HORIZONTAL;
            devicesPanel.add(AppTheme.hudReadoutLabel(seen(device, connected)), gbc);

            JButton forget = AppTheme.makeButtonSubtle(getText("overlay.settings.mobile.forget"));
            forget.setToolTipText(getText("overlay.settings.mobile.forget.tooltip"));
            forget.addActionListener(e -> {
                server.forget(device);
                showState(true);
            });
            gbc.gridx = 2;
            gbc.weightx = 0;
            gbc.fill = GridBagConstraints.NONE;
            devicesPanel.add(forget, gbc);
            gbc.gridy++;
        }
        devicesPanel.revalidate();
        devicesPanel.repaint();
    }

    private static String seen(Device device, Set<String> connected) {
        if (connected.contains(device.tokenHash())) return getText("overlay.settings.mobile.device.connected");
        if (device.lastSeen() <= 0) return getText("overlay.settings.mobile.device.never");
        return getText("overlay.settings.mobile.device.lastSeen", when(device.lastSeen()));
    }

    private static String when(long epochMillis) {
        LocalDateTime at = LocalDateTime.ofInstant(Instant.ofEpochMilli(epochMillis), ZoneId.systemDefault());
        return at.toLocalDate().equals(LocalDate.now()) ? TIME.format(at) : DATE_TIME.format(at);
    }

    /**
     * Changes a wrapped note's text and the height it asks for, which {@link HudOverlaySettingsDialog#wrappedNote}
     * fixed for the text it was made with.
     */
    static void setNote(JTextArea note, String text) {
        if (text.equals(note.getText())) return;
        note.setText(text);
        note.setSize(HudOverlaySettingsDialog.HINT_TEXT_WIDTH, Short.MAX_VALUE);
        note.setPreferredSize(null);
        note.setPreferredSize(new Dimension(HudOverlaySettingsDialog.HINT_TEXT_WIDTH, note.getPreferredSize().height));
    }

    private int sectionHeight() {
        return (statusNote.isVisible() ? statusNote.getPreferredSize().height : 0)
                + (firewallNote.isVisible() ? firewallNote.getPreferredSize().height : 0)
                + buttons.getPreferredSize().height
                + devicesPanel.getPreferredSize().height;
    }
}
