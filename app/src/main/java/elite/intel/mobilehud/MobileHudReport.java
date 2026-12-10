package elite.intel.mobilehud;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonParseException;
import elite.intel.db.dao.MobileHudDao.Device;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.StringJoiner;

/**
 * The phone HUD's side of the support bundle, carried as {@value #REPORT_ENTRY}: the switch, the server, the phones
 * turned away lately, and what each paired phone last said about itself (its diagnostics, see the protocol spec).
 * <p>
 * WHY: "the phone app does not connect" is a report nothing else in a bundle can answer. The application log keeps
 * only errors, the phone's own view never reaches the PC while it fails, and the commander cannot tell a firewall from
 * a guest network. A phone counts what went wrong and says so the next time it gets through, and the PC keeps it.
 * <p>
 * Phones are numbered, never named: the name a phone gives itself is often its owner's ("Alex's Pixel"), and the
 * model says what a bug report needs. Times are local, like the application log's.
 */
public final class MobileHudReport {

    public static final String REPORT_ENTRY = "mobile-hud.txt";

    /** The {@code client} our Android app sends in {@code hud.pair} and {@code hud.hello}. */
    static final String OUR_CLIENT = "elite-intel-android";

    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private MobileHudReport() {
    }

    /**
     * Reads the paired phones from the database, so the bundle worker calls it, not the EDT.
     */
    public static String render() {
        MobileHudServer server = MobileHudServer.getInstance();
        return describe(server.state(), server.devices(), server.recentRefusals(), server.advertisedOn(),
                ZoneId.systemDefault());
    }

    static String describe(MobileHudServer.State state, List<Device> devices, List<MobileHudServer.Refusal> refusals,
                           List<String> advertised, ZoneId zone) {
        StringBuilder text = new StringBuilder("Phone HUD (Vega tab > OVERLAY SETUP > MOBILE APP)\n")
                .append("Switch: ").append(state.enabled() ? "on" : "off").append('\n');
        if (state.enabled()) {
            text.append("Server: ").append(state.listening() ? "listening on port " + state.port() : "not listening");
            if (!state.servicesRunning()) text.append(" - services stopped");
            else if (state.problem() != null) text.append(" - ").append(state.problem());
            text.append('\n')
                    .append("Addresses in the QR code, best first: ").append(list(state.addresses())).append('\n')
                    .append("Advertised over mDNS on: ").append(list(advertised)).append('\n');
            if (!state.publicNetworks().isEmpty()) {
                text.append("Windows treats these networks as Public (firewall usually blocks phones): ")
                        .append(list(state.publicNetworks())).append('\n');
            }
            text.append("Phones connected now: ").append(state.connectedDevices().size()).append('\n');
        }

        text.append("\nPhones turned away lately, newest first:\n");
        if (refusals.isEmpty()) text.append("  none since Elite Intel started\n");
        refusals.forEach(refusal -> text.append("  ").append(time(refusal.at(), zone))
                .append("  from ").append(refusal.from())
                .append("  ").append(refusal.code()).append(' ').append(refusal.reason()).append('\n'));

        text.append("\nPaired phones (").append(devices.size()).append("):\n");
        if (devices.isEmpty()) text.append("  none\n");
        for (int i = 0; i < devices.size(); i++) {
            describe(text, i + 1, devices.get(i), state.connectedDevices(), zone);
        }
        return text.toString();
    }

    private static void describe(StringBuilder text, int number, Device device, Set<String> connected, ZoneId zone) {
        text.append("  Phone ").append(number).append(": paired ").append(time(device.pairedAt(), zone))
                .append(", last connected ").append(device.lastSeen() > 0 ? time(device.lastSeen(), zone) : "never")
                .append(connected.contains(device.tokenHash()) ? ", connected now" : "").append('\n');
        JsonObject said = parse(device.diagnostics());
        if (said == null) {
            text.append("    no details: it has not connected since this PC began keeping them\n");
            return;
        }
        // Rows kept before the client was recorded have none; ours was the only one then.
        String client = said.has("client") ? string(said, "client") : OUR_CLIENT;
        text.append("    ").append(client).append(' ').append(string(said, "app"))
                .append(OUR_CLIENT.equals(client) ? "" : " (not ours: someone else's app)");
        if (!said.has("model")) {
            text.append(", sent no details about itself\n");
            return;
        }
        text.append(" on ").append(string(said, "model")).append(platform(said));
        if (said.has("tier")) {
            text.append(", effects ").append(string(said, "tier"))
                    .append(!said.has("shader") || bool(said, "shader") ? "" : " (shader failed)");
        }
        text.append(", screen ").append(string(said, "screen")).append('\n')
                .append("    network ").append(strings(said, "network"))
                .append(", local network permission ").append(bool(said, "localNetwork") ? "allowed" : "REFUSED")
                .append(", reached the PC at ").append(string(said, "address"))
                .append(" (address ").append(number(said, "addressIndex") + 1).append(" of its list, ")
                .append(string(said, "foundBy")).append(")\n");
        JsonObject failures = said.has("failures") && said.get("failures").isJsonObject()
                ? said.getAsJsonObject("failures") : new JsonObject();
        if (failures.isEmpty()) {
            text.append("    no failed attempts before that connection\n");
        } else {
            StringJoiner counts = new StringJoiner(", ");
            for (Map.Entry<String, JsonElement> failure : failures.entrySet()) {
                counts.add(failure.getKey() + " x" + failure.getValue().getAsString());
            }
            text.append("    before that connection: ").append(counts)
                    .append(" over ").append(number(said, "failingForS")).append(" s\n");
        }
    }

    /**
     * The phone's OS as its client named it: ours sends {@code android} and {@code sdk}, an iOS one {@code ios}.
     */
    private static String platform(JsonObject said) {
        if (said.has("android")) return ", Android " + string(said, "android") + " (API " + string(said, "sdk") + ")";
        if (said.has("ios")) return ", iOS " + string(said, "ios");
        return "";
    }

    private static JsonObject parse(String json) {
        if (json == null || json.isBlank()) return null;
        try {
            JsonElement element = JsonParser.parseString(json);
            return element.isJsonObject() ? element.getAsJsonObject() : null;
        } catch (JsonParseException e) {
            return null;
        }
    }

    private static String string(JsonObject json, String field) {
        JsonElement value = json.get(field);
        return value != null && value.isJsonPrimitive() ? value.getAsString() : "?";
    }

    private static boolean bool(JsonObject json, String field) {
        JsonElement value = json.get(field);
        return value != null && value.isJsonPrimitive() && value.getAsJsonPrimitive().isBoolean() && value.getAsBoolean();
    }

    private static long number(JsonObject json, String field) {
        JsonElement value = json.get(field);
        try {
            return value != null && value.isJsonPrimitive() ? value.getAsLong() : 0;
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private static String strings(JsonObject json, String field) {
        JsonElement value = json.get(field);
        if (value == null || !value.isJsonArray() || value.getAsJsonArray().isEmpty()) return "none";
        StringJoiner joined = new StringJoiner("+");
        value.getAsJsonArray().forEach(item -> joined.add(item.getAsString()));
        return joined.toString();
    }

    private static String list(List<String> items) {
        return items.isEmpty() ? "none" : String.join(", ", items);
    }

    private static String time(long epochMillis, ZoneId zone) {
        return TIME.format(Instant.ofEpochMilli(epochMillis).atZone(zone));
    }
}
