package elite.intel.ui.screen.bindings;

import elite.intel.bindforge.install.GameInstallationProvider;
import elite.intel.bindforge.install.InstallationRegistry;
import elite.intel.bindforge.storage.*;
import elite.intel.db.dao.BindForgeInstallationsDao.InstallationRow;
import elite.intel.session.PlayerSession;
import elite.intel.ui.dialog.HudConfirmDialog;
import elite.intel.ui.dialog.QuietableNotice;
import elite.intel.util.StringUtls;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.awt.*;
import java.io.IOException;
import java.nio.file.NoSuchFileException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Collectors;

import static elite.intel.ui.i18n.MultiLingualTextProvider.getText;

/**
 * Runs first-time startup from a click on the BindForge tab while the flag is not set (storage.md rules 1-4): the
 * installation list, the reconcile when the installations differ, a summary, then the write - and the report, per
 * place. Abandoned at any step, it is offered again at the next click (Alan, 2026-10-25). Nothing is written to a
 * game file until the user confirms the summary.
 * <p>
 * The disk work runs off the EDT; the dialogs on it. One run at a time: a click while one is under way does nothing.
 */
public final class FirstTimeStartupFlow {

    private static final Logger log = LogManager.getLogger(FirstTimeStartupFlow.class);

    private final Component parent;
    private final AtomicBoolean running = new AtomicBoolean();
    private final CheckFlow check;
    private final Runnable afterwards;

    /**
     * @param afterwards run on the EDT each time a run of this flow is over, whatever it did - the next question at the
     *                   BindForge click, so it never opens over this flow's dialogs (the split preset file's, Storage S13f)
     */
    public FirstTimeStartupFlow(Component parent, Runnable afterwards) {
        this.parent = parent;
        this.check = new CheckFlow(parent);
        this.afterwards = afterwards;
    }

    /**
     * Offers first-time startup if its flag is not set; once it is, reads the working copy, and offers the newest backup
     * when it cannot be read (storage.md rule 10; Alan, 2026-10-25). On the EDT.
     * <p>
     * <strong>Nothing is offered while BindForge is read only</strong> (Storage S14a): first-time startup, RESTORE and
     * the check all write, and every write is off. The bar names the missing installations; when read only ends - OVERRIDE,
     * or the last missing installation removed - the BindForge tab calls this again, so what was held back runs then
     * (Alan, 2026-11-05, S14a Q3; 2026-11-06, S14c).
     */
    public void offerIfNeeded() {
        if (!running.compareAndSet(false, true)) return;
        background("BindForge-FirstTimeStartup", () -> {
            if (ReadOnlyMode.stored().active()) {
                log.info("First-time startup, RESTORE and the check wait: BindForge is read only");
                return null;
            }
            FirstTimeStartup startup = FirstTimeStartup.stored();
            if (!startup.needed()) return workingCopyCheck(startup);
            List<InstallationRow> rows = startup.installations();
            return () -> showList(startup, rows);
        });
    }

    /**
     * Run first-time startup again, pressed in Game Install Locations and confirmed there: clears the flag, then runs
     * first-time startup straight away, on screen - not at the next click on the BindForge tab, which the user is
     * already on (Alan, 2026-11-11, Storage S19). Abandoned part way, the flag stays clear and the next click offers it
     * again, as for any first-time startup not finished (S19, Q2). A run already under way is left to finish. On the EDT.
     */
    public void runAgainNow() {
        if (!running.compareAndSet(false, true)) return;
        background("BindForge-FirstTimeStartupAgain", () -> {
            FirstTimeStartup startup = FirstTimeStartup.stored();
            try {
                startup.runAgain();
            } catch (RuntimeException e) {
                // WHY: the flag is a database write, whose failures are unchecked. Nothing changed, and the user who
                // pressed the button is told so in its own words.
                log.warn("Could not clear the first-time startup flag", e);
                return () -> FlowSteps.tell(parent, getText("bindings.installLocations.runAgain.confirm.title"),
                        getText("bindings.installLocations.runAgain.failed", StringUtls.messageOf(e)), this::finish);
            }
            List<InstallationRow> rows = startup.installations();
            return () -> showList(startup, rows);
        });
    }

    /**
     * The bindings folder changed: the check runs again at the next click on the BindForge tab, not now - nothing opens
     * while the user is on another tab or stays on BindForge (storage.md rule 5; Storage S17, Q4). Any thread.
     */
    public void checkAgainAtNextClick() {
        CheckFlow.checkAgain();
    }

    private void showList(FirstTimeStartup startup, List<InstallationRow> rows) {
        InstallationRegistry registry = new InstallationRegistry(
                GameInstallationProvider.forThisPlatform(PlayerSession.getInstance().getBindingsDir()));
        if (!new InstallationListDialog(parent, registry, rows).showDialog()) {
            finish();
            return;
        }
        background("BindForge-FirstTimeStartupRead", () -> {
            FirstSetupReading reading;
            try {
                reading = startup.read();
            } catch (FirstTimeStartup.NoBindingsYetException e) {
                // WHY: a new player, before the training - nothing of theirs exists yet, so the flag stays unset and
                // the next click offers it again (Alan, 2026-10-25). Told in the setup check's own words.
                log.info("First-time startup waits for the bindings folder: {}", e.getMessage());
                return () -> tell(getText(FirstTimeStartup.NoBindingsYetException.ADVICE_KEY));
            } catch (IOException e) {
                // WHY: a file that is there but cannot be read stops first-time startup, and is named: it could hold the
                // one entry the working copy must not lose.
                log.warn("First-time startup could not read the files", e);
                return () -> tell(getText("bindings.aliasDesigner.firstSetup.readFailed", StringUtls.messageOf(e)));
            } catch (RuntimeException e) {
                // WHY: broad on purpose - a thread boundary. A bug, not an unreadable file, so not blamed on one
                // (review, 2026-10-25).
                log.error("First-time startup stopped while reading the files", e);
                return () -> tell(getText("bindings.firstTimeStartup.stopped", StringUtls.messageOf(e)));
            }
            Map<String, String> names = labelsFor(startup.installations());
            // WHY: worked out here, off the EDT - where it was, a fault in it left first-time startup unavailable for
            // the rest of the run (Krondor's review, 2026-10-27).
            ConfigurationFiles identical = reading.identical() ? FirstSetupFiles.identical(reading) : null;
            return () -> reconcile(startup, reading, identical, names);
        });
    }

    /**
     * The check when the working copy reads (Storage S8a); otherwise the step that says so and offers the newest
     * backup - or, with no backup at all, first-time startup again from the live files (Alan, 2026-10-25, from the S3
     * review). A working copy that is missing while first-time startup is complete counts as one that cannot be read.
     */
    private Runnable workingCopyCheck(FirstTimeStartup startup) {
        try {
            WorkingCopy.stored().read();
        } catch (IOException e) {
            log.error("The working copy could not be read", e);
            String why = e instanceof NoSuchFileException ? getText("bindings.restore.unreadable.missing")
                    : StringUtls.messageOf(e);
            Backup newest = newestBackup();
            if (newest == null) return () -> offerSetUpAgain(startup, why);
            return () -> new RestoreFlow(parent).offerNewest(why, newest, this::finish);
        }
        // WHY: once the working copy reads, the check runs - at the first click in a session only (storage.md rule 5).
        return check.firstClick(this::finish);
    }

    /** No backup to restore the working copy from: first-time startup again, from the live files, if the user agrees. */
    private void offerSetUpAgain(FirstTimeStartup startup, String why) {
        if (!HudConfirmDialog.confirm(parent, getText("bindings.restore.title"),
                getText("bindings.restore.unreadable.noBackup", why),
                getText("bindings.restore.unreadable.setUpAgain"), getText("bindings.restore.notNow"))) {
            finish();
            return;
        }
        background("BindForge-FirstTimeStartupAgain", () -> {
            // WHY: the flag is cleared first, so abandoning the list below leaves first-time startup offered at the next
            // click - as for any first-time startup not finished.
            startup.runAgain();
            List<InstallationRow> rows = startup.installations();
            return () -> showList(startup, rows);
        });
    }

    /** The newest backup of any kind, or {@code null} when there is none or the backup folder cannot be listed. */
    private static Backup newestBackup() {
        try {
            List<Backup> backups = Backups.stored().list();
            return backups.isEmpty() ? null : backups.getFirst();
        } catch (IOException e) {
            log.warn("Could not list the backups to offer one", e);
            return null;
        }
    }

    /**
     * Identical installations ask nothing but the summary; any difference opens the reconcile (rule 2).
     *
     * @param identical the working copy when the installations are identical, or {@code null} when they differ
     */
    private void reconcile(FirstTimeStartup startup, FirstSetupReading reading, ConfigurationFiles identical,
                           Map<String, String> names) {
        Optional<ReconcileWizard.Choice> choice;
        if (identical != null) {
            String summary = identicalSummary(reading, identical, names);
            choice = HudConfirmDialog.confirm(parent, getText("bindings.firstTimeStartup.summary.title"), summary,
                    getText("bindings.firstTimeStartup.summary.create"),
                    getText("button.cancel"))
                    ? Optional.of(ReconcileWizard.Choice.whole(identical))
                    : Optional.empty();
        } else {
            choice = new ReconcileWizard(parent, reading, names, ReconcileWizard.Mode.firstSetup(), null).showDialog();
        }
        if (choice.isEmpty()) {
            finish();
            return;
        }
        ReconcileWizard.Choice chosen = choice.get();
        background("BindForge-FirstTimeStartupWrite", () -> {
            CheckFlow.Report message;
            try {
                // WHY: with no binds file of the user's, CREATE's dialog comes next - the report must not call it done.
                boolean createFollows = !Create.hasBindsFile(chosen.files());
                message = writtenReport(startup.write(chosen.files()), chosen.moved(), chosen.unpluggedInUse(),
                        createFollows);
            } catch (Backups.NothingToBackUpException e) {
                log.warn("First-time startup wrote nothing: there was nothing to back up");
                message = CheckFlow.Report.shown(getText(Backups.NothingToBackUpException.ADVICE_KEY));
            } catch (Edits.RefusedException e) {
                log.info("First-time startup not run: {}", e.getMessage());
                message = CheckFlow.Report.shown(getText(e.messageKey()));
            } catch (IOException e) {
                // WHY: the backup or the working copy's save failed, so nothing was written and the flag is unset. A
                // flag that cannot be set after the write is not thrown: it is in the result (Krondor's review,
                // 2026-10-27).
                log.error("First-time startup stopped before writing the game files", e);
                message = CheckFlow.Report.shown(getText("bindings.firstTimeStartup.result.failed",
                        StringUtls.messageOf(e)));
            } catch (RuntimeException e) {
                // WHY: broad on purpose - a thread boundary. A bug can strike after the working copy was saved, with
                // some live copies written, so nothing is promised either way: the log says what was written.
                log.error("First-time startup stopped part way", e);
                message = CheckFlow.Report.shown(getText("bindings.firstTimeStartup.result.stopped",
                        StringUtls.messageOf(e)));
            }
            CheckFlow.Report told = message;
            return () -> tell(told);
        });
    }

    /**
     * The reconcile on its own, for the first-run setup wizard's controls screen (docs/FIRST_RUN_WIZARD.md, screen 6),
     * which asks its own question and writes through {@link FirstTimeStartup#write} itself. On the EDT; returns once the
     * dialog is closed.
     *
     * @return the files the commander settled on, empty when they closed it
     */
    public static Optional<ConfigurationFiles> reconcileForWizard(Component parent, FirstSetupReading reading,
                                                                 List<InstallationRow> rows) {
        return new ReconcileWizard(parent, reading, labelsFor(rows), ReconcileWizard.Mode.firstSetup(), null)
                .showDialog().map(ReconcileWizard.Choice::files);
    }

    /**
     * The summary when there is nothing to reconcile. Names every installation left out, as {@link ReconcileWizard} does
     * when there is: with a drive unplugged this is the last thing said before the working copy is made without it.
     */
    static String identicalSummary(FirstSetupReading reading, ConfigurationFiles identical, Map<String, String> names) {
        StringBuilder text = new StringBuilder(reading.installations().isEmpty()
                ? getText("bindings.firstTimeStartup.summary.noInstallations")
                : getText("bindings.firstTimeStartup.summary.identical", identical.buttonMaps().size()));
        if (!reading.unreachable().isEmpty()) {
            String skipped = reading.unreachable().stream()
                    .map(row -> names.getOrDefault(String.valueOf(row.id()), row.storefront()))
                    .collect(Collectors.joining(", "));
            text.append("\n\n").append(getText("bindings.aliasDesigner.firstSetup.unreachable", skipped));
        }
        return text.append("\n\n")
                .append(getText("bindings.firstTimeStartup.summary.installations", reading.installations().size()))
                .toString();
    }

    /**
     * The report, per place: <em>"updated 2 of 2"</em>, or which one failed and why (alias-designer.md, step 5) - and a
     * line saying first-time startup will be asked again when its flag could not be set, as RESTORE says it.
     */
    private static String writtenText(Written written, int moved, List<String> unplugged, boolean createFollows) {
        WriteReport report = written.report();
        StringBuilder text = new StringBuilder(successLine(written, createFollows));
        if (moved > 0) text.append('\n').append(getText("bindings.firstTimeStartup.result.moved", moved));
        text.append(placeFailures(report));
        // WHY: the game falls back to keyboard and mouse when a controller the bindings use is missing at launch -
        // the "I lost all my binds" report - so it is said last, where it is read before the game is started.
        if (!unplugged.isEmpty()) {
            text.append("\n\n").append(getText("bindings.reconcile.done.beforePlay", String.join(", ", unplugged)));
        }
        if (written.setUpAskedAgain()) {
            text.append('\n').append(getText("bindings.firstTimeStartup.result.setUpAgain"));
        }
        return text.toString();
    }

    /**
     * The report's first line: the backup, kept forever, and <em>"Updated 2 of 2 installations"</em>. While the user has
     * no binds file of their own it says CREATE comes next, not that first-time startup is complete - it is not, until
     * there is a file to edit (Krondor, 2026-12-03).
     */
    private static String successLine(Written written, boolean createFollows) {
        WriteReport report = written.report();
        return getText(createFollows ? "bindings.firstTimeStartup.result.writtenCreateNext"
                        : "bindings.firstTimeStartup.result.written", written.backup().zip().toString(),
                report.installationsUpdated(), report.installations().size());
    }

    /**
     * {@link #writtenText}, quietable only when it says nothing but its success line with every place updated - a
     * failure, a device moved or first-time startup to be asked again always shows (Alan, 2026-11-14, Storage S21;
     * storage.md rule 3).
     */
    static CheckFlow.Report writtenReport(Written written, int moved, List<String> unplugged) {
        return writtenReport(written, moved, unplugged, false);
    }

    /** @param createFollows the user has no binds file of their own, so CREATE's dialog opens after the report */
    static CheckFlow.Report writtenReport(Written written, int moved, List<String> unplugged, boolean createFollows) {
        return CheckFlow.Report.quietableIfPlain(writtenText(written, moved, unplugged, createFollows),
                successLine(written, createFollows), written.report().complete(),
                QuietableNotice.BINDFORGE_FIRST_TIME_STARTUP_REPORT);
    }

    /**
     * Each place a write did not fully update, one line each - empty when every place took everything. RESTORE reports
     * the same way. <strong>Only the bindings folder is promised to the next APPLY</strong> (Alan, 2026-10-27): an
     * installation a write missed, or one that kept a read-only file, no longer matches the working copy, so APPLY
     * leaves it as it is until the check reconciles it (storage.md, <em>How the files are written</em>; Storage S9).
     */
    static String placeFailures(WriteReport report) {
        StringBuilder text = new StringBuilder();
        if (!report.bindings().updated()) {
            text.append('\n').append(getText("bindings.firstTimeStartup.result.place",
                    getText("bindings.firstTimeStartup.place.bindingsFolder"),
                    String.join("; ", report.bindings().failures())));
            text.append('\n').append(getText("bindings.firstTimeStartup.result.nextApply"));
        }
        return text + installationFailures(report);
    }

    /** Each installation that did not take everything, a line each - the check words the bindings folder its own way. */
    static String installationFailures(WriteReport report) {
        StringBuilder text = new StringBuilder();
        for (WriteReport.Place place : report.installations()) {
            if (place.updated()) continue;
            String name = getText("bindings.firstTimeStartup.place.installation", place.storefront(), place.folder());
            if (place.differs()) {
                text.append('\n').append(getText("bindings.applyBar.result.differs", name));
                continue;
            }
            if (!place.failures().isEmpty()) {
                text.append('\n').append(getText("bindings.firstTimeStartup.result.place", name,
                        String.join("; ", place.failures())));
            }
            // WHY: worded here, in the user's language - it is the one line that tells them what to do (review,
            // 2026-10-25). The failure lines are the system's own words, for support.
            if (!place.keptReadOnly().isEmpty()) {
                text.append('\n').append(getText("bindings.firstTimeStartup.result.keptReadOnly", name,
                        String.join(", ", place.keptReadOnly())));
            }
            text.append('\n').append(getText("bindings.firstTimeStartup.result.leftAsItIs", name));
        }
        return text + otherBindingsFailures(report);
    }

    /**
     * Each other installation's own bindings folder that did not take the write (linux-several-installations.md, rule 5):
     * left alone because it was changed outside BindForge, because there was nothing to compare it with, or because its
     * installation did not take its device files - or failed.
     */
    private static String otherBindingsFailures(WriteReport report) {
        StringBuilder text = new StringBuilder();
        for (WriteReport.Place place : report.otherBindings()) {
            if (place.updated()) continue;
            String name = getText("bindings.firstTimeStartup.place.installation", place.storefront(), place.folder());
            if (place.differs()) {
                text.append('\n').append(getText("bindings.applyBar.result.otherBindingsDiffers", name));
                continue;
            }
            if (place.notWritten() != null) {
                text.append('\n').append(getText(switch (place.notWritten()) {
                    case NOT_COMPARED -> "bindings.applyBar.result.otherBindingsNotCompared";
                    case DEVICE_FILES_NOT_TAKEN -> "bindings.applyBar.result.otherBindingsDeviceFiles";
                }, name));
                continue;
            }
            if (!place.failures().isEmpty()) {
                text.append('\n').append(getText("bindings.firstTimeStartup.result.place", name,
                        String.join("; ", place.failures())));
            }
            if (!place.keptReadOnly().isEmpty()) {
                text.append('\n').append(getText("bindings.firstTimeStartup.result.keptReadOnly", name,
                        String.join(", ", place.keptReadOnly())));
            }
        }
        return text.toString();
    }

    /**
     * What each installation is called in the reconcile, keyed by its id: the storefront alone where it identifies one
     * installation, and the storefront with its folder where it does not - so two Frontier copies read as two different
     * things. <em>Moved here from the Alias Designer's reader, which no longer names installations (Storage S4a).</em>
     */
    static Map<String, String> labelsFor(List<InstallationRow> rows) {
        Map<String, Long> countByStorefront = rows.stream()
                .collect(Collectors.groupingBy(InstallationRow::storefront, Collectors.counting()));
        Map<String, String> labels = new LinkedHashMap<>();
        for (InstallationRow row : rows) {
            boolean storefrontIsEnough = countByStorefront.getOrDefault(row.storefront(), 0L) == 1;
            labels.put(String.valueOf(row.id()), storefrontIsEnough
                    ? row.storefront()
                    : row.storefront() + " (" + row.rootPath() + ")");
        }
        return labels;
    }

    private void tell(String message) {
        FlowSteps.tell(parent, getText("bindings.firstTimeStartup.title"), message, this::finish);
    }

    private void tell(CheckFlow.Report report) {
        FlowSteps.tell(parent, getText("bindings.firstTimeStartup.title"), report, this::finish);
    }

    private void finish() {
        running.set(false);
        afterwards.run();
    }

    private void background(String name, FlowSteps.Step step) {
        FlowSteps.inBackground(name, log, "First-time startup", step,
                reason -> () -> tell(getText("bindings.firstTimeStartup.result.failed", reason)),
                reason -> () -> tell(getText("bindings.firstTimeStartup.stopped", reason)),
                this::finish);
    }
}
