-- The commander's own wake, sleep and bypass words, set on Services' Push To Talk and Other Settings tab.
--
-- They belong to the user rather than to a commander, like the push-to-talk button beside them, so they live
-- in game_session and not in a commander file.
--
-- Empty means the built-in phrases of the app language. A word set here replaces them for its role: the wake
-- word is then the only phrase that wakes a sleeping VEGA, the sleep word the only one that puts her to sleep,
-- and the bypass word the only prefix, beside VEGA's own name, that passes an order to a sleeping VEGA.
--
-- NOTE: no semicolon may appear inside these comments. Migrations are split on a semicolon at end of line before
-- comments are stripped, so one here would cut the file mid-comment and hand SQLite a statement with no SQL in it.
ALTER TABLE game_session
    ADD COLUMN wakeWord TEXT NOT NULL DEFAULT '';
ALTER TABLE game_session
    ADD COLUMN sleepWord TEXT NOT NULL DEFAULT '';
ALTER TABLE game_session
    ADD COLUMN bypassWord TEXT NOT NULL DEFAULT '';
