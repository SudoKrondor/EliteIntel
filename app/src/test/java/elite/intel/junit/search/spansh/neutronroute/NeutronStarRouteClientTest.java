package elite.intel.junit.search.spansh.neutronroute;

import com.github.tomakehurst.wiremock.junit5.WireMockExtension;
import elite.intel.gameapi.search.spansh.neutronroute.NeutronStarRoute;
import elite.intel.gameapi.search.spansh.neutronroute.NeutronStarRouteCalculatorCriteria;
import elite.intel.gameapi.search.spansh.neutronroute.NeutronStarRouteClient;
import elite.intel.gameapi.search.spansh.neutronroute.NeutronStarSystemJump;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.extension.RegisterExtension;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.wireMockConfig;
import static org.junit.jupiter.api.Assertions.*;

class NeutronStarRouteClientTest {

    private static final String JOB_ID = "neutron-job-001";

    // The shape Spansh answers since December 2026: the route's ends are objects, not names, and the
    // result no longer echoes the efficiency. Modelled on a live Spansh answer, trimmed.
    private static final String ROUTE_RESULT_JSON = """
            {
              "job": "%s",
              "result": {
                "source_system": {"id64": 10477373803, "name": "Sol", "x": 0, "y": 0, "z": 0},
                "destination_system": {"id64": 20578934, "name": "Sagittarius A*", "x": 25.21875, "y": -20.90625, "z": 25899.96875},
                "distance": 25978.0,
                "range": "50.0",
                "supercharge_multiplier": "6",
                "total_jumps": 3,
                "system_jumps": [
                  {
                    "system": "Sol",
                    "id64": 10477373803,
                    "distance_jumped": 0.0, "distance_left": 25978.0,
                    "jumps": 0, "neutron_star": false,
                    "x": 0.0, "y": 0.0, "z": 0.0
                  },
                  {
                    "system": "Swoiwns ZB-J b40-1",
                    "id64": 98765,
                    "distance_jumped": 330.0, "distance_left": 25648.0,
                    "jumps": 1, "neutron_star": true,
                    "x": 1.0, "y": 2.0, "z": 3.0
                  }
                ]
              },
              "state": "queued",
              "status": "ok"
            }
            """.formatted(JOB_ID);

    // Spansh client sends Accept-Encoding: gzip; disable Jetty compression so
    // the plain-Java HttpClient (which doesn't auto-decompress) sees real JSON.
    @RegisterExtension
    WireMockExtension wm = WireMockExtension.newInstance()
            .options(wireMockConfig().dynamicPort().gzipDisabled(true))
            .build();

    private NeutronStarRouteClient client;

    @BeforeEach
    void configure() {
        System.setProperty("spansh.base.url", wm.baseUrl());
        client = new NeutronStarRouteClient();
    }

    @AfterEach
    void cleanup() {
        System.clearProperty("spansh.base.url");
    }

    // --- request construction ---

    @Test
    void calculateRoute_sendsEfficiencyRangeFromToAndSuperchargeParams() {
        stubJobAndResult(ROUTE_RESULT_JSON);

        client.calculateRoute(new NeutronStarRouteCalculatorCriteria("Sol", "Sagittarius A*", 60, 50.0, false));

        wm.verify(postRequestedFor(urlEqualTo("/api/route"))
                .withRequestBody(containing("efficiency=60"))
                .withRequestBody(containing("range=50.0"))
                .withRequestBody(containing("from=Sol"))
                .withRequestBody(containing("to=Sagittarius+A*"))
                .withRequestBody(containing("supercharge_multiplier=4")));
    }

    @Test
    void calculateRoute_sendsSuperchargeAsSixAndItsAbsenceAsFour() {
        // Spansh's supercharge is a tick box that travels as a number, and only these two are states it
        // offers. Six is on, four is off - there is no third value and no scale in between.
        stubJobAndResult(ROUTE_RESULT_JSON);

        client.calculateRoute(new NeutronStarRouteCalculatorCriteria("Sol", "Colonia", 70, 60.0, true));

        wm.verify(postRequestedFor(urlEqualTo("/api/route"))
                .withRequestBody(containing("efficiency=70"))
                .withRequestBody(containing("supercharge_multiplier=6")));

        wm.resetRequests();
        client.calculateRoute(new NeutronStarRouteCalculatorCriteria("Sol", "Colonia", 70, 60.0, false));

        wm.verify(postRequestedFor(urlEqualTo("/api/route"))
                .withRequestBody(containing("supercharge_multiplier=4")));
    }

    @Test
    void calculateRoute_urlEncodesSpacesInSystemNames() {
        stubJobAndResult(ROUTE_RESULT_JSON);

        client.calculateRoute(new NeutronStarRouteCalculatorCriteria("Alpha Centauri", "Sag A*", 60, 50.0, true));

        wm.verify(postRequestedFor(urlEqualTo("/api/route"))
                .withRequestBody(containing("from=Alpha+Centauri")));
    }

    // --- response parsing ---

    @Test
    void calculateRoute_parsesSourceAndDestinationSystemsFromResult() {
        stubJobAndResult(ROUTE_RESULT_JSON);

        NeutronStarRoute route = client.calculateRoute(
                new NeutronStarRouteCalculatorCriteria("Sol", "Sagittarius A*", 60, 50.0, true));

        assertNotNull(route);
        assertNotNull(route.getResult());
        assertEquals("Sol", route.getResult().getSourceSystem().name());
        assertEquals(10477373803L, route.getResult().getSourceSystem().systemAddress());
        assertEquals("Sagittarius A*", route.getResult().getDestinationSystem().name());
        assertEquals(25899.96875, route.getResult().getDestinationSystem().z());
        assertEquals(3, route.getResult().getTotalJumps());
    }

    @Test
    void calculateRoute_parsesSystemJumpsFromResult() {
        stubJobAndResult(ROUTE_RESULT_JSON);

        NeutronStarRoute route = client.calculateRoute(
                new NeutronStarRouteCalculatorCriteria("Sol", "Sagittarius A*", 60, 50.0, true));

        assertNotNull(route.getResult().getSystemJumps());
        assertEquals(2, route.getResult().getSystemJumps().size());
        NeutronStarSystemJump neutronJump = route.getResult().getSystemJumps().get(1);
        assertTrue(neutronJump.isNeutronStar());
        assertEquals("Swoiwns ZB-J b40-1", neutronJump.getSystem());
    }

    // --- polling ---

    @Test
    @Timeout(15)
    void calculateRoute_pollsUntilResultIsReady() {
        wm.stubFor(post(urlEqualTo("/api/route"))
                .willReturn(aResponse().withStatus(202).withBody("{\"job\":\"" + JOB_ID + "\"}")));

        wm.stubFor(get(urlEqualTo("/api/results/" + JOB_ID))
                .inScenario("polling")
                .whenScenarioStateIs("Started")
                .willReturn(aResponse().withStatus(202).withBody("{\"status\":\"queued\"}"))
                .willSetStateTo("ready"));

        wm.stubFor(get(urlEqualTo("/api/results/" + JOB_ID))
                .inScenario("polling")
                .whenScenarioStateIs("ready")
                .willReturn(okJson(ROUTE_RESULT_JSON)));

        NeutronStarRoute route = client.calculateRoute(
                new NeutronStarRouteCalculatorCriteria("Sol", "Sagittarius A*", 60, 50.0, true));

        assertNotNull(route);
        wm.verify(2, getRequestedFor(urlEqualTo("/api/results/" + JOB_ID)));
    }

    // --- error handling ---

    @Test
    void calculateRoute_returnsNullWhenPostFails() {
        wm.stubFor(post(urlEqualTo("/api/route"))
                .willReturn(aResponse().withStatus(500)));

        NeutronStarRoute route = client.calculateRoute(
                new NeutronStarRouteCalculatorCriteria("Sol", "Sagittarius A*", 60, 50.0, true));

        assertNull(route);
    }

    @Test
    void calculateRoute_returnsNullWhenTheAnswerHasAShapeWeCannotRead() {
        // The old shape, where the route's ends were plain names, read against today's classes: a field
        // that comes back in a shape we do not expect is no route, not an exception out of the command.
        stubJobAndResult("""
                {"job": "%s", "result": {"source_system": "Sol", "destination_system": "Colonia", "total_jumps": 3}}
                """.formatted(JOB_ID));

        NeutronStarRoute route = client.calculateRoute(
                new NeutronStarRouteCalculatorCriteria("Sol", "Colonia", 60, 50.0, false));

        assertNull(route);
    }

    // --- helper ---

    private void stubJobAndResult(String resultJson) {
        wm.stubFor(post(urlEqualTo("/api/route"))
                .willReturn(aResponse().withStatus(202).withBody("{\"job\":\"" + JOB_ID + "\"}")));
        wm.stubFor(get(urlEqualTo("/api/results/" + JOB_ID))
                .willReturn(okJson(resultJson)));
    }
}
