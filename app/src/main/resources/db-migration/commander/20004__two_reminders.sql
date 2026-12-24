-- Two reminders instead of one. Row 1 is the errand the app leaves when it plans a trip (a trade leg, a search, a
-- mission). Row 2 is the commander's own, from "set reminder", which every errand used to overwrite.
--
-- Only "set reminder" ever stored a reminder with no star system, so such a row is the commander's and moves to row 2.
--
-- fromTrade marks an errand left by a leg of the trade route, or by the trade found along a plotted route. A sale that
-- leaves no leg to fly finishes the trade and clears that errand, and no other. An errand stored before this column is
-- not marked - it is kept until it is replaced or cleared.
--
-- NOTE: no semicolon may appear inside these comments. Migrations are split on a semicolon at end of line before
-- comments are stripped.
ALTER TABLE destination_reminder ADD COLUMN fromTrade BOOLEAN NOT NULL DEFAULT FALSE;

UPDATE OR REPLACE destination_reminder SET id = 2 WHERE id = 1 AND starSystem IS NULL;
