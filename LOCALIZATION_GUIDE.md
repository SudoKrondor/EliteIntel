# Elite Intel Localization Guide

This guide has two parts:

- **[Improving a language](#improving-a-language)** is for people who speak the language. You edit text files, and no
  programming is needed.
- **[Adding a language](#adding-a-language)** is for developers. It lists every place a new language has to be wired in.

Do not start a new language on your own: open an issue first, so a maintainer can agree it with you
(see [CONTRIBUTING.md](CONTRIBUTING.md)).

| Code | Language | Game client in this language |
|---|---|---|
| `en` (no suffix) | English | yes |
| `de` | German | yes |
| `fr` | French | yes |
| `es` | Spanish | yes |
| `ru` | Russian | yes |
| `ptbz` | Brazilian Portuguese | yes |
| `pt` | European Portuguese | no |
| `it` | Italian | no |
| `uk` | Ukrainian | no |
| `pl` | Polish | no |

Where the game has no client in a language, the commander plays in another one, usually English. VEGA then understands
the names of materials and goods in the commander's own language, but says them as the game shows them, so the
commander can find them on the screen.

---

## Improving a language

### Reporting one wrong phrase

You do not need to touch any file for this. In the app, open the built-in commands list, pick the command and use
**Suggest phrase correction**. It prepares a GitHub issue with the command and your phrases.

### The files

All text lives in `app/src/main/resources/i18n/`. `XX` is the language code; the file without a suffix is English.

| File | What it is |
|---|---|
| `gui_XX.properties` | What the app shows: buttons, labels, dialogs, HUD cards. Also some spoken lines (`speech.*`) |
| `responses_XX.properties` | What VEGA says in answer to a command or a query |
| `ed_events_XX.properties` | What VEGA says about game events, plus ranks and forms of address |
| `ai_action_aliases_XX.properties` | What the commander may say to trigger each action |
| `ai_action_cues_XX.properties` | Words a few actions demand before they are offered at all |
| `ai_confirmation_replies_XX.properties` | The words for yes and no when VEGA asks for confirmation |

The phone app has its own file, `android/app/src/main/res/values-XX/strings.xml`. It quotes labels from
`gui_XX.properties`, so change the two together.

### Rules for every file

- Files are UTF-8. Write letters such as `ą`, `ß` or `ї` as they are.
- Translate only the text **after** the first `=`. Never change the key before it.
- Lines starting with `#` are comments.
- Keep every placeholder (`{0}`, `{1}`) and every HTML tag. You may move a placeholder to where your language wants it.
- **In a line that has a `{0}`, write an apostrophe twice**: `l''ultima`. A single one makes the number disappear.
  In a line with no placeholder, write it once.
- Every language must have the same keys as English. A test fails on a missing key or one English does not have.
- Lines VEGA speaks should be short and sound natural aloud. Do not assume the commander's gender.
- Keep product names (Elite Intel, VEGA, BindForge, FrameShift Command) and the names of the game's own controls.

**Plurals.** Keys ending in `.one` and `.many` are chosen by the count. Russian, Ukrainian and Polish also have `.few`:

| Suffix | Russian, Ukrainian | Polish |
|---|---|---|
| `.one` | 1, 21, 31, 101 | 1 only |
| `.few` | 2-4, 22-24 | 2-4, 22-24 |
| `.many` | 0, 5-20, 25-30 | 0, 5-21, 25-31 |

Where a count has no such keys, word the line so that any number fits: `Skoki: {0}`.

### Voice phrases: `ai_action_aliases_XX.properties`

```
jump_to_hyperspace=sprung in den hyperraum, spring, hypersprung, los gehts
```

The left side names the action. The right side lists phrases a commander would say, separated by commas.

These phrases do two jobs. Said word for word, a phrase runs its action at once, without the language model. For
anything else, the app compares the meaning of the sentence with all phrases and offers the model only the closest
actions. **An action whose phrases are far from what people say is never offered, and the model cannot pick it.**

- Write what you would really say in the cockpit, not a translation of the English line.
- Cover different ways to ask: an order ("open the map"), the bare noun ("galaxy map"), a question where it is one.
- A few different phrases help more than many small variations of one.
- Write in lower case, without punctuation inside a phrase: a comma starts a new phrase.
- **Never give the same phrase to two actions.** A test checks this.
- Parts in braces are parameters: `speed up by {key:X}`. Keep the braces and their content exactly and translate the
  words around them.
- For an on/off action, keep the on and off phrases as they are marked in English, so the state is still told apart.

### Cue words: `ai_action_cues_XX.properties`

A few actions wipe something, or sound like a neighbour. They are offered only if the commander said one of these word
**beginnings**: `elimin` matches "elimina" and "eliminare". Choose beginnings that survive your language's endings, and
that open no unrelated common word. English cues work in every language.

### Yes and no: `ai_confirmation_replies_XX.properties`

An answer counts when it **opens** with one of these phrases. No wins over yes, and anything else cancels.

### Lists inside `responses_XX.properties`

`carrier.squadronStems` and `rawMaterial.brainTreeStems` are not spoken. They are pieces of words, in lower case, that
tell a squadron carrier from the commander's own, and brain trees from a planet surface. They match anywhere in the
sentence, so give the part that never changes.

### Small Java files

`app/src/main/java/elite/intel/ai/brain/i18n/XX/` holds two short files. Edit only the text inside the quotes.

- `…AiActionAliases.java`: the phrases that wake VEGA while she sleeps (the whole utterance must match), the prefixes
  that let one order through ("listen, open the map"), and the wake, sleep and bypass words shown by default. A default
  must be one of the phrases that work.
- `…InputNormalizerRules.java`:
    - `buildPhoneticMap()` repairs words speech recognition keeps getting **wrong** ("hard points" to "hardpoints").
      It is not for synonyms, which belong in the aliases file. Never add a short everyday word: it would be replaced
      in every sentence.
    - `trashPhrases()` are noises that recognition writes as words. An utterance made only of them is dropped.
    - `stopWords()` are small words ("the", "of") that say nothing about the action.

### Checking your work

Text and phrase rules, with no language model needed:

```bash
./gradlew app:test --tests "elite.intel.i18n.*" --tests "elite.intel.ai.brain.vega.prompt.*"
```

Then the live routing suite for your language. It sends natural sentences through the real pipeline and checks which
action comes out. Nothing is pressed in the game.

```bash
./gradlew localIntegrationTest --tests "elite.intel.junit.prompt.NaturalSpeechIntegrationTestXX"
```

Before you run it:

1. Start the app at least once with the game, so that it has session data. The suite works on a copy of your data and
   changes nothing in it.
2. Have a model configured in the app. With `gemma-4-e4b` on this computer's LM Studio, the suite starts and stops it
   itself. Start any other local model yourself. A cloud model is billed.

A failure names the action expected and the one chosen:

| What happened | What to do |
|---|---|
| The action was never offered to the model | Add a phrase closer in meaning to its aliases |
| A similar action was chosen | Make the two actions' phrases more distinct. Often the wrong one has a phrase that is too general |
| Speech recognition writes a word wrong every time | Add it to `buildPhoneticMap()` |
| The turn timed out | Check that the model is running |

The test sentences should **not** be copied from the aliases file. The suite is there to show that VEGA understands
what she was not taught word for word.

### With an AI agent

Two skills in `.agents/skills/` walk an agent through this part of the guide. OpenAI Codex finds them by itself when it
is started in the repository:

- `$fix-translation-wording`: find and correct what VEGA says or the app shows.
- `$test-voice-command-phrases`: run the live routing suite and improve the phrases that trigger commands.

Say what is wrong in your own words. Your wording counts, not the agent's.

---

## Adding a language

Adding the constant to `Language` makes most of the work visible: exhaustive switches stop compiling, and the i18n tests
derive their languages from the enum. **The places marked "silent" do neither.** They fall back to English and nothing
fails.

1. **`Language`**: the constant with its English and native names, `Language.of(Locale)`, and `isGameLocalized()` if the
   game has a client in it.
2. **Text**: the six bundles above, and `language.<name>` in every `gui*.properties`.
3. **`ai.brain.i18n.<code>`**: the two Java files above.
4. **Switches the compiler finds**: `AiActionAliasTextProvider`, `ResponseTextProvider`, `EventsTextProvider`,
   `MultiLingualTextProvider`, `LocalizedNumbers`, `AiActionLocalizations`, `InputNormalizerLocalizations`,
   `NumberWords`, `ParakeetSTTImpl`, `GoogleVoiceProvider`, `FrameShiftLink`, `PhraseCorrectionSuggestionDialog`,
   `StringUtls.localizedSpeechLanguageName`, `TtsFillerRules`, `SupertonicTextNormalizer`, `SpokenAbbreviations`.
5. **Silent**:
    - `SupertonicTTS.supertonicLangCode`: without it the local voice reads the language as English.
    - `SupertonicTextNormalizer.LETTER_NAMES`, how letters are said, and `ELITE_RANK_NUMBER`, the word for Elite.
    - `SpokenAbbreviations`: `SCALES` and `UNIT_WORDS` (a missing entry fails at runtime), `CREDITS` and
      `DOTTED_SCALES`.
    - `GoogleVoiceProvider.CHIRP3_HD_LANGUAGES`, if Google has those voices.
    - `NameColumns` and `FuzzySearch.subSystemLabelColumn`: the database columns.
    - `StringUtls.pluralSuffix`, if the language has more than two forms.
    - `SpokenNumbers`: number words for a spoken search radius, with their inflected forms.
    - `LanguagePage` and `LanguagePanel`: the buttons and the list the commander picks from.
6. **Database**: a new migration in the current band that adds `material_names.name_xx`, `commodities.commodity_xx` and
   `sub_system.label_xx`, and fills them. Every material needs a name. A rare good with a proper name may stay empty: it
   falls back to English.
7. **Phone app**: `values-<code>/strings.xml`, `AppLanguage.kt` and `AppStringsTest`.
8. **Tests**: `NaturalSpeechIntegrationTestXX`, mirroring the English one, and a line for the language in the tests that
   list languages by hand. Search `app/src/test` for `Language.UK` to find them.
9. **Docs**: this guide, `README.md`, `docs/FIRST_RUN_WIZARD.md` and, for the language codes FrameShift may send,
   `docs/integration/FrameShiftIntegration.md`.

Check first that all three engines cover the language: Parakeet for speech recognition, Supertonic for the voice, and
the multilingual-e5 embedding model for matching phrases. And find someone who speaks it: a translation nobody on the
team can read needs a native speaker to test it in the game before it ships.
