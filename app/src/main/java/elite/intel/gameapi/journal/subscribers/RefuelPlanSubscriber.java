package elite.intel.gameapi.journal.subscribers;

import com.google.common.eventbus.Subscribe;
import elite.intel.ai.mouth.EventNarrator;
import elite.intel.crew.CrewStation;
import elite.intel.db.dao.LocationDao;
import elite.intel.db.managers.GlobalSettingsManager;
import elite.intel.db.managers.LocationManager;
import elite.intel.db.managers.ShipManager;
import elite.intel.gameapi.FuelScoop;
import elite.intel.gameapi.fuel.FuelCheck;
import elite.intel.gameapi.fuel.FuelModel;
import elite.intel.gameapi.fuel.JumpDrive;
import elite.intel.gameapi.fuel.RefuelPlan;
import elite.intel.gameapi.fuel.RefuelPlanState;
import elite.intel.gameapi.fuel.RefuelStopFinder;
import elite.intel.gameapi.fuel.RoutePrediction;
import elite.intel.gameapi.fuel.RouteStop;
import elite.intel.gameapi.gamestate.dtos.GameEvents;
import elite.intel.gameapi.journal.events.FSDJumpEvent;
import elite.intel.gameapi.journal.events.JetConeBoostEvent;
import elite.intel.gameapi.journal.events.LoadoutEvent;
import elite.intel.gameapi.journal.events.NavRouteClearEvent;
import elite.intel.gameapi.journal.events.RefuelAllEvent;
import elite.intel.gameapi.journal.events.RefuelPartialEvent;
import elite.intel.gameapi.journal.events.SynthesisEvent;
import elite.intel.gameapi.journal.events.dto.shiploadout.LoadoutConverter;
import elite.intel.gameapi.journal.events.dto.shiploadout.ShipLoadOutDto;
import elite.intel.gameapi.search.spansh.station.refuel.RefuelStation;
import elite.intel.session.PlayerSession;
import elite.intel.session.Status;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static elite.intel.util.StringUtls.localizedEvent;

/**
 * Plans the refuel stop for a ship without a fuel scoop, and says so when the plan changes.
 * <p>
 * It keeps its own copy of the route, the ship's position and its fuel model, built from the events
 * themselves rather than read from {@code ShipRouteManager} or {@code PlayerSession}: those are written by
 * other subscribers on threads of their own, and a plan made from a half-updated route would be wrong in a way
 * nobody could reproduce. Every event is handled in arrival order on one worker thread, because planning can
 * wait on Spansh.
 * <p>
 * See {@code docs/REFUEL_STOPS.md}.
 */
@SuppressWarnings("unused") //registered in SubscriberRegistration
public class RefuelPlanSubscriber {

    private static final Logger log = LogManager.getLogger(RefuelPlanSubscriber.class);

    private final ExecutorService worker =
            Executors.newSingleThreadExecutor(Thread.ofVirtual().name("Refuel-Plan").factory());
    private final RefuelPlanState state = RefuelPlanState.getInstance();
    private final RefuelStopFinder finder = new RefuelStopFinder(RefuelStopFinder.SPANSH);
    private final FuelCheck fuelCheck = new FuelCheck();
    private final Status status = Status.getInstance();
    private final GlobalSettingsManager globalSettings = GlobalSettingsManager.getInstance();

    private ShipLoadOutDto loadout;
    private RouteStop here;
    private List<RouteStop> route = List.of();
    private RefuelPlan lastSpoken;

    @Subscribe
    public void onLoadout(LoadoutEvent event) {
        ShipLoadOutDto dto = LoadoutConverter.toShipLoadOutDto(event);
        worker.execute(() -> {
            loadout = dto;
            fuelCheck.onLoadout(JumpDrive.of(dto).orElse(null));
            replan(fuelInTank(), false);
        });
    }

    @Subscribe
    public void onRoutePlotted(GameEvents.NavRouteEvent event) {
        List<GameEvents.NavRouteEvent.RouteEntry> entries = event.getRoute();
        if (entries == null || entries.size() < 2) return;
        List<RouteStop> stops = new ArrayList<>();
        for (GameEvents.NavRouteEvent.RouteEntry entry : entries) {
            float[] pos = entry.getStarPos();
            stops.add(new RouteStop(entry.getStarSystem(), pos[0], pos[1], pos[2]));
        }
        String current = PlayerSession.getInstance().currentStarSystem();
        worker.execute(() -> {
            // WHY: the game writes NavRoute.json when a route is plotted and never as it is flown, so the copy read
            // at app start may begin systems behind the ship. Where the commander stands says which legs are flown.
            int at = indexOf(stops, current);
            here = stops.get(Math.max(at, 0));
            route = List.copyOf(stops.subList(Math.max(at, 0) + 1, stops.size()));
            if (route.isEmpty()) return;
            state.onRoutePlotted(route.getLast().systemName());
            lastSpoken = null;
            replan(fuelInTank(), false);
        });
    }

    @Subscribe
    public void onRouteCleared(NavRouteClearEvent event) {
        worker.execute(() -> {
            route = List.of();
            lastSpoken = null;
            state.setPlan(null);
        });
    }

    @Subscribe
    public void onJetConeBoost(JetConeBoostEvent event) {
        worker.execute(fuelCheck::onBoost);
    }

    @Subscribe
    public void onSynthesis(SynthesisEvent event) {
        // "FSD Basic", "FSD Standard", "FSD Premium": the injections that lengthen the next jump.
        String recipe = event.getName() == null ? "" : event.getName().toLowerCase(Locale.ROOT);
        if (!recipe.startsWith("fsd")) return;
        worker.execute(fuelCheck::onBoost);
    }

    @Subscribe
    public void onJump(FSDJumpEvent event) {
        double[] pos = event.getStarPos();
        if (pos == null || pos.length < 3 || event.getStarSystem() == null) return;
        RouteStop arrived = new RouteStop(event.getStarSystem(), pos[0], pos[1], pos[2]);
        boolean live = !event.isReplay();
        worker.execute(() -> {
            if (loadout != null && event.getFuelUsed() > 0) {
                double massBefore = loadout.getUnladenMass() + cargo() + event.getFuelLevel() + event.getFuelUsed();
                fuelCheck.onJump(event.getJumpDist(), event.getFuelUsed(), massBefore);
            }
            here = arrived;
            route = remainingAfter(route, arrived.systemName());
            state.onArrived(arrived.systemName());
            if (live) announceArrivalAtStop(arrived.systemName());
            replan(event.getFuelLevel(), live);
        });
    }

    @Subscribe
    public void onRefuelAll(RefuelAllEvent event) {
        worker.execute(() -> afterRefuel(tankCapacity()));
    }

    @Subscribe
    public void onRefuelPartial(RefuelPartialEvent event) {
        double bought = event.getAmount();
        worker.execute(() -> afterRefuel(Math.min(tankCapacity(), fuelInTank() + bought)));
    }

    private void afterRefuel(double fuelT) {
        Optional<String> destination = state.rememberedDestination();
        Optional<String> detour = state.detourSystem();
        if (destination.isPresent() && detour.isPresent() && here != null
                && detour.get().equalsIgnoreCase(here.systemName())) {
            EventNarrator.say(CrewStation.NAVIGATION, localizedEvent("event.refuel.replotReminder", destination.get()));
        }
        lastSpoken = null;
        replan(fuelT, false);
    }

    /**
     * Makes the plan again from what the ship has now, and says it when it is news.
     *
     * @param jumped whether this follows a jump, when an unreachable route is worth saying again
     */
    private void replan(double fuelT, boolean jumped) {
        RefuelPlan plan = plan(fuelT);
        state.setPlan(plan);
        if (plan == null || !isNews(lastSpoken, plan, jumped)) return;
        lastSpoken = plan;
        String line = sentence(plan);
        if (line == null) return;
        if (plan instanceof RefuelPlan.Unreachable) {
            // Spoken whatever the fuel setting says: this is about not being stranded.
            EventNarrator.critical(CrewStation.NAVIGATION, line);
        } else if (globalSettings.getAnnounceFuelAvailable()) {
            EventNarrator.say(CrewStation.NAVIGATION, line);
        }
    }

    /**
     * The plan, or null when there is nothing to plan: no route, a ship with a scoop, no fuel model yet, or no
     * fuel level yet.
     */
    private RefuelPlan plan(double fuelT) {
        // WHY: a fuel level not known yet (NaN) or an empty tank says nothing about the route.
        if (!(fuelT > 0)) return null;
        if (route.isEmpty() || loadout == null || FuelScoop.isFittedTo(loadout)) return null;
        Optional<FuelModel> model = fuelCheck.model();
        RouteStop from = here != null ? here : currentSystem();
        if (model.isEmpty() || from == null || loadout.getFuelCapacity() == null) return null;

        RoutePrediction prediction = RoutePrediction.of(from, route, fuelT, tankCapacity(),
                loadout.getUnladenMass() + cargo(), model.get());
        try {
            return finder.plan(prediction, model.get(), ShipManager.getInstance().requiredPadSize());
        } catch (RuntimeException e) {
            // WHY: a Spansh outage must not kill the worker; the next event plans again.
            log.error("Refuel plan failed for the route to {}", route.getLast().systemName(), e);
            return null;
        }
    }

    /**
     * Whether a plan is worth saying: a different stop, a stop where there was none, or a route that has
     * become impossible. The same stop again is not news, however many jumps nearer it is - except that an
     * impossible route is said again before the last jump the ship can make.
     */
    static boolean isNews(RefuelPlan before, RefuelPlan now, boolean jumped) {
        if (now instanceof RefuelPlan.NoStop) return false;
        if (now instanceof RefuelPlan.Unreachable unreachable) {
            return !(before instanceof RefuelPlan.Unreachable) || (jumped && unreachable.jumpsPossible() <= 1);
        }
        return !sameStop(before, now);
    }

    private static boolean sameStop(RefuelPlan before, RefuelPlan now) {
        if (before instanceof RefuelPlan.OnRoute a && now instanceof RefuelPlan.OnRoute b) {
            return a.station().equals(b.station());
        }
        if (before instanceof RefuelPlan.Detour a && now instanceof RefuelPlan.Detour b) {
            return a.station().starSystem().equals(b.station().starSystem())
                    && a.station().stationName().equals(b.station().stationName());
        }
        return false;
    }

    /**
     * What VEGA says about a plan, or null for a plan with nothing to say.
     */
    static String sentence(RefuelPlan plan) {
        return switch (plan) {
            case RefuelPlan.NoStop ignored -> null;
            case RefuelPlan.OnRoute stop when stop.jump() == 0 ->
                    localizedEvent("event.refuel.stopHere", stop.station().stationName());
            case RefuelPlan.OnRoute stop -> localizedEvent("event.refuel.stopOnRoute",
                    stop.station().stationName(), stop.station().starSystem(), stop.jump(), stop.totalJumps());
            case RefuelPlan.Detour detour when detour.afterJump() == 0 -> localizedEvent("event.refuel.detourFromHere",
                    detour.station().stationName(), detour.station().starSystem());
            case RefuelPlan.Detour detour -> localizedEvent("event.refuel.detour",
                    detour.station().stationName(), detour.station().starSystem(), detour.afterJump());
            case RefuelPlan.Unreachable unreachable when unreachable.jumpsPossible() == 0 ->
                    localizedEvent("event.refuel.unreachableNow");
            case RefuelPlan.Unreachable unreachable ->
                    localizedEvent("event.refuel.unreachable", unreachable.jumpsPossible());
        };
    }

    /**
     * Reminds the commander which station to land at, on arriving in the system of an on-route stop or a
     * detour's stop.
     */
    private void announceArrivalAtStop(String system) {
        if (!globalSettings.getAnnounceFuelAvailable()) return;
        Optional<RefuelStation> station = state.plan().flatMap(RefuelPlanSubscriber::stopStation)
                .filter(stop -> stop.starSystem().equalsIgnoreCase(system));
        if (station.isEmpty()) return;
        EventNarrator.say(CrewStation.NAVIGATION, localizedEvent("event.refuel.arrivedAtStop",
                station.get().stationName(), Math.round(station.get().arrivalLs())));
    }

    private static Optional<RefuelStation> stopStation(RefuelPlan plan) {
        return switch (plan) {
            case RefuelPlan.OnRoute stop -> Optional.of(stop.station());
            case RefuelPlan.Detour detour -> Optional.of(detour.station());
            case RefuelPlan.NoStop ignored -> Optional.empty();
            case RefuelPlan.Unreachable ignored -> Optional.empty();
        };
    }

    /**
     * The route still ahead after arriving in a system: every leg up to and including it is behind the ship. A
     * system the route does not name leaves it as it was.
     */
    static List<RouteStop> remainingAfter(List<RouteStop> route, String arrivedIn) {
        for (int i = 0; i < route.size(); i++) {
            if (route.get(i).systemName().equalsIgnoreCase(arrivedIn)) {
                return List.copyOf(route.subList(i + 1, route.size()));
            }
        }
        return route;
    }

    private static int indexOf(List<RouteStop> stops, String system) {
        if (system == null) return -1;
        for (int i = 0; i < stops.size(); i++) {
            if (stops.get(i).systemName().equalsIgnoreCase(system)) return i;
        }
        return -1;
    }

    private RouteStop currentSystem() {
        LocationDao.Coordinates coordinates = LocationManager.getInstance().getGalacticCoordinates();
        if (coordinates == null || coordinates.starSystem() == null || coordinates.starSystem().isBlank()) return null;
        return new RouteStop(coordinates.starSystem(), coordinates.x(), coordinates.y(), coordinates.z());
    }

    /**
     * The main tank now, or NaN while Status.json has not said.
     */
    private double fuelInTank() {
        GameEvents.StatusEvent current = status.getStatus();
        return current == null || current.getFuel() == null ? Double.NaN : current.getFuel().getFuelMain();
    }

    private double cargo() {
        GameEvents.StatusEvent current = status.getStatus();
        return current == null ? 0 : current.getCargo();
    }

    private double tankCapacity() {
        return loadout == null || loadout.getFuelCapacity() == null ? 0 : loadout.getFuelCapacity().getMainTank();
    }
}
