package elite.intel.gameapi.journal.subscribers;

import com.google.common.eventbus.Subscribe;
import elite.intel.ai.brain.vega.VegaRuntime;
import elite.intel.announcements.Announcement;
import elite.intel.db.managers.AnnouncementManager;
import elite.intel.eventbus.UiBus;
import elite.intel.gameapi.journal.events.ShipyardBuyEvent;
import elite.intel.gameapi.journal.events.dto.shiploadout.LoadoutConverter;
import elite.intel.ui.event.ShipProfileChangedEvent;

public class NewShipPurchasedHandler {

    @Subscribe
    public void onNewShipPurchased(ShipyardBuyEvent event) {
        announce(event);
        UiBus.publish(new ShipProfileChangedEvent());
    }

    private static void announce(ShipyardBuyEvent event) {
        if (!AnnouncementManager.getInstance().allows(Announcement.NEW_SHIP)) return;
        // The journal already carries the localised display name; prefer it and only fall back
        // to resolving the internal codename when the localised value is absent.
        String displayName = event.getShipTypeLocalised() != null
                ? event.getShipTypeLocalised()
                : LoadoutConverter.toDisplayShipName(null, event.getShipType());
        VegaRuntime.narrator().narrate("New ship added to fleet. Class: " + displayName, "Congratulate User on new addition to the fleet.");
    }

}
