package elite.intel.ui.firstrun;

import elite.intel.bindforge.io.BindingsMonitor;
import elite.intel.bindforge.storage.Apply;
import elite.intel.bindforge.storage.Backups;
import elite.intel.bindforge.storage.ConfigurationFiles;
import elite.intel.bindforge.storage.Edits;
import elite.intel.bindforge.storage.FirstSetupFiles;
import elite.intel.bindforge.storage.FirstSetupReading;
import elite.intel.bindforge.storage.FirstTimeStartup;
import elite.intel.bindforge.storage.ReadOnlyMode;
import elite.intel.bindforge.storage.VegaControlsSetUp;
import elite.intel.bindforge.storage.VegaControlsSetUp.Situation;
import elite.intel.bindforge.storage.Written;
import elite.intel.ui.screen.bindings.FirstTimeStartupFlow;
import elite.intel.ui.theme.AppTheme;
import elite.intel.util.StringUtls;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javax.swing.*;
import java.io.IOException;
import java.nio.file.Files;
import java.util.Map;
import java.util.Optional;

import static elite.intel.ui.i18n.MultiLingualTextProvider.getText;

/**
 * Screen 6 (docs/FIRST_RUN_WIZARD.md): the controls VEGA presses. BindForge's first-time startup by a second door:
 * the same read, the same reconcile when the installations differ, and the same write - backup first - with the edit
 * {@link VegaControlsSetUp} makes in between. Nothing is written until the commander presses <em>Add them</em>; <em>I'll
 * do it myself later</em> writes nothing, and the BindForge tab offers first-time startup at its next click, as today.
 */
final class ControlsPage extends JPanel implements FirstRunPage {

    private static final Logger log = LogManager.getLogger(ControlsPage.class);

    /** Where the screen is. */
    private enum State {
        LOOKING,
        /** Every control VEGA presses is bound in their own preset. */
        READY,
        /** BindForge's first-time startup ran already, from this screen or the BindForge tab. */
        ALREADY,
        /** Add them, or later. */
        QUESTION,
        WORKING,
        DONE,
        /** Read only, a preset file the screen cannot follow, or a failure: the BindForge tab, later. */
        ELSEWHERE
    }

    private final Wizard wizard;
    private final FirstTimeStartup startup = FirstTimeStartup.stored();
    private State state = State.LOOKING;
    private Situation situation;
    private FirstSetupReading reading;
    private String problem;
    private VegaControlsSetUp.Prepared prepared;
    private Written written;

    ControlsPage(Wizard wizard) {
        this.wizard = wizard;
        PageParts.stack(this);
        showState();
        PageParts.inBackground("wizard-controls-look", this::look, look -> {
            state = look;
            showState();
            wizard.completionChanged();
        });
    }

    @Override
    public boolean complete() {
        return switch (state) {
            case LOOKING, QUESTION, WORKING -> false;
            case READY, ALREADY, DONE, ELSEWHERE -> true;
        };
    }

    // ------------------------------------------------------------------ looking

    /** Off the EDT. Reads the files - writing nothing - and works out the question. */
    private State look() {
        try {
            if (ReadOnlyMode.stored().active()) return State.ELSEWHERE;
            if (!startup.needed()) return State.ALREADY;
            reading = startup.read();
            ConfigurationFiles bindsFolder = new ConfigurationFiles(reading.bindings(), null, Map.of());
            situation = VegaControlsSetUp.assess(bindsFolder, Apply.offered(bindsFolder).list(),
                    BindingsMonitor.requiredControls());
            return switch (situation) {
                case READY -> State.READY;
                case MISSING_IN_OWN, STOCK -> State.QUESTION;
                case UNKNOWN -> State.ELSEWHERE;
                case UNFIXABLE_IN_OWN -> {
                    problem = getText("wizard.controls.unfixable", getText("tab.bindings"));
                    yield State.ELSEWHERE;
                }
            };
        } catch (IOException e) {
            // WHY: a file that cannot be read stops first-time startup in the BindForge tab too, and is named there.
            log.warn("First-run wizard could not read the controls", e);
            problem = StringUtls.messageOf(e);
            return State.ELSEWHERE;
        } catch (RuntimeException e) {
            // WHY broad: a thread boundary. The controls are BindForge's to set up later; the wizard carries on.
            log.error("First-run wizard stopped while reading the controls", e);
            problem = StringUtls.messageOf(e);
            return State.ELSEWHERE;
        }
    }

    // ------------------------------------------------------------------ showing

    private void showState() {
        removeAll();
        switch (state) {
            case LOOKING -> add(PageParts.text(getText("wizard.controls.looking")));
            case READY -> ticked(getText("wizard.controls.ready"));
            case ALREADY -> ticked(getText("wizard.controls.already"));
            case QUESTION -> showQuestion();
            case WORKING -> {
                add(PageParts.heading(getText("wizard.controls.missing.title")));
                add(PageParts.gap());
                add(PageParts.text(getText("wizard.controls.working")));
            }
            case DONE -> showDone();
            case ELSEWHERE -> {
                add(PageParts.heading(getText("wizard.controls.title")));
                add(PageParts.gap());
                if (problem != null) add(PageParts.note(problem));
                add(PageParts.text(getText("wizard.controls.elsewhere", getText("tab.bindings"))));
            }
        }
        revalidate();
        repaint();
    }

    private void ticked(String line) {
        add(PageParts.heading(getText("wizard.controls.title")));
        add(PageParts.gap());
        add(PageParts.tick(line));
    }

    private void showQuestion() {
        add(PageParts.heading(getText("wizard.controls.missing.title")));
        add(PageParts.gap());
        add(PageParts.text(getText(situation == Situation.STOCK ? "wizard.controls.stock.text"
                : "wizard.controls.own.text")));
        add(PageParts.gap());
        JButton addThem = AppTheme.makeButton(getText("wizard.controls.add"));
        addThem.addActionListener(e -> addThem());
        JButton later = AppTheme.makeButtonSubtle(getText("wizard.controls.later"));
        later.addActionListener(e -> wizard.next());
        add(PageParts.row(addThem, later));
        add(PageParts.gap());
        add(PageParts.note(getText("wizard.controls.laterNote", getText("tab.bindings"))));
    }

    private void showDone() {
        add(PageParts.heading(getText("wizard.controls.title")));
        add(PageParts.gap());
        add(PageParts.tick(getText("wizard.controls.done")));
        add(PageParts.gap());
        add(PageParts.text(getText("wizard.controls.restartGame")));
        if (prepared.notAssigned() > 0) {
            add(PageParts.gap());
            add(PageParts.note(getText("wizard.controls.someLeft", getText("tab.bindings"))));
        }
        if (!written.report().complete()) {
            add(PageParts.gap());
            add(PageParts.note(getText("wizard.controls.notEverywhere", getText("tab.bindings"))));
        }
    }

    // ------------------------------------------------------------------ adding

    private void addThem() {
        state = State.WORKING;
        showState();
        wizard.completionChanged();
        // WHY off the EDT: the identical installations' files are worked out from what was read, which can be large.
        PageParts.inBackground("wizard-controls-files",
                () -> reading.identical() ? FirstSetupFiles.identical(reading) : null, this::filesSettled);
    }

    /** On the EDT: the identical set, or {@code null} when the installations differ and the reconcile settles it. */
    private void filesSettled(ConfigurationFiles identical) {
        Optional<ConfigurationFiles> files = identical != null ? Optional.of(identical)
                : FirstTimeStartupFlow.reconcileForWizard(this, reading, startup.installations());
        if (files.isEmpty()) {
            state = State.QUESTION;
            showState();
            wizard.completionChanged();
            return;
        }
        PageParts.inBackground("wizard-controls-write", () -> write(files.get()), done -> {
            state = done;
            showState();
            wizard.completionChanged();
        });
    }

    /** Off the EDT: the edit, then first-time startup's write - the backup first. */
    private State write(ConfigurationFiles files) {
        try {
            prepared = VegaControlsSetUp.prepare(files, Apply.offered(files).list(), BindingsMonitor.requiredControls(),
                    Files::readAllBytes);
            written = startup.write(prepared.files());
            return State.DONE;
        } catch (Backups.NothingToBackUpException e) {
            log.warn("First-run wizard wrote no controls: there was nothing to back up");
            problem = getText(Backups.NothingToBackUpException.ADVICE_KEY);
        } catch (Edits.RefusedException e) {
            log.info("First-run wizard wrote no controls: {}", e.getMessage());
            problem = getText(e.messageKey());
        } catch (IOException e) {
            // WHY: the backup or the working copy's save failed, so nothing was written and the flag is unset.
            log.error("First-run wizard stopped before writing the controls", e);
            problem = getText("bindings.firstTimeStartup.result.failed", StringUtls.messageOf(e));
        } catch (RuntimeException e) {
            // WHY broad: a thread boundary. The log says what was written; the BindForge tab's check finds the rest.
            log.error("First-run wizard stopped part way through writing the controls", e);
            problem = getText("bindings.firstTimeStartup.result.stopped", StringUtls.messageOf(e));
        }
        return State.ELSEWHERE;
    }
}
