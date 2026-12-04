package elite.intel.setup;

/**
 * The screens of the first-run setup wizard, in the order they are shown (docs/FIRST_RUN_WIZARD.md, <em>The
 * screens</em>). The name is what {@code first_run_wizard.step} stores, so a constant is never renamed.
 */
public enum FirstRunStep {
    LANGUAGE,
    GAME,
    GAME_FILES,
    MICROPHONE,
    AI,
    CONTROLS,
    READY;

    public boolean isFirst() {
        return ordinal() == 0;
    }

    public boolean isLast() {
        return ordinal() == values().length - 1;
    }

    /** @throws IllegalStateException on the last screen, which has nothing after it */
    public FirstRunStep next() {
        if (isLast()) throw new IllegalStateException(this + " is the last screen");
        return values()[ordinal() + 1];
    }

    /** @throws IllegalStateException on the first screen, which has nothing before it */
    public FirstRunStep previous() {
        if (isFirst()) throw new IllegalStateException(this + " is the first screen");
        return values()[ordinal() - 1];
    }
}
