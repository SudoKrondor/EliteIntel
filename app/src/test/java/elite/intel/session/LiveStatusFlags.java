package elite.intel.session;

import elite.intel.gameapi.gamestate.dtos.GameEvents;

/**
 * Sets the live {@link Status}'s flags for a test and puts the old ones back on {@link #close()}. Every command and
 * query needs the game in focus, so a test that reaches them through the live status (the reflex resolver, a
 * commander thought) must first put the commander in the game. The test JVM is headless, so the window focus itself
 * always reads as unknown, which counts as focused.
 */
public final class LiveStatusFlags implements AutoCloseable {

    private final long savedFlags;
    private final long savedFlags2;

    private LiveStatusFlags(long flags, long flags2) {
        GameEvents.StatusEvent status = Status.getInstance().getStatus();
        savedFlags = status.getFlags();
        savedFlags2 = status.getFlags2();
        set(flags, flags2);
    }

    /** The commander in a ship in deep space: in the game, with nothing else special going on. */
    public static LiveStatusFlags inGame() {
        long[] flags = StatusFlags.flagsForSituation(PlayerSituation.IN_SHIP_DEEP_SPACE);
        return new LiveStatusFlags(flags[0], flags[1]);
    }

    /** The game closed or at its main menu: no flag at all. */
    public static LiveStatusFlags notInGame() {
        return new LiveStatusFlags(0, 0);
    }

    private static void set(long flags, long flags2) {
        GameEvents.StatusEvent status = Status.getInstance().getStatus();
        status.setFlags(flags);
        status.setFlags2(flags2);
        Status.getInstance().setStatus(status);
    }

    @Override
    public void close() {
        set(savedFlags, savedFlags2);
    }
}
