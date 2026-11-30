package elite.intel.ai.brain.actions.handlers.commands.builtin;

import elite.intel.db.dao.NeutronStarRouteDao;
import elite.intel.gameapi.journal.events.dto.CarrierDataDto;
import elite.intel.gameapi.search.spansh.carrierroute.CarrierJump;
import elite.intel.i18n.Language;
import elite.intel.integration.FrameShiftLink;
import elite.intel.integration.FrameShiftLink.RouteWaypoint;
import elite.intel.integration.FrameShiftLink.TrackResult;
import elite.intel.integration.FrameShiftLinkAccess;
import elite.intel.session.SystemSession;
import elite.intel.ui.overlay.FrameShiftRoutesCard;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/** The FrameShift route commands: when they are offered, where a route is joined, and what the commander hears. */
class FrameShiftRoutesTest {

    private static final String REGISTER_ROUTES = """
            {"version":1,"type":"integration.register","client":"frameshift-command",
             "pages":[{"id":"navigation","label":"Route Planner"}],
             "tools":[{"name":"frameshift_list_routes"},{"name":"frameshift_route_waypoints"},{"name":"frameshift_track_route"}]}""";

    private final FrameShiftLink link = FrameShiftLinkAccess.newLink();

    @BeforeEach
    void english() {
        SystemSession.getInstance().setLanguage(Language.EN);
    }

    private static RouteWaypoint at(String system, long address, double x, Double distance, Double fuel, Integer jumps) {
        return new RouteWaypoint(system, address, x, 0.0, 0.0, distance, fuel, false, false, jumps, null, null);
    }

    private static final List<RouteWaypoint> ROUTE = List.of(
            at("Sol", 1, 0, null, null, null),
            at("Mid", 2, 450, 450.0, 70.0, 3),
            at("Turn", 3, 800, 350.0, 60.0, 2),
            at("Mid", 2, 1100, 300.0, 50.0, 2),
            at("Colonia", 4, 1500, 400.0, 65.0, 4));

    @Test
    void theListIsOfferedOnlyWhileFrameShiftDeclaresItsRoutes() {
        ShowFrameShiftRoutesCommand show = new ShowFrameShiftRoutesCommand(link, FrameShiftRoutesCard.getInstance(), () -> true);
        assertFalse(show.isVisibleForLLM(null));
        assertEquals("FrameShift is not connected.", show.execute(null, ""));
        link.onMessage(text -> { }, REGISTER_ROUTES);
        assertTrue(show.isVisibleForLLM(null));
    }

    @Test
    void aRouteFlownWithoutAddressesIsRefusedWithTheFix() {
        assertTrue(FrameShiftRouteFlight.complete(ROUTE));
        List<RouteWaypoint> csv = new ArrayList<>(ROUTE);
        csv.set(2, new RouteWaypoint("Turn", null, null, null, null, 350.0, 60.0, false, false, null, null, null));
        assertFalse(FrameShiftRouteFlight.complete(csv));
    }

    @Test
    void aNeutronRouteIsJoinedAfterTheCommandersLastVisit() {
        List<NeutronStarRouteDao.Route.Leg> legs = FrameShiftRouteFlight.neutronLegs(ROUTE, 2);
        assertEquals(List.of("Colonia"), legs.stream().map(NeutronStarRouteDao.Route.Leg::getSystemName).toList(),
                "a route through Mid twice is joined at the later visit");
        assertEquals(400.0, legs.getFirst().getDistanceJumped());
        assertEquals(0.0, legs.getFirst().getDistanceLeft());

        assertTrue(FrameShiftRouteFlight.neutronLegs(ROUTE, 4).isEmpty(), "at the destination there is nothing to fly");
    }

    @Test
    void aNeutronRouteTheCommanderIsNotOnStartsWithItsOrigin() {
        List<NeutronStarRouteDao.Route.Leg> legs = FrameShiftRouteFlight.neutronLegs(ROUTE, 99);
        assertEquals(5, legs.size());
        NeutronStarRouteDao.Route.Leg origin = legs.getFirst();
        assertEquals("Sol", origin.getSystemName());
        assertEquals(1, origin.getSystemAddress());
        assertEquals(0.0, origin.getDistanceJumped());
        assertEquals(0, origin.getJumps());
        assertEquals(1500.0, origin.getDistanceLeft());
        assertEquals(3, legs.get(1).getJumps());
    }

    @Test
    void aCarrierOnTheRouteIsJoinedAtItsLastVisit() {
        assertEquals(3, FrameShiftRouteFlight.lastIndexOf(ROUTE, " mid "));
        assertEquals(-1, FrameShiftRouteFlight.lastIndexOf(ROUTE, "Lave"));

        List<CarrierJump> legs = FrameShiftRouteFlight.carrierLegs(ROUTE, 1);
        assertEquals(List.of("Mid", "Turn", "Mid", "Colonia"), legs.stream().map(CarrierJump::getSystemName).toList());
        assertEquals(70, legs.getFirst().getFuelUsed());
        assertEquals(450.0, legs.getFirst().getX());
    }

    @Test
    void carrierLegsAreNumberedWithTheTritiumLeftAfterEach() {
        Map<Integer, CarrierJump> numbered = FrameShiftRouteFlight.numbered(FrameShiftRouteFlight.carrierLegs(ROUTE, 1), 1000);
        assertEquals(List.of(1, 2, 3, 4), List.copyOf(numbered.keySet()));
        assertEquals(List.of(930, 870, 820, 755), numbered.values().stream().map(CarrierJump::getRemainingFuel).toList());
    }

    @Test
    void unknownTritiumFieldsAreNotReadAsAnIcyRing() {
        RouteWaypoint unknown = new RouteWaypoint("A", 1L, 0.0, 0.0, 0.0, 10.0, null, false, false, null, null, null);
        RouteWaypoint icy = new RouteWaypoint("B", 2L, 0.0, 0.0, 0.0, 10.0, 5.0, false, false, null, true, true);
        List<CarrierJump> legs = FrameShiftRouteFlight.carrierLegs(List.of(unknown, unknown, icy), 1);
        assertFalse(legs.getFirst().getHasIcyRing());
        assertEquals(0, legs.getFirst().getFuelUsed());
        assertTrue(legs.get(1).getHasIcyRing());
        assertTrue(legs.get(1).isPristine());
    }

    @Test
    void theApproachIsMeasuredFromTheCarrierOnlyWhenItsPositionIsKnown() {
        CarrierDataDto carrier = new CarrierDataDto();
        assertEquals(0, FrameShiftRouteFlight.approachDistance(carrier, ROUTE.get(4)), "unknown position: Spansh decides");
        carrier.setX(-1500);
        assertEquals(3000, FrameShiftRouteFlight.approachDistance(carrier, ROUTE.get(4)), 1e-9);
    }

    @Test
    void frameShiftsAnswerToTrackingIsAddedToTheLine() {
        assertEquals(" FrameShift is tracking it too.", FrameShiftRouteFlight.tracked(new TrackResult.Tracked()));
        assertEquals(" FrameShift did not track it: This plan belongs to another carrier",
                FrameShiftRouteFlight.tracked(new TrackResult.Refused("track_refused", "This plan belongs to another carrier")));
        assertEquals("", FrameShiftRouteFlight.tracked(new TrackResult.Offline()));
        assertEquals("", FrameShiftRouteFlight.tracked(new TrackResult.Refused("unknown_route", "")));
    }

    @Test
    void refusalsTheCommanderCanFixGetTheirOwnLine() {
        assertEquals("That route is no longer saved in FrameShift. Ask for the routes list again.",
                FrameShiftRouteFlight.refused("unknown_route"));
        assertEquals("FrameShift is showing simulated data.", FrameShiftRouteFlight.refused("simulated"));
        assertEquals("FrameShift could not read its saved routes.", FrameShiftRouteFlight.refused(null));
    }
}
