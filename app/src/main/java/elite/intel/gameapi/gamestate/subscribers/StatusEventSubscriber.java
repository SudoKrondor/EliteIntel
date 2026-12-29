package elite.intel.gameapi.gamestate.subscribers;

import com.google.common.eventbus.Subscribe;
import elite.intel.ai.mouth.EventNarrator;
import elite.intel.announcements.Announcement;
import elite.intel.announcements.Announcer;
import elite.intel.crew.CrewStation;
import elite.intel.db.managers.AnnouncementManager;
import elite.intel.eventbus.GameEventBus;
import elite.intel.gameapi.gamestate.dtos.GameEvents;
import elite.intel.gameapi.gamestate.status_events.BeingInterdictedEvent;
import elite.intel.gameapi.gamestate.status_events.InGlideEvent;
import elite.intel.gameapi.gamestate.status_events.PlayerMovedEvent;
import elite.intel.session.Status;
import elite.intel.session.StatusFlags.GuiFocus;
import elite.intel.session.ui.PanelStateTracker;
import elite.intel.util.Ranks;

import static elite.intel.util.StringUtls.localizedEvent;

public class StatusEventSubscriber {

    private boolean lowFuelAnnounced = false;
    private boolean lowOxygenAnnounced = false;
    private boolean lowHealthAnnounced = false;
    private boolean glideAnnounced = false;
    private String lastAnnouncedLegalState = null;

    // Track previous GuiFocus to detect transitions, not just current state
    private GuiFocus previousGuiFocus = GuiFocus.NO_FOCUS;

    @Subscribe
    public void onStatusChangedEvent(GameEvents.StatusEvent event) {
        Status status = Status.getInstance();

        // --------------------------------------------------------------------------------------
        // GuiFocus transition - must run before setStatus() so we compare against the previous state.
        GuiFocus currentGuiFocus = GuiFocus.fromValue(event.getGuiFocus());
        if (currentGuiFocus != previousGuiFocus) {
            PanelStateTracker.getInstance().onGuiFocusChanged(currentGuiFocus);
            previousGuiFocus = currentGuiFocus;
        }

        // --------------------------------------------------------------------------------------
        // Legal state change alert - suppress Speeding (transient) and deduplicate against
        // the last state we actually announced so rapid oscillation doesn't repeat the alert.
        String legalState = event.getLegalState();
        if (legalState != null
                && !"Speeding".equalsIgnoreCase(legalState)
                && !"Clean".equalsIgnoreCase(legalState)
                && !legalState.equalsIgnoreCase(lastAnnouncedLegalState)) {
            if (AnnouncementManager.getInstance().allows(Announcement.CRIMES)) {
                // The template is localized; the state itself is a raw English journal value and needs translating too.
                Announcer.critical(CrewStation.TACTICAL, localizedEvent("event.status.legalStatus",
                        Ranks.getLocalizedLegalStatus(legalState)));
            }
            // Remembered even when it was not spoken, so turning crimes back on does not announce old news.
            lastAnnouncedLegalState = legalState;
        }

        status.setStatus(event);
        GameEventBus.publish(new PlayerMovedEvent(event.getLatitude(), event.getLongitude(), event.getPlanetRadius(), event.getAltitude()));

        // --------------------------------------------------------------------------------------
        //TODO: Can throw custom events. like BeingInterdictedEvent if(status.isBeingInterdicted()){ publish event...}

        GameEventBus.publish(new InGlideEvent(status.isGlideMode()));

        if (status.isBeingInterdicted()) {
            GameEventBus.publish(new BeingInterdictedEvent());
        }

        // --------------------------------------------------------------------------------------
        // Mission-critical alerts
        if (status.isLowFuel() && !lowFuelAnnounced) {
            EventNarrator.critical(CrewStation.NAVIGATION, localizedEvent("event.status.lowFuel"));
            lowFuelAnnounced = true;
        }

        if (status.isLowOxygen() && !lowOxygenAnnounced) {
            EventNarrator.critical(localizedEvent("event.status.lowOxygen"));
            lowOxygenAnnounced = true;
        }

        if (status.isLowHealth() && !lowHealthAnnounced) {
            EventNarrator.critical(localizedEvent("event.status.lowHealth"));
            lowHealthAnnounced = true;
        }

        if (status.isGlideMode() && !glideAnnounced) {
            if (AnnouncementManager.getInstance().allows(Announcement.GLIDE)) {
                Announcer.critical(CrewStation.VEGA, localizedEvent("event.status.glideEngaged"));
            }
            glideAnnounced = true;
        } else if (!status.isGlideMode() && glideAnnounced) {
            glideAnnounced = false;
        }
    }
}