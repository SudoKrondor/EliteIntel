-- The commander's pronunciation list (2026-12-05, issue 139): words the local voice says wrong, and how to say them.
-- Edited in the Pronunciation dialog under Services, never in a file. See docs/PRONUNCIATION.md.
--
-- Shared, not in a commander file: the list belongs to the user, like the wake and sleep words.
--
-- language is a Language constant name, the voice language the entry is for. written is the word as the commander
-- typed it, spoken how the voice should say it. match_key is written in lower case with a hyphen counted as a space,
-- which is how two entries for the same word are told apart (Pronunciation.key).
--
-- NOTE: no semicolon may appear inside these comments. Migrations are split on a semicolon at end of line before
-- comments are stripped, so one here would cut the file mid-comment and hand SQLite a statement with no SQL in it.
CREATE TABLE IF NOT EXISTS pronunciation
(
    language  TEXT NOT NULL,
    match_key TEXT NOT NULL,
    written   TEXT NOT NULL,
    spoken    TEXT NOT NULL,
    PRIMARY KEY (language, match_key)
);
