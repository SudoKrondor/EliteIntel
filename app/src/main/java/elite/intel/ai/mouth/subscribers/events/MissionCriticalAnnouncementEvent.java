package elite.intel.ai.mouth.subscribers.events;

import elite.intel.crew.CrewStation;

import java.util.Objects;

public class MissionCriticalAnnouncementEvent extends BaseVoxEvent {

    private final CrewStation station;

    public MissionCriticalAnnouncementEvent(String textToVoice) {
        this(textToVoice, CrewStation.VEGA);
    }

    /** A mission-critical callout one of the crew stations makes; spoken in that officer's voice while the crew is on. */
    public MissionCriticalAnnouncementEvent(String textToVoice, CrewStation station) {
        super(textToVoice, true);
        this.station = Objects.requireNonNull(station, "station");
    }

    /** Who says it: VEGA unless a station's callout. */
    public CrewStation station() {
        return station;
    }
}
