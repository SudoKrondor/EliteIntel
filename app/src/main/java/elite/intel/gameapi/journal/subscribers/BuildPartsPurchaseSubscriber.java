package elite.intel.gameapi.journal.subscribers;

import com.google.common.eventbus.Subscribe;
import elite.intel.gameapi.journal.events.ModuleBuyAndStoreEvent;
import elite.intel.gameapi.journal.events.ModuleBuyEvent;
import elite.intel.ui.overlay.BuildPartsCard;

/**
 * Ticks a bought module off the FrameShift ship-build shopping list on the overlay, whether it was fitted or stored.
 * Says nothing: the card is the answer, as with every other ledger the journal fills.
 */
@SuppressWarnings("unused")
public class BuildPartsPurchaseSubscriber {

    @Subscribe
    public void onModuleBuy(ModuleBuyEvent event) {
        BuildPartsCard.getInstance().bought(event.getBuyItem());
    }

    @Subscribe
    public void onModuleBuyAndStore(ModuleBuyAndStoreEvent event) {
        BuildPartsCard.getInstance().bought(event.getBuyItem());
    }
}
