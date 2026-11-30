package elite.intel.gameapi.journal.events;

import com.google.gson.JsonObject;
import com.google.gson.annotations.SerializedName;
import elite.intel.ai.brain.vega.SpokenAmounts;
import elite.intel.util.json.GsonFactory;

import java.time.Duration;

/**
 * A module bought at outfitting and stored at that station rather than fitted - how a commander buys parts for a
 * ship that is somewhere else. The cost is the whole {@code BuyPrice}: nothing is sold back.
 */
public class ModuleBuyAndStoreEvent extends BaseEvent {

    @SerializedName("BuyItem")
    private String buyItem;
    @SerializedName("BuyItem_Localised")
    private String buyItemLocalised;
    @SerializedName("BuyPrice")
    private long buyPrice;
    @SerializedName("MarketID")
    private long marketID;

    public ModuleBuyAndStoreEvent(JsonObject json) {
        super(json.get("timestamp").getAsString(), Duration.ofSeconds(30), "ModuleBuyAndStore");
        ModuleBuyAndStoreEvent e = GsonFactory.getGson().fromJson(json, ModuleBuyAndStoreEvent.class);
        this.buyItem = e.buyItem;
        this.buyItemLocalised = e.buyItemLocalised;
        this.buyPrice = e.buyPrice;
        this.marketID = e.marketID;
    }

    @Override
    public String getEventType() {
        return "ModuleBuyAndStore";
    }

    /** Routine outfitting spend; memory only. */
    @Override
    public Importance importance() {
        return Importance.NORMAL;
    }

    @Override
    public String llmDescription() {
        return "Bought a module at outfitting and stored it at this station; carries the module and the price paid.";
    }

    @Override
    public String memorySummary() {
        String item = buyItemLocalised != null && !buyItemLocalised.isBlank() ? buyItemLocalised : buyItem;
        return item == null || item.isBlank() ? "" : "bought and stored the " + item + " for " + SpokenAmounts.forLlm(buyPrice);
    }

    @Override
    public JsonObject toJsonObject() {
        return GsonFactory.toJsonObject(this);
    }

    public String getBuyItem() {
        return buyItem;
    }

    public long getBuyPrice() {
        return buyPrice;
    }

    public long getMarketID() {
        return marketID;
    }
}
