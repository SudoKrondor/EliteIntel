package elite.intel.mobilehud;

import elite.intel.db.managers.MobileHudManager;
import elite.intel.gameapi.NormalizedUserInputEvent;
import elite.intel.ui.event.AiResponseLogEvent;
import elite.intel.ui.overlay.HudFeed;
import elite.intel.ui.overlay.HudObjective;
import elite.intel.ui.overlay.HudObjectiveSource;
import elite.intel.ui.overlay.HudOverlayColor;
import elite.intel.ui.overlay.HudPage;
import elite.intel.ui.overlay.HudRow;
import io.nayuki.qrcodegen.QrCode;

import java.awt.Color;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * The real phone HUD server, fed with made-up cards and conversation, for working on the Android app without the game
 * or the whole of Elite Intel. Run it with {@code ./gradlew mobileHudDemo}. It keeps its own database under
 * {@code app/build/mobilehud-demo/}, so a phone paired with it stays paired across runs and the real settings are
 * never touched.
 * <p>
 * It prints the pairing code as a QR code in the terminal, and as a link that
 * {@code adb shell am start -d '<link>'} hands to a phone on USB. Type a command and Enter:
 * <ul>
 *     <li>{@code p} - a new pairing code (each works once)</li>
 *     <li>{@code s} - the game starts or stops (standby on the phone)</li>
 *     <li>{@code c} - recolour the overlay, or put the colours back</li>
 *     <li>{@code n} - turn the page of the bookmarks card, as "next page" does</li>
 *     <li>{@code l} - the next of Elite Intel's languages; the server restarts so the phones hear it in the welcome</li>
 *     <li>{@code v} - push-to-talk on or off, which swaps the phone's button between Sleep/Wake and push-to-talk</li>
 *     <li>{@code q} - quit</li>
 * </ul>
 * The phone's Sleep/Wake button works on a pretend VEGA here, and its push-to-talk presses are printed, so both can be
 * tried with no microphone behind them. The same role as {@code overlay/test-feed.sh} for the overlay.
 */
public final class MobileHudDemoServer {

    private static final String[] SAYINGS = {
            "request docking", "Docking request sent to Jameson Memorial.",
            "where can I sell palladium", "The best price for palladium within 20 light years is at Hutton Orbital, "
                    + "1.2 million credits a ton, 6.8 million light seconds from the star.",
            "how much fuel do we have", "Fuel at 72 percent. Enough for 9 more jumps.",
    };

    /** Elite Intel's languages, as the welcome names them. */
    private static final List<String> LANGUAGES = List.of("EN", "RU", "UK", "DE", "FR", "ES", "PT", "PTBZ", "IT", "PL");

    private MobileHudDemoServer() {
    }

    public static void main(String[] args) throws Exception {
        AtomicBoolean inGame = new AtomicBoolean(true);
        AtomicInteger kills = new AtomicInteger(11);
        AtomicInteger page = new AtomicInteger();
        AtomicInteger language = new AtomicInteger();

        HudObjectiveSource mission = () -> Optional.of(new HudObjective("mission", "MASSACRE", "HIP 21991", List.of(
                HudRow.of("TARGET", "Pirates"),
                HudRow.progress("KILLS", kills.get(), 40, kills.get() > 30 ? HudRow.State.GOOD : HudRow.State.WARN),
                HudRow.track("STACK", "4", List.of(HudRow.State.GOOD, HudRow.State.GOOD, HudRow.State.WARN,
                        HudRow.State.CRITICAL)),
                HudRow.of("REWARD", "48.2 M CR", HudRow.State.GOOD),
                HudRow.of("SHIELDS", "OFFLINE", HudRow.State.CRITICAL)), HudObjective.PRIORITY_STANDING + 10));
        HudObjectiveSource route = () -> Optional.of(new HudObjective("route", "ROUTE", "4 JUMPS", List.of(
                HudRow.of("NEXT", "Shinrarta Dezhra"),
                HudRow.of("STAR", "K (scoopable)", HudRow.State.GOOD),
                HudRow.of("FUEL", "72 %"))));
        HudObjectiveSource bookmarks = () -> {
            List<HudRow> rows = new ArrayList<>();
            for (int i = 1; i <= 19; i++) rows.add(HudRow.of(i + ".", "Bookmark number " + i));
            return Optional.of(new HudObjective("bookmarks", "BOOKMARKS", null, rows, 0,
                    new HudPage(page.get())));
        };

        HudFeed feed = new HudFeed(List.of(mission, route, bookmarks), Optional::empty, () -> "CMDR Demo",
                () -> "Nomad", Map::of);
        DemoVoice voice = new DemoVoice();
        MobileHudServer server = new MobileHudServer(MobileHudManager.getInstance(), feed, MobileHudServer.PORT,
                inGame::get, () -> LANGUAGES.get(language.get()), () -> "demo", voice, new MobileHudAdvertiser());
        server.start();
        for (int i = 0; i < 50 && !server.state().listening(); i++) Thread.sleep(100);
        if (!server.state().listening()) {
            System.out.println("Port " + MobileHudServer.PORT + " is taken - is Elite Intel running with the phone HUD on?");
            System.exit(1);
        }
        showPairing(server);

        ScheduledExecutorService ticks = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread thread = new Thread(r, "demo-ticks");
            thread.setDaemon(true);
            return thread;
        });
        ticks.scheduleAtFixedRate(() -> kills.set(kills.get() >= 40 ? 0 : kills.get() + 1), 3, 3, TimeUnit.SECONDS);
        AtomicInteger said = new AtomicInteger();
        ticks.scheduleAtFixedRate(() -> {
            int at = said.getAndAdd(2) % SAYINGS.length;
            feed.onUserInput(new NormalizedUserInputEvent(SAYINGS[at]));
            feed.onAiResponse(new AiResponseLogEvent(SAYINGS[at + 1]));
        }, 2, 12, TimeUnit.SECONDS);

        System.out.println("Commands: p = new code, s = game on/off, c = colours, n = next page, l = next language, "
                + "v = push-to-talk on/off, q = quit");
        BufferedReader in = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));
        boolean recoloured = false;
        String line;
        while ((line = in.readLine()) != null) {
            switch (line.trim()) {
                case "p" -> showPairing(server);
                case "s" -> System.out.println(inGame.getAndSet(!inGame.get()) ? "Game stopped" : "Game running");
                case "c" -> {
                    recoloured = !recoloured;
                    feed.publishPalette(recoloured ? Map.of(HudOverlayColor.PRIMARY, new Color(0x00D0FF)) : Map.of());
                    System.out.println(recoloured ? "Recoloured" : "Colours back");
                }
                case "n" -> System.out.println("Bookmarks page " + (page.updateAndGet(p -> (p + 1) % 3) + 1));
                case "l" -> {
                    String now = LANGUAGES.get(language.updateAndGet(l -> (l + 1) % LANGUAGES.size()));
                    server.stop();
                    server.start();
                    System.out.println("Language " + now);
                }
                case "v" -> System.out.println(voice.togglePushToTalk() ? "Push-to-talk on" : "Hands-free");
                case "q" -> {
                    server.stop();
                    System.exit(0);
                }
                default -> System.out.println("p, s, c, n, l, v or q");
            }
        }
    }

    /**
     * A pretend VEGA: the phone's Sleep/Wake works on it, and its push-to-talk is printed.
     */
    private static final class DemoVoice implements VoiceControl {
        private volatile State state = new State(false, false);
        private volatile java.util.function.Consumer<State> listener = s -> {
        };

        synchronized boolean togglePushToTalk() {
            change(new State(!state.pushToTalk(), state.asleep()));
            return state.pushToTalk();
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
        public synchronized void sleep(boolean asleep) {
            if (state.pushToTalk() || state.asleep() == asleep) return;
            System.out.println(asleep ? "The phone put VEGA to sleep" : "The phone woke VEGA");
            change(new State(false, asleep));
        }

        @Override
        public void talk(boolean held) {
            System.out.println(held ? "Push-to-talk HELD" : "Push-to-talk released");
        }

        private void change(State next) {
            state = next;
            listener.accept(next);
        }
    }

    private static void showPairing(MobileHudServer server) {
        MobileHudServer.PairingOffer offer = server.beginPairing().orElseThrow();
        System.out.println();
        System.out.println(qr(offer.uri()));
        System.out.println(offer.uri());
        System.out.println("On a phone over USB: adb shell am start -d '" + offer.uri() + "'");
        System.out.println();
    }

    /** Two rows of modules per line of text, so the code is square in a terminal. */
    private static String qr(String text) {
        QrCode code = QrCode.encodeText(text, QrCode.Ecc.MEDIUM);
        int quiet = 2;
        StringBuilder out = new StringBuilder();
        for (int y = -quiet; y < code.size + quiet; y += 2) {
            for (int x = -quiet; x < code.size + quiet; x++) {
                boolean top = code.getModule(x, y);
                boolean bottom = code.getModule(x, y + 1);
                // Light modules drawn, dark ones left blank: right for the dark terminals most people use.
                out.append(top ? (bottom ? ' ' : '▄') : (bottom ? '▀' : '█'));
            }
            out.append('\n');
        }
        return out.toString();
    }
}
