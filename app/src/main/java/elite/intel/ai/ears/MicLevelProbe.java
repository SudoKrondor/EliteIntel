package elite.intel.ai.ears;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.DataLine;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.Mixer;
import javax.sound.sampled.TargetDataLine;
import java.util.function.DoubleConsumer;

/**
 * Reads one microphone's level while the speech service is not running: the first-run setup wizard's meter
 * (docs/FIRST_RUN_WIZARD.md, screen 4). It holds the device's capture line until {@link #close()}, so it is closed
 * before anything else opens the device, a calibration among them.
 */
public final class MicLevelProbe implements AutoCloseable {

    private final TargetDataLine line;
    private final Thread reader;

    private MicLevelProbe(TargetDataLine line, AudioFormat format, int bufferSize, DoubleConsumer onLevel) {
        this.line = line;
        this.reader = Thread.ofPlatform().name("MicLevelProbe").daemon()
                .start(() -> read(line, format, bufferSize, onLevel));
    }

    /**
     * Opens {@code device} and starts reporting its level.
     *
     * @param device  the microphone, or {@code null} for the system default
     * @param onLevel the RMS of each ~100 ms frame in 16-bit sample units, called on the probe's own thread
     * @throws LineUnavailableException when the device cannot be opened
     * @throws RuntimeException         when the device offers no capture format the app can read
     */
    public static MicLevelProbe open(Mixer.Info device, DoubleConsumer onLevel) throws LineUnavailableException {
        AudioFormatDetector.Format format = AudioFormatDetector.detectSupportedFormat(device);
        AudioFormat capture = format.getCaptureFormat();
        TargetDataLine line = AudioDeviceEnumerator.openInputLine(new DataLine.Info(TargetDataLine.class, capture), device);
        line.open(capture, format.getBufferSize());
        line.start();
        return new MicLevelProbe(line, capture, format.getBufferSize(), onLevel);
    }

    /**
     * Silence, not a quiet room: what a muted microphone, or one the operating system will not let the app use,
     * delivers. The same rule the support bundle reports by.
     */
    public static boolean isSilence(double rms) {
        return rms < MicDiagnosticsReport.SILENCE_RMS;
    }

    @Override
    public void close() {
        reader.interrupt();
        line.stop();
        // WHY: closing the line is what ends a read that is waiting for the next frame.
        line.close();
    }

    private static void read(TargetDataLine line, AudioFormat format, int bufferSize, DoubleConsumer onLevel) {
        byte[] buffer = new byte[bufferSize];
        while (!Thread.currentThread().isInterrupted() && line.isOpen()) {
            int read = line.read(buffer, 0, buffer.length);
            if (read <= 0) continue;
            byte[] mono = AudioFormatDetector.toPCM16Mono(buffer, read, format);
            onLevel.accept(AudioCalibrator.calculateRMS(mono, mono.length));
        }
    }
}
