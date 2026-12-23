package elite.intel.ai.brain.vega.prompt;

import elite.intel.ai.brain.actions.IntelAction;
import elite.intel.ai.brain.actions.IntelActionContext;
import elite.intel.ai.brain.actions.handlers.commands.CommandRegistry;
import elite.intel.ai.brain.actions.handlers.commands.builtin.IgnoreNonsensicalInputCommand;
import elite.intel.ai.brain.actions.handlers.commands.custom.CustomCommandDefinition;
import elite.intel.ai.brain.actions.handlers.commands.custom.CustomCommandRegistry;
import elite.intel.ai.brain.actions.handlers.queries.GeneralConversationQuery;
import elite.intel.ai.brain.actions.handlers.queries.QueryRegistry;
import elite.intel.ai.brain.i18n.AiActionAliasTextProvider;
import elite.intel.ai.brain.i18n.AiActionCues;
import elite.intel.ai.brain.vega.diag.VegaDiagnostics;
import elite.intel.ai.brain.vega.model.GameStateSnapshot;
import elite.intel.ai.brain.vega.model.IntelActionCategory;
import elite.intel.ai.brain.vega.model.llm.LlmToolDefinition;
import elite.intel.i18n.Language;
import elite.intel.session.Status;
import elite.intel.session.window.WithoutGame;
import elite.intel.session.SystemSession;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/** Builds provider-neutral game-tool candidates from visible actions and localized aliases. */
public final class GameToolCandidates {

    /**
     * Legacy-path fallback ids VEGA never offers; it has its own speak.
     */
    private static final Set<String> EXCLUDED_IDS = Set.of(
            GeneralConversationQuery.ID,
            IgnoreNonsensicalInputCommand.ID);

    /**
     * One selectable game tool.
     *
     * @param id                  the action id matched against the reducer's survivors
     * @param localizedAliasGroup the localized alias group, or the id when none is defined
     * @param tool                the rendered, provider-neutral definition carrying the parameter schema
     * @param cueStems            word-stems the utterance must contain before the tool is offered (see
     *                            {@link AiActionCues}), empty when the tool is ungated
     */
    public record Candidate(String id, String localizedAliasGroup, LlmToolDefinition tool, List<String> cueStems) {

        public Candidate {
            cueStems = List.copyOf(cueStems);
        }

        /**
         * An ungated candidate.
         */
        public Candidate(String id, String localizedAliasGroup, LlmToolDefinition tool) {
            this(id, localizedAliasGroup, tool, List.of());
        }

        /**
         * Whether this utterance carries one of the candidate's cues, so it may be offered at all.
         */
        public boolean admits(String input) {
            return AiActionCues.admits(cueStems, input);
        }
    }

    private final Map<String, ? extends IntelAction> commands;
    private final Map<String, ? extends IntelAction> queries;
    private final List<CustomCommandDefinition> macros;
    private final Status status;
    /** Whether the game's window may have the focus; false only when another window is known to have it. */
    private final boolean gameFocused;
    private final Language language;
    /**
     * English exonym of {@link #language} (e.g. "English", "Russian"), naming the example-phrase language.
     */
    private final String languageName;

    /** Production: pulls the self-describing registries, the live game status, and the configured language. */
    public GameToolCandidates() {
        this(Status.getInstance());
    }

    /** Turn-scoped source: gates every candidate against one immutable commander visibility snapshot. */
    GameToolCandidates(GameStateSnapshot snapshot) {
        this(Objects.requireNonNullElseGet(snapshot, GameStateSnapshot::capture),
                SystemSession.getInstance().getLanguage());
    }

    private GameToolCandidates(GameStateSnapshot snapshot, Language language) {
        this(CommandRegistry.getInstance().byId(),
                QueryRegistry.getInstance().byId(),
                CustomCommandRegistry.getInstance().routable(),
                snapshot.visibilityStatus(),
                snapshot.gameFocused(),
                language);
    }

    /**
     * Pulls the self-describing registries and the configured language, but gates visibility against the given
     * status instead of the live one - e.g. a {@link Status#detached} status standing in for a what-if
     * situation, so the offered tools reflect that context, not the live game. The game window is taken as
     * focused: a what-if is about the game's state, not about the desktop.
     */
    public GameToolCandidates(Status status) {
        this(CommandRegistry.getInstance().byId(),
                QueryRegistry.getInstance().byId(),
                CustomCommandRegistry.getInstance().routable(),
                status,
                true,
                SystemSession.getInstance().getLanguage());
    }

    /** Test seam: inject fixed actions/macros, status, and language (no singletons, no registry scan). */
    GameToolCandidates(Map<String, ? extends IntelAction> commands,
                       Map<String, ? extends IntelAction> queries,
                       List<CustomCommandDefinition> macros,
                       Status status,
                       Language language) {
        this(commands, queries, macros, status, true, language);
    }

    /** Test seam with the game window's focus. */
    GameToolCandidates(Map<String, ? extends IntelAction> commands,
                       Map<String, ? extends IntelAction> queries,
                       List<CustomCommandDefinition> macros,
                       Status status,
                       boolean gameFocused,
                       Language language) {
        this.commands = commands;
        this.queries = queries;
        this.macros = macros;
        this.status = status;
        this.gameFocused = gameFocused;
        this.language = language;
        this.languageName = language.displayName();
    }

    /** Visible game tools in the allowed categories, ordered commands, then queries, then macros. */
    public List<Candidate> collect(Set<IntelActionCategory> allowed) {
        return collect(allowed, true);
    }

    /**
     * Every game tool in the allowed categories, including the ones the commander cannot use right now.
     * <p>
     * For a browse-everything reference view only — never for offering tools to a model, which must see just
     * what is usable. Situation-by-situation union is not the same thing: an action gated on something other
     * than where the commander is (a plotted route, say) is invisible in every situation and would be missing
     * from the list entirely.
     */
    public List<Candidate> collectIgnoringVisibility(Set<IntelActionCategory> allowed) {
        return collect(allowed, false);
    }

    private List<Candidate> collect(Set<IntelActionCategory> allowed, boolean gateOnVisibility) {
        List<Candidate> result = new ArrayList<>();
        if (allowed.contains(IntelActionCategory.ACTION)) {
            addActions(result, commands, gateOnVisibility);
        }
        if (allowed.contains(IntelActionCategory.QUERY)) {
            addActions(result, queries, gateOnVisibility);
        }
        if (allowed.contains(IntelActionCategory.MACRO) && (!gateOnVisibility || gameReady())) {
            // Custom commands are keystroke sequences: with no game in front there is nothing to press them into.
            addMacros(result);
        }
        return result;
    }

    /**
     * The candidates this utterance may be offered: drops every cue-gated tool whose cue the commander never
     * said, so a destructive action cannot ride in on a shared noun (see {@link AiActionCues}).
     */
    static List<Candidate> admitted(List<Candidate> candidates, String input) {
        List<Candidate> admitted = new ArrayList<>(candidates.size());
        List<String> withheld = new ArrayList<>();
        for (Candidate candidate : candidates) {
            if (candidate.admits(input)) {
                admitted.add(candidate);
            } else {
                withheld.add(candidate.id());
            }
        }
        if (!withheld.isEmpty()) {
            VegaDiagnostics.debugAmbient("reduce", "cue missing, withheld -> " + withheld);
        }
        return admitted;
    }

    private void addActions(List<Candidate> out, Map<String, ? extends IntelAction> actions, boolean gateOnVisibility) {
        for (IntelAction action : actions.values()) {
            String id = action.id();
            if (EXCLUDED_IDS.contains(id)
                    || !action.isAvailableIn(IntelActionContext.VEGA_COMMANDER)
                    || (gateOnVisibility && !isUsableNow(action))) {
                continue;
            }
            boolean hasPhrases = AiActionAliasTextProvider.hasKey(language, id);
            String phraseGroup = hasPhrases ? AiActionAliasTextProvider.getText(language, id) : "";
            // The localized phrase group stays the reducer/reflex matching surface (it must match the
            // commander's own language). The tool DESCRIPTION the model reads carries the action's English
            // purpose plus its English trigger phrases - concrete targets to match, since the model selects
            // from the English schema and translates non-English input to English first. English phrases keep
            // the description identical across languages (one cache prefix), unlike localized phrases.
            String authored = action.llmDescription();
            String base = authored == null ? "" : authored.strip();
            String description = appendEnglishPhrases(base, id);
            out.add(new Candidate(id, hasPhrases ? phraseGroup : id,
                    new LlmToolDefinition(id, description, phraseGroup, action.parameters()),
                    AiActionCues.stems(language, id)));
        }
    }

    /** Whether the commander can use the action right now: in the focused game when it needs it, and visible there. */
    private boolean isUsableNow(IntelAction action) {
        if (action.needsGameInFocus() && !gameReady()) {
            return false;
        }
        return action.isVisibleForLLM(status);
    }

    /**
     * In the game, and its window has the focus (or this platform cannot say which window has it), or the developer's
     * switch {@link WithoutGame} is on.
     */
    private boolean gameReady() {
        return WithoutGame.isAllowed() || (gameFocused && status.isInGame());
    }

    private void addMacros(List<Candidate> out) {
        for (CustomCommandDefinition macro : macros) {
            String id = macro.getActionKey();
            if (EXCLUDED_IDS.contains(id)) {
                continue;
            }
            String phraseGroup = macro.getPhrases() == null ? "" : macro.getPhrases().strip();
            String base = macro.getDescription().isBlank()
                    ? "User-defined macro \"" + id + "\"."
                    : macro.getDescription().strip();
            // Custom commands are keystroke sequences: they take no arguments, so the model is offered a
            // bare tool name with no input schema and is never asked to extract a value for one.
            out.add(new Candidate(id, phraseGroup.isBlank() ? id : phraseGroup,
                    new LlmToolDefinition(id, describe(base, phraseGroup), phraseGroup, List.of())));
        }
    }

    /** Appends localized example phrases to a macro description when present. */
    private String describe(String base, String phraseGroup) {
        String phrases = examplePhrases(phraseGroup);
        return phrases.isEmpty() ? base : base + " " + phrases;
    }

    /** Returns the localized example-phrase sentence, or an empty string when none exists. */
    private String examplePhrases(String phraseGroup) {
        return phraseGroup.isBlank() ? "" : "Example phrases in " + languageName + ": " + phraseGroup + ".";
    }

    /**
     * Appends the action's English trigger phrases to its tool description, giving the model concrete phrasings
     * to match against. VEGA path otherwise shows it only the abstract English purpose, never the
     * phrases (unlike the legacy "action &lt;- phrases" prompt). English on purpose: the schema is English, the
     * model translates non-English input to English before selecting, and an English description stays
     * identical across languages (one cache prefix). Parameter annotations ({@code {key:X}}) are stripped - the
     * JSON schema already carries the parameters.
     */
    private String appendEnglishPhrases(String base, String id) {
        if (!AiActionAliasTextProvider.hasKey(Language.EN, id)) {
            return base;
        }
        String english = stripParamAnnotations(AiActionAliasTextProvider.getText(Language.EN, id));
        if (english.isEmpty()) {
            return base;
        }
        String phrases = "Example phrases: " + english + ".";
        return base.isEmpty() ? phrases : base + " " + phrases;
    }

    /** Strips {@code {key:X}} parameter annotations and tidies the leftover separators/whitespace. */
    private static String stripParamAnnotations(String phrases) {
        return phrases.replaceAll("\\{[^}]*}", "")
                .replaceAll("\\s+,", ",")
                .replaceAll("\\s{2,}", " ")
                .strip();
    }
}
