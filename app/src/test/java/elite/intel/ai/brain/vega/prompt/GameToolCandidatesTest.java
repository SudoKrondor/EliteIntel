package elite.intel.ai.brain.vega.prompt;

import com.google.gson.JsonObject;
import elite.intel.ai.brain.actions.ActionParameterSpec;
import elite.intel.ai.brain.actions.IntelAction;
import elite.intel.ai.brain.actions.IntelActionContext;
import elite.intel.ai.brain.actions.handlers.commands.builtin.DeployHardpointsCommand;
import elite.intel.ai.brain.actions.handlers.commands.builtin.IgnoreNonsensicalInputCommand;
import elite.intel.ai.brain.actions.handlers.commands.builtin.ToggleRadioCommand;
import elite.intel.ai.brain.actions.handlers.commands.builtin.WakeupCommand;
import elite.intel.ai.brain.actions.handlers.commands.builtin.SleepCommand;
import elite.intel.ai.brain.actions.handlers.commands.builtin.InterruptCommand;
import elite.intel.ai.brain.actions.handlers.commands.builtin.TransferPowerToWeaponsCommand;
import elite.intel.ai.brain.actions.handlers.commands.custom.CustomCommandDefinition;
import elite.intel.ai.brain.actions.handlers.queries.GeneralConversationQuery;
import elite.intel.ai.brain.vega.model.IntelActionCategory;
import elite.intel.i18n.Language;
import elite.intel.session.PlayerSituation;
import elite.intel.session.Status;
import elite.intel.session.window.WithoutGame;
import org.junit.jupiter.api.Test;

import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Verifies candidate building (step 1): category gating (EVENT gets only QUERY), {@code isVisibleForLLM}
 * filtering, legacy-fallback-id exclusion, and the localized-phrase hard rule (phrases embedded into the
 * description and kept in the neutral field). Uses fake actions so it needs no registry scan, game status,
 * or DB; the language is EN, under which fake ids have no alias bundle entry.
 */
class GameToolCandidatesTest {

    /**
     * Fake action that ignores status and reports a fixed visibility.
     */
    private static IntelAction action(String id, boolean visible) {
        return new IntelAction() {
            @Override
            public String id() {
                return id;
            }

            @Override
            public boolean isVisibleForLLM(Status status) {
                return visible;
            }

            @Override
            public List<ActionParameterSpec> parameters() {
                return List.of();
            }

            @Override
            public JsonObject handle(String a, JsonObject p, String t) {
                return null;
            }
        };
    }

    private static CustomCommandDefinition macro(String actionKey, String phrases) {
        return new CustomCommandDefinition(null, actionKey, actionKey, "", phrases, List.of());
    }

    /** Commander in the game, so only {@code isVisibleForLLM} decides. */
    private static final Status IN_GAME = Status.detached(PlayerSituation.IN_SHIP_DEEP_SPACE);
    /** Game closed or at its main menu: no flag at all. */
    private static final Status NOT_IN_GAME = Status.detached(0, 0);

    private static GameToolCandidates candidates(Map<String, IntelAction> commands,
                                                 Map<String, IntelAction> queries,
                                                 List<CustomCommandDefinition> macros) {
        return candidates(commands, queries, macros, IN_GAME);
    }

    private static GameToolCandidates candidates(Map<String, IntelAction> commands,
                                                 Map<String, IntelAction> queries,
                                                 List<CustomCommandDefinition> macros,
                                                 Status status) {
        return new GameToolCandidates(commands, queries, macros, status, Language.EN);
    }

    /** Fake command that is always visible and needs the focused game or not, as told. */
    private static IntelAction command(String id, boolean needsGameInFocus) {
        return new IntelAction() {
            @Override
            public String id() {
                return id;
            }

            @Override
            public boolean needsGameInFocus() {
                return needsGameInFocus;
            }

            @Override
            public JsonObject handle(String a, JsonObject p, String t) {
                return null;
            }
        };
    }

    private static List<String> ids(List<GameToolCandidates.Candidate> list) {
        return list.stream().map(GameToolCandidates.Candidate::id).toList();
    }

    @Test
    void commanderGetsAllCategoriesEventGetsOnlyQuery() {
        GameToolCandidates c = candidates(
                Map.of("nav", action("nav", true)),
                Map.of("scan", action("scan", true)),
                List.of(macro("my_macro", "do the thing")));

        assertEquals(List.of("nav", "scan", "my_macro"),
                ids(c.collect(EnumSet.allOf(IntelActionCategory.class))));

        List<String> eventTools = ids(c.collect(EnumSet.of(IntelActionCategory.QUERY)));
        assertEquals(List.of("scan"), eventTools, "EVENT thought must receive only QUERY tools");
    }

    @Test
    void hiddenActionsAreExcluded() {
        GameToolCandidates c = candidates(
                Map.of("visible", action("visible", true), "hidden", action("hidden", false)),
                Map.of(), List.of());

        assertEquals(List.of("visible"), ids(c.collect(EnumSet.of(IntelActionCategory.ACTION))));
    }

    @Test
    void actionsUnavailableToVegaCommanderAreExcluded() {
        IntelAction legacyOnly = new IntelAction() {
            @Override
            public String id() {
                return "legacy_only";
            }

            @Override
            public boolean isAvailableIn(IntelActionContext context) {
                return context != IntelActionContext.VEGA_COMMANDER;
            }

            @Override
            public JsonObject handle(String action, JsonObject params, String text) {
                return null;
            }
        };
        GameToolCandidates c = candidates(Map.of("legacy_only", legacyOnly), Map.of(), List.of());

        assertTrue(c.collect(EnumSet.of(IntelActionCategory.ACTION)).isEmpty());
    }

    @Test
    void legacyFallbackIdsAreNeverOffered() {
        GameToolCandidates c = candidates(
                Map.of(IgnoreNonsensicalInputCommand.ID, action(IgnoreNonsensicalInputCommand.ID, true)),
                Map.of(GeneralConversationQuery.ID, action(GeneralConversationQuery.ID, true),
                        "real_query", action("real_query", true)),
                List.of());

        Set<String> all = Set.copyOf(ids(c.collect(EnumSet.allOf(IntelActionCategory.class))));
        assertEquals(Set.of("real_query"), all);
    }

    @Test
    void macroEmbedsPhrasesIntoDescriptionAndKeepsNeutralField() {
        GameToolCandidates c = candidates(Map.of(), Map.of(), List.of(macro("dock_routine", "dock us, take us in")));

        GameToolCandidates.Candidate macro = c.collect(EnumSet.of(IntelActionCategory.MACRO)).get(0);
        assertTrue(macro.tool().description().contains("Example phrases in English: dock us, take us in"),
                "localized phrases must be embedded in the description and labeled with the resolved language");
        assertEquals("dock us, take us in", macro.tool().localizedTrainingPhrases());
        assertEquals("dock us, take us in", macro.localizedAliasGroup());
    }

    @Test
    void actionWithoutLocalizedPhraseStillIncludedButPlain() {
        // EN bundle has no alias for this made-up id: included, no examples, localizedAliasGroup falls back to id.
        GameToolCandidates c = candidates(Map.of("made_up_action", action("made_up_action", true)), Map.of(), List.of());

        GameToolCandidates.Candidate only = c.collect(EnumSet.of(IntelActionCategory.ACTION)).get(0);
        assertEquals("made_up_action", only.localizedAliasGroup());
        assertTrue(only.tool().localizedTrainingPhrases().isEmpty());
        assertFalse(only.tool().description().contains("Example phrases"));
        // No synthetic "Game action <id>" base: with no phrases the description is empty, not a name restatement.
        assertTrue(only.tool().description().isEmpty());
        assertFalse(only.tool().description().contains("Game action"));
    }

    @Test
    void authoredLlmDescriptionIsUsedVerbatimAsTheToolDescription() {
        IntelAction described = new IntelAction() {
            @Override
            public String id() {
                return "described_action";
            }

            @Override
            public boolean isVisibleForLLM(Status status) {
                return true;
            }

            @Override
            public List<ActionParameterSpec> parameters() {
                return List.of();
            }

            @Override
            public String llmDescription() {
                return "Do the specific thing.";
            }

            @Override
            public JsonObject handle(String a, JsonObject p, String t) {
                return null;
            }
        };
        GameToolCandidates c = candidates(Map.of("described_action", described), Map.of(), List.of());

        GameToolCandidates.Candidate only = c.collect(EnumSet.of(IntelActionCategory.ACTION)).get(0);
        // The authored English purpose wins over example phrases and is sent as-is.
        assertEquals("Do the specific thing.", only.tool().description());
    }

    @Test
    void withNoGameLoadedOnlyVegasOwnControlsAreOffered() {
        Map<String, IntelAction> commands = Map.of(
                "deploy_hardpoints", command("deploy_hardpoints", true),
                "wakeup", command("wakeup", false));
        Map<String, IntelAction> queries = Map.of("query_missions", action("query_missions", true));
        List<CustomCommandDefinition> macros = List.of(macro("my_macro", "do the thing"));

        GameToolCandidates closed = candidates(commands, queries, macros, NOT_IN_GAME);
        assertEquals(List.of("wakeup"), ids(closed.collect(EnumSet.allOf(IntelActionCategory.class))));

        GameToolCandidates loaded = candidates(commands, queries, macros, IN_GAME);
        assertEquals(Set.of("deploy_hardpoints", "wakeup", "query_missions", "my_macro"),
                Set.copyOf(ids(loaded.collect(EnumSet.allOf(IntelActionCategory.class)))));
    }

    @Test
    void withTheGameBehindAnotherWindowOnlyVegasOwnControlsAreOffered() {
        Map<String, IntelAction> commands = Map.of(
                "deploy_hardpoints", command("deploy_hardpoints", true),
                "wakeup", command("wakeup", false));
        Map<String, IntelAction> queries = Map.of("query_missions", action("query_missions", true));
        List<CustomCommandDefinition> macros = List.of(macro("my_macro", "do the thing"));

        GameToolCandidates unfocused = new GameToolCandidates(commands, queries, macros, IN_GAME, false, Language.EN);
        assertEquals(List.of("wakeup"), ids(unfocused.collect(EnumSet.allOf(IntelActionCategory.class))));
    }

    @Test
    void theDevelopersSwitchLiftsTheGameRuleButNotAnActionsOwnConditions() {
        System.setProperty(WithoutGame.PROPERTY, "true");
        try {
            GameToolCandidates closed = new GameToolCandidates(
                    Map.of("frameshift_open_page", command("frameshift_open_page", true),
                            "deploy_landing_gear", action("deploy_landing_gear", false)),
                    Map.of(), List.of(macro("my_macro", "do the thing")), NOT_IN_GAME, false, Language.EN);

            assertEquals(List.of("frameshift_open_page", "my_macro"),
                    ids(closed.collect(EnumSet.allOf(IntelActionCategory.class))));
        } finally {
            System.clearProperty(WithoutGame.PROPERTY);
        }
    }

    @Test
    void browseEverythingViewListsGameControlsWithNoGameLoaded() {
        GameToolCandidates closed = candidates(
                Map.of("deploy_hardpoints", command("deploy_hardpoints", true)), Map.of(),
                List.of(macro("my_macro", "do the thing")), NOT_IN_GAME);

        assertEquals(List.of("deploy_hardpoints", "my_macro"),
                ids(closed.collectIgnoringVisibility(EnumSet.allOf(IntelActionCategory.class))));
    }

    @Test
    void everyActionNeedsTheFocusedGameButVegasOwnControls() {
        assertTrue(new DeployHardpointsCommand().needsGameInFocus());
        assertTrue(new TransferPowerToWeaponsCommand().needsGameInFocus());
        assertTrue(new ToggleRadioCommand().needsGameInFocus());
        assertTrue(new GeneralConversationQuery().needsGameInFocus());
        assertFalse(new WakeupCommand().needsGameInFocus());
        assertFalse(new SleepCommand().needsGameInFocus());
        assertFalse(new InterruptCommand().needsGameInFocus());
    }
}
