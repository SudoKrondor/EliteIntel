package elite.intel.gameapi.journal.subscribers;

import com.google.common.eventbus.Subscribe;
import elite.intel.ai.brain.vega.VegaRuntime;
import elite.intel.announcements.Announcement;
import elite.intel.crew.CrewStation;
import elite.intel.db.dao.MaterialNameDao;
import elite.intel.db.managers.AnnouncementManager;
import elite.intel.db.managers.MaterialManager;
import elite.intel.gameapi.journal.events.MaterialCollectedEvent;
import elite.intel.gameapi.search.edsm.dto.MaterialsType;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

import static elite.intel.util.StringUtls.localizedEvent;
import static elite.intel.util.StringUtls.localizedEventPlural;

public class MaterialCollectedSubscriber {

    private static final int DEBOUNCE_MS = 2000;

    private final MaterialManager materialManager = MaterialManager.getInstance();
    private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
    private final List<String> pending = new ArrayList<>();
    private ScheduledFuture<?> pendingAnnouncement;

    @Subscribe
    public void onMaterialCollected(MaterialCollectedEvent event) {
        // Keyed on the journal's Name (the FDev symbol), never Name_Localised: the same material
        // arrives under a different display string on every localized client.
        String symbol = event.getName();
        materialManager.collect(symbol, MaterialsType.fromJournalCategory(event.getCategory()), event.getCount(), event.getNameLocalised());

        // WHY: the ledger is always written - only the commentary is on the switch.
        if (!AnnouncementManager.getInstance().allows(Announcement.CARGO_SCOOP_PICKUPS)) return;

        MaterialNameDao.Material material = materialManager.find(symbol);
        String displayName = event.getDisplayName();
        String message = material == null
                ? localizedEvent("event.material.collected", event.getCount(), displayName)
                : localizedEvent("event.material.collectedTotal", event.getCount(), displayName, material.getAmount());

        synchronized (pending) {
            pending.add(message);
            if (pendingAnnouncement != null) {
                pendingAnnouncement.cancel(false);
            }
            pendingAnnouncement = scheduler.schedule(this::flush, DEBOUNCE_MS, TimeUnit.MILLISECONDS);
        }
    }

    private void flush() {
        synchronized (pending) {
            if (pending.isEmpty()) return;
            String announcement = pending.size() == 1
                    ? pending.getFirst()
                    : localizedEventPlural(pending.size(), "event.material.batchCollected");
            pending.clear();
            VegaRuntime.narrator(CrewStation.LOGISTICS).announce(announcement, false);
        }
    }
}
