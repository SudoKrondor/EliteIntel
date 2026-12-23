package elite.intel.mobilehud;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import elite.intel.db.dao.MobileHudDao.Device;
import elite.intel.db.managers.MobileHudManager;
import elite.intel.db.util.Database;
import elite.intel.ui.overlay.HudFeed;
import elite.intel.ui.overlay.HudObjective;
import elite.intel.ui.overlay.HudOverlayColor;
import elite.intel.ui.overlay.HudRow;
import elite.intel.ui.event.AiResponseLogEvent;
import org.java_websocket.client.WebSocketClient;
import org.java_websocket.handshake.ServerHandshake;
import org.jdbi.v3.core.Handle;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLParameters;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;
import java.awt.Color;
import java.net.URI;
import java.security.GeneralSecurityException;
import java.security.cert.CertificateException;
import java.security.cert.X509Certificate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The phone link end to end: a real TLS socket on a free port, and a client that trusts the PC's certificate by its
 * fingerprint alone, as the Android app does.
 */
class MobileHudServerTest {

    private static final long WAIT_S = 5;

    private final AtomicBoolean inGame = new AtomicBoolean(true);
    private final HudFeed feed = new HudFeed(
            List.of(() -> Optional.of(new HudObjective("route", "ROUTE", null, List.of(HudRow.of("NEXT", "Sol"))))),
            Optional::empty, () -> "CMDR", () -> "Nomad", Map::of);
    private final FakeVoice voice = new FakeVoice();
    private final List<Phone> phones = new ArrayList<>();
    private MobileHudServer server;

    @BeforeEach
    void startTheServer() throws InterruptedException {
        server = new MobileHudServer(MobileHudManager.getInstance(), feed, 0, inGame::get, () -> "EN", () -> "2.0.0000",
                voice);
        server.start();
        long deadline = System.currentTimeMillis() + WAIT_S * 1000;
        while (!server.state().listening() && System.currentTimeMillis() < deadline) Thread.sleep(20);
        assertTrue(server.state().listening(), "the server came up");
    }

    @AfterEach
    void stopTheServerAndForgetThePhones() {
        phones.forEach(WebSocketClient::close);
        server.stop();
        try (Handle handle = Database.init()) {
            handle.execute("DELETE FROM mobile_hud_device");
            handle.execute("UPDATE mobile_hud SET identity = NULL, enabled = 0");
        }
    }

    @Test
    void aPhonePairsWithTheCodeAndGetsAFullScreenAtOnce() throws Exception {
        String code = server.beginPairing().orElseThrow().code();

        Phone phone = connect();
        phone.send(pair(code, "Pixel 7"));

        JsonObject paired = phone.next("hud.paired");
        assertEquals("hud.welcome", phone.next().get("type").getAsString(), "the welcome comes straight after");
        assertEquals("hud.palette", phone.next().get("type").getAsString());
        assertTrue(phone.next("hud.state").get("inGame").getAsBoolean());
        JsonObject ears = phone.next("hud.voice");
        assertEquals("handsFree", ears.get("mode").getAsString(), "the phone is told which button to show");
        assertFalse(ears.get("asleep").getAsBoolean());
        JsonObject cards = phone.next("hud.cards");
        assertEquals("route", cards.get("live").getAsString());

        List<Device> devices = server.devices();
        assertEquals(1, devices.size());
        assertEquals("Pixel 7", devices.getFirst().name());
        assertEquals(DeviceTokens.hash(paired.get("token").getAsString()), devices.getFirst().tokenHash(),
                "only the hash is kept");
        assertEquals(List.of("Pixel 7"), server.state().connected());
    }

    @Test
    void aPairedPhoneComesBackWithItsTokenAndHearsTheConversationAndColours() throws Exception {
        String token = pairPhone("Pixel 7");

        Phone phone = connect();
        phone.send(hello(token));
        phone.next("hud.welcome");
        phone.next("hud.cards");

        feed.onAiResponse(new AiResponseLogEvent("Docking granted."));
        JsonObject line = phone.next("hud.line");
        assertEquals("ai", line.get("speaker").getAsString());
        assertEquals("Docking granted.", line.get("text").getAsString());

        feed.publishPalette(Map.of(HudOverlayColor.PRIMARY, Color.WHITE));
        assertEquals("FFFFFF", phone.next("hud.palette").getAsJsonObject("colors").get("primary").getAsString());

        inGame.set(false);
        assertFalse(phone.next("hud.state").get("inGame").getAsBoolean());
    }

    @Test
    void whatAPhoneSaysAboutItselfIsKeptWithItsClientAndAppVersionForTheSupportBundle() throws Exception {
        String token = pairPhone("Pixel 7");
        JsonObject paired = JsonParser.parseString(server.devices().getFirst().diagnostics()).getAsJsonObject();
        assertEquals("test", paired.get("client").getAsString(), "a pair with no diagnostics still names its client");
        assertEquals("0", paired.get("app").getAsString());
        assertFalse(paired.has("model"), "the test's pair said nothing more about itself");

        Phone phone = connect();
        phone.send(MobileHudMessagesTest.fixture("hello-diagnostics.json").replace("b64url-32-random-bytes", token));
        phone.next("hud.welcome");

        JsonObject kept = JsonParser.parseString(server.devices().getFirst().diagnostics()).getAsJsonObject();
        assertEquals("Google Pixel 7 Pro", kept.get("model").getAsString());
        assertEquals("elite-intel-android", kept.get("client").getAsString());
        assertEquals("1.0.0", kept.get("app").getAsString());

        // A hello that says nothing keeps what was said before, with the client and its version brought up to date.
        phone.closeBlocking();
        Phone quiet = connect();
        quiet.send(hello(token));
        quiet.next("hud.welcome");
        JsonObject after = JsonParser.parseString(server.devices().getFirst().diagnostics()).getAsJsonObject();
        assertEquals("Google Pixel 7 Pro", after.get("model").getAsString());
        assertEquals("test", after.get("client").getAsString());
        assertEquals("0", after.get("app").getAsString());
    }

    @Test
    void refusalsAreKeptNewestFirstWithWhyForTheSupportBundle() throws Exception {
        for (int i = 0; i < MobileHudServer.REFUSALS_KEPT + 2; i++) {
            Phone stranger = connect();
            stranger.send(hello("not-a-token"));
            stranger.closeCode();
        }
        Phone future = connect();
        future.send("{\"version\": 2, \"type\": \"hud.hello\", \"token\": \"x\"}");
        future.closeCode();

        List<MobileHudServer.Refusal> refusals = server.recentRefusals();
        assertEquals(MobileHudServer.REFUSALS_KEPT, refusals.size());
        assertEquals(MobileHudServer.CLOSE_VERSION, refusals.getFirst().code());
        assertEquals("version: server 1, client 2", refusals.getFirst().reason());
        assertEquals(MobileHudServer.CLOSE_UNKNOWN_TOKEN, refusals.get(1).code());
    }

    @Test
    void aPhoneThatConnectsAfterALineWasSaidGetsItReplayed() throws Exception {
        String token = pairPhone("Pixel 7");
        Phone first = connect();
        first.send(hello(token));
        first.next("hud.cards");
        feed.onAiResponse(new AiResponseLogEvent("Fuel at forty percent."));
        first.next("hud.line");

        Phone second = connect();
        second.send(hello(token));

        assertEquals("Fuel at forty percent.", second.next("hud.line").get("text").getAsString());
    }

    @Test
    void aWrongOrSpentCodeIsRefused() throws Exception {
        String code = server.beginPairing().orElseThrow().code();
        Phone wrong = connect();
        wrong.send(pair("ZZZZ-ZZZZ", "Pixel 7"));
        assertEquals(MobileHudServer.CLOSE_PAIRING_EXPIRED, wrong.closeCode());

        Phone first = connect();
        first.send(pair(code, "Pixel 7"));
        first.next("hud.paired");
        Phone again = connect();
        again.send(pair(code, "Galaxy A53"));
        assertEquals(MobileHudServer.CLOSE_PAIRING_EXPIRED, again.closeCode(), "the code works once");

        assertTrue(server.state().refusal().isPresent(), "the dialog can say a phone reached the PC");
    }

    @Test
    void aClosedPairingDialogPairsNobody() throws Exception {
        String code = server.beginPairing().orElseThrow().code();
        server.endPairing();

        Phone phone = connect();
        phone.send(pair(code, "Pixel 7"));

        assertEquals(MobileHudServer.CLOSE_PAIRING_EXPIRED, phone.closeCode());
    }

    @Test
    void anUnknownTokenAnotherVersionOrAnythingButAPongIsRefused() throws Exception {
        Phone stranger = connect();
        stranger.send(hello("not-a-token"));
        assertEquals(MobileHudServer.CLOSE_UNKNOWN_TOKEN, stranger.closeCode());

        Phone future = connect();
        future.send("{\"version\": 2, \"type\": \"hud.hello\", \"token\": \"x\"}");
        assertEquals(MobileHudServer.CLOSE_VERSION, future.closeCode());

        String token = pairPhone("Pixel 7");
        Phone pushy = connect();
        pushy.send(hello(token));
        pushy.next("hud.welcome");
        pushy.send("{\"version\": 1, \"type\": \"hud.command\", \"action\": \"deploy_hardpoints\"}");
        assertEquals(MobileHudServer.CLOSE_BAD_MESSAGE, pushy.closeCode(), "VEGA's ears, never the game");

        Phone vague = connect();
        vague.send(hello(token));
        vague.next("hud.welcome");
        vague.send("{\"version\": 1, \"type\": \"hud.sleep\"}");
        assertEquals(MobileHudServer.CLOSE_BAD_MESSAGE, vague.closeCode(), "a sleep that does not say which way");
        assertTrue(voice.asked.isEmpty(), "and nothing reached VEGA");
    }

    @Test
    void aPhoneCanPutVegaToSleepAndHearsTheStateEveryPhoneHears() throws Exception {
        String token = pairPhone("Pixel 7");
        Phone phone = connect();
        phone.send(hello(token));
        phone.next("hud.voice");

        phone.send(MobileHudMessagesTest.fixture("sleep.json"));

        assertEquals("sleep true", voice.asked.poll(WAIT_S, TimeUnit.SECONDS));
        voice.announce(new VoiceControl.State(false, true));
        assertTrue(phone.next("hud.voice").get("asleep").getAsBoolean());

        voice.announce(new VoiceControl.State(true, true));
        assertEquals("ptt", phone.next("hud.voice").get("mode").getAsString(),
                "the commander switching to push-to-talk changes the phone's button");
    }

    @Test
    void pushToTalkIsHeldUntilTheReleaseAndLetGoWhenThePhoneGoes() throws Exception {
        voice.announce(new VoiceControl.State(true, false));
        String token = pairPhone("Pixel 7");
        Phone phone = connect();
        phone.send(hello(token));
        phone.next("hud.voice");

        phone.send(ptt(true));
        phone.send(ptt(true));
        assertEquals("talk true", voice.asked.poll(WAIT_S, TimeUnit.SECONDS));
        phone.send(ptt(false));
        assertEquals("talk false", voice.asked.poll(WAIT_S, TimeUnit.SECONDS),
                "the press said again opened nothing more; the release closed it");

        phone.send(ptt(true));
        assertEquals("talk true", voice.asked.poll(WAIT_S, TimeUnit.SECONDS));
        phone.closeBlocking();
        assertEquals("talk false", voice.asked.poll(WAIT_S, TimeUnit.SECONDS), "a phone that leaves lets go");
    }

    @Test
    void aPressThePhoneStopsSayingLapses() throws Exception {
        voice.announce(new VoiceControl.State(true, false));
        String token = pairPhone("Pixel 7");
        Phone phone = connect();
        phone.send(hello(token));
        phone.next("hud.voice");

        phone.send(ptt(true));
        assertEquals("talk true", voice.asked.poll(WAIT_S, TimeUnit.SECONDS));

        // Still connected, but silent: a phone whose Wi-Fi went, which the socket would take 30 seconds to notice.
        String lapsed = voice.asked.poll(MobileHudServer.TALK_LEASE_MS + 3_000, TimeUnit.MILLISECONDS);
        assertEquals("talk false", lapsed, "the microphone closes within the lease and a tick");
    }

    private static String ptt(boolean held) {
        return "{\"version\": 1, \"type\": \"hud.ptt\", \"held\": " + held + "}";
    }

    /**
     * VEGA's ears as the server sees them: what it was asked, in order, and a state the test sets.
     */
    private static final class FakeVoice implements VoiceControl {
        final BlockingQueue<String> asked = new LinkedBlockingQueue<>();
        private volatile State state = new State(false, false);
        private volatile java.util.function.Consumer<State> listener = s -> {
        };

        void announce(State next) {
            state = next;
            listener.accept(next);
        }

        @Override
        public State state() {
            return state;
        }

        @Override
        public void listen(java.util.function.Consumer<State> changes) {
            listener = changes;
        }

        @Override
        public void sleep(boolean asleep) {
            asked.add("sleep " + asleep);
        }

        @Override
        public void talk(boolean held) {
            asked.add("talk " + held);
        }
    }

    /** What voice paging asks: a phone that is paired but not connected shows nothing. */
    @Test
    void onlyAConnectedPhoneIsADisplay() throws Exception {
        assertFalse(feed.hasDisplays());
        String token = pairPhone("Pixel 7");
        awaitDisplays(false, "paired, not connected");

        Phone phone = connect();
        phone.send(hello(token));
        phone.next("hud.cards");
        assertTrue(feed.hasDisplays(), "connected");

        phone.closeBlocking();
        awaitDisplays(false, "gone again");
        assertEquals(1, server.devices().size(), "and still paired");
    }

    private void awaitDisplays(boolean expected, String when) throws InterruptedException {
        long deadline = System.currentTimeMillis() + WAIT_S * 1000;
        while (feed.hasDisplays() != expected && System.currentTimeMillis() < deadline) Thread.sleep(20);
        assertEquals(expected, feed.hasDisplays(), when);
    }

    @Test
    void aForgottenPhoneIsClosedAtOnceAndCannotComeBack() throws Exception {
        String token = pairPhone("Pixel 7");
        Phone phone = connect();
        phone.send(hello(token));
        phone.next("hud.welcome");

        server.forget(server.devices().getFirst());

        assertEquals(MobileHudServer.CLOSE_UNKNOWN_TOKEN, phone.closeCode());
        Phone back = connect();
        back.send(hello(token));
        assertEquals(MobileHudServer.CLOSE_UNKNOWN_TOKEN, back.closeCode());
    }

    @Test
    void turningTheSwitchOffTellsThePhoneWhy() throws Exception {
        String token = pairPhone("Pixel 7");
        Phone phone = connect();
        phone.send(hello(token));
        phone.next("hud.welcome");

        server.stop();

        assertEquals(MobileHudServer.CLOSE_TURNED_OFF, phone.closeCode());
        assertFalse(server.state().listening());
        assertTrue(server.beginPairing().isEmpty(), "nothing to pair with while off");
    }

    @Test
    void stoppingTheServicesLetsThePhoneGoWithoutSayingTheSwitchIsOff() throws Exception {
        String token = pairPhone("Pixel 7");
        Phone phone = connect();
        phone.send(hello(token));
        phone.next("hud.welcome");

        server.servicesStopped();

        // Going away, not 4005: the phone retries, finds nothing listening and says Elite Intel is not running.
        assertEquals(MobileHudServer.CLOSE_GOING_AWAY, phone.closeCode());
        assertFalse(server.state().listening());
        assertFalse(server.state().servicesRunning());
    }

    @Test
    void theSwitchListensOnlyWhileTheServicesRun() throws Exception {
        server.servicesStopped();

        server.setEnabled(true);
        assertFalse(server.state().listening(), "switch on, services stopped: nothing listens");

        server.servicesStarted();
        long deadline = System.currentTimeMillis() + WAIT_S * 1000;
        while (!server.state().listening() && System.currentTimeMillis() < deadline) Thread.sleep(20);
        assertTrue(server.state().listening(), "the services started with the switch on");
    }

    @Test
    void theServicesDoNotListenWithTheSwitchOff() {
        server.setEnabled(false);

        server.servicesStarted();

        assertTrue(server.state().servicesRunning());
        assertFalse(server.state().listening());
    }

    @Test
    void theCertificateIsKeptSoAPairedPhoneStillTrustsThePcAfterARestart() throws Exception {
        String before = server.fingerprint();

        server.stop();
        server.start();

        assertEquals(before, server.fingerprint());
    }

    // -- a phone ---------------------------------------------------------------------

    private String pairPhone(String name) throws Exception {
        String code = server.beginPairing().orElseThrow().code();
        Phone phone = connect();
        phone.send(pair(code, name));
        String token = phone.next("hud.paired").get("token").getAsString();
        phone.closeBlocking();
        return token;
    }

    private Phone connect() throws Exception {
        Phone phone = new Phone(URI.create("wss://127.0.0.1:" + server.boundPort()), server.fingerprint());
        phones.add(phone);
        assertTrue(phone.connectBlocking(WAIT_S, TimeUnit.SECONDS), "the TLS connection opened");
        return phone;
    }

    private static String pair(String code, String device) {
        return "{\"version\": 1, \"type\": \"hud.pair\", \"code\": \"" + code + "\", \"device\": \"" + device
                + "\", \"client\": \"test\", \"clientVersion\": \"0\"}";
    }

    private static String hello(String token) {
        return "{\"version\": 1, \"type\": \"hud.hello\", \"token\": \"" + token
                + "\", \"client\": \"test\", \"clientVersion\": \"0\"}";
    }

    /**
     * Trusts exactly the certificate with the fingerprint it was given, as the Android app does.
     */
    private static final class Phone extends WebSocketClient {
        private final BlockingQueue<JsonObject> messages = new LinkedBlockingQueue<>();
        private final CompletableFuture<Integer> closed = new CompletableFuture<>();

        Phone(URI uri, String fingerprint) throws GeneralSecurityException {
            super(uri);
            SSLContext tls = SSLContext.getInstance("TLS");
            tls.init(null, new TrustManager[]{new PinnedCertificate(fingerprint)}, null);
            setSocketFactory(tls.getSocketFactory());
        }

        @Override
        protected void onSetSSLParameters(SSLParameters parameters) {
            // No hostname check: the certificate is pinned by its fingerprint, and an IP address has no name.
        }

        JsonObject next() throws InterruptedException {
            JsonObject message = messages.poll(WAIT_S, TimeUnit.SECONDS);
            assertNotNull(message, "a message arrived");
            return message;
        }

        /**
         * The next message of this type, skipping others.
         */
        JsonObject next(String type) throws InterruptedException {
            long deadline = System.currentTimeMillis() + WAIT_S * 1000;
            while (System.currentTimeMillis() < deadline) {
                JsonObject message = messages.poll(100, TimeUnit.MILLISECONDS);
                if (message != null && type.equals(message.get("type").getAsString())) return message;
            }
            throw new AssertionError("no " + type + " arrived");
        }

        int closeCode() throws Exception {
            return closed.get(WAIT_S, TimeUnit.SECONDS);
        }

        @Override
        public void onOpen(ServerHandshake handshake) {
        }

        @Override
        public void onMessage(String message) {
            messages.add(JsonParser.parseString(message).getAsJsonObject());
        }

        @Override
        public void onClose(int code, String reason, boolean remote) {
            closed.complete(code);
        }

        @Override
        public void onError(Exception ex) {
        }
    }

    private record PinnedCertificate(String fingerprint) implements X509TrustManager {
        @Override
        public void checkServerTrusted(X509Certificate[] chain, String authType) throws CertificateException {
            try {
                if (!MobileHudIdentity.fingerprintOf(chain[0]).equals(fingerprint)) {
                    throw new CertificateException("not the paired PC");
                }
            } catch (GeneralSecurityException e) {
                throw new CertificateException(e);
            }
        }

        @Override
        public void checkClientTrusted(X509Certificate[] chain, String authType) throws CertificateException {
            throw new CertificateException("a phone does not take connections");
        }

        @Override
        public X509Certificate[] getAcceptedIssuers() {
            return new X509Certificate[0];
        }
    }
}
