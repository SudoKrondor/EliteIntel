package elite.intel.gameapi.journal.events;

import com.google.gson.JsonObject;
import com.google.gson.annotations.SerializedName;
import elite.intel.gameapi.StationName;
import elite.intel.util.json.GsonFactory;

import java.time.Duration;

/**
 * The ship asked a station for a landing pad. The game writes it the moment the request goes out, before the
 * station answers, which makes it the proof that a docking request was actually sent.
 */
public class DockingRequestedEvent extends BaseEvent {

    @SerializedName("StationName")
    private String stationName;

    @SerializedName("StationType")
    private String stationType;

    @SerializedName("MarketID")
    private long marketID;

    public DockingRequestedEvent(JsonObject json) {
        super(json.get("timestamp").getAsString(), Duration.ofSeconds(30), "DockingRequested");
        DockingRequestedEvent e = GsonFactory.getGson().fromJson(json, DockingRequestedEvent.class);
        this.stationName = StationName.display(e.stationName);
        this.stationType = e.stationType;
        this.marketID = e.marketID;
    }

    @Override
    public String getEventType() {
        return "DockingRequested";
    }

    /** The station's answer is what matters; the request itself is context. */
    @Override
    public Importance importance() {
        return Importance.LOW;
    }

    @Override
    public String llmDescription() {
        return "A docking request was sent to a station; carries the station name.";
    }

    @Override
    public JsonObject toJsonObject() {
        return GsonFactory.toJsonObject(this);
    }

    public String getStationName() {
        return stationName;
    }

    public String getStationType() {
        return stationType;
    }

    public long getMarketID() {
        return marketID;
    }
}
