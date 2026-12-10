-- The user's category for a bookmark, such as Exobiology or Trade, set on the Bookmarks page of the Commander tab.
--
-- NULL when the bookmark has none. One category per bookmark, at most 50 characters (LocationBookmark.MAX_CATEGORY_LENGTH),
-- kept as typed apart from surrounding and repeated spaces. Two spellings that differ only in case are one category,
-- kept under the spelling already in use. A category never makes a bookmark unique - two bookmarks of one place are
-- still duplicates.
-- See docs/LOCATION_BOOKMARKS.md.
--
-- NOTE: no semicolon may appear inside these comments. Migrations are split on a semicolon at end of line before
-- comments are stripped.
ALTER TABLE location_bookmark
    ADD COLUMN category TEXT;
