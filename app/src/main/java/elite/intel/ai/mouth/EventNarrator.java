package elite.intel.ai.mouth;

import elite.intel.ai.mouth.subscribers.events.AiVoxResponseEvent;
import elite.intel.ai.mouth.subscribers.events.MissionCriticalAnnouncementEvent;
import elite.intel.crew.CrewStation;
import elite.intel.eventbus.GameEventBus;

/**
 * Single owner of deterministic game-event narration voice. Journal/status subscribers report what
 * happened through this seam instead of publishing {@code AiVoxResponseEvent}/{@code
 * MissionCriticalAnnouncementEvent} directly, so all functional callouts share one entry point.
 *
 * <p>These are functional and safety-critical callouts (fuel/oxygen/hull warnings, ship proximity,
 * target scan, pirate alert, cargo-scan detected, kill confirmation, crime alert, etc.) that the
 * commander needs in every mode - so they narrate <strong>regardless of VEGA</strong>. The
 * VEGA consciousness does not re-speak them: every event whose voice is owned here is classified
 * {@link elite.intel.gameapi.journal.events.BaseEvent.Importance#NORMAL}, which keeps it in memory but
 * off the consciousness's spoken channel, so there is no double narration.
 *
 * <p>A subscriber's state-processing (writing {@code PlayerSession} / DB managers) is unaffected - only
 * its spoken output flows through here. System/diagnostic speech (journal read errors, etc.) is NOT routed
 * through here and keeps its own path.
 *
 * <p>An announcement the commander can switch off reaches this class through
 * {@link elite.intel.announcements.Announcer}, which may have it reworded first. What is said here directly is always
 * said word for word: fuel, oxygen and health, refuel warnings, reminders, the neutron boost countdown.
 *
 * <p>Whether the commander wants to hear a callout is not decided here: a caller whose line has a switch on the
 * Announcements page asks {@link elite.intel.db.managers.AnnouncementManager#allows} first.
 */
public final class EventNarrator {

    private EventNarrator() {
    }

    /** Narrate a game event with the interruptible voice, in every mode, as VEGA. */
    public static void say(String text) {
        say(CrewStation.VEGA, text);
    }

    /**
     * Narrate a game event with the interruptible voice, in every mode, as {@code station}: in that officer's
     * voice while the ship's crew is on, in VEGA's otherwise (see docs/CREW_STATIONS.md).
     */
    public static void say(CrewStation station, String text) {
        GameEventBus.publish(new AiVoxResponseEvent(text, station));
    }

    /** Narrate a mission-critical game event with the non-interruptible voice, in every mode, as VEGA. */
    public static void critical(String text) {
        critical(CrewStation.VEGA, text);
    }

    /** Narrate a mission-critical game event with the non-interruptible voice, in every mode, as {@code station}. */
    public static void critical(CrewStation station, String text) {
        GameEventBus.publish(new MissionCriticalAnnouncementEvent(text, station));
    }
}
