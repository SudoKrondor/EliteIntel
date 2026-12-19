package elite.intel.bindforge.storage;

import elite.intel.bindforge.io.KeyBindingsParser;
import elite.intel.bindforge.io.StartPresetSections;
import elite.intel.bindforge.preseteditor.BindNameCatalog;
import elite.intel.bindforge.preseteditor.BindNameList;
import elite.intel.bindforge.rules.VegaControls;
import elite.intel.bindforge.storage.VegaControlsSetUp.Situation;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The first-run wizard's controls screen (docs/FIRST_RUN_WIZARD.md, screen 6): which question it asks, and the edit
 * Add them makes - a stock preset copied under {@value VegaControlsSetUp#COPY_NAME} and the lines moved to it, VEGA's
 * unbound controls filled, and nothing already there changed.
 */
class VegaControlsSetUpTest {

    private static final Set<String> VEGA = Set.of("ToggleCargoScoop", "LandingGearToggle");
    private static final VegaControls VEGA_CONTROLS = allEssential(VEGA);
    private static final String ALL_FOUR = "%1$s\r\n%1$s\r\n%1$s\r\n%1$s";

    @TempDir
    Path controlSchemes;

    @Test
    void aLineOnAStockPresetAsksToCopyIt() throws IOException {
        stock("KeyboardMouseOnly");
        ConfigurationFiles files = set(Map.of("StartPreset.4.start", lines("KeyboardMouseOnly")));

        assertEquals(Situation.STOCK, VegaControlsSetUp.assess(files, names(files), VEGA_CONTROLS));
    }

    @Test
    void theCopyIsNamedEliteIntelAndEveryLineMovesToIt() throws IOException {
        stock("KeyboardMouseOnly");
        ConfigurationFiles files = set(Map.of("StartPreset.4.start", lines("KeyboardMouseOnly")));

        VegaControlsSetUp.Prepared prepared = prepare(files);

        assertEquals(List.of("Elite-Intel.4.2.binds"), prepared.copies());
        String copy = text(prepared.files(), "Elite-Intel.4.2.binds");
        assertTrue(copy.contains("PresetName=\"Elite-Intel\""));
        assertEquals(new StartPresetSections("Elite-Intel", "Elite-Intel", "Elite-Intel", "Elite-Intel", false),
                PresetEdits.sections(prepared.files()).orElseThrow());
    }

    @Test
    void vegasUnboundControlIsGivenAFreeKeyNeverTheGameMenusAndNothingElseChanges() throws IOException {
        stock("KeyboardMouseOnly");
        ConfigurationFiles files = set(Map.of("StartPreset.4.start", lines("KeyboardMouseOnly")));

        VegaControlsSetUp.Prepared prepared = prepare(files);

        assertEquals(1, prepared.assigned());
        assertEquals(0, prepared.notAssigned());
        var slots = KeyBindingsParser.getInstance()
                .parseReadOnlyBindingSlots(prepared.files().bindings().get("Elite-Intel.4.2.binds"));
        String scoop = slots.get("ToggleCargoScoop").primary().key();
        assertFalse(scoop == null || scoop.isBlank(), "the cargo scoop was not given a key");
        assertNotEquals("Key_P", scoop, "the game-menu key was handed out");
        assertEquals("Key_L", slots.get("LandingGearToggle").primary().key());
        assertEquals("Key_P", slots.get("Pause").primary().key());
    }

    @Test
    void theirOwnPresetWithEveryControlBoundNeedsNothing() throws IOException {
        ConfigurationFiles files = set(Map.of("StartPreset.4.start", lines("Mine"),
                "Mine.4.2.binds", binds("Mine", "Key_K")));

        assertEquals(Situation.READY, VegaControlsSetUp.assess(files, names(files), VEGA_CONTROLS));
    }

    /**
     * A control VEGA presses with a controller in both slots cannot be given a key without moving one, which only the
     * player may do: left to the BindForge tab, not called ready.
     */
    @Test
    void aControlWithNoFreeSlotIsLeftToBindForge() throws IOException {
        String hotas = new String(binds("Mine", ""), StandardCharsets.UTF_8).replace(
                "<ToggleCargoScoop><Primary Device=\"{NoDevice}\" Key=\"\" /><Secondary Device=\"{NoDevice}\" Key=\"\" />",
                "<ToggleCargoScoop><Primary Device=\"231D0200\" Key=\"Joy_1\" /><Secondary Device=\"231D0200\" Key=\"Joy_2\" />");
        ConfigurationFiles files = set(Map.of("StartPreset.4.start", lines("Mine"),
                "Mine.4.2.binds", hotas.getBytes(StandardCharsets.UTF_8)));

        assertEquals(Situation.UNFIXABLE_IN_OWN, VegaControlsSetUp.assess(files, names(files), VEGA_CONTROLS));
    }

    @Test
    void theirOwnPresetWhateverItIsCalledIsFilledInPlace() throws IOException {
        ConfigurationFiles files = set(Map.of("StartPreset.4.start", lines("myvkb"),
                "myvkb.4.2.binds", binds("myvkb", "")));

        assertEquals(Situation.MISSING_IN_OWN, VegaControlsSetUp.assess(files, names(files), VEGA_CONTROLS));
        VegaControlsSetUp.Prepared prepared = prepare(files);

        assertEquals(List.of(), prepared.copies());
        assertEquals(1, prepared.assigned());
        assertArrayEquals(files.bindings().get("StartPreset.4.start"),
                prepared.files().bindings().get("StartPreset.4.start"), "the preset file was touched");
        assertEquals(Set.of("StartPreset.4.start", "myvkb.4.2.binds"), prepared.files().bindings().keySet());
    }

    @Test
    void aFileAlreadyCalledEliteIntelIsNeverWrittenOver() throws IOException {
        stock("KeyboardMouseOnly");
        byte[] theirs = binds("Elite-Intel", "Key_K");
        ConfigurationFiles files = set(Map.of("StartPreset.4.start", lines("KeyboardMouseOnly"),
                "Elite-Intel.4.2.binds", theirs));

        VegaControlsSetUp.Prepared prepared = prepare(files);

        assertEquals(List.of("Elite-Intel-2.4.2.binds"), prepared.copies());
        assertArrayEquals(theirs, prepared.files().bindings().get("Elite-Intel.4.2.binds"));
        assertEquals("Elite-Intel-2", PresetEdits.sections(prepared.files()).orElseThrow().general());
    }

    @Test
    void linesOnDifferentStockPresetsGetACopyEach() throws IOException {
        stock("KeyboardMouseOnly");
        stock("XboxPad");
        ConfigurationFiles files = set(Map.of("StartPreset.4.start",
                "KeyboardMouseOnly\r\nXboxPad\r\nXboxPad\r\nKeyboardMouseOnly"));

        VegaControlsSetUp.Prepared prepared = prepare(files);

        assertEquals(List.of("Elite-Intel-KeyboardMouseOnly.4.2.binds", "Elite-Intel-XboxPad.4.2.binds"),
                prepared.copies());
        assertEquals(new StartPresetSections("Elite-Intel-KeyboardMouseOnly", "Elite-Intel-XboxPad",
                "Elite-Intel-XboxPad", "Elite-Intel-KeyboardMouseOnly", false),
                PresetEdits.sections(prepared.files()).orElseThrow());
        assertEquals(2, prepared.assigned());
    }

    @Test
    void aLineOnOwnPresetBesideALineOnStockKeepsTheirs() throws IOException {
        stock("KeyboardMouseOnly");
        ConfigurationFiles files = set(Map.of("StartPreset.4.start",
                "Mine\r\nKeyboardMouseOnly\r\nKeyboardMouseOnly\r\nMine", "Mine.4.2.binds", binds("Mine", "Key_K")));

        assertEquals(Situation.STOCK, VegaControlsSetUp.assess(files, names(files), VEGA_CONTROLS));
        VegaControlsSetUp.Prepared prepared = prepare(files);

        assertEquals(new StartPresetSections("Mine", "Elite-Intel", "Elite-Intel", "Mine", false),
                PresetEdits.sections(prepared.files()).orElseThrow());
    }

    @Test
    void noPresetFileOrALineNamingNothingIsLeftToBindForge() throws IOException {
        ConfigurationFiles none = set(Map.of("Mine.4.2.binds", binds("Mine", "Key_K")));
        ConfigurationFiles unknown = set(Map.of("StartPreset.4.start", lines("Gone")));

        assertEquals(Situation.UNKNOWN, VegaControlsSetUp.assess(none, names(none), VEGA_CONTROLS));
        assertEquals(Situation.UNKNOWN, VegaControlsSetUp.assess(unknown, names(unknown), VEGA_CONTROLS));
    }

    /**
     * A control VEGA presses that the player's own file does not hold at all - one copied from a stock file and never
     * saved from the game's controls screen lacks NightVisionToggle - is one Add them adds and fills, so it is asked
     * about, never left to BindForge as unfixable.
     */
    @Test
    void aControlTheirOwnFileLacksIsAskedAbout() throws IOException {
        ConfigurationFiles files = set(Map.of("StartPreset.4.start", lines("Mine"),
                "Mine.4.2.binds", binds("Mine", "Key_U")));
        Set<String> required = Set.of("ToggleCargoScoop", "LandingGearToggle", "NightVisionToggle");

        assertEquals(Situation.MISSING_IN_OWN, VegaControlsSetUp.assess(files, names(files), allEssential(required)));
    }

    /**
     * A fire trigger with no key costs only the honk: a file whose only gap is one is ready, not a question for the
     * first-run screen (Krondor, 2026-12-19).
     */
    @Test
    void aFireTriggerAloneIsNotAskedAbout() throws IOException {
        ConfigurationFiles files = set(Map.of("StartPreset.4.start", lines("Mine"),
                "Mine.4.2.binds", binds("Mine", "Key_K")));
        VegaControls controls = new VegaControls(
                Set.of("ToggleCargoScoop", "LandingGearToggle", "PrimaryFire", "SecondaryFire"),
                Set.of("PrimaryFire", "SecondaryFire"));

        assertEquals(Situation.READY, VegaControlsSetUp.assess(files, names(files), controls));
    }

    /**
     * A fire trigger that is not optional - one a custom command presses ({@code BindingsMonitor.vegaControls}) - is
     * essential, so its gap is asked about like any other.
     */
    @Test
    void aFireTriggerThatIsNotOptionalIsAskedAbout() throws IOException {
        ConfigurationFiles files = set(Map.of("StartPreset.4.start", lines("Mine"),
                "Mine.4.2.binds", binds("Mine", "Key_K")));
        VegaControls controls = new VegaControls(
                Set.of("ToggleCargoScoop", "LandingGearToggle", "PrimaryFire", "SecondaryFire"), Set.of("SecondaryFire"));

        assertEquals(Situation.MISSING_IN_OWN, VegaControlsSetUp.assess(files, names(files), controls));
    }

    /** Each control still unbound or blocked after the fill is counted once, however many reasons it has. */
    @Test
    void eachControlLeftIsCountedOnce() throws IOException {
        String text = new String(binds("Custom", ""), StandardCharsets.UTF_8)
                .replace("<ToggleCargoScoop><Primary Device=\"{NoDevice}\" Key=\"\" /><Secondary Device=\"{NoDevice}\" Key=\"\" />",
                        "<ToggleCargoScoop><Primary Device=\"231D0200\" Key=\"Joy_1\" />"
                                + "<Secondary Device=\"231D0200\" Key=\"Joy_2\" />")
                .replace("</Root>", "\t<UI_Up><Primary Device=\"Keyboard\" Key=\"Key_W\" />"
                        + "<Secondary Device=\"231D0200\" Key=\"Joy_3\" /></UI_Up>\r\n"
                        + "\t<CamTranslateForward><Primary Device=\"Keyboard\" Key=\"Key_W\" />"
                        + "<Secondary Device=\"{NoDevice}\" Key=\"\" /></CamTranslateForward>\r\n</Root>");
        ConfigurationFiles files = set(Map.of("Custom.4.2.binds", text.getBytes(StandardCharsets.UTF_8)));

        VegaControlsSetUp.Filled filled = VegaControlsSetUp.fill(files, "Custom.4.2.binds",
                allEssential(Set.of("ToggleCargoScoop", "LandingGearToggle", "UI_Up")));

        assertEquals(0, filled.assigned());
        assertEquals(2, filled.notAssigned(), "the scoop with no slot, and UI_Up blocked with no slot");
    }

    // ------------------------------------------------------------------ fixtures

    /** {@code required} with nothing optional among them. */
    private static VegaControls allEssential(Set<String> required) {
        return new VegaControls(required, Set.of());
    }

    private VegaControlsSetUp.Prepared prepare(ConfigurationFiles files) throws IOException {
        return VegaControlsSetUp.prepare(files, names(files), VEGA_CONTROLS, Files::readAllBytes);
    }

    private BindNameList names(ConfigurationFiles files) {
        return BindNameCatalog.list(PresetEdits.bindsFiles(files), List.of(controlSchemes));
    }

    private void stock(String name) throws IOException {
        Files.write(controlSchemes.resolve(name + ".binds"), binds(name, ""));
    }

    /** Pause on P, the landing gear on L, the cargo scoop on {@code scoopKey} - none when blank. */
    private static byte[] binds(String presetName, String scoopKey) {
        String scoop = scoopKey.isEmpty()
                ? "<Primary Device=\"{NoDevice}\" Key=\"\" />"
                : "<Primary Device=\"Keyboard\" Key=\"" + scoopKey + "\" />";
        return ("<?xml version=\"1.0\" encoding=\"UTF-8\" ?>\r\n"
                + "<Root PresetName=\"" + presetName + "\" MajorVersion=\"4\" MinorVersion=\"2\">\r\n"
                + "\t<KeyboardLayout>en-US</KeyboardLayout>\r\n"
                + "\t<Pause><Primary Device=\"Keyboard\" Key=\"Key_P\" /><Secondary Device=\"{NoDevice}\" Key=\"\" /></Pause>\r\n"
                + "\t<LandingGearToggle><Primary Device=\"Keyboard\" Key=\"Key_L\" /><Secondary Device=\"{NoDevice}\" Key=\"\" /></LandingGearToggle>\r\n"
                + "\t<ToggleCargoScoop>" + scoop + "<Secondary Device=\"{NoDevice}\" Key=\"\" /></ToggleCargoScoop>\r\n"
                + "</Root>\r\n").getBytes(StandardCharsets.UTF_8);
    }

    private static String lines(String bindName) {
        return ALL_FOUR.formatted(bindName);
    }

    private static ConfigurationFiles set(Map<String, Object> files) {
        Map<String, byte[]> bindings = new HashMap<>();
        files.forEach((name, content) -> bindings.put(name,
                content instanceof byte[] bytes ? bytes : ((String) content).getBytes(StandardCharsets.UTF_8)));
        return new ConfigurationFiles(bindings, null, Map.of());
    }

    private static String text(ConfigurationFiles files, String name) {
        return new String(files.bindings().get(name), StandardCharsets.UTF_8);
    }

    /**
     * Frontier's stock files leave out controls a later game version added - NightVisionToggle is in none of them. The
     * fill adds the control, empty, and gives it a key; nothing already in the file changes (Krondor, 2026-12-03).
     */
    @Test
    void aControlTheFileLacksIsAddedAndGivenAKey() throws IOException {
        ConfigurationFiles files = set(Map.of("Custom.4.2.binds", binds("Custom", "Key_U")));

        VegaControlsSetUp.Filled filled = VegaControlsSetUp.fill(files, "Custom.4.2.binds",
                allEssential(Set.of("ToggleCargoScoop", "NightVisionToggle")));

        assertEquals(1, filled.assigned());
        assertEquals(0, filled.notAssigned());
        String file = text(filled.files(), "Custom.4.2.binds");
        assertTrue(file.contains("<NightVisionToggle>\r\n\t\t<Primary Device=\"Keyboard\""), file);
        assertTrue(file.contains("<Primary Device=\"Keyboard\" Key=\"Key_U\" />"), file);
        assertTrue(file.indexOf("<NightVisionToggle>") < file.indexOf("</Root>"), file);
    }

    @Test
    void aControlTheFileHoldsIsNotAddedAgain() throws IOException {
        ConfigurationFiles files = set(Map.of("Custom.4.2.binds", binds("Custom", "Key_U")));

        ConfigurationFiles completed = VegaControlsSetUp.withVegaControls(files, "Custom.4.2.binds", VEGA);

        assertSame(files, completed);
    }
}
