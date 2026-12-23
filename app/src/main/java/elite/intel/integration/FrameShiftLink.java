package elite.intel.integration;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import elite.intel.ai.mouth.VocalisationHandle;
import elite.intel.ai.mouth.subscribers.events.AiVoxResponseEvent;
import elite.intel.eventbus.GameEventBus;
import elite.intel.gameapi.GameLanguage;
import elite.intel.i18n.Language;
import elite.intel.util.StringUtls;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javax.annotation.Nullable;
import java.time.Duration;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.function.Consumer;
import java.util.function.LongSupplier;
import java.util.function.Supplier;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * The FrameShift Command side of the {@link IntegrationSocket}: who is registered, which pages it offers, and the
 * page-opening calls waiting for its answer. Protocol in {@code docs/integration/FrameShiftIntegration.md}.
 * <p>
 * FrameShift connects, sends {@code integration.register} with its page list and is answered
 * {@code integration.registered}. {@link #openPage} then sends it a {@code tool_call} and blocks the caller - the
 * action lane, one virtual thread per command - until the matching {@code tool_result} arrives, the connection
 * drops, or {@link #DEFAULT_TIMEOUT} passes. Nothing is queued: with no FrameShift registered the call fails at
 * once. A second registration replaces the first.
 * <p>
 * The registered FrameShift may also send {@code announce}: a line Elite Intel speaks at once, in the active ship's
 * voice, in the language the line names - no LLM, no rewording. An ordinary line is system speech the commander's
 * voice can interrupt; a critical one is mission-critical and cuts in the way the commander's voice does. It is
 * answered {@code announce_result} when accepted (queued for speech, not yet heard) and, when it carried an id,
 * {@code announce_finished} once it has left the speech queue. FrameShift may withdraw an ordinary line with
 * {@code announce_cancel}, and its unfinished ordinary lines are withdrawn when its connection closes. Length is
 * capped, and ordinary and critical lines each have their own rate cap, so a misbehaving client cannot hold the
 * speaker and ordinary lines cannot use up the critical ones' room. A line whose {@code category} Elite Intel
 * narrates itself ({@link #NARRATED_HERE}) is accepted and finished at once without being spoken.
 * <p>
 * A page may list tabs. The model picks one {@link Destination} - a page, or a tab of a page, named
 * {@code page/tab} - so a small local model chooses one value rather than pairing two; FrameShift is sent the page
 * and the tab as separate arguments.
 * <p>
 * FrameShift may also declare the High Grade Emissions search ({@link #findHge}), with the materials it can search
 * for. It runs the search on its own HGE Finder page and answers with the candidate systems in the order it shows
 * them. Those names are typed into the galaxy map when the commander picks one, so a reply is held to plain system
 * names and capped like the page list.
 * <p>
 * FrameShift may also declare its ship builds ({@link #listBuilds}, {@link #buildParts}): the saved builds, and for
 * one of them what is still to be bought compared with a ship the commander owns. Elite Intel decides where to buy
 * it. Build names are the commander's own text, so they are held to plain labels like page labels.
 * <p>
 * FrameShift may also declare its saved routes ({@link #listRoutes}, {@link #routeWaypoints}, {@link #trackRoute}):
 * the carrier and neutron routes the commander imported from Spansh, each one's waypoints, and a request to track
 * one as its Track button does. Elite Intel flies the route with its own route handling and never sends one back.
 * Waypoint names are typed into the galaxy map, so a route with any name that is not a plain system name is refused
 * whole rather than flown with a gap.
 * <p>
 * FrameShift may also declare its Tactical HUD switch ({@link #switchTacticalHud}) and its layout choice
 * ({@link #selectHudLayout}): the whole HUD on or off, and which layout it draws, saved or for a minute. While the
 * commander has its VR cockpit mirror enabled, it declares that too ({@link #controlMirror}), and while its HUD shows
 * in a headset, capturing the seat position both are placed from ({@link #captureSeatPosition}). It also declares
 * scrolling the page it has open ({@link #scroll}).
 * <p>
 * The page list reaches the LLM prompt, so it is held to plain ids and short plain labels and capped in size:
 * whatever registers is local, but it is still another program's text.
 */
public final class FrameShiftLink {

    private static final Logger log = LogManager.getLogger(FrameShiftLink.class);

    static final String CLIENT = "frameshift-command";
    static final String OPEN_PAGE_TOOL = "frameshift_open_page";
    static final String FIND_HGE_TOOL = "frameshift_find_hge";
    static final String LIST_BUILDS_TOOL = "frameshift_list_builds";
    static final String BUILD_PARTS_TOOL = "frameshift_build_parts";
    static final String BUILD_ENGINEERING_TOOL = "frameshift_build_engineering";
    static final String FIND_ENGINEER_TOOL = "frameshift_find_engineer";
    static final String POWER_TARGETS_TOOL = "frameshift_list_power_targets";
    static final String LIST_ROUTES_TOOL = "frameshift_list_routes";
    static final String ROUTE_WAYPOINTS_TOOL = "frameshift_route_waypoints";
    static final String TRACK_ROUTE_TOOL = "frameshift_track_route";
    static final String TACTICAL_HUD_TOOL = "frameshift_tactical_hud";
    static final String HUD_LAYOUT_TOOL = "frameshift_set_hud_mode";
    static final String MIRROR_TOOL = "frameshift_mirror";
    static final String SEAT_POSITION_TOOL = "frameshift_capture_seat_position";
    static final String SCROLL_TOOL = "frameshift_scroll";
    static final int PROTOCOL_VERSION = 1;
    static final int MAX_PAGES = 32;
    static final int MAX_TABS_PER_PAGE = 8;
    /** Pages and tabs together: every one is a value in the tool's enum, so this bounds the prompt. */
    static final int MAX_DESTINATIONS = 64;
    /** Joins a page id and a tab id into the one value the model picks; no id can contain it. */
    public static final String TAB_SEPARATOR = "/";
    static final int MAX_LABEL_LENGTH = 40;
    static final Duration DEFAULT_TIMEOUT = Duration.ofSeconds(5);
    /** A search waits on Spansh, which FrameShift paces and retries, so it gets far longer than a page opening. */
    static final Duration DEFAULT_SEARCH_TIMEOUT = Duration.ofSeconds(30);
    /** Every material is a value in the search tool's enum, so this bounds the prompt like the page cap. */
    static final int MAX_HGE_MATERIALS = 16;
    /** One provider page of FrameShift's results. */
    static final int MAX_HGE_SYSTEMS = 50;
    /** Builds on one list, and parts or stored modules in one answer: a build has at most a few dozen slots. */
    static final int MAX_BUILDS = 40;
    static final int MAX_PARTS = 64;
    /** At most this many modules and short materials, and this many trades, of a build's engineering. */
    static final int MAX_ENGINEERING_MODULES = 64;
    static final int MAX_SHORT_MATERIALS = 64;
    /** Materials one module's engineering can cost: the most a blueprint's five grades and an effect use. */
    static final int MAX_MODULE_MATERIALS = 32;
    static final int MAX_TRADES = 16;
    /** At most this many engineers for one module. */
    static final int MAX_FOUND_ENGINEERS = 12;
    /** FrameShift keeps up to 200 targets and sends the first 50; a longer list would not be read out by number. */
    static final int MAX_POWER_TARGETS = 50;
    /** How long the system a FrameShift alert pointed to stays where "take me there" can reach it. */
    static final Duration DESTINATION_LIFETIME = Duration.ofMinutes(2);
    /** FrameShift keeps at most 20 saved routes, of at most 2,000 systems each. */
    static final int MAX_ROUTES = 20;
    static final int MAX_WAYPOINTS = 2000;
    /** FrameShift's own refusal is spoken as it is, so it is held to one plain sentence or two. */
    static final int MAX_REFUSAL_LENGTH = 200;
    static final int MAX_ANNOUNCEMENT_LENGTH = 300;
    static final int MAX_ANNOUNCEMENTS = 5;
    /**
     * Critical lines cannot be interrupted and cut in on everything else, so a burst of them holds the speaker. Real
     * critical alerts are rare, and three in ten seconds is already more than a commander can take in.
     */
    static final int MAX_CRITICAL_ANNOUNCEMENTS = 3;
    static final Duration ANNOUNCEMENT_WINDOW = Duration.ofSeconds(10);
    /**
     * The announcement categories Elite Intel narrates itself, so FrameShift's line would say the same thing twice:
     * exobiology, which the science officer calls out sample by sample.
     */
    static final Set<String> NARRATED_HERE = Set.of("exobiology");
    /** The language each announcement code names: every {@link Language}, by {@link #announcementCode}. */
    private static final Map<String, Language> ANNOUNCEMENT_LANGUAGES = Arrays.stream(Language.values())
            .collect(Collectors.toUnmodifiableMap(FrameShiftLink::announcementCode, language -> language));
    private static final String SUPPORTED_LANGUAGES = Arrays.stream(Language.values())
            .map(FrameShiftLink::announcementCode).collect(Collectors.joining(", "));

    private static final Pattern PAGE_ID = Pattern.compile("[A-Za-z0-9_-]{1,32}");
    private static final Pattern LABEL_UNSAFE = Pattern.compile("[^\\p{L}\\p{N} &'\u2019./()-]");
    private static final Pattern SPACES = Pattern.compile("\\s+");
    private static final Pattern CONTROL = Pattern.compile("\\p{Cntrl}");
    /**
     * A star system name as the galaxy map's search box takes one: catalogue names such as {@code BD+42 3917},
     * {@code Col 285 Sector AB-C d1-23} or {@code 39 b Draconis}. Anything else is refused rather than cleaned,
     * because a cleaned name is a different system.
     */
    private static final Pattern BUILD_ID = Pattern.compile("[A-Za-z0-9_-]{1,64}");
    private static final Pattern ROUTE_ID = Pattern.compile("[A-Za-z0-9_-]{1,128}");
    private static final Pattern ADDRESS = Pattern.compile("\\d{1,19}");
    private static final Pattern HULL = Pattern.compile("[a-z0-9_]{1,40}");
    private static final Pattern JOURNAL_SLOT = Pattern.compile("[a-z0-9_]{1,40}");
    private static final Pattern GAME_SYMBOL = Pattern.compile("[A-Za-z0-9_]{1,80}");
    /** A module's journal symbol, which outfitting listings are matched on: {@code Int_Hyperdrive_Size5_Class5}. */
    private static final Pattern MODULE_SYMBOL = Pattern.compile("[A-Za-z0-9_]{1,80}");
    private static final Pattern RATING = Pattern.compile("[A-I]");
    private static final Pattern FID = Pattern.compile("[A-Za-z0-9_-]{1,64}");
    private static final Pattern SYSTEM_NAME = Pattern.compile("[\\p{L}\\p{N}][\\p{L}\\p{N} '+.()*/-]{0,63}");

    private static final FrameShiftLink INSTANCE = new FrameShiftLink(DEFAULT_TIMEOUT, DEFAULT_SEARCH_TIMEOUT,
            new MouthSpeech(), System::nanoTime,
            connected -> GameEventBus.publish(new AiVoxResponseEvent(StringUtls.localizedResponse(
                    connected ? "handler.frameshift.connected" : "handler.frameshift.disconnected"))),
            () -> GameLanguage.getInstance().language());

    /** One connected program, as the socket sees it: something to send text to. Identity is the connection. */
    public interface Peer {
        void send(String text);
    }

    /** Where accepted announcements are spoken: the app's {@link MouthSpeech}, or a test's recorder. */
    interface Speech {
        /**
         * Queues one line in the ship's voice and returns its handle, settled once the line has left the speech
         * queue: failed when speech failed, completed otherwise.
         *
         * @param language the language {@code text} is written in; null for the commander's
         * @param critical mission-critical: not interruptible, and it interrupts interruptible speech
         */
        VocalisationHandle speak(String text, @Nullable Language language, boolean critical);

        /** Drops the line if it is queued, or stops it if it is playing. */
        void cancel(VocalisationHandle line);
    }

    public record Tab(String id, String label) {
    }

    public record Page(String id, String label, List<Tab> tabs) {
        public Page {
            tabs = List.copyOf(tabs);
        }

        public Page(String id, String label) {
            this(id, label, List.of());
        }
    }

    /** What the model picks: a page, or one tab of it ({@code tab} is null for the page alone). */
    public record Destination(Page page, Tab tab) {
        /** The value the model sees: {@code materials}, or {@code materials/manufactured}. */
        public String id() {
            return tab == null ? page.id() : page.id() + TAB_SEPARATOR + tab.id();
        }

        /** What the commander hears: {@code Materials}, or {@code Materials, Manufactured}. */
        public String label() {
            return tab == null ? page.label() : page.label() + ", " + tab.label();
        }
    }

    /** How a page-opening call ended. */
    public sealed interface OpenResult {
        record Opened(Destination destination) implements OpenResult {
        }

        /** FrameShift answered, and could not open it. */
        record Refused(Destination destination, String code, String message) implements OpenResult {
        }

        record Offline() implements OpenResult {
        }

        record TimedOut() implements OpenResult {
        }

        /** Not a page or tab FrameShift registered (the list changed, or the model invented one). */
        record UnknownPage(String destinationId) implements OpenResult {
        }
    }

    /** A candidate system for High Grade Emissions, and how far it is from where the commander is. */
    public record HgeSystem(String name, double distanceLy) {
    }

    /**
     * What FrameShift found: the material, the range the list covers, and the systems in FrameShift's order -
     * the order its HGE Finder shows them, which the overlay numbers.
     *
     * @param material     the declared name the search was asked for, English
     * @param materialName the material as the game client names it, for the card; the declared name when FrameShift
     *                     gave none
     */
    public record HgeSearch(String material, String materialName, int rangeLy, List<HgeSystem> systems) {
        public HgeSearch {
            systems = List.copyOf(systems);
        }
    }

    /** How a High Grade Emissions search ended. */
    public sealed interface HgeResult {
        record Found(HgeSearch search) implements HgeResult {
        }

        /** FrameShift answered, and could not search (searches off in its settings, location unknown, ...). */
        record Refused(String code, String message) implements HgeResult {
        }

        record Offline() implements HgeResult {
        }

        record TimedOut() implements HgeResult {
        }

        /** Not a material FrameShift declared (the model invented one, or FrameShift has no search at all). */
        record UnknownMaterial(String material) implements HgeResult {
        }
    }

    /** A saved build FrameShift listed; {@code shipId} is the ship it was made from, null for an empty hull. */
    public record ShipBuild(String id, String name, String hull, Integer shipId) {
    }

    /** Sold under conditions of its own: a Guardian module once unlocked, a Powerplay one at stronghold carriers. */
    public enum PartKind {
        STANDARD, GUARDIAN, POWERPLAY
    }

    /**
     * A module the build still needs bought.
     *
     * @param symbol the game's module symbol, matched case-insensitively against outfitting listings
     * @param name   the module as the game client names it ({@link #buildParts}), for the overlay
     * @param rating the class letter, or null for bulkheads
     * @param mount  {@code F}, {@code G} or {@code T} for a weapon, otherwise null
     */
    public record BuildPart(String symbol, String name, int size, String rating, String mount, long cost, PartKind kind) {
    }

    /** A module the build needs that the commander already has in storage, and where. */
    public record StoredPart(String symbol, String name, String system) {
    }

    /**
     * What a build still needs compared with the ship FrameShift was asked about.
     *
     * @param hullOwned       whether the commander owns a ship of the build's hull at all
     * @param engineeringOnly fitted modules that are the right base but not yet engineered as the build asks
     */
    public record BuildParts(String buildId, String buildName, String hull, boolean hullOwned, List<BuildPart> toBuy,
                             List<StoredPart> inStorage, int engineeringOnly) {
        public BuildParts {
            toBuy = List.copyOf(toBuy);
            inStorage = List.copyOf(inStorage);
        }

        public long cost() {
            return toBuy.stream().mapToLong(BuildPart::cost).sum();
        }
    }

    /** How a request for the saved builds ended. {@code fid} is the game account FrameShift follows. */
    public sealed interface BuildsResult {
        record Listed(String fid, List<ShipBuild> builds) implements BuildsResult {
            public Listed {
                builds = List.copyOf(builds);
            }
        }

        record Refused(String code, String message) implements BuildsResult {
        }

        record Offline() implements BuildsResult {
        }

        record TimedOut() implements BuildsResult {
        }
    }

    /** How a request for a build's parts ended. */
    public sealed interface PartsResult {
        record Found(String fid, BuildParts parts) implements PartsResult {
        }

        record Refused(String code, String message) implements PartsResult {
        }

        record Offline() implements PartsResult {
        }

        record TimedOut() implements PartsResult {
        }
    }

    /** What a saved route is flown with: the commander's own fleet carrier, or the ship by neutron boosts. */
    /** How far the commander has got with an engineer, as the journal's {@code EngineerProgress} says. */
    public enum EngineerAccess {
        UNLOCKED, ACQUAINTED, INVITED, KNOWN, BARRED, UNKNOWN
    }

    /**
     * The engineer FrameShift picked for a module.
     *
     * @param address    the system's address, or null when FrameShift sent none
     * @param rank       the workshop grade the commander has unlocked with them, or null when unknown
     * @param maxGrade   the highest grade they offer for the module
     * @param distanceLy light years from the current system, or null when unknown
     */
    public record Engineer(String name, String system, Long address, String station, EngineerAccess access,
                           Integer rank, int maxGrade, Double distanceLy) {
        public boolean isUnlocked() {
            return access == EngineerAccess.UNLOCKED;
        }
    }

    /**
     * A module of a build still to engineer.
     *
     * @param journalSlot  the slot as the journal names it, lower case, or null when FrameShift sent none
     * @param experimental the experimental effect still to apply, or null
     * @param fittedGrade  the grade of the same blueprint fitted now, or null
     * @param engineer     who can do it, or null when no engineer FrameShift knows of can
     * @param materials    what its engineering still costs, material symbol (lower case) to count; empty from a
     *                     FrameShift that does not send it
     */
    public record EngineeringModule(String journalSlot, String symbol, String name, String blueprint,
                                    String blueprintName, int grade, String experimental, String experimentalName,
                                    String fittedBlueprint, Integer fittedGrade, Engineer engineer,
                                    Map<String, Integer> materials) {
        public EngineeringModule {
            materials = Map.copyOf(materials);
        }

        /** A module whose cost FrameShift did not send. */
        public EngineeringModule(String journalSlot, String symbol, String name, String blueprint,
                                 String blueprintName, int grade, String experimental, String experimentalName,
                                 String fittedBlueprint, Integer fittedGrade, Engineer engineer) {
            this(journalSlot, symbol, name, blueprint, blueprintName, grade, experimental, experimentalName,
                    fittedBlueprint, fittedGrade, engineer, Map.of());
        }
    }

    /** The kind of material trader that deals in a material; {@code OTHER} has none. */
    public enum MaterialKind {
        RAW, MANUFACTURED, ENCODED, OTHER
    }

    /** A material the engineering is short of; {@code owned} and {@code missing} are null when FrameShift cannot count it. */
    public record ShortMaterial(String symbol, String name, MaterialKind kind, int required, Integer owned,
                                Integer missing) {
    }

    /** A suggested trade at a material trader of {@code kind}: give {@code give} of one material for {@code get} of another. */
    public record MaterialTrade(MaterialKind kind, String from, String fromName, int give, String to, String toName,
                                int get) {
    }

    public record BuildEngineering(String buildId, String buildName, String hull, List<EngineeringModule> modules,
                                   List<ShortMaterial> materials, List<MaterialTrade> trades) {
        public BuildEngineering {
            modules = List.copyOf(modules);
            materials = List.copyOf(materials);
            trades = List.copyOf(trades);
        }
    }

    public sealed interface EngineeringResult {
        record Found(String fid, BuildEngineering engineering) implements EngineeringResult {
        }

        record Refused(String code, String message) implements EngineeringResult {
        }

        record Offline() implements EngineeringResult {
        }

        record TimedOut() implements EngineeringResult {
        }
    }

    /**
     * The engineers FrameShift found for one module, unlocked first, then nearest.
     *
     * @param symbol     the module's journal symbol, as asked
     * @param moduleName the module as the game client names it
     */
    /**
     * The system a FrameShift alert pointed to: a market alert's station is in it. The game plots only to a
     * system, so this is all "take me there" needs.
     *
     * @param fid     the game account the alert was for
     * @param address the system's address (id64)
     */
    public record AlertDestination(String fid, String system, long address) {
    }

    public record FoundEngineers(String symbol, String moduleName, List<Engineer> engineers) {
        public FoundEngineers {
            engineers = List.copyOf(engineers);
        }
    }

    /** How much the commander marked a Powerplay target as mattering. */
    public enum TargetPriority { HIGH, NORMAL, LOW }

    /** What a Powerplay target was saved for. */
    public enum TargetType { ACQUISITION, REINFORCEMENT, UNDERMINING, DEFENCE }

    /**
     * One of the commander's saved Powerplay targets.
     *
     * @param address  the system's address, or null when FrameShift saved it without one
     * @param type     null when it was saved from an unfiltered list
     * @param distance light years from the commander, or null when a position is unknown
     */
    public record PowerTarget(String system, Long address, TargetPriority priority, TargetType type,
                              Double distance) {
    }

    /**
     * @param count every saved target, of which {@code targets} holds the first {@link #MAX_POWER_TARGETS}
     */
    public record PowerTargets(int count, List<PowerTarget> targets) {
    }

    public sealed interface PowerTargetsResult {
        record Found(String fid, PowerTargets found) implements PowerTargetsResult {
        }

        record Refused(String code, String message) implements PowerTargetsResult {
        }

        record Offline() implements PowerTargetsResult {
        }

        record TimedOut() implements PowerTargetsResult {
        }
    }

    public sealed interface EngineerSearchResult {
        record Found(String fid, FoundEngineers found) implements EngineerSearchResult {
        }

        record Refused(String code, String message) implements EngineerSearchResult {
        }

        record Offline() implements EngineerSearchResult {
        }

        record TimedOut() implements EngineerSearchResult {
        }
    }

    public enum RouteKind {
        CARRIER, NEUTRON
    }

    /** A saved route as FrameShift lists it; {@code waypoints} counts the origin. */
    public record SavedRoute(String id, String name, RouteKind kind, String origin, String destination, int waypoints) {
    }

    /**
     * One system of a saved route, as FrameShift kept it from the Spansh file.
     *
     * @param address   the system address, or null when the file had none (Spansh CSV)
     * @param x         galactic coordinates, all three or none (null when the file had none)
     * @param distance  the leg ending here, in light years, or null
     * @param fuel      tritium the carrier burns on that leg, or null
     * @param jumps     ship jumps to here on a neutron route, or null
     * @param icyRing   whether tritium can be mined here; null when unknown
     * @param pristine  whether that ring is pristine; null when unknown
     */
    public record RouteWaypoint(String system, Long address, Double x, Double y, Double z, Double distance, Double fuel,
                                boolean neutron, boolean refuel, Integer jumps, Boolean icyRing, Boolean pristine) {
        /** Whether the route can be flown from this waypoint: it names its system address and its coordinates. */
        public boolean isComplete() {
            return address != null && x != null && y != null && z != null;
        }
    }

    /** How a request for the saved routes ended. {@code fid} is the game account FrameShift follows. */
    public sealed interface RoutesResult {
        record Listed(String fid, List<SavedRoute> routes) implements RoutesResult {
            public Listed {
                routes = List.copyOf(routes);
            }
        }

        record Refused(String code, String message) implements RoutesResult {
        }

        record Offline() implements RoutesResult {
        }

        record TimedOut() implements RoutesResult {
        }
    }

    /** How a request for one route's waypoints ended; the list runs from origin to destination. */
    public sealed interface WaypointsResult {
        record Found(String fid, RouteKind kind, List<RouteWaypoint> waypoints) implements WaypointsResult {
            public Found {
                waypoints = List.copyOf(waypoints);
            }
        }

        record Refused(String code, String message) implements WaypointsResult {
        }

        record Offline() implements WaypointsResult {
        }

        record TimedOut() implements WaypointsResult {
        }
    }

    /** How a request to track a route ended. A refusal's message is FrameShift's own words, cleaned. */
    public sealed interface TrackResult {
        record Tracked() implements TrackResult {
        }

        record Refused(String code, String message) implements TrackResult {
        }

        record Offline() implements TrackResult {
        }

        record TimedOut() implements TrackResult {
        }
    }

    /** How turning FrameShift's Tactical HUD on or off ended. */
    public sealed interface HudResult {
        /**
         * @param enabled FrameShift's Enable Tactical HUD setting, as it stands after the call
         * @param visible whether the HUD draws right now; after turning it on it may not, with the galaxy map open
         */
        record Switched(boolean enabled, boolean visible) implements HudResult {
        }

        record Refused(String code, String message) implements HudResult {
        }

        record Offline() implements HudResult {
        }

        record TimedOut() implements HudResult {
        }
    }

    /**
     * A layout of FrameShift's Tactical HUD, by the mode name FrameShift uses on the wire. {@link #AUTOMATIC} lets
     * FrameShift pick the layout from what the commander is doing; only it cannot be shown for a minute.
     */
    public enum HudLayout {
        AUTOMATIC("automatic"),
        MINING("mining"),
        EXOBIOLOGY("exobiology"),
        COMBAT("combat"),
        NOTIFICATIONS("notifications"),
        MINIMAL("minimal");

        private final String wire;

        HudLayout(String wire) {
            this.wire = wire;
        }

        /** The mode name FrameShift sends and takes. */
        public String wire() {
            return wire;
        }

        /** The layout this mode name is, ignoring case; empty for anything else, FrameShift's "disabled" included. */
        public static Optional<HudLayout> fromWire(@Nullable String name) {
            if (name == null) return Optional.empty();
            return Arrays.stream(values()).filter(l -> l.wire.equalsIgnoreCase(name.strip())).findFirst();
        }
    }

    /** How choosing a layout for FrameShift's Tactical HUD ended. */
    public sealed interface HudLayoutResult {
        /**
         * @param enabled   FrameShift's Enable Tactical HUD setting after the call; choosing a saved layout turns it on
         * @param visible   whether the HUD draws right now: false with the galaxy map open or another rule hiding it,
         *                  null when FrameShift could not read its renderer
         * @param saved     the layout FrameShift keeps, {@link HudLayout#AUTOMATIC} included
         * @param showing   the layout FrameShift draws now, empty when it named none this side knows
         * @param temporary the layout shown for a minute before the saved one returns, empty when there is none
         */
        record Selected(boolean enabled, @Nullable Boolean visible, HudLayout saved, Optional<HudLayout> showing,
                        Optional<HudLayout> temporary) implements HudLayoutResult {
        }

        /** @param message FrameShift's own sentence, made fit to speak; empty when it gave none */
        record Refused(String code, String message) implements HudLayoutResult {
        }

        record Offline() implements HudLayoutResult {
        }

        record TimedOut() implements HudLayoutResult {
        }
    }

    /** What the commander can ask of FrameShift's VR cockpit mirror. */
    public enum MirrorAction {
        SHOW("show"),
        HIDE("hide"),
        TOGGLE("toggle"),
        STATUS("status");

        private final String wire;

        MirrorAction(String wire) {
            this.wire = wire;
        }

        /** The action name FrameShift takes. */
        public String wire() {
            return wire;
        }

        /** The action this name is, ignoring case; empty for anything else. */
        public static Optional<MirrorAction> fromWire(@Nullable String name) {
            if (name == null) return Optional.empty();
            return Arrays.stream(values()).filter(a -> a.wire.equalsIgnoreCase(name.strip())).findFirst();
        }
    }

    /** Why the mirror is, or is not, on screen, in FrameShift's words ({@code docs/integration/FrameShiftIntegration.md}). */
    public enum MirrorReason {
        VISIBLE, HIDDEN, STARTING, SUPPRESSED, CALIBRATION_REQUIRED, EMERGENCY_HIDDEN, HUD_OFF, VR_OFF,
        HEADSET_UNAVAILABLE, NOT_IN_COCKPIT, WINDOW_UNAVAILABLE, SHORTCUT_BUSY, UNAVAILABLE, FAILED;

        static Optional<MirrorReason> fromWire(@Nullable String name) {
            return Arrays.stream(values()).filter(r -> r.name().equalsIgnoreCase(name)).findFirst();
        }
    }

    public sealed interface MirrorResult {
        /**
         * @param requested whether the mirror is switched on, null when FrameShift cannot tell
         * @param reason    why it is, or is not, on screen right now
         */
        record State(@Nullable Boolean requested, MirrorReason reason) implements MirrorResult {
        }

        record Refused(String code, String message) implements MirrorResult {
        }

        record Offline() implements MirrorResult {
        }

        record TimedOut() implements MirrorResult {
        }
    }

    /** How capturing the seat position went, or what kept it from happening, in FrameShift's words. */
    public enum SeatReason {
        CAPTURED, SUPPRESSED, EMERGENCY_HIDDEN, HUD_OFF, VR_OFF, HEADSET_UNAVAILABLE, NOT_IN_COCKPIT, UNAVAILABLE,
        FAILED;

        static Optional<SeatReason> fromWire(@Nullable String name) {
            return Arrays.stream(values()).filter(r -> r.name().equalsIgnoreCase(name)).findFirst();
        }
    }

    public sealed interface SeatResult {
        record State(SeatReason reason) implements SeatResult {
        }

        record Refused(String code, String message) implements SeatResult {
        }

        record Offline() implements SeatResult {
        }

        record TimedOut() implements SeatResult {
        }
    }

    /** Where the page FrameShift has open can be scrolled to. */
    public enum ScrollDirection {
        UP, DOWN, TOP, BOTTOM;

        /** FrameShift's name for it, which is also the command's parameter value. */
        public String wire() {
            return name().toLowerCase(Locale.ROOT);
        }

        public static Optional<ScrollDirection> fromWire(@Nullable String name) {
            return Arrays.stream(values()).filter(d -> d.name().equalsIgnoreCase(name)).findFirst();
        }

        /** Whether it leads towards the end of the page. */
        public boolean isForward() {
            return this == DOWN || this == BOTTOM;
        }
    }

    public sealed interface ScrollResult {
        /** @param moved false when the page was already at that end, or fits on the screen */
        record Done(boolean moved) implements ScrollResult {
        }

        record Refused(String code, String message) implements ScrollResult {
        }

        record Offline() implements ScrollResult {
        }

        record TimedOut() implements ScrollResult {
        }
    }

    private record Registration(Peer peer, List<Page> pages, List<String> hgeMaterials, boolean shipBuilds,
                                boolean buildEngineering, boolean findEngineer, boolean powerTargets,
                                boolean routes, boolean tacticalHud, boolean hudLayouts, boolean mirror,
                                boolean seatPosition, boolean scroll) {
        Optional<Destination> find(String destinationId) {
            return destinations(pages).stream().filter(d -> d.id().equals(destinationId)).findFirst();
        }

        Optional<String> hgeMaterial(String material) {
            return hgeMaterials.stream().filter(m -> m.equalsIgnoreCase(material)).findFirst();
        }
    }

    /** How a tool call ended, before the tool's own reading of the answer. */
    private sealed interface Reply {
        record Answered(JsonObject message) implements Reply {
        }

        record Offline() implements Reply {
        }

        record TimedOut() implements Reply {
        }
    }

    private record HeldDestination(AlertDestination destination, long receivedAt) {
    }

    private record Pending(Peer peer, CompletableFuture<Reply> reply) {
    }

    /** An accepted announcement with an id, not yet finished: who sent it, and its place in the speech queue. */
    private record SpokenLine(Peer peer, VocalisationHandle handle, boolean critical) {
    }

    private final Duration timeout;
    private final Duration searchTimeout;
    private final Speech speech;
    private final LongSupplier nanoClock;
    private final Consumer<Boolean> connectionNotice;
    private final Supplier<Optional<Language>> clientLanguage;
    private final Map<String, Pending> pending = new ConcurrentHashMap<>();
    /** Accepted announcements by FrameShift's id, until each leaves the speech queue. */
    private final Map<String, SpokenLine> unfinished = new ConcurrentHashMap<>();
    /** When each recent accepted ordinary announcement arrived, oldest first; guarded by itself. */
    private final Deque<Long> recentAnnouncements = new ArrayDeque<>();
    /** The same for critical announcements, counted apart so ordinary lines never use up their room. */
    private final Deque<Long> recentCriticalAnnouncements = new ArrayDeque<>();
    private volatile Registration registration;
    /** The system FrameShift's last alert pointed to, and when it arrived; null when none was sent. */
    private volatile HeldDestination destination;

    /**
     * @param timeout       how long a page opening waits for FrameShift's answer
     * @param searchTimeout how long an HGE search waits for it
     * @param speech    speaks an accepted announcement; the app's hands it to the Mouth in the ship's voice
     * @param nanoClock monotonic time for the announcement rate cap
     * @param connectionNotice told {@code true} when FrameShift registers with none registered before, and
     *                         {@code false} when FrameShift itself drops the registered connection; the app's
     *                         says so aloud, so the commander knows whether "open ... in FrameShift" can work
     * @param clientLanguage   the game client's language, which FrameShift names modules and materials in; empty
     *                         while no journal has said
     */
    FrameShiftLink(Duration timeout, Duration searchTimeout, Speech speech, LongSupplier nanoClock,
                   Consumer<Boolean> connectionNotice, Supplier<Optional<Language>> clientLanguage) {
        this.timeout = timeout;
        this.searchTimeout = searchTimeout;
        this.speech = speech;
        this.nanoClock = nanoClock;
        this.connectionNotice = connectionNotice;
        this.clientLanguage = clientLanguage;
    }

    /** With no client language known, so FrameShift answers in English. */
    FrameShiftLink(Duration timeout, Duration searchTimeout, Speech speech, LongSupplier nanoClock,
                   Consumer<Boolean> connectionNotice) {
        this(timeout, searchTimeout, speech, nanoClock, connectionNotice, Optional::empty);
    }

    /** Page openings and searches share one timeout, which is all a test needs. */
    FrameShiftLink(Duration timeout, Speech speech, LongSupplier nanoClock) {
        this(timeout, timeout, speech, nanoClock, connected -> { });
    }

    public static FrameShiftLink getInstance() {
        return INSTANCE;
    }

    public boolean isConnected() {
        return registration != null;
    }

    /** The pages the registered FrameShift offers, in its order; empty when none is registered. */
    public List<Page> pages() {
        Registration reg = registration;
        return reg == null ? List.of() : reg.pages();
    }

    /** The materials FrameShift can search High Grade Emissions for; empty when it offers no search. */
    public List<String> hgeMaterials() {
        Registration reg = registration;
        return reg == null ? List.of() : reg.hgeMaterials();
    }

    /** Whether the registered FrameShift declared both ship-build tools. */
    public boolean offersShipBuilds() {
        Registration reg = registration;
        return reg != null && reg.shipBuilds();
    }

    /** Whether the registered FrameShift declared the build-engineering tool, with the ship-build tools it needs. */
    public boolean offersBuildEngineering() {
        Registration reg = registration;
        return reg != null && reg.shipBuilds() && reg.buildEngineering();
    }

    /**
     * The system FrameShift's last alert pointed to, while it is under {@link #DESTINATION_LIFETIME} old. It
     * outlives the connection: the alert was delivered either way. Whose game account it is the caller checks.
     */
    public Optional<AlertDestination> alertDestination() {
        HeldDestination held = destination;
        if (held == null) return Optional.empty();
        if (nanoClock.getAsLong() - held.receivedAt() >= DESTINATION_LIFETIME.toNanos()) return Optional.empty();
        return Optional.of(held.destination());
    }

    /**
     * Holds a destination as an {@code alert_destination} message would, from now. Only the diagnostics seed calls
     * it, since a routing run cannot wait for a market to change.
     */
    public void holdAlertDestination(AlertDestination held) {
        destination = new HeldDestination(held, nanoClock.getAsLong());
    }

    /** Forgets the alert's destination once the commander has acted on it. */
    public void forgetAlertDestination() {
        destination = null;
    }

    /** Whether the registered FrameShift declared the Powerplay targets tool. */
    public boolean offersPowerTargets() {
        Registration reg = registration;
        return reg != null && reg.powerTargets();
    }

    /** Whether the registered FrameShift declared the find-engineer tool. */
    public boolean offersFindEngineer() {
        Registration reg = registration;
        return reg != null && reg.findEngineer();
    }

    /** Whether the registered FrameShift declared all three route tools. */
    public boolean offersRoutes() {
        Registration reg = registration;
        return reg != null && reg.routes();
    }

    /** Whether the registered FrameShift declared the Tactical HUD on/off switch. */
    public boolean offersTacticalHud() {
        Registration reg = registration;
        return reg != null && reg.tacticalHud();
    }

    /** Whether the registered FrameShift declared the Tactical HUD layout choice. */
    public boolean offersHudLayouts() {
        Registration reg = registration;
        return reg != null && reg.hudLayouts();
    }

    /** Whether the registered FrameShift declared its VR cockpit mirror, which it does while the mirror is enabled. */
    public boolean offersMirror() {
        Registration reg = registration;
        return reg != null && reg.mirror();
    }

    /** Whether the registered FrameShift declared capturing the seat position, as it does while its HUD shows in VR. */
    public boolean offersSeatPosition() {
        Registration reg = registration;
        return reg != null && reg.seatPosition();
    }

    /** Whether the registered FrameShift declared scrolling its open page. */
    public boolean offersScroll() {
        Registration reg = registration;
        return reg != null && reg.scroll();
    }

    /** Every page, each followed by its tabs, in FrameShift's order; empty when none is registered. */
    public List<Destination> destinations() {
        return destinations(pages());
    }

    private static List<Destination> destinations(List<Page> pages) {
        List<Destination> all = new ArrayList<>();
        for (Page page : pages) {
            all.add(new Destination(page, null));
            page.tabs().forEach(tab -> all.add(new Destination(page, tab)));
        }
        return all;
    }

    /**
     * Asks FrameShift to open a page, or a tab of one ({@code page/tab}), and waits for its answer. Blocks for at
     * most the timeout.
     */
    public OpenResult openPage(String destinationId) {
        Registration reg = registration;
        if (reg == null) return new OpenResult.Offline();
        Optional<Destination> found = reg.find(destinationId);
        if (found.isEmpty()) return new OpenResult.UnknownPage(destinationId);
        Destination destination = found.get();

        return switch (call(reg.peer(), OPEN_PAGE_TOOL, pageArguments(destination), timeout)) {
            case Reply.Answered answered when isOk(answered.message()) -> new OpenResult.Opened(destination);
            case Reply.Answered answered -> {
                JsonObject error = error(answered.message());
                log.warn("FrameShift could not open {}: {} {}", destination.id(), string(error, "code"), string(error, "message"));
                yield new OpenResult.Refused(destination, string(error, "code"), string(error, "message"));
            }
            case Reply.Offline ignored -> new OpenResult.Offline();
            case Reply.TimedOut ignored -> new OpenResult.TimedOut();
        };
    }

    /**
     * Asks FrameShift to search for systems likely to hold High Grade Emissions of a material, and waits for the
     * list. Blocks for at most the search timeout.
     *
     * @param material a material FrameShift declared, in any letter case
     * @param rangeLy  how far to search; empty to use FrameShift's own setting. FrameShift searches only a few
     *                 fixed radii and takes the smallest that covers this one, so the list is cut back to it here
     */
    public HgeResult findHge(String material, OptionalInt rangeLy) {
        Registration reg = registration;
        if (reg == null) return new HgeResult.Offline();
        Optional<String> declared = reg.hgeMaterial(material);
        if (declared.isEmpty()) return new HgeResult.UnknownMaterial(material);

        JsonObject arguments = new JsonObject();
        arguments.addProperty("material", declared.get());
        rangeLy.ifPresent(range -> arguments.addProperty("radius", range));
        addLanguage(arguments);
        return switch (call(reg.peer(), FIND_HGE_TOOL, arguments, searchTimeout)) {
            case Reply.Answered answered when isOk(answered.message()) -> found(answered.message(), declared.get(), rangeLy);
            case Reply.Answered answered -> {
                JsonObject error = error(answered.message());
                log.warn("FrameShift could not search HGE for {}: {} {}", declared.get(), string(error, "code"), string(error, "message"));
                yield new HgeResult.Refused(string(error, "code"), string(error, "message"));
            }
            case Reply.Offline ignored -> new HgeResult.Offline();
            case Reply.TimedOut ignored -> new HgeResult.TimedOut();
        };
    }

    /**
     * The commander's saved builds in FrameShift, newest first. Blocks for at most the page timeout: FrameShift
     * reads them from its own database.
     *
     * @param hull the journal hull symbol to keep ({@code anaconda}), or null for every hull
     */
    public BuildsResult listBuilds(String hull) {
        Registration reg = registration;
        if (reg == null || !reg.shipBuilds()) return new BuildsResult.Offline();
        JsonObject arguments = new JsonObject();
        if (hull != null && HULL.matcher(hull).matches()) arguments.addProperty("hull", hull);
        return switch (call(reg.peer(), LIST_BUILDS_TOOL, arguments, timeout)) {
            case Reply.Answered answered when isOk(answered.message()) -> listed(data(answered.message()));
            case Reply.Answered answered -> {
                JsonObject error = error(answered.message());
                log.warn("FrameShift could not list builds: {} {}", string(error, "code"), string(error, "message"));
                yield new BuildsResult.Refused(string(error, "code"), string(error, "message"));
            }
            case Reply.Offline ignored -> new BuildsResult.Offline();
            case Reply.TimedOut ignored -> new BuildsResult.TimedOut();
        };
    }

    /**
     * What a saved build still needs bought compared with one of the commander's ships.
     *
     * @param shipId the ShipID to compare with, or null when the commander owns no ship of that hull
     */
    public PartsResult buildParts(String buildId, Integer shipId) {
        Registration reg = registration;
        if (reg == null || !reg.shipBuilds()) return new PartsResult.Offline();
        if (buildId == null || !BUILD_ID.matcher(buildId).matches())
            return new PartsResult.Refused("unknown_build", "Not a build id FrameShift listed.");
        JsonObject arguments = new JsonObject();
        arguments.addProperty("buildId", buildId);
        if (shipId != null && shipId >= 0) arguments.addProperty("shipId", shipId);
        addLanguage(arguments);
        return switch (call(reg.peer(), BUILD_PARTS_TOOL, arguments, timeout)) {
            case Reply.Answered answered when isOk(answered.message()) -> parts(data(answered.message()));
            case Reply.Answered answered -> {
                JsonObject error = error(answered.message());
                log.warn("FrameShift could not read build parts: {} {}", string(error, "code"), string(error, "message"));
                yield new PartsResult.Refused(string(error, "code"), string(error, "message"));
            }
            case Reply.Offline ignored -> new PartsResult.Offline();
            case Reply.TimedOut ignored -> new PartsResult.TimedOut();
        };
    }

    /**
     * What a saved build still needs engineered compared with one of the commander's ships, who can do it, and the
     * materials it is short of.
     *
     * @param shipId the ShipID to compare with, or null to list every engineered module of the build
     */
    public EngineeringResult buildEngineering(String buildId, Integer shipId) {
        Registration reg = registration;
        if (reg == null || !reg.shipBuilds() || !reg.buildEngineering()) return new EngineeringResult.Offline();
        if (buildId == null || !BUILD_ID.matcher(buildId).matches())
            return new EngineeringResult.Refused("unknown_build", "Not a build id FrameShift listed.");
        JsonObject arguments = new JsonObject();
        arguments.addProperty("buildId", buildId);
        if (shipId != null && shipId >= 0) arguments.addProperty("shipId", shipId);
        addLanguage(arguments);
        return switch (call(reg.peer(), BUILD_ENGINEERING_TOOL, arguments, timeout)) {
            case Reply.Answered answered when isOk(answered.message()) -> engineering(data(answered.message()));
            case Reply.Answered answered -> {
                JsonObject error = error(answered.message());
                log.warn("FrameShift could not read build engineering: {} {}", string(error, "code"), string(error, "message"));
                yield new EngineeringResult.Refused(string(error, "code"), string(error, "message"));
            }
            case Reply.Offline ignored -> new EngineeringResult.Offline();
            case Reply.TimedOut ignored -> new EngineeringResult.TimedOut();
        };
    }

    /**
     * The engineers who can engineer the module with this journal symbol.
     *
     * @param grade the grade wanted, 1 to 5, or null for any
     */
    public EngineerSearchResult findEngineer(String symbol, Integer grade) {
        Registration reg = registration;
        if (reg == null || !reg.findEngineer()) return new EngineerSearchResult.Offline();
        if (symbol == null || !GAME_SYMBOL.matcher(symbol).matches())
            return new EngineerSearchResult.Refused("unknown_module", "Not a module symbol.");
        JsonObject arguments = new JsonObject();
        arguments.addProperty("symbol", symbol);
        if (grade != null && grade >= 1 && grade <= 5) arguments.addProperty("grade", grade);
        addLanguage(arguments);
        return switch (call(reg.peer(), FIND_ENGINEER_TOOL, arguments, timeout)) {
            case Reply.Answered answered when isOk(answered.message()) -> foundEngineers(data(answered.message()), symbol);
            case Reply.Answered answered -> {
                JsonObject error = error(answered.message());
                log.warn("FrameShift could not find engineers: {} {}", string(error, "code"), string(error, "message"));
                yield new EngineerSearchResult.Refused(string(error, "code"), string(error, "message"));
            }
            case Reply.Offline ignored -> new EngineerSearchResult.Offline();
            case Reply.TimedOut ignored -> new EngineerSearchResult.TimedOut();
        };
    }

    /**
     * The commander's saved Powerplay targets, highest priority first, then nearest. Names are proper nouns, so no
     * language is sent.
     */
    public PowerTargetsResult listPowerTargets() {
        Registration reg = registration;
        if (reg == null || !reg.powerTargets()) return new PowerTargetsResult.Offline();
        return switch (call(reg.peer(), POWER_TARGETS_TOOL, new JsonObject(), timeout)) {
            case Reply.Answered answered when isOk(answered.message()) -> powerTargets(data(answered.message()));
            case Reply.Answered answered -> {
                JsonObject error = error(answered.message());
                log.warn("FrameShift could not list Powerplay targets: {} {}", string(error, "code"),
                        string(error, "message"));
                yield new PowerTargetsResult.Refused(string(error, "code"), string(error, "message"));
            }
            case Reply.Offline ignored -> new PowerTargetsResult.Offline();
            case Reply.TimedOut ignored -> new PowerTargetsResult.TimedOut();
        };
    }

    /** The commander's saved carrier and neutron routes, in the order FrameShift's Navigation screen lists them. */
    public RoutesResult listRoutes() {
        Registration reg = registration;
        if (reg == null || !reg.routes()) return new RoutesResult.Offline();
        return switch (call(reg.peer(), LIST_ROUTES_TOOL, new JsonObject(), timeout)) {
            case Reply.Answered answered when isOk(answered.message()) -> routes(data(answered.message()));
            case Reply.Answered answered -> {
                JsonObject error = error(answered.message());
                log.warn("FrameShift could not list routes: {} {}", string(error, "code"), string(error, "message"));
                yield new RoutesResult.Refused(string(error, "code"), string(error, "message"));
            }
            case Reply.Offline ignored -> new RoutesResult.Offline();
            case Reply.TimedOut ignored -> new RoutesResult.TimedOut();
        };
    }

    /** One saved route's waypoints, all of them from origin to destination, whatever progress FrameShift saved. */
    public WaypointsResult routeWaypoints(String routeId) {
        Registration reg = registration;
        if (reg == null || !reg.routes()) return new WaypointsResult.Offline();
        if (routeId == null || !ROUTE_ID.matcher(routeId).matches())
            return new WaypointsResult.Refused("unknown_route", "Not a route id FrameShift listed.");
        JsonObject arguments = new JsonObject();
        arguments.addProperty("id", routeId);
        return switch (call(reg.peer(), ROUTE_WAYPOINTS_TOOL, arguments, timeout)) {
            case Reply.Answered answered when isOk(answered.message()) -> waypoints(data(answered.message()));
            case Reply.Answered answered -> {
                JsonObject error = error(answered.message());
                log.warn("FrameShift could not read route waypoints: {} {}", string(error, "code"), string(error, "message"));
                yield new WaypointsResult.Refused(string(error, "code"), string(error, "message"));
            }
            case Reply.Offline ignored -> new WaypointsResult.Offline();
            case Reply.TimedOut ignored -> new WaypointsResult.TimedOut();
        };
    }

    /** Asks FrameShift to track a saved route, as its Track button does. */
    public TrackResult trackRoute(String routeId) {
        Registration reg = registration;
        if (reg == null || !reg.routes()) return new TrackResult.Offline();
        if (routeId == null || !ROUTE_ID.matcher(routeId).matches())
            return new TrackResult.Refused("unknown_route", "");
        JsonObject arguments = new JsonObject();
        arguments.addProperty("id", routeId);
        return switch (call(reg.peer(), TRACK_ROUTE_TOOL, arguments, timeout)) {
            case Reply.Answered answered when isOk(answered.message()) -> new TrackResult.Tracked();
            case Reply.Answered answered -> {
                JsonObject error = error(answered.message());
                log.warn("FrameShift did not track the route: {} {}", string(error, "code"), string(error, "message"));
                yield new TrackResult.Refused(string(error, "code"), plainSentence(string(error, "message")));
            }
            case Reply.Offline ignored -> new TrackResult.Offline();
            case Reply.TimedOut ignored -> new TrackResult.TimedOut();
        };
    }

    /**
     * Turns FrameShift's whole Tactical HUD on or off, as its Enable Tactical HUD switch does: for Elite Intel the
     * choice is whether to use FrameShift's HUD at all. A reply that does not say both where the setting stands and
     * whether the HUD draws is refused, since either sentence the commander would hear could be wrong.
     */
    public HudResult switchTacticalHud(boolean on) {
        Registration reg = registration;
        if (reg == null || !reg.tacticalHud()) return new HudResult.Offline();
        JsonObject arguments = new JsonObject();
        arguments.addProperty("action", on ? "show" : "hide");
        return switch (call(reg.peer(), TACTICAL_HUD_TOOL, arguments, timeout)) {
            case Reply.Answered answered when isOk(answered.message()) -> {
                JsonObject data = data(answered.message());
                Boolean enabled = bool(data, "enabled");
                Boolean visible = bool(data, "visible");
                if (enabled == null || visible == null) {
                    log.warn("FrameShift answered a Tactical HUD switch without its state");
                    yield new HudResult.Refused("invalid_result", "No HUD state in the reply.");
                }
                yield new HudResult.Switched(enabled, visible);
            }
            case Reply.Answered answered -> {
                JsonObject error = error(answered.message());
                log.warn("FrameShift did not switch its Tactical HUD: {} {}", string(error, "code"), string(error, "message"));
                yield new HudResult.Refused(string(error, "code"), string(error, "message"));
            }
            case Reply.Offline ignored -> new HudResult.Offline();
            case Reply.TimedOut ignored -> new HudResult.TimedOut();
        };
    }

    /**
     * Chooses the layout FrameShift's Tactical HUD draws. A saved choice turns the HUD on and ends any layout shown
     * for a minute, {@link HudLayout#AUTOMATIC} handing the choice back to FrameShift; a temporary one shows the
     * layout for FrameShift's one minute and then the saved layout returns. Automatic cannot be temporary, so that
     * is refused here without asking FrameShift. A reply that does not say whether the HUD is on and which layout it
     * keeps is refused, since the sentence the commander would hear could be wrong.
     */
    public HudLayoutResult selectHudLayout(HudLayout layout, boolean temporary) {
        Registration reg = registration;
        if (reg == null || !reg.hudLayouts()) return new HudLayoutResult.Offline();
        if (temporary && layout == HudLayout.AUTOMATIC) return new HudLayoutResult.Refused("invalid_arguments", "");
        JsonObject arguments = new JsonObject();
        arguments.addProperty("mode", layout.wire());
        if (temporary) arguments.addProperty("temporary", true);
        return switch (call(reg.peer(), HUD_LAYOUT_TOOL, arguments, timeout)) {
            case Reply.Answered answered when isOk(answered.message()) -> selected(data(answered.message()));
            case Reply.Answered answered -> {
                JsonObject error = error(answered.message());
                log.warn("FrameShift did not choose its Tactical HUD layout: {} {}", string(error, "code"),
                        string(error, "message"));
                yield new HudLayoutResult.Refused(string(error, "code"), plainSentence(string(error, "message")));
            }
            case Reply.Offline ignored -> new HudLayoutResult.Offline();
            case Reply.TimedOut ignored -> new HudLayoutResult.TimedOut();
        };
    }

    /**
     * Shows, hides or toggles FrameShift's VR cockpit mirror, or asks how it stands. FrameShift waits until its
     * renderer acted on the request, so the answer is what the commander sees in the headset.
     */
    public MirrorResult controlMirror(MirrorAction action) {
        Registration reg = registration;
        if (reg == null || !reg.mirror()) return new MirrorResult.Offline();
        JsonObject arguments = new JsonObject();
        arguments.addProperty("action", action.wire());
        return switch (call(reg.peer(), MIRROR_TOOL, arguments, timeout)) {
            case Reply.Answered answered when isOk(answered.message()) -> {
                JsonObject data = data(answered.message());
                Optional<MirrorReason> reason = MirrorReason.fromWire(string(data, "reason"));
                if (reason.isEmpty()) {
                    log.warn("FrameShift answered a mirror request without a reason this version knows");
                    yield new MirrorResult.Refused("invalid_result", "No mirror state in the reply.");
                }
                yield new MirrorResult.State(bool(data, "requested"), reason.get());
            }
            case Reply.Answered answered -> {
                JsonObject error = error(answered.message());
                log.warn("FrameShift did not {} its mirror: {} {}", action.wire(), string(error, "code"),
                        string(error, "message"));
                yield new MirrorResult.Refused(string(error, "code"), string(error, "message"));
            }
            case Reply.Offline ignored -> new MirrorResult.Offline();
            case Reply.TimedOut ignored -> new MirrorResult.TimedOut();
        };
    }

    /**
     * Captures where the commander's head is right now as the seat position FrameShift places its VR panels from.
     * FrameShift answers once its renderer holds it.
     */
    public SeatResult captureSeatPosition() {
        Registration reg = registration;
        if (reg == null || !reg.seatPosition()) return new SeatResult.Offline();
        return switch (call(reg.peer(), SEAT_POSITION_TOOL, new JsonObject(), timeout)) {
            case Reply.Answered answered when isOk(answered.message()) -> {
                Optional<SeatReason> reason = SeatReason.fromWire(string(data(answered.message()), "reason"));
                if (reason.isEmpty()) {
                    log.warn("FrameShift answered a seat position capture without a reason this version knows");
                    yield new SeatResult.Refused("invalid_result", "No outcome in the reply.");
                }
                yield new SeatResult.State(reason.get());
            }
            case Reply.Answered answered -> {
                JsonObject error = error(answered.message());
                log.warn("FrameShift did not capture the seat position: {} {}", string(error, "code"),
                        string(error, "message"));
                yield new SeatResult.Refused(string(error, "code"), string(error, "message"));
            }
            case Reply.Offline ignored -> new SeatResult.Offline();
            case Reply.TimedOut ignored -> new SeatResult.TimedOut();
        };
    }

    /** Scrolls the page FrameShift has open, and says whether anything moved. */
    public ScrollResult scroll(ScrollDirection direction) {
        Registration reg = registration;
        if (reg == null || !reg.scroll()) return new ScrollResult.Offline();
        JsonObject arguments = new JsonObject();
        arguments.addProperty("direction", direction.wire());
        return switch (call(reg.peer(), SCROLL_TOOL, arguments, timeout)) {
            case Reply.Answered answered when isOk(answered.message()) -> {
                Boolean moved = bool(data(answered.message()), "moved");
                if (moved == null) {
                    log.warn("FrameShift answered a scroll without saying whether its page moved");
                    yield new ScrollResult.Refused("invalid_result", "No outcome in the reply.");
                }
                yield new ScrollResult.Done(moved);
            }
            case Reply.Answered answered -> {
                JsonObject error = error(answered.message());
                log.warn("FrameShift did not scroll {}: {} {}", direction.wire(), string(error, "code"),
                        string(error, "message"));
                yield new ScrollResult.Refused(string(error, "code"), string(error, "message"));
            }
            case Reply.Offline ignored -> new ScrollResult.Offline();
            case Reply.TimedOut ignored -> new ScrollResult.TimedOut();
        };
    }

    private static HudLayoutResult selected(JsonObject data) {
        Boolean enabled = bool(data, "enabled");
        Optional<HudLayout> saved = HudLayout.fromWire(string(data, "requestedMode"));
        if (enabled == null || saved.isEmpty()) {
            log.warn("FrameShift answered a Tactical HUD layout choice without its state");
            return new HudLayoutResult.Refused("invalid_result", "");
        }
        return new HudLayoutResult.Selected(enabled, bool(data, "visible"), saved.get(),
                HudLayout.fromWire(string(data, "effectiveMode")), HudLayout.fromWire(string(data, "temporaryMode")));
    }

    /** The routes that pass the id and name rules, at most {@link #MAX_ROUTES}. */
    private static RoutesResult routes(JsonObject data) {
        String fid = fid(data);
        if (fid == null) return new RoutesResult.Refused("invalid_result", "No game account in the reply.");
        List<SavedRoute> routes = new ArrayList<>();
        for (JsonElement element : array(data, "routes")) {
            if (routes.size() == MAX_ROUTES) break;
            if (!element.isJsonObject()) continue;
            JsonObject route = element.getAsJsonObject();
            String id = string(route, "id");
            RouteKind kind = routeKind(string(route, "kind"));
            String origin = systemName(string(route, "origin"));
            String destination = systemName(string(route, "destination"));
            double count = number(route, "waypoints");
            if (id == null || !ROUTE_ID.matcher(id).matches() || kind == null || origin == null || destination == null
                    || !(count >= 2 && count <= MAX_WAYPOINTS)) continue;
            if (routes.stream().anyMatch(r -> r.id().equals(id))) continue;
            routes.add(new SavedRoute(id, cleanLabel(string(route, "name"), destination), kind, origin, destination,
                    (int) count));
        }
        return new RoutesResult.Listed(fid, routes);
    }

    /**
     * A route's waypoints. Any waypoint that is not a plain system name refuses the whole reply: a route flown with
     * a system dropped would jump the carrier past where the commander planned to stop.
     */
    private static WaypointsResult waypoints(JsonObject data) {
        String fid = fid(data);
        RouteKind kind = routeKind(string(data, "kind"));
        JsonArray rows = array(data, "waypoints");
        if (fid == null || kind == null || rows.size() < 2 || rows.size() > MAX_WAYPOINTS)
            return new WaypointsResult.Refused("invalid_result", "The reply names no route or game account.");
        List<RouteWaypoint> waypoints = new ArrayList<>();
        for (JsonElement element : rows) {
            if (!element.isJsonObject())
                return new WaypointsResult.Refused("invalid_result", "A waypoint is not an object.");
            JsonObject row = element.getAsJsonObject();
            String system = systemName(string(row, "system"));
            if (system == null)
                return new WaypointsResult.Refused("invalid_result", "A waypoint has no plain system name.");
            String address = string(row, "address");
            Long parsedAddress = null;
            if (address != null && ADDRESS.matcher(address).matches()) {
                try {
                    parsedAddress = Long.parseLong(address);
                } catch (NumberFormatException e) {
                    // Above a long: no system address is, so it is no address.
                }
            }
            JsonArray coords = array(row, "coords");
            Double x = null, y = null, z = null;
            if (coords.size() == 3 && coords.asList().stream().allMatch(FrameShiftLink::isFiniteNumber)) {
                x = coords.get(0).getAsDouble();
                y = coords.get(1).getAsDouble();
                z = coords.get(2).getAsDouble();
            }
            double jumps = number(row, "jumps");
            waypoints.add(new RouteWaypoint(system, parsedAddress, x, y, z, nonNegative(number(row, "distance")),
                    nonNegative(number(row, "fuel")), bool(row, "neutron") == Boolean.TRUE,
                    bool(row, "refuel") == Boolean.TRUE,
                    jumps >= 1 && jumps == Math.rint(jumps) && jumps <= 100_000 ? (int) jumps : null,
                    bool(row, "icy_ring"), bool(row, "pristine")));
        }
        return new WaypointsResult.Found(fid, kind, waypoints);
    }

    private static RouteKind routeKind(String kind) {
        return switch (kind == null ? "" : kind) {
            case "carrier" -> RouteKind.CARRIER;
            case "neutron" -> RouteKind.NEUTRON;
            default -> null;
        };
    }

    private static String systemName(String name) {
        if (name == null) return null;
        String stripped = name.strip();
        return SYSTEM_NAME.matcher(stripped).matches() ? stripped : null;
    }

    private static Double nonNegative(double value) {
        return value >= 0 ? value : null;
    }

    private static boolean isFiniteNumber(JsonElement value) {
        return value.isJsonPrimitive() && value.getAsJsonPrimitive().isNumber() && Double.isFinite(value.getAsDouble());
    }

    /** A JSON boolean, or null when the field is missing, null or anything else. */
    private static Boolean bool(JsonObject object, String field) {
        JsonElement value = object.get(field);
        return value != null && value.isJsonPrimitive() && value.getAsJsonPrimitive().isBoolean() ? value.getAsBoolean() : null;
    }

    /** Another program's sentence, fit to be spoken: control characters gone, spaces collapsed, length capped. */
    static String plainSentence(String text) {
        if (text == null) return "";
        String clean = SPACES.matcher(CONTROL.matcher(text).replaceAll(" ")).replaceAll(" ").strip();
        return clean.length() > MAX_REFUSAL_LENGTH ? clean.substring(0, MAX_REFUSAL_LENGTH).strip() : clean;
    }

    /** The builds that pass the id and hull rules, with plain-label names, at most {@link #MAX_BUILDS}. */
    private static BuildsResult listed(JsonObject data) {
        String fid = fid(data);
        if (fid == null) return new BuildsResult.Refused("invalid_result", "No game account in the reply.");
        List<ShipBuild> builds = new ArrayList<>();
        for (JsonElement element : array(data, "builds")) {
            if (builds.size() == MAX_BUILDS) break;
            if (!element.isJsonObject()) continue;
            JsonObject build = element.getAsJsonObject();
            String id = string(build, "id");
            String hull = string(build, "hull");
            if (id == null || !BUILD_ID.matcher(id).matches() || hull == null || !HULL.matcher(hull).matches()) continue;
            if (builds.stream().anyMatch(b -> b.id().equals(id))) continue;
            double shipId = number(build, "shipId");
            builds.add(new ShipBuild(id, cleanLabel(string(build, "name"), hull), hull,
                    shipId >= 0 && shipId == Math.rint(shipId) && shipId <= Integer.MAX_VALUE ? (int) shipId : null));
        }
        return new BuildsResult.Listed(fid, builds);
    }

    /**
     * The parts that name a plain module symbol, at most {@link #MAX_PARTS} of each kind. A reply with no build
     * or no game account is refused, since what it lists could not be said to belong to anyone.
     */
    private static PartsResult parts(JsonObject data) {
        String fid = fid(data);
        JsonElement value = data.get("parts");
        JsonObject parts = value != null && value.isJsonObject() ? value.getAsJsonObject() : null;
        JsonElement buildValue = parts == null ? null : parts.get("build");
        JsonObject build = buildValue != null && buildValue.isJsonObject() ? buildValue.getAsJsonObject() : null;
        String hull = build == null ? null : string(build, "hull");
        if (fid == null || build == null || hull == null || !HULL.matcher(hull).matches())
            return new PartsResult.Refused("invalid_result", "The reply names no build or game account.");

        List<BuildPart> toBuy = new ArrayList<>();
        for (JsonElement element : array(parts, "toBuy")) {
            if (toBuy.size() == MAX_PARTS) break;
            if (!element.isJsonObject()) continue;
            JsonObject part = element.getAsJsonObject();
            String symbol = string(part, "symbol");
            double size = number(part, "size");
            if (symbol == null || !MODULE_SYMBOL.matcher(symbol).matches() || !(size >= 0 && size <= 8)) continue;
            String rating = string(part, "rating");
            String mount = string(part, "mount");
            double cost = number(part, "cost");
            toBuy.add(new BuildPart(symbol, cleanLabel(string(part, "name"), symbol), (int) size,
                    rating != null && RATING.matcher(rating).matches() ? rating : null,
                    mount != null && mount.matches("[FGT]") ? mount : null,
                    cost >= 0 ? Math.round(cost) : 0, kind(string(part, "kind"))));
        }
        List<StoredPart> inStorage = new ArrayList<>();
        for (JsonElement element : array(parts, "inStorage")) {
            if (inStorage.size() == MAX_PARTS) break;
            if (!element.isJsonObject()) continue;
            JsonObject part = element.getAsJsonObject();
            String symbol = string(part, "symbol");
            if (symbol == null || !MODULE_SYMBOL.matcher(symbol).matches()) continue;
            String system = string(part, "system");
            inStorage.add(new StoredPart(symbol, cleanLabel(string(part, "name"), symbol),
                    system != null && SYSTEM_NAME.matcher(system.strip()).matches() ? system.strip() : null));
        }
        double engineering = number(parts, "engineeringOnly");
        JsonElement owned = parts.get("hullOwned");
        String buildId = string(build, "id");
        return new PartsResult.Found(fid, new BuildParts(
                buildId != null && BUILD_ID.matcher(buildId).matches() ? buildId : null,
                cleanLabel(string(build, "name"), hull), hull,
                owned != null && owned.isJsonPrimitive() && owned.getAsJsonPrimitive().isBoolean() && owned.getAsBoolean(),
                toBuy, inStorage, engineering >= 0 && engineering <= MAX_PARTS ? (int) engineering : 0));
    }

    /**
     * The engineering FrameShift answered with, each part held to the protocol's rules, at most
     * {@link #MAX_ENGINEERING_MODULES} modules, {@link #MAX_SHORT_MATERIALS} materials and {@link #MAX_TRADES} trades.
     * A reply with no build or no game account is refused.
     */
    private static EngineeringResult engineering(JsonObject data) {
        String fid = fid(data);
        JsonObject engineering = object(data, "engineering");
        JsonObject build = engineering == null ? null : object(engineering, "build");
        String hull = build == null ? null : string(build, "hull");
        if (fid == null || build == null || hull == null || !HULL.matcher(hull).matches())
            return new EngineeringResult.Refused("invalid_result", "The reply names no build or game account.");

        List<EngineeringModule> modules = new ArrayList<>();
        for (JsonElement element : array(engineering, "modules")) {
            if (modules.size() == MAX_ENGINEERING_MODULES) break;
            if (!element.isJsonObject()) continue;
            JsonObject module = element.getAsJsonObject();
            String symbol = gameSymbol(module, "symbol");
            String blueprint = gameSymbol(module, "blueprint");
            Integer grade = grade(module, "grade");
            if (symbol == null || blueprint == null || grade == null) continue;
            String slot = string(module, "journalSlot");
            String experimental = gameSymbol(module, "experimental");
            modules.add(new EngineeringModule(
                    slot != null && JOURNAL_SLOT.matcher(slot).matches() ? slot : null,
                    symbol, cleanLabel(string(module, "name"), symbol),
                    blueprint, cleanLabel(string(module, "blueprintName"), blueprint), grade,
                    experimental,
                    experimental == null ? null : cleanLabel(string(module, "experimentalName"), experimental),
                    gameSymbol(module, "fittedBlueprint"), grade(module, "fittedGrade"),
                    engineer(object(module, "engineer")), moduleMaterials(module)));
        }
        List<ShortMaterial> materials = new ArrayList<>();
        for (JsonElement element : array(engineering, "materials")) {
            if (materials.size() == MAX_SHORT_MATERIALS) break;
            if (!element.isJsonObject()) continue;
            JsonObject material = element.getAsJsonObject();
            String symbol = gameSymbol(material, "symbol");
            Integer required = count(material, "required");
            if (symbol == null || required == null || required == 0) continue;
            Integer owned = count(material, "owned");
            Integer missing = count(material, "missing");
            boolean counted = owned != null && missing != null;
            materials.add(new ShortMaterial(symbol, cleanLabel(string(material, "name"), symbol),
                    materialKind(string(material, "category")), required,
                    counted ? owned : null, counted ? missing : null));
        }
        List<MaterialTrade> trades = new ArrayList<>();
        for (JsonElement element : array(engineering, "trades")) {
            if (trades.size() == MAX_TRADES) break;
            if (!element.isJsonObject()) continue;
            JsonObject trade = element.getAsJsonObject();
            String from = gameSymbol(trade, "from");
            String to = gameSymbol(trade, "to");
            Integer give = count(trade, "give");
            Integer get = count(trade, "get");
            MaterialKind kind = materialKind(string(trade, "category"));
            if (from == null || to == null || give == null || get == null || give == 0 || get == 0
                    || kind == MaterialKind.OTHER) continue;
            trades.add(new MaterialTrade(kind, from, cleanLabel(string(trade, "fromName"), from), give,
                    to, cleanLabel(string(trade, "toName"), to), get));
        }
        String buildId = string(build, "id");
        return new EngineeringResult.Found(fid, new BuildEngineering(
                buildId != null && BUILD_ID.matcher(buildId).matches() ? buildId : null,
                cleanLabel(string(build, "name"), hull), hull, modules, materials, trades));
    }

    /**
     * The engineers FrameShift found for a module, each held to the build-engineering engineer rules, at most
     * {@link #MAX_FOUND_ENGINEERS}. A reply with no game account is refused.
     */
    private static EngineerSearchResult foundEngineers(JsonObject data, String symbol) {
        String fid = fid(data);
        if (fid == null) return new EngineerSearchResult.Refused("invalid_result", "The reply names no game account.");
        JsonObject module = object(data, "module");
        List<Engineer> engineers = new ArrayList<>();
        for (JsonElement element : array(data, "engineers")) {
            if (engineers.size() == MAX_FOUND_ENGINEERS) break;
            Engineer engineer = element.isJsonObject() ? engineer(element.getAsJsonObject()) : null;
            if (engineer != null) engineers.add(engineer);
        }
        String name = module == null ? null : string(module, "name");
        return new EngineerSearchResult.Found(fid, new FoundEngineers(symbol, cleanLabel(name, symbol), engineers));
    }

    private static PowerTargetsResult powerTargets(JsonObject data) {
        String fid = fid(data);
        if (fid == null) return new PowerTargetsResult.Refused("invalid_result", "The reply names no game account.");
        List<PowerTarget> targets = new ArrayList<>();
        for (JsonElement element : array(data, "targets")) {
            if (targets.size() == MAX_POWER_TARGETS) break;
            PowerTarget target = element.isJsonObject() ? powerTarget(element.getAsJsonObject()) : null;
            if (target != null) targets.add(target);
        }
        int count = intValue(data, "count");
        return new PowerTargetsResult.Found(fid, new PowerTargets(Math.max(count, targets.size()), targets));
    }

    /** A target whose system looks like one, or null; a value outside its closed set is left out, not guessed. */
    private static PowerTarget powerTarget(JsonObject target) {
        String system = systemName(string(target, "system"));
        if (system == null) return null;
        double distance = number(target, "distance");
        return new PowerTarget(system, address(string(target, "address")),
                switch (lower(string(target, "priority"))) {
                    case "high" -> TargetPriority.HIGH;
                    case "low" -> TargetPriority.LOW;
                    default -> TargetPriority.NORMAL;
                },
                switch (lower(string(target, "type"))) {
                    case "acquisition" -> TargetType.ACQUISITION;
                    case "reinforcement" -> TargetType.REINFORCEMENT;
                    case "undermining" -> TargetType.UNDERMINING;
                    case "defence" -> TargetType.DEFENCE;
                    default -> null;
                },
                distance >= 0 ? distance : null);
    }

    private static String lower(String value) {
        return value == null ? "" : value.toLowerCase(Locale.ROOT);
    }

    /** An engineer with a plain name and a system that looks like one, or null. */
    private static Engineer engineer(JsonObject engineer) {
        if (engineer == null) return null;
        String name = cleanLabel(string(engineer, "name"), "");
        String system = string(engineer, "system");
        if (name.isEmpty() || system == null || !SYSTEM_NAME.matcher(system.strip()).matches()) return null;
        String address = string(engineer, "address");
        Integer maxGrade = grade(engineer, "maxGrade");
        double distance = number(engineer, "distance");
        return new Engineer(name, system.strip(),
                address(address),
                cleanLabel(string(engineer, "station"), ""), engineerAccess(string(engineer, "access")),
                grade(engineer, "rank"), maxGrade == null ? 0 : maxGrade,
                distance >= 0 ? distance : null);
    }

    /** A system address of digits that fits a long, or null. */
    private static Long address(String address) {
        if (address == null || !ADDRESS.matcher(address).matches()) return null;
        try {
            return Long.parseLong(address);
        } catch (NumberFormatException e) {
            return null;  // above a long: no system address is
        }
    }

    private static EngineerAccess engineerAccess(String access) {
        return switch (access == null ? "" : access) {
            case "unlocked" -> EngineerAccess.UNLOCKED;
            case "acquainted" -> EngineerAccess.ACQUAINTED;
            case "invited" -> EngineerAccess.INVITED;
            case "known" -> EngineerAccess.KNOWN;
            case "barred" -> EngineerAccess.BARRED;
            default -> EngineerAccess.UNKNOWN;
        };
    }

    private static MaterialKind materialKind(String category) {
        return switch (category == null ? "" : category) {
            case "raw" -> MaterialKind.RAW;
            case "manufactured" -> MaterialKind.MANUFACTURED;
            case "encoded" -> MaterialKind.ENCODED;
            default -> MaterialKind.OTHER;
        };
    }

    private static JsonObject object(JsonObject object, String field) {
        JsonElement value = object.get(field);
        return value != null && value.isJsonObject() ? value.getAsJsonObject() : null;
    }

    /** A game symbol of letters, digits and {@code _}, or null. */
    private static String gameSymbol(JsonObject object, String field) {
        String value = string(object, field);
        return value != null && GAME_SYMBOL.matcher(value).matches() ? value : null;
    }

    /**
     * A module's own material cost, symbol (lower case) to count, at most {@link #MAX_MODULE_MATERIALS}; entries
     * without a game symbol or a count of at least one are skipped, and a symbol sent twice is added up.
     */
    private static Map<String, Integer> moduleMaterials(JsonObject module) {
        Map<String, Integer> materials = new LinkedHashMap<>();
        for (JsonElement element : array(module, "materials")) {
            if (materials.size() == MAX_MODULE_MATERIALS) break;
            if (!element.isJsonObject()) continue;
            String symbol = gameSymbol(element.getAsJsonObject(), "symbol");
            Integer required = count(element.getAsJsonObject(), "required");
            if (symbol == null || required == null || required == 0) continue;
            materials.merge(symbol.toLowerCase(Locale.ROOT), required, Integer::sum);
        }
        return materials;
    }

    /** An engineering grade, 1 to 5, or null. */
    private static Integer grade(JsonObject object, String field) {
        double value = number(object, field);
        return value >= 1 && value <= 5 && value == Math.rint(value) ? (int) value : null;
    }

    /** A whole count of materials, 0 to 100 000, or null. */
    private static Integer count(JsonObject object, String field) {
        double value = number(object, field);
        return value >= 0 && value <= 100_000 && value == Math.rint(value) ? (int) value : null;
    }

    private static PartKind kind(String kind) {
        return switch (kind == null ? "" : kind) {
            case "guardian" -> PartKind.GUARDIAN;
            case "powerplay" -> PartKind.POWERPLAY;
            default -> PartKind.STANDARD;
        };
    }

    private static String fid(JsonObject data) {
        String fid = string(data, "fid");
        return fid != null && FID.matcher(fid).matches() ? fid : null;
    }

    private static JsonObject data(JsonObject message) {
        JsonElement value = message.get("data");
        return value != null && value.isJsonObject() ? value.getAsJsonObject() : new JsonObject();
    }

    /** Sends one tool call and waits for its answer, the connection dropping, or {@code wait}. */
    private Reply call(Peer peer, String tool, JsonObject arguments, Duration wait) {
        String id = UUID.randomUUID().toString();
        CompletableFuture<Reply> reply = new CompletableFuture<>();
        pending.put(id, new Pending(peer, reply));
        try {
            peer.send(toolCall(id, tool, arguments).toString());
            return reply.get(wait.toMillis(), TimeUnit.MILLISECONDS);
        } catch (TimeoutException e) {
            return new Reply.TimedOut();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return new Reply.TimedOut();
        } catch (ExecutionException | RuntimeException e) {
            log.warn("FrameShift call failed: {}", e.getMessage());
            return new Reply.Offline();
        } finally {
            pending.remove(id);
        }
    }

    /**
     * The search FrameShift answered with: its rows within range, with a plain system name and a distance, at most
     * {@link #MAX_HGE_SYSTEMS}. A reply naming no usable radius is refused, since the list would claim a range it
     * cannot vouch for.
     */
    private static HgeResult found(JsonObject message, String material, OptionalInt rangeLy) {
        JsonElement value = message.get("data");
        JsonObject data = value != null && value.isJsonObject() ? value.getAsJsonObject() : new JsonObject();
        double searched = number(data, "radius");
        if (!(searched > 0)) {
            log.warn("FrameShift answered an HGE search with no radius");
            return new HgeResult.Refused("invalid_result", "No search radius in the reply.");
        }
        int range = (int) Math.min(rangeLy.orElse(Integer.MAX_VALUE), Math.floor(searched));
        List<HgeSystem> systems = new ArrayList<>();
        for (JsonElement element : array(data, "systems")) {
            if (systems.size() == MAX_HGE_SYSTEMS) break;
            if (!element.isJsonObject()) continue;
            String name = string(element.getAsJsonObject(), "name");
            double distance = number(element.getAsJsonObject(), "distance");
            if (name == null || !SYSTEM_NAME.matcher(name.strip()).matches()) continue;
            if (!(distance >= 0 && distance <= range)) continue;
            if (systems.stream().anyMatch(s -> s.name().equalsIgnoreCase(name.strip()))) continue;
            systems.add(new HgeSystem(name.strip(), distance));
        }
        return new HgeResult.Found(new HgeSearch(material, cleanLabel(string(data, "materialName"), material), range,
                systems));
    }

    /**
     * Names the game client's language, so FrameShift answers module and material names as the game shows them.
     * Left out while it is not known, or is one the game client does not ship in, which FrameShift would refuse:
     * FrameShift then answers in English.
     */
    private void addLanguage(JsonObject arguments) {
        clientLanguage.get()
                .filter(GameLanguage.CLIENT_LANGUAGE_SET::contains)
                .ifPresent(language -> arguments.addProperty("language", announcementCode(language)));
    }

    /** A text message from a connected program. Anything not addressed to this link is ignored. */
    public void onMessage(Peer peer, String text) {
        JsonObject message;
        try {
            JsonElement parsed = JsonParser.parseString(text);
            if (!parsed.isJsonObject()) return;
            message = parsed.getAsJsonObject();
        } catch (RuntimeException e) {
            log.debug("Ignoring non-JSON integration message");
            return;
        }
        String type = string(message, "type");
        if ("integration.register".equals(type)) {
            register(peer, message);
        } else if ("tool_result".equals(type)) {
            toolResult(peer, message);
        } else if ("announce".equals(type)) {
            announce(peer, message);
        } else if ("announce_cancel".equals(type)) {
            cancelAnnouncement(peer, message);
        } else if ("alert_destination".equals(type)) {
            holdDestination(peer, message);
        }
    }

    /**
     * FrameShift's alert pointed to another system. Kept only from the registered connection, with a usable game
     * account, system name and address; anything else is dropped without an answer, since none is expected.
     */
    private void holdDestination(Peer peer, JsonObject message) {
        Registration reg = registration;
        if (reg == null || reg.peer() != peer) return;
        String fid = string(message, "fid");
        String system = systemName(string(message, "system"));
        Long address = address(string(message, "address"));
        if (fid == null || !FID.matcher(fid).matches() || system == null || address == null) {
            log.debug("Ignoring an unusable FrameShift alert destination");
            return;
        }
        holdAlertDestination(new AlertDestination(fid, system, address));
    }

    /**
     * A connection closed: forget it if it was FrameShift, fail its calls now rather than at the timeout, and
     * withdraw its unfinished ordinary announcements. Nothing more is sent to it, not even {@code announce_finished}.
     *
     * @param byPeer the other side closed it; false when Elite Intel closed it (shutting the socket down), which
     *               is not news to the commander
     */
    public void onClose(Peer peer, boolean byPeer) {
        Registration reg = registration;
        if (reg != null && reg.peer() == peer) {
            registration = null;
            log.info("FrameShift Command disconnected");
            if (byPeer) connectionNotice.accept(false);
        }
        pending.values().stream()
                .filter(p -> p.peer() == peer)
                .forEach(p -> p.reply().complete(new Reply.Offline()));
        unfinished.forEach((id, line) -> {
            if (line.peer() == peer && unfinished.remove(id, line) && !line.critical()) speech.cancel(line.handle());
        });
    }

    private void register(Peer peer, JsonObject message) {
        if (!CLIENT.equals(string(message, "client"))) {
            peer.send(registered(false, "unknown_client", "Only " + CLIENT + " can register.").toString());
            return;
        }
        if (intValue(message, "version") != PROTOCOL_VERSION) {
            peer.send(registered(false, "unsupported_version", "Protocol version " + PROTOCOL_VERSION + " is supported.").toString());
            return;
        }
        List<Page> pages = pagesOf(message);
        if (pages.isEmpty()) {
            peer.send(registered(false, "no_valid_pages", "No page had a valid id.").toString());
            return;
        }
        boolean wasConnected = registration != null;
        List<String> hgeMaterials = hgeMaterialsOf(message);
        boolean shipBuilds = declares(message, LIST_BUILDS_TOOL) && declares(message, BUILD_PARTS_TOOL);
        boolean buildEngineering = declares(message, BUILD_ENGINEERING_TOOL);
        boolean findEngineer = declares(message, FIND_ENGINEER_TOOL);
        boolean powerTargets = declares(message, POWER_TARGETS_TOOL);
        boolean routes = declares(message, LIST_ROUTES_TOOL) && declares(message, ROUTE_WAYPOINTS_TOOL)
                && declares(message, TRACK_ROUTE_TOOL);
        boolean tacticalHud = declares(message, TACTICAL_HUD_TOOL);
        boolean hudLayouts = declares(message, HUD_LAYOUT_TOOL);
        boolean mirror = declares(message, MIRROR_TOOL);
        boolean seatPosition = declares(message, SEAT_POSITION_TOOL);
        boolean scroll = declares(message, SCROLL_TOOL);
        registration = new Registration(peer, List.copyOf(pages), List.copyOf(hgeMaterials), shipBuilds,
                buildEngineering, findEngineer, powerTargets, routes, tacticalHud, hudLayouts, mirror, seatPosition,
                scroll);
        log.info("FrameShift Command registered {} pages, {} destinations, {} HGE materials, ship builds {}, "
                        + "build engineering {}, find engineer {}, power targets {}, routes {}, tactical HUD {}, "
                        + "HUD layouts {}, mirror {}, seat position {}, scroll {}",
                pages.size(), destinations().size(), hgeMaterials.size(), shipBuilds, buildEngineering, findEngineer,
                powerTargets, routes, tacticalHud, hudLayouts, mirror, seatPosition, scroll);
        peer.send(registered(true, null, null).toString());
        if (!wasConnected) connectionNotice.accept(true);
    }

    private void announce(Peer peer, JsonObject message) {
        String id = string(message, "id");
        Registration reg = registration;
        if (reg == null || reg.peer() != peer) {
            peer.send(announceResult(id, "not_registered", "Register before sending announcements.").toString());
            return;
        }
        String raw = string(message, "text");
        String text = raw == null ? "" : SPACES.matcher(CONTROL.matcher(raw).replaceAll(" ")).replaceAll(" ").strip();
        if (text.isEmpty()) {
            peer.send(announceResult(id, "empty_text", "The text is empty.").toString());
            return;
        }
        if (text.length() > MAX_ANNOUNCEMENT_LENGTH) {
            peer.send(announceResult(id, "text_too_long",
                    "At most " + MAX_ANNOUNCEMENT_LENGTH + " characters.").toString());
            return;
        }
        String languageCode = string(message, "lang");
        Language language = languageCode == null ? null : ANNOUNCEMENT_LANGUAGES.get(languageCode);
        if (languageCode != null && language == null) {
            peer.send(announceResult(id, "unsupported_language", "Supported: " + SUPPORTED_LANGUAGES + ".").toString());
            return;
        }
        // WHY a check and not a reservation: one connection's messages are handled in order, and only the registered
        // connection gets this far, so no other announce can take the id between here and trackUntilFinished.
        if (id != null && unfinished.containsKey(id)) {
            peer.send(announceResult(id, "duplicate_id", "A line with this id has not finished yet.").toString());
            return;
        }
        boolean critical = isTrue(message, "critical");
        String category = string(message, "category");
        if (category != null && NARRATED_HERE.contains(category)) {
            // WHY accepted and finished, not refused: a refused line is an error on FrameShift's side, and a line
            // that never reached us it speaks in its own voice. Skipped before the rate cap, so it uses no room.
            log.info("FrameShift announcement {} not spoken, Elite Intel narrates {}: {}", id, category, text);
            peer.send(announceResult(id, null, null).toString());
            if (id != null) sendFinished(peer, id, true);
            return;
        }
        // WHY critical lines have a cap of their own: they are FrameShift's Tactical HUD Critical alerts, and one
        // held back by a burst of ordinary lines would be the one that mattered.
        int cap = critical ? MAX_CRITICAL_ANNOUNCEMENTS : MAX_ANNOUNCEMENTS;
        if (!admit(critical ? recentCriticalAnnouncements : recentAnnouncements, cap)) {
            peer.send(announceResult(id, "rate_limited", "At most " + cap + (critical ? " critical" : "")
                    + " announcements every " + ANNOUNCEMENT_WINDOW.toSeconds() + " seconds.").toString());
            return;
        }
        log.info("FrameShift announcement {} ({}{}): {}", id, category == null ? "no category" : category,
                critical ? ", critical" : "", text);
        VocalisationHandle line = speech.speak(text, language, critical);
        peer.send(announceResult(id, null, null).toString());
        if (id != null) trackUntilFinished(peer, id, new SpokenLine(peer, line, critical));
    }

    /**
     * Sends {@code announce_finished} once the line has left the speech queue, unless the connection closed first.
     * WHY registered after {@code announce_result}: a line no Mouth accepts fails at once, and FrameShift must hear
     * it was accepted before it hears it finished.
     */
    private void trackUntilFinished(Peer peer, String id, SpokenLine line) {
        unfinished.put(id, line);
        line.handle().completion().whenComplete((ignored, failure) -> {
            if (unfinished.remove(id, line)) sendFinished(peer, id, failure == null);
        });
    }

    /** Called on the Mouth's thread as a line ends. */
    private static void sendFinished(Peer peer, String id, boolean ok) {
        try {
            peer.send(announceFinished(id, ok).toString());
        } catch (RuntimeException e) {
            // WHY broad: a thread boundary. The connection can close just as the line ends, and the socket library
            // throws its own exception for that. The line is over either way, and the close is handled by onClose.
            log.debug("Could not tell FrameShift announcement {} finished: {}", id, e.getMessage());
        }
    }

    /**
     * FrameShift withdraws a line that went stale. Only the registered connection may, only for its own line, and
     * never for a critical one; an unknown or finished id is ignored. The line's {@code announce_finished} follows.
     */
    private void cancelAnnouncement(Peer peer, JsonObject message) {
        Registration reg = registration;
        if (reg == null || reg.peer() != peer) return;
        String id = string(message, "id");
        SpokenLine line = id == null ? null : unfinished.get(id);
        if (line == null || line.peer() != peer || line.critical()) return;
        speech.cancel(line.handle());
    }

    /** True, and counted in {@code recent}, when fewer than {@code cap} were accepted within the window. */
    private boolean admit(Deque<Long> recent, int cap) {
        long now = nanoClock.getAsLong();
        long windowStart = now - ANNOUNCEMENT_WINDOW.toNanos();
        synchronized (recent) {
            while (!recent.isEmpty() && recent.peekFirst() - windowStart <= 0) {
                recent.pollFirst();
            }
            if (recent.size() >= cap) return false;
            recent.addLast(now);
            return true;
        }
    }

    /**
     * The code an announcement names {@code language} by: the ISO 639-1 code, and {@code pt-BR} for Brazilian
     * Portuguese. Exhaustive, so a new {@link Language} cannot be added without FrameShift being able to name it.
     */
    private static String announcementCode(Language language) {
        return switch (language) {
            case EN -> "en";
            case RU -> "ru";
            case UK -> "uk";
            case DE -> "de";
            case FR -> "fr";
            case ES -> "es";
            case PT -> "pt";
            case PTBZ -> "pt-BR";
            case IT -> "it";
        };
    }

    private void toolResult(Peer peer, JsonObject message) {
        String id = string(message, "id");
        Pending call = id == null ? null : pending.get(id);
        // Only the connection the call went to may answer it.
        if (call == null || call.peer() != peer) return;
        call.reply().complete(new Reply.Answered(message));
    }

    private static boolean isOk(JsonObject message) {
        return isTrue(message, "ok");
    }

    /** True only for a JSON {@code true}; missing or any other value is false. */
    private static boolean isTrue(JsonObject message, String field) {
        JsonElement value = message.get(field);
        return value != null && value.isJsonPrimitive() && value.getAsJsonPrimitive().isBoolean() && value.getAsBoolean();
    }

    private static JsonObject error(JsonObject message) {
        JsonElement error = message.get("error");
        return error != null && error.isJsonObject() ? error.getAsJsonObject() : new JsonObject();
    }

    /**
     * The materials of a declared HGE search, each a plain label, at most {@link #MAX_HGE_MATERIALS}; empty when
     * FrameShift declares no such tool.
     */
    private static List<String> hgeMaterialsOf(JsonObject message) {
        List<String> materials = new ArrayList<>();
        for (JsonElement tool : array(message, "tools")) {
            if (!tool.isJsonObject() || !FIND_HGE_TOOL.equals(string(tool.getAsJsonObject(), "name"))) continue;
            for (JsonElement element : array(tool.getAsJsonObject(), "materials")) {
                if (materials.size() == MAX_HGE_MATERIALS) break;
                String raw = element.isJsonPrimitive() ? element.getAsString() : null;
                String material = cleanLabel(raw, "");
                if (material.isEmpty() || materials.stream().anyMatch(m -> m.equalsIgnoreCase(material))) continue;
                materials.add(material);
            }
        }
        return materials;
    }

    private static boolean declares(JsonObject message, String toolName) {
        for (JsonElement tool : array(message, "tools")) {
            if (tool.isJsonObject() && toolName.equals(string(tool.getAsJsonObject(), "name"))) return true;
        }
        return false;
    }

    /** The pages that pass the rules, with their tabs, until a cap is reached: pages, then destinations. */
    private static List<Page> pagesOf(JsonObject message) {
        List<Page> pages = new ArrayList<>();
        JsonArray array = array(message, "pages");
        int destinations = 0;
        for (JsonElement element : array) {
            if (pages.size() == MAX_PAGES || destinations == MAX_DESTINATIONS) break;
            if (!element.isJsonObject()) continue;
            JsonObject page = element.getAsJsonObject();
            String id = string(page, "id");
            if (id == null || !PAGE_ID.matcher(id).matches()) continue;
            if (pages.stream().anyMatch(p -> p.id().equals(id))) continue;
            List<Tab> tabs = tabsOf(page, MAX_DESTINATIONS - destinations - 1);
            pages.add(new Page(id, cleanLabel(string(page, "label"), id), tabs));
            destinations += 1 + tabs.size();
        }
        return pages;
    }

    /** A page's tabs under the same id and label rules, at most {@link #MAX_TABS_PER_PAGE} and {@code room}. */
    private static List<Tab> tabsOf(JsonObject page, int room) {
        List<Tab> tabs = new ArrayList<>();
        int limit = Math.min(MAX_TABS_PER_PAGE, room);
        for (JsonElement element : array(page, "tabs")) {
            if (tabs.size() >= limit) break;
            if (!element.isJsonObject()) continue;
            String id = string(element.getAsJsonObject(), "id");
            if (id == null || !PAGE_ID.matcher(id).matches()) continue;
            if (tabs.stream().anyMatch(t -> t.id().equals(id))) continue;
            tabs.add(new Tab(id, cleanLabel(string(element.getAsJsonObject(), "label"), id)));
        }
        return tabs;
    }

    private static JsonArray array(JsonObject object, String field) {
        JsonElement value = object.get(field);
        return value != null && value.isJsonArray() ? value.getAsJsonArray() : new JsonArray();
    }

    /** A label as plain words: unsafe characters dropped, spaces collapsed, length capped; the id when nothing is left. */
    static String cleanLabel(String label, String fallback) {
        if (label == null) return fallback;
        String clean = SPACES.matcher(LABEL_UNSAFE.matcher(label).replaceAll(" ")).replaceAll(" ").strip();
        if (clean.length() > MAX_LABEL_LENGTH) clean = clean.substring(0, MAX_LABEL_LENGTH).strip();
        return clean.isEmpty() ? fallback : clean;
    }

    private static JsonObject pageArguments(Destination destination) {
        JsonObject arguments = new JsonObject();
        arguments.addProperty("page", destination.page().id());
        if (destination.tab() != null) arguments.addProperty("tab", destination.tab().id());
        return arguments;
    }

    private static JsonObject toolCall(String id, String tool, JsonObject arguments) {
        JsonObject call = new JsonObject();
        call.addProperty("version", PROTOCOL_VERSION);
        call.addProperty("type", "tool_call");
        call.addProperty("id", id);
        call.addProperty("target", CLIENT);
        call.addProperty("tool", tool);
        call.add("arguments", arguments);
        return call;
    }

    /** A refusal when {@code code} is set, otherwise acceptance. */
    private static JsonObject announceResult(String id, String code, String text) {
        JsonObject reply = new JsonObject();
        reply.addProperty("version", PROTOCOL_VERSION);
        reply.addProperty("type", "announce_result");
        if (id != null) reply.addProperty("id", id);
        reply.addProperty("ok", code == null);
        if (code != null) {
            JsonObject error = new JsonObject();
            error.addProperty("code", code);
            error.addProperty("message", text);
            reply.add("error", error);
        }
        return reply;
    }

    private static JsonObject announceFinished(String id, boolean ok) {
        JsonObject message = new JsonObject();
        message.addProperty("version", PROTOCOL_VERSION);
        message.addProperty("type", "announce_finished");
        message.addProperty("id", id);
        message.addProperty("ok", ok);
        return message;
    }

    /** An acceptance offers the speech lifecycle ({@code announce_finished}, {@code announce_cancel}). */
    private static JsonObject registered(boolean ok, String code, String text) {
        JsonObject reply = new JsonObject();
        reply.addProperty("version", PROTOCOL_VERSION);
        reply.addProperty("type", "integration.registered");
        reply.addProperty("client", CLIENT);
        reply.addProperty("ok", ok);
        if (ok) {
            reply.addProperty("speechLifecycle", true);
            return reply;
        }
        JsonObject error = new JsonObject();
        error.addProperty("code", code);
        error.addProperty("message", text);
        reply.add("error", error);
        return reply;
    }

    private static String string(JsonObject object, String field) {
        JsonElement value = object.get(field);
        return value != null && value.isJsonPrimitive() ? value.getAsString() : null;
    }

    /** A finite number, or NaN when the field is missing or not one. */
    private static double number(JsonObject object, String field) {
        JsonElement value = object.get(field);
        if (value == null || !value.isJsonPrimitive() || !value.getAsJsonPrimitive().isNumber()) return Double.NaN;
        double number = value.getAsDouble();
        return Double.isFinite(number) ? number : Double.NaN;
    }

    private static int intValue(JsonObject object, String field) {
        JsonElement value = object.get(field);
        try {
            return value != null && value.isJsonPrimitive() ? value.getAsInt() : -1;
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}
