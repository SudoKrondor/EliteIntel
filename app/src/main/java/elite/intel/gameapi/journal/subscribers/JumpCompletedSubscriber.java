package elite.intel.gameapi.journal.subscribers;

import com.google.common.eventbus.Subscribe;
import elite.intel.ai.brain.vega.VegaRuntime;
import elite.intel.ai.mouth.EventNarrator;
import elite.intel.announcements.Announcement;
import elite.intel.crew.CrewStation;
import elite.intel.db.FuzzySearch;
import elite.intel.db.dao.DestinationReminderDao;
import elite.intel.db.dao.RouteMonetisationDao.MonetisationTransaction;
import elite.intel.db.dao.ShipSettingsDao;
import elite.intel.db.managers.*;
import elite.intel.gameapi.DiscoveryScanner;
import elite.intel.gameapi.FuelScoop;
import elite.intel.gameapi.StarKind;
import elite.intel.gameapi.gamestate.dtos.NavRouteDto;
import elite.intel.gameapi.hge.HighGradeEmissionsAdvisor;
import elite.intel.gameapi.journal.events.FSDJumpEvent;
import elite.intel.gameapi.search.edsm.EdsmApiClient;
import elite.intel.gameapi.search.edsm.dto.DeathsDto;
import elite.intel.gameapi.search.edsm.dto.TrafficDto;
import elite.intel.session.PlayerSession;
import elite.intel.session.SystemSession;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;

import static elite.intel.util.StringUtls.*;

@SuppressWarnings("unused")
public class JumpCompletedSubscriber {

    private final PlayerSession playerSession = PlayerSession.getInstance();
    private final SystemSession systemSession = SystemSession.getInstance();
    private final LocationManager locationManager = LocationManager.getInstance();
    private final ShipRouteManager shipRoute = ShipRouteManager.getInstance();
    private final MonetizeRouteManager monetizeRouteManager = MonetizeRouteManager.getInstance();
    private final ReminderManager destinationReminderManager = ReminderManager.getInstance();
    private final ShipSettingsManager shipSettingsManager = ShipSettingsManager.getInstance();
    private final NeutronStarRouteManager neutronStarRouteManager = NeutronStarRouteManager.getInstance();
    private final GlobalSettingsManager globalSettings = GlobalSettingsManager.getInstance();
    private final AnnouncementManager announcements = AnnouncementManager.getInstance();
    private final HighGradeEmissionsAdvisor hgeAdvisor = HighGradeEmissionsAdvisor.getInstance();

    @Subscribe
    public void onFSDJumpEvent(FSDJumpEvent event) {
        Thread.ofVirtual().start(() -> {
            neutronStarRouteManager.removeLeg(event.getSystemAddress());
            // First, before anything reads the route: the arrival line below speaks the road ahead.
            shipRoute.arrivedAt(event.getStarSystem());

            EdsmSystemBodies.fetchAndRecord(event.getStarSystem(), event.getSystemAddress(), event.getStarPos());

            boolean isSellerSystem = monetizeRouteManager.isSeller(event.getStarSystem());
            boolean isBuyerSystem = monetizeRouteManager.isBuyer(event.getStarSystem());
            MonetisationTransaction station = monetizeRouteManager.getTransaction();

            FsdJumpArrival.record(event);


            String finalDestination = playerSession.getFinalDestination();

            StringBuilder sb = new StringBuilder();
            List<NavRouteDto> orderedRoute = shipRoute.getOrderedRoute();
            boolean roueSet = !orderedRoute.isEmpty();
            DestinationReminderDao.Reminder reminder = destinationReminderManager.getReminder();
            String reminderText = null;
            if (reminder != null && event.getStarSystem().equals(reminder.getStarSystem())) {
                reminderText = reminder.getReminder() == null ? "" : reminder.getReminder();
            }

            // Reminders are spoken whatever the arrival toggle says: the commander left a note for this
            // system precisely so they would hear it here, and silencing "Arrived at" is not a request
            // to lose that.
            if (finalDestination != null && finalDestination.equalsIgnoreCase(event.getStarSystem())) {
                shipRoute.clearRoute();
                if (reminderText != null && !reminderText.isBlank()) {
                    EventNarrator.say(localizedEvent("event.route.reminder", reminderText));
                } else if (globalSettings.getAnnounceArrival()) {
                    sb.append(localizedEvent("event.route.arrivedFinal", finalDestination));
                }
                // WHY: fetched before the write, so the body lock is never held across a network call.
                TrafficDto trafficDto = EdsmApiClient.searchTraffic(finalDestination);
                DeathsDto deathsDto = EdsmApiClient.searchDeaths(finalDestination);
                locationManager.updateNamedBody(event.getSystemAddress(), event.getBodyId(), event.getBody(), star -> {
                    star.setTrafficDto(trafficDto);
                    star.setDeathsDto(deathsDto);
                });

            } else if (roueSet) {
                // Matched on the reminder's system column above; the text itself no longer names the system.
                if (reminderText != null && !reminderText.isBlank()) {
                    EventNarrator.say(localizedEvent("event.route.reminder", reminderText));
                }

                sb.append(waypointArrival(event.getStarSystem(), shipRoute.getOrderedRoute(),
                        globalSettings.getAnnounceArrival(), globalSettings.getAnnounceRemainingJumps(), FuelScoop::announceFuelStars));
            }

            if (!event.isReplay()) {
                if (announcements.allows(Announcement.ROUTE) && !sb.isEmpty()) {
                    VegaRuntime.narrator(CrewStation.NAVIGATION).narrate(sb.toString(), "Announce this route information.");
                }
                boolean remindOfTrade = station != null && announcements.allows(Announcement.TRADE_ROUTE);
                if (isSellerSystem && remindOfTrade) {
                    VegaRuntime.narrator(CrewStation.NAVIGATION).narrate(
                            localizedEvent("event.route.trade.buy", station.getSourceStationName(), FuzzySearch.localizedCommodityName(station.getSourceCommodity())),
                            "Remind the commander of their active trade route: state the station name and the commodity to buy.");
                }
                if (isBuyerSystem && remindOfTrade) {
                    VegaRuntime.narrator(CrewStation.NAVIGATION).narrate(
                            localizedEvent("event.route.trade.sell", station.getDestinationStationName(), FuzzySearch.localizedCommodityName(station.getDestinationCommodity())),
                            "Remind the commander of their active trade route: state the station name and the commodity to sell.");
                }
            }

            if (!event.isReplay()) {
                hgeAdvisor.onSystemEntered(
                        event.getSystemAllegiance(),
                        event.getPopulation(),
                        factionStates(event));
            }

            ShipSettingsDao.ShipSettings shipSettings = shipSettingsManager.getSettings(playerSession.getShipLoadout().getShipId());
            if (!event.isReplay() && shipSettings.isHonkOnJump()) {
                // WHY nothing said when it cannot: the ship settings show the honk off without a usable key - none, or
                // one that clashes - and a line on every jump would nag a commander who chose to keep the triggers on a
                // stick. A clash is also red in BindForge's Anomalies.
                DiscoveryScanner.honk(shipSettings);
            }

        }); // end virtual thread
    }


    /**
     * What is said on reaching a waypoint that is not the end of the route: the arrival, then the road
     * ahead. They are two toggles because they answer different needs - a commander on a long haul may
     * want only the count of jumps left, and one who knows the road may want nothing at all - so each
     * part is dropped on its own and the line is empty when both are off.
     *
     * @param remainingRoute    the legs still to fly, the next one first
     * @param announceFuelStars whether a scoopable next star is worth mentioning, asked only when the
     *                          road ahead is spoken at all - the answer costs a loadout lookup
     * @return the line to narrate, empty when there is nothing the commander asked to hear
     */
    static String waypointArrival(String starSystem, List<NavRouteDto> remainingRoute,
                                  boolean announceArrival, boolean announceRemainingJumps, BooleanSupplier announceFuelStars) {
        StringBuilder sb = new StringBuilder();
        if (announceArrival) {
            sb.append(localizedEvent("event.route.arrived", starSystem));
        }
        int remainingJump = remainingRoute.size();
        if (remainingJump > 0 && announceRemainingJumps) {
            // The toggle alone is not enough: a ship with no fuel scoop cannot use a scoopable
            // star, and telling it "refuel possible" is worse than saying nothing. See FuelScoop.
            boolean announceFuel = announceFuelStars.getAsBoolean();
            NavRouteDto nextStop = remainingRoute.getFirst();
            if (!sb.isEmpty()) sb.append(" ");
            sb.append(localizedEvent("event.route.waypoint", nextStop.getName(), nextStop.getStarClass()));
            // Not behind the fuel toggle: the heat of the next star matters to every ship, scoop or no scoop.
            sb.append(notableStarClause(nextStop.getStarClass()));
            if (announceFuel) {
                sb.append(isFuelStarClause(nextStop.getStarClass()));
            }
            sb.append(" ").append(localizedEventPlural(remainingJump, "event.route.jumpsLeft"));
        }
        return sb.toString();
    }

    /**
     * What a bare class code cannot tell the commander about the next star: a Wolf-Rayet is dangerously hot, and
     * the rare classes are worth looking up from the route for.
     */
    private static String notableStarClause(String starClass) {
        return switch (StarKind.of(starClass)) {
            case WOLF_RAYET -> " " + localizedEvent("event.route.wolfRayetAhead");
            case RARE -> " " + localizedEvent("event.route.rareObjectAhead");
            case NEUTRON, WHITE_DWARF, ORDINARY -> "";
        };
    }

    /**
     * Every state running on any faction in the system.
     *
     * <p>Both fields are read because they answer different questions: {@code FactionState} is the
     * faction's dominant state, while {@code ActiveStates} lists everything else it is also running.
     * A faction in Boom that is also in War reports War only in {@code ActiveStates}, and the war
     * materials are on offer all the same.
     */
    static List<String> factionStates(FSDJumpEvent event) {
        List<String> states = new ArrayList<>();
        if (event.getFactions() == null) return states;
        for (FSDJumpEvent.Faction faction : event.getFactions()) {
            if (faction.getFactionState() != null) {
                states.add(faction.getFactionState());
            }
            if (faction.getActiveStates() == null) continue;
            for (FSDJumpEvent.ActiveState active : faction.getActiveStates()) {
                if (active.getState() != null) {
                    states.add(active.getState());
                }
            }
        }
        return states;
    }
}
