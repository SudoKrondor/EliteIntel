package elite.intel.bindforge.storage;

import elite.intel.bindforge.io.BindingSaveResult;
import elite.intel.bindforge.io.BindingsWriter;
import elite.intel.bindforge.io.KeyBindingsParser;
import elite.intel.bindforge.io.KeyboardBindingEdit;
import elite.intel.bindforge.io.StartPresetSections;
import elite.intel.bindforge.model.GameKeyboardLayout;
import elite.intel.bindforge.preseteditor.BindNameEntry;
import elite.intel.bindforge.preseteditor.BindNameList;
import elite.intel.bindforge.preseteditor.BindsFileOrigin;
import elite.intel.bindforge.rules.BindingConflictScanner;
import elite.intel.bindforge.rules.MissingBindingAutoAssigner;
import elite.intel.bindforge.rules.VegaControls;
import elite.intel.bindforge.rules.VegaControlsReadiness;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;

/**
 * The first-run setup wizard's controls screen (docs/FIRST_RUN_WIZARD.md, screen 6): whether the binds files the
 * preset file's lines name hold every control VEGA presses, and the edit that makes them - made in memory, on the set
 * {@link FirstTimeStartup#read} read, and written by {@link FirstTimeStartup#write}, the one write path.
 * <p>
 * <strong>A line on one of Frontier's stock presets is moved to a copy of it</strong>, named {@value #COPY_NAME} - the
 * name the game shows in Options → Controls - since a stock file is the game's and is never written. A line on a
 * binds file of the player's, whatever it is called, keeps it. <strong>No existing binding is changed</strong>:
 * {@link MissingBindingAutoAssigner} only fills controls that are unbound, on free keys, keeping the game-menu key
 * out with every modifier - read from the file it fills, the copy included.
 * <p>
 * Pure, but for reading a stock file through the {@link FactoryReader} given.
 */
public final class VegaControlsSetUp {

    /** The name of the copy of a stock preset. */
    public static final String COPY_NAME = "Elite-Intel";

    /** What the screen asks. */
    public enum Situation {
        /** Every line is on a binds file of the player's, and every control VEGA presses is bound in it. */
        READY,
        /**
         * Every line is on a binds file of the player's, and some control VEGA presses is not bound, or is on a chord in
         * a blocking conflict with an empty slot to give it a clean one.
         */
        MISSING_IN_OWN,
        /**
         * Every line is on a binds file of the player's, and a control VEGA presses is unbound or on a chord in a
         * blocking conflict, with no free slot or key to fix it: left to the BindForge tab, since only the player may
         * move a binding.
         */
        UNFIXABLE_IN_OWN,
        /** A line is on a stock preset. */
        STOCK,
        /** No preset file, or a line naming no binds file there is: left to the BindForge tab. */
        UNKNOWN
    }

    /**
     * The set to write.
     *
     * @param copies      the files made from stock presets, by file name
     * @param assigned    how many controls were given a key
     * @param notAssigned how many essential controls VEGA presses are still unbound or blocked - no free key, or no slot
     */
    public record Prepared(ConfigurationFiles files, List<String> copies, int assigned, int notAssigned) {
        public Prepared {
            copies = List.copyOf(copies);
        }
    }

    /** Reads a stock binds file. */
    @FunctionalInterface
    public interface FactoryReader {
        byte[] read(Path file) throws IOException;
    }

    private static final MissingBindingAutoAssigner ASSIGNER = new MissingBindingAutoAssigner();
    private static final BindingsWriter WRITER = new BindingsWriter();

    private VegaControlsSetUp() {
    }

    /**
     * What the screen asks for {@code files}.
     *
     * @param names    the BindNames the lines can hold - {@code Apply.offered(files)}
     * @param controls the controls VEGA presses
     * @throws IOException if a binds file a line names cannot be read
     */
    public static Situation assess(ConfigurationFiles files, BindNameList names, VegaControls controls)
            throws IOException {
        Optional<StartPresetSections> sections = PresetEdits.sections(files);
        if (sections.isEmpty()) return Situation.UNKNOWN;
        Set<String> targets = new LinkedHashSet<>();
        for (String bindName : lines(sections.get())) {
            Optional<BindNameEntry> entry = bindName.isEmpty() ? Optional.empty() : names.find(bindName);
            if (entry.isEmpty()) return Situation.UNKNOWN;
            if (entry.get().origin() == BindsFileOrigin.FACTORY) return Situation.STOCK;
            targets.add(fileNameOf(entry.get()));
        }
        boolean unfixable = false;
        for (String target : targets) {
            // WHY completed first: a control the file does not hold at all is added by Add them, then given a key - a
            // plan on the file as it is would not see it, and call a file Add them can fix unfixable.
            byte[] completed = withVegaControls(files, target, controls.required()).bindings().get(target);
            // WHY essential: a fire trigger with no key leaves only the honk off, so a file whose only gap is one is
            // ready, not a question. Add them, asked for another control, still fills the triggers too (Krondor,
            // 2026-12-19).
            if (!plan(completed, controls.essential()).edits().isEmpty()) return Situation.MISSING_IN_OWN;
            unfixable |= !readiness(completed, controls).ready();
        }
        return unfixable ? Situation.UNFIXABLE_IN_OWN : Situation.READY;
    }

    /**
     * The set with every stock preset a line names copied and the line moved to the copy, and every control VEGA
     * presses that is unbound given a free key in each binds file a line names.
     *
     * @throws IllegalArgumentException if {@link #assess} would say {@link Situation#UNKNOWN}
     * @throws IOException              if a stock file cannot be read, or a binds file has no {@code <Root>}
     */
    public static Prepared prepare(ConfigurationFiles files, BindNameList names, VegaControls controls,
                                   FactoryReader reader) throws IOException {
        StartPresetSections sections = PresetEdits.sections(files)
                .orElseThrow(() -> new IllegalArgumentException("the set holds no preset file"));
        List<String> lines = lines(sections);
        Map<String, BindNameEntry> stock = new LinkedHashMap<>();
        for (String bindName : lines) {
            BindNameEntry entry = (bindName.isEmpty() ? Optional.<BindNameEntry>empty() : names.find(bindName))
                    .orElseThrow(() -> new IllegalArgumentException("no binds file for preset line '" + bindName + "'"));
            if (entry.origin() == BindsFileOrigin.FACTORY) stock.putIfAbsent(key(entry.bindName()), entry);
        }

        ConfigurationFiles edited = files;
        Map<String, String> copyFor = new LinkedHashMap<>();
        Map<String, String> copyFileByName = new LinkedHashMap<>();
        Set<String> taken = new LinkedHashSet<>();
        for (BindNameEntry entry : stock.values()) {
            String name = freeName(stock.size() == 1 ? COPY_NAME : COPY_NAME + "-" + entry.bindName(), names, taken);
            taken.add(key(name));
            byte[] content = reader.read(entry.files().getFirst());
            String fileName = Create.fileName(name, content);
            edited = edited.withBindingsFile(fileName, Create.withPresetName(content, name));
            copyFor.put(key(entry.bindName()), name);
            copyFileByName.put(name, fileName);
        }

        StartPresetSections moved = new StartPresetSections(moved(sections.general(), copyFor),
                moved(sections.ship(), copyFor), moved(sections.srv(), copyFor), moved(sections.onFoot(), copyFor),
                false);
        if (!copyFor.isEmpty()) edited = PresetEdits.change(edited, files, moved);

        Set<String> targets = new LinkedHashSet<>();
        for (String bindName : lines(moved)) {
            String copy = copyFileByName.get(bindName);
            targets.add(copy != null ? copy : fileNameOf(names.find(bindName).orElseThrow()));
        }
        int assigned = 0;
        int notAssigned = 0;
        for (String target : targets) {
            Filled filled = fill(edited, target, controls);
            edited = filled.files();
            assigned += filled.assigned();
            notAssigned += filled.notAssigned();
        }
        return new Prepared(edited, List.copyOf(copyFileByName.values()), assigned, notAssigned);
    }

    /**
     * One binds file after {@link #fill}.
     *
     * @param plan        the keys planned for it - what was skipped, and why, is in it
     * @param assigned    how many planned keys went in
     * @param failed      how many planned keys the writer refused
     * @param notAssigned how many essential controls VEGA presses are still unbound or blocked - no free key, no slot,
     *                    or a key the writer refused - each counted once
     */
    public record Filled(ConfigurationFiles files, MissingBindingAutoAssigner.Plan plan, int assigned, int failed,
                         int notAssigned) {
    }

    /**
     * {@code target}, a binds file in {@code files}, with every control VEGA presses that is unbound given a free key,
     * and each whose chord is in a blocking conflict a clean chord in its empty slot. No existing binding is changed.
     * The wizard's Add them, BindForge's CREATE and the Bind Editor's fix-all all fill this way (Krondor, 2026-12-03).
     *
     * @throws IOException if {@code target} cannot be parsed
     */
    public static Filled fill(ConfigurationFiles files, String target, VegaControls controls) throws IOException {
        Set<String> required = controls.required();
        ConfigurationFiles completed = withVegaControls(files, target, required);
        MissingBindingAutoAssigner.Plan plan = plan(completed.bindings().get(target), required);
        Applied applied = apply(completed, target, plan);
        // WHY a set: a control skipped for want of a slot is still blocked after the fill, and must be said once.
        Set<String> left = new TreeSet<>(applied.refused());
        plan.skipped().forEach(skip -> left.add(skip.bindingId()));
        VegaControlsReadiness after = readiness(applied.files().bindings().get(target), controls);
        left.addAll(after.missing());
        after.blocking().forEach(conflict -> {
            if (required.contains(conflict.actionA())) left.add(conflict.actionA());
            if (required.contains(conflict.actionB())) left.add(conflict.actionB());
        });
        // WHY essential: a fire trigger with no slot free for a key leaves only the honk off, which is not "not assigned".
        left.retainAll(controls.essential());
        return new Filled(applied.files(), plan, applied.saved(), applied.refused().size(), left.size());
    }

    /**
     * {@code target} after a plan's edits, each made to the file as the previous ones left it so the writer's checks
     * see them; one refused is counted and the rest go on.
     *
     * @param refused the controls whose planned key the writer refused
     */
    public record Applied(ConfigurationFiles files, int saved, List<String> refused) {
        public Applied {
            refused = List.copyOf(refused);
        }
    }

    /** {@code plan}'s edits made to {@code target}. Pure. */
    public static Applied apply(ConfigurationFiles files, String target, MissingBindingAutoAssigner.Plan plan) {
        ConfigurationFiles edited = files;
        int saved = 0;
        List<String> refused = new ArrayList<>();
        for (MissingBindingAutoAssigner.PlannedEdit edit : plan.edits()) {
            KeyboardBindingEdit keyboard = new KeyboardBindingEdit(edit.bindingId(), edit.slotType(), edit.key());
            BindsEdits.Changed changed = BindsEdits.change(edited, target, binds -> edit.modifier() == null
                    ? WRITER.assignKeyboardKey(binds, keyboard)
                    : WRITER.assignKeyboardKeyWithModifier(binds, keyboard, edit.modifier()));
            if (changed.result() == BindingSaveResult.SAVED) {
                edited = changed.files();
                saved++;
            } else {
                refused.add(edit.bindingId());
            }
        }
        return new Applied(edited, saved, refused);
    }

    /**
     * {@code target} with an empty element for each control VEGA presses that the file does not hold at all - Frontier's
     * stock files leave out controls a later game version added ({@code NightVisionToggle} is in none of the thirty,
     * {@code GalaxyMapOpen_Humanoid} in three), and a control that is not in the file can be given no key. Without this,
     * a new player's file from CREATE or the wizard kept VEGA held back with nothing left to fill (Krondor, 2026-12-03).
     * An element is only added, never changed.
     */
    public static ConfigurationFiles withVegaControls(ConfigurationFiles files, String target, Set<String> required)
            throws IOException {
        Set<String> present = KeyBindingsParser.getInstance().parseReadOnlyBindingSlots(files.bindings().get(target))
                .keySet();
        ConfigurationFiles edited = files;
        for (String control : new TreeSet<>(required)) {
            if (present.contains(control)) continue;
            BindsEdits.Changed changed = BindsEdits.change(edited, target,
                    binds -> WRITER.addEmptyButton(binds, control));
            if (changed.result() == BindingSaveResult.SAVED) edited = changed.files();
        }
        return edited;
    }

    /** The controls VEGA presses that {@code slots} - one parsed binds file - does not hold at all. */
    public static Set<String> absentFrom(Map<String, KeyBindingsParser.ReadOnlyBindingSlots> slots,
                                         Set<String> required) {
        Set<String> absent = new TreeSet<>(required);
        absent.removeAll(slots.keySet());
        return absent;
    }

    /**
     * The keys {@link #fill} gives {@code binds}: each unbound control VEGA presses, and a clean chord for each whose
     * chord is blocked. Run it on a file {@link #withVegaControls} has already completed, or a control the file lacks is
     * not planned at all.
     */
    public static MissingBindingAutoAssigner.Plan plan(byte[] binds, Set<String> required) throws IOException {
        KeyBindingsParser parser = KeyBindingsParser.getInstance();
        return plan(parser.parseReadOnlyBindingSlots(binds), parser.parseKeyboardLayout(binds), required);
    }

    /** {@link #plan(byte[], Set)} for a file already parsed. Pure. */
    public static MissingBindingAutoAssigner.Plan plan(Map<String, KeyBindingsParser.ReadOnlyBindingSlots> slots,
                                                       GameKeyboardLayout layout, Set<String> required) {
        Set<String> blocked = BindingConflictScanner.blockedRequired(
                KeyBindingsParser.getInstance().toExecutableSlots(slots), required);
        return ASSIGNER.planAll(slots, required, blocked, layout);
    }

    /** Whether VEGA can drive the game with {@code binds} as it is. */
    private static VegaControlsReadiness readiness(byte[] binds, VegaControls controls) throws IOException {
        KeyBindingsParser parser = KeyBindingsParser.getInstance();
        return VegaControlsReadiness.of(parser.toExecutableSlots(parser.parseReadOnlyBindingSlots(binds)), controls);
    }

    private static List<String> lines(StartPresetSections sections) {
        return List.of(sections.general(), sections.ship(), sections.srv(), sections.onFoot());
    }

    private static String moved(String bindName, Map<String, String> copyFor) {
        return copyFor.getOrDefault(key(bindName), bindName);
    }

    /**
     * {@code wanted}, or with {@code -2}, {@code -3} ... after it: a name no binds file of the player's or the game's
     * answers to, so a file already there is never written over.
     */
    static String freeName(String wanted, BindNameList names, Set<String> taken) {
        String name = wanted;
        for (int n = 2; names.find(name).isPresent() || taken.contains(key(name)); n++) {
            name = wanted + "-" + n;
        }
        return name;
    }

    /** The file name of a binds file of the player's, as the set holds it. */
    private static String fileNameOf(BindNameEntry entry) {
        return entry.files().getFirst().getFileName().toString();
    }

    /** BindNames are one ignoring case, as the game reads them. */
    private static String key(String bindName) {
        return bindName.toLowerCase(Locale.ROOT);
    }
}
