package elite.intel.ui.screen.bindings;

import com.google.common.eventbus.Subscribe;
import elite.intel.bindforge.io.BindingsMonitor;
import elite.intel.bindforge.model.BindingSection;
import elite.intel.bindforge.storage.*;
import elite.intel.db.dao.BindForgeInstallationsDao.InstallationRow;
import elite.intel.eventbus.UiBus;
import elite.intel.session.Status;
import elite.intel.session.VegaControlsHold;
import elite.intel.ui.dialog.HudConfirmDialog;
import elite.intel.ui.dialog.QuietableNotice;
import elite.intel.ui.event.BindForgeEditsChangedEvent;
import elite.intel.ui.event.BindForgeReadOnlyChangedEvent;
import elite.intel.ui.event.VegaControlsWaitEvent;
import elite.intel.ui.theme.AppTheme;
import elite.intel.ui.theme.HudPalette;
import elite.intel.ui.widget.HudFooter;
import elite.intel.util.StringUtls;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.stream.Collectors;

import static elite.intel.ui.i18n.MultiLingualTextProvider.getText;
import static elite.intel.ui.theme.AppTheme.makeButton;
import static elite.intel.ui.theme.AppTheme.makeButtonSubtle;

/**
 * The one APPLY and DISCARD, above BindForge's tabs and beneath Elite-Intel's main tabs (storage.md rule 7;
 * overview.md, <em>APPLY and DISCARD - one pair</em>; Storage S4a). No tab has its own. <strong>Both are lit only when
 * there are edits not applied</strong>, so their state is itself the hint that there is work to apply; default labels
 * alone do not light them.
 * <p>
 * APPLY asks first, with rule 13's warning and, on Linux with several installations, that bindings move only in the
 * one Elite-Intel uses; then checks the preset file, naming the sections it refuses for; then runs the check, warning
 * when the game's binds and preset files or an installation's device files differ ({@link CheckFlow}, Storage S8b,
 * S9b); then backs up, saves the edits on top of what the check settled into the working copy and writes it out
 * ({@link Apply}), and reports per place. DISCARD asks, then throws every edit away; no file is touched.
 * <p>
 * The leave prompt's Apply ({@link LeavePrompt}, storage.md rule 9) is this APPLY, with its confirmation and report,
 * told when it has finished so it can leave once the edits are gone.
 * <p>
 * <strong>CREATE is a dialog, not a button</strong> (storage.md rule 16; Krondor, 2026-12-03): while the working copy
 * holds no binds file of the user's and no CREATE waits for APPLY, {@link #offerCreateIfNeeded} opens it - at the end of
 * the BindForge click's questions, and after DISCARD. A button the user had to find left a new player before greyed
 * tabs with no idea why. Cancelled, it is offered again at the next click. Whether the user has a file is worked out
 * off the EDT, from the edits, and handed to {@link #onCreateState} so BindForge's tabs can follow.
 * <p>
 * <strong>While BindForge is read only</strong> - an installation missing ({@link ReadOnlyMode}; storage.md, <em>An
 * installation missing - read only</em>; Storage S14a) - there are no edits, so the bar's left side names every missing
 * installation and the ways out, in warning colour, and <strong>OVERRIDE</strong> takes the place of DISCARD and APPLY.
 * CREATE is not shown. The bar is above the tabs, not an editor, so it may name installations (principle 12).
 * <p>
 * <strong>The User Configuration Folder sits left of DISCARD and APPLY</strong> ({@link BindingsFolderField}; Alan,
 * 2026-11-08), shown whatever the mode: it is the folder every tab's binds files come from. <strong>Playing:</strong>, the
 * installation being played, sits left of it when there are two or more to play ({@link PlayedInstallationField};
 * linux-several-installations.md, rule 4).
 */
public final class ApplyBar extends JPanel {

    private static final Logger log = LogManager.getLogger(ApplyBar.class);

    private final JButton apply = makeButton(getText("bindings.applyBar.apply"));
    private final JButton discard = makeButtonSubtle(getText("bindings.applyBar.discard"));
    /** Where the wait's tooltip wraps. */
    private static final int TOOLTIP_WRAP_PX = 420;
    private final JLabel status = AppTheme.hudReadoutValue(" ", HudPalette.HUD_COLOR_ROLE_WARNING);
    private final JButton override = makeButton(getText("bindings.readOnly.override"));
    private final RefreshCoalescer createRefresh = new RefreshCoalescer();
    private Create.State createState = Create.State.NOT_SET_UP;
    /** CREATE's dialog, or the reads before and after it, is under way. EDT only. */
    private boolean creating;
    private Consumer<Create.State> createListener = state -> {
    };
    /** Run on the EDT once CREATE has made its file - an edit not applied. */
    private Runnable created = () -> {
    };

    /**
     * @param played         the installation being played, placed left of the User Configuration Folder - shown only
     *                       with two or more to play (linux-several-installations.md, rule 4)
     * @param bindingsFolder the User Configuration Folder's row, placed left of DISCARD and APPLY
     */
    public ApplyBar(PlayedInstallationField played, BindingsFolderField bindingsFolder) {
        super(new BorderLayout());
        setOpaque(false);
        apply.addActionListener(e -> apply(() -> {
        }));
        discard.addActionListener(e -> discard());
        override.addActionListener(e -> override());
        override.setVisible(false);
        JPanel leading = new JPanel(new FlowLayout(FlowLayout.LEFT, HudPalette.HUD_GAP, 0));
        leading.setOpaque(false);
        leading.add(status);
        add(HudFooter.build(false, null, leading, List.of(), List.of(played, bindingsFolder, discard, apply, override)),
                BorderLayout.CENTER);
        refresh();
        UiBus.register(this);
    }

    /** Tells {@code then}, on the EDT, each time CREATE has made its file - so BindForge can show it. */
    public void onCreated(Runnable then) {
        created = then;
    }

    /**
     * Tells {@code listener} whether the user has a binds file now and whenever it changes - whether the editor tabs are
     * usable. On the EDT.
     */
    public void onCreateState(Consumer<Create.State> listener) {
        createListener = listener;
        listener.accept(createState);
        refreshCreate();
    }

    /**
     * Works out again whether the user has a binds file, off the EDT - the working copy may be read from disk. Before
     * first-time startup, or while the working copy cannot be read, CREATE is not offered: first-time startup and
     * RESTORE come first.
     */
    public void refreshCreate() {
        if (!createRefresh.tryStart()) return;
        Thread.ofPlatform().name("BindForge-CreateState").start(() -> {
            Create.State found = createState();
            SwingUtilities.invokeLater(() -> showCreate(found));
            if (createRefresh.finish()) refreshCreate();
        });
    }

    /**
     * Opens CREATE's dialog when it is needed: the working copy holds no binds file of the user's, none waits for APPLY,
     * BindForge is not read only and no write is running. Called after the BindForge click's other questions, so it
     * never opens over them, and after DISCARD. On the EDT; the read off it.
     */
    public void offerCreateIfNeeded() {
        if (creating) return;
        creating = true;
        Thread.ofPlatform().name("BindForge-CreateOffer").start(() -> {
            Create.State found = createState();
            SwingUtilities.invokeLater(() -> {
                showCreate(found);
                if (isShowing() && needsCreate(found, ReadOnlyMode.stored().activeIfKnown(),
                        Edits.stored().writing())) {
                    create();
                } else {
                    creating = false;
                }
            });
        });
    }

    /** Whether CREATE's dialog is to open: no binds file of the user's, none pending, not read only, no write running. */
    static boolean needsCreate(Create.State state, boolean readOnly, boolean writing) {
        return state.offered() && !state.editors() && !readOnly && !writing;
    }

    /** Off the EDT: whether the user has a binds file, applied or waiting for APPLY. */
    private static Create.State createState() {
        // WHY here: off the EDT, so the first ask in a run - which reads the stored list and the disk - never holds the
        // screen.
        ReadOnlyMode.stored().workOut();
        try {
            return Create.State.of(Edits.stored().snapshot());
        } catch (IOException e) {
            // WHY: no working copy yet, or one that cannot be read - the tab click offers first-time startup or RESTORE
            // for those, and CREATE would be an edit on nothing.
            log.debug("CREATE not offered: the working copy could not be read: {}", e.getMessage());
            return Create.State.NOT_SET_UP;
        } catch (RuntimeException e) {
            // WHY: broad on purpose - a thread boundary; the tabs must not stay without an answer.
            log.error("Could not work out whether to offer CREATE", e);
            return Create.State.NOT_SET_UP;
        }
    }

    private void showCreate(Create.State state) {
        createState = state;
        createListener.accept(state);
    }

    public void dispose() {
        UiBus.unregister(this);
    }

    @Subscribe
    public void onEditsChanged(BindForgeEditsChangedEvent event) {
        SwingUtilities.invokeLater(this::refresh);
        refreshCreate();
    }

    /** VEGA's services are held for its controls, or started: the bar says so while nothing else is on it. */
    @Subscribe
    public void onVegaControlsWait(VegaControlsWaitEvent event) {
        SwingUtilities.invokeLater(this::refresh);
    }

    @Subscribe
    public void onReadOnlyChanged(BindForgeReadOnlyChangedEvent event) {
        SwingUtilities.invokeLater(() -> {
            refresh();
            showCreate(createState);
        });
    }

    /**
     * Lit when there are edits not applied and no write is running; the read-only message and OVERRIDE instead while
     * BindForge is read only. On the EDT; reads nothing from disk.
     */
    private void refresh() {
        boolean readOnly = ReadOnlyMode.stored().activeIfKnown();
        override.setVisible(readOnly);
        apply.setVisible(!readOnly);
        discard.setVisible(!readOnly);
        if (readOnly) {
            String message = readOnlyText(ReadOnlyMode.stored().missingIfKnown());
            status.setText(message);
            // WHY: the line may be cut short on a narrow window - the tooltip carries all of it.
            status.setToolTipText(message);
            return;
        }
        Edits edits = Edits.stored();
        boolean writing = edits.writing();
        boolean lit = edits.hasEdits() && !writing;
        apply.setEnabled(lit);
        discard.setEnabled(lit);
        // WHY: a dimmed button that answers nothing says why, rather than leaving the user pressing it again.
        apply.setToolTipText(lit ? null : getText("bindings.applyBar.nothing"));
        // WHY the wait last: edits and a write say what to do next; with neither, the bar says why VEGA is silent.
        boolean waits = !writing && !lit && VegaControlsHold.shared().holding();
        status.setText(writing ? getText("bindings.applyBar.writing")
                : lit ? getText("bindings.applyBar.pending")
                : waits ? getText("bindings.applyBar.vegaWaits") : " ");
        // WHY: the line may be cut short on a narrow window, and the way out of the wait - starting by hand, knowing
        // what will fail - is too long for the bar (Krondor, 2026-12-18).
        status.setToolTipText(waits ? wrapped(getText("bindings.applyBar.vegaWaits.tooltip")) : null);
    }

    /** A tooltip too long for one line, wrapped. The text is the bundle's, with no markup in it. */
    private static String wrapped(String text) {
        return "<html><div style='width:" + TOOLTIP_WRAP_PX + "px'>" + text + "</div></html>";
    }

    /** The bar's read-only line, naming every missing installation and the ways out. */
    static String readOnlyText(List<InstallationRow> missing) {
        String installations = missing.stream()
                .map(row -> getText("bindings.firstTimeStartup.place.installation", row.storefront(), row.rootPath()))
                .collect(Collectors.joining(", "));
        return getText("bindings.readOnly.bar", installations);
    }

    /**
     * OVERRIDE: asks first, then turns editing on until Elite-Intel closes (storage.md, <em>An installation missing -
     * read only</em>). A missing installation that comes back is compared and reconciled at the next start (rule 1).
     */
    private void override() {
        if (!HudConfirmDialog.confirm(this, getText("bindings.readOnly.override.title"),
                getText("bindings.readOnly.override.confirm"), getText("bindings.readOnly.override"),
                getText("button.cancel"))) {
            return;
        }
        // WHY no follow-up here: the BindForge tab hears read only end, whether by OVERRIDE or Remove, and offers what
        // it held back (Storage S14c).
        ReadOnlyMode.stored().override();
    }

    /** The leave prompt, asking over {@code parent}, whose Apply is this bar's APPLY. */
    public LeavePrompt leavePrompt(Component parent) {
        String title = getText("bindings.leave.title");
        return new LeavePrompt(LeavePrompt.EditsState.of(Edits.stored()),
                () -> switch (HudConfirmDialog.showWithoutDefault(parent, title, getText("bindings.leave.message"),
                        getText("bindings.applyBar.apply"), getText("bindings.applyBar.discard"),
                        getText("bindings.leave.goBack"))) {
                    case PRIMARY -> LeavePrompt.Choice.APPLY;
                    case EXTRA -> LeavePrompt.Choice.DISCARD;
                    case DISMISS -> LeavePrompt.Choice.GO_BACK;
                },
                this::apply,
                () -> HudConfirmDialog.info(parent, title, getText("bindings.writeRunning"), getText("button.close")));
    }

    /**
     * APPLY: the confirmation, then the write on its own thread, then the report.
     *
     * @param finished run on the EDT once it is over - the confirmation cancelled, or the report closed - whether or
     *                 not anything was written
     */
    void apply(Runnable finished) {
        if (!Edits.stored().hasEdits()) {
            finished.run();
            return;
        }
        String question = getText("bindings.applyBar.confirm");
        String title = getText("bindings.applyBar.title");
        // WHY: quieted, APPLY writes on the press - the user ticked the box under it (Alan, 2026-11-14, Storage S21;
        // storage.md rule 13).
        if (!HudConfirmDialog.confirmQuietable(this, QuietableNotice.BINDFORGE_APPLY_CONFIRM, title, question,
                getText("bindings.applyBar.apply"), getText("button.cancel"))) {
            finished.run();
            return;
        }
        write(finished);
    }

    /**
     * APPLY without its confirmation, for a question that was the user asking to write (principle 4) - the split preset
     * file's YES (Storage S13f). The check, the backup, the write and the report are APPLY's own. On the EDT.
     *
     * @param finished as {@link #apply}
     */
    void applyAsked(Runnable finished) {
        if (!Edits.stored().hasEdits()) {
            finished.run();
            return;
        }
        write(finished);
    }

    /** APPLY once the user has asked: the check, then the write on its own thread, then the report. On the EDT. */
    private void write(Runnable finished) {
        String title = getText("bindings.applyBar.title");
        apply.setEnabled(false);
        discard.setEnabled(false);
        Apply applying = Apply.stored(AliasDesignerReader::defaultLabels);
        ApplyWriting writing = new ApplyWriting(applying);
        CheckFlow check = new CheckFlow(this, writing, true);
        Runnable done = () -> {
            refresh();
            finished.run();
        };
        // WHY: the check runs after the confirmation - rule 7's order (Alan, 2026-10-30, Storage S8b) - and before
        // anything is backed up. With nothing to ask it writes straight away; otherwise the warning comes first.
        // A failure here is the write's (the check's own read is caught inside): nothing promised for a bug, which can
        // strike after some live copies were written - the log says what was (review, 2026-10-27).
        FlowSteps.inBackground("BindForge-Apply", log, "APPLY", () -> {
            BindingsCheck.Found found;
            try {
                found = applying.check();
            } catch (PresetRefusedException e) {
                log.warn("APPLY refused: {}", e.getMessage());
                return () -> FlowSteps.tell(this, title, presetRefusedText(e), done);
            } catch (IOException e) {
                // WHY: a file the check cannot read could hold the user's work, so nothing is written over it unseen
                // (Alan, 2026-10-30, Storage S8b). The edits are still on screen.
                log.warn("APPLY stopped: the check could not read the control files", e);
                return () -> FlowSteps.tell(this, title,
                        getText("bindings.applyBar.checkFailed", StringUtls.messageOf(e)), done);
            }
            return check.atApply(found, done);
        }, reason -> () -> FlowSteps.tell(this, title, writing.failed(reason), done),
                reason -> () -> FlowSteps.tell(this, title, writing.stopped(reason), done), done);
    }

    /** APPLY's write, once the check has what the user settled on. Off the EDT. */
    private record ApplyWriting(Apply applying) implements CheckFlow.Writing {
        @Override
        public String title() {
            return getText("bindings.applyBar.title");
        }

        @Override
        public CheckFlow.Report write(BindingsCheck.Found found, Map<String, BindingsComparison.Side> answers,
                                      DeviceCheck.Answer devices) throws IOException {
            try {
                Written written = applying.apply(found, answers, devices);
                StringBuilder report = new StringBuilder(reportText(written));
                report.append(CheckFlow.newerReport(found));
                devices.moves().forEach((from, to) -> report.append('\n')
                        .append(getText("bindings.aliasDesigner.firstSetup.summary.moves", from, to)));
                report.append(gameRunningLine(Status.getInstance().getStatus().getFlags()));
                return report(written, report.toString());
            } catch (Backups.NothingToBackUpException e) {
                log.warn("APPLY wrote nothing: there was nothing to back up");
                return CheckFlow.Report.shown(getText(Backups.NothingToBackUpException.ADVICE_KEY));
            } catch (Edits.RefusedException e) {
                // WHY: refused - another write running, or read only - nothing was written, and the edits are still on
                // screen.
                log.info("APPLY not run: {}", e.getMessage());
                return CheckFlow.Report.shown(getText(e.messageKey()));
            } catch (PresetRefusedException e) {
                // WHY: refused before anything was backed up or written - a line naming nothing real fails silently in
                // the game (preset-editor.md, What APPLY checks and writes for the preset file). Checked again on the
                // set written, since a merge can take the game's preset line.
                log.warn("APPLY refused: {}", e.getMessage());
                return CheckFlow.Report.shown(presetRefusedText(e));
            }
        }

        /**
         * Each of these stops before any live copy is written - the game's files or the working copy unreadable, a
         * merge, the backup or the working copy's save failed - so the edits are still on screen.
         */
        @Override
        public String failed(String reason) {
            return getText("bindings.applyBar.failed", reason);
        }

        @Override
        public String stopped(String reason) {
            return getText("bindings.applyBar.stopped", reason);
        }
    }

    /**
     * Why APPLY refused the preset file. With an installation that could not be reached, that is named instead of
     * blaming the preset file alone - its factory binds files may be what a line names (Storage S6R, 2026-10-29).
     */
    static String presetRefusedText(PresetRefusedException refused) {
        if (refused.unreachable().isEmpty()) {
            return getText("bindings.applyBar.presetRefused", sectionNames(refused.sections()));
        }
        String installations = refused.unreachable().stream()
                .map(row -> getText("bindings.firstTimeStartup.place.installation", row.storefront(), row.rootPath()))
                .collect(Collectors.joining(", "));
        return getText("bindings.applyBar.presetUnreachable", installations, sectionNames(refused.sections()));
    }

    /** The sections in the user's language, in the file's order - <em>"Ship controls, SRV controls"</em>. */
    static String sectionNames(List<BindingSection> sections) {
        return sections.stream().map(section -> getText(section.getLabelKey())).collect(Collectors.joining(", "));
    }

    /** <em>"Updated 2 of 3"</em>, the backup, and each place that did not take everything (storage.md rule 8). */
    static String reportText(Written written) {
        return successLine(written) + FirstTimeStartupFlow.placeFailures(written.report())
                + CheckFlow.keptReadOnly(written) + CheckFlow.leftoversReport(written);
    }

    /**
     * The line telling the commander to open and close the game's controls screen, when the game is running - empty
     * when it is not.
     * <p>
     * WHY: a running game keeps the controls it loaded until its controls screen is opened and closed; it needs no
     * restart. Without this line VEGA presses chords the game does not know yet, and nothing says why (support bundle
     * 56GBT9, 2026-11-30). Being an extra line, it also keeps a quieted report showing.
     *
     * @param flags Status.json's {@code Flags} - 0 at the main menu or with the game closed
     */
    static String gameRunningLine(long flags) {
        return flags == 0 ? "" : "\n" + getText("bindings.applyBar.result.gameRunning");
    }

    /** The report's first line: the backup, and <em>"Installations updated: 2 of 3"</em>. */
    private static String successLine(Written written) {
        WriteReport report = written.report();
        return getText("bindings.applyBar.result", written.backup().zip().toString(), report.installationsUpdated(),
                report.installations().size());
    }

    /**
     * APPLY's report, quietable only when it says nothing but its success line with every place updated - a failure, a
     * file moved, a newer version or a moved device always shows (Alan, 2026-11-14, Storage S21; storage.md rule 13).
     *
     * @param text the whole report, as {@link #reportText} and whatever followed it made it
     */
    static CheckFlow.Report report(Written written, String text) {
        return CheckFlow.Report.quietableIfPlain(text, successLine(written), written.report().complete(),
                QuietableNotice.BINDFORGE_APPLY_REPORT);
    }

    /**
     * CREATE: the factory files offered, read off the EDT; the two questions; then the new file and the four preset lines
     * made one edit not applied (storage.md rule 16). Nothing is written to a file. Cancelled, the tabs stay greyed
     * until the next BindForge click offers it again; File Manager stays usable, so a returning player can RESTORE.
     */
    private void create() {
        String title = getText("bindings.create.title");
        Runnable done = () -> creating = false;
        FlowSteps.inBackground("BindForge-Create", log, "CREATE", () -> {
            Create.Choices choices = Create.choices();
            if (choices.factories().isEmpty()) {
                log.warn("CREATE: no factory binds file found; {} installation(s) not reachable",
                        choices.unreachable().size());
                return () -> FlowSteps.tell(this, title, getText("bindings.create.noFactory"), done);
            }
            return () -> new CreateDialog(this, choices).showDialog().ifPresentOrElse(
                    answer -> made(answer, title, done), done);
        }, reason -> () -> FlowSteps.tell(this, title, getText("bindings.create.failed", reason), done),
                reason -> () -> FlowSteps.tell(this, title, getText("bindings.change.stopped", reason), done), done);
    }

    /** The user's answer made an edit: the factory file read and changed off the EDT. */
    private void made(CreateDialog.Answer answer, String title, Runnable done) {
        FlowSteps.inBackground("BindForge-Create", log, "CREATE", () -> {
            byte[] factory = Create.read(answer.factory());
            int[] notAssigned = {0};
            try {
                // WHY filled: a new player's first file comes with VEGA's controls on free keys, so APPLY is the only
                // step left before VEGA can drive the game (Krondor, 2026-12-03).
                Edits.stored().change((current, applied) -> {
                    VegaControlsSetUp.Filled filled = Create.createFilled(current, applied, answer.name(), factory,
                            BindingsMonitor.requiredControls());
                    notAssigned[0] = filled.notAssigned();
                    return filled.files();
                });
            } catch (Edits.RefusedException e) {
                log.info("CREATE not made: {}", e.getMessage());
                return () -> FlowSteps.tell(this, title, getText(e.messageKey()), done);
            }
            log.info("CREATE: {} from {} with VEGA's controls filled ({} left), an edit not applied", answer.name(),
                    answer.factory().file(), notAssigned[0]);
            int left = notAssigned[0];
            return () -> {
                done.run();
                created.run();
                if (left > 0) {
                    FlowSteps.tell(this, title, getText("bindings.create.someLeft",
                            getText("bindings.tab.bindingProfile")), FlowSteps.NOTHING);
                }
            };
        }, reason -> () -> FlowSteps.tell(this, title, getText("bindings.create.failed", reason), done),
                reason -> () -> FlowSteps.tell(this, title, getText("bindings.change.stopped", reason), done), done);
    }

    private void discard() {
        if (!Edits.stored().hasEdits()) return;
        if (!HudConfirmDialog.confirm(this, getText("bindings.applyBar.discard.title"),
                getText("bindings.applyBar.discard.confirm"), getText("bindings.applyBar.discard"),
                getText("button.cancel"))) {
            return;
        }
        try {
            Edits.stored().discard();
            // WHY: a discarded CREATE leaves the user with no binds file again, and no other way to make one.
            offerCreateIfNeeded();
        } catch (Edits.WriteRunningException e) {
            // WHY: an APPLY started while the question was open, and is writing these edits - once it has, there is
            // nothing left to throw away. The bar shows it running.
            log.info("DISCARD not done: {}", e.getMessage());
            refresh();
        }
    }
}
