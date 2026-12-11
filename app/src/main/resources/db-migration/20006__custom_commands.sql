-- Custom commands (V2.0, docs/CUSTOM_COMMANDS_STORAGE.md): moved out of custom-commands/custom_commands.json, where
-- an id written in the file travelled with exports and imports and let several commands share one.
--
-- Shared, not in a commander file: the commands belong to the install and its user, not to a game account.
--
-- custom_command is one row per command. id is SQLite's, never read from a file. AUTOINCREMENT so an id is never
-- handed out twice, even after the newest command is deleted. action_key is the routing token, NULL while the command
-- is parked (kept and shown, never run, until the user gives it a key of its own). A unique index lets any number of
-- rows hold NULL, so every real key stays unique. No COLLATE NOCASE: a key is lowercase letters, digits and
-- underscores only, so two keys never differ by case alone.
--
-- custom_command_step is one row per step, in order. type is the CustomCommandStep.Type name, with no CHECK so a new
-- step type needs no table rebuild. Deleting a command deletes its steps.
--
-- custom_command_legacy_move records each old commands file moved in, by the SHA-256 of its bytes, in the same
-- transaction as the move, so a file whose rename was lost to a crash is not moved twice. moved_at is epoch
-- milliseconds.
--
-- NOTE: no semicolon may appear inside these comments. Migrations are split on a semicolon at end of line before
-- comments are stripped, so one here would cut the file mid-comment and hand SQLite a statement with no SQL in it.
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
