package elite.intel.mobilehud;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import elite.intel.db.dao.MobileHudDao.Device;
import elite.intel.db.managers.MobileHudManager;
import elite.intel.session.Status;
import elite.intel.session.SystemSession;
import elite.intel.ui.overlay.HudDeck;
import elite.intel.ui.overlay.HudFeed;
import elite.intel.ui.overlay.HudLine;
import elite.intel.ui.overlay.HudOverlayColor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.java_websocket.WebSocket;
import org.java_websocket.handshake.ClientHandshake;
import org.java_websocket.server.DefaultSSLWebSocketServerFactory;
import org.java_websocket.server.WebSocketServer;

import java.awt.Color;
import java.net.BindException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.util.Deque;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedDeque;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;
import java.util.stream.Collectors;

/**
 * Sends the HUD to paired phones on the LAN: every card, the conversation, the overlay's colours and whether the game
 * is running. Protocol in {@code docs/integration/MobileHudProtocol.md}, feature in {@code docs/MOBILE_HUD.md}.
 * <p>
 * <b>A display, and VEGA's ears.</b> A phone can pair, say hello and answer a ping, and work the one button the
 * commander's voice mode gives it: Sleep/Wake in hands-free mode, push-to-talk in push-to-talk mode
 * ({@link VoiceControl}). Nothing it can send reaches the game, and anything else closes the connection.
 * <p>
 * It listens only while the commander has switched it on, on every interface, over TLS with the PC's own
 * certificate ({@link MobileHudIdentity}). This is not the integration socket: that one stays on loopback.
 */
public final class MobileHudServer {

    private static final Logger log = LogManager.getLogger(MobileHudServer.class);

    public static final int PORT = 7498;

    /**
     * A phone must pair or say hello within this long of connecting.
     */
    private static final long HELLO_LIMIT_MS = 10_000;
    private static final int PING_EVERY_TICKS = 5;
    /**
     * The PC's addresses are looked up again this often, in case Wi-Fi reconnected with a new one. Not every second:
     * listing the network interfaces is slow on Windows.
     */
    private static final int ADDRESSES_EVERY_TICKS = 30;

    /**
     * Windows' network categories are read this often, and whenever the addresses move. Asking PowerShell takes a
     * second, and a category changes only when the network does or the commander changes it in Settings.
     */
    private static final int PROFILES_EVERY_TICKS = 120;

    public static final int CLOSE_UNKNOWN_TOKEN = 4001;
    public static final int CLOSE_PAIRING_EXPIRED = 4002;
    public static final int CLOSE_VERSION = 4003;
    public static final int CLOSE_BAD_MESSAGE = 4004;
    public static final int CLOSE_TURNED_OFF = 4005;
    /**
     * The services were stopped: WebSocket's own "going away", which the phone takes for a lost link and retries, so it
     * keeps the cockpit through a restart and otherwise finds nothing listening - Elite Intel not running.
     */
    static final int CLOSE_GOING_AWAY = 1001;

    private static final int DEVICE_NAME_MAX = 60;

    /**
     * How long a phone's push-to-talk press holds the microphone open without being said again. The phone repeats it
     * every second while the button is down, so a phone that drops off the Wi-Fi mid-press closes the microphone
     * within this long rather than after the 30 seconds the socket takes to notice - with the microphone open on a
     * room VEGA would be taking orders from.
     */
    static final long TALK_LEASE_MS = 2_500;

    private static volatile MobileHudServer instance;

    /**
     * Why the last phone that tried was turned away, for the settings dialog: a commander whose phone will not
     * connect can see whether it reached the PC at all.
     *
     * @param at   epoch milliseconds
     * @param from the phone's address
     * @param code the close code it was sent, one of the {@code CLOSE_} constants
     * @param reason the close reason it was sent, which says more than the code for a version mismatch
     */
    public record Refusal(long at, String from, int code, String reason) {
    }

    /** How many refusals the support bundle is given: enough to see a pattern, not a log. */
    static final int REFUSALS_KEPT = 10;

    /**
     * What the settings dialog shows.
     *
     * @param enabled   the commander's switch
     * @param servicesRunning Elite Intel's services are running: the socket is up only while they are, so a phone sees
     *                  Elite Intel as not running when they are stopped
     * @param listening the socket is up
     * @param problem   why it is not, when it should be; null otherwise
     * @param port      the port it listens on
     * @param addresses the PC's addresses a phone can try, best first
     * @param connected the names of the phones connected now
     * @param connectedDevices the {@link Device#tokenHash}es of the phones connected now
     * @param refusal   the last phone turned away, if any
     * @param publicNetworks on Windows, the networks this PC is on that Windows treats as Public, where its firewall
     *                  usually drops phones
     * @param devicesRevision changes whenever a phone pairs, is forgotten or connects, so a list of {@link #devices}
     *                  needs reading again only when it moved
     */
    public record State(boolean enabled, boolean servicesRunning, boolean listening, Problem problem, int port,
                        List<String> addresses, List<String> connected, Set<String> connectedDevices, Optional<Refusal> refusal,
                        long devicesRevision, List<String> publicNetworks) {
    }

    public enum Problem {
        /**
         * Another program has the port.
         */
        PORT_IN_USE,
        /**
         * The certificate could not be made or read, or the socket failed to start for another reason.
         */
        FAILED
    }

    /**
     * What a phone scans.
     *
     * @param uri  the text of the QR code
     * @param code the pairing code inside it, which a commander could read out if a phone ever has to type it
     */
    public record PairingOffer(String uri, String code) {
    }

    private final MobileHudManager store;
    private final HudFeed feed;
    private final int port;
    private final BooleanSupplier inGame;
    private final Supplier<String> language;
    private final Supplier<String> appVersion;
    private final VoiceControl voice;
    /** Null in tests, which must not announce themselves on the network. */
    private final MobileHudAdvertiser advertiser;

    private final PairingCode pairing = new PairingCode();
    private final Map<WebSocket, Session> sessions = new ConcurrentHashMap<>();
    /**
     * Held while a phone is sent its opening messages and while anything is sent to every phone, so a phone that is
     * just joining never misses a change and never gets one before its welcome.
     */
    private final Object broadcastLock = new Object();
    /**
     * Guards {@link #feeding} and which phones count as paired, so the last phone leaving and a new one arriving
     * cannot unsubscribe the feed between them. Taken inside {@link #broadcastLock}, never the other way round.
     */
    private final Object feedLock = new Object();

    /** Guards {@link #talker} and {@link #talkUntil}. */
    private final Object talkLock = new Object();
    /** The phone holding push-to-talk down, or null. */
    private WebSocket talker;
    /** When that phone's press lapses unless it says it again. */
    private long talkUntil;

    // Guarded by this.
    private WebSocketServer server;
    private ScheduledExecutorService ticker;
    private MobileHudIdentity identity;

    // Guarded by feedLock.
    private boolean feeding;

    private volatile boolean listening;
    private volatile Problem problem;
    private volatile Refusal lastRefusal;
    /** The last {@link #REFUSALS_KEPT} refusals, newest first, for the support bundle. */
    private final Deque<Refusal> refusals = new ConcurrentLinkedDeque<>();
    private volatile String lastCards;
    private volatile Boolean lastInGame;
    private volatile List<String> addresses = List.of();
    private volatile List<String> publicNetworks = List.of();
    /** Asked on the next tick: the server just started, or the PC's addresses moved. */
    private volatile boolean profilesDue = true;
    /**
     * The stored switch, read once and then kept, since only {@link #setEnabled} changes it.
     */
    private volatile Boolean enabled;
    /** Written under this object's lock, so the switch and the services cannot start or stop the socket out of turn. */
    private volatile boolean servicesRunning;
    private final AtomicLong devicesRevision = new AtomicLong();
    private int ticks;

    private final HudFeed.Listener feedListener = new HudFeed.Listener() {
        @Override
        public void cardsChanged(HudDeck cards) {
            String json = MobileHudMessages.cards(cards);
            synchronized (broadcastLock) {
                lastCards = json;
                broadcast(json);
            }
        }

        @Override
        public void lineSaid(HudLine line) {
            synchronized (broadcastLock) {
                broadcast(MobileHudMessages.line(line));
            }
        }

        @Override
        public void paletteChanged(Map<HudOverlayColor, Color> palette) {
            synchronized (broadcastLock) {
                broadcast(MobileHudMessages.palette(palette));
            }
        }
    };

    /**
     * One connection. A phone is {@code paired} once it has paired or said hello with a known token; until then it
     * hears nothing.
     */
    private record Session(long openedAt, String tokenHash, String name) {
        static Session pending() {
            return new Session(System.currentTimeMillis(), null, null);
        }

        boolean paired() {
            return tokenHash != null;
        }
    }

    /**
     * Seam for tests: no mDNS.
     */
    MobileHudServer(MobileHudManager store, HudFeed feed, int port, BooleanSupplier inGame, Supplier<String> language,
                    Supplier<String> appVersion, VoiceControl voice) {
        this(store, feed, port, inGame, language, appVersion, voice, null);
    }

    MobileHudServer(MobileHudManager store, HudFeed feed, int port, BooleanSupplier inGame, Supplier<String> language,
                    Supplier<String> appVersion, VoiceControl voice, MobileHudAdvertiser advertiser) {
        this.advertiser = advertiser;
        this.store = store;
        this.feed = feed;
        this.port = port;
        this.inGame = inGame;
        this.language = language;
        this.appVersion = appVersion;
        this.voice = voice;
        voice.listen(this::voiceChanged);
    }

    public static MobileHudServer getInstance() {
        if (instance == null) {
            synchronized (MobileHudServer.class) {
                if (instance == null) {
                    instance = new MobileHudServer(MobileHudManager.getInstance(), HudFeed.getInstance(), PORT,
                            () -> Status.getInstance().isInGame(),
                            () -> SystemSession.getInstance().getLanguage().name(),
                            () -> SystemSession.getInstance().readVersionFromResources(),
                            new MobileHudVoice(), new MobileHudAdvertiser());
                }
            }
        }
        return instance;
    }

    // -- the switch -------------------------------------------------------------

    /**
     * The services started: listens if the commander's switch is on. Reads the setting, never writes it. The phone
     * link lives and dies with the services, so a phone sees Elite Intel as not running while they are stopped.
     */
    public void servicesStarted() {
        // Deliberate catch-all boundary: a phone link that cannot start must not take the services with it.
        try {
            synchronized (this) {
                servicesRunning = true;
                if (isEnabled()) start();
            }
        } catch (RuntimeException e) {
            log.error("Phone HUD could not start with the services: {}", e.toString());
        }
    }

    /**
     * The services stopped: closes the socket whatever the switch says, telling each phone only that the link is going
     * away, so it retries and then finds nothing listening rather than being told the switch was turned off.
     */
    public void servicesStopped() {
        synchronized (this) {
            servicesRunning = false;
        }
        stop(CLOSE_GOING_AWAY, "services stopped");
    }

    public boolean isEnabled() {
        Boolean known = enabled;
        if (known == null) {
            known = store.isEnabled();
            enabled = known;
        }
        return known;
    }

    /**
     * The commander's switch: stored, then applied. Turning it off waits up to a second for the socket to close, so
     * call it off the Swing thread.
     */
    public void setEnabled(boolean on) {
        store.setEnabled(on);
        synchronized (this) {
            enabled = on;
            if (on && servicesRunning) start();
        }
        if (!on) stop();
    }

    synchronized void start() {
        if (server != null) return;
        problem = null;
        profilesDue = true;
        try {
            identity = loadOrCreateIdentity();
            WebSocketServer socket = newSocket();
            socket.setWebSocketFactory(new DefaultSSLWebSocketServerFactory(identity.sslContext()));
            socket.setReuseAddr(true);
            socket.setDaemon(true);
            // A phone that vanished without closing - out of Wi-Fi range, battery gone - is noticed and dropped.
            socket.setConnectionLostTimeout(30);
            server = socket;
            socket.start();
        } catch (GeneralSecurityException | RuntimeException e) {
            log.error("Phone HUD could not start: {}", e.toString());
            problem = Problem.FAILED;
            server = null;
            return;
        }
        ticker = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread thread = new Thread(r, "mobile-hud-ticker");
            thread.setDaemon(true);
            return thread;
        });
        ticker.scheduleWithFixedDelay(this::tick, 1, 1, TimeUnit.SECONDS);
    }

    /**
     * Tells every phone it was switched off, then closes the socket. Waits up to a second for the socket to close,
     * which is what lets the switch be turned straight back on.
     */
    void stop() {
        stop(CLOSE_TURNED_OFF, "turned off");
    }

    private void stop(int closeCode, String closeReason) {
        pairing.withdraw();
        WebSocketServer socket;
        synchronized (this) {
            if (ticker != null) {
                ticker.shutdownNow();
                ticker = null;
            }
            socket = server;
            server = null;
        }
        // WHY outside the lock: closing runs each connection's onClose on the socket's own thread, and that must not
        // wait for this one.
        if (socket != null) {
            for (WebSocket conn : sessions.keySet()) conn.close(closeCode, closeReason);
            try {
                socket.stop(1000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        synchronized (feedLock) {
            sessions.clear();
            stopFeeding();
        }
        stopTalking(null);
        listening = false;
        if (advertiser != null) advertiser.stop();
    }

    private MobileHudIdentity loadOrCreateIdentity() throws GeneralSecurityException {
        Optional<byte[]> stored = store.identity();
        if (stored.isPresent()) {
            try {
                return MobileHudIdentity.load(stored.get());
            } catch (GeneralSecurityException e) {
                // A keystore that cannot be read is replaced: the only cost is that paired phones scan again,
                // which their signal-lost screen tells them to do.
                log.error("Stored phone HUD certificate unreadable, making a new one: {}", e.toString());
            }
        }
        MobileHudIdentity made = MobileHudIdentity.create();
        store.setIdentity(made.toPkcs12());
        return made;
    }

    // -- pairing ------------------------------------------------------------------

    /**
     * Opens pairing: a new one-time code, and the QR text that carries it. Empty while the server is not listening.
     */
    public synchronized Optional<PairingOffer> beginPairing() {
        // Not merely started: a socket that failed to bind has a server but nothing a phone could reach.
        if (server == null || identity == null || !listening) return Optional.empty();
        String code = pairing.issue();
        // Looked up now rather than cached: the commander is about to scan, so the addresses must be today's.
        addresses = LanAddresses.find();
        return Optional.of(new PairingOffer(pairingUri(addresses, server.getPort(), code, identity.fingerprint(),
                pcName()), code));
    }

    /**
     * The dialog showing the code closed: the code is withdrawn.
     */
    public void endPairing() {
        pairing.withdraw();
    }

    static String pairingUri(List<String> addresses, int port, String code, String fingerprint, String pcName) {
        return "eliteintel-hud://pair?v=" + MobileHudMessages.VERSION
                + "&a=" + String.join(",", addresses)
                + "&p=" + port
                + "&c=" + code
                + "&f=" + fingerprint
                + "&n=" + URLEncoder.encode(pcName, StandardCharsets.UTF_8);
    }

    // -- devices ------------------------------------------------------------------

    public List<Device> devices() {
        return store.devices();
    }

    /** The phones turned away lately, newest first. */
    public List<Refusal> recentRefusals() {
        return List.copyOf(refusals);
    }

    /** The addresses mDNS answers on now; empty when not advertising. */
    public List<String> advertisedOn() {
        return advertiser == null ? List.of() : advertiser.advertised();
    }

    /**
     * Revokes one phone's token. If it is connected now, it is closed at once, and told why.
     */
    public void forget(Device device) {
        store.forget(device.tokenHash());
        devicesRevision.incrementAndGet();
        sessions.forEach((conn, session) -> {
            if (device.tokenHash().equals(session.tokenHash())) conn.close(CLOSE_UNKNOWN_TOKEN, "unknown token");
        });
    }

    /**
     * Cheap enough to read every second on the Swing thread: nothing here touches the database or the network.
     */
    public State state() {
        boolean on = isEnabled();
        List<Session> paired = sessions.values().stream().filter(Session::paired).toList();
        return new State(on, servicesRunning, listening, on ? problem : null, port, listening ? addresses : List.of(),
                paired.stream().map(Session::name).toList(),
                paired.stream().map(Session::tokenHash).collect(Collectors.toUnmodifiableSet()),
                Optional.ofNullable(lastRefusal), devicesRevision.get(), listening ? publicNetworks : List.of());
    }

    // -- the socket ---------------------------------------------------------------

    private WebSocketServer newSocket() {
        return new WebSocketServer(new InetSocketAddress(port)) {
            @Override
            public void onOpen(WebSocket conn, ClientHandshake handshake) {
                sessions.put(conn, Session.pending());
            }

            /**
             * The close handshake began, from either side: the phone has left already.
             * <p>
             * WHY not only onClose: over TLS, Java-WebSocket can lose the wakeup that finishes a close. The socket is
             * then shut without onClose, which comes only from its lost-connection check, up to 45 seconds later, and
             * until then a phone that had gone counted as connected.
             */
            @Override
            public void onClosing(WebSocket conn, int code, String reason, boolean remote) {
                left(conn);
            }

            /** Also the only word of a phone that went without a close handshake. */
            @Override
            public void onClose(WebSocket conn, int code, String reason, boolean remote) {
                left(conn);
            }

            @Override
            public void onMessage(WebSocket conn, String text) {
                handle(conn, text);
            }

            @Override
            public void onError(WebSocket conn, Exception e) {
                if (conn != null) {
                    log.warn("Phone HUD connection error: {}", e.toString());
                    return;
                }
                // No connection: the server itself failed, almost always because it could not bind.
                listening = false;
                problem = e instanceof BindException ? Problem.PORT_IN_USE : Problem.FAILED;
                log.error("Phone HUD socket failed: {}", e.toString());
            }

            @Override
            public void onStart() {
                addresses = LanAddresses.find();
                listening = true;
                log.info("Phone HUD listening on port {}", getPort());
                advertise();
            }
        };
    }

    /**
     * A phone is gone. Called twice for most of them, so the second call finds nothing to do.
     */
    private void left(WebSocket conn) {
        stopTalking(conn);
        synchronized (feedLock) {
            Session session = sessions.remove(conn);
            if (session == null || !session.paired()) return;
            log.info("Phone HUD disconnected: {}", session.name());
            devicesRevision.incrementAndGet();
            if (sessions.values().stream().noneMatch(Session::paired)) stopFeeding();
        }
    }

    /**
     * The port actually bound, which differs from {@link #port} only when a test asks for any free one.
     */
    synchronized int boundPort() {
        return server == null ? -1 : server.getPort();
    }

    private void advertise() {
        String fingerprint = fingerprint();
        int bound = boundPort();
        if (advertiser != null && fingerprint != null && bound > 0) {
            advertiser.advertise(addresses, bound, fingerprint, pcName());
        }
    }

    synchronized String fingerprint() {
        return identity == null ? null : identity.fingerprint();
    }

    void handle(WebSocket conn, String text) {
        Session session = sessions.get(conn);
        if (session == null) return;
        MobileHudMessages.ClientMessage message;
        try {
            message = MobileHudMessages.parse(text);
        } catch (MobileHudMessages.BadMessage e) {
            refuse(conn, CLOSE_BAD_MESSAGE, "bad message");
            return;
        }
        if (session.paired()) {
            // A paired phone may answer pings and work VEGA's ears. Anything else is a client bug, not a request.
            switch (message.type()) {
                case "hud.pong" -> {
                }
                case "hud.sleep" -> {
                    if (message.asleep() == null) refuse(conn, CLOSE_BAD_MESSAGE, "bad message");
                    else voice.sleep(message.asleep());
                }
                case "hud.ptt" -> {
                    if (message.held() == null) refuse(conn, CLOSE_BAD_MESSAGE, "bad message");
                    else if (message.held()) startTalking(conn);
                    else stopTalking(conn);
                }
                default -> refuse(conn, CLOSE_BAD_MESSAGE, "bad message");
            }
            return;
        }
        if (message.version() != MobileHudMessages.VERSION) {
            refuse(conn, CLOSE_VERSION, "version: server " + MobileHudMessages.VERSION + ", client " + message.version());
            return;
        }
        switch (message.type()) {
            case "hud.pair" -> pair(conn, message);
            case "hud.hello" -> hello(conn, message);
            default -> refuse(conn, CLOSE_BAD_MESSAGE, "bad message");
        }
    }

    private void pair(WebSocket conn, MobileHudMessages.ClientMessage message) {
        if (!pairing.redeem(message.code())) {
            refuse(conn, CLOSE_PAIRING_EXPIRED, "pairing code expired");
            return;
        }
        String token = DeviceTokens.newToken();
        String hash = DeviceTokens.hash(token);
        String name = deviceName(message.device());
        store.addDevice(hash, name, System.currentTimeMillis());
        keepDiagnostics(hash, message);
        devicesRevision.incrementAndGet();
        log.info("Phone HUD paired: {}", name);
        conn.send(MobileHudMessages.paired(token));
        admit(conn, hash, name);
    }

    private void hello(WebSocket conn, MobileHudMessages.ClientMessage message) {
        if (message.token() == null) {
            refuse(conn, CLOSE_UNKNOWN_TOKEN, "unknown token");
            return;
        }
        String hash = DeviceTokens.hash(message.token());
        Optional<Device> device = store.device(hash);
        if (device.isEmpty()) {
            refuse(conn, CLOSE_UNKNOWN_TOKEN, "unknown token");
            return;
        }
        store.seen(hash, System.currentTimeMillis());
        keepDiagnostics(hash, message);
        devicesRevision.incrementAndGet();
        log.info("Phone HUD connected: {}", device.get().name());
        admit(conn, hash, device.get().name());
    }

    /**
     * Keeps what the phone said about itself for the support bundle (see {@link MobileHudReport}), with the program
     * it runs ({@code client}) and that program's version ({@code app}). A phone that says nothing more keeps what it
     * said last, with those two brought up to date.
     * <p>
     * WHY the client too: a client other than ours (an iOS one, see the iOS client guide) is someone else's program,
     * and a bundle must say whose before anyone reads a bug into ours.
     */
    private void keepDiagnostics(String tokenHash, MobileHudMessages.ClientMessage message) {
        JsonObject kept = message.diagnostics() != null
                ? message.diagnostics().deepCopy()
                : store.device(tokenHash).map(Device::diagnostics).map(MobileHudServer::storedDiagnostics)
                        .orElseGet(JsonObject::new);
        kept.addProperty("client", message.client() == null ? "" : message.client());
        kept.addProperty("app", message.clientVersion() == null ? "" : message.clientVersion());
        store.setDiagnostics(tokenHash, kept.toString());
    }

    private static JsonObject storedDiagnostics(String json) {
        try {
            JsonElement element = JsonParser.parseString(json);
            return element.isJsonObject() ? element.getAsJsonObject() : new JsonObject();
        } catch (JsonParseException e) {
            return new JsonObject();
        }
    }

    /**
     * The opening burst - welcome, colours, game state, cards, the last few lines - then every change.
     */
    private void admit(WebSocket conn, String tokenHash, String name) {
        synchronized (broadcastLock) {
            conn.send(MobileHudMessages.welcome(appVersion.get(), language.get(), pcName()));
            conn.send(MobileHudMessages.palette(feed.palette()));
            conn.send(MobileHudMessages.state(inGame.getAsBoolean()));
            VoiceControl.State ears = voice.state();
            conn.send(MobileHudMessages.voice(ears.pushToTalk(), ears.asleep()));
            String cards = lastCards;
            if (cards != null) conn.send(cards);
            feed.recentLines().forEach(line -> conn.send(MobileHudMessages.line(line)));
            synchronized (feedLock) {
                // A phone that closed during its burst is gone: putting it back would leak it.
                if (sessions.replace(conn, new Session(System.currentTimeMillis(), tokenHash, name)) == null) return;
                // Subscribing only schedules a poll, so it never waits for the cards delivery that takes broadcastLock.
                startFeeding();
            }
        }
    }

    // -- VEGA's ears ------------------------------------------------------------------

    private void voiceChanged(VoiceControl.State ears) {
        // A phone still holding push-to-talk when the commander turned it off would otherwise keep a press alive that
        // the next switch back on would find.
        if (!ears.pushToTalk()) stopTalking(null);
        synchronized (broadcastLock) {
            broadcast(MobileHudMessages.voice(ears.pushToTalk(), ears.asleep()));
        }
    }

    /**
     * A press, or the phone saying again that its button is still down. Only the first opens the microphone.
     */
    private void startTalking(WebSocket conn) {
        synchronized (talkLock) {
            if (talker == null) voice.talk(true);
            talker = conn;
            talkUntil = System.currentTimeMillis() + TALK_LEASE_MS;
        }
    }

    /**
     * Lets go of push-to-talk if {@code conn} holds it, or whoever holds it when {@code conn} is null.
     */
    private void stopTalking(WebSocket conn) {
        synchronized (talkLock) {
            if (talker == null || (conn != null && talker != conn)) return;
            talker = null;
            voice.talk(false);
        }
    }

    /** A press that was not said again in time: the phone is gone, or its link is. */
    private void lapseTalking() {
        synchronized (talkLock) {
            if (talker != null && System.currentTimeMillis() > talkUntil) {
                log.warn("Phone HUD push-to-talk lapsed: the phone stopped saying it was held");
                talker = null;
                voice.talk(false);
            }
        }
    }

    private void refuse(WebSocket conn, int code, String reason) {
        String from = conn.getRemoteSocketAddress() == null ? "?"
                : conn.getRemoteSocketAddress().getAddress().getHostAddress();
        lastRefusal = new Refusal(System.currentTimeMillis(), from, code, reason);
        refusals.addFirst(lastRefusal);
        while (refusals.size() > REFUSALS_KEPT) refusals.pollLast();
        log.warn("Phone HUD refused {}: {}", from, reason);
        conn.close(code, reason);
    }

    private void broadcast(String json) {
        sessions.forEach((conn, session) -> {
            if (session.paired() && conn.isOpen()) conn.send(json);
        });
    }

    /**
     * Called with {@link #feedLock} held.
     */
    private void startFeeding() {
        if (feeding) return;
        feeding = true;
        feed.subscribe(feedListener);
    }

    /**
     * Called with {@link #feedLock} held.
     */
    private void stopFeeding() {
        if (!feeding) return;
        feeding = false;
        feed.unsubscribe(feedListener);
        // A deck kept while nobody listened would be stale by the next connection.
        lastCards = null;
    }

    /**
     * Once a second: the game's state when it changed, a ping every five, and phones that never said hello dropped.
     */
    private void tick() {
        // Deliberate catch-all boundary: a scheduled task that throws is cancelled for good.
        try {
            boolean now = inGame.getAsBoolean();
            synchronized (broadcastLock) {
                if (lastInGame == null || lastInGame != now) {
                    lastInGame = now;
                    broadcast(MobileHudMessages.state(now));
                }
                if (++ticks % PING_EVERY_TICKS == 0) broadcast(MobileHudMessages.ping(System.currentTimeMillis()));
            }
            if (ticks % ADDRESSES_EVERY_TICKS == 0) {
                List<String> found = LanAddresses.find();
                if (!found.equals(addresses)) profilesDue = true;
                addresses = found;
                // The same addresses change nothing; a new lease moves the advertisement with it.
                advertise();
            }
            if (profilesDue || ticks % PROFILES_EVERY_TICKS == 0) {
                profilesDue = false;
                publicNetworks = WindowsNetworkProfiles.publicNetworks();
            }
            lapseTalking();
            long cutoff = System.currentTimeMillis() - HELLO_LIMIT_MS;
            sessions.forEach((conn, session) -> {
                if (!session.paired() && session.openedAt() < cutoff) refuse(conn, CLOSE_BAD_MESSAGE, "no hello");
            });
        } catch (RuntimeException e) {
            log.warn("Phone HUD tick failed, continuing: {}", e.toString());
        }
    }

    /**
     * What the phone calls the PC: its network name.
     */
    static String pcName() {
        return PcName.NAME;
    }

    /**
     * Looked up once: on Linux it can mean a DNS lookup.
     */
    private static final class PcName {
        static final String NAME = lookUp();

        private static String lookUp() {
            String windows = System.getenv("COMPUTERNAME");
            if (windows != null && !windows.isBlank()) return windows;
            try {
                return InetAddress.getLocalHost().getHostName();
            } catch (java.io.IOException e) {
                return "PC";
            }
        }
    }

    private static String deviceName(String offered) {
        String name = offered == null ? "" : offered.replaceAll("\\p{Cntrl}", "").strip();
        if (name.isEmpty()) return "Phone";
        return name.length() <= DEVICE_NAME_MAX ? name : name.substring(0, DEVICE_NAME_MAX);
    }
}
