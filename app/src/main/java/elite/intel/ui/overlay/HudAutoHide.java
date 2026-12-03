package elite.intel.ui.overlay;

import com.google.common.eventbus.Subscribe;
import elite.intel.db.managers.GlobalSettingsManager;
import elite.intel.eventbus.GameEventBus;
import elite.intel.gameapi.gamestate.dtos.GameEvents;
import elite.intel.session.Status;
import elite.intel.session.StatusFlags.GuiFocus;
import elite.intel.session.window.GameWindowFocus;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.Set;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * Takes the HUD overlay off screen while the commander is looking at something it would only be in the way of, and
 * puts it back when they return. Three settings decide what that is (Commander - Global Ship Settings), all off by
 * default: the galaxy or system map, station services, and any window other than the game's.
 * <p>
 * The overlay keeps running throughout - only {@code CFG hidden} goes down the pipe - so nothing said while it was
 * hidden is lost and nothing has to restart. Closing it for good is a different thing, the voice command's and the
 * AI tab's button's, and is not touched here: this never changes whether the overlay is on.
 * <p>
 * The game's screen arrives with every Status event and is acted on at once. Window focus has no event, so it is
 * polled, four times a second, and only while its setting is on.
 */
final class HudAutoHide {

    private static final Logger log = LogManager.getLogger(HudAutoHide.class);
    static final long POLL_MS = 250;

    /**
     * The system map's orrery view counts as the map: it is entered from the system map and shows the same thing.
     */
    private static final Set<GuiFocus> MAP_SCREENS = Set.of(GuiFocus.GALAXY_MAP, GuiFocus.SYSTEM_MAP, GuiFocus.ORRERY);

    /**
     * The three settings, read together.
     */
    record Rules(boolean inMap, boolean inStationServices, boolean whenGameUnfocused) {
        static final Rules NONE = new Rules(false, false, false);

        static Rules stored() {
            GlobalSettingsManager settings = GlobalSettingsManager.getInstance();
            return new Rules(settings.getHudHideInMap(), settings.getHudHideInStationServices(),
                    settings.getHudHideWhenGameUnfocused());
        }
    }

    /**
     * The decision, pure. The window is asked last and only when its rule is on, because asking costs a native
     * call. {@code galaxyMapMusic} is the journal's sign of the galaxy map, the only one there is on foot, where the
     * Status event carries no screen at all (see {@link Status#isGalaxyMapOpen()}).
     */
    static boolean shouldHide(Rules rules, GuiFocus screen, boolean galaxyMapMusic,
                              Supplier<GameWindowFocus.State> window) {
        if (rules.inMap() && (MAP_SCREENS.contains(screen) || galaxyMapMusic)) return true;
        if (rules.inStationServices() && screen == GuiFocus.STATION_SERVICES) return true;
        return rules.whenGameUnfocused() && window.get() == GameWindowFocus.State.ELSEWHERE;
    }

    private final Consumer<Boolean> sink;
    private final Supplier<Rules> storedRules;
    private final Supplier<GuiFocus> storedScreen;
    private final Supplier<Boolean> galaxyMapMusic;
    private final GameWindowFocus window;

    private volatile Rules rules = Rules.NONE;
    private volatile GuiFocus screen = GuiFocus.NO_FOCUS;
    private ScheduledExecutorService poll;
    /** What the overlay was last told. A fresh overlay process starts shown. */
    private boolean hidden;

    /**
     * @param sink told {@code true} to hide and {@code false} to show, only on a change
     */
    HudAutoHide(Consumer<Boolean> sink) {
        this(sink, Rules::stored, () -> Status.getInstance().getGuiFocus(),
                () -> Status.getInstance().isGalaxyMapMusicPlaying(), GameWindowFocus.forThisPlatform());
    }

    /**
     * Seam for tests.
     */
    HudAutoHide(Consumer<Boolean> sink, Supplier<Rules> storedRules, Supplier<GuiFocus> storedScreen,
                Supplier<Boolean> galaxyMapMusic, GameWindowFocus window) {
        this.sink = sink;
        this.storedRules = storedRules;
        this.storedScreen = storedScreen;
        this.galaxyMapMusic = galaxyMapMusic;
        this.window = window;
    }

    void start() {
        rules = readRules();
        screen = readScreen();
        GameEventBus.register(this);
        poll = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread thread = new Thread(r, "hud-overlay-auto-hide");
            thread.setDaemon(true);
            return thread;
        });
        poll.scheduleWithFixedDelay(this::evaluateSafely, 0, POLL_MS, TimeUnit.MILLISECONDS);
    }

    /**
     * Not synchronized, and never waits for the poll: the overlay calls this holding its own lock, and a poll in
     * flight may be waiting on that lock to send. A late poll writes into an overlay with no children left, which
     * is a no-op.
     */
    void stop() {
        if (poll != null) poll.shutdownNow();
        try {
            GameEventBus.unregister(this);
        } catch (RuntimeException e) {
            log.debug("HUD auto-hide already unregistered from game bus: {}", e.getMessage());
        }
        window.close();
    }

    /**
     * The commander changed one of the settings: applied now, not at the next restart of the overlay.
     */
    void reloadRules() {
        rules = readRules();
        evaluateSafely();
    }

    @Subscribe
    public void onStatus(GameEvents.StatusEvent event) {
        screen = GuiFocus.fromValue(event.getGuiFocus());
        evaluateSafely();
    }

    synchronized void evaluate() {
        boolean next = shouldHide(rules, screen, galaxyMapMusic.get(), window::current);
        if (next == hidden) return;
        hidden = next;
        sink.accept(next);
    }

    /**
     * Deliberate catch-all boundary: a scheduled task that throws is cancelled for good, and a bus subscriber that
     * throws costs the other subscribers nothing but this one its update. Either way the HUD stays as it was.
     */
    private void evaluateSafely() {
        try {
            evaluate();
        } catch (RuntimeException e) {
            log.warn("HUD auto-hide check failed, continuing: {}", e.toString());
        }
    }

    private Rules readRules() {
        try {
            return storedRules.get();
        } catch (RuntimeException e) {
            log.warn("Cannot read the HUD auto-hide settings, showing the HUD: {}", e.getMessage());
            return Rules.NONE;
        }
    }

    private GuiFocus readScreen() {
        try {
            return storedScreen.get();
        } catch (RuntimeException e) {
            return GuiFocus.NO_FOCUS;
        }
    }
}
