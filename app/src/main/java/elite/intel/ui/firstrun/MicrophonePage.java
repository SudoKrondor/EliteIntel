package elite.intel.ui.firstrun;

import elite.intel.ai.ears.AudioCalibrationException;
import elite.intel.ai.ears.AudioCalibrator;
import elite.intel.ai.ears.AudioDeviceEnumerator;
import elite.intel.ai.ears.AudioFormatDetector;
import elite.intel.ai.ears.CalibrationPrompts;
import elite.intel.ai.ears.MicLevelProbe;
import elite.intel.session.SystemSession;
import elite.intel.ui.theme.AppTheme;
import elite.intel.ui.theme.HudPalette;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.Mixer;
import javax.swing.*;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

import static elite.intel.ui.i18n.MultiLingualTextProvider.getText;

/**
 * Screen 4 (docs/FIRST_RUN_WIZARD.md): the microphone, a hard stop. With none at all, the commander can plug one in
 * and check again, or quit.
 * <p>
 * Otherwise the screen lists them, the system's usual one first, and shows the chosen one's level live
 * ({@link MicLevelProbe}): one device at a time, because some systems will not open several at once. A device that
 * stays digitally silent - a mute switch, or an operating system that will not let the app have it - is named as
 * such. <em>Test my microphone</em> calibrates the chosen device, with its prompts on screen rather than spoken
 * ({@link CalibrationPrompts}); Next waits for a calibration of the chosen device.
 */
final class MicrophonePage extends JPanel implements FirstRunPage {

    private static final Logger log = LogManager.getLogger(MicrophonePage.class);
    /** How long a device must stay silent before the screen says so: long enough for a first word. */
    private static final long SILENT_AFTER_MS = 6_000;
    /** How long a prompt stays up before its recording starts, so the commander has read it. */
    private static final long READ_THE_PROMPT_MS = 1_500;

    /** What a calibration came to. */
    enum Outcome { READY, NOISY_ROOM, TOO_QUIET, FAILED }

    private final Wizard wizard;
    private final SystemSession session = SystemSession.getInstance();
    private final LevelBar levelBar = new LevelBar();
    private final Timer silenceCheck = new Timer(500, e -> checkForSilence());
    private List<Mixer.Info> devices;
    private Mixer.Info chosen;
    private MicLevelProbe probe;
    /** Bumped on every change of device, so a probe that opens after the commander moved on is closed at once. */
    private int probeGeneration;
    private long listeningSince;
    private volatile boolean heardSomething;
    private boolean calibrated;
    private boolean calibrating;
    private Outcome outcome;
    private String problem;
    private JComponent silentNote;

    MicrophonePage(Wizard wizard) {
        this.wizard = wizard;
        PageParts.stack(this);
        this.calibrated = AudioCalibrator.isCalibrated(session.getRmsThresholdHigh());
        findDevices();
    }

    @Override
    public boolean complete() {
        return calibrated && !calibrating;
    }

    /** A calibration holds the microphone and writes its thresholds when it ends: the screen is not left meanwhile. */
    @Override
    public boolean busy() {
        return calibrating;
    }

    @Override
    public void addNotify() {
        super.addNotify();
        silenceCheck.start();
    }

    @Override
    public void removeNotify() {
        silenceCheck.stop();
        closeProbe();
        super.removeNotify();
    }

    private void findDevices() {
        removeAll();
        add(PageParts.text(getText("wizard.mic.searching")));
        revalidate();
        // WHY off the EDT: enumerating the system's audio devices can block.
        PageParts.inBackground("wizard-mic-devices", AudioDeviceEnumerator::getInputDevices, this::found);
    }

    private void found(List<Mixer.Info> found) {
        devices = found;
        if (devices.isEmpty()) {
            showNone();
            return;
        }
        String saved = session.getAudioInputDevice();
        // WHY by name: the stored setting is the device's name, and a device no longer plugged in is the default.
        chosen = devices.stream().filter(device -> device.getName().equals(saved)).findFirst().orElse(null);
        if (saved != null && chosen == null) {
            // WHY: a resume with the saved microphone unplugged. The default is a different device, and the stored
            // calibration was made on the one that is gone.
            session.setAudioInputDevice(null);
            forgetCalibration();
        }
        showDevices();
        listenTo(chosen);
    }

    private void showNone() {
        removeAll();
        add(PageParts.heading(getText("wizard.mic.none.title")));
        add(PageParts.gap());
        add(PageParts.text(getText("wizard.mic.none.text")));
        add(PageParts.gap());
        JButton again = AppTheme.makeButton(getText("wizard.mic.checkAgain"));
        again.addActionListener(e -> findDevices());
        JButton quit = AppTheme.makeButtonSubtle(getText("wizard.quit.confirm"));
        quit.addActionListener(e -> wizard.quitNow());
        add(PageParts.row(again, quit));
        revalidate();
        repaint();
    }

    private void showDevices() {
        removeAll();
        add(PageParts.heading(getText("wizard.mic.title")));
        add(PageParts.gap());
        add(PageParts.text(getText("wizard.mic.text")));
        add(PageParts.gap());
        add(deviceList());
        add(PageParts.gap());
        add(levelBar);
        silentNote = PageParts.note(getText("wizard.mic.silent"));
        silentNote.setVisible(false);
        add(silentNote);
        if (problem != null) add(PageParts.note(problem));
        add(PageParts.gap());
        JButton test = AppTheme.makeButton(getText(outcome == null ? "wizard.mic.test" : "wizard.mic.testAgain"));
        test.addActionListener(e -> calibrate());
        add(PageParts.row(test));
        if (outcome != null) {
            add(PageParts.gap());
            add(outcomeLine());
        }
        revalidate();
        repaint();
    }

    private JComponent deviceList() {
        JPanel list = new JPanel();
        list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));
        list.setOpaque(false);
        ButtonGroup group = new ButtonGroup();
        list.add(choice(group, getText("wizard.mic.systemDefault"), null));
        for (Mixer.Info device : devices) list.add(choice(group, device.getName(), device));
        JScrollPane scroll = AppTheme.hudScrollPane(list);
        scroll.setAlignmentX(LEFT_ALIGNMENT);
        scroll.setPreferredSize(new java.awt.Dimension(FirstRunWizard.TEXT_WIDTH, 150));
        scroll.setMaximumSize(scroll.getPreferredSize());
        return scroll;
    }

    private JRadioButton choice(ButtonGroup group, String label, Mixer.Info device) {
        JRadioButton button = new JRadioButton(label, device == chosen);
        button.setOpaque(false);
        button.setForeground(HudPalette.HUD_COLOR_ROLE_PRIMARY_TEXT);
        button.setFont(button.getFont().deriveFont(HudPalette.HUD_FONT_MD));
        button.addActionListener(e -> choose(device));
        group.add(button);
        return button;
    }

    private JComponent outcomeLine() {
        return switch (outcome) {
            case READY -> PageParts.tick(getText("wizard.mic.ready"));
            case NOISY_ROOM -> PageParts.note(getText("wizard.mic.noisy"));
            case TOO_QUIET -> PageParts.note(getText("wizard.mic.tooQuiet"));
            case FAILED -> PageParts.note(getText("wizard.mic.failed"));
        };
    }

    private void choose(Mixer.Info device) {
        if (device == chosen) return;
        chosen = device;
        session.setAudioInputDevice(device == null ? null : device.getName());
        forgetCalibration();
        outcome = null;
        problem = null;
        showDevices();
        wizard.completionChanged();
        listenTo(device);
    }

    /**
     * WHY the stored thresholds and not only the flag: a calibration belongs to the device it was made on, and Next
     * reads the stored one when the screen is built again (Back and Next, or a resume). Left in place, another device's
     * would let the commander past untested, and a test that heard no speech would keep it
     * ({@code AudioCalibrator.keepsPreviousCalibration}).
     */
    private void forgetCalibration() {
        session.setRmsThresholdHigh(0.0);
        session.setRmsThresholdLow(0.0);
        calibrated = false;
    }

    // ------------------------------------------------------------------ the live level

    private void listenTo(Mixer.Info device) {
        closeProbe();
        int generation = ++probeGeneration;
        listeningSince = System.currentTimeMillis();
        heardSomething = false;
        PageParts.inBackground("wizard-mic-probe", () -> openProbe(device), opened -> probeOpened(generation, opened));
    }

    private MicLevelProbe openProbe(Mixer.Info device) {
        try {
            return MicLevelProbe.open(device, this::level);
        } catch (LineUnavailableException | RuntimeException e) {
            // WHY: a device that cannot be opened is the commander's to replace, not a fault - the screen asks them
            // to pick another, and the log keeps the reason.
            log.warn("First-run wizard could not open microphone {}", device == null ? "(default)" : device.getName(), e);
            return null;
        }
    }

    private void probeOpened(int generation, MicLevelProbe opened) {
        // WHY the generation first, whatever the outcome: a probe asked for before a device change or a calibration
        // speaks for nothing on screen now. Its failure above all - the calibration holding the device is the likely
        // cause - must not put the device list back over the calibration's prompt.
        if (generation != probeGeneration || !isDisplayable()) {
            if (opened != null) opened.close();
            return;
        }
        if (opened == null) {
            problem = getText("wizard.mic.cannotOpen");
            showDevices();
            return;
        }
        probe = opened;
    }

    /** On the probe's thread. */
    private void level(double rms) {
        if (!MicLevelProbe.isSilence(rms)) heardSomething = true;
        SwingUtilities.invokeLater(() -> levelBar.setLevel(rms));
    }

    private void checkForSilence() {
        if (silentNote == null || probe == null) return;
        boolean silent = !heardSomething && System.currentTimeMillis() - listeningSince > SILENT_AFTER_MS;
        if (silentNote.isVisible() != silent) {
            silentNote.setVisible(silent);
            revalidate();
        }
    }

    private void closeProbe() {
        if (probe == null) return;
        probe.close();
        probe = null;
    }

    // ------------------------------------------------------------------ calibration

    private void calibrate() {
        closeProbe();
        probeGeneration++;
        calibrating = true;
        outcome = null;
        // WHY at once, not when the calibration first prompts: the device list must go, so nothing can open the
        // microphone the calibration is about to hold.
        showPhase(CalibrationPrompts.Phase.STAY_QUIET);
        wizard.completionChanged();
        Mixer.Info device = chosen;
        PageParts.inBackground("wizard-mic-calibration", () -> calibrate(device), this::calibrated);
    }

    /** Off the EDT. */
    private Outcome calibrate(Mixer.Info device) {
        ScreenPrompts prompts = new ScreenPrompts();
        try {
            AudioCalibrator.calibrateRMS(AudioFormatDetector.detectSupportedFormat(device), device, prompts);
            return prompts.outcome();
        } catch (AudioCalibrationException e) {
            log.warn("First-run wizard calibration did not complete", e);
            return Outcome.FAILED;
        } catch (RuntimeException e) {
            // WHY broad: the calibration runs vendor audio code. Whatever it throws, the screen offers to try again
            // rather than hanging on a prompt, and the log keeps the cause.
            log.error("First-run wizard calibration failed", e);
            return Outcome.FAILED;
        }
    }

    private void calibrated(Outcome result) {
        calibrating = false;
        outcome = result;
        calibrated = result != Outcome.FAILED;
        showDevices();
        wizard.completionChanged();
        listenTo(chosen);
    }

    private void showPhase(CalibrationPrompts.Phase phase) {
        removeAll();
        add(PageParts.heading(getText(switch (phase) {
            case STAY_QUIET -> "wizard.mic.stayQuiet";
            case COUNT_TO_12 -> "wizard.mic.countTo12";
        })));
        revalidate();
        repaint();
    }

    /** The calibration's prompts as the screen's heading, and its findings kept for the outcome. */
    private final class ScreenPrompts implements CalibrationPrompts {
        private final Set<Finding> findings = EnumSet.noneOf(Finding.class);

        @Override
        public void phase(Phase phase) {
            SwingUtilities.invokeLater(() -> showPhase(phase));
            try {
                Thread.sleep(READ_THE_PROMPT_MS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }

        @Override
        public void finding(Finding finding) {
            findings.add(finding);
        }

        Outcome outcome() {
            return outcomeOf(findings);
        }
    }

    /**
     * What a finished calibration tells the commander. WHY too quiet before noisy: it is the one they can fix, and a
     * noisy room still works.
     */
    static Outcome outcomeOf(Set<CalibrationPrompts.Finding> findings) {
        if (findings.contains(CalibrationPrompts.Finding.MIC_TOO_QUIET)) return Outcome.TOO_QUIET;
        if (findings.contains(CalibrationPrompts.Finding.NOISY_ROOM)) return Outcome.NOISY_ROOM;
        return Outcome.READY;
    }
}
