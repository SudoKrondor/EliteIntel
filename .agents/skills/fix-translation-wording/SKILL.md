---
name: fix-translation-wording
description: Find and correct wrong, unnatural or ungrammatical text in one of Elite Intel's languages - what VEGA says, what the app shows, and the phone app. Use when a native speaker reports or wants to review wording, e.g. "VEGA says X, it should be Y", "review the Polish labels".
---

# Fix translation wording

The person you are helping speaks the language. **Their wording wins** over what is in the files and over your own
opinion. You find the text, apply their correction everywhere it belongs, and keep the files valid.

Talk to them in the language they write to you in. Read `LOCALIZATION_GUIDE.md`, "Improving a language", before the
first edit: it says what each file is and the rules for all of them. `XX` below is the language code (Polish is `pl`).

## 1. Find the text

They usually quote what they heard or saw. Search for a distinctive part of it, without the numbers and names:

- `app/src/main/resources/i18n/*_XX.properties`
- `android/app/src/main/res/values-XX/strings.xml` (the phone app)

Not there word for word? It is one of these:

| What it was | Where it comes from |
|---|---|
| VEGA's own sentence | The language model wrote it, so there is nothing to correct in a file. Note it for the maintainer: what was said, what it should be, which model. |
| An announcement in changing words | "Vary the wording with AI" is on. Turn it off (Commander, Announcements) to hear the line as written, and judge that one. |
| A number in words | `NumberWords` spells it from Unicode's language data. Report it, do not patch it. |
| An amount of credits | `tts.amount.*` in `ed_events_XX.properties` |
| A material, commodity or ship subsystem | The database, filled by a file in `app/src/main/resources/db-migration/`. **Never edit an existing migration.** List the corrections for the maintainer. |

Read the English line with the same key, and search the Java code for the key, before changing it: the same words can
be a button, a heading or a spoken sentence, and each needs something else.

## 2. Correct it

- Change only the text after the first `=`. Keep the key, every `{0}` and every HTML tag.
- In a line with a `{0}`, an apostrophe is written twice (`''`). In a line without one, once.
- A line VEGA speaks must sound natural aloud, and must not assume whether the commander is a man or a woman.
- A number can be any number. If the noun changes with it, use the plural keys the line has (`.one`, `.few`, `.many`).
  If it has none, word it so that every number fits (`Skoki: {0}`). Do not invent plural keys: only `tts.amount.*` and
  the lines already split that way read them.
- Do not add or remove keys. Every language has the same ones as English.
- Correcting a term? Search for its other uses, inflected forms included, show the person the list, and change those
  they agree to. One thing should have one name throughout the app.
- The phone app quotes labels from `gui_XX.properties`. Change both.
- Unsure what a line is for? Explain where it appears and ask. Do not guess.

Phrases the commander *says* (`ai_action_aliases_XX.properties`) follow other rules: use the
`test-voice-command-phrases` skill.

## 3. Check it

```bash
./gradlew app:test --tests "elite.intel.i18n.*" --tests "elite.intel.junit.util.TTSFriendlyNumberConverterTest"
```

On Windows use `gradlew.bat`. It needs JDK 21. A test may expect the old wording word for word: say so and show it,
and update it only if the wording really was the point of the change. Never change a test just to make it pass.

To hear or see the result, build and run the app as `CONTRIBUTING.md` describes under "Getting Started".

## 4. Hand it over

Show a table: key, old text, new text, and why, in one line each. Then list what could not be fixed in a file.

Do not commit, push or open a pull request unless the person asks. If they do, follow `CONTRIBUTING.md`, and **never
add a `Signed-off-by` line yourself**: only a person can sign off, with `git commit -s`.
