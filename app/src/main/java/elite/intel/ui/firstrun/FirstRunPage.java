package elite.intel.ui.firstrun;

/**
 * A screen of the first-run setup wizard. Next is enabled only while the screen is {@link #complete()}: that is how a
 * screen holds the commander until what it needs is there (docs/FIRST_RUN_WIZARD.md, <em>Moving around</em>).
 */
interface FirstRunPage {

    boolean complete();

    /**
     * Whether the screen has work running that must end on it, so Back is disabled as well as Next. Most screens never
     * are: what they run in the background is only looked at again if they are still showing.
     */
    default boolean busy() {
        return false;
    }

    /** What a screen may ask of the wizard around it. On the EDT. */
    interface Wizard {

        /** The screen's {@link #complete()} or {@link #busy()} may have changed: Next and Back follow them. */
        void completionChanged();

        /** Moves on as Next would, for a screen that notices by itself it is done. */
        void next();

        /** Quits the app at once, without asking: the screen's own button said so. The screen reached is kept. */
        void quitNow();
    }
}
