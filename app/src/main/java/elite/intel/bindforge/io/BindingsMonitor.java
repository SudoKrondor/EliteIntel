package elite.intel.bindforge.io;

import elite.intel.ai.hands.Bindings;
import elite.intel.ai.hands.FsdControls;
import elite.intel.ai.mouth.subscribers.events.AiVoxResponseEvent;
import elite.intel.bindforge.model.BindingSection;
import elite.intel.bindforge.rules.BindingConflictRules;
import elite.intel.bindforge.rules.BindingConflictScanner;
import elite.intel.bindforge.rules.VegaControls;
import elite.intel.bindforge.rules.VegaControlsReadiness;
import elite.intel.bindforge.rules.KeyAccess;
import elite.intel.bindforge.rules.KeyBindCheck;
import elite.intel.bindforge.rules.ReservedKeyChords;
import elite.intel.db.dao.BindingConflictDao;
import elite.intel.db.managers.BindingConflictManager;
import elite.intel.eventbus.GameEventBus;
import elite.intel.eventbus.UiBus;
import elite.intel.session.PlayerSession;
import elite.intel.ui.event.AppLogEvent;
import elite.intel.ui.event.BindingsFolderChangedEvent;
import elite.intel.ui.event.BindingsUpdatedEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.File;
import java.io.IOException;
import java.nio.file.*;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;

import static elite.intel.util.StringUtls.humanizeBindingName;
import static elite.intel.util.StringUtls.localizedSpeech;

/**
 * The BindingsMonitor class is responsible for monitoring changes to
 * key bindings files in the specified directory and updating the internal
 * bindings map accordingly. It continuously monitors the target directory
 * for file events and processes changes to ensure the bindings remain up to
 * date.
 * <p>
 * This class relies on the {@link KeyBindingsParser} to parse the contents of
 * key
 * bindings files and determine the mapping of actions to key bindings.
 * <p>
 * Features:
 * - Monitors a directory for changes to "*.binds" files.
 * - Automatically reloads and parses bindings when a new or modified file is
 * detected.
 * - Provides access to the current bindings map.
 * - Publishes {@link BindingsFolderChangedEvent} after any change in the folder, so BindForge's check runs again at the
 * next click on its tab (Storage S17). BindForge still does not watch the files itself.
 * <p>
 * Thread Safety:
 * - This class uses synchronization to ensure thread-safe access to start and
 * stop
 * monitoring operations.
 * <p>
 * Logging:
 * - Uses SLF4J for logging to provide information on status, errors, and events
 * during monitoring.
 * <p>
 * Exceptions:
 * - Captures and logs IOExceptions, InterruptedExceptions, and other unexpected
 * errors
 * during the monitoring process.
 */
public class BindingsMonitor {
    private static final Logger log = LogManager.getLogger(BindingsMonitor.class);
    /**
     * How many quiet seconds a reload is tried again in when the file to read could not be worked out. The game's
     * save is over well inside one; the rest is margin, and the limit keeps a folder that is genuinely broken from
     * writing a warning every second for the whole session.
     */
    private static final int RELOAD_RETRIES = 5;
    /** How long the game is given to finish writing before a change is read. */
    private static final Duration SETTLE = Duration.ofMillis(300);
    private static volatile BindingsMonitor instance;
    private final KeyBindingsParser parser;
    private final BindingsLoader bindingsLoader = new BindingsLoader();
    private final BindingConflictManager conflictManager = BindingConflictManager.getInstance();
    private Path bindingsDir;
    // Written by the monitor thread's initial parse and read by callers on other threads
    // (KeyBindCheck at startup, command execution), so publication must be visible.
    // WHY one field and not two: both views come from the same parse, and a reader that caught a new
    // one beside an old one would answer "which controls are missing" and "which chords collide" from
    // different generations of the file for as long as a re-parse takes.
    private volatile BindingsSnapshot snapshot;
    private File currentBindsFile;
    private Thread processingThread;
    private volatile boolean running;
    /**
     * Identity of the file contents behind the current {@link #snapshot}, so the watch loop can tell a
     * second notification about a write it already read from a genuinely new one. Elite writes the
     * .binds file more than once per save and each write arrives as its own ENTRY_MODIFY, which without
     * this re-parses an identical file, republishes {@link BindingsUpdatedEvent} and prints a second
     * "Key bindings updated" line - noise in the middle of the one activity that generates these events,
     * a commander sitting in the controls menu rebinding.
     */
    private String parsedFileFingerprint;
    /**
     * The warning last spoken for a read that failed, until a read succeeds - so a cause is said once, not again by
     * {@link #ensureBindingsLoaded()} racing the first parse, or by every {@link #reread()}.
     */
    private final AtomicReference<String> lastFailureSpoken = new AtomicReference<>();

    /**
     * The Elite controls a built-in command presses - {@link Bindings.GameCommand#isDrivenByApp()}.
     * Half of {@link #requiredControls()}, the single source for everything this class reports on: which
     * unbound controls are worth naming at startup, which conflicts are worth interrupting the commander
     * about, and which controls "auto-assign VEGA required binds" fills.
     * <p>
     * Deliberately NOT the whole {@code GameCommand} list. That list is Elite's entire control set, carried
     * so the bindings editor can show every control and a custom command step can name any of them; measured
     * against a commander's own binds file it calls well over a hundred controls missing - emotes, vanity
     * cameras, Galnet audio, turret pitch - and flags every vanilla-vs-vanilla overlap between them. A
     * commander rebinding their controls then heard "a hundred and forty-two required bindings unassigned",
     * and read a wall of names that buried the seventeen actually stopping a command from working.
     * <p>
     * The other half is the controls the commander's own custom commands press - see
     * {@link #useCustomCommandControls}. The bindings panel still shows every control and every conflict,
     * which is where a commander goes looking for the full picture.
     */
    private static final Set<String> APP_DRIVEN_ACTIONS = appDrivenActions();

    /** The built-in controls VEGA presses only for a feature it can run without - see {@link #vegaControls()}. */
    private static final Set<String> OPTIONAL_ACTIONS = Arrays.stream(Bindings.GameCommand.values())
            .filter(Bindings.GameCommand::isOptional)
            .map(Bindings.GameCommand::getGameBinding)
            .collect(Collectors.toUnmodifiableSet());

    /**
     * The controls the commander's custom commands tap or hold, handed over by the custom command registry
     * whenever its set loads or changes. Pushed in rather than read from here so {@code bindforge} does not
     * reach back into {@code ai.brain}.
     */
    private static volatile Set<String> customCommandControls = Set.of();

    /**
     * Every control VEGA needs bound: what a built-in command presses ({@link #APP_DRIVEN_ACTIONS}), then what
     * the commander's custom commands press. A custom command's control is required from the moment it is
     * saved - the commander chose it, so it counts as missing, is filled by auto-assign, and its conflicts are
     * reported like a built-in one's.
     * <p>
     * Hyperspace and Toggle Frame Shift Drive are alternatives: the commander's FSD choice decides which one the
     * built-in commands press, and the other is left out unless a custom command presses it.
     */
    public static Set<String> requiredControls() {
        return vegaControls().required();
    }

    /**
     * {@link #requiredControls()} with the ones VEGA can run without: the {@linkplain Bindings.GameCommand#isOptional()
     * optional} built-in ones - the fire triggers, which only the honk presses - that no custom command presses. Both
     * halves from one read of the custom commands' controls, so they always agree.
     * <p>
     * WHY a custom command makes one essential again: the commander chose that control for a command of their own, so
     * it is held to the same promise as every other custom command's control - named missing, listed in Anomalies, held
     * for - rather than shown as "only for the honk" while the command presses nothing (Krondor, 2026-12-19).
     */
    public static VegaControls vegaControls() {
        Set<String> custom = customCommandControls;
        Set<String> required = new LinkedHashSet<>(APP_DRIVEN_ACTIONS);
        required.remove(FsdControls.unusedControl());
        required.addAll(custom);
        Set<String> optional = new HashSet<>(OPTIONAL_ACTIONS);
        optional.removeAll(custom);
        return new VegaControls(required, optional);
    }

    /**
     * Replaces the custom-command half of {@link #requiredControls()}. Called by the custom command registry
     * with every binding id its steps use, each time its set loads or is replaced.
     */
    public static void useCustomCommandControls(Collection<String> bindingIds) {
        customCommandControls = bindingIds == null ? Set.of() : Set.copyOf(bindingIds);
    }

    private static Set<String> appDrivenActions() {
        Set<String> actions = new LinkedHashSet<>();
        for (Bindings.GameCommand cmd : Bindings.GameCommand.values()) {
            if (cmd.isDrivenByApp()) {
                actions.add(cmd.getGameBinding());
            }
        }
        return actions;
    }

    /**
     * Both views of one parse: the slot pairs a conflict scan needs, and the single key per action
     * that command execution presses. Replaced wholesale, never mutated.
     */
    private record BindingsSnapshot(
            Map<String, KeyBindingsParser.BindingSlots> slots,
            Map<String, KeyBindingsParser.KeyBinding> executable) {
    }

    private BindingsMonitor() {
        this.parser = KeyBindingsParser.getInstance();

    }

    public static BindingsMonitor getInstance() {
        if (instance == null) {
            synchronized (BindingsMonitor.class) {
                if (instance == null) {
                    instance = new BindingsMonitor();
                }
            }
        }
        return instance;
    }

    public synchronized void startMonitoring() throws IOException {
        this.bindingsDir = PlayerSession.getInstance().getBindingsDir();
        if (processingThread != null && processingThread.isAlive()) {
            log.warn("BindingsMonitor is already running");
            return;
        }
        running = true;
        processingThread = new Thread(this::monitorBindings, "BindingsMonitorThread");
        processingThread.start();
        log.info("BindingsMonitor started");
    }

    public synchronized void stopMonitoring() {
        if (processingThread == null || !processingThread.isAlive()) {
            log.warn("BindingsMonitor is not running");
            return;
        }
        running = false;
        processingThread.interrupt();
        try {
            processingThread.join(5000); // Wait up to 5 seconds for clean shutdown
            log.info("BindingsMonitor stopped");
        } catch (InterruptedException e) {
            log.error("Interrupted while waiting for BindingsMonitor to stop", e);
            Thread.currentThread().interrupt(); // Restore interrupted status
        }
        processingThread = null;
    }

    /**
     * Watches the bindings folder Elite-Intel is set to now, when it changed while this ran - the installation being
     * played changed (linux-several-installations.md, rule 2). Reads it at once. Does nothing while not running: the
     * next start reads the setting anyway.
     */
    public synchronized void watchAgain() {
        if (processingThread == null || !processingThread.isAlive()) return;
        stopMonitoring();
        try {
            startMonitoring();
        } catch (IOException e) {
            log.error("Could not watch the bindings folder {} again", PlayerSession.getInstance().getBindingsDir(), e);
        }
    }

    private void monitorBindings() {
        // WHY no folder check here: SetupCheck says what is wrong with the folder at startup, and the folder field
        // when it is changed. A check here spoke a second time, and one that looked for .binds called a fresh install
        // on a stock preset - the right folder, read from the installation - a folder with no bindings files.
        try (WatchService watchService = FileSystems.getDefault().newWatchService()) {
            bindingsDir.register(watchService, StandardWatchEventKinds.ENTRY_MODIFY,
                    StandardWatchEventKinds.ENTRY_CREATE);
            log.info("Monitoring key bindings in directory: {}", bindingsDir);

            // Initial parse of bindings
            parseAndUpdateBindings();

            BindsReloadRetry reloads = new BindsReloadRetry(bindingsLoader::bindsFileToRead, this::reloadIfChanged,
                    RELOAD_RETRIES, SETTLE);
            while (running) {
                WatchKey key = watchService.poll(1, TimeUnit.SECONDS);
                if (key == null) {
                    if (Thread.currentThread().isInterrupted() || !running) {
                        log.info("Shutting down BindingsMonitor due to interruption or stop signal");
                        return;
                    }
                    if (reloads.quietSecond()) {
                        // As after a batch of folder events below: the file just read is the one a save from the
                        // game's controls screen wrote, so its conflicts are taken in now, not at the next change.
                        checkForConflictsAndPersist();
                    }
                    continue;
                }

                List<WatchEvent<?>> events = key.pollEvents();
                for (WatchEvent<?> event : events) {
                    WatchEvent.Kind<?> kind = event.kind();
                    if (kind == StandardWatchEventKinds.ENTRY_MODIFY || kind == StandardWatchEventKinds.ENTRY_CREATE) {
                        Path changed = (Path) event.context();
                        if (changed.toString().endsWith(".binds")) {
                            reloads.changed(changed.toString());
                        }
                    }
                }
                // WHY any file, and an overflow too: BindForge's check judges everything in the folder, so any change
                // sends the next BindForge click through it; one that turns out to be nothing costs a silent read
                // (Alan, 2026-11-11, Storage S17 Q1 and Q2).
                if (!events.isEmpty()) UiBus.publish(new BindingsFolderChangedEvent());
                checkForConflictsAndPersist();
                boolean valid = key.reset();
                if (!valid) {
                    log.error("Watch key no longer valid; directory may be inaccessible");
                    GameEventBus.publish(new AiVoxResponseEvent(localizedSpeech("speech.warning.bindingsDirectoryInaccessible")));
                    break;
                }

            }
        } catch (IOException e) {
            log.error("IOException in BindingsMonitor", e);
            UiBus.publish(new AppLogEvent("Please check the bindings directory. Stopping services."));
        } catch (InterruptedException e) {
            log.info("BindingsMonitor interrupted, shutting down");
            Thread.currentThread().interrupt(); // Restore interrupted status
        } catch (Exception e) {
            log.error("Unexpected error in BindingsMonitor", e);
        }
    }

    /**
     * Reads {@code activeFile} again after the bindings folder changed, if it is the one that changed, is another file
     * than before, or - on a retry ({@code changed} null) - differs from what was last parsed. The lookup, its wait
     * and its retries are {@link BindsReloadRetry}'s.
     */
    private void reloadIfChanged(File activeFile, String changed) {
        boolean activeFileWasModified = changed == null || activeFile.getName().equals(changed);
        boolean activeFileChanged = !activeFile.equals(currentBindsFile);
        if (!activeFileWasModified && !activeFileChanged) {
            return;
        }
        currentBindsFile = activeFile;
        if (fingerprintOf(activeFile).equals(parsedFileFingerprint)) {
            log.debug("Ignoring repeat change event for unchanged file: {}", activeFile.getName());
        } else {
            parseAndUpdateBindings(activeFile);
            log.info("Reloaded bindings from: {}", currentBindsFile.getName());
        }
    }

    /**
     * Works out which binds file to read and reads it - for the first parse at start, {@link #ensureBindingsLoaded()}
     * and {@link #reread()}, which have no file in hand. A file that cannot be worked out is reported as a failed
     * update, as a file that cannot be parsed is.
     */
    private void parseAndUpdateBindings() {
        File toRead;
        try {
            toRead = bindingsLoader.bindsFileToRead();
        } catch (Exception e) {
            // WHY its own sentence: nothing was parsed, so naming a file would point a support bundle at the previous
            // one, which is fine (Alan, 2026-11-11, Storage S13fR D3).
            reportUpdateFailed("Could not work out which binds file to read", e, speechKeyFor(e));
            return;
        }
        parseAndUpdateBindings(toRead);
    }

    /**
     * Reads {@code toRead}, the file already worked out. WHY a file passed in rather than looked up again: after a
     * change, {@link BindsReloadRetry} has just looked it up, and a second lookup could land while the game is
     * rewriting {@code StartPreset.4.start} - failing with no retry, which is what the retry exists to avoid.
     */
    private void parseAndUpdateBindings(File toRead) {
        try {
            currentBindsFile = toRead;
            Map<String, KeyBindingsParser.BindingSlots> slots = parser.parseBindingSlots(currentBindsFile);
            // WHY the scanner's pick: it presses the clean slot of a control whose Primary is in a blocking conflict,
            // and the warnings judge that same chord (BindingConflictScanner.pressedBindings).
            snapshot = new BindingsSnapshot(slots, BindingConflictScanner.pressedBindings(slots));
            parsedFileFingerprint = fingerprintOf(currentBindsFile);
            GameEventBus.publish(
                    new AppLogEvent("SYSTEM: Key bindings updated from file " + currentBindsFile.getAbsolutePath()));
            UiBus.publish(new BindingsUpdatedEvent());
            lastFailureSpoken.set(null);
            log.info("Key bindings updated from: {}", currentBindsFile.getName());
        } catch (Exception e) {
            reportUpdateFailed("Failed to parse key bindings from: " + toRead.getName(), e,
                    Optional.of("speech.warning.bindingsUnreadable"));
        }
    }

    /**
     * What to tell the commander when the file to read could not be worked out - empty when it is not this class's to
     * say. WHY "check the folder" is never said here: by the time the monitor reads, the folder is the one the commander
     * chose, and every cause below needs a fix in the game or in Game Install Locations, not a different folder.
     */
    static Optional<String> speechKeyFor(Exception e) {
        if (!(e instanceof BindsFileNotFoundException notFound)) {
            return Optional.of("speech.warning.bindingsDirectoryInaccessible");
        }
        return switch (notFound.reason()) {
            // WHY silent: a folder with no StartPreset is a folder problem, which SetupCheck and the folder field speak.
            // It is also what a read sees while the game rewrites the file.
            case NO_PRESET_FILE -> Optional.empty();
            case NO_INSTALLATION -> Optional.of("speech.warning.bindingsStockPresetNoInstallation");
            case PRESET_FILE_MISSING -> Optional.of("speech.warning.bindingsPresetFileMissing");
        };
    }

    /**
     * Logs what failed - in {@code what}, worded by the caller so the log says what actually went wrong - and speaks
     * {@code speechKey}, the cause in the commander's words, unless it is the one already spoken since the last read
     * that worked.
     */
    private void reportUpdateFailed(String what, Exception e, Optional<String> speechKey) {
        log.error(what, e);
        speechKey.filter(key -> !key.equals(lastFailureSpoken.getAndSet(key)))
                .ifPresent(key -> GameEventBus.publish(new AiVoxResponseEvent(localizedSpeech(key))));
    }

    /**
     * Last-modified time (to the finest resolution the filesystem reports) plus size - enough to tell
     * two writes apart without reading the file, and cheap enough to run on every change event.
     * An unreadable file yields a value that matches nothing, so the caller parses and reports the
     * real failure rather than silently skipping.
     */
    private String fingerprintOf(File file) {
        try {
            Path path = file.toPath();
            return Files.getLastModifiedTime(path) + ":" + Files.size(path);
        } catch (IOException e) {
            log.debug("Could not fingerprint bindings file {}; treating it as changed", file.getName(), e);
            return "unreadable:" + System.nanoTime();
        }
    }

    public Map<String, KeyBindingsParser.KeyBinding> getBindings() {
        BindingsSnapshot current = snapshot;
        return current == null ? null : current.executable();
    }

    /**
     * Both slots of every keyboard binding, for callers that must see a chord wherever it sits.
     * <p>
     * {@link #getBindings()} keeps only the slot EliteIntel would press, which is right for execution
     * and wrong for every check on the file: a chord in a Secondary slot still fires in game, so it can
     * still collide, still type into a search box, and still open the game menu. The conflict,
     * text-trap and reserved-chord scans all read this.
     */
    public Map<String, KeyBindingsParser.BindingSlots> getBindingSlots() {
        BindingsSnapshot current = snapshot;
        return current == null ? null : current.slots();
    }

    /**
     * Parses the active binds file now if the monitor's own initial parse has not landed yet.
     * <p>
     * {@link #startMonitoring()} does that first parse on the monitor thread, after registering a
     * WatchService, so a caller that runs immediately after service start - {@link KeyBindCheck} -
     * would otherwise read a null map, skip silently, and never tell the commander which bindings
     * are missing. Deliberately unsynchronized: {@code stopMonitoring()} joins the monitor thread
     * while holding the instance lock, so taking that lock on a parse path could deadlock. A rare
     * duplicate parse is harmless - both produce the same map.
     */
    public void ensureBindingsLoaded() {
        if (snapshot == null) {
            log.info("Bindings not parsed yet; parsing on demand before the missing-binding check");
            parseAndUpdateBindings();
        }
    }

    /**
     * Reads the binds file again now, for a change the watch loop cannot see: the user chose which file of a split
     * preset file the assistant reads (Storage S13f), and nothing in the bindings folder changed. Unsynchronized, as
     * {@link #ensureBindingsLoaded()} is, and for the same reason.
     */
    public void reread() {
        parseAndUpdateBindings();
    }

    public File getCurrentBindsFile() {
        return currentBindsFile;
    }

    /**
     * The sections of the game's controls on another preset than the file parsed - see
     * {@link BindingsLoader#sectionsNotIn}. Empty when nothing has been parsed, which
     * {@code SetupCheck} already speaks about.
     */
    public Map<BindingSection, String> sectionsNotRead() {
        File read = currentBindsFile;
        return read == null
                ? Map.of()
                : bindingsLoader.sectionsNotIn(PlayerSession.getInstance().getBindingsDir(), read);
    }

    /**
     * The <b>blocking</b> conflicts on a chord EliteIntel presses for one of {@link #requiredControls()} - the overlaps
     * that stop it driving the game outright (see {@link BindingConflictRules#isBlocking} and
     * {@link BindingConflictScanner#blockingOnPressed}). A blocking clash on a slot it does not press - W on UI_Up
     * while it presses the Up Arrow in the Secondary - is left out: it costs the commander's hand, never the
     * assistant. Returned whole, chord included, because the warning names the keys the commander has to move.
     * <p>
     * A pure read with no persistence diff, deliberately: {@link #checkForConflictsAndPersist()} tells the
     * commander about a conflict exactly once and is then silent forever, which is right for "this control
     * may misbehave" and wrong for "route plotting cannot work". A commander who heard the line once, months
     * ago, keeps a permanently broken setup and no longer has any way to find out - which is how a field
     * report of "route plotting does not work for me" reached us with all four map/UI overlaps sitting in the
     * file and not one word about them in the diagnostics bundle.
     */
    public List<BindingConflictScanner.Conflict> blockingConflicts() {
        Map<String, KeyBindingsParser.BindingSlots> slots = getBindingSlots();
        // WHY only the pressed chords: a blocking clash on a slot EliteIntel does not press - W on UI_Up while it
        // presses the Up Arrow in UI_Up's Secondary - does not stop it plotting a route (Krondor, 2026-12-03).
        // WHY essential: the one set the hold judges. No blocking pair holds a fire trigger today, and the honk refuses
        // any clash on its trigger itself (KeyAccess).
        return slots == null ? List.of()
                : BindingConflictScanner.blockingOnPressed(slots, vegaControls().essential());
    }

    /**
     * Whether VEGA can press {@code control} in the binds file the game uses now - for a feature that works only with an
     * {@linkplain Bindings.GameCommand#isOptional() optional} control, such as the honk. See {@link #keyAccess(Collection)}.
     * May touch the disk - not for the EDT.
     */
    public KeyAccess keyAccess(String control) {
        return keyAccess(List.of(control)).get(control);
    }

    /**
     * Each of {@code controls} as {@link KeyAccess#of} judges it, from one read of the binds file, so a caller asking
     * about several parses it once: this monitor's snapshot while the services run, else the disk. Every one
     * {@link KeyAccess#NO_KEY} when no file can be read. May touch the disk - not for the EDT.
     */
    public Map<String, KeyAccess> keyAccess(Collection<String> controls) {
        return keyAccess(getBindingSlots(), () -> parser.parseBindingSlots(bindingsLoader.bindsFileToRead()), controls);
    }

    /**
     * {@link #keyAccess(Collection)} with its two sources handed in, so a test can pick between them without the
     * services or a binds folder: {@code snapshot} when there is one, else what {@code disk} reads.
     *
     * @param snapshot the slots of the services' read, or null while they are stopped
     * @param disk     reads the binds file the game uses now; called only with no snapshot
     */
    static Map<String, KeyAccess> keyAccess(Map<String, KeyBindingsParser.BindingSlots> snapshot, SlotsReader disk,
                                            Collection<String> controls) {
        Map<String, KeyBindingsParser.BindingSlots> slots = snapshot;
        if (slots == null) {
            try {
                slots = disk.read();
            } catch (Exception e) {
                // WHY broad and no key: the parser throws Exception, and with no file read there is no key to press.
                log.warn("Could not read the binds file to look up {}: {}", controls, e.getMessage());
                return KeyAccess.unreadable(controls);
            }
        }
        return KeyAccess.of(slots, controls);
    }

    /** Reads the slots of a binds file, as {@link KeyBindingsParser#parseBindingSlots} does - which throws Exception. */
    @FunctionalInterface
    interface SlotsReader {
        Map<String, KeyBindingsParser.BindingSlots> read() throws Exception;
    }

    /**
     * Whether VEGA can drive the game with the binds file the game uses now, read from the disk - not this monitor's
     * snapshot, which exists only while the services run. {@link VegaControlsReadiness#UNREADABLE} when no file can be
     * read. Touches the disk - not for the EDT.
     */
    public VegaControlsReadiness readinessOnDisk() {
        try {
            File file = bindingsLoader.bindsFileToRead();
            return VegaControlsReadiness.of(parser.parseBindingSlots(file), vegaControls());
        } catch (Exception e) {
            // WHY broad: the parser throws Exception; whatever stops the read, VEGA has no controls to press. ERROR so
            // the cause reaches the support bundle: it holds every service back (AppController).
            log.error("VEGA's controls could not be read: {}", e.getMessage());
            return VegaControlsReadiness.UNREADABLE;
        }
    }

    /**
     * Controls already bound to a key or chord that must never be assigned - the key the commander has
     * on the game menu, or an OS combination like Alt+F4. See {@link ReservedKeyChords}.
     * <p>
     * A pure read announced on every start, for the same reason as {@link #blockingConflicts()}: it is a
     * permanent property of the file that playing the game does not reveal, and the chord stays reserved
     * for as long as it sits there. EliteIntel refuses to assign one, but Elite's own controls screen
     * does not, so the file has to be read as well.
     */
    public List<ReservedKeyChords.ReservedBinding> reservedChordBindings() {
        return ReservedKeyChords.scan(getBindingSlots());
    }

    /**
     * Detects binding conflicts among GameCommand bindings and persists them.
     * Returns the newly detected conflicts only - empty list means nothing changed. Whole conflicts
     * rather than their descriptions, so the caller can name the two actions itself and report a run of
     * them compactly. Blocking conflicts are excluded from both the persisted set and the returned list:
     * {@link #blockingConflicts()} owns announcing those, on every start rather than once, so an
     * "already told you" row for one would only ever silence it.
     */
    public List<BindingConflictScanner.Conflict> checkForConflictsAndPersist() {
        List<BindingConflictScanner.Conflict> newConflicts = new ArrayList<>();

        Set<String> currentConflictKeys = new HashSet<>();
        Map<String, BindingConflictScanner.Conflict> currentConflictDescriptions = new LinkedHashMap<>();
        Set<String> required = requiredControls();
        for (BindingConflictScanner.Conflict c : detectConflicts(required)) {
            // Announce only conflicts that touch a control EliteIntel presses, so voice alerts stay
            // meaningful and do not flood on unrelated vanilla-vs-vanilla overlaps. The UI surfaces
            // the full set live. Rows persisted for pairs that no longer pass this filter are swept
            // out by the stale-row pass below, so the store follows the scope on its own.
            if (!required.contains(c.actionA()) && !required.contains(c.actionB()))
                continue;
            String conflictKey = BindingConflictRules.makeKey(c.actionA(), c.actionB());
            if (currentConflictKeys.add(conflictKey) && !c.blocking()) {
                // Still tracked in currentConflictKeys above so the stale-row sweep below stays correct;
                // only kept out of the announce-once list.
                currentConflictDescriptions.put(conflictKey, c);
            }
        }

        // Diff against persisted state
        Set<String> persistedKeys = new HashSet<>(
                conflictManager.getConflicts().stream()
                        .map(BindingConflictDao.ConflictRecord::getConflictKey)
                        .toList());

        for (Map.Entry<String, BindingConflictScanner.Conflict> entry : currentConflictDescriptions.entrySet()) {
            if (!persistedKeys.contains(entry.getKey())) {
                conflictManager.save(entry.getKey(), entry.getValue().description());
                newConflicts.add(entry.getValue());
            }
        }

        for (String persisted : persistedKeys) {
            if (!currentConflictKeys.contains(persisted)) {
                conflictManager.remove(persisted);
            }
        }

        return newConflicts;
    }

    /**
     * Detects the keyboard binding conflicts in the current file using ED's exact-chord model
     * (see {@link BindingConflictScanner}): two bindings conflict only when they share an
     * identical chord within the same context.
     * <p>
     * WHY without the blocking ones VEGA steps around ({@link BindingConflictScanner#withoutAvoidedBlocking}): the Bind
     * Editor does not draw them red and the startup check does not hold for them, so they are not announced either.
     *
     * @param required the controls VEGA presses
     */
    private List<BindingConflictScanner.Conflict> detectConflicts(Set<String> required) {
        Map<String, KeyBindingsParser.BindingSlots> slots = getBindingSlots();
        if (slots == null) {
            // WHY: nothing has parsed yet - no binds file, or the parse threw and left the snapshot
            // unset. That is a real state, not an impossible argument, and parseAndUpdateBindings has
            // already spoken the failure to the commander. Reporting no conflicts beats an NPE that
            // would end the rest of the startup check. Logged at debug because the condition is
            // reported above.
            log.debug("Bindings not yet loaded, skipping conflict detection");
            return List.of();
        }
        return BindingConflictScanner.withoutAvoidedBlocking(BindingConflictScanner.scanSlots(slots), slots, required);
    }

    /**
     * Computes the humanized names of the controls EliteIntel presses that are currently
     * missing from the active binds file - see {@link #requiredGameBindings()} for what counts.
     * Pure read over the freshly parsed bindings - no persistence (the legacy DB-backed
     * missing-binding store was removed; the binds editor UI and startup notification both
     * work off the live parse).
     *
     * @return a list of humanized names of the app-driven key bindings that are missing.
     */
    public List<String> checkForMissingBindings() {
        Map<String, KeyBindingsParser.KeyBinding> currentBindings = getBindings();
        if (currentBindings == null) {
            log.warn("Bindings not yet loaded, skipping missing binding check");
            return List.of();
        }

        List<String> result = new ArrayList<>();
        for (String gameBinding : findMissingGameBindings(currentBindings)) {
            result.add(humanizeBindingName(gameBinding));
        }
        return result;
    }

    public List<String> findMissingGameBindings(Map<String, KeyBindingsParser.KeyBinding> currentBindings) {
        if (currentBindings == null)
            return List.of();
        return requiredGameBindings().stream()
                .filter(gameBinding -> currentBindings.get(gameBinding) == null)
                .toList();
    }

    public List<String> findFoundGameBindings(Map<String, KeyBindingsParser.KeyBinding> currentBindings) {
        if (currentBindings == null)
            return List.of();
        return requiredGameBindings().stream()
                .filter(gameBinding -> currentBindings.get(gameBinding) != null)
                .toList();
    }

    /**
     * Which of {@code controls} have no binding EliteIntel can press in the active binds file, in the order
     * given. Empty when the file has not been parsed - nothing can be judged then.
     */
    public List<String> unboundAmong(Collection<String> controls) {
        Map<String, KeyBindingsParser.KeyBinding> currentBindings = getBindings();
        if (currentBindings == null || controls == null) {
            return List.of();
        }
        return controls.stream().distinct().filter(control -> currentBindings.get(control) == null).toList();
    }

    /**
     * The controls the startup missing-binding check measures the binds file against - {@link #requiredControls()}
     * without the optional ones ({@link VegaControls#essential()}), which the feature using them reports itself.
     */
    private List<String> requiredGameBindings() {
        return new ArrayList<>(vegaControls().essential());
    }
}
