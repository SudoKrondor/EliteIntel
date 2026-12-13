package elite.intel.crew.remarks;

import com.google.common.eventbus.Subscribe;
import elite.intel.ai.mouth.EventNarrator;
import elite.intel.crew.Crew;
import elite.intel.crew.CrewStation;
import elite.intel.gameapi.gamestate.dtos.GameEvents;
import elite.intel.gameapi.journal.events.FSDJumpEvent;
import elite.intel.gameapi.search.edsm.EdsmApiClient;
import elite.intel.gameapi.search.edsm.dto.DeathsDto;
import elite.intel.session.PlayerSession;

import static elite.intel.util.StringUtls.localizedEvent;
import static elite.intel.util.TTSFriendlyNumberConverter.formatCountForSpeech;

/**
 * The XO's remark: arriving with cargo aboard in a system where EDSM reports more than {@link #DEADLY_DAY} ships lost
 * in the last day.
 * <p>
 * The game's own pirate alert fires only once a pirate hails the ship. This comes first, on arrival, while there is
 * still time to leave or to keep the throttle up. An empty hold has nothing for a pirate to take, so it says nothing;
 * limpets do not count as cargo.
 */
public class CargoAtRiskRemark {

    /** Ships lost in the system in the last day, per EDSM, above which the XO speaks. The commander's call (2026-12-13). */
    static final int DEADLY_DAY = 10;

    @Subscribe
    public void onFSDJump(FSDJumpEvent event) {
        if (event.isReplay() || !Crew.remarksOn(CrewStation.TACTICAL)) return;
        if (tradeableCargo() == 0) return;
        String system = event.getStarSystem();
        // WHY a virtual thread: EDSM is a network call, and the bus thread carries the rest of the arrival.
        Thread.ofVirtual().start(() -> {
            int lostToday = lostToday(EdsmApiClient.searchDeaths(system));
            if (!warns(lostToday, tradeableCargo())) return;
            if (!stillIn(system, PlayerSession.getInstance().currentStarSystem())) return;
            EventNarrator.say(CrewStation.TACTICAL, localizedEvent("event.crew.cargoAtRisk", formatCountForSpeech(lostToday)));
        });
    }

    static boolean warns(int lostToday, int tradeableCargo) {
        return tradeableCargo > 0 && lostToday > DEADLY_DAY;
    }

    /**
     * Whether the commander is still in the system the answer is about. EDSM can be slow, and a commander jumping
     * on at once would otherwise be warned about a system they have already left, as if it were "this system".
     */
    static boolean stillIn(String arrivedIn, String currentSystem) {
        return arrivedIn != null && arrivedIn.equalsIgnoreCase(currentSystem);
    }

    /** Ships EDSM reports lost in the last day, or 0 when it has no figure: no figure is no reason to warn. */
    static int lostToday(DeathsDto deaths) {
        if (deaths == null || deaths.getData() == null || deaths.getData().getDeaths() == null) return 0;
        return deaths.getData().getDeaths().getToday();
    }

    private static int tradeableCargo() {
        GameEvents.CargoEvent cargo = PlayerSession.getInstance().getShipCargo();
        return cargo == null ? 0 : cargo.getTradeableCount();
    }
}
