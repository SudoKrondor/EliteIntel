package elite.intel.ai.ears;

/**
 * How a microphone calibration ({@link AudioCalibrator}) tells the commander what to do, and what it found that they
 * can fix. The main window speaks it ({@link #SPOKEN}); the first-run setup wizard, where nothing speaks, shows it on
 * screen (docs/FIRST_RUN_WIZARD.md, screen 4).
 * <p>
 * Called on the calibration's own thread.
 */
public interface CalibrationPrompts {

    /** What the commander does while one part of the calibration records. */
    enum Phase {
        STAY_QUIET,
        COUNT_TO_12
    }

    /** Something the calibration heard that the commander can put right. */
    enum Finding {
        /** The room is loud: calibration may be poor. */
        NOISY_ROOM,
        /** Speech barely rose above the room: the microphone is too quiet, or nothing was said. */
        MIC_TOO_QUIET
    }

    /** The spoken prompts, in VEGA's voice. */
    CalibrationPrompts SPOKEN = new SpokenCalibrationPrompts();

    /**
     * Tells the commander what to do now. Returns once they have taken it in: the recording for that phase starts
     * straight after, and must not catch the prompt itself.
     */
    void phase(Phase phase);

    /** Tells the commander what the calibration found. Returns at once. */
    void finding(Finding finding);
}
