-- Crew remarks: an officer that speaks up unasked, about its own station, once the commander ticks Remarks on its
-- row in the ship settings dialog. Off on every officer, so nothing new is said until the commander asks for it.
-- Only spoken while the ship's crew is on (ship_settings.crewEnabled). See docs/CREW_STATIONS.md.
--
-- A row whose voice and personality follow the ship but whose remarks are on is kept: remarks is something of the
-- officer's own, like the other two.
--
-- NOTE: no semicolon may appear inside these comments. Migrations are split on a semicolon at end of line before
-- comments are stripped.
ALTER TABLE ship_crew_station ADD COLUMN remarks BOOLEAN NOT NULL DEFAULT FALSE;
