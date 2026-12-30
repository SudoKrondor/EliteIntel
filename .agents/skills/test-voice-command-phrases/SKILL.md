---
name: test-voice-command-phrases
description: Test whether VEGA understands spoken commands in one language and improve the phrases that trigger them. Use when a command is not understood, the wrong command runs, or someone wants to run the NaturalSpeech suite for a language, e.g. "VEGA does not understand when I say X", "test the Polish commands".
---

# Test voice command phrases

VEGA finds the action for a sentence in two ways. A phrase from the aliases file, said word for word, runs at once.
For anything else the app offers the language model only the actions whose phrases are closest in meaning, and the
model picks one. So an action whose phrases are far from what people really say is never offered at all.

The person you are helping speaks the language: ask them how they would say it in the cockpit, and use their words
over your own. Read "Voice phrases" and "Checking your work" in `LOCALIZATION_GUIDE.md` first. `XX` is the language
code (Polish is `pl` in file names, `PL` in test names).

| File | What it holds |
|---|---|
| `app/src/main/resources/i18n/ai_action_aliases_XX.properties` | The phrases for each action |
| `app/src/main/resources/i18n/ai_action_cues_XX.properties` | Words a few actions demand before they are offered |
| `app/src/main/java/elite/intel/ai/brain/i18n/<code>/` | Repairs for words speech recognition gets wrong, and filler words |
| `app/src/test/java/elite/intel/junit/prompt/NaturalSpeechIntegrationTestXX.java` | The sentences the live test says |

## 1. Pin down the problem

For one reported sentence, get what was said, what the app wrote down (the chat log shows it), and which action ran.

- The app wrote down different words: that is speech recognition. If the same word goes wrong every time, repair it in
  `buildPhoneticMap()`. Never add a short everyday word there: it is replaced in every sentence.
- The action needs a certain situation (docked, in supercruise, on foot): it is not offered in any other. Not a fault.
- Otherwise it is the phrases. Go on.

## 2. Run the live test

It says natural sentences to the real pipeline and checks which action comes out. No key is pressed in the game.

Before the first run, tell the person and make sure of these:

- The app has been started at least once with the game. The test works on a copy of that data.
- **The app is closed.** While open, it overwrites the game situation the test sets up.
- The app has a language model set up. `gemma-4-e4b` in LM Studio on the same PC is started and stopped by the test.
  Any other local model they start themselves. **A cloud model costs them money: a full run is hundreds of requests.
  Ask before starting one.**

One action, while working on it (the method name is in the test file):

```bash
./gradlew localIntegrationTest --tests "elite.intel.junit.prompt.NaturalSpeechIntegrationTestPL.combatMode"
```

The whole language, before and after a set of changes:

```bash
./gradlew localIntegrationTest --tests "elite.intel.junit.prompt.NaturalSpeechIntegrationTestPL"
```

On Windows use `gradlew.bat`. The report is in `app/build/reports/tests/localIntegrationTest/`. A model does not
answer the same way every time: run a failure again before calling it one.

## 3. Fix a miss

| What the failure shows | What to do |
|---|---|
| The action was never offered | Add a phrase closer to how it is really said |
| A similar action was chosen | Make the two actions' phrases more distinct. Often the wrong one has a phrase that is too general |
| The action wants a cue word | Add the beginning of the word that was said to the cues file |
| The turn timed out | The model is not running or too slow. Not a phrase problem |

- Lower case, no punctuation inside a phrase: a comma starts the next one.
- A few different phrases beat many variations of one. Do not add one for every sentence that fails.
- Never give the same phrase to two actions.
- Keep parameters such as `{key:X}` exactly, braces included.
- Keep the on and off phrases of an on/off action as they are marked in English.
- Add negated phrases ("nie ...", "przestań ...") sparingly: they attract every other negated sentence.
- **Do not copy a test sentence into the aliases, or an alias into the test.** The test is there to show that VEGA
  understands what she was not taught word for word.
- Change a test sentence only if the person says nobody would say it that way.

## 4. Check and hand over

```bash
./gradlew app:test --tests "elite.intel.i18n.*" --tests "elite.intel.ai.brain.i18n.*" --tests "elite.intel.ai.brain.vega.prompt.*"
```

Then run the live test again for each action you changed and for the ones it was confused with. Report the results
before and after, each phrase added or removed, and what still fails.

Do not commit, push or open a pull request unless the person asks. If they do, follow `CONTRIBUTING.md`, and **never
add a `Signed-off-by` line yourself**: only a person can sign off, with `git commit -s`.
