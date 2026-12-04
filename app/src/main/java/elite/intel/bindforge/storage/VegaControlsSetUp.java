package elite.intel.bindforge.storage;

import elite.intel.bindforge.io.BindingSaveResult;
import elite.intel.bindforge.io.BindingsWriter;
import elite.intel.bindforge.io.FileNames;
import elite.intel.bindforge.io.KeyBindingsParser;
import elite.intel.bindforge.io.KeyboardBindingEdit;
import elite.intel.bindforge.io.StartPresetSections;
import elite.intel.bindforge.preseteditor.BindNameEntry;
import elite.intel.bindforge.preseteditor.BindNameList;
import elite.intel.bindforge.preseteditor.BindsFileOrigin;
import elite.intel.bindforge.rules.MissingBindingAutoAssigner;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.stream.Stream;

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
 * Pure, but for reading a stock file through the {@link FactoryReader} given - and {@link #assessFolder}, which reads
 * the bindings folder and the installations for the first-run wizard's last screen.
 */
public final class VegaControlsSetUp {

    /** The name of the copy of a stock preset. */
    public static final String COPY_NAME = "Elite-Intel";

    /** What the screen asks. */
    public enum Situation {
        /** Every line is on a binds file of the player's, and every control VEGA presses is bound in it. */
        READY,
        /** Every line is on a binds file of the player's, and some control VEGA presses is not bound. */
        MISSING_IN_OWN,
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
     * @param notAssigned how many controls VEGA presses are still unbound - no free key, or no slot to put one in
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
     * @param required the controls VEGA presses
     * @throws IOException if a binds file a line names cannot be read
     */
    public static Situation assess(ConfigurationFiles files, BindNameList names, Set<String> required)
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
        for (String target : targets) {
            if (!plan(files.bindings().get(target), required).edits().isEmpty()) return Situation.MISSING_IN_OWN;
        }
        return Situation.READY;
    }

    /**
     * {@link #assess} for the files in the bindings folder as they are now - the first-run wizard's last screen, which
     * warns when VEGA's controls were left unset. Touches the disk and the database - not for the EDT.
     *
     * @throws IOException if the folder cannot be listed or a file in it read
     */
    public static Situation assessFolder(Path folder, Set<String> required) throws IOException {
        Map<String, byte[]> bindings = new TreeMap<>();
        try (Stream<Path> files = Files.list(folder)) {
            for (Path file : files.filter(Files::isRegularFile).filter(FileNames::isBindingsFile).toList()) {
                bindings.put(file.getFileName().toString(), Files.readAllBytes(file));
            }
        }
        ConfigurationFiles set = new ConfigurationFiles(bindings, null, Map.of());
        return assess(set, Apply.offered(set).list(), required);
    }

    /**
     * The set with every stock preset a line names copied and the line moved to the copy, and every control VEGA
     * presses that is unbound given a free key in each binds file a line names.
     *
     * @throws IllegalArgumentException if {@link #assess} would say {@link Situation#UNKNOWN}
     * @throws IOException              if a stock file cannot be read, or a binds file has no {@code <Root>}
     */
    public static Prepared prepare(ConfigurationFiles files, BindNameList names, Set<String> required,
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
            MissingBindingAutoAssigner.Plan plan = plan(edited.bindings().get(target), required);
            for (MissingBindingAutoAssigner.PlannedEdit edit : plan.edits()) {
                KeyboardBindingEdit keyboard = new KeyboardBindingEdit(edit.bindingId(), edit.slotType(), edit.key());
                BindsEdits.Changed changed = BindsEdits.change(edited, target, binds -> edit.modifier() == null
                        ? WRITER.assignKeyboardKey(binds, keyboard)
                        : WRITER.assignKeyboardKeyWithModifier(binds, keyboard, edit.modifier()));
                if (changed.result() == BindingSaveResult.SAVED) {
                    edited = changed.files();
                    assigned++;
                } else {
                    notAssigned++;
                }
            }
            notAssigned += plan.skipped().size();
        }
        return new Prepared(edited, List.copyOf(copyFileByName.values()), assigned, notAssigned);
    }

    private static MissingBindingAutoAssigner.Plan plan(byte[] binds, Set<String> required) throws IOException {
        KeyBindingsParser parser = KeyBindingsParser.getInstance();
        return ASSIGNER.planAll(parser.parseReadOnlyBindingSlots(binds), required, parser.parseKeyboardLayout(binds));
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
