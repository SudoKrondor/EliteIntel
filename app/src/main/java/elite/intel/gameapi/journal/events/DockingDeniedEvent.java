package elite.intel.gameapi.journal.events;

import com.google.gson.JsonObject;
import com.google.gson.annotations.SerializedName;
import elite.intel.gameapi.StationName;
import elite.intel.util.json.GsonFactory;

import java.time.Duration;

/**
 * A station refused a landing pad. The game does not always write {@code DockingRequested} before it, so a
 * denial is also proof that the request reached the station.
 */
public class DockingDeniedEvent extends BaseEvent {

    @SerializedName("StationName")
    private String stationName;

    @SerializedName("StationType")
    private String stationType;

    @SerializedName("MarketID")
    private long marketID;

    /** The game's reason code: NoSpace, TooLarge, Hostile, Offences, Distance, ActiveFighter, NoReason... */
    @SerializedName("Reason")
    private String reason;

    public DockingDeniedEvent(JsonObject json) {
        super(json.get("timestamp").getAsString(), Duration.ofSeconds(30), "DockingDenied");
        DockingDeniedEvent e = GsonFactory.getGson().fromJson(json, DockingDeniedEvent.class);
        this.stationName = StationName.display(e.stationName);
        this.stationType = e.stationType;
        this.marketID = e.marketID;
        this.reason = e.reason;
    }

    @Override
    public String getEventType() {
        return "DockingDenied";
    }

    /** The station's own radio message already tells the commander why; record only. */
    @Override
    public Importance importance() {
        return Importance.NORMAL;
    }

    @Override
    public String llmDescription() {
        return "A station denied your docking request; carries the station name and the reason.";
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

    public String getReason() {
        return reason;
    }
}
