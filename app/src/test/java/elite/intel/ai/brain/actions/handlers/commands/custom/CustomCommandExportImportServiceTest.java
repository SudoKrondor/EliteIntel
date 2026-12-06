package elite.intel.ai.brain.actions.handlers.commands.custom;

import elite.intel.ai.brain.actions.handlers.commands.CommandRegistry;
import elite.intel.ai.brain.actions.handlers.commands.custom.CustomCommandExportImportService.AlreadyExists;
import elite.intel.ai.brain.actions.handlers.commands.custom.CustomCommandExportImportService.DuplicateInFile;
import elite.intel.ai.brain.actions.handlers.commands.custom.CustomCommandExportImportService.ImportCandidate;
import elite.intel.ai.brain.actions.handlers.commands.custom.CustomCommandExportImportService.Invalid;
import elite.intel.ai.brain.actions.handlers.commands.custom.CustomCommandExportImportService.PhraseInFile;
import elite.intel.ai.brain.actions.handlers.commands.custom.CustomCommandExportImportService.PhraseInUse;
import elite.intel.ai.brain.actions.handlers.queries.QueryRegistry;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Import only adds: every entry is classified against all of the user's current commands and the entries
 * before it in the same file, and anything that conflicts is rejected with a reason naming what it clashes with.
 */
class CustomCommandExportImportServiceTest {

    private static final List<CustomCommandStep> SPEAK_STEP =
            List.of(new CustomCommandStep(CustomCommandStep.Type.SPEAK, null, 0, "hello"));

    private static final CustomCommandDefinition EXISTING = command(
            "open_cargo_hatch_custom", "Open Cargo Hatch", "open the cargo hatch, cargo hatch please");

    @BeforeAll
    static void loadRegistries() {
        // The built-in collision checks read the singleton registries; load them so these tests do not
        // depend on another test class having initialized them first.
        CommandRegistry.getInstance().load();
        QueryRegistry.getInstance().load();
    }

    @Test
    void aNewCommandIsAccepted() {
        CustomCommandDefinition fresh = command("toggle_night_lights", "Night Lights", "night lights on");

        ImportCandidate candidate = single(fresh, List.of(EXISTING));

        assertTrue(candidate.isAccepted());
        assertSame(fresh, candidate.definition());
    }

    @Test
    void aDuplicateActionKeyIsRejectedAsAlreadyExistsNamingTheExistingCommand() {
        // Different name, phrases and case: the action key alone (case-insensitive) makes it the same command.
        CustomCommandDefinition sameKey = command("OPEN_CARGO_HATCH_CUSTOM", "Something Else", "a different phrase");

        ImportCandidate candidate = single(sameKey, List.of(EXISTING));

        AlreadyExists rejection = assertInstanceOf(AlreadyExists.class, candidate.rejection());
        assertSame(EXISTING, rejection.existing());
    }

    @Test
    void theSameIdUnderAnotherActionKeyAndPhrasesIsRejectedAsAlreadyExists() {
        // The user's copy was edited since it was exported: new phrases, a regenerated key, the same storage id.
        CustomCommandDefinition edited = new CustomCommandDefinition("3c8aa017-c37c-4058-8aa2-0f8515e419f4",
                "ship_camera_toggle", "Camera", "", "toggle the ship camera", SPEAK_STEP);
        CustomCommandDefinition oldExport = new CustomCommandDefinition("3C8AA017-C37C-4058-8AA2-0F8515E419F4",
                "external_camera", "External Camera", "", "external camera", SPEAK_STEP);

        ImportCandidate candidate = single(oldExport, List.of(edited));

        AlreadyExists rejection = assertInstanceOf(AlreadyExists.class, candidate.rejection());
        assertSame(edited, rejection.existing());
    }

    @Test
    void theLaterOfTwoEntriesWithTheSameIdInOneFileIsRejected() {
        CustomCommandDefinition first = new CustomCommandDefinition("shared-id", "hail_the_station", "Hail",
                "", "hail the station", SPEAK_STEP);
        CustomCommandDefinition second = new CustomCommandDefinition("shared-id", "greet_the_tower", "Greet",
                "", "greet the tower", SPEAK_STEP);

        List<ImportCandidate> candidates = CustomCommandExportImportService.classify(List.of(first, second), List.of());

        assertTrue(candidates.get(0).isAccepted());
        DuplicateInFile rejection = assertInstanceOf(DuplicateInFile.class, candidates.get(1).rejection());
        assertEquals(1, rejection.entryNumber());
        assertSame(first, rejection.other());
    }

    @Test
    void aNullEntryInTheFileIsRejectedAsInvalid() {
        String withNull = "[null]";

        ImportCandidate candidate = classifyJson(withNull, List.of()).getFirst();

        assertNull(candidate.definition());
        assertInstanceOf(Invalid.class, candidate.rejection());
    }

    @Test
    void anExistingActionKeyIsReportedAsAlreadyExistsEvenWhenTheEntryIsAlsoInvalid() {
        // The user's own copy may fail a rule added since it was exported; "already exists" is the plainer reason.
        CustomCommandDefinition reExportedButBroken = command("open_cargo_hatch_custom", " ", "open the cargo hatch");

        ImportCandidate candidate = single(reExportedButBroken, List.of(EXISTING));

        AlreadyExists rejection = assertInstanceOf(AlreadyExists.class, candidate.rejection());
        assertSame(EXISTING, rejection.existing());
    }

    @Test
    void aStructurallyBrokenEntryGivesOneReasonNotTheEditorsRestatementToo() {
        CustomCommandDefinition nameless = command("nameless_command", " ", "nameless phrase");

        ImportCandidate candidate = single(nameless, List.of());

        Invalid rejection = assertInstanceOf(Invalid.class, candidate.rejection());
        assertEquals(1, rejection.errors().size(), () -> "expected one reason, got " + rejection.errors());
    }

    @Test
    void aPhraseOverlapWithADifferentActionKeyIsRejectedNamingThePhraseAndItsOwner() {
        CustomCommandDefinition overlapping = command("pop_the_hatch", "Pop The Hatch", "pop it open, Cargo Hatch Please");

        ImportCandidate candidate = single(overlapping, List.of(EXISTING));

        PhraseInUse rejection = assertInstanceOf(PhraseInUse.class, candidate.rejection());
        assertEquals("Cargo Hatch Please", rejection.phrase());
        assertSame(EXISTING, rejection.owner());
    }

    @Test
    void aBuiltInCommandCollisionIsRejectedWithTheValidatorsReason() {
        CustomCommandDefinition builtIn = command("deploy_landing_gear", "Gear", "some unused gear phrase");

        ImportCandidate candidate = single(builtIn, List.of());

        Invalid rejection = assertInstanceOf(Invalid.class, candidate.rejection());
        assertTrue(rejection.errors().stream().anyMatch(error -> error.contains("built-in")),
                () -> "expected a built-in collision, got " + rejection.errors());
    }

    @Test
    void theLaterOfTwoEntriesWithTheSameActionKeyInOneFileIsRejected() {
        CustomCommandDefinition first = command("drop_chaff_twice", "Chaff", "double chaff");
        CustomCommandDefinition second = command("drop_chaff_twice", "Chaff Again", "chaff again");

        List<ImportCandidate> candidates = CustomCommandExportImportService.classify(List.of(first, second), List.of());

        assertTrue(candidates.get(0).isAccepted());
        DuplicateInFile rejection = assertInstanceOf(DuplicateInFile.class, candidates.get(1).rejection());
        assertEquals(1, rejection.entryNumber());
        assertSame(first, rejection.other());
    }

    @Test
    void theLaterOfTwoEntriesSharingAPhraseInOneFileIsRejectedNamingThePhrase() {
        CustomCommandDefinition first = command("silent_running_on", "Silent On", "go dark, silent running");
        CustomCommandDefinition second = command("silent_running_off", "Silent Off", "lights up, Go Dark");

        List<ImportCandidate> candidates = CustomCommandExportImportService.classify(List.of(first, second), List.of());

        assertTrue(candidates.get(0).isAccepted());
        PhraseInFile rejection = assertInstanceOf(PhraseInFile.class, candidates.get(1).rejection());
        assertEquals("Go Dark", rejection.phrase());
        assertEquals(1, rejection.entryNumber());
        assertSame(first, rejection.other());
    }

    @Test
    void aMixedFileAcceptsOnlyTheCleanCommandsAndLeavesExistingCommandsUntouched() {
        CustomCommandDefinition clean = command("toggle_night_lights", "Night Lights", "night lights on");
        CustomCommandDefinition alreadyThere = command("open_cargo_hatch_custom", "Copy", "copy phrase");
        CustomCommandDefinition overlapping = command("pop_the_hatch", "Pop", "open the cargo hatch");
        CustomCommandDefinition alsoClean = command("flash_beacon", "Beacon", "flash the beacon");
        List<CustomCommandDefinition> existing = new ArrayList<>(List.of(EXISTING));
        String json = CustomCommandExportImportService.toJson(List.of(clean, alreadyThere, overlapping, alsoClean));

        List<ImportCandidate> candidates = classifyJson(json, existing);

        assertEquals(List.of("toggle_night_lights", "flash_beacon"), candidates.stream()
                .filter(ImportCandidate::isAccepted)
                .map(candidate -> candidate.definition().getActionKey())
                .toList());
        assertInstanceOf(AlreadyExists.class, candidates.get(1).rejection());
        assertInstanceOf(PhraseInUse.class, candidates.get(2).rejection());
        assertEquals(List.of(EXISTING), existing);
        assertEquals("Open Cargo Hatch", EXISTING.getName());
        assertEquals("open the cargo hatch, cargo hatch please", EXISTING.getPhrases());
    }

    @Test
    void aFileFromAnOlderVersionWithoutActionKeysStillImports() {
        String olderExport = """
                [{"id": "legacy_command_key", "name": "Legacy", "description": "", "phrases": "legacy phrase",
                  "steps": [{"type": "SPEAK", "durationMs": 0, "text": "hello"}]}]
                """;

        ImportCandidate candidate = classifyJson(olderExport, List.of()).getFirst();

        assertTrue(candidate.isAccepted(), () -> "rejected: " + candidate.rejection());
        assertEquals("legacy_command_key", candidate.definition().getActionKey());
    }

    /** A file's text as the app reads it for an import: parsed, then classified against {@code existing}. */
    private static List<ImportCandidate> classifyJson(String json, List<CustomCommandDefinition> existing) {
        return CustomCommandExportImportService.classify(CustomCommandExportImportService.parse(json), existing);
    }

    private static ImportCandidate single(CustomCommandDefinition definition, List<CustomCommandDefinition> existing) {
        return CustomCommandExportImportService.classify(List.of(definition), existing).getFirst();
    }

    private static CustomCommandDefinition command(String actionKey, String name, String phrases) {
        return new CustomCommandDefinition(actionKey, actionKey, name, "", phrases, SPEAK_STEP);
    }
}
