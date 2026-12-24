-- The announcement switches that had no setting of their own (2026-12-23). Commander, Announcements groups every line
-- the app speaks unasked by what it is about, and each group has a switch over the ones inside it.
--
-- One row per switch the commander has moved. No row means on, because every one of these lines was spoken before it
-- had a switch. switch_key is the name the Announcement or AnnouncementGroup enum gives it, so a new announcement
-- needs no migration.
--
-- The announcements that already had a setting keep it where it was, in user_preferences and global_settings.
--
-- user_preferences.is_navigation_announcement_on and user_preferences.radarAnnouncementOn are no longer read: no line
-- was ever tied to them. The columns stay, because V2.0 still reads them and a tester moves one database between the
-- two versions.
--
-- NOTE: no semicolon may appear inside these comments. Migrations are split on a semicolon at end of line before
-- comments are stripped, so one here would cut the file mid-comment and hand SQLite a statement with no SQL in it.
CREATE TABLE IF NOT EXISTS announcement_switch
(
    switch_key TEXT PRIMARY KEY,
    is_on      INTEGER NOT NULL
);
