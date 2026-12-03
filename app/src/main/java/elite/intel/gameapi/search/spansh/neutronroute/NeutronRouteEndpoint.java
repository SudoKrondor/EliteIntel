package elite.intel.gameapi.search.spansh.neutronroute;

import com.google.gson.annotations.SerializedName;

/**
 * One end of a Spansh neutron route, as its result names it.
 * <p>
 * WHY a record and not a string: Spansh used to answer {@code "source_system": "Sol"}, and since
 * December 2026 it answers {@code "source_system": {"id64": ..., "name": "Sol", "x": ..., "y": ..., "z": ...}}.
 * A string field threw on the new shape and failed every neutron plot.
 */
public record NeutronRouteEndpoint(
        @SerializedName("name") String name,
        @SerializedName("id64") long systemAddress,
        @SerializedName("x") double x,
        @SerializedName("y") double y,
        @SerializedName("z") double z
) {
}
