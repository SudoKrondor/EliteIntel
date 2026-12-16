package elite.intel.gameapi.journal.subscribers;

import com.google.common.eventbus.Subscribe;
import elite.intel.gameapi.journal.events.DiedEvent;
import elite.intel.gameapi.journal.events.FSDJumpEvent;
import elite.intel.gameapi.journal.events.LoadGameEvent;
import elite.intel.gameapi.journal.events.ReceiveTextEvent;
import elite.intel.gameapi.journal.events.ShutdownEvent;
import elite.intel.gameapi.journal.events.SupercruiseEntryEvent;
import elite.intel.gameapi.journal.events.UndockedEvent;
import elite.intel.session.NoFireZone;

import java.util.Set;

/**
 * Keeps {@link NoFireZone} level with the journal. See that class for why each event is here.
 * <p>
 * Runs on the bus thread, like {@code DockedMarketSubscriber}: it is a single assignment that has to have
 * happened by the time a hardpoints key is pressed.
 */
public class NoFireZoneSubscriber {

    /**
     * Station traffic control's symbols, the same in every client language. The entry one is a prefix:
     * {@code $STATION_NoFireZone_entered_deployed;} is the same entry, made with the hardpoints out.
     */
    private static final String ENTERED = "$STATION_NoFireZone_entered";
    private static final String EXITED = "$STATION_NoFireZone_exited";

    /**
     * The journal's {@code StationType} values for ports with no no-fire zone: in the archive none of them ever
     * sent an entry or an exit. A settlement is also where a commander deploys hardpoints on purpose, to
     * raid it. Any other type, including one the game adds later, counts as having a zone.
     */
    private static final Set<String> PORTS_WITHOUT_A_ZONE = Set.of(
            "OnFootSettlement", "PlanetaryConstructionDepot", "SpaceConstructionDepot");

    private final NoFireZone zone = NoFireZone.getInstance();

    @Subscribe
    public void onReceiveText(ReceiveTextEvent event) {
        if (event == null || event.getMessage() == null) return;
        if (event.getMessage().startsWith(ENTERED)) {
            zone.entered();
        } else if (event.getMessage().startsWith(EXITED)) {
            zone.left();
        }
    }

    @Subscribe
    public void onUndocked(UndockedEvent event) {
        if (event == null) return;
        if (PORTS_WITHOUT_A_ZONE.contains(event.getStationType())) {
            zone.left();
        } else {
            zone.entered();
        }
    }

    @Subscribe
    public void onSupercruiseEntry(SupercruiseEntryEvent event) {
        zone.left();
    }

    @Subscribe
    public void onFsdJump(FSDJumpEvent event) {
        zone.left();
    }

    @Subscribe
    public void onDied(DiedEvent event) {
        zone.left();
    }

    /**
     * A reload starts from nothing: the game re-sends the entry if the ship is in space inside a zone, and a
     * ship on a pad enters one when it undocks.
     */
    @Subscribe
    public void onLoadGame(LoadGameEvent event) {
        zone.left();
    }

    @Subscribe
    public void onShutdown(ShutdownEvent event) {
        zone.left();
    }
}
