package elite.intel.ui.support;

import elite.intel.ai.brain.inference.lmstudio.install.LmStudioSupport;
import elite.intel.ai.brain.vega.diag.VegaMemoryDump;
import elite.intel.bindforge.io.BindingsLoader;
import elite.intel.bindforge.storage.Backup;
import elite.intel.bindforge.storage.BackupContents;
import elite.intel.bindforge.storage.Backups;
import elite.intel.bindforge.storage.BindForgeSupport;
import elite.intel.gameapi.GameClock;
import elite.intel.gameapi.JournalFiles;
import elite.intel.mobilehud.MobileHudReport;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javax.annotation.Nullable;
import java.awt.*;
import java.awt.geom.AffineTransform;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.ByteBuffer;
import java.nio.channels.SeekableByteChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.TreeMap;
import java.util.function.Supplier;
import java.util.regex.Pattern;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/**
 * Collects everything needed to debug a commander's problem into one zip.
 * <p>
 * There is no telemetry and no server behind this app, so a bug report is
 * whatever the commander can be talked through attaching. Asking for five files
 * from three different directories - two of which the app chose for them and
 * they have no reason to know - loses most of the detail before it is ever
 * sent. One button that produces one file is the difference between a report
 * that can be diagnosed and one that cannot.
 * <p>
 * Every source is optional at collection time. A commander who never started
 * the game has no journal; one who has never opened the Controls screen has no
 * {@code .binds}; and the failure being reported may itself be the reason a
 * directory is unreadable. So a missing source is recorded and the bundle is
 * still written - a zip with three of four files diagnoses far more than an
 * abort with none. What was left out and why is written into the bundle itself
 * ({@link #INFO_ENTRY}), because the person opening the zip is not the person
 * who saw the message on screen, and "no journal in it" and "no journal at all"
 * are very different bug reports.
 */
public final class SupportBundle {

    private static final Logger log = LogManager.getLogger(SupportBundle.class);

    /**
     * Manifest naming the app version, the collection time, the machine (see {@link HardwareReport}) and
     * anything that could not be collected.
     */
    public static final String INFO_ENTRY = "bundle-info.txt";

    /**
     * The in-app SYSTEM LOG transcript, which exists only in memory until now.
     */
    public static final String SESSION_LOG_ENTRY = "session.log";

    /**
     * What the microphone is doing: the device and format the capture negotiated, and a summary of the levels
     * it has heard. Levels only, never audio - see {@code MicLevelRecorder} for why.
     * <p>
     * WHY it is in here: "the app does not hear me" is the one report the logs cannot answer. Nothing about
     * it reaches the application log, and every cause looks identical from the commander's chair, so without
     * this the whole diagnosis was a chain of questions they had no way to answer.
     */
    public static final String MIC_DIAGNOSTICS_ENTRY = "mic-diagnostics.txt";

    /**
     * The game's own live state files, which it keeps beside the journal and rewrites in place.
     * <p>
     * WHY they belong in a bundle: the journal is a record of what HAPPENED, and these are the only
     * statement of what IS - what is in the hold right now, what the market on the pad is selling, where the
     * plotted route goes. Half the questions a report raises are answered by comparing the two, and until
     * now every one of those had to be asked in a follow-up.
     * <p>
     * Absent files are ordinary rather than suspicious: {@code Backpack.json} and {@code ShipLocker.json}
     * belong to Odyssey, and the game writes {@code Market.json}, {@code Outfitting.json} and
     * {@code Shipyard.json} only once the commander has opened those screens.
     */
    static final List<String> GAME_STATE_FILES = List.of(
            "Backpack.json", "Cargo.json", "Market.json", "ModulesInfo.json", "NavRoute.json",
            "Outfitting.json", "ShipLocker.json", "Shipyard.json", "Status.json");

    /**
     * How much of any one file the bundle will carry, and so how much it will hold in memory at once.
     * <p>
     * 32 MB is well above a normal journal or a rolled 1 MB log, and well below the size at which reading one
     * whole would be felt on the heap. See {@link #readTail} for what happens to a file above it.
     */
    static final long MAX_SOURCE_BYTES = 32L * 1024 * 1024;

    private static final String BINDFORGE_LOG = "bindforge.log";
    private static final String LM_STUDIO_LOG = "lm-studio.log";

    private SupportBundle() {
    }

    /**
     * Where each part of the bundle comes from. Directories rather than files for the game's own data: which
     * journal and which {@code .binds} the app is actually reading is a question the commander cannot answer,
     * and getting it wrong is a large share of why reports are unusable.
     *
     * @param appVersion  reported in the manifest so a report names the build it came from
     * @param sessionLog  SYSTEM LOG transcript; blank when the commander cleared the panel
     * @param appLog      {@code logs/elite-intel.log}, resolved against the working directory; its newest
     *                    rolled sibling is taken as well, since the appender rolls on startup
     * @param journalDir  the configured journal directory; the newest {@code .log} in it is taken
     * @param bindingsDir the configured bindings directory; the active preset's file is taken
     * @param micDiagnostics rendered on demand rather than passed as text, because it enumerates the system's
     *                       audio devices and compares them against the saved one - work that blocks, and that
     *                       must not run on the EDT where the caller assembles the rest of this. Null when the
     *                       caller has no audio pipeline.
     * @param customCommands the commands file an older version kept: {@code custom-commands/custom_commands.json}
     *                       while it has not been moved into the database, {@code custom_commands.v1.json} once it
     *                       has. What a case about the move needs. Null when the caller cannot resolve the app data
     *                       directory.
     * @param aiSetup        the language model and voice engine in use (see {@link AiSetupReport}), written into
     *                       the manifest. Deferred for the same reason as {@code micDiagnostics}: it reads the
     *                       database. Null when the caller has no settings to report.
     * @param bindingsBackupDir BindForge's backup folder, whose before-changes backups hold the game's {@code .binds}
     *                          as it was before every write (see {@link #previousBindings}). Null when the caller
     *                          cannot resolve it.
     * @param bindForge         BindForge's report and raw files (see {@link BindForgeSupport}). Deferred for the same
     *                          reason as {@code micDiagnostics}: it reads the game's folders and the database. Null
     *                          when the caller has no BindForge to report.
     * @param lmStudio          how LM Studio install assistance stands on this PC (see
     *                          {@code LmStudioSupport}). Deferred for the same reason as {@code micDiagnostics}: it
     *                          runs {@code nvidia-smi} and asks LM Studio for its models. Null when the caller has
     *                          none to report.
     * @param vegaMemory        VEGA's conversation memory as JSON (see {@code VegaMemoryDump}): what VEGA thought
     *                          was said, which is often the answer to "why did it do that". Deferred so it is taken
     *                          when the bundle is written, not when the dialog opened. Null when the caller has no
     *                          VEGA to ask.
     * @param pronunciation     the commander's pronunciation list and what it changed (see
     *                          {@link PronunciationReport}). Deferred for the same reason as {@code micDiagnostics}: it
     *                          reads the database. Null when the caller has no list to report.
     * @param mobileHud         the phone HUD's server and paired phones (see {@link MobileHudReport}). Deferred for the
     *                          same reason as {@code micDiagnostics}: it reads the database. Null when the caller has
     *                          no phone HUD to report.
     * @param customCommandList the commander's custom commands as the database holds them (see
     *                          {@link CustomCommandsReport}). Deferred for the same reason as {@code micDiagnostics}:
     *                          it reads the database. Null when the caller has no commands to report.
     */
    public record Sources(String appVersion, String sessionLog,
                          @Nullable Path appLog, @Nullable Path journalDir, @Nullable Path bindingsDir,
                          @Nullable Supplier<String> micDiagnostics, @Nullable Path customCommands,
                          @Nullable Supplier<String> aiSetup, @Nullable Path bindingsBackupDir,
                          @Nullable Supplier<BindForgeSupport.Contents> bindForge,
                          @Nullable Supplier<String> lmStudio, @Nullable Supplier<String> vegaMemory,
                          @Nullable Supplier<String> pronunciation, @Nullable Supplier<String> mobileHud,
                          @Nullable Supplier<String> customCommandList) {

        /**
         * Sources with no custom command list to report.
         */
        public Sources(String appVersion, String sessionLog,
                       @Nullable Path appLog, @Nullable Path journalDir, @Nullable Path bindingsDir,
                       @Nullable Supplier<String> micDiagnostics, @Nullable Path customCommands,
                       @Nullable Supplier<String> aiSetup, @Nullable Path bindingsBackupDir,
                       @Nullable Supplier<BindForgeSupport.Contents> bindForge,
                       @Nullable Supplier<String> lmStudio, @Nullable Supplier<String> vegaMemory,
                       @Nullable Supplier<String> pronunciation, @Nullable Supplier<String> mobileHud) {
            this(appVersion, sessionLog, appLog, journalDir, bindingsDir, micDiagnostics, customCommands, aiSetup,
                    bindingsBackupDir, bindForge, lmStudio, vegaMemory, pronunciation, mobileHud, null);
        }

        /**
         * Sources with no phone HUD to report.
         */
        public Sources(String appVersion, String sessionLog,
                       @Nullable Path appLog, @Nullable Path journalDir, @Nullable Path bindingsDir,
                       @Nullable Supplier<String> micDiagnostics, @Nullable Path customCommands,
                       @Nullable Supplier<String> aiSetup, @Nullable Path bindingsBackupDir,
                       @Nullable Supplier<BindForgeSupport.Contents> bindForge,
                       @Nullable Supplier<String> lmStudio, @Nullable Supplier<String> vegaMemory,
                       @Nullable Supplier<String> pronunciation) {
            this(appVersion, sessionLog, appLog, journalDir, bindingsDir, micDiagnostics, customCommands, aiSetup,
                    bindingsBackupDir, bindForge, lmStudio, vegaMemory, pronunciation, null, null);
        }

        /**
         * Sources with no pronunciation list to carry.
         */
        public Sources(String appVersion, String sessionLog,
                       @Nullable Path appLog, @Nullable Path journalDir, @Nullable Path bindingsDir,
                       @Nullable Supplier<String> micDiagnostics, @Nullable Path customCommands,
                       @Nullable Supplier<String> aiSetup, @Nullable Path bindingsBackupDir,
                       @Nullable Supplier<BindForgeSupport.Contents> bindForge,
                       @Nullable Supplier<String> lmStudio, @Nullable Supplier<String> vegaMemory) {
            this(appVersion, sessionLog, appLog, journalDir, bindingsDir, micDiagnostics, customCommands, aiSetup,
                    bindingsBackupDir, bindForge, lmStudio, vegaMemory, null);
        }

        /**
         * Sources with no VEGA memory to carry.
         */
        public Sources(String appVersion, String sessionLog,
                       @Nullable Path appLog, @Nullable Path journalDir, @Nullable Path bindingsDir,
                       @Nullable Supplier<String> micDiagnostics, @Nullable Path customCommands,
                       @Nullable Supplier<String> aiSetup, @Nullable Path bindingsBackupDir,
                       @Nullable Supplier<BindForgeSupport.Contents> bindForge,
                       @Nullable Supplier<String> lmStudio) {
            this(appVersion, sessionLog, appLog, journalDir, bindingsDir, micDiagnostics, customCommands, aiSetup,
                    bindingsBackupDir, bindForge, lmStudio, null);
        }

        /**
         * Sources with no LM Studio report to carry.
         */
        public Sources(String appVersion, String sessionLog,
                       @Nullable Path appLog, @Nullable Path journalDir, @Nullable Path bindingsDir,
                       @Nullable Supplier<String> micDiagnostics, @Nullable Path customCommands,
                       @Nullable Supplier<String> aiSetup, @Nullable Path bindingsBackupDir,
                       @Nullable Supplier<BindForgeSupport.Contents> bindForge) {
            this(appVersion, sessionLog, appLog, journalDir, bindingsDir, micDiagnostics, customCommands, aiSetup,
                    bindingsBackupDir, bindForge, null);
        }

        /**
         * Sources with no BindForge report to carry.
         */
        public Sources(String appVersion, String sessionLog,
                       @Nullable Path appLog, @Nullable Path journalDir, @Nullable Path bindingsDir,
                       @Nullable Supplier<String> micDiagnostics, @Nullable Path customCommands,
                       @Nullable Supplier<String> aiSetup, @Nullable Path bindingsBackupDir) {
            this(appVersion, sessionLog, appLog, journalDir, bindingsDir, micDiagnostics, customCommands, aiSetup,
                    bindingsBackupDir, null);
        }

        /**
         * Sources with no bindings backups to report.
         */
        public Sources(String appVersion, String sessionLog,
                       @Nullable Path appLog, @Nullable Path journalDir, @Nullable Path bindingsDir,
                       @Nullable Supplier<String> micDiagnostics, @Nullable Path customCommands,
                       @Nullable Supplier<String> aiSetup) {
            this(appVersion, sessionLog, appLog, journalDir, bindingsDir, micDiagnostics, customCommands, aiSetup,
                    null);
        }

        /**
         * Sources with no AI setup to report.
         */
        public Sources(String appVersion, String sessionLog,
                       @Nullable Path appLog, @Nullable Path journalDir, @Nullable Path bindingsDir,
                       @Nullable Supplier<String> micDiagnostics, @Nullable Path customCommands) {
            this(appVersion, sessionLog, appLog, journalDir, bindingsDir, micDiagnostics, customCommands, null);
        }

        /**
         * Sources with no microphone diagnostics, for a caller that has no audio pipeline to ask.
         */
        public Sources(String appVersion, String sessionLog,
                       @Nullable Path appLog, @Nullable Path journalDir, @Nullable Path bindingsDir) {
            this(appVersion, sessionLog, appLog, journalDir, bindingsDir, null, null);
        }

        /**
         * Sources with microphone diagnostics but no custom commands file.
         */
        public Sources(String appVersion, String sessionLog,
                       @Nullable Path appLog, @Nullable Path journalDir, @Nullable Path bindingsDir,
                       @Nullable Supplier<String> micDiagnostics) {
            this(appVersion, sessionLog, appLog, journalDir, bindingsDir, micDiagnostics, null);
        }
    }

    /**
     * What the written bundle turned out to hold.
     * <p>
     * There is no "nothing was collected" case to report separately: the zip is created before any source is
     * read, so it always exists, and a bundle carrying only its manifest still tells whoever opens it which
     * paths this commander's app was looking at and why each one failed. That is a thin bug report rather
     * than no bug report, and calling it "not saved" would contradict the file on disk.
     *
     * @param included zip entry names actually written, never including the manifest
     * @param omitted  one human-readable line per source left out, with the reason
     */
    public record Result(List<String> included, List<String> omitted) {

        public Result {
            included = List.copyOf(included);
            omitted = List.copyOf(omitted);
        }
    }

    /**
     * Writes the bundle, collecting what it can.
     *
     * @throws IOException only if the zip itself cannot be written - a source that cannot be read is reported
     *                     in the {@link Result}, not thrown, since that is the case the bundle exists to capture
     */
    public static Result writeTo(Path zipFile, Sources sources) throws IOException {
        List<String> included = new ArrayList<>();
        List<String> omitted = new ArrayList<>();

        try (OutputStream out = Files.newOutputStream(zipFile);
             ZipOutputStream zip = new ZipOutputStream(out, StandardCharsets.UTF_8)) {

            if (sources.sessionLog() == null || sources.sessionLog().isBlank()) {
                omitted.add(SESSION_LOG_ENTRY + " - the in-app system log was empty");
            } else {
                writeEntry(zip, SESSION_LOG_ENTRY, sources.sessionLog().getBytes(StandardCharsets.UTF_8));
                included.add(SESSION_LOG_ENTRY);
            }

            copy(zip, "application log", appLog(sources.appLog()), included, omitted);
            copy(zip, "previous application log", previousLog(sources.appLog()), included, omitted);
            copy(zip, "BindForge log", siblingLog(sources.appLog(), BINDFORGE_LOG), included, omitted);
            copy(zip, "previous BindForge log", previousLog(siblingLogPath(sources.appLog(), BINDFORGE_LOG)),
                    included, omitted);
            copy(zip, "LM Studio log", siblingLog(sources.appLog(), LM_STUDIO_LOG), included, omitted);
            copy(zip, "previous LM Studio log", previousLog(siblingLogPath(sources.appLog(), LM_STUDIO_LOG)),
                    included, omitted);
            copy(zip, "journal", newestJournal(sources.journalDir()), included, omitted);
            copyGameState(zip, sources.journalDir(), included, omitted);
            Collected activeBindings = activeBindings(sources.bindingsDir());
            copy(zip, "bindings", activeBindings, included, omitted);
            copy(zip, "bindings backup", previousBindings(sources.bindingsBackupDir(), activeBindings),
                    included, omitted);
            copy(zip, "old custom commands file", customCommands(sources.customCommands()), included, omitted);
            writeReport(zip, MIC_DIAGNOSTICS_ENTRY, "microphone diagnostics", sources.micDiagnostics(),
                    included, omitted);
            writeBindForge(zip, sources.bindForge(), included, omitted);
            writeReport(zip, LmStudioSupport.REPORT_ENTRY, "LM Studio report", sources.lmStudio(), included, omitted);
            writeReport(zip, VegaMemoryDump.REPORT_ENTRY, "VEGA memory", sources.vegaMemory(), included, omitted);
            writeReport(zip, PronunciationReport.REPORT_ENTRY, "pronunciation list", sources.pronunciation(),
                    included, omitted);
            writeReport(zip, MobileHudReport.REPORT_ENTRY, "phone HUD report", sources.mobileHud(), included, omitted);
            writeReport(zip, CustomCommandsReport.REPORT_ENTRY, "custom command list", sources.customCommandList(),
                    included, omitted);

            writeEntry(zip, INFO_ENTRY, manifest(sources, included, omitted).getBytes(StandardCharsets.UTF_8));
        }
        return new Result(included, omitted);
    }

    /**
     * Adds one file, or records why it is absent. A source is a {@link Collected} rather than a {@code Path} so
     * that "there is no journal directory configured" and "the journal directory holds no files" stay distinct
     * in the report instead of collapsing into one null - and so that a source which is legitimately absent
     * ({@link Collected#absent()}) can stay silent rather than making a healthy bundle report as incomplete.
     */
    private static void copy(ZipOutputStream zip, String label, Collected source,
                             List<String> included, List<String> omitted) {
        if (source.content() != null) {
            try {
                writeEntry(zip, source.entryName(), source.content());
                included.add(source.entryName());
            } catch (IOException e) {
                log.warn("Diagnostics bundle: could not write {} ({}): {}", label, source.entryName(), e.toString());
                omitted.add(label + " - could not write " + source.entryName() + ": " + e);
            }
            return;
        }
        if (source.path() == null) {
            if (!source.reason().isBlank()) omitted.add(label + " - " + source.reason());
            return;
        }
        String entryName = source.path().getFileName().toString();
        try {
            // Read fully before opening the entry: the app log is held open by log4j and the journal by the
            // game, so a read that fails must not leave a half-written entry behind in the zip.
            byte[] content = readTail(source.path(), MAX_SOURCE_BYTES);
            writeEntry(zip, entryName, content);
            included.add(entryName);
        } catch (IOException e) {
            log.warn("Diagnostics bundle: could not read {} ({}): {}", label, source.path(), e.toString());
            omitted.add(label + " - could not read " + source.path() + ": " + e);
        }
    }

    /**
     * Adds a computed text report - the microphone's, LM Studio's, VEGA's memory, the pronunciation list - or records
     * why there is none.
     * <p>
     * The supplier is called inside the try because these sources are computed rather than read: the microphone's
     * probes the machine's audio devices, and a machine whose audio subsystem is broken enough to swallow the
     * commander's voice is exactly the machine most likely to throw here. Letting that escape would cost the
     * whole bundle - including the journal and the logs - to save one section of it.
     */
    private static void writeReport(ZipOutputStream zip, String entryName, String label,
                                    @Nullable Supplier<String> render,
                                    List<String> included, List<String> omitted) throws IOException {
        // Silent rather than reported, on the same rule as an absent Collected: a caller with nothing to ask
        // is not an incomplete bundle, and saying so would make every healthy one read as one.
        if (render == null) {
            return;
        }
        String report;
        try {
            report = render.get();
        } catch (RuntimeException | LinkageError e) {
            log.warn("Diagnostics bundle: could not collect the {}", label, e);
            omitted.add(label + " - could not be collected: " + e);
            return;
        }
        // A supplier that ran and produced nothing IS worth reporting, unlike an absent one: the renderer
        // always has something to say, so an empty answer means it failed to say it.
        if (report == null || report.isBlank()) {
            omitted.add(label + " - the report came back empty");
            return;
        }
        writeEntry(zip, entryName, report.getBytes(StandardCharsets.UTF_8));
        included.add(entryName);
    }

    /**
     * Adds BindForge's report and raw files, or records why there are none. The supplier is called inside the try for
     * the reason {@link #writeReport} gives: this source is computed, and the fault being reported may be what
     * breaks it.
     */
    private static void writeBindForge(ZipOutputStream zip, @Nullable Supplier<BindForgeSupport.Contents> bindForge,
                                       List<String> included, List<String> omitted) throws IOException {
        if (bindForge == null) return;
        BindForgeSupport.Contents contents;
        try {
            contents = bindForge.get();
        } catch (RuntimeException | LinkageError e) {
            log.warn("Diagnostics bundle: could not collect the BindForge report", e);
            omitted.add("BindForge report - could not be collected: " + e);
            return;
        }
        writeEntry(zip, BindForgeSupport.REPORT_ENTRY, contents.report().getBytes(StandardCharsets.UTF_8));
        included.add(BindForgeSupport.REPORT_ENTRY);
        // WHY: sorted so that two bundles of one state list their entries alike, and can be compared by eye.
        for (var file : new TreeMap<>(contents.files()).entrySet()) {
            writeEntry(zip, file.getKey(), file.getValue());
            included.add(file.getKey());
        }
    }

    /**
     * Adds the game's live state files, and says in one line which of them the game had not written.
     * <p>
     * One line rather than nine: a Horizons commander who has never opened a shipyard is missing four of
     * these perfectly normally, and listing each would make a healthy bundle read as a broken one. Which
     * ones DID arrive is already answered by the manifest's included list.
     * <p>
     * Nothing is reported when there is no journal directory at all - the journal entry has already said so,
     * and saying it twice tells no one anything.
     * <p>
     * These are read exactly as they are found. The game rewrites {@code Status.json} several times a
     * second, so a bundle saved at the wrong instant can catch a half-written file; there is no lock to take
     * and a truncated snapshot still says more than no snapshot.
     */
    private static void copyGameState(ZipOutputStream zip, @Nullable Path journalDir,
                                      List<String> included, List<String> omitted) {
        if (journalDir == null || !Files.isDirectory(journalDir)) return;

        List<String> neverWritten = new ArrayList<>();
        for (String name : GAME_STATE_FILES) {
            Path file = journalDir.resolve(name);
            if (Files.isRegularFile(file)) {
                copy(zip, name, Collected.of(file), included, omitted);
            } else {
                neverWritten.add(name);
            }
        }
        if (!neverWritten.isEmpty()) {
            omitted.add("game state - not written by the game in " + journalDir + ": "
                    + String.join(", ", neverWritten));
        }
    }

    /**
     * The whole file, or its last {@code limit} bytes when it is larger than that.
     * <p>
     * A bound is needed because the bundle is collected at the worst possible moment - the commander is
     * already reporting a problem - and a session long enough to be worth reporting is exactly the one whose
     * journal has grown. Reading it whole is what keeps a failed read from leaving a half-written entry in
     * the zip, so the fix is to bound the read rather than to stream it.
     * <p>
     * The tail rather than the head, because every one of these files is append-only and the end is where
     * the failure is. The truncation is announced in the first line of the entry rather than in the manifest:
     * whoever opens the file needs to know they are looking at a fragment, and that is where they are
     * looking. The partial first line left by cutting mid-record is dropped with it.
     */
    static byte[] readTail(Path path, long limit) throws IOException {
        long size = Files.size(path);
        if (size <= limit) return Files.readAllBytes(path);

        byte[] buffer = new byte[(int) limit];
        try (SeekableByteChannel channel = Files.newByteChannel(path, StandardOpenOption.READ)) {
            channel.position(size - limit);
            ByteBuffer target = ByteBuffer.wrap(buffer);
            while (target.hasRemaining() && channel.read(target) > 0) {
                // read until the buffer is full or the file ends under us
            }
        }
        int start = 0;
        while (start < buffer.length && buffer[start] != '\n') start++;   // drop the partial first record
        if (start < buffer.length) start++;

        String notice = String.format(
                "### Elite Intel: %s is %d MB; only its last %d MB are in this bundle ###%n",
                path.getFileName(), size / 1048576, limit / 1048576);
        byte[] head = notice.getBytes(StandardCharsets.UTF_8);
        byte[] content = new byte[head.length + buffer.length - start];
        System.arraycopy(head, 0, content, 0, head.length);
        System.arraycopy(buffer, start, content, head.length, buffer.length - start);
        return content;
    }

    private static void writeEntry(ZipOutputStream zip, String name, byte[] content) throws IOException {
        zip.putNextEntry(new ZipEntry(name));
        zip.write(content);
        zip.closeEntry();
    }

    /**
     * One source: a file to copy, bytes already read from somewhere that is not a file of its own (a file inside a
     * backup zip), or the reason there is neither.
     */
    private record Collected(@Nullable Path path, String reason, @Nullable String entryName,
                             @Nullable byte[] content) {
        static Collected of(Path path) {
            return new Collected(path, "", null, null);
        }

        /**
         * Already read, written into the bundle under {@code entryName}.
         */
        static Collected read(String entryName, byte[] content) {
            return new Collected(null, "", entryName, content);
        }

        /**
         * Not collected, and worth reporting: something the bundle wanted and could not get.
         */
        static Collected missing(String reason) {
            return new Collected(null, reason, null, null);
        }

        /**
         * Not collected, and that is normal - reported nowhere, so it cannot make a good bundle look broken.
         */
        static Collected absent() {
            return new Collected(null, "", null, null);
        }
    }

    private static Collected appLog(@Nullable Path appLog) {
        if (appLog == null) return Collected.missing("no application log path");
        if (!Files.isRegularFile(appLog)) return Collected.missing("not found at " + appLog.toAbsolutePath());
        return Collected.of(appLog);
    }

    /**
     * A feature's own log, written beside the application log (see {@code log4j2.xml}): BindForge's, LM Studio
     * install assistance's.
     * <p>
     * WHY a second log rather than the lines already in the first: the application log rolls at every start and shares
     * its megabyte with the keystroke trail, so an APPLY from a few sessions ago - or an install that failed before
     * the commander restarted - has gone from it by the time anyone reports it. These hold one feature's lines alone
     * and roll only on size.
     * <p>
     * Absent is silent, like the rolled log: a commander who never used the feature has no such file.
     */
    private static Collected siblingLog(@Nullable Path appLog, String name) {
        Path log = siblingLogPath(appLog, name);
        return log != null && Files.isRegularFile(log) ? Collected.of(log) : Collected.absent();
    }

    @Nullable
    private static Path siblingLogPath(@Nullable Path appLog, String name) {
        return appLog == null ? null : appLog.resolveSibling(name);
    }

    /**
     * The newest rolled sibling of a log, e.g. {@code elite-intel_2026-08-04_1.log}.
     * <p>
     * WHY this is worth a second file: the appender rolls on startup, so {@code elite-intel.log} only ever
     * holds the current session. A commander who hits a problem, restarts the app and then saves a bundle -
     * which is the ordinary sequence, since restarting is the first thing anyone tries - would otherwise send
     * a log that begins after the failure. The previous file is where the failure actually is.
     * <p>
     * Absent is not a failure here: on a first-ever run nothing has rolled yet, and a bundle carrying only
     * the current log is complete. Only an unreadable directory is reported.
     */
    private static Collected previousLog(@Nullable Path currentLog) {
        if (currentLog == null) return Collected.absent();
        Path dir = currentLog.toAbsolutePath().getParent();
        if (dir == null || !Files.isDirectory(dir)) return Collected.absent();
        String stem = rolledPrefix(currentLog);
        try (var files = Files.list(dir)) {
            return files
                    .filter(p -> {
                        String name = p.getFileName().toString();
                        return name.startsWith(stem) && name.endsWith(".log");
                    })
                    .max(Comparator.comparingLong(p -> p.toFile().lastModified()))
                    .map(Collected::of)
                    .orElseGet(Collected::absent);
        } catch (IOException e) {
            return Collected.missing("could not list " + dir + ": " + e);
        }
    }

    /**
     * {@code elite-intel.log} -> {@code elite-intel_}, the prefix log4j2's {@code filePattern} gives rolled files.
     */
    private static String rolledPrefix(Path appLog) {
        String name = appLog.getFileName().toString();
        int dot = name.lastIndexOf('.');
        return (dot < 0 ? name : name.substring(0, dot)) + "_";
    }

    /**
     * The newest {@code .log} in the journal directory - the same choice {@code JournalParser} makes, so the
     * bundle carries the file the app was actually reading rather than one the commander picked by hand.
     */
    private static Collected newestJournal(@Nullable Path journalDir) {
        if (journalDir == null) return Collected.missing("no journal directory configured");
        if (!Files.isDirectory(journalDir)) return Collected.missing("not a directory: " + journalDir);
        try {
            return JournalFiles.newest(journalDir).map(Collected::of)
                    .orElseGet(() -> Collected.missing("no journal files in " + journalDir));
        } catch (IOException e) {
            return Collected.missing("could not list " + journalDir + ": " + e);
        }
    }

    /**
     * Delegates to {@link BindingsLoader} so the bundle carries the preset the app resolved, not a guess.
     */
    private static Collected activeBindings(@Nullable Path bindingsDir) {
        if (bindingsDir == null) return Collected.missing("no bindings directory configured");
        if (!Files.isDirectory(bindingsDir)) return Collected.missing("not a directory: " + bindingsDir);
        try {
            return Collected.of(new BindingsLoader().bindsFileToRead(bindingsDir).toPath());
        } catch (IOException e) {
            return Collected.missing("could not resolve the active preset in " + bindingsDir + ": " + e);
        }
    }

    /**
     * The newest copy of the active preset's {@code .binds} that Elite Intel took before it last wrote that file:
     * the copy in the newest before-changes backup that holds it (BindForge's backups, {@link Backups}), carried as
     * {@code <preset>.before-changes-<backup stamp>}. A backup that cannot be read is skipped for the one before it.
     * Read out of the zip rather than from a loose copy since {@code TimestampedBackups} went (Alan, 2026-10-31).
     * <p>
     * WHY: "the app changed my gamepad binds" is a report the current file alone cannot answer, because it shows
     * the result and not what it replaced. A bundle of 2026-10-27 turned on exactly that question, and the
     * answer sat in this backup on the commander's disk, in a folder they had no reason to know about. Diffed
     * against the active file, it shows every change since that backup: the last apply's, and anything the game
     * changed since.
     * <p>
     * No backup holding it is worth a line of its own: no APPLY or RESTORE has written this preset, or it was made
     * after the last one, which answers the report by itself. Nothing is said when the active preset is unknown,
     * since the bindings entry has already said why, or when the caller has no backup folder to point at.
     */
    private static Collected previousBindings(@Nullable Path backupDir, Collected activeBindings) {
        if (backupDir == null || activeBindings.path() == null) return Collected.absent();
        String presetFile = activeBindings.path().getFileName().toString();
        List<Backup> backups;
        try {
            backups = Backups.list(backupDir);
        } catch (IOException e) {
            return Collected.missing("could not list " + backupDir + ": " + e);
        }
        for (Backup backup : backups) {
            if (backup.kind() != Backups.Kind.BEFORE_CHANGES) continue;
            try {
                byte[] copy = BackupContents.read(backup.zip()).bindings().get(presetFile);
                if (copy != null) return Collected.read(presetFile + ".before-changes-" + stemOf(backup.zip()), copy);
            } catch (IOException e) {
                log.warn("Diagnostics bundle: skipped the backup {}: {}", backup.zip(), e.toString());
            }
        }
        return Collected.missing("none - no before-changes backup holds " + presetFile);
    }

    private static String stemOf(Path zip) {
        String name = zip.getFileName().toString();
        return name.endsWith(".zip") ? name.substring(0, name.length() - ".zip".length()) : name;
    }

    /**
     * The commands file an older version kept, copied raw: still in place when the move into the database failed,
     * renamed {@code custom_commands.v1.json} once it worked.
     * <p>
     * WHY it belongs in a bundle: a custom command is a list of keystrokes the commander wrote, so "the app pressed
     * the wrong buttons" has two possible authors. The commands themselves now live in the database and reach the
     * bundle as {@link CustomCommandsReport}; this file is what a case about the move needs beside it - what the
     * commander had, against what was stored. It is raw rather than parsed for the same reason the report is not
     * enough on its own: the entry the move could not store is precisely the one a parsed view would not show.
     * <p>
     * A commander with no such file never had commands in an older version, or never had any at all, and a line
     * says so. A caller that named no path at all is silent instead, on the same rule as an absent
     * {@link Collected#absent()} source. Where the path was supposed to resolve and did not, the caller logs it, and
     * the application log is in the bundle.
     */
    private static Collected customCommands(@Nullable Path customCommands) {
        if (customCommands == null) return Collected.absent();
        if (!Files.isRegularFile(customCommands)) return Collected.missing("none");
        return Collected.of(customCommands);
    }

    /**
     * The windowing system the app is actually running under, on the platforms that have more than one.
     * <p>
     * WHY this is worth four lines: an overlay that "moves about on its own" was eventually traced to a
     * compositor animating the window because of a hint the overlay set on itself - a bug that existed only
     * under one desktop, on one version of it, and could not be reproduced by anyone running anything else.
     * Establishing which desktop and which display server took several rounds of asking, and every one of
     * those rounds was a day. It is one line in a manifest.
     * <p>
     * Blank on Windows and macOS, where the answer is never in doubt and a line saying so is noise.
     */
    private static String desktop() {
        String sessionType = System.getenv("XDG_SESSION_TYPE");
        String currentDesktop = System.getenv("XDG_CURRENT_DESKTOP");
        if (sessionType == null && currentDesktop == null) return "";

        // Both, when both are set: an app on a Wayland session still reaches X11 through Xwayland, and
        // "wayland session, X11 display :0" is a different situation from either half on its own.
        StringBuilder text = new StringBuilder("Desktop: ")
                .append(currentDesktop == null ? "unknown" : currentDesktop)
                .append(" (").append(sessionType == null ? "unknown" : sessionType).append(')');
        String x11 = System.getenv("DISPLAY");
        String wayland = System.getenv("WAYLAND_DISPLAY");
        if (x11 != null) text.append("  X11 display ").append(x11);
        if (wayland != null) text.append("  Wayland display ").append(wayland);
        return text.append('\n').toString();
    }

    /**
     * Every monitor, with its position in the desktop and its scale factor.
     * <p>
     * WHY: the HUD overlay is placed in coordinates that span all displays, so half of what can go wrong with
     * it is a property of the layout rather than of the app - a card that opens on the seam between two
     * screens, a gap above a shorter monitor that belongs to no display at all, a scale factor that makes
     * every coordinate fractional. None of that is visible in a log, and asking a commander to describe
     * their monitor arrangement gets prose rather than numbers.
     * <p>
     * Reported for every commander, not only the ones with two screens, because "one monitor" is itself the
     * answer to the first question asked of any layout-shaped report.
     */
    private static String displays() {
        try {
            GraphicsDevice[] screens = GraphicsEnvironment.getLocalGraphicsEnvironment().getScreenDevices();
            StringBuilder text = new StringBuilder("Displays: ").append(screens.length).append('\n');
            for (GraphicsDevice screen : screens) {
                GraphicsConfiguration config = screen.getDefaultConfiguration();
                Rectangle bounds = config.getBounds();
                AffineTransform scale = config.getDefaultTransform();
                text.append(String.format("  %-14s %dx%d at %+d%+d  scale %.2gx%.2g%n",
                        screen.getIDstring(), bounds.width, bounds.height, bounds.x, bounds.y,
                        scale.getScaleX(), scale.getScaleY()));
            }
            return text.toString();
        } catch (RuntimeException headlessOrDriverFailure) {
            // Never fatal: this is the one part of the manifest that asks the graphics stack a question, and
            // a bundle is most wanted precisely when that stack is the thing misbehaving.
            return "Displays: could not be queried (" + headlessOrDriverFailure + ")\n";
        }
    }

    /**
     * Where the app lives, for the disk-space line: the directory the log is written to, which is the
     * working directory in every shipped layout, or the working directory itself when no log path is known.
     */
    private static Path installDir(Sources sources) {
        Path appLog = sources.appLog();
        Path parent = appLog == null ? null : appLog.toAbsolutePath().getParent();
        return parent == null ? Path.of("").toAbsolutePath() : parent;
    }

    /**
     * The AI setup section, or a line saying why it is missing. Caught here for the reason
     * {@link #writeReport} catches: it reads the database, and a report from a session whose database
     * is failing must still carry its logs.
     */
    private static String aiSetup(@Nullable Supplier<String> aiSetup) {
        if (aiSetup == null) {
            return "";
        }
        try {
            return aiSetup.get();
        } catch (RuntimeException | LinkageError e) {
            log.warn("Diagnostics bundle: could not collect the AI setup", e);
            return "AI setup: could not be collected: " + e + "\n";
        }
    }

    /**
     * Where the build stamps the commit it came from (see {@code generateBuildCommit} in {@code app/build.gradle}).
     */
    static final String BUILD_COMMIT_RESOURCE = "/build-commit.txt";

    private static final Pattern BUILD_COMMIT =
            Pattern.compile("[0-9a-f]{40}( \\(dirty\\))?");

    /**
     * The commit this build came from, {@code " (dirty)"} after it if the build had uncommitted changes, or
     * {@code unknown}.
     * <p>
     * WHY it is in the manifest: a production build has a tag named like its version, but a development build
     * (v-2.0.0000, from branch V2.0) has none. Without the commit, a report from a development build can only be
     * read against the branch as it is today, which may not be the code the commander ran.
     */
    static String buildCommit() {
        try (InputStream in = SupportBundle.class.getResourceAsStream(BUILD_COMMIT_RESOURCE)) {
            if (in == null) return "unknown";
            String line = new String(in.readNBytes(200), StandardCharsets.UTF_8).strip();
            return BUILD_COMMIT.matcher(line).matches() ? line : "unknown";
        } catch (IOException e) {
            return "unknown";
        }
    }

    private static String manifest(Sources sources, List<String> included, List<String> omitted) {
        StringBuilder text = new StringBuilder()
                .append("Elite Intel support bundle\n")
                .append("Created: ").append(java.time.ZonedDateTime.now()).append('\n')
                .append("App version: ").append(sources.appVersion()).append('\n')
                .append("Build commit: ").append(buildCommit()).append('\n')
                .append("OS: ").append(System.getProperty("os.name"))
                .append(' ').append(System.getProperty("os.version"))
                .append(" (").append(System.getProperty("os.arch")).append(")\n")
                .append("Java: ").append(System.getProperty("java.version")).append('\n')
                .append("Locale: ").append(java.util.Locale.getDefault())
                .append("  Timezone: ").append(java.time.ZoneId.systemDefault()).append('\n')
                .append("Game clock: ").append(GameClock.get().describe()).append('\n')
                .append(desktop())
                .append(WaylandInputReport.describe())
                .append(displays())
                .append(HardwareReport.describe(installDir(sources), sources.journalDir()))
                .append(aiSetup(sources.aiSetup()))
                .append("\nIncluded:\n");
        if (included.isEmpty()) {
            text.append("  (nothing)\n");
        } else {
            included.forEach(name -> text.append("  ").append(name).append('\n'));
        }
        if (!omitted.isEmpty()) {
            text.append("\nNot included:\n");
            omitted.forEach(line -> text.append("  ").append(line).append('\n'));
        }
        // Stated rather than left to inference: no rolled log usually means a first-ever session, but from
        // the outside it is indistinguishable from the bundle having failed to pick one up.
        if (sources.appLog() != null && included.stream().noneMatch(n -> n.startsWith(rolledPrefix(sources.appLog())))) {
            text.append("\nNo previous (rolled) application log existed - the app logs only this session.\n");
        }
        return text.toString();
    }
}
