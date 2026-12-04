-- The first-run setup wizard (docs/FIRST_RUN_WIZARD.md). One row.
-- needed - whether the wizard still has to run. 0 here, so every install that already has a database (an upgrade,
--          a reinstall, a restored backup) never sees it. The app sets it to 1 when it made the database file on
--          this start, which is a fresh install.
-- step   - the screen the wizard reached, by its FirstRunStep name, so the next start resumes there. NULL before
--          the first screen was left.
--
-- NOTE: no semicolon may appear inside these comments. Migrations are split on a semicolon at end of
-- line before comments are stripped, so one here would cut the file mid-comment and hand SQLite a
-- statement with no SQL in it.
CREATE TABLE IF NOT EXISTS first_run_wizard
(
    id     INTEGER PRIMARY KEY CHECK (id = 1),
    needed BOOLEAN NOT NULL DEFAULT 0,
    step   TEXT
);

INSERT OR IGNORE INTO first_run_wizard (id, needed, step) VALUES (1, 0, NULL);
