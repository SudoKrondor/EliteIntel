# Pronunciation

**Status:** building, 2026-12-05, on `V2.0-pronunciation`. Asked for in issue #139.

The commander keeps a list of words the local voice says wrong, each with the way it should be said: "Gray" said
as "Grey", "Achenar" as "ack en ar". The list is edited in a dialog, never in a file, and it is applied just before
Supertonic speaks, so nothing else in the app ever sees a respelling.

It opens from **Services → Speech**, the **Pronunciation…** button beside **Voice Tuning…**.

---

## Why

Supertonic misreads some words: system names, carrier and ship names, commodities. Until now the only fixes were
written into the code (the Italian respellings in `SupertonicTextNormalizer`), so a commander who heard a word come
out wrong could do nothing about it until an update.

The issue asked for a text or JSON file in the app data folder. Not that: many commanders are not technical, and a
file they break gives them a worse voice than the one they were fixing. A dialog lets only valid entries in.

---

## Decisions

| Question | Decision |
|---|---|
| Name | "Pronunciation…". "Dictionary" reads as the words the microphone listens for, and "Phonetic corrections" sounds technical. |
| Engines | **Supertonic only**: VEGA when Supertonic speaks for her, and every radio voice, which is always Supertonic. Never Google: it pronounces far better, and a respelling made to fix Supertonic would make Google say the word wrong. |
| Language | One list per voice language. The dialog opens on the app language, and a selector switches to another: a commander may play a Russian game client with a Ukrainian app, and the radio then speaks Russian. An entry is applied only when the voice speaks its language, because a respelling is written for one language's sounds. |
| Storage | The shared database, table `pronunciation` (migration `20002`). It is the user's, like the wake and sleep words, not a commander's. No file, no import or export. It is backed up with the rest of the database by Backup Settings and Data. A row a later version cannot read (a language since removed, text a stricter rule refuses) is skipped and logged: it costs that respelling, never the voice. |
| Capitals | The respelling is handed to the voice in lower case, with its first letter raised when the word in the text began with a capital. Two to four capitals in a row are spelled out by Supertonic ("EN" is "ee en"), so a respelling written "ak-EN-ar" would come out wrong. The cost: capitals cannot force spelling. A commander who wants letters writes them out ("ell tee tee"). |
| Built-in fixes | The Italian respellings stay in code: they carry the wake-word full stop and have their own tests. The commander's list runs first, so it can override them. |

---

## Where it runs

`SherpaOnnxTTS.onVoiceProcessEvent`, once per request, in the request's language:

1. `StringUtls.sanitizeTts` cleans the text.
2. The AI log is sent the cleaned text. **The respelling never reaches it.**
3. `SpeechEmotes` writes VEGA's emote (radio has none).
4. **The pronunciation list is applied.**
5. The text is split into sentences, and each is read through `SupertonicTextNormalizer`, then `RussianStress`.

Before the normalizer, so "GRAY" is swapped before the acronym rule sees it, digits in a respelling are still read in
the voice's language, and a Russian respelling still gets its stress.

It is not applied to:

- **Google.** See Decisions.
- **A local voice audition** (`LocalVoiceAuditionEvent`): the Hear buttons in the dialog, the voice tuning test and
  the first-run wizard's test voice. An audition plays its text exactly as written, which is what lets the dialog
  play a word as the voice says it without the list.
- The AI log, the HUD, LLM prompts and anything stored.

---

## Matching

- **Whole words only.** "Gray" is not found inside "Grayson". The edges are the normalizer's: a letter, mark, digit
  or underscore continues a word, anything else ends it. So "Gray's" becomes "Grey's".
- **Case is ignored.** "Gray", "GRAY" and "gray" are all found.
- **A hyphen and a space are the same** between the words of an entry. `sanitizeTts` has already turned "Lave-Two"
  into "Lave Two" by the time the list sees it, and the commander may type either. A straight and a curly apostrophe
  are the same too, since the LLM writes the curly one.
- **Never inside an emote tag.** An entry "laugh" leaves `<laugh>` alone.
- **The longest entry wins** where two start at the same word: "Lone Wolf" before "Wolf".
- **One pass.** A respelling is never searched again, so "Gray → Grey" beside "Grey → Gray" cannot loop or chain.

---

## What can be typed

Letters, digits, accent and stress marks, apostrophe, hyphen and space. The same characters the wake and sleep words
keep (`VoiceGateWords`).

Anything else is dropped as it is typed or pasted, so there is never an error to read. The excluded characters are
the ones the speech pipeline acts on:

| Characters | What they would do |
|---|---|
| `. ! ?` | End a sentence, and every dot is turned into a space before the voice. |
| `:` | Becomes " - ". |
| `" * _ ~ [ ]` and backticks | Stripped as Markdown. |
| `< >` | Start an emote tag. |

The database needs no filtering of its own: every value is bound as a parameter.

On save the text is put in Unicode NFC, runs of spaces become one, and spaces and hyphens at either end are dropped.
A hyphen with a space on one side only is the one form the voice could still read as "minus", so "-ar" is saved as
"ar". Then:

- The word and its respelling must each contain a letter.
- A word already in that language's list is not added twice. Saving it selects the row that has it and keeps what
  was typed, so a second Save changes that row.

A hyphen in a respelling is read as a space, like every hyphen that joins two words: Supertonic can read a bare
one as "minus". "ak-en-ar" is said "ak en ar".

A respelling may be the word itself. "NASA → nasa" is a real entry: the capitals that were spelled out ("en ay es
ay") reach the voice as "Nasa", which it reads as a word.

The word is at most 60 characters, the respelling 120.

---

## The dialog

```
┌ PRONUNCIATION ───────────────────────────────────── ✕ ┐
│ [Search                          ]   [English      ▾]  │
│ ┌──────────────────────────┬─────────────────────────┐ │
│ │ WORD                     │ SAY IT AS               │ │
│ │ Achenar                  │ ack en ar               │ │
│ │ Gray                     │ Grey                    │ │
│ └──────────────────────────┴─────────────────────────┘ │
│ Word       [Achenar          ]  [▶ Hear]               │
│ Say it as  [ack en ar        ]  [▶ Hear]               │
│                            [New] [Delete] [Save]       │
│ ⓘ Write the word the way it sounds, then hear it.      │
│                                              [Close]   │
└────────────────────────────────────────────────────────┘
```

- The table is read-only and sorted by word. Clicking a row loads it into the fields below, where it is edited. No
  editing inside the cells, where Swing only keeps an edit once Enter is pressed.
- The search filters both columns as it is typed. The selector shows another language's list.
- **Save** writes at once, like the Voice Tuning sliders, so **Close** is the only way out. Saving with a row
  selected changes that row; **New** clears the fields for a new one. **Delete** removes the selected row and
  leaves its text in the fields, so a slip is undone by pressing Save.
- A Save that finds a problem says so in the banner under the buttons, where the hint is otherwise shown.
- **Hear** beside the word plays it as the voice says it today, without the list. Beside the respelling it plays
  what the voice will say instead. Both speak VEGA's Supertonic voice, in the selected language.

---

## In a support bundle

A respelling reaches the voice and nothing else, and the list lives in the database, which a bundle does not carry.
So a bundle carries `pronunciation.txt` (`PronunciationReport`), written when it is saved:

- whether the list reaches VEGA: it does only while Supertonic is her voice. With Google it reaches the radio alone;
- every entry, by language, as stored;
- how many lines Supertonic spoke since the app started, by language, and how many of them the list changed. A
  correction that never fires because the voice speaks another language than the entry shows here;
- the last 20 lines it changed, newest first, in local time like the application log: the words matched, what each
  became, and the line the voice was given (cut at 200 characters). An entry that catches more than was meant shows
  here.

The counts and the lines are kept in memory (`PronunciationTrail`) and are gone at restart. Auditions are not run
through the list, so they are not counted.

---

## Not part of this

- Words the microphone mishears. That is speech recognition, a different list.
- Google.
- Patterns or wildcards: an entry is a word or phrase, nothing else.
- Phonetic alphabets (IPA) or SSML: Supertonic reads neither.

---

## Code

| Piece | Where |
|---|---|
| One entry, its cleaning and its rules | `elite.intel.ai.mouth.Pronunciation` |
| One language's list, and the respelling | `elite.intel.ai.mouth.PronunciationList` |
| Storage and the in-memory copy | `PronunciationManager`, `PronunciationDao`, `20002__pronunciation.sql` |
| Where it is applied | `SherpaOnnxTTS.respelledForVoice`, from `onVoiceProcessEvent` |
| The dialog | `elite.intel.ui.dialog.PronunciationDialog` |
| What the support bundle carries | `PronunciationTrail` (`elite.intel.ai.mouth`), `elite.intel.ui.support.PronunciationReport` |
