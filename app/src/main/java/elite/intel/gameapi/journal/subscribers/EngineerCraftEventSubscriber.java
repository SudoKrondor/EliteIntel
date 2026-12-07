package elite.intel.gameapi.journal.subscribers;

import com.google.common.eventbus.Subscribe;
import elite.intel.db.managers.MaterialManager;
import elite.intel.db.managers.ShipLoadoutManager;
import elite.intel.eventbus.UiBus;
import elite.intel.gameapi.journal.events.EngineerCraftEvent;
import elite.intel.gameapi.journal.events.dto.shiploadout.CraftedEngineering;
import elite.intel.ui.event.ShipProfileChangedEvent;

import java.util.List;

public class EngineerCraftEventSubscriber {

    private final MaterialManager materialManager = MaterialManager.getInstance();

    @Subscribe public void onEngineerCraftEvent(EngineerCraftEvent event) {
        // The game seldom writes a Loadout after engineering; without this the stored loadout keeps the module's
        // old engineering until the next ship swap or game load.
        // WHY on the bus thread, not the virtual thread below: rolls on one module must land in journal order, and
        // threads started for crafts read in the same poll would race for the manager's lock in any order.
        if (ShipLoadoutManager.getInstance().update(loadout -> CraftedEngineering.apply(loadout, event))) {
            // A craft can change the ship's DPS, which the fleet grid shows.
            UiBus.publish(new ShipProfileChangedEvent());
        }
        Thread.ofVirtual().start(() -> {
            List<EngineerCraftEvent.Ingredient> ingredients = event.getIngredients();
            if (ingredients == null) return;
            for (EngineerCraftEvent.Ingredient material : ingredients) {
                // Deduct against the journal's Name (the FDev symbol). This previously used
                // capitalizeWords(Name_Localised) -- "Focus Crystals" -- while the inventory row was
                // written from the symbol as "Focuscrystals", so the deduction silently matched
                // nothing and spent material was never subtracted.
                materialManager.subtract(material.getName(), material.getCount());
            }
        });
    }
}
