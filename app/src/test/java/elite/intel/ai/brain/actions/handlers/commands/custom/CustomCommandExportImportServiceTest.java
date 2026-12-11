package elite.intel.ai.brain.actions.handlers.commands.custom;

import com.google.gson.JsonArray;
import com.google.gson.JsonParser;
import elite.intel.ai.brain.actions.handlers.commands.CommandRegistry;
import elite.intel.ai.brain.actions.handlers.commands.custom.CustomCommandExportImportService.AlreadyExists;
import elite.intel.ai.brain.actions.handlers.commands.custom.CustomCommandExportImportService.DuplicateInFile;
import elite.intel.ai.brain.actions.handlers.commands.custom.CustomCommandExportImportService.ImportCandidate;
import elite.intel.ai.brain.actions.handlers.commands.custom.CustomCommandExportImportService.Invalid;
import elite.intel.ai.brain.actions.handlers.commands.custom.CustomCommandExportImportService.PhraseInFile;
import elite.intel.ai.brain.actions.handlers.commands.custom.CustomCommandExportImportService.PhraseInUse;
import elite.intel.ai.brain.actions.handlers.commands.custom.CustomCommandExportImportService.SimilarKey;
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
    void theFilesIdIsIgnored() {
        // V1.1 and V1.2 files may give several commands one id. The database gives every command its own, so two
        // different commands under one id in a file are two commands.
        String sharedId = """
                [{"id": "shared-id", "actionKey": "hail_the_station", "name": "Hail", "phrases": "hail the station",
                  "steps": [{"type": "SPEAK", "text": "hello"}]},
                 {"id": "shared-id", "actionKey": "greet_the_tower", "name": "Greet", "phrases": "greet the tower",
                  "steps": [{"type": "SPEAK", "text": "hello"}]}]
                """;

        List<ImportCandidate> candidates = classifyJson(sharedId, List.of());

        assertTrue(candidates.stream().allMatch(ImportCandidate::isAccepted),
                () -> candidates.stream().map(ImportCandidate::rejection).toList().toString());
        assertTrue(candidates.stream().allMatch(candidate -> candidate.definition().getId() == null));
    }

    @Test
    void anExportGivesEveryCommandAFreshIdSoAnOlderVersionCanImportIt() {
        // V1.2 requires an id on import. It is made up at each export and means nothing to this version.
        CustomCommandDefinition first = new CustomCommandDefinition(4L, "hail_the_station", "Hail", "",
                "hail the station", SPEAK_STEP);
        CustomCommandDefinition second = new CustomCommandDefinition(5L, "greet_the_tower", "Greet", "",
                "greet the tower", SPEAK_STEP);

        JsonArray file = JsonParser.parseString(CustomCommandExportImportService.toJson(List.of(first, second)))
                .getAsJsonArray();

        String firstId = file.get(0).getAsJsonObject().get("id").getAsString();
        String secondId = file.get(1).getAsJsonObject().get("id").getAsString();
        assertNotEquals(firstId, secondId);
        assertNotEquals("4", firstId, "the database id never leaves the database");
        assertEquals("hail_the_station", file.get(0).getAsJsonObject().get("actionKey").getAsString());
    }

    @Test
    void anExportedCommandImportsBackAsTheSameCommandWithNoId() {
        CustomCommandDefinition stored = new CustomCommandDefinition(4L, "hail_the_station", "Hail", "Says hi",
                "hail the station", SPEAK_STEP);

        CustomCommandDefinition back =
                CustomCommandExportImportService.parse(CustomCommandExportImportService.toJson(List.of(stored)))
                        .getFirst();

        assertNull(back.getId());
        assertTrue(back.sameContentAs(stored));
    }

    @Test
    void aKeyAlmostTheSameAsAnExistingCommandsIsRejectedNamingIt() {
        CustomCommandDefinition reworded = command("open_the_cargo_hatch_custom", "Hatch", "unrelated hatch phrase");

        ImportCandidate candidate = single(reworded, List.of(EXISTING));

        SimilarKey rejection = assertInstanceOf(SimilarKey.class, candidate.rejection());
        assertSame(EXISTING, rejection.other());
    }

    @Test
    void theLaterOfTwoEntriesWithAlmostTheSameKeyInOneFileIsRejected() {
        CustomCommandDefinition first = command("hail_the_station", "Hail", "hail the station");
        CustomCommandDefinition second = command("hail_the_station_2", "Hail Again", "hail again");

        List<ImportCandidate> candidates = CustomCommandExportImportService.classify(List.of(first, second), List.of());

        assertTrue(candidates.get(0).isAccepted());
        SimilarKey rejection = assertInstanceOf(SimilarKey.class, candidates.get(1).rejection());
        assertSame(first, rejection.other());
    }

    @Test
    void anEntryWithNoKeyIsRejectedAsInvalid() {
        CustomCommandDefinition parked = command(null, "Parked", "parked phrase");

        ImportCandidate candidate = single(parked, List.of());

        assertInstanceOf(Invalid.class, candidate.rejection());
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

    // --- what the withdrawn parameter feature left in older files: cleaned on every read, import and move alike ---

    @Test
    void anOldRunCommandStepIsDroppedAndTheRestOfTheCommandKept() {
        CustomCommandDefinition read = CustomCommandExportImportService.parse("""
                [{"actionKey":"custom_command_legacy","name":"Legacy","phrases":"legacy phrase",
                  "parameters":[{"name":"speed","type":"number","required":true}],
                  "steps":[{"type":"BINDING_TAP","bindingId":"LandingGearToggle"},
                           {"type":"RUN_COMMAND","actionId":"set_speed","stepParams":{"key":"${speed}"}},
                           {"type":"DELAY","durationMs":100}]}]
                """).getFirst();

        assertEquals(List.of(CustomCommandStep.Type.BINDING_TAP, CustomCommandStep.Type.DELAY),
                read.getSteps().stream().map(CustomCommandStep::getType).toList());
    }

    @Test
    void aCommandThatWasOnlyARunCommandStepIsLeftWithNoSteps() {
        CustomCommandDefinition read = CustomCommandExportImportService.parse("""
                [{"actionKey":"custom_command_only_delegated","name":"Only Delegated","phrases":"only delegated",
                  "steps":[{"type":"RUN_COMMAND","actionId":"set_speed"}]}]
                """).getFirst();

        assertTrue(read.getSteps().isEmpty());
        assertThrows(IllegalArgumentException.class, read::validate, "so an import or a move leaves it out");
    }

    @Test
    void anOldParameterReferenceIsStrippedFromSpokenText() {
        CustomCommandDefinition read = CustomCommandExportImportService.parse("""
                [{"actionKey":"custom_command_speak_param","name":"Speak Param","phrases":"speak param",
                  "steps":[{"type":"SPEAK","text":"throttle set to ${speed} percent"}]}]
                """).getFirst();

        assertEquals("throttle set to percent", read.getSteps().getFirst().getText());
    }

    /** The trailing space after "@VEGA" is what leaves the comms cursor ready for the commander's words. */
    @Test
    void typedTextKeepsItsWhitespace() {
        CustomCommandDefinition read = CustomCommandExportImportService.parse("""
                [{"actionKey":"custom_command_talk","name":"Talk at Vega","phrases":"talk at vega",
                  "steps":[{"type":"RAW_KEY","rawKey":"KEY_ENTER","durationMs":0},
                           {"type":"TYPE_TEXT","text":"@VEGA  hello "}]}]
                """).getFirst();

        assertEquals("@VEGA  hello ", read.getSteps().get(1).getText());
    }

    @Test
    void anOldPlaceholderIsStrippedFromThePhrases() {
        CustomCommandDefinition read = CustomCommandExportImportService.parse("""
                [{"actionKey":"custom_command_phrase_param","name":"Phrase Param",
                  "phrases":"navigate to {lat:number, lon:number}, set speed {speed:number} now",
                  "steps":[{"type":"SPEAK","text":"acknowledged"}]}]
                """).getFirst();

        assertEquals("navigate to, set speed now", read.getPhrases());
    }

    @Test
    void aPhraseThatWasNothingButAPlaceholderIsDropped() {
        CustomCommandDefinition read = CustomCommandExportImportService.parse("""
                [{"actionKey":"custom_command_bare_param","name":"Bare Param",
                  "phrases":"deploy for landing, {speed:number}, landing configuration",
                  "steps":[{"type":"SPEAK","text":"acknowledged"}]}]
                """).getFirst();

        assertEquals("deploy for landing, landing configuration", read.getPhrases());
    }

    @Test
    void notJsonOrNotAListIsRefused() {
        assertThrows(IllegalArgumentException.class, () -> CustomCommandExportImportService.parse("[{ not json"));
        assertThrows(IllegalArgumentException.class, () -> CustomCommandExportImportService.parse("{\"a\": 1}"));
    }

    /** A file's text as the app reads it for an import: parsed, then classified against {@code existing}. */
    private static List<ImportCandidate> classifyJson(String json, List<CustomCommandDefinition> existing) {
        return CustomCommandExportImportService.classify(CustomCommandExportImportService.parse(json), existing);
    }

    private static ImportCandidate single(CustomCommandDefinition definition, List<CustomCommandDefinition> existing) {
        return CustomCommandExportImportService.classify(List.of(definition), existing).getFirst();
    }

    private static CustomCommandDefinition command(String actionKey, String name, String phrases) {
        return new CustomCommandDefinition(null, actionKey, name, "", phrases, SPEAK_STEP);
    }
}
