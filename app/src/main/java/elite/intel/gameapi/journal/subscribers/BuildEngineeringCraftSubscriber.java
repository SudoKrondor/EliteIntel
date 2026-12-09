package elite.intel.gameapi.journal.subscribers;

import com.google.common.eventbus.Subscribe;
import elite.intel.gameapi.journal.events.EngineerCraftEvent;
import elite.intel.gameapi.journal.events.dto.shiploadout.ShipLoadOutDto;
import elite.intel.session.PlayerSession;
import elite.intel.ui.overlay.BuildEngineeringCard;

/**
 * Ticks a crafted module off the FrameShift build-engineering plan on the overlay once it reaches its grade, with its
 * experimental effect when one is asked. Says nothing: the card is the answer, as with every other ledger the journal
 * fills.
 */
@SuppressWarnings("unused")
public class BuildEngineeringCraftSubscriber {

    @Subscribe
    public void onEngineerCraft(EngineerCraftEvent event) {
        ShipLoadOutDto loadout = PlayerSession.getInstance().getShipLoadout();
        Integer shipId = loadout == null || loadout.getShipMake() == null ? null : loadout.getShipId();
        BuildEngineeringCard.getInstance().crafted(shipId, event.getSlot(), event.getModule(),
                event.getBlueprintName(), event.getLevel(), event.getExperimentalEffect());
    }
}
