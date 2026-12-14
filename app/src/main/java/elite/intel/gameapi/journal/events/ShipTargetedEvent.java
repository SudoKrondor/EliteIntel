package elite.intel.gameapi.journal.events;

import com.google.gson.JsonObject;
import com.google.gson.annotations.SerializedName;
import elite.intel.util.TimestampFormatter;
import elite.intel.util.json.GsonFactory;

import java.time.Duration;


public class ShipTargetedEvent extends BaseEvent {
    @SerializedName("TargetLocked")
    private boolean targetLocked;

    @SerializedName("Ship")
    private String ship;

    @SerializedName("ScanStage")
    private int scanStage;

    @SerializedName("PilotName")
    private String pilotName;

    @SerializedName("PilotName_Localised")
    private String pilotNameLocalised;

    @SerializedName("PilotRank")
    private String pilotRank;

    @SerializedName("ShieldHealth")
    private float shieldHealth;

    @SerializedName("HullHealth")
    private float hullHealth;

    @SerializedName("LegalStatus")
    private String legalStatus;

    @SerializedName("Power")
    private String pledgePower;

    @SerializedName("Faction")
    private String faction;

    @SerializedName("Ship_Localised")
    private String shipLocalised;

    @SerializedName("Subsystem")
    private String subsystem;

    @SerializedName("Subsystem_Localised")
    private String subsystemLocalised;

    /** The bounty as the journal wrote it before Elite 4.5.0.0 (Law & Disorder, 2026-12-09); absent since. */
    @SerializedName("Bounty")
    private int bounty;

    /** The bounty since Elite 4.5.0.0, written at scan stage 3 in place of {@code Bounty}. */
    @SerializedName("GlobalBounty")
    private int globalBounty;

    public ShipTargetedEvent(JsonObject json) {
        super(json.get("timestamp").getAsString(), Duration.ofSeconds(30), "ShipTargeted");
        ShipTargetedEvent event = GsonFactory.getGson().fromJson(json, ShipTargetedEvent.class);
        this.targetLocked = event.targetLocked;
        this.ship = event.ship;
        this.scanStage = event.scanStage;
        this.pilotName = event.pilotName;
        this.pilotNameLocalised = event.pilotNameLocalised;
        this.pilotRank = event.pilotRank;
        this.shieldHealth = event.shieldHealth;
        this.hullHealth = event.hullHealth;
        this.legalStatus = event.legalStatus;
        this.pledgePower = event.pledgePower;
        this.faction = event.faction;
        this.shipLocalised = event.shipLocalised;
        this.bounty = event.bounty;
        this.globalBounty = event.globalBounty;
        this.subsystem = event.subsystem;
        this.subsystemLocalised = event.subsystemLocalised;
    }

    @Override
    public String getEventType() {
        return "ShipTargeted";
    }

    /**
     * Payload-dependent. Mirrors ShipTargetedEventSubscriber.announceScan: a target only matters once
     * the scan is complete and the ship is wanted ({@link #isWanted()}) - and that case is already voiced by the subscriber
     * via EventNarrator (now narrating in every mode), so it is NORMAL (memory only, not re-spoken by
     * the consciousness). Whether the Wanted ship also belongs to a pirate-mission target faction only
     * changes the subscriber's wording, not the significance. Every other lock is constant targeting
     * telemetry VEGA ignores.
     */
    @Override
    public Importance importance() {
        if (scanStage < 3) return Importance.LOW; // scan not finished: legal status/bounty not yet reliable
        if (!isWanted()) return Importance.LOW;
        return Importance.NORMAL;
    }

    @Override
    public String llmDescription() {
        return "You locked onto a ship. Once the scan completes it reports the pilot rank, legal status, bounty, faction, and shield and hull health.";
    }

    @Override
    public String toJson() {
        return GsonFactory.getGson().toJson(this);
    }

    @Override
    public JsonObject toJsonObject() {
        return GsonFactory.toJsonObject(this);
    }

    public boolean isTargetLocked() {
        return targetLocked;
    }

    public String getShip() {
        return ship;
    }

    public int getScanStage() {
        return scanStage;
    }

    public String getPilotName() {
        return pilotName;
    }

    public String getPilotNameLocalised() {
        return pilotNameLocalised;
    }

    public String getPilotRank() {
        return pilotRank;
    }

    public float getShieldHealth() {
        return shieldHealth;
    }

    public float getHullHealth() {
        return hullHealth;
    }

    public String getLegalStatus() {
        return legalStatus;
    }

    public String getPledgePower() {
        return pledgePower;
    }

    public String getFaction() {
        return faction;
    }

    public String getShipLocalised() {
        return shipLocalised;
    }

    /**
     * The bounty on the target, from whichever field this game version writes: {@code GlobalBounty}
     * since 4.5.0.0, {@code Bounty} before it. Zero before the scan reaches stage 3.
     */
    public int getBounty() {
        return globalBounty > 0 ? globalBounty : bounty;
    }

    /**
     * Whether the target is a legal kill. Before 4.5.0.0 the journal said so in {@code LegalStatus} as
     * {@code Wanted}. Since then a wanted ship is written as {@code Hunter} and a clean one as {@code Unknown};
     * the HUD labels a {@code Hunter} target either "Wanted" or "Warrant", and the journal does not say which. Frontier has not documented that vocabulary, so both words count, and so
     * does a bounty whatever the status says: a ship with a price on it is a legal kill. In 4.5 journals every
     * stage-3 {@code Hunter} carried a {@code GlobalBounty} and every {@code Unknown} none.
     */
    public boolean isWanted() {
        return "wanted".equalsIgnoreCase(legalStatus) || "hunter".equalsIgnoreCase(legalStatus) || getBounty() > 0;
    }


    public String getSubsystem() {
        return subsystem;
    }

    public String getSubsystemLocalised() {
        return subsystemLocalised;
    }

    public String getFormattedTimestamp(boolean useLocalTime) {
        return TimestampFormatter.formatTimestamp(getTimestamp().toString(), useLocalTime);
    }
}