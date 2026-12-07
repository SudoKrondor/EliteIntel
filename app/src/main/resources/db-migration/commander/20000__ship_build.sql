-- Each ship's latest build, for the fleet grid's DPS column.
--
-- ship_loadout holds only the ship being flown. This keeps the newest build of every ship the commander has
-- boarded, keyed by the game's ShipID, written wherever ship_loadout is (a Loadout, live or replayed, and an
-- engineering craft). A ship not boarded since has no row and the grid shows nothing for it. Old journals are
-- not read back for this.
--
-- NOTE: no semicolon may appear inside these comments. Migrations are split on a semicolon at end of line before
-- comments are stripped.
CREATE TABLE IF NOT EXISTS ship_build
(
    shipId INTEGER PRIMARY KEY,
    json   TEXT NOT NULL
);
