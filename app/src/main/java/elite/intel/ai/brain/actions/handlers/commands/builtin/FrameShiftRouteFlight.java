package elite.intel.ai.brain.actions.handlers.commands.builtin;

import elite.intel.ai.brain.vega.VegaRuntime;
import elite.intel.db.dao.NeutronStarRouteDao;
import elite.intel.db.managers.CarrierRouteLegs;
import elite.intel.db.managers.FleetCarrierRouteManager;
import elite.intel.db.managers.NeutronStarRouteManager;
import elite.intel.gameapi.journal.events.dto.CarrierDataDto;
import elite.intel.gameapi.search.spansh.carrierroute.CarrierJump;
import elite.intel.integration.FrameShiftLink;
import elite.intel.integration.FrameShiftLink.RouteKind;
import elite.intel.integration.FrameShiftLink.RouteWaypoint;
import elite.intel.integration.FrameShiftLink.SavedRoute;
import elite.intel.integration.FrameShiftLink.TrackResult;
import elite.intel.integration.FrameShiftLink.WaypointsResult;
import elite.intel.session.PlayerSession;
import elite.intel.util.FleetCarrierRouteCalculator;
import elite.intel.util.StringUtls;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import static elite.intel.util.StringUtls.localizedEvent;
import static elite.intel.util.StringUtls.localizedEventPlural;

/**
 * Flies a saved FrameShift route: reads its waypoints, takes them into Elite Intel's own carrier or neutron route,
 * and asks FrameShift to track it, so both apps show the same voyage.
 * <p>
 * Every waypoint must carry its system address and coordinates. Spansh's CSV has neither, and looking 40 or 50
 * systems up on Spansh for one route is load we will not put on it: the commander is told to import the JSON file.
 * <p>
 * The full route comes from FrameShift whatever progress it saved, since a reused route's progress can be weeks old;
 * where to join it is decided here, from where the carrier or the commander is now. A carrier route goes to the
 * commander's own carrier only. When the carrier is not on the route, Spansh plots its approach to the route's
 * origin, up to {@link #MAX_APPROACH_LY}. A neutron route the commander is not on starts with its origin as the first
 * waypoint.
 */
final class FrameShiftRouteFlight {

    /** How far a carrier may be from a route's origin for the approach to be plotted: about four days of jumps. */
    static final int MAX_APPROACH_LY = 2000;

    private FrameShiftRouteFlight() {
    }

    /** Flies one route; returns the line to speak. */
    static String fly(FrameShiftLink link, SavedRoute route) {
        VegaRuntime.narrator().filler(StringUtls.localizedResponse("handler.frameshift.routes.reading"), false);
        return switch (link.routeWaypoints(route.id())) {
            case WaypointsResult.Found found when FrameShiftBuildShopping.otherCommander(found.fid()) ->
                    StringUtls.localizedResponse("handler.frameshift.builds.otherCommander");
            case WaypointsResult.Found found when !complete(found.waypoints()) ->
                    StringUtls.localizedResponse("handler.frameshift.routes.missingAddresses");
            case WaypointsResult.Found found -> found.kind() == RouteKind.CARRIER
                    ? carrier(link, route, found.waypoints())
                    : neutron(link, route, found.waypoints());
            case WaypointsResult.Refused refused -> refused(refused.code());
            case WaypointsResult.Offline ignored -> StringUtls.localizedResponse("handler.frameshift.offline");
            case WaypointsResult.TimedOut ignored -> StringUtls.localizedResponse("handler.frameshift.timedOut");
        };
    }

    static boolean complete(List<RouteWaypoint> waypoints) {
        return waypoints.stream().allMatch(RouteWaypoint::isComplete);
    }

    static String refused(String code) {
        return switch (code == null ? "" : code) {
            case "unknown_route" -> StringUtls.localizedResponse("handler.frameshift.routes.unknown");
            case "simulated" -> StringUtls.localizedResponse("handler.frameshift.builds.simulated");
            case "not_ready", "no_commander" -> StringUtls.localizedResponse("handler.frameshift.builds.notReady");
            default -> StringUtls.localizedResponse("handler.frameshift.routes.refused");
        };
    }

    /** What FrameShift said to the tracking request, as a sentence to add; empty when it could not be asked. */
    static String tracked(TrackResult result) {
        return switch (result) {
            case TrackResult.Tracked ignored -> " " + StringUtls.localizedResponse("handler.frameshift.routes.tracking");
            case TrackResult.Refused refused when !refused.message().isEmpty() ->
                    " " + StringUtls.localizedResponse("handler.frameshift.routes.notTracked", refused.message());
            case TrackResult.Refused ignored -> "";
            case TrackResult.Offline ignored -> "";
            case TrackResult.TimedOut ignored -> "";
        };
    }

    // ---- carrier --------------------------------------------------------------------------------------------

    private static String carrier(FrameShiftLink link, SavedRoute route, List<RouteWaypoint> waypoints) {
        PlayerSession session = PlayerSession.getInstance();
        CarrierDataDto carrierData = session.getFleetCarrierData();
        String carrierSystem = carrierData == null ? null : FleetCarrierRouteCalculator.resolveOrigin(session, carrierData);
        if (carrierSystem == null) return localizedEvent("event.carrier.route.locationUnavailable");

        RouteWaypoint origin = waypoints.getFirst();
        String destination = waypoints.getLast().system();
        int on = lastIndexOf(waypoints, carrierSystem);
        if (on == waypoints.size() - 1) return StringUtls.localizedResponse("handler.frameshift.routes.alreadyThere");

        List<CarrierJump> legs = new ArrayList<>();
        int approachJumps = 0;
        if (on < 0) {
            double away = approachDistance(carrierData, origin);
            if (away > MAX_APPROACH_LY) {
                return StringUtls.localizedResponse("handler.frameshift.routes.tooFar",
                        String.valueOf(Math.round(away)), String.valueOf(MAX_APPROACH_LY));
            }
            VegaRuntime.narrator().filler(localizedEvent("event.carrier.route.accessing"), false);
            Map<Integer, CarrierJump> approach = FleetCarrierRouteCalculator.plot(carrierSystem, origin.system());
            if (approach.isEmpty()) {
                return StringUtls.localizedResponse("handler.frameshift.routes.approachFailed", origin.system());
            }
            legs.addAll(new TreeMap<>(approach).values());
            approachJumps = legs.size();
        }
        legs.addAll(carrierLegs(waypoints, on < 0 ? 1 : on + 1));

        FleetCarrierRouteManager manager = FleetCarrierRouteManager.getInstance();
        manager.setFleetCarrierRoute(numbered(legs, carrierData.getFuelLevel() + Math.max(0, carrierData.getFuelReserve())));
        int jumps = manager.getFleetCarrierRoute().size();
        if (jumps == 0) return localizedEvent("event.carrier.route.navFailed", destination);

        String line = localizedEvent("event.carrier.route.calculated", destination,
                localizedEventPlural(jumps, "event.carrier.jump.count"), manager.getTotalFuelRequired());
        if (approachJumps > 0) {
            line += " " + StringUtls.localizedResponse("handler.frameshift.routes.carrierApproach",
                    String.valueOf(approachJumps), origin.system());
        }
        return line + tracked(link.trackRoute(route.id())) + " " + localizedEvent("event.carrier.route.nextStep");
    }

    /**
     * Light years from the carrier to the route's origin, or 0 when the carrier's coordinates are unknown: Spansh
     * then decides whether the approach can be plotted at all.
     */
    static double approachDistance(CarrierDataDto carrier, RouteWaypoint origin) {
        boolean unknown = carrier.getX() == 0 && carrier.getY() == 0 && carrier.getZ() == 0;
        if (unknown) return 0;
        return Math.sqrt(Math.pow(carrier.getX() - origin.x(), 2) + Math.pow(carrier.getY() - origin.y(), 2)
                + Math.pow(carrier.getZ() - origin.z(), 2));
    }

    /** The last waypoint with that system's name, or -1: a route that doubles back is joined at its later visit. */
    static int lastIndexOf(List<RouteWaypoint> waypoints, String system) {
        for (int i = waypoints.size() - 1; i >= 0; i--) {
            if (CarrierRouteLegs.isSameSystem(waypoints.get(i).system(), system)) return i;
        }
        return -1;
    }

    /** The waypoints from {@code from} on as carrier jumps, with Spansh's tritium per jump (0 when unknown). */
    static List<CarrierJump> carrierLegs(List<RouteWaypoint> waypoints, int from) {
        List<CarrierJump> legs = new ArrayList<>();
        for (int i = from; i < waypoints.size(); i++) {
            RouteWaypoint w = waypoints.get(i);
            CarrierJump jump = new CarrierJump();
            jump.setSystemName(w.system());
            jump.setDistance(w.distance() == null ? 0 : w.distance());
            jump.setFuelUsed(w.fuel() == null ? 0 : (int) Math.round(w.fuel()));
            jump.setHasIcyRing(Boolean.TRUE.equals(w.icyRing()));
            jump.setPristine(Boolean.TRUE.equals(w.pristine()));
            jump.setX(w.x());
            jump.setY(w.y());
            jump.setZ(w.z());
            legs.add(jump);
        }
        return legs;
    }

    /** The legs keyed 1..n, each with the tritium left after it, counted down from what the carrier holds now. */
    static Map<Integer, CarrierJump> numbered(List<CarrierJump> legs, int startingFuel) {
        Map<Integer, CarrierJump> numbered = new TreeMap<>();
        int remaining = startingFuel;
        for (CarrierJump leg : legs) {
            remaining -= leg.getFuelUsed();
            leg.setRemainingFuel(remaining);
            leg.setLeg(numbered.size() + 1);
            numbered.put(leg.getLeg(), leg);
        }
        return numbered;
    }

    // ---- neutron --------------------------------------------------------------------------------------------

    private static String neutron(FrameShiftLink link, SavedRoute route, List<RouteWaypoint> waypoints) {
        List<NeutronStarRouteDao.Route.Leg> legs = neutronLegs(waypoints, PlayerSession.getInstance().currentSystemAddress());
        if (legs.isEmpty()) return StringUtls.localizedResponse("handler.frameshift.routes.alreadyThere");
        NeutronStarRouteManager.getInstance().saveLegs(legs);
        String line = StringUtls.localizedResponse("handler.frameshift.routes.neutronReady",
                waypoints.getLast().system(), String.valueOf(legs.size()));
        // Every waypoint still to fly: the commander is not on the route, so its origin is the first one.
        if (legs.size() == waypoints.size()) {
            line += " " + StringUtls.localizedResponse("handler.frameshift.routes.neutronToOrigin", waypoints.getFirst().system());
        }
        return line + tracked(link.trackRoute(route.id()));
    }

    /**
     * The neutron legs still to fly from the system the commander is in: the waypoints after its last visit on the
     * route, or every waypoint, origin first, when the commander is not on it.
     */
    static List<NeutronStarRouteDao.Route.Leg> neutronLegs(List<RouteWaypoint> waypoints, long here) {
        int on = -1;
        for (int i = waypoints.size() - 1; i >= 0; i--) {
            if (waypoints.get(i).address() == here) {
                on = i;
                break;
            }
        }
        List<NeutronStarRouteDao.Route.Leg> legs = new ArrayList<>();
        for (int i = on + 1; i < waypoints.size(); i++) {
            RouteWaypoint w = waypoints.get(i);
            NeutronStarRouteDao.Route.Leg leg = new NeutronStarRouteDao.Route.Leg();
            leg.setSystemAddress(w.address());
            leg.setSystemName(w.system());
            leg.setDistanceJumped(i == 0 || w.distance() == null ? 0 : w.distance());
            leg.setDistanceLeft(distanceAfter(waypoints, i));
            leg.setJumps(i == 0 || w.jumps() == null ? 0 : w.jumps());
            leg.setNeutronStar(w.neutron());
            leg.setX(w.x());
            leg.setY(w.y());
            leg.setZ(w.z());
            legs.add(leg);
        }
        return legs;
    }

    /** Light years from waypoint {@code i} to the end of the route, by Spansh's leg distances. */
    private static double distanceAfter(List<RouteWaypoint> waypoints, int i) {
        double left = 0;
        for (int j = i + 1; j < waypoints.size(); j++) {
            Double d = waypoints.get(j).distance();
            if (d != null) left += d;
        }
        return left;
    }
}
