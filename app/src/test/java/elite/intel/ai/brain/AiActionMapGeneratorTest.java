package elite.intel.ai.brain;

import elite.intel.ai.brain.actions.handlers.commands.CommandRegistry;
import elite.intel.ai.brain.actions.handlers.commands.builtin.IgnoreNonsensicalInputCommand;
import elite.intel.ai.brain.actions.handlers.commands.custom.CustomCommandDefinition;
import elite.intel.ai.brain.actions.handlers.commands.custom.CustomCommandRegistry;
import elite.intel.ai.brain.actions.handlers.queries.GeneralConversationQuery;
import elite.intel.ai.brain.actions.handlers.queries.QueryRegistry;
import elite.intel.db.util.Database;
import elite.intel.i18n.Language;
import elite.intel.session.Status;
import elite.intel.session.SystemSession;
import elite.intel.util.Cypher;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.*;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Composition + ordering tests for the parallel {@link AiActionMapGenerator}.
 * <p>
 * Composition is checked against a frozen SNAPSHOT of the built-in action id set (language pinned
 * to EN in {@link #bootstrap()} for determinism). Only the built-in ids are compared: the floating
 * additions (mode fallback) and custom-command keys are excluded, since they vary
 * by session mode and by the custom commands in the database. Comparison is by id SET only - not phrases
 * (language-dependent) and not order (covered by {@link #carrierClusterOrderInvariant()}).
 */
class AiActionMapGeneratorTest {

    @BeforeAll
    static void bootstrap() {
        // Lightweight headless bootstrap WITHOUT HeadlessBootstrap.start() (no LLM endpoint, no sleep).
        Cypher.initializeKey();
        Database.init().close();
        CommandRegistry.getInstance().load();
        QueryRegistry.getInstance().load();
        CustomCommandRegistry.getInstance().load();
        // Pin language so the built-in id snapshot is deterministic regardless of persisted aiLanguage.
        SystemSession.getInstance().setLanguage(Language.EN);
    }

    /**
     * Frozen snapshot of the built-in action ids the generator must produce on EN.
     * Excludes floating additions (general_conversation / ignore_nonsensical_input)
     * and custom-command ids. Regenerate via the dump diagnostic if the built-in set legitimately
     * changes.
     * <p>
     * This snapshot previously excluded transfer_power_to_ship_systems, described as "intentionally
     * absent on EN (RU-only alias, no EN bundle key)". That was not intentional: the generator only
     * emits actions that have aliases in the active language, so the command was unreachable for every
     * English-speaking commander. The English aliases now exist and it belongs in the set.
     */
    private static final List<String> SNAPSHOT_BUILTIN_IDS = List.of(
            // The HUD overlay itself: show, close, and move it around the monitor by compass section.
            "show_hud_overlay",
            "hide_hud_overlay",
            "move_hud_overlay_to_screen_section",
            // Jukebox: the commander's own music. Always offered - with an empty playlist these answer
            "bookmark_current_location",
            "close_location_bookmarks",
            "delete_location_bookmark",
            "navigate_to_location_bookmark",
            "next_list_page",
            "previous_list_page",
            "show_location_bookmarks",
            // "there is no music yet" rather than being withdrawn, which would have VEGA claim it
            // has no such function.
            "play_music",
            "pause_music_playback",
            "skip_to_next_music_track",
            "play_previous_music_track",
            "shuffle_music_tracks",
            "play_music_track_by_name",
            "restart_music_playlist_from_first_track",
            "activate_ui_control",
            "add_mining_target",
            "allow_star_system_in_searches_again",
            "calculate_fleet_carrier_route",
            "calculate_neutron_star_route",
            "calculate_trade_route",
            "cancel_navigation",
            "cancel_trade_route",
            "clear_active_missions",
            "clear_fleet_carrier_route",
            "clear_mining_targets",
            "clear_neutron_route",
            "clear_reminders",
            "cycle_next_page",
            "cycle_next_panel",
            "cycle_previous_page",
            "cycle_previous_panel",
            "decrease_speed",
            "delete_codex_entry",
            "deploy_chaff",
            "deploy_fighter",
            "deploy_hardpoints",
            "deploy_heat_sink",
            "deploy_landing_gear",
            "deploy_shield_cell",
            "deploy_vehicle_srv",
            "disembark",
            "dismiss_ship_to_orbit",
            "display_fleet_carrier_management_panel",
            "display_open_galaxy_map",
            "display_open_system_map",
            "display_radar_panel",
            "drive_assist",
            "drop_from_super_cruise",
            "enter_fleet_carrier_destination",
            "enter_super_cruise",
            "equalize_power",
            "exclude_star_system_from_searches",
            "exit_close",
            "fighter_attack_target",
            "fighter_defend",
            "fighter_fire_at_will",
            "fighter_hold_fire",
            "fighter_return_to_ship",
            "find_where_to_collect_raw_material",
            "find_commodity",
            "find_where_to_sell_commodity",
            "find_fuel_station",
            // Refuel stops for a ship without a fuel scoop: offered only while a detour is planned or under way.
            "plot_refuel_stop",
            "replot_route",
            "find_shipyard_selling_ship",
            "find_mission_commodity",
            "find_construction_site_commodity",
            "navigate_to_construction_site",
            "dismiss_construction_site",
            "set_current_body_exobiology_survey_complete",
            "navigate_to_exo_mastery_site",
            "flag_exo_mastery_system_harvested",
            "find_encoded_material_trader",
            "find_guardian_technology_broker",
            "find_bounty_hunting_ground",
            "find_conflict_zone_for_combat_bonds",
            // FrameShift Command integration: in the map always, offered only while FrameShift is connected.
            "frameshift_open_page",
            // The FrameShift HGE search, and the numbered candidate list it leaves on the overlay.
            "frameshift_find_hge",
            "navigate_to_hge_candidate",
            "navigate_to_list_number",
            "show_hge_candidates",
            "close_hge_candidates",
            // FrameShift ship builds: the numbered list, shopping for one, and the shopping list it leaves.
            "show_frameshift_ship_builds",
            "get_parts_for_frameshift_build",
            "get_frameshift_parts_for_current_ship",
            "close_ship_builds",
            "close_build_parts_list",
            "engineer_frameshift_build",
            "get_frameshift_engineering_for_current_ship",
            "find_trader_for_frameshift_engineering",
            "close_build_engineering_list",
            "navigate_to_next_build_engineer",
            "find_frameshift_engineer",
            "navigate_to_engineer",
            "close_engineers_list",
            "navigate_to_frameshift_destination",
            "show_frameshift_power_targets",
            "navigate_to_power_target",
            "close_power_targets_list",
            // FrameShift saved routes: the numbered list, flying one, and its pages.
            "show_frameshift_routes",
            "use_frameshift_route",
            "close_frameshift_routes",
            // FrameShift's Tactical HUD, the whole of it, hidden and shown, and its layout, saved or for a minute.
            "hide_frameshift_hud",
            "show_frameshift_hud",
            "set_frameshift_hud_layout",
            "show_frameshift_hud_layout_for_a_minute",
            // FrameShift's window in the VR cockpit, and the seat position it is placed from.
            "control_frameshift_mirror",
            "capture_frameshift_seat_position",
            "scroll_frameshift_page",
            "scroll_list_or_frameshift_page",
            "find_powerplay_conflict_zone_for_merits",
            "find_pirate_massacre_missions",
            "find_human_technology_broker",
            "find_manufactured_material_trader",
            "find_mining_site",
            "find_nearest_fleet_carrier",
            "find_raw_material_trader",
            "find_record_cleaner",
            "find_vista_genomics",
            "forget_hunting_ground",
            "increase_speed",
            "interrupt",
            "jump_to_hyperspace",
            "launch_ship_detach_from_station",
            "monetize_route",
            "navigate_from_memory",
            "navigate_to_bio_sample_codex_entry",
            "navigate_to_coordinates",
            "navigate_to_fleet_carrier",
            "navigate_to_home_system",
            "navigate_to_landing_zone",
            "navigate_to_active_mission",
            "navigate_to_next_trade_stop",
            "navigate_to_pirate_mission_provider",
            "navigate_to_pirate_mission_target",
            "navigate_to_squadron_carrier",
            "navigate_to_star_system_or_place_named_aloud",
            "open_fss_scan_system",
            "plot_route_next_neutron_star_waypoint",
            "query_bio_scans_and_samples_in_star_system",
            "query_biome_analysis",
            "query_cargo_hold_contents",
            "query_carrier_departure_eta",
            "query_construction_site_progress",
            "query_carrier_status",
            "query_carrier_voyage",
            "query_carriers",
            "query_current_location",
            "query_distance_to_bio_sample",
            "query_distance_to_body",
            "query_distance_to_bubble_earth_sol_civilization",
            "query_distance_to_carrier",
            "query_exobiology_samples",
            "query_exploration_profits",
            "query_fsd_target",
            "query_geo_signals",
            "query_last_scan",
            "query_local_outfitting",
            "query_markets",
            "query_material_inventory",
            "query_missions_and_rewards",
            "query_pirate_mission",
            "query_planet_materials",
            "query_player_profile_rank_progress",
            "query_population",
            "query_reminder",
            "query_ship_loadout",
            "query_ship_route_remaining_jumps",
            "query_signals_in_star_system",
            "query_station_details",
            "query_stations",
            "query_stellar_objects",
            "query_system_security",
            "query_time",
            "query_total_bounties",
            "query_trade_profile",
            "query_trade_route",
            "query_vega_self_diagnostic",
            "recover_srv_vehicle_get_on_board_ship",
            "launch_deploy_nomad",
            "remove_mining_target",
            "request_docking",
            "reset_head_look_ahead",
            "retract_hardpoints",
            "retract_landing_gear",
            "return_to_surface",
            "run_discovery_scan",
            "scan_journals_for_hunting_grounds",
            "select_fire_group_by_nato",
            "set_carrier_fuel_reserve",
            "set_home_system",
            "set_optimal_speed",
            "set_reminder",
            "set_speed_100",
            "set_speed_25",
            "set_speed_50",
            "set_speed_75",
            "set_speed_to_zero_0_stop_ship",
            "set_timed_reminder",
            "show_chat_comms_panel",
            "show_central_panel",
            "show_contacts_panel",
            "show_crew_panel",
            "show_email_inbox_panel",
            "show_fighter_panel",
            "show_fire_groups_panel",
            "show_history_panel",
            "show_internal_panel",
            "show_inventory_panel",
            "show_modules_panel",
            "show_navigation_panel",
            "show_social_panel",
            "show_squadron_panel",
            "show_station_services_panel",
            "show_status_panel",
            "show_storage_panel",
            "show_transactions_panel",
            "sleep_ignore_do_not_monitor",
            "switch_to_analysis_mode",
            "switch_to_combat_mode",
            "target_destination",
            "target_hostile_highest_threat",
            "target_subsystem",
            "target_wingman_1",
            "target_wingman_2",
            "target_wingman_3",
            "taxi_to_landing_pad",
            "toggle_all_announcements",
            "toggle_cargo_scoop",
            "toggle_cargo_scoop_pickup_announcements",
            "toggle_discovery_announcements",
            "toggle_lights_on_off",
            "toggle_mining_announcements",
            "toggle_night_vision_on_off",
            "toggle_planetary_approach_announcements",
            "toggle_radar_announcements",
            "toggle_radio",
            "toggle_route_announcements",
            "trade_profile_set_budget",
            "trade_profile_set_max_distance",
            "trade_profile_set_max_stops",
            "trade_profile_toggle_permit_systems",
            "trade_profile_toggle_planetary_ports",
            "trade_profile_toggle_prohibited_cargo",
            "trade_profile_toggle_strongholds",
            "transfer_power_to_engines",
            "transfer_power_to_shields",
            "transfer_power_to_ship_systems",
            "transfer_power_to_weapons",
            "wakeup",
            "wing_nav_lock"
    );

    @Test
    void snapshotBuiltinComposition() {
        Map<String, String> m = new AiActionMapGenerator().generate(
                Status.getInstance(), true,
                SystemSession.getInstance().conversationalModeOn());

        // Floating additions vary by session mode / are machine-only - excluded from the built-in snapshot.
        Set<String> floating = new HashSet<>(Arrays.asList(
                GeneralConversationQuery.ID,
                IgnoreNonsensicalInputCommand.ID));
        // Custom-command keys come from the commander's own database - excluded for portability.
        Set<String> custom =
                CustomCommandRegistry.getInstance().routable().stream()
                        .map(CustomCommandDefinition::getActionKey)
                        .collect(Collectors.toSet());

        Set<String> actualBuiltin = m.values().stream()
                .filter(v -> !floating.contains(v) && !custom.contains(v))
                .collect(Collectors.toSet());

        Set<String> expected = new HashSet<>(SNAPSHOT_BUILTIN_IDS);
        Set<String> missing = new TreeSet<>(expected);
        missing.removeAll(actualBuiltin);
        Set<String> unexpected = new TreeSet<>(actualBuiltin);
        unexpected.removeAll(expected);
        assertTrue(missing.isEmpty() && unexpected.isEmpty(),
                "Built-in composition drift. Missing (snapshot, not generated): "
                        + missing + " ; Unexpected (generated, not in snapshot): " + unexpected);
    }

    /**
     * Verifies the 'before' ordering hints on the carrier-cluster annotations produce the
     * expected relative order in the generated map (mirrors the legacy "declared early" wins).
     * Checks RELATIVE positions only, not absolute indices nor the whole map. Sources must be
     * present; targets are guarded (a target may be filtered out of the EN composition).
     */
    @Test
    void carrierClusterOrderInvariant() {
        Map<String, String> actual = new AiActionMapGenerator()
                .generate(Status.getInstance(), true,
                        SystemSession.getInstance().conversationalModeOn());

        List<String> order = new ArrayList<>(actual.values());

        requireBefore(order, "find_nearest_fleet_carrier", "navigate_to_fleet_carrier");

        String status = "query_carrier_status";
        requireBefore(order, status, "query_carrier_voyage");
        requireBefore(order, status, "query_carrier_departure_eta");
        requireBefore(order, status, "query_distance_to_carrier");
        requireBefore(order, status, "calculate_fleet_carrier_route");
        requireBefore(order, status, "enter_fleet_carrier_destination");
        requireBefore(order, status, "set_carrier_fuel_reserve");
    }

    /** Source must exist; target is guarded (skip if filtered out of the composition). */
    private static void requireBefore(List<String> order, String src, String dst) {
        int s = order.indexOf(src);
        assertTrue(s >= 0, "source id missing from generated map: " + src);
        int d = order.indexOf(dst);
        if (d < 0) return; // target absent (filtered by composition) - edge not checked
        assertTrue(s < d, "expected '" + src + "' before '" + dst + "' but got positions " + s + " >= " + d);
    }
}
