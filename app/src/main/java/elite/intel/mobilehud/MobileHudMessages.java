package elite.intel.mobilehud;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import elite.intel.ui.overlay.HudDeck;
import elite.intel.ui.overlay.HudLine;
import elite.intel.ui.overlay.HudObjective;
import elite.intel.ui.overlay.HudOverlayColor;
import elite.intel.ui.overlay.HudPage;
import elite.intel.ui.overlay.HudRow;

import java.awt.Color;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Map;

/**
 * The phone HUD's messages, as JSON text: every one the PC sends, and the few it reads.
 * <p>
 * The format is the API anyone building another client works from ({@code docs/integration/MobileHudProtocol.md}),
 * so it lives here and nowhere else. Kept free of sockets so it can be tested against the protocol's example files,
 * which the Android app's tests read too: the two ends cannot drift apart without one of them failing.
 */
public final class MobileHudMessages {

    /**
     * Bumped only when a message changes in a way an older client would misread. A new field, row kind, state or
     * colour role does not bump it: clients ignore what they do not know.
     */
    public static final int VERSION = 1;

    /**
     * The most UTF-8 bytes a line's text may take on the wire, so one long answer cannot fill a phone's screen.
     */
    static final int LINE_TEXT_MAX_BYTES = 900;
    private static final String CUT = "\u2026";

    private MobileHudMessages() {
    }

    // -- server -> client ------------------------------------------------------

    static String welcome(String serverVersion, String language, String pc) {
        JsonObject message = message("hud.welcome");
        message.addProperty("server", "elite-intel");
        message.addProperty("serverVersion", serverVersion);
        message.addProperty("language", language);
        message.addProperty("pc", pc);
        return message.toString();
    }

    static String paired(String token) {
        JsonObject message = message("hud.paired");
        message.addProperty("token", token);
        return message.toString();
    }

    /**
     * Every role in {@code palette}, as {@code RRGGBB}.
     */
    static String palette(Map<HudOverlayColor, Color> palette) {
        JsonObject colors = new JsonObject();
        for (HudOverlayColor role : HudOverlayColor.values()) {
            Color color = palette.get(role);
            if (color != null) colors.addProperty(role.wireName(), HudOverlayColor.hex(color));
        }
        JsonObject message = message("hud.palette");
        message.add("colors", colors);
        return message.toString();
    }

    static String state(boolean inGame) {
        JsonObject message = message("hud.state");
        message.addProperty("inGame", inGame);
        return message.toString();
    }

    /**
     * The whole deck, every time: cards are small, and a client that missed a change is right again with the next one.
     */
    static String cards(HudDeck deck) {
        JsonObject message = message("hud.cards");
        deck.live().ifPresentOrElse(live -> message.addProperty("live", live.id()), () -> message.add("live", null));
        JsonArray cards = new JsonArray();
        deck.cards().forEach(card -> cards.add(card(card)));
        message.add("cards", cards);
        return message.toString();
    }

    private static JsonObject card(HudObjective card) {
        JsonObject json = new JsonObject();
        json.addProperty("id", card.id());
        json.addProperty("title", nonNull(card.title()));
        json.addProperty("subtitle", nonNull(card.subtitle()));
        JsonArray rows = new JsonArray();
        card.rows().forEach(row -> rows.add(row(row)));
        json.add("rows", rows);
        HudPage page = card.page();
        if (page != null) {
            int count = card.rows().size();
            JsonObject window = new JsonObject();
            window.addProperty("first", page.firstRow(count));
            window.addProperty("size", page.rowsShown(count));
            json.add("page", window);
        }
        return json;
    }

    private static JsonObject row(HudRow row) {
        JsonObject json = new JsonObject();
        if (row.hasProgress()) {
            json.addProperty("kind", "progress");
            json.addProperty("label", nonNull(row.label()));
            json.addProperty("current", row.current());
            json.addProperty("max", row.max());
        } else {
            json.addProperty("kind", row.hasTrack() ? "track" : "value");
            json.addProperty("label", nonNull(row.label()));
            json.addProperty("value", nonNull(row.value()));
            if (row.hasTrack()) {
                JsonArray track = new JsonArray();
                row.track().forEach(stop -> track.add(state(stop)));
                json.add("track", track);
            }
        }
        json.addProperty("state", state(row.state()));
        return json;
    }

    private static String state(HudRow.State state) {
        return (state == null ? HudRow.State.NORMAL : state).name().toLowerCase(Locale.ROOT);
    }

    static String line(HudLine line) {
        JsonObject message = message("hud.line");
        message.addProperty("id", line.id());
        message.addProperty("speaker", switch (line.speaker()) {
            case COMMANDER -> "user";
            case AI -> "ai";
        });
        message.addProperty("name", nonNull(line.name()));
        message.addProperty("text", cut(nonNull(line.text()), LINE_TEXT_MAX_BYTES));
        return message.toString();
    }

    /**
     * {@code text} if it fits in {@code maxBytes} of UTF-8, otherwise as much of it as fits with an ellipsis after
     * it, never splitting a character.
     */
    static String cut(String text, int maxBytes) {
        if (text.getBytes(StandardCharsets.UTF_8).length <= maxBytes) return text;
        int budget = maxBytes - CUT.getBytes(StandardCharsets.UTF_8).length;
        int bytes = 0;
        int end = 0;
        while (end < text.length()) {
            int codePoint = text.codePointAt(end);
            int size = new String(Character.toChars(codePoint)).getBytes(StandardCharsets.UTF_8).length;
            if (bytes + size > budget) break;
            bytes += size;
            end += Character.charCount(codePoint);
        }
        return text.substring(0, end).stripTrailing() + CUT;
    }

    /**
     * Which button the phone shows, and how it looks: Sleep/Wake in hands-free mode, push-to-talk in push-to-talk mode.
     */
    static String voice(boolean pushToTalk, boolean asleep) {
        JsonObject message = message("hud.voice");
        message.addProperty("mode", pushToTalk ? "ptt" : "handsFree");
        message.addProperty("asleep", asleep);
        return message.toString();
    }

    static String ping(long millis) {
        JsonObject message = message("hud.ping");
        message.addProperty("t", millis);
        return message.toString();
    }

    private static JsonObject message(String type) {
        JsonObject message = new JsonObject();
        message.addProperty("version", VERSION);
        message.addProperty("type", type);
        return message;
    }

    private static String nonNull(String text) {
        return text == null ? "" : text;
    }

    // -- client -> server ------------------------------------------------------

    /**
     * A message from a phone.
     *
     * @param version       the protocol version the phone speaks
     * @param type          {@code hud.pair}, {@code hud.hello}, {@code hud.pong}, {@code hud.sleep} or {@code hud.ptt}
     * @param code          the pairing code, for {@code hud.pair}
     * @param token         the device token, for {@code hud.hello}
     * @param device        the name the phone gives itself, for {@code hud.pair}
     * @param client        the client program, e.g. {@code elite-intel-android}
     * @param clientVersion that program's version
     * @param diagnostics   what the phone says about itself, for {@code hud.pair} and {@code hud.hello}: kept for the
     *                      support bundle, never acted on. Null when absent, not an object, or longer than
     *                      {@link #DIAGNOSTICS_MAX_CHARS}
     * @param asleep        the Sleep/Wake gate asked for, for {@code hud.sleep}; null when absent or not a boolean
     * @param held          the push-to-talk button is down, for {@code hud.ptt}; null when absent or not a boolean
     */
    record ClientMessage(int version, String type, String code, String token, String device, String client,
                         String clientVersion, JsonObject diagnostics, Boolean asleep, Boolean held) {
    }

    /**
     * A phone's diagnostics are a dozen short fields. Anything much longer is not a phone of ours, and is not stored.
     */
    static final int DIAGNOSTICS_MAX_CHARS = 4096;

    /**
     * Thrown for text that is not a message a phone may send. The connection is closed with {@code bad message}.
     */
    static final class BadMessage extends Exception {
        BadMessage(String why) {
            super(why);
        }
    }

    static ClientMessage parse(String text) throws BadMessage {
        JsonObject json;
        try {
            JsonElement element = JsonParser.parseString(text);
            if (!element.isJsonObject()) throw new BadMessage("not a JSON object");
            json = element.getAsJsonObject();
        } catch (JsonParseException | IllegalStateException e) {
            throw new BadMessage("not JSON");
        }
        String type = string(json, "type");
        if (type == null) throw new BadMessage("no type");
        int version;
        try {
            version = json.has("version") ? json.get("version").getAsInt() : -1;
        } catch (RuntimeException e) {
            throw new BadMessage("version is not a number");
        }
        return new ClientMessage(version, type, string(json, "code"), string(json, "token"), string(json, "device"),
                string(json, "client"), string(json, "clientVersion"), diagnostics(json), bool(json, "asleep"),
                bool(json, "held"));
    }

    private static Boolean bool(JsonObject json, String field) {
        JsonElement value = json.get(field);
        if (value == null || !value.isJsonPrimitive() || !value.getAsJsonPrimitive().isBoolean()) return null;
        return value.getAsBoolean();
    }

    private static JsonObject diagnostics(JsonObject json) {
        JsonElement value = json.get("diagnostics");
        if (value == null || !value.isJsonObject()) return null;
        return value.toString().length() <= DIAGNOSTICS_MAX_CHARS ? value.getAsJsonObject() : null;
    }

    private static String string(JsonObject json, String field) {
        JsonElement value = json.get(field);
        if (value == null || !value.isJsonPrimitive()) return null;
        return value.getAsString();
    }
}
