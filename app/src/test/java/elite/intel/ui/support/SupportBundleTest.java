package elite.intel.ui.support;

import elite.intel.ai.brain.inference.lmstudio.install.LmStudioSupport;
import elite.intel.ai.brain.vega.diag.VegaMemoryDump;
import elite.intel.bindforge.storage.Backups;
import elite.intel.bindforge.storage.BindForgeSupport;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The bundle is the whole bug report, so what matters is that it survives the state it is collected in:
 * the commander pressing the button is, by definition, in a session where something is wrong.
 */
class SupportBundleTest {

    private static Map<String, String> unzip(Path zip) throws IOException {
        Map<String, String> entries = new HashMap<>();
        try (ZipInputStream in = new ZipInputStream(Files.newInputStream(zip), StandardCharsets.UTF_8)) {
            for (ZipEntry entry = in.getNextEntry(); entry != null; entry = in.getNextEntry()) {
                entries.put(entry.getName(), new String(in.readAllBytes(), StandardCharsets.UTF_8));
            }
        }
        return entries;
    }

    private static Path write(Path dir, String name, String content) throws IOException {
        Path file = dir.resolve(name);
        Files.writeString(file, content, StandardCharsets.UTF_8);
        return file;
    }

    @Test
    void carriesBindForgesReportFilesAndLogs(@TempDir Path tmp) throws IOException {
        Path zip = tmp.resolve("bundle.zip");
        Path appLog = write(tmp, "elite-intel.log", "app");
        write(tmp, "bindforge.log", "applied");
        write(tmp, "bindforge_1.log", "applied before that");

        SupportBundle.Result result = SupportBundle.writeTo(zip,
                new SupportBundle.Sources("1.2.0", "log", appLog, null, null, null, null, null, null,
                        () -> new BindForgeSupport.Contents("BindForge report",
                                Map.of("bindforge/live/Bindings/StartPreset.4.start", "Main".getBytes(StandardCharsets.UTF_8)))));

        Map<String, String> entries = unzip(zip);
        assertEquals("BindForge report", entries.get(BindForgeSupport.REPORT_ENTRY));
        assertEquals("Main", entries.get("bindforge/live/Bindings/StartPreset.4.start"));
        assertEquals("applied", entries.get("bindforge.log"));
        assertEquals("applied before that", entries.get("bindforge_1.log"));
        assertTrue(result.included().contains("bindforge/live/Bindings/StartPreset.4.start"), result.toString());
        assertTrue(entries.get(SupportBundle.INFO_ENTRY).contains(BindForgeSupport.REPORT_ENTRY));
    }

    @Test
    void carriesTheLmStudioReportAndLogs(@TempDir Path tmp) throws IOException {
        Path zip = tmp.resolve("bundle.zip");
        Path appLog = write(tmp, "elite-intel.log", "app");
        write(tmp, "lm-studio.log", "Step INSTALL: started");
        write(tmp, "lm-studio_1.log", "the run before");

        SupportBundle.Result result = SupportBundle.writeTo(zip,
                new SupportBundle.Sources("1.2.0", "log", appLog, null, null, null, null, null, null, null,
                        () -> "LM Studio install assistance"));

        Map<String, String> entries = unzip(zip);
        assertEquals("LM Studio install assistance", entries.get(LmStudioSupport.REPORT_ENTRY));
        assertEquals("Step INSTALL: started", entries.get("lm-studio.log"));
        assertEquals("the run before", entries.get("lm-studio_1.log"));
        assertTrue(result.included().contains(LmStudioSupport.REPORT_ENTRY), result.toString());
    }

    @Test
    void noLmStudioLogBesideTheAppLogIsNotAnOmission(@TempDir Path tmp) throws IOException {
        Path zip = tmp.resolve("bundle.zip");
        Path appLog = write(tmp, "elite-intel.log", "app");

        SupportBundle.Result result = SupportBundle.writeTo(zip,
                new SupportBundle.Sources("1.2.0", "log", appLog, null, null));

        assertTrue(result.omitted().stream().noneMatch(line -> line.contains("LM Studio")), result.toString());
    }

    @Test
    void anLmStudioReportThatThrowsCostsOnlyItself(@TempDir Path tmp) throws IOException {
        Path zip = tmp.resolve("bundle.zip");
        Path appLog = write(tmp, "elite-intel.log", "app");

        SupportBundle.Result result = SupportBundle.writeTo(zip,
                new SupportBundle.Sources("1.2.0", "system log line", appLog, null, null, null, null, null, null,
                        null, () -> {
                            throw new IllegalStateException("nvidia-smi wedged");
                        }));

        Map<String, String> entries = unzip(zip);
        assertEquals("app", entries.get("elite-intel.log"));
        assertFalse(entries.containsKey(LmStudioSupport.REPORT_ENTRY));
        assertTrue(result.omitted().stream().anyMatch(line -> line.startsWith("LM Studio report")
                && line.contains("nvidia-smi wedged")), result.toString());
    }

    @Test
    void aBindForgeReportThatThrowsCostsOnlyItself(@TempDir Path tmp) throws IOException {
        Path zip = tmp.resolve("bundle.zip");

        SupportBundle.Result result = SupportBundle.writeTo(zip,
                new SupportBundle.Sources("1.2.0", "system log line", null, null, null, null, null, null, null,
                        () -> {
                            throw new IllegalStateException("no database");
                        }));

        assertTrue(unzip(zip).containsKey(SupportBundle.SESSION_LOG_ENTRY));
        assertTrue(result.omitted().stream().anyMatch(line -> line.contains("no database")), result.toString());
    }

    @Test
    void noBindForgeLogBesideTheAppLogIsNotAnOmission(@TempDir Path tmp) throws IOException {
        Path zip = tmp.resolve("bundle.zip");
        Path appLog = write(tmp, "elite-intel.log", "app");

        SupportBundle.Result result = SupportBundle.writeTo(zip,
                new SupportBundle.Sources("1.2.0", "log", appLog, null, null));

        assertTrue(result.omitted().stream().noneMatch(line -> line.contains("BindForge")), result.toString());
    }

    @Test
    void theManifestDescribesTheMachine(@TempDir Path tmp) throws IOException {
        Path zip = tmp.resolve("bundle.zip");

        SupportBundle.writeTo(zip, new SupportBundle.Sources("1.1.0", "log", null, null, null));

        // The "is it slow" report starts with what it runs on, and that is read from the manifest alone.
        String manifest = unzip(zip).get(SupportBundle.INFO_ENTRY);
        assertTrue(manifest.contains("CPU: "), manifest);
        assertTrue(manifest.contains("Memory: "), manifest);
        assertTrue(manifest.contains("JVM heap: "), manifest);
    }

    @Test
    void theManifestNamesTheBuildCommit(@TempDir Path tmp) throws IOException {
        Path zip = tmp.resolve("bundle.zip");

        SupportBundle.writeTo(zip, new SupportBundle.Sources("v-2.0.0000", "log", null, null, null));

        // A development build has no tag, so the commit is the only way to read its report against the code it ran.
        String manifest = unzip(zip).get(SupportBundle.INFO_ENTRY);
        assertTrue(manifest.matches("(?s).*\nApp version: v-2\\.0\\.0000\nBuild commit: [0-9a-f]{40}( \\(dirty\\))?\n.*"),
                manifest);
    }

    @Test
    void carriesTheMicrophoneReportWhenOneIsSupplied(@TempDir Path tmp) throws IOException {
        Path zip = tmp.resolve("bundle.zip");

        SupportBundle.Result result = SupportBundle.writeTo(zip,
                new SupportBundle.Sources("1.1.0", "log", null, null, null, () -> "Verdict: all good"));

        assertEquals("Verdict: all good", unzip(zip).get(SupportBundle.MIC_DIAGNOSTICS_ENTRY));
        assertTrue(result.included().contains(SupportBundle.MIC_DIAGNOSTICS_ENTRY));
    }

    @Test
    void aMicrophoneReportThatThrowsCostsOnlyItself(@TempDir Path tmp) throws IOException {
        Path journalDir = Files.createDirectory(tmp.resolve("journal"));
        write(journalDir, "Journal.01.log", "journal line");
        Path zip = tmp.resolve("bundle.zip");

        // The machine whose audio subsystem throws on being enumerated is exactly the machine being asked
        // about, so the bundle has to survive it and still carry the journal and the logs.
        SupportBundle.Result result = SupportBundle.writeTo(zip,
                new SupportBundle.Sources("1.1.0", "log", null, journalDir, null,
                        () -> {
                            throw new IllegalStateException("no audio subsystem");
                        }));

        Map<String, String> entries = unzip(zip);
        assertFalse(entries.containsKey(SupportBundle.MIC_DIAGNOSTICS_ENTRY));
        assertTrue(entries.containsKey("Journal.01.log"), "one failed source must not cost the rest");
        assertTrue(result.omitted().stream().anyMatch(line -> line.contains("no audio subsystem")));
    }

    @Test
    void carriesVegasMemoryWhenItIsSupplied(@TempDir Path tmp) throws IOException {
        Path zip = tmp.resolve("bundle.zip");

        SupportBundle.Result result = SupportBundle.writeTo(zip, new SupportBundle.Sources("1.2.0", "log",
                null, null, null, null, null, null, null, null, null, () -> "{\"recent\": []}"));

        assertEquals("{\"recent\": []}", unzip(zip).get(VegaMemoryDump.REPORT_ENTRY));
        assertTrue(result.included().contains(VegaMemoryDump.REPORT_ENTRY), result.toString());
    }

    @Test
    void carriesThePronunciationListWhenItIsSupplied(@TempDir Path tmp) throws IOException {
        Path zip = tmp.resolve("bundle.zip");

        SupportBundle.Result result = SupportBundle.writeTo(zip, new SupportBundle.Sources("1.2.0", "log",
                null, null, null, null, null, null, null, null, null, null, () -> "Entries: none"));

        assertEquals("Entries: none", unzip(zip).get(PronunciationReport.REPORT_ENTRY));
        assertTrue(result.included().contains(PronunciationReport.REPORT_ENTRY), result.toString());
    }

    @Test
    void aStoppedVegaCostsOnlyItsMemory(@TempDir Path tmp) throws IOException {
        Path zip = tmp.resolve("bundle.zip");

        // The real supplier throws when VEGA is not running - often the very thing being reported.
        SupportBundle.Result result = SupportBundle.writeTo(zip, new SupportBundle.Sources("1.2.0", "log",
                null, null, null, null, null, null, null, null, null, VegaMemoryDump::render));

        Map<String, String> entries = unzip(zip);
        assertFalse(entries.containsKey(VegaMemoryDump.REPORT_ENTRY));
        assertTrue(entries.containsKey(SupportBundle.SESSION_LOG_ENTRY), "one failed source must not cost the rest");
        assertTrue(result.omitted().stream().anyMatch(line -> line.startsWith("VEGA memory - ")), result.toString());
    }

    @Test
    void carriesTheOldCustomCommandsFileRawWhenTheCommanderHasOne(@TempDir Path tmp) throws IOException {
        Path commands = write(tmp, "custom_commands.json", "[{\"actionKey\":\"engage_autopilot\"}]");
        Path zip = tmp.resolve("bundle.zip");

        SupportBundle.Result result = SupportBundle.writeTo(zip,
                new SupportBundle.Sources("1.1.0", "log", null, null, null, null, commands));

        // Byte for byte, not the moved view: the entry the move could not store is the one being reported.
        assertEquals("[{\"actionKey\":\"engage_autopilot\"}]", unzip(zip).get("custom_commands.json"));
        assertTrue(result.included().contains("custom_commands.json"));
    }

    @Test
    void sayingTheCommanderHasNoOldCustomCommandsFileIsItselfTheAnswer(@TempDir Path tmp) throws IOException {
        Path zip = tmp.resolve("bundle.zip");

        // The path resolves, the file does not exist. Reported rather than silent, because "did the move from an
        // older version start from a file" is a question the bundle should answer without a follow-up.
        SupportBundle.Result result = SupportBundle.writeTo(zip,
                new SupportBundle.Sources("1.1.0", "log", null, null, null, null,
                        tmp.resolve("custom_commands.json")));

        assertFalse(result.included().contains("custom_commands.json"));
        assertTrue(result.omitted().stream().anyMatch(line -> line.equals("old custom commands file - none")),
                result.omitted().toString());
    }

    @Test
    void carriesTheCustomCommandListTheDatabaseHolds(@TempDir Path tmp) throws IOException {
        Path zip = tmp.resolve("bundle.zip");

        SupportBundle.Result result = SupportBundle.writeTo(zip,
                new SupportBundle.Sources("1.1.0", "log", null, null, null, null, null, null, null, null, null, null,
                        null, null, () -> "#1 engage_autopilot - Autopilot"));

        assertEquals("#1 engage_autopilot - Autopilot", unzip(zip).get(CustomCommandsReport.REPORT_ENTRY));
        assertTrue(result.included().contains(CustomCommandsReport.REPORT_ENTRY), result.toString());
    }

    @Test
    void aCallerWithNoAudioPipelineIsNotAnIncompleteBundle(@TempDir Path tmp) throws IOException {
        Path zip = tmp.resolve("bundle.zip");

        SupportBundle.Result result = SupportBundle.writeTo(zip,
                new SupportBundle.Sources("1.1.0", "log", null, null, null));

        assertFalse(result.included().contains(SupportBundle.MIC_DIAGNOSTICS_ENTRY));
        // Silent, like any legitimately absent source: reporting it would make every bundle from a caller
        // that has no microphone to ask read as a broken one.
        assertTrue(result.omitted().stream().noneMatch(line -> line.startsWith("microphone diagnostics")));
    }

    @Test
    void collectsEverySource(@TempDir Path tmp) throws IOException {
        Path logs = Files.createDirectory(tmp.resolve("logs"));
        Path journalDir = Files.createDirectory(tmp.resolve("journal"));
        Path bindingsDir = Files.createDirectory(tmp.resolve("bindings"));
        Path appLog = write(logs, "elite-intel.log", "app log line");
        write(logs, "elite-intel_2026-08-04_1.log", "previous session");
        write(journalDir, "Journal.2026-08-04T100000.01.log", "{\"event\":\"Fileheader\"}");
        // The game's live state files sit beside the journal, and a complete bundle carries them too.
        for (String state : List.of("Backpack.json", "Cargo.json", "Market.json", "ModulesInfo.json",
                "NavRoute.json", "Outfitting.json", "ShipLocker.json", "Shipyard.json", "Status.json")) {
            write(journalDir, state, "{}");
        }
        write(bindingsDir, "Custom.4.0.binds", "<Root/>");
        // WHY: the preset file names the active preset; with none, nothing is read (Storage S13c).
        write(bindingsDir, "StartPreset.4.start", "Custom");
        Path commands = write(tmp, "custom_commands.json", "[]");
        Path zip = tmp.resolve("bundle.zip");

        SupportBundle.Result result = SupportBundle.writeTo(zip,
                new SupportBundle.Sources("1.1.0", "system log line", appLog, journalDir, bindingsDir,
                        () -> "Verdict: all good", commands));

        Map<String, String> entries = unzip(zip);
        assertTrue(result.omitted().isEmpty(), () -> "omitted: " + result.omitted());
        assertEquals("system log line", entries.get(SupportBundle.SESSION_LOG_ENTRY));
        assertEquals("app log line", entries.get("elite-intel.log"));
        assertEquals("previous session", entries.get("elite-intel_2026-08-04_1.log"));
        assertEquals("{\"event\":\"Fileheader\"}", entries.get("Journal.2026-08-04T100000.01.log"));
        assertEquals("<Root/>", entries.get("Custom.4.0.binds"));
        assertEquals("{}", entries.get("Status.json"));
        assertEquals("[]", entries.get("custom_commands.json"));
        assertEquals("Verdict: all good", entries.get(SupportBundle.MIC_DIAGNOSTICS_ENTRY));
    }

    /**
     * The appender rolls on startup, so the session that broke is in the rolled file as soon as the commander
     * restarts - which is the first thing anyone does. Only the newest is worth carrying.
     */
    @Test
    void takesTheNewestRolledApplicationLog(@TempDir Path tmp) throws IOException {
        Path logs = Files.createDirectory(tmp.resolve("logs"));
        Path appLog = write(logs, "elite-intel.log", "current session");
        Path older = write(logs, "elite-intel_2026-08-03_1.log", "two sessions ago");
        Path newer = write(logs, "elite-intel_2026-08-04_2.log", "the session that broke");
        Files.setLastModifiedTime(older, java.nio.file.attribute.FileTime.fromMillis(1_000));
        Files.setLastModifiedTime(newer, java.nio.file.attribute.FileTime.fromMillis(2_000));
        Path zip = tmp.resolve("bundle.zip");

        SupportBundle.writeTo(zip,
                new SupportBundle.Sources("1.1.0", "log", appLog, null, null));

        Map<String, String> entries = unzip(zip);
        assertEquals("current session", entries.get("elite-intel.log"));
        assertEquals("the session that broke", entries.get("elite-intel_2026-08-04_2.log"));
        assertFalse(entries.containsKey("elite-intel_2026-08-03_1.log"));
    }

    /**
     * A first-ever session has nothing rolled yet, and that bundle is complete. Reporting it as missing would
     * make every healthy first bundle read as damaged - and would train the reader to ignore the omission list.
     */
    @Test
    void aMissingRolledLogIsNotReportedAsAnOmission(@TempDir Path tmp) throws IOException {
        Path logs = Files.createDirectory(tmp.resolve("logs"));
        Path appLog = write(logs, "elite-intel.log", "first session");
        Path zip = tmp.resolve("bundle.zip");

        SupportBundle.Result result = SupportBundle.writeTo(zip,
                new SupportBundle.Sources("1.1.0", "system log line", appLog, null, null));

        assertTrue(result.omitted().stream().noneMatch(line -> line.contains("previous application log")),
                () -> "omitted: " + result.omitted());
        // Still said out loud in the bundle, so "none existed" cannot be read as "collection failed".
        assertTrue(unzip(zip).get(SupportBundle.INFO_ENTRY).contains("No previous (rolled) application log"));
    }

    /**
     * The commander is running the game, so the journal directory holds a session's worth of files. Only the
     * one the app is actually tailing is worth sending, and that is the newest.
     */
    @Test
    void takesOnlyTheNewestJournal(@TempDir Path tmp) throws IOException {
        Path journalDir = Files.createDirectory(tmp.resolve("journal"));
        Path older = write(journalDir, "Journal.old.log", "older");
        Path newer = write(journalDir, "Journal.new.log", "newer");
        Files.setLastModifiedTime(older, java.nio.file.attribute.FileTime.fromMillis(1_000));
        Files.setLastModifiedTime(newer, java.nio.file.attribute.FileTime.fromMillis(2_000));
        Path zip = tmp.resolve("bundle.zip");

        SupportBundle.writeTo(zip,
                new SupportBundle.Sources("1.1.0", "log", null, journalDir, null));

        Map<String, String> entries = unzip(zip);
        assertTrue(entries.containsKey("Journal.new.log"));
        assertFalse(entries.containsKey("Journal.old.log"));
    }

    /**
     * The failure being reported can be the reason a directory is unreadable, so a missing source must cost
     * that one entry and nothing else. A bundle missing two sources still diagnoses; an abort does not.
     */
    @Test
    void stillWritesWhatItHasWhenSourcesAreMissing(@TempDir Path tmp) throws IOException {
        Path appLog = write(tmp, "elite-intel.log", "app log line");
        Path zip = tmp.resolve("bundle.zip");

        SupportBundle.Result result = SupportBundle.writeTo(zip,
                new SupportBundle.Sources("1.1.0", "system log line", appLog,
                        tmp.resolve("no-such-journal-dir"), null));

        Map<String, String> entries = unzip(zip);
        assertEquals("app log line", entries.get("elite-intel.log"));
        assertEquals("system log line", entries.get(SupportBundle.SESSION_LOG_ENTRY));
        assertEquals(2, result.included().size(), () -> "included: " + result.included());
        assertEquals(2, result.omitted().size(), () -> "omitted: " + result.omitted());
    }

    /**
     * Whoever opens the zip never saw the message on screen, so the bundle has to say for itself what is
     * absent - otherwise "no journal in here" is indistinguishable from "this commander has no journal".
     * <p>
     * Even with every source missing the file is still written, and still worth sending: it names the app
     * version and the paths that failed. Reporting this as "not saved" would contradict the zip on disk.
     */
    @Test
    void namesEveryOmissionInsideTheBundle(@TempDir Path tmp) throws IOException {
        Path zip = tmp.resolve("bundle.zip");

        SupportBundle.Result result = SupportBundle.writeTo(zip,
                new SupportBundle.Sources("1.1.0", "", null, null, null));

        String info = unzip(zip).get(SupportBundle.INFO_ENTRY);
        assertNotNull(info);
        assertTrue(info.contains("1.1.0"), info);
        assertTrue(result.included().isEmpty(), () -> "included: " + result.included());
        assertEquals(4, result.omitted().size(), () -> "omitted: " + result.omitted());
        for (String omission : result.omitted()) {
            assertTrue(info.contains(omission), () -> "manifest is missing: " + omission);
        }
        assertTrue(Files.exists(zip), "the bundle is written even when nothing could be collected");
    }

    /**
     * A file under the ceiling is carried byte for byte. The limit is a parameter so this can be proved
     * without writing 32 MB to disk in a unit test.
     */
    @Test
    void aFileUnderTheCeilingIsCarriedWhole(@TempDir Path tmp) throws IOException {
        Path file = write(tmp, "small.log", "line one\nline two\n");

        assertEquals("line one\nline two\n",
                new String(SupportBundle.readTail(file, 1024), StandardCharsets.UTF_8));
    }

    /**
     * Over the ceiling the bundle keeps the END of the file: every source here is append-only, so the
     * failure being reported is at the end, and the memory the read costs stays bounded either way.
     */
    @Test
    void anOversizedFileIsCutToItsTailAndSaysSo(@TempDir Path tmp) throws IOException {
        Path file = write(tmp, "huge.log", "oldest\nolder\nmiddle\nnewer\nnewest\n");

        String kept = new String(SupportBundle.readTail(file, 20), StandardCharsets.UTF_8);

        assertTrue(kept.startsWith("### Elite Intel:"), kept);
        assertTrue(kept.contains("huge.log"), kept);
        assertTrue(kept.endsWith("newest\n"), kept);
        assertFalse(kept.contains("oldest"), "the head is what gets dropped");
        // The cut lands mid-record, and half a record read as a whole one is worse than no record.
        assertFalse(kept.contains("\nddle") || kept.contains("ddle\n"),
                "a partial first record must be dropped, not handed over: " + kept);
    }

    /**
     * An unreadable file must be reported as unreadable, not left as a truncated entry in the zip.
     */
    @Test
    void reportsAnUnreadableSourceInsteadOfWritingAPartialEntry(@TempDir Path tmp) throws IOException {
        Path journalDir = Files.createDirectory(tmp.resolve("journal"));
        // A directory named like a journal file: listing finds it, reading it fails.
        Files.createDirectory(journalDir.resolve("Journal.trap.log"));
        Path zip = tmp.resolve("bundle.zip");

        SupportBundle.Result result = SupportBundle.writeTo(zip,
                new SupportBundle.Sources("1.1.0", "system log line", null, journalDir, null));

        assertFalse(unzip(zip).containsKey("Journal.trap.log"));
        assertTrue(result.included().contains(SupportBundle.SESSION_LOG_ENTRY));
        assertTrue(result.omitted().stream().anyMatch(line -> line.startsWith("journal")),
                () -> "omitted: " + result.omitted());
    }

    /**
     * The journal says what HAPPENED; these say what IS. Half the questions a bug report raises are answered
     * by comparing the two - what is in the hold right now against the market on the pad.
     */
    @Test
    void theGamesLiveStateFilesTravelWithTheJournal(@TempDir Path tmp) throws IOException {
        Path journalDir = Files.createDirectory(tmp.resolve("journal-state"));
        Files.writeString(journalDir.resolve("Journal.2026-08-24T05.log"), "{}");
        Files.writeString(journalDir.resolve("Status.json"), "{\"Flags\":16777224}");
        Files.writeString(journalDir.resolve("Cargo.json"), "{\"Count\":640}");
        Files.writeString(journalDir.resolve("Market.json"), "{\"MarketID\":4278665219}");

        Path zip = tmp.resolve("state.zip");
        SupportBundle.Result result = SupportBundle.writeTo(zip,
                new SupportBundle.Sources("1.1.0", "log", null, journalDir, null));

        Map<String, String> entries = unzip(zip);
        assertEquals("{\"Flags\":16777224}", entries.get("Status.json"));
        assertEquals("{\"Count\":640}", entries.get("Cargo.json"));
        assertEquals("{\"MarketID\":4278665219}", entries.get("Market.json"));
        assertTrue(result.included().containsAll(List.of("Status.json", "Cargo.json", "Market.json")));
    }

    /**
     * One line for the lot. A Horizons commander who has never opened a shipyard is missing four of these
     * perfectly normally, and a line each would make a healthy bundle read as a broken one.
     */
    @Test
    void stateFilesTheGameNeverWroteAreReportedOnASingleLine(@TempDir Path tmp) throws IOException {
        Path journalDir = Files.createDirectory(tmp.resolve("journal-sparse"));
        Files.writeString(journalDir.resolve("Journal.2026-08-24T05.log"), "{}");
        Files.writeString(journalDir.resolve("Status.json"), "{}");

        Path zip = tmp.resolve("sparse.zip");
        SupportBundle.Result result = SupportBundle.writeTo(zip,
                new SupportBundle.Sources("1.1.0", "log", null, journalDir, null));

        List<String> aboutState = result.omitted().stream().filter(line -> line.startsWith("game state")).toList();
        assertEquals(1, aboutState.size(), aboutState.toString());
        assertTrue(aboutState.getFirst().contains("Market.json"));
        assertFalse(aboutState.getFirst().contains("Status.json"), "Status.json was there");
    }

    /**
     * The journal entry has already said there is no directory; saying it twice tells no one anything.
     */
    @Test
    void noJournalDirectoryMeansNoSecondComplaintAboutStateFiles(@TempDir Path tmp) throws IOException {
        Path zip = tmp.resolve("nodir.zip");
        SupportBundle.Result result = SupportBundle.writeTo(zip,
                new SupportBundle.Sources("1.1.0", "log", null, null, null));

        assertTrue(result.omitted().stream().noneMatch(line -> line.startsWith("game state")),
                result.omitted().toString());
    }

    /**
     * A backup zip in BindForge's layout: {@code backup-info.txt} and each binds file under {@code Bindings/}, in
     * the kind's folder, named with its stamp.
     */
    private static void backup(Path backupDir, Backups.Kind kind, String stamp, Map<String, String> binds)
            throws IOException {
        Path folder = Files.createDirectories(backupDir.resolve(kind.folder()));
        try (ZipOutputStream out = new ZipOutputStream(Files.newOutputStream(folder.resolve(stamp + ".zip")),
                StandardCharsets.UTF_8)) {
            out.putNextEntry(new ZipEntry(Backups.INFO_FILE));
            out.write("Status: Full\n".getBytes(StandardCharsets.UTF_8));
            out.closeEntry();
            for (Map.Entry<String, String> file : binds.entrySet()) {
                out.putNextEntry(new ZipEntry("Bindings/" + file.getKey()));
                out.write(file.getValue().getBytes(StandardCharsets.UTF_8));
                out.closeEntry();
            }
        }
    }

    /**
     * "The app changed my binds" is answered by what the last apply replaced, so the active preset's copy in the
     * newest before-changes backup travels with it - and only that preset's, since another preset's history says
     * nothing about this one, and only a before-changes backup's, since a daily one was not taken before a write.
     */
    @Test
    void carriesTheNewestBackupOfTheActivePreset(@TempDir Path tmp) throws IOException {
        Path bindingsDir = Files.createDirectory(tmp.resolve("bindings"));
        Path backupDir = Files.createDirectory(tmp.resolve("backups"));
        write(bindingsDir, "Custom.4.2.binds", "<Root now/>");
        // WHY: the preset file names the active preset; with none, nothing is read (Storage S13c).
        write(bindingsDir, "StartPreset.4.start", "Custom");
        backup(backupDir, Backups.Kind.BEFORE_CHANGES, "2026-10-27_12-00-00",
                Map.of("Custom.4.2.binds", "<Root older/>"));
        backup(backupDir, Backups.Kind.BEFORE_CHANGES, "2026-10-27_16-57-18",
                Map.of("Custom.4.2.binds", "<Root before apply/>", "Other.4.2.binds", "<Root other preset/>"));
        backup(backupDir, Backups.Kind.DAILY, "2026-10-28_09-00-00",
                Map.of("Custom.4.2.binds", "<Root daily/>"));
        Path zip = tmp.resolve("bundle.zip");

        SupportBundle.Result result = SupportBundle.writeTo(zip, new SupportBundle.Sources("1.1.0", "log",
                null, null, bindingsDir, null, null, null, backupDir));

        Map<String, String> entries = unzip(zip);
        assertEquals("<Root now/>", entries.get("Custom.4.2.binds"));
        assertEquals("<Root before apply/>", entries.get("Custom.4.2.binds.before-changes-2026-10-27_16-57-18"));
        assertFalse(entries.containsKey("Custom.4.2.binds.before-changes-2026-10-27_12-00-00"));
        assertTrue(entries.keySet().stream().noneMatch(name -> name.startsWith("Other.4.2.binds")), entries.keySet().toString());
        assertTrue(entries.values().stream().noneMatch("<Root daily/>"::equals));
        assertTrue(result.omitted().stream().noneMatch(line -> line.startsWith("bindings backup")),
                result.omitted().toString());
    }

    /**
     * A newer backup that does not hold the preset, or cannot be read, is passed over for the one that does.
     */
    @Test
    void takesTheNewestBackupThatHoldsThePreset(@TempDir Path tmp) throws IOException {
        Path bindingsDir = Files.createDirectory(tmp.resolve("bindings"));
        Path backupDir = Files.createDirectory(tmp.resolve("backups"));
        write(bindingsDir, "Custom.4.2.binds", "<Root now/>");
        // WHY: the preset file names the active preset; with none, nothing is read (Storage S13c).
        write(bindingsDir, "StartPreset.4.start", "Custom");
        backup(backupDir, Backups.Kind.BEFORE_CHANGES, "2026-10-27_16-57-18",
                Map.of("Custom.4.2.binds", "<Root before apply/>"));
        backup(backupDir, Backups.Kind.BEFORE_CHANGES, "2026-10-28_09-00-00",
                Map.of("Other.4.2.binds", "<Root other preset/>"));
        write(Files.createDirectories(backupDir.resolve(Backups.Kind.BEFORE_CHANGES.folder())),
                "2026-10-29_09-00-00.zip", "not a zip");
        Path zip = tmp.resolve("bundle.zip");

        SupportBundle.writeTo(zip, new SupportBundle.Sources("1.1.0", "log",
                null, null, bindingsDir, null, null, null, backupDir));

        assertEquals("<Root before apply/>",
                unzip(zip).get("Custom.4.2.binds.before-changes-2026-10-27_16-57-18"));
    }

    /**
     * No before-changes backup holding the preset means no APPLY or RESTORE wrote it, which is the answer to the
     * report - so it is said.
     */
    @Test
    void aPresetNoBackupHoldsIsSaidSo(@TempDir Path tmp) throws IOException {
        Path bindingsDir = Files.createDirectory(tmp.resolve("bindings"));
        Path backupDir = Files.createDirectory(tmp.resolve("backups"));
        write(bindingsDir, "Custom.4.2.binds", "<Root/>");
        // WHY: the preset file names the active preset; with none, nothing is read (Storage S13c).
        write(bindingsDir, "StartPreset.4.start", "Custom");
        backup(backupDir, Backups.Kind.BEFORE_CHANGES, "2026-10-27_16-57-18",
                Map.of("Other.4.2.binds", "<Root other preset/>"));
        Path zip = tmp.resolve("bundle.zip");

        SupportBundle.Result result = SupportBundle.writeTo(zip, new SupportBundle.Sources("1.1.0", "log",
                null, null, bindingsDir, null, null, null, backupDir));

        assertTrue(result.omitted().contains(
                "bindings backup - none - no before-changes backup holds Custom.4.2.binds"),
                result.omitted().toString());
    }

    @Test
    void theManifestCarriesTheAiSetup(@TempDir Path tmp) throws IOException {
        Path zip = tmp.resolve("bundle.zip");

        SupportBundle.writeTo(zip, new SupportBundle.Sources("1.1.0", "log", null, null, null, null, null,
                () -> "AI setup:\n  LLM: cloud - MISTRAL, model ministral-8b-2512\n"));

        String manifest = unzip(zip).get(SupportBundle.INFO_ENTRY);
        assertTrue(manifest.contains("LLM: cloud - MISTRAL, model ministral-8b-2512"), manifest);
    }

    /**
     * The settings are read from the database, and a failing database must not cost the bundle its logs.
     */
    @Test
    void anAiSetupThatThrowsStillWritesTheBundle(@TempDir Path tmp) throws IOException {
        Path zip = tmp.resolve("bundle.zip");

        SupportBundle.Result result = SupportBundle.writeTo(zip, new SupportBundle.Sources("1.1.0", "log",
                null, null, null, null, null, () -> {
            throw new IllegalStateException("database is locked");
        }));

        assertTrue(result.included().contains(SupportBundle.SESSION_LOG_ENTRY), result.included().toString());
        String manifest = unzip(zip).get(SupportBundle.INFO_ENTRY);
        assertTrue(manifest.contains("AI setup: could not be collected"), manifest);
    }
}
