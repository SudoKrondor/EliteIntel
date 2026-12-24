-- The groups of checkboxes the user has folded away (2026-12-23), so a page looks the way it was left. The Announcements
-- page is the first to have them.
--
-- One row per folded group, keyed by its label's name in the gui bundle. No row means open, because a page nobody has
-- touched shows everything it has. Any page of toggles can join with no migration.
CREATE TABLE IF NOT EXISTS folded_groups
(
    group_key TEXT PRIMARY KEY
);
