package elite.intel.ai.brain.vega.input;

import elite.intel.db.dao.ConstructionSiteDao.Requirement;
import elite.intel.db.dao.ConstructionSiteDao.Site;
import elite.intel.db.managers.ConstructionSiteManager;
import elite.intel.db.managers.ExoMasteryManager;
import elite.intel.db.managers.RankAndProgressManager;
import elite.intel.db.util.Database;
import elite.intel.gameapi.fuel.RefuelPlan;
import elite.intel.gameapi.fuel.RefuelPlanState;
import elite.intel.gameapi.search.spansh.station.refuel.RefuelStation;
import elite.intel.integration.FrameShiftLink;
import elite.intel.integration.FrameShiftLink.AlertDestination;
import elite.intel.integration.FrameShiftLink.Engineer;
import elite.intel.integration.FrameShiftLink.EngineerAccess;
import elite.intel.integration.FrameShiftLink.FoundEngineers;
import elite.intel.integration.FrameShiftLink.HgeSearch;
import elite.intel.integration.FrameShiftLink.HgeSystem;
import elite.intel.integration.FrameShiftLink.MaterialKind;
import elite.intel.integration.FrameShiftLink.PowerTarget;
import elite.intel.integration.FrameShiftLink.PowerTargets;
import elite.intel.integration.FrameShiftLink.RouteKind;
import elite.intel.integration.FrameShiftLink.SavedRoute;
import elite.intel.integration.FrameShiftLink.ShipBuild;
import elite.intel.integration.FrameShiftLink.TargetPriority;
import elite.intel.integration.FrameShiftLink.TargetType;
import elite.intel.session.PlayerSession;
import elite.intel.session.Position;
import elite.intel.gameapi.journal.events.dto.RankAndProgressDto;
import elite.intel.ui.overlay.BuildEngineeringCard;
import elite.intel.ui.overlay.BuildPartsCard;
import elite.intel.ui.overlay.EngineersCard;
import elite.intel.ui.overlay.FrameShiftRoutesCard;
import elite.intel.ui.overlay.HgeCandidatesCard;
import elite.intel.ui.overlay.LocationBookmarkCard;
import elite.intel.ui.overlay.OverlayOnScreen;
import elite.intel.ui.overlay.PowerTargetsCard;
import elite.intel.ui.overlay.ShipBuildsCard;

import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * The world a routing test needs beyond the game's status flags: a FrameShift Command connected, a list on the
 * overlay, a construction site on the go, a detour for fuel. Many commands are offered only in such a world, and
 * VEGA never shows the model a command it does not offer, so without it their phrases cannot be routed at all.
 * <p>
 * Staged per test and taken down after it, so a list or a connection never leaks into the next test's prompt and
 * changes what the model chooses between. The made-up rows follow the diagnostics seeds ({@code DiagnosticsSeeds}).
 * The database half (the site, the position, the pledge) is written into the run's snapshot of the databases
 * ({@code LiveTestDatabase}), never the commander's own files.
 */
final class RoutingWorld {

    /** Undoes a staged world, newest step first. */
    interface Staged extends AutoCloseable {
        @Override
        void close();
    }

    private static final Staged NOTHING = () -> { };

    private static final String FRAMESHIFT_REGISTRATION = """
            {"version":1,"type":"integration.register","client":"frameshift-command",
             "pages":[{"id":"dashboard","label":"Dashboard"},{"id":"materials","label":"Materials"},
                      {"id":"hge-finder","label":"HGE Finder"},{"id":"ship-builds","label":"Ship Builds"}],
             "tools":[{"name":"frameshift_find_hge","materials":["Military Grade Alloys","Pharmaceutical Isolators"]},
                      {"name":"frameshift_list_builds"},{"name":"frameshift_build_parts"},
                      {"name":"frameshift_build_engineering"},{"name":"frameshift_find_engineer"},
                      {"name":"frameshift_list_power_targets"},{"name":"frameshift_list_routes"},
                      {"name":"frameshift_route_waypoints"},{"name":"frameshift_track_route"},
                      {"name":"frameshift_tactical_hud"},{"name":"frameshift_set_hud_mode"},
                      {"name":"frameshift_mirror"},{"name":"frameshift_capture_seat_position"},
                      {"name":"frameshift_scroll"}]}""";

    /** The commander's world each staged action needs; an action not named here needs only status flags. */
    private enum Scene {
        FRAMESHIFT_CONNECTED, FRAMESHIFT_PLEDGED, SHIP_BUILDS_LISTED, BUILD_PARTS_LISTED, BUILD_ENGINEERING_PLANNED,
        ENGINEERS_LISTED, LIST_ON_OVERLAY, OVERLAY_SHOWING, HGE_CANDIDATES_LISTED, HGE_CANDIDATES_CLOSED, POWER_TARGETS_LISTED, ROUTES_LISTED,
        BOOKMARKS_LISTED, ALERT_DESTINATION, CONSTRUCTION_SITE, AT_CATALOGUED_BODY, REFUEL_DETOUR_PLANNED,
        DETOUR_UNDER_WAY
    }

    private static final Map<String, Scene> SCENES = Map.ofEntries(
            Map.entry("frameshift_open_page", Scene.FRAMESHIFT_CONNECTED),
            Map.entry("frameshift_find_hge", Scene.FRAMESHIFT_CONNECTED),
            Map.entry("show_frameshift_ship_builds", Scene.FRAMESHIFT_CONNECTED),
            Map.entry("get_frameshift_parts_for_current_ship", Scene.FRAMESHIFT_CONNECTED),
            Map.entry("get_frameshift_engineering_for_current_ship", Scene.FRAMESHIFT_CONNECTED),
            Map.entry("find_frameshift_engineer", Scene.FRAMESHIFT_CONNECTED),
            Map.entry("show_frameshift_routes", Scene.FRAMESHIFT_CONNECTED),
            Map.entry("show_frameshift_hud", Scene.FRAMESHIFT_CONNECTED),
            Map.entry("hide_frameshift_hud", Scene.FRAMESHIFT_CONNECTED),
            Map.entry("set_frameshift_hud_layout", Scene.FRAMESHIFT_CONNECTED),
            Map.entry("show_frameshift_hud_layout_for_a_minute", Scene.FRAMESHIFT_CONNECTED),
            Map.entry("control_frameshift_mirror", Scene.FRAMESHIFT_CONNECTED),
            Map.entry("capture_frameshift_seat_position", Scene.FRAMESHIFT_CONNECTED),
            Map.entry("scroll_frameshift_page", Scene.FRAMESHIFT_CONNECTED),
            Map.entry("scroll_list_or_frameshift_page", Scene.FRAMESHIFT_CONNECTED),
            Map.entry("hide_hud_overlay", Scene.OVERLAY_SHOWING),
            Map.entry("move_hud_overlay_to_screen_section", Scene.OVERLAY_SHOWING),
            Map.entry("show_frameshift_power_targets", Scene.FRAMESHIFT_PLEDGED),
            Map.entry("close_ship_builds", Scene.SHIP_BUILDS_LISTED),
            Map.entry("get_parts_for_frameshift_build", Scene.SHIP_BUILDS_LISTED),
            Map.entry("engineer_frameshift_build", Scene.SHIP_BUILDS_LISTED),
            Map.entry("close_build_parts_list", Scene.BUILD_PARTS_LISTED),
            Map.entry("close_build_engineering_list", Scene.BUILD_ENGINEERING_PLANNED),
            Map.entry("navigate_to_next_build_engineer", Scene.BUILD_ENGINEERING_PLANNED),
            Map.entry("find_trader_for_frameshift_engineering", Scene.BUILD_ENGINEERING_PLANNED),
            Map.entry("close_engineers_list", Scene.ENGINEERS_LISTED),
            Map.entry("navigate_to_engineer", Scene.ENGINEERS_LISTED),
            Map.entry("next_list_page", Scene.LIST_ON_OVERLAY),
            Map.entry("previous_list_page", Scene.LIST_ON_OVERLAY),
            Map.entry("navigate_to_list_number", Scene.ENGINEERS_LISTED),
            Map.entry("close_hge_candidates", Scene.HGE_CANDIDATES_LISTED),
            Map.entry("navigate_to_hge_candidate", Scene.HGE_CANDIDATES_LISTED),
            Map.entry("show_hge_candidates", Scene.HGE_CANDIDATES_CLOSED),
            Map.entry("close_power_targets_list", Scene.POWER_TARGETS_LISTED),
            Map.entry("navigate_to_power_target", Scene.POWER_TARGETS_LISTED),
            Map.entry("close_frameshift_routes", Scene.ROUTES_LISTED),
            Map.entry("use_frameshift_route", Scene.ROUTES_LISTED),
            Map.entry("close_location_bookmarks", Scene.BOOKMARKS_LISTED),
            Map.entry("navigate_to_frameshift_destination", Scene.ALERT_DESTINATION),
            Map.entry("dismiss_construction_site", Scene.CONSTRUCTION_SITE),
            Map.entry("find_construction_site_commodity", Scene.CONSTRUCTION_SITE),
            Map.entry("navigate_to_construction_site", Scene.CONSTRUCTION_SITE),
            Map.entry("flag_exo_mastery_system_harvested", Scene.AT_CATALOGUED_BODY),
            Map.entry("set_current_body_exobiology_survey_complete", Scene.AT_CATALOGUED_BODY),
            Map.entry("navigate_to_exo_mastery_site", Scene.AT_CATALOGUED_BODY),
            Map.entry("plot_refuel_stop", Scene.REFUEL_DETOUR_PLANNED),
            Map.entry("replot_route", Scene.DETOUR_UNDER_WAY));

    private RoutingWorld() {
    }

    /**
     * Stages the world {@code actionId} is offered in; returns what takes it down again. Nothing for an action
     * that needs no more than status flags.
     *
     * @throws IllegalStateException when the developer's data cannot give the world (no Exo-Mastery catalogue)
     */
    static Staged stageFor(String actionId) {
        Scene scene = SCENES.get(actionId);
        if (scene == null) return NOTHING;
        Deque<Runnable> undo = new ArrayDeque<>();
        Staged staged = () -> {
            while (!undo.isEmpty()) undo.pop().run();
        };
        try {
            stage(scene, undo);
        } catch (RuntimeException failed) {
            staged.close();
            throw failed;
        }
        return staged;
    }

    private static void stage(Scene scene, Deque<Runnable> undo) {
        switch (scene) {
            case FRAMESHIFT_CONNECTED -> connectFrameShift(undo);
            case FRAMESHIFT_PLEDGED -> {
                connectFrameShift(undo);
                pledge(undo);
            }
            case SHIP_BUILDS_LISTED -> {
                connectFrameShift(undo);
                ShipBuildsCard.getInstance().show(List.of(
                        new ShipBuild("test-1", "Core mining", "anaconda", 1),
                        new ShipBuild("test-2", "Explorer", "python", 2),
                        new ShipBuild("test-3", "Bounty hunter", "krait_mkii", null)));
                undo.push(() -> ShipBuildsCard.getInstance().show(List.of()));
            }
            case BUILD_PARTS_LISTED -> {
                BuildPartsCard.getInstance().show(new BuildPartsCard.ShoppingList("Core mining",
                        List.of(new BuildPartsCard.Stop("Jameson Memorial", "Shinrarta Dezhra",
                                List.of(new BuildPartsCard.Item("Int_Refinery_Size4_Class5", "Refinery 4A")))),
                        List.of()));
                undo.push(() -> BuildPartsCard.getInstance().close());
            }
            case BUILD_ENGINEERING_PLANNED -> {
                BuildEngineeringCard.getInstance().show(new BuildEngineeringCard.Plan("Explorer", 2,
                        List.of(new BuildEngineeringCard.Stop("Felicity Farseer", "Deciat", "Farseer Inc", true,
                                List.of(new BuildEngineeringCard.Module("frameshiftdrive",
                                        "Int_Hyperdrive_Size5_Class5", "FSD_LongRange", 5, null,
                                        "Frame Shift Drive: Increased range G5")))),
                        List.of(), List.of("Datamined Wake Exceptions 4/9"),
                        List.of(new BuildEngineeringCard.Trade(MaterialKind.ENCODED,
                                "6 Core Dynamics Composites → 1 Datamined Wake Exceptions"))));
                undo.push(() -> BuildEngineeringCard.getInstance().close());
            }
            case OVERLAY_SHOWING -> undo.push(OverlayOnScreen.show()::close);
            case LIST_ON_OVERLAY -> {
                stage(Scene.OVERLAY_SHOWING, undo);
                stage(Scene.ENGINEERS_LISTED, undo);
            }
            case ENGINEERS_LISTED -> {
                EngineersCard.getInstance().show(new EngineersCard.Listed(new FoundEngineers(
                        "Int_Hyperdrive_Size5_Class5", "Frame Shift Drive", List.of(
                        new Engineer("Felicity Farseer", "Deciat", 6681123623626L, "Farseer Inc",
                                EngineerAccess.UNLOCKED, 5, 5, 92.4),
                        new Engineer("Mel Brandon", "Luchtaine", null, "The Brig", EngineerAccess.KNOWN, null, 5,
                                21.7))), 5));
                undo.push(() -> EngineersCard.getInstance().show(
                        new EngineersCard.Listed(new FoundEngineers("", "", List.of()), null)));
            }
            case HGE_CANDIDATES_LISTED, HGE_CANDIDATES_CLOSED -> {
                connectFrameShift(undo);
                HgeCandidatesCard.getInstance().show(new HgeSearch("Military Grade Alloys", "Military Grade Alloys", 60,
                        List.of(new HgeSystem("Diaguandri", 18.7), new HgeSystem("Sol", 42.0),
                                new HgeSystem("Lave", 55.1))));
                undo.push(() -> HgeCandidatesCard.getInstance().show(
                        new HgeSearch("Military Grade Alloys", "Military Grade Alloys", 60, List.of())));
                if (scene == Scene.HGE_CANDIDATES_CLOSED) HgeCandidatesCard.getInstance().close();
            }
            case POWER_TARGETS_LISTED -> {
                PowerTargetsCard.getInstance().show(new PowerTargetsCard.Listed(new PowerTargets(3, List.of(
                        new PowerTarget("Diaguandri", 670417429889L, TargetPriority.HIGH, TargetType.ACQUISITION,
                                18.7),
                        new PowerTarget("Sol", 10477373803L, TargetPriority.NORMAL, TargetType.UNDERMINING, 42.0),
                        new PowerTarget("Lave", null, TargetPriority.LOW, null, null))), "Aisling Duval"));
                undo.push(() -> PowerTargetsCard.getInstance().show(
                        new PowerTargetsCard.Listed(new PowerTargets(0, List.of()), null)));
            }
            case ROUTES_LISTED -> {
                connectFrameShift(undo);
                FrameShiftRoutesCard.getInstance().show(List.of(
                        new SavedRoute("test-1", "Bubble to Colonia", RouteKind.CARRIER, "Sol", "Colonia", 46),
                        new SavedRoute("test-2", "Core run", RouteKind.NEUTRON, "Sol", "Sagittarius A*", 12)));
                undo.push(() -> FrameShiftRoutesCard.getInstance().show(List.of()));
            }
            case BOOKMARKS_LISTED -> {
                LocationBookmarkCard.getInstance().open();
                undo.push(() -> LocationBookmarkCard.getInstance().close());
            }
            case ALERT_DESTINATION -> {
                FrameShiftLink.getInstance().holdAlertDestination(
                        new AlertDestination(Database.currentCommander(), "Diaguandri", 670417429889L));
                undo.push(() -> FrameShiftLink.getInstance().forgetAlertDestination());
            }
            case CONSTRUCTION_SITE -> constructionSite(undo);
            case AT_CATALOGUED_BODY -> atCataloguedBody(undo);
            case REFUEL_DETOUR_PLANNED -> {
                RefuelPlanState state = RefuelPlanState.getInstance();
                Optional<RefuelPlan> before = state.plan();
                state.setPlan(new RefuelPlan.Detour(
                        new RefuelStation("Wolf 359", "Lomas Orbiter", "Coriolis Starport", 7.9, 312), 2, "Sol", 6));
                undo.push(() -> state.setPlan(before.orElse(null)));
            }
            case DETOUR_UNDER_WAY -> {
                RefuelPlanState state = RefuelPlanState.getInstance();
                state.startDetour("Colonia", "Wolf 359");
                // A route plotted to anywhere but the stop ends the detour - see RefuelPlanState.onRoutePlotted.
                undo.push(() -> state.onRoutePlotted(""));
            }
        }
    }

    /**
     * Registers a FrameShift Command that offers every tool, as its socket would. Disconnected as by us, which is
     * not announced; the connection itself is announced to the Mouth, which no routing run starts.
     */
    private static void connectFrameShift(Deque<Runnable> undo) {
        FrameShiftLink link = FrameShiftLink.getInstance();
        if (link.isConnected()) return;
        FrameShiftLink.Peer peer = text -> { };
        link.onMessage(peer, FRAMESHIFT_REGISTRATION);
        if (!link.isConnected()) throw new IllegalStateException("FrameShift refused the test registration");
        undo.push(() -> link.onClose(peer, false));
    }

    private static void pledge(Deque<Runnable> undo) {
        RankAndProgressManager ranks = RankAndProgressManager.getInstance();
        RankAndProgressDto dto = ranks.get();
        if (dto.isPledged()) return;
        String before = dto.getPledgedToPower();
        dto.setPledgedToPower("Aisling Duval");
        ranks.save(dto);
        undo.push(() -> {
            RankAndProgressDto now = ranks.get();
            now.setPledgedToPower(before);
            ranks.save(now);
        });
    }

    /**
     * A colony depot landed at minutes ago with materials still to deliver, made current as landing at it would.
     * The manifest's shape is a real depot's from the journals; the site is made up.
     */
    private static void constructionSite(Deque<Runnable> undo) {
        ConstructionSiteManager sites = ConstructionSiteManager.getInstance();
        Site previous = sites.currentSite();
        long marketId = 3_999_000_001L;
        Site site = new Site();
        site.setMarketId(marketId);
        site.setStationName("Orbital Construction Site: Test Gateway");
        site.setStarSystem("Hyades Sector NR-V b2-2");
        site.setSystemAddress(5_070_074_422_609L);
        site.setProgress(0.47);
        site.setVisitedAt(Instant.now().toString());
        sites.save(site, List.of(
                requirement(marketId, "aluminium", "Aluminium", 921, 400, 3239),
                requirement(marketId, "steel", "Steel", 1200, 0, 1520),
                requirement(marketId, "ceramiccomposites", "Ceramic Composites", 86, 86, 724),
                requirement(marketId, "computercomponents", "Computer Components", 13, 0, 1112)));
        undo.push(() -> {
            sites.dismissCurrent();
            if (previous != null) sites.arrivedAt(previous.getMarketId(), previous.getVisitedAt());
        });
    }

    private static Requirement requirement(long marketId, String symbol, String name, int required, int provided,
                                           long payment) {
        Requirement requirement = new Requirement();
        requirement.setMarketId(marketId);
        requirement.setSymbol(symbol);
        requirement.setGameName(name);
        requirement.setRequiredAmount(required);
        requirement.setProvidedAmount(provided);
        requirement.setPayment(payment);
        return requirement;
    }

    /** Puts the ship at a body of the Exo-Mastery catalogue with biology still to sample. */
    private static void atCataloguedBody(Deque<Runnable> undo) {
        ExoMasteryManager exoMastery = ExoMasteryManager.getInstance();
        if (!exoMastery.isEnabled()) {
            throw new IllegalStateException("No Exo-Mastery catalogue is loaded in this install: load one to "
                    + "route the commands it offers");
        }
        var site = exoMastery.richestRemaining();
        var body = exoMastery.remainingBodiesIn(site.systemAddress()).getFirst();
        PlayerSession session = PlayerSession.getInstance();
        Optional<Position> before = session.position();
        session.moveTo(new Position(site.systemAddress(), site.starSystem(), body.bodyId()));
        undo.push(() -> before.ifPresent(session::moveTo));
    }
}
