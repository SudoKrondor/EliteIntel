-- Crew stations: VEGA plus four AI officers per ship, each with its own voice and personality, opt-in per ship.
--
-- crewEnabled is the ship settings dialog's Crew checkbox. Off on every existing ship, so an upgrade sounds as it
-- did: with it off, VEGA speaks everything in the ship's own voice and personality (ship.voice, ship.personality),
-- which this migration does not touch.
--
-- ship_crew_station holds a station only once the commander picked something of its own for it. No row, or a NULL
-- half, means the station follows the ship's voice or personality, so a station left alone still follows VEGA when
-- the ship's voice changes later. VEGA itself is never a row, being what no row means. station is a CrewStation name.
-- See docs/CREW_STATIONS.md.
--
-- NOTE: no semicolon may appear inside these comments. Migrations are split on a semicolon at end of line before
-- comments are stripped.
ALTER TABLE ship_settings ADD COLUMN crewEnabled BOOLEAN NOT NULL DEFAULT FALSE;

CREATE TABLE IF NOT EXISTS ship_crew_station
(
    shipId      INTEGER NOT NULL,
    station     TEXT    NOT NULL,
    voice       TEXT,
    personality TEXT,
    PRIMARY KEY (shipId, station),
    FOREIGN KEY (shipId) REFERENCES ship (shipId) ON DELETE CASCADE
);
