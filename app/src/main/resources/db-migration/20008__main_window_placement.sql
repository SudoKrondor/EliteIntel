-- Where the main window was left (2026-12-12). Windows does not put a Java app's window back where it was closed,
-- so the app opened centred on the main screen every time, and a commander who keeps it on a second screen had to
-- drag it over on every start.
--
-- The window's normal (not maximized) bounds, in the desktop's coordinates, and whether it was maximized.
-- mainWindowWidth 0 means the window was never placed, and it opens centred as before. A place on a screen that is
-- no longer there is ignored at startup, and the row is left as it is until the window is moved again.
--
-- NOTE: no semicolon may appear inside these comments. Migrations are split on a semicolon at end of line before
-- comments are stripped, so one here would cut the file mid-comment and hand SQLite a statement with no SQL in it.
ALTER TABLE game_session
    ADD COLUMN mainWindowX INTEGER NOT NULL DEFAULT 0;
ALTER TABLE game_session
    ADD COLUMN mainWindowY INTEGER NOT NULL DEFAULT 0;
ALTER TABLE game_session
    ADD COLUMN mainWindowWidth INTEGER NOT NULL DEFAULT 0;
ALTER TABLE game_session
    ADD COLUMN mainWindowHeight INTEGER NOT NULL DEFAULT 0;
ALTER TABLE game_session
    ADD COLUMN mainWindowMaximized INTEGER NOT NULL DEFAULT 0;
