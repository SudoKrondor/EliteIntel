package elite.intel.ui.overlay;

import com.google.common.eventbus.Subscribe;
import elite.intel.crew.CrewStation;
import elite.intel.db.managers.ShipManager;
import elite.intel.eventbus.GameEventBus;
import elite.intel.eventbus.UiBus;
import elite.intel.gameapi.NormalizedUserInputEvent;
import elite.intel.session.PlayerSession;
import elite.intel.session.SystemSession;
import elite.intel.ui.event.AiResponseLogEvent;
import elite.intel.ui.i18n.CrewStationLabel;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.awt.Color;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Supplier;

/**
 * What the HUD displays show, worked out once for all of them: every card that has something to show, which one is
 * live, the conversation as it happens, and the colours to draw it all in.
 * <p>
 * The overlay and the phone both draw from it, and either may run without the other - the commanders the phone is
 * for are the ones who turned the overlay off - so neither of them owns the poll. It runs while at least one display
 * listens, and stops when the last one leaves.
 * <p>
 * Cards are delivered on the feed's one poll thread, one poll at a time, so a display sees them in order. A
 * conversation line is delivered on the thread that published it, and a palette change on the thread that made it.
 */
public final class HudFeed {

    private static final Logger log = LogManager.getLogger(HudFeed.class);
    private static final int POLL_MS = 1000;
    /**
     * How many of the latest lines are kept for a display that has just opened, so it is not blank until somebody
     * speaks. Enough to read back the port VEGA just named.
     */
    static final int RECENT_LINES = 6;

    /**
     * A display drawing from the feed. The feed holds none of its own locks while it calls one, so a display may
     * block on its own.
     */
    public interface Listener {

        /**
         * The cards changed, or the display has just subscribed and these are the cards as they stand.
         */
        void cardsChanged(HudDeck cards);

        void lineSaid(HudLine line);

        /**
         * The commander recoloured the overlay. Every role is in the map. Only a display that draws in the overlay's
         * colours, rather than being the overlay, needs this.
         */
        default void paletteChanged(Map<HudOverlayColor, Color> palette) {
        }
    }

    private final List<HudObjectiveSource> sources;
    private final Supplier<Optional<HudObjective>> temporaryCard;
    private final Supplier<String> commanderName;
    private final Supplier<String> shipName;
    private final Supplier<Map<HudOverlayColor, Color>> storedColors;

    private final List<Listener> listeners = new CopyOnWriteArrayList<>();
    /**
     * Displays that subscribed since the cards last changed, still owed the cards as they stand.
     */
    private final Set<Listener> owed = ConcurrentHashMap.newKeySet();
    /**
     * Held for a whole poll, so two polls never interleave their deliveries: one can outlive a stop() that a new
     * subscribe() follows at once.
     */
    private final Object pollLock = new Object();
    private volatile HudDeck lastCards;
    private final AtomicLong lineIds = new AtomicLong();
    /**
     * Guarded by itself.
     */
    private final Deque<HudLine> recentLines = new ArrayDeque<>();
    /**
     * Every role, resolved. Null until first asked for, then read from the stored settings.
     */
    private volatile Map<HudOverlayColor, Color> palette;
    /**
     * Guarded by {@code this}. Null while no display listens.
     */
    private ScheduledExecutorService poll;

    /** Guarded by the class. */
    private static HudFeed instance;

    public static synchronized HudFeed getInstance() {
        if (instance == null) {
            instance = new HudFeed(defaultSources(),
                    () -> TemporaryHudCard.getInstance().current(),
                    () -> PlayerSession.getInstance().getPlayerName(),
                    HudFeed::currentShipName,
                    () -> HudOverlayColor.parseOverrides(SystemSession.getInstance().getHudOverlayLayout().colors()));
        }
        return instance;
    }

    /** Seam for tests: puts another feed in place of the app's own and returns the one it replaced. */
    static synchronized HudFeed replaceInstance(HudFeed replacement) {
        HudFeed replaced = getInstance();
        instance = replacement;
        return replaced;
    }

    /**
     * A feed over the given sources rather than the app's own. A seam for tests, public because the displays it
     * feeds live in other packages and are tested against it there.
     */
    public HudFeed(List<HudObjectiveSource> sources, Supplier<Optional<HudObjective>> temporaryCard,
            Supplier<String> commanderName, Supplier<String> shipName,
            Supplier<Map<HudOverlayColor, Color>> storedColors) {
        this.sources = List.copyOf(sources);
        this.temporaryCard = temporaryCard;
        this.commanderName = commanderName;
        this.shipName = shipName;
        this.storedColors = storedColors;
    }

    /**
     * Starts feeding a display. It gets the cards as they stand at once, then every change.
     */
    public synchronized void subscribe(Listener listener) {
        if (listeners.contains(listener)) return;
        owed.add(listener);
        listeners.add(listener);
        if (poll == null) {
            start();
        } else {
            // Not a wait for the next poll: a display that has just opened should not sit empty for a second.
            poll.execute(this::pollOnce);
        }
    }

    /**
     * Whether any display is showing the cards now: the overlay while it runs, the phone app while a paired phone is
     * connected. A command that opens a list card asks this, not whether the overlay runs, so a commander who
     * uses only the phone is not told to turn the overlay on.
     */
    public static boolean anyDisplayShowing() {
        return getInstance().hasDisplays();
    }

    /** Whether any display is subscribed to this feed. */
    public boolean hasDisplays() {
        return !listeners.isEmpty();
    }

    /**
     * Stops feeding a display, and stops the poll when it was the last one. Never waits for a poll in flight.
     */
    public synchronized void unsubscribe(Listener listener) {
        listeners.remove(listener);
        owed.remove(listener);
        if (!listeners.isEmpty() || poll == null) return;
        // shutdown(), not shutdownNow(): the last display can leave from the poll thread itself - an overlay whose
        // last process died while a card was being written to it - and that poll must be allowed to finish rather
        // than interrupt itself. Neither call waits, which is what lets a display leave while holding its own lock.
        poll.shutdown();
        poll = null;
        lastCards = null;
        unregisterBuses();
    }

    private void start() {
        // WHY not a Swing timer: every source reads the database - missions, bounties, routes, scanned bodies,
        // samples - so a poll is a handful of SQLite round trips, some of them scans of tables that only grow with
        // playtime. On the EDT that cost would land on the commander's UI once a second.
        poll = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread thread = new Thread(r, "hud-feed");
            thread.setDaemon(true);
            return thread;
        });
        poll.scheduleWithFixedDelay(this::pollOnce, 0, POLL_MS, TimeUnit.MILLISECONDS);
        // Two buses on purpose: the commander's words (NormalizedUserInputEvent) travel on the game bus, the AI's
        // reply (AiResponseLogEvent) on the UI bus. Registering on only one silently drops half the exchange.
        GameEventBus.register(this);
        UiBus.register(this);
    }

    /**
     * Unregistering is idempotent, so a stop after a failed start is harmless.
     */
    private void unregisterBuses() {
        try {
            GameEventBus.unregister(this);
        } catch (RuntimeException e) {
            log.debug("HUD feed already unregistered from the game bus: {}", e.getMessage());
        }
        try {
            UiBus.unregister(this);
        } catch (RuntimeException e) {
            log.debug("HUD feed already unregistered from the UI bus: {}", e.getMessage());
        }
    }

    void pollOnce() {
        // Deliberate catch-all boundary: a scheduled task that throws is silently cancelled, so one bad row in one
        // source would stop the cards updating for the rest of the session with nothing on screen to say why. Log
        // it and keep polling; the next poll works everything out from scratch anyway.
        try {
            synchronized (pollLock) {
                deliver(rank(temporaryCard.get(), sources));
            }
        } catch (RuntimeException e) {
            log.warn("HUD card poll failed, continuing: {}", e.toString());
        }
    }

    /**
     * Only on change, except to a display still owed the cards: an idle feed costs the displays nothing.
     */
    private void deliver(HudDeck cards) {
        boolean changed = !cards.equals(lastCards);
        lastCards = cards;
        for (Listener listener : listeners) {
            boolean wasOwed = owed.remove(listener);
            if (!changed && !wasOwed) continue;
            try {
                listener.cardsChanged(cards);
            } catch (RuntimeException e) {
                log.warn("A HUD display failed to take the cards, continuing: {}", e.toString());
            }
        }
    }

    /**
     * Every card with something to show: the one the commander called up by voice first, if any, then the ranked
     * ones, highest priority first. Ties keep the earlier source, so the order of {@code sources} is the tie-break.
     */
    static HudDeck rank(Optional<HudObjective> temporary, List<HudObjectiveSource> sources) {
        List<HudObjective> cards = new ArrayList<>();
        temporary.ifPresent(cards::add);
        // A stable sort, so equal priorities stay in source order.
        sources.stream()
                .map(HudObjectiveSource::currentObjective)
                .flatMap(Optional::stream)
                .sorted(Comparator.comparingInt(HudObjective::priority).reversed())
                .forEach(cards::add);
        return new HudDeck(cards);
    }

    /**
     * The card the ranking puts on the overlay when the commander has not called one up. This is where a
     * volunteered objective loses to work the commander actually took on - an accepted mission beats an
     * exobiology sampling list, whatever else is happening.
     */
    static Optional<HudObjective> highestPriority(List<HudObjectiveSource> sources) {
        return rank(Optional.empty(), sources).live();
    }

    /**
     * The sources the HUD runs, in the order they compete. Priority decides first; this order is only the
     * tie-break, which is what separates the equally-ranked ambient cards from each other. Visible so a test can
     * assert the ladder against the real order instead of a copy that can drift from it.
     */
    static List<HudObjectiveSource> defaultSources() {
        return List.of(
                new MassacreObjectiveSource(),
                new MissionObjectiveSource(),
                new TradeRouteObjectiveSource(),
                new MonetizedRouteObjectiveSource(),
                // Mining is listed ahead of exobiology because both are ambient: a commander in a ring is working
                // the ring, not the sampling list of the system it happens to sit in.
                new MiningObjectiveSource(),
                new ConstructionSiteObjectiveSource(),
                // After the construction card: it describes the same journey the route card does, plus what
                // the commander is flying there to buy, so it beats that one - but a build being hauled to
                // says more than one leg of the shopping for it, and ties go to whoever is registered first.
                new CommoditySearchObjectiveSource(),
                // The FrameShift ship-build shopping list: real work the commander asked for, standing until the last
                // part is bought, and after the commodity card for the same reason that one follows construction.
                BuildPartsCard.getInstance(),
                // Its engineering twin: the same kind of standing work, after it because the parts are bought first.
                BuildEngineeringCard.getInstance(),
                // Ahead of exobiology, its equal in rank: in a system the commander discovered, the survey
                // as a whole is the card in supercruise. It stands aside by itself when the ship is at a
                // body with sampling to do, which is when the exobiology card says more.
                new DiscoveryObjectiveSource(),
                new ExobiologyObjectiveSource(),
                // Ahead of the route card and behind everything else: a hunt is real work the commander
                // is doing right now, but they never accepted it the way they accept a contract. The
                // route it beats is usually the one back to the station to cash the vouchers in, which
                // is part of the hunt rather than a reason to stop showing it.
                new BountyHuntObjectiveSource(),
                // Its twin for a faction war: same rank, same reasoning, and never both at once - a
                // ship is in a resource site or in a conflict zone, not both.
                new ConflictZoneObjectiveSource(),
                // Last and weakest: where the commander is pointed, which is worth showing when nothing
                // else is and worth nothing next to what they are actually doing. A destination the app
                // worked out (material trader, broker, factors) enriches this card rather than competing
                // with it, so a stale errand can never claim the screen on its own.
                new ShipRouteObjectiveSource());
    }

    // -- conversation ---------------------------------------------------------

    @Subscribe
    public void onUserInput(NormalizedUserInputEvent event) {
        commanderLine(event.getText()).ifPresent(this::say);
    }

    @Subscribe
    public void onAiResponse(AiResponseLogEvent event) {
        aiLine(event.getData(), event.getSpeaker(), event.getStation()).ifPresent(this::say);
    }

    Optional<HudLine> commanderLine(String text) {
        if (text == null || text.isBlank()) return Optional.empty();
        return Optional.of(new HudLine(lineIds.incrementAndGet(), HudLine.Speaker.COMMANDER, commanderName.get(), text));
    }

    /**
     * A reply with a named speaker is a radio transmission - the AI is the only voice that speaks unattributed - and
     * radio is never shown (see {@link HudLine}). VEGA's line is labelled with the ship's name, a crew officer's
     * with its role, so the commander can tell who is talking.
     */
    Optional<HudLine> aiLine(String text, String radioSpeaker, CrewStation station) {
        if (text == null || text.isBlank()) return Optional.empty();
        if (radioSpeaker != null && !radioSpeaker.isBlank()) return Optional.empty();
        String name = station.isVega() ? shipName.get() : CrewStationLabel.of(station);
        return Optional.of(new HudLine(lineIds.incrementAndGet(), HudLine.Speaker.AI, name, text));
    }

    /**
     * The latest lines, oldest first, for a display that has just opened.
     */
    public List<HudLine> recentLines() {
        synchronized (recentLines) {
            return List.copyOf(recentLines);
        }
    }

    private void say(HudLine line) {
        synchronized (recentLines) {
            recentLines.addLast(line);
            while (recentLines.size() > RECENT_LINES) recentLines.removeFirst();
        }
        for (Listener listener : listeners) {
            try {
                listener.lineSaid(line);
            } catch (RuntimeException e) {
                log.warn("A HUD display failed to take a line, continuing: {}", e.toString());
            }
        }
    }

    // -- colours ----------------------------------------------------------------

    /**
     * The overlay's colours, every role: the commander's where they chose one, the shipped one elsewhere.
     */
    public Map<HudOverlayColor, Color> palette() {
        Map<HudOverlayColor, Color> known = palette;
        if (known == null) {
            known = resolve(storedColors.get());
            palette = known;
        }
        return known;
    }

    /**
     * The commander recoloured the overlay: {@code overrides} are the roles they changed. Every display is told.
     */
    public void publishPalette(Map<HudOverlayColor, Color> overrides) {
        Map<HudOverlayColor, Color> resolved = resolve(overrides);
        palette = resolved;
        for (Listener listener : listeners) {
            try {
                listener.paletteChanged(resolved);
            } catch (RuntimeException e) {
                log.warn("A HUD display failed to take the colours, continuing: {}", e.toString());
            }
        }
    }

    static Map<HudOverlayColor, Color> resolve(Map<HudOverlayColor, Color> overrides) {
        Map<HudOverlayColor, Color> resolved = new EnumMap<>(HudOverlayColor.class);
        for (HudOverlayColor role : HudOverlayColor.values()) {
            resolved.put(role, overrides.getOrDefault(role, role.defaultColor()));
        }
        return Map.copyOf(resolved);
    }

    /**
     * The AI speaks as the ship it flies.
     */
    private static String currentShipName() {
        ShipManager ships = ShipManager.getInstance();
        return ships.getShip() == null ? "AI" : ships.getShip().getShipName();
    }
}
