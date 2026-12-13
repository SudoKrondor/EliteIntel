package elite.intel.ui.event;

import elite.intel.crew.CrewStation;
import elite.intel.ui.i18n.DisplayNumerals;

import javax.annotation.Nullable;
import java.util.Objects;

/**
 * A line the commander has just heard, for the chat log and the HUD overlay to show.
 * <p>
 * The text arrives as it was spoken, with every figure spelled out in words so the TTS engine could not
 * mangle a group separator. Reading is not listening, so the figures go back to digits here, in the
 * commander's own number format - see {@link DisplayNumerals}. It happens once, at the event every display
 * of spoken text goes through, rather than in each of the three engines that publish one.
 */
public class AiResponseLogEvent {
    private final String data;
    private final String speaker;
    private final CrewStation station;

    public AiResponseLogEvent(String data) {
        this(data, null);
    }

    public AiResponseLogEvent(String data, @Nullable String speaker) {
        this(data, speaker, CrewStation.VEGA);
    }

    /**
     * @param speaker who is talking, when it is not the AI: the localized name of a radio
     *                transmission's source (a station, a carrier, another commander). Null means
     *                the AI itself, which the UI names after the commander's ship.
     * @param station the crew station heard saying it (see {@code VocalisationRequestEvent.getStation()}): an
     *                officer, which the HUD names by its role, or VEGA
     */
    public AiResponseLogEvent(String data, @Nullable String speaker, CrewStation station) {
        this.data = DisplayNumerals.digits(data);
        this.speaker = speaker;
        this.station = Objects.requireNonNull(station, "station");
    }

    public String getData() {
        return data;
    }

    /**
     * The transmission's source, or null when the AI is the speaker.
     */
    public @Nullable String getSpeaker() {
        return speaker;
    }

    /** The crew station heard saying it: an officer, or VEGA, which the HUD names after the ship. */
    public CrewStation getStation() {
        return station;
    }
}
