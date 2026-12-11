# Custom Commands in the Database

**Status:** V2.0, built on `V2.0-migrating-custom-commands-storage` (2026-12-11). Decided with Krondor the same day:
the fix goes into V2.0 alone, with no interim V1.2 patch, so the commanders' files are moved once, in one place, and
tested once.

Custom commands move out of `custom-commands/custom_commands.json` into the shared database, where SQLite assigns
each command its id. Every commander's existing file is moved into the database the first time V2.0 starts.

---

## Why

Custom commands have been stored as a JSON file since V1.1. The file's `id` is a UUID the editor makes, and it travels
with the command: into exports, into backups, and back in through import, which keeps whatever `id` the file carries.
Nothing stops two commands from sharing one, and the Custom Commands tab edits and deletes by id.

What V1.1 and V1.2 do today (checked against `V1.2` and `v-1.1.0034`):

| Case | How it arises | What the commander sees and gets |
|---|---|---|
| Same id, different action keys | Import keeps the file's id and only checks the action key, so re-importing a pack after editing one of its commands, or importing two packs made from the same original, adds a second command with the first one's id. Copying an entry by hand in the file does the same. | The loader keeps both, the tab shows both, and each runs on its own phrases. **Delete** removes both. **Edit** replaces both with the edited copy (`CustomCommandsTabPanel:383` on `V1.2`), which leaves two identical commands, and the next start drops one. |
| Same action key | V1.2's import replaces the set with the file and never checks the file against itself, so a file with two entries of one key goes live as is. | In the session of the import, the tab shows both and the **last** one runs for either command's phrases (`contributeToHandlerMap` overwrites), and the LLM is offered two tools of one name. After a restart the loader keeps the **first** and hides the second, which survives only in the file until the next save rewrites it away. |

V2.0's import already rejects an incoming id that matches one the commander has (`004c13b43`, 2026-12-05). That only
covers imports. The cause is that an id read from a file is trusted.

---

## Decisions

| Decision | Choice | Why |
|---|---|---|
| Where the fix goes | V2.0 only | One migration, tested once with V2.0, rather than touching about 650 commanders' data in a maintenance release |
| Where the commands live | The shared database (`database.db`) | They belong to the install, not to a game account |
| Who assigns ids | SQLite (`INTEGER PRIMARY KEY`) | An id never leaves the database, so no file can bring one in |
| Ids in exported files | A new random UUID per command per export, ignored by V2.0 on import | V1.2's import rejects an entry with no `id`, and V1.2 commanders should still be able to import V2.0 packs. Drop it once V1.2 is end of life. |
| Same id, different content, in the old file | Both moved, each gets its own id | Both are commands the commander has and uses |
| Same action key in the old file | The second one is moved **parked**: it has no key, never runs, and is flagged in the tab | The commander meant to have it, and V1.2 hid it without saying so |
| What happens to the old file | Renamed to `custom_commands.v1.json` and never deleted | The original stays recoverable, and a renamed file is not read again |
| Near-identical action keys | Refused on save and flagged on load, by a fixed word-set rule (below) | Two tools named nearly alike defeat the reflex and leave the LLM to guess |
| Phrases in their own table | No, not now | The pipeline works with the comma-separated phrase group, and a case-insensitive index in SQLite folds only ASCII |
| Similarity of phrases by meaning (embedding model) | No, not now | Antonyms such as "lights on" and "lights off" score as near-identical, so it would wrongly flag real command pairs |

---

## Storage

### Tables

Migration `20006__custom_commands.sql` in the shared tree (`db-migration/`):

```sql
CREATE TABLE IF NOT EXISTS custom_command
(
    id          INTEGER PRIMARY KEY AUTOINCREMENT,
    action_key  TEXT UNIQUE,
    name        TEXT NOT NULL,
    description TEXT NOT NULL DEFAULT '',
    phrases     TEXT NOT NULL
);

CREATE TABLE IF NOT EXISTS custom_command_step
(
    custom_command_id INTEGER NOT NULL REFERENCES custom_command (id) ON DELETE CASCADE,
    position          INTEGER NOT NULL,
    type              TEXT    NOT NULL,
    binding_id        TEXT,
    duration_ms       INTEGER NOT NULL DEFAULT 0,
    text              TEXT,
    raw_key           TEXT,
    raw_key_modifier  TEXT,
    PRIMARY KEY (custom_command_id, position)
);

CREATE TABLE IF NOT EXISTS custom_command_legacy_move
(
    file_sha256 TEXT PRIMARY KEY,
    moved_at    INTEGER NOT NULL
);
```

- **`action_key` NULL means parked.** SQLite's unique index lets any number of rows hold NULL, so every real key stays
  unique while several commands can wait for one. A parked command is the only thing NULL means here.
- **A plain `UNIQUE`, no `COLLATE NOCASE`.** `CustomCommandValidator.SAFE_ID` allows lowercase letters only, so two
  keys never differ by case alone.
- **`AUTOINCREMENT`** so an id is never handed out twice, even after the newest command is deleted. A log line or a
  support bundle that names an id then always means one command.
- **Steps get their own table**, not a JSON column: nothing in the database is stored as JSON. `type` is the
  `CustomCommandStep.Type` name. No `CHECK` on it, because adding a step type would then need the table rebuilt.
- **Order in the tab is `id` order**, which is the order the commands were added. Restore from backup inserts in the
  file's order.
- **`custom_command_legacy_move`** records each old file moved, by its SHA-256, in the same transaction as the move
  (see [The one-time move](#the-one-time-move)).
- No semicolon in the migration's comments (see CLAUDE.md, Database).

### Code

| Today | Becomes |
|---|---|
| `CustomCommandRepository` (reads and writes the JSON file) | `CustomCommandDao` (JDBI SQL object) and `CustomCommandManager` (every read and write, each command and its steps in one transaction). The old-parameter cleanup moves into `CustomCommandExportImportService.parse`, the one reader of the file format; the `.bak` fallback, into `LegacyCustomCommandMove`, used only by the move. |
| `CustomCommandDefinition.id`: a UUID string, never null | `Long`, null until the command is saved. `actionKey` may be null (parked). The 5-argument constructor that copies the id into the action key goes; only the move still needs that fallback, for V1.1 entries with no `actionKey`. |
| The tab rewrites the whole list on every change | Add, edit and delete call the manager for one row by id. Restore from backup replaces every row in one transaction. Then the registry reloads from the database. |
| `CustomCommandRegistry.getCustomCommands()` | `all()` for the tab, export and backups, and `routable()` (commands with a key) for everything that runs: `contributeToHandlerMap`, `contributeToActionMap`, `GameToolCandidates`, `IntelActionTypeResolver`, the built-in commands tab, and the controls handed to `BindingsMonitor.useCustomCommandControls`. A parked command never runs, so its controls are not counted as ones VEGA needs bound. `ReflexResolver.spokenWords` keeps `all()`: those words only stop a transcript being repaired onto a built-in alias, and a parked command's phrases are still words the commander says. |
| `CustomCommandEditorDialog` makes a UUID and shows it read-only | No id is made or shown. |
| `CustomCommandKeyDeriver.uniquify` and `deriveUniqueKey` | Removed. Nothing in production calls them (the key generator already refuses a taken key, `CustomCommandKeyGenerator:132`), and their `_2` numbering is the near-identical key this spec forbids. |

---

## Files never carry identity

- **Import ignores any `id` in the file.** "Already exists" and "duplicate in file" compare action keys only. The id
  check added on 2026-12-05 (`sameCommand` in `CustomCommandExportImportService`) goes.
- **Export writes a new random UUID as `id`** for each command, for V1.2's sake only. Two exports of one command carry
  different ids, which is harmless because nothing in V2.0 reads them.
- **Export leaves out parked commands**, and the export dialog says how many it left out and why. A command with no key
  is not one anybody else can import.
- **Backups before an import or restore** (`custom-commands/backups/`) are written in the export format, parked
  commands included with no `actionKey`, so a restore brings them back as they were.
- **Restore from backup** parks an entry that has no `actionKey`, instead of rejecting it. Import of a shared file
  still rejects it.
- The shipped `custom-commands/external-camera.json` keeps its `id`, which V1.2 needs. V2.0 ignores it.

---

## The one-time move

### When it runs

At startup, after `Database.init()` has applied the migrations and the built-in command and query registries have
loaded, whenever `custom-commands/custom_commands.json` exists: `App` calls `CustomCommandRegistry.moveLegacyFileAndLoad()`, which runs `LegacyCustomCommandMove` and then
reads the set. `CustomCommandRegistry.load()` alone only reads the database, so a test that loads the registry can
never rename a developer's own file (an early build did exactly that).

The built-in registries come first because the move parks a command whose key is a built-in command's id, and those
ids are only known once the registries have loaded. `LegacyCustomCommandMove.runIfPresent` refuses to run before
then, so a reordered start fails on the first run rather than storing such a command able to run.

The file being there is the trigger, rather than a setting, so these are covered with no extra code:

- a V1.2 commander's first V2.0 start;
- a V1.2 **Backup Settings and Data** zip restored into V2.0. The restore replaces both the database and the
  `custom-commands` folder (it is not one of `AppDataArchive.MERGED_FOLDERS`), so the next start finds the V1.2 file
  beside a database with empty tables, and moves it.

### Steps

1. Read the file. If it cannot be read or parsed, try `custom_commands.json.bak`, as V1.2's loader does.
2. If neither can be read, move nothing and leave both files as they are, so a fixed file moves on a later start. Tell
   the commander (see [Report](#report)).
3. If the file's SHA-256 is already in `custom_command_legacy_move`, the move happened and only the rename was lost
   (a crash between the two). Skip to step 6. Without this, a second run would find every key taken and park every
   command.
4. Apply the old-parameter cleanup (`RUN_COMMAND` steps, `${param}` in SPEAK text, `{name:type}` in phrases, the
   `parameters` array), as V1.2's loader does today.
5. In one transaction: insert the commands by the rules below, in the file's order, and record the file's SHA-256.
6. Rename the file to `custom_commands.v1.json`. If that name is taken (a second V1.2 restore, say), add the time:
   `custom_commands.v1-<yyyyMMdd-HHmmss>.json`. Never delete it. Leave `custom_commands.json.bak` where it is.

If the database fails at any of these steps, the move stops there: the file is left in place for a later start, the
commander is told (see [Report](#report)), and the app starts without those commands. A one-time move never stops the
app from starting. Had the transaction already committed, the recorded SHA-256 makes the next start only rename the
file.

### Rules

Every entry that can be stored is moved. Problems become flags in the tab rather than lost commands, so the commander
sees at least what V1.2 showed them, and the command V1.2 hid.

| Entry | Result |
|---|---|
| Blank name, blank phrases, no steps, or a step missing what its type needs (`CustomCommandDefinition.validate`) | **Left behind** in `custom_commands.v1.json` and named in the report. V1.2 never loaded these either. |
| Identical to an earlier entry in everything but `id` | Moved **once** |
| Same `id` as an earlier entry, different content | Moved as **its own command** |
| Action key taken by an earlier entry, or by a command already in the database (even one this version cannot read, such as a row with a step type a later version added) | Moved **parked** |
| Action key equal to a built-in command's id | Moved **parked**. V1.2's handler map already skipped it, so it never ran. |
| Action key that fails the key format (`SAFE_ID`, length) | Moved **parked**. The command is usable once it has a key. |
| No `actionKey` (early V1.1) | The `id` is the key, as V1.2 reads it, then the rules above apply |
| A phrase that an earlier command also has | Moved, **flagged**. The phrase stays with the earlier command, as the action map already does. |
| A phrase equal to a built-in alias in the current language | Moved, **flagged**. The action map skips the phrase, as it already does. |
| An action key [near-identical](#near-identical-action-keys) to another command's | Moved, **flagged**. It ran in V1.2 under its own key, so it is not parked. |

### Report

- Spoken once after the move, only when something needs the commander: "*N* custom commands need your attention, see
  the Custom Commands tab", and/or "*N* custom commands could not be moved, see the log". Nothing is said when every
  command moved cleanly.
- When the file or its `.bak` cannot be read, or the database could not store the commands, that is said instead, and
  the file stays for the next start.
- The app log names each command left behind (with the reason) and each command parked or flagged.
- New speech and GUI keys go into all nine bundles.
- The existing `speech.customCommandsRestoredFromBackup` stays for the `.bak` case.
- `CustomCommandLoadAnnouncement`'s "skipped on load" lines go: a database row cannot fail to load the way a file
  entry could.

---

## Needs attention

Worked out from the commands and the built-ins every time the registry loads, and again when the app language
changes, because built-in aliases are per language. Never stored, so it cannot go stale.

| Reason | Shown as | Runs? |
|---|---|---|
| Parked: no action key | "Needs a new key before it can run. Open it and press Generate. If a phrase is flagged as another command's, change it first." One sentence for every cause: why it was parked is not stored, and a phrase that clashes is flagged on its own line below. | No |
| A phrase is a built-in alias | "'*phrase*' is a built-in command's phrase and is ignored" | Yes, without that phrase |
| A phrase belongs to another command | "'*phrase*' also belongs to *other command* and is ignored here" | Yes, without that phrase |
| Key near-identical to another command's | "Its key is almost the same as *other command*'s" | Yes |

- **Commands tab:** a flagged row shows its first reason in the warning colour in place of the phrase text, and a line
  above the table counts the flagged commands. Text only, no icon (see the decision against small icons in the
  navigation, 2026-11-06).
- **Editor:** every reason is listed at the top. A parked command opens with the key label empty, and Save refuses it
  ("Action key is required.", the editor's usual check, as for a new command) until Generate has given it a key. Because the editor's exact-phrase check still applies, the commander
  has to change phrases that match another command before a key can be made, which fixes the cause and not only the
  key.
- **Saving** requires a command to pass every editor rule, so saving clears its flags. Flags on commands the
  commander does not touch stay until they do.

---

## Near-identical action keys

Two keys are **near-identical** when their word sets are equal after:

1. splitting on `_`;
2. dropping filler words: `an`, `the`, `my`, `our`, `your`, `me` (keys are English, from the generator). Not `a`:
   a letter names things in the game (fire group A), so `select_fire_group_a` is not `select_fire_group`;
3. ignoring word order.

They are also near-identical when one key's word set is the other's plus **one number**. That catches the `_2` keys V1.1
made with `uniquify`, while `select_fire_group_2` and `select_fire_group_3` stay distinct: both have a number, and the
numbers differ.

So `deploy_landing_gear`, `deploy_the_landing_gear`, `landing_gear_deploy` and `deploy_landing_gear_2` are one key.
`lights_on` and `lights_off` are two.

**Where it applies:**

- **Key generation:** `CustomCommandKeyGenerator.isTaken` uses the rule instead of an exact match, against the other
  custom commands' keys and the built-in command ids. The refusal message names the command the key matches.
- **Editor validation** (`CustomCommandValidator.validateIdentity`): the same rule, so a key cannot reach the database
  by any other path.
- **Import:** an entry whose key is near-identical to an existing command's, or to an earlier entry's in the same
  file, is rejected and names the other command. Restore from backup flags rather than rejects, so a backup comes back
  whole.
- **Load:** flagged (see [Needs attention](#needs-attention)).

Not enforced by the database: commands moved from an old file may already hold near-identical keys, and they must be
able to coexist, flagged, until the commander edits them.

---

## Everything else that used the file

| Place | Change |
|---|---|
| Support bundle (`SupportBundle`, `AiTabPanel.customCommandsFile`) | Writes the commands from the database as text instead of copying the file: id, key or "parked", name, phrases, steps, needs-attention reasons. Copies `custom_commands.v1.json` too while it exists, since that is what a support case about the move needs. |
| `AppPaths.CUSTOM_COMMANDS_FILE_NAME`, `getCustomCommandsFilePath` | Kept for the move only, renamed `LEGACY_CUSTOM_COMMANDS_FILE_NAME` and `getLegacyCustomCommandsFilePath` |
| `AppPaths.getCustomCommandsBackupDir` | Unchanged |
| `AppDataArchive.FOLDERS` | Keeps `custom-commands` (the backups and the `v1` file). The commands themselves travel in the database snapshot. |
| CLAUDE.md, `elite.intel.appdata` row | "custom commands" in the zip now means the database plus the backups folder |
| `ShippedCustomCommandFilesTest` | Unchanged: shipped packs are still JSON files commanders import |

---

## Tests

- **Migration:** `MigrationLayoutTest` passes with the new tables in the shared tree. Deleting a command deletes its
  steps (foreign keys are on).
- **Manager:** add, edit and delete touch one row by id. Two rows with one key are refused by the database. Any number
  of parked rows coexist.
- **The move** (`LegacyCustomCommandMoveTest`, on in-memory SQLite and a temp folder):
  - every row of the [Rules](#rules) table, one case each;
  - a corrupt main file with a good `.bak`; both corrupt, which leaves both files untouched;
  - the old-parameter cleanup still applied;
  - the rename, including a taken `custom_commands.v1.json`;
  - a crash after the commit and before the rename, which must not park everything on the next start;
  - no file, which does nothing.
- **Import and export:** an incoming `id` changes nothing. Export writes a UUID per command and leaves parked ones out.
  A backup round-trips parked commands. Near-identical keys are rejected on import.
- **Near-identical rule:** the examples above, plus filler words, order, one trailing number, and two different
  numbers.
- **Registry:** a parked command reaches none of the handler map, action map, tool list, reflex or bound-controls list.
- Run the full `app:test` after the change: the registry feeds the routing code.

---

## Out of scope

- Any V1.2 change. V1.2 commanders keep the bug until they move to V2.0.
- A phrase table with a unique index.
- Flagging phrases that are close in meaning.
- Dropping the throwaway `id` from exports: later, once V1.2 is end of life.
