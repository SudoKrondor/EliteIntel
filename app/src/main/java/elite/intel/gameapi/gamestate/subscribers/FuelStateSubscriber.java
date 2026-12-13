package elite.intel.gameapi.gamestate.subscribers;

import com.google.common.eventbus.Subscribe;
import elite.intel.ai.mouth.EventNarrator;
import elite.intel.crew.CrewStation;
import elite.intel.gameapi.fuel.RefuelPlan;
import elite.intel.gameapi.fuel.RefuelPlanState;
import elite.intel.gameapi.gamestate.dtos.GameEvents;
import elite.intel.session.PlayerSession;
import elite.intel.session.Status;

import java.util.Optional;

import static elite.intel.util.StringUtls.localizedEvent;

@SuppressWarnings("unused") //registered in SubscriberRegistration
public class FuelStateSubscriber {

    public static final int QUARTER_TANK_REMAINING = 25;
    private static final long ANNOUNCE_COOLDOWN_MS = 5 * 60 * 1000;
    private boolean hasAnnounced = false;
    private long lastAnnouncedAt = 0;

    @Subscribe
    public void onStatusChange(GameEvents.StatusEvent event) {
        if (event.getFuel() == null) return;
        PlayerSession playerSession = PlayerSession.getInstance();
        Status status = Status.getInstance();
        GameEvents.StatusEvent oldStatus = status.getStatus();
        status.setStatus(event);
        double fuelMain = event.getFuel().getFuelMain();
        double fuelReservoir = event.getFuel().getFuelReservoir();


        if (status.isInSrv()) {
            //TODO Need a way to know we are in SRV
            if (fuelReservoir <= 0.06) {
                if (!hasAnnounced && System.currentTimeMillis() - lastAnnouncedAt > ANNOUNCE_COOLDOWN_MS) {
                    EventNarrator.critical(localizedEvent("event.fuel.srvCritical"));
                    hasAnnounced = true;
                    lastAnnouncedAt = System.currentTimeMillis();
                }
            } else {
                hasAnnounced = false;
            }
        } else if (status.isInMainShip()) {
            //We are on the ship.
            if (oldStatus != null && oldStatus.getFuel() != null && playerSession.getShipLoadout() != null && playerSession.getShipLoadout().getFuelCapacity() != null) {
                double fuelCapacityMain = playerSession.getShipLoadout().getFuelCapacity().getMainTank();
                double fuelAmount = oldStatus.getFuel().getFuelMain();
                double remainingFuelInPercent = Math.round((fuelAmount / fuelCapacityMain * 100) * 100.0) / 100.0;
                if (remainingFuelInPercent != 0 && remainingFuelInPercent < QUARTER_TANK_REMAINING && event.getFuel().getFuelMain() < fuelAmount) {
                    if (!hasAnnounced && System.currentTimeMillis() - lastAnnouncedAt > ANNOUNCE_COOLDOWN_MS) {
                        EventNarrator.critical(CrewStation.NAVIGATION, warning(remainingFuelInPercent, RefuelPlanState.getInstance().plan()));
                        hasAnnounced = true;
                        lastAnnouncedAt = System.currentTimeMillis();
                    }
                } else {
                    hasAnnounced = false;
                }
            }
        }
    }

    /**
     * The quarter-tank warning, naming the refuel stop when a ship without a fuel scoop has one planned. An
     * unreachable route adds nothing here: it has a warning of its own, spoken when the route was plotted and
     * again before the last jump.
     */
    static String warning(double remainingPercent, Optional<RefuelPlan> plan) {
        String warning = localizedEvent("event.fuel.warning", remainingPercent);
        String stop = plan.map(FuelStateSubscriber::refuelAt).orElse(null);
        return stop == null ? warning : warning + " " + stop;
    }

    private static String refuelAt(RefuelPlan plan) {
        return switch (plan) {
            case RefuelPlan.OnRoute stop when stop.jump() == 0 ->
                    localizedEvent("event.fuel.refuelHere", stop.station().stationName());
            case RefuelPlan.OnRoute stop -> localizedEvent("event.fuel.refuelAt",
                    stop.station().stationName(), stop.station().starSystem());
            case RefuelPlan.Detour detour -> localizedEvent("event.fuel.refuelAt",
                    detour.station().stationName(), detour.station().starSystem());
            case RefuelPlan.NoStop ignored -> null;
            case RefuelPlan.Unreachable ignored -> null;
        };
    }
}
