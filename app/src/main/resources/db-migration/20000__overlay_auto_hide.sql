-- When the HUD overlay takes itself off screen, each the commander's choice and all off by default.
-- hudHideInMap - while the galaxy map or the system map (with its orrery) is open.
-- hudHideInStationServices - while station services are open.
-- hudHideWhenGameUnfocused - while some other window than the game has the focus.
-- The overlay stays running in every case and comes back by itself, so nothing said meanwhile is lost.
--
-- NOTE: no semicolon may appear inside these comments. Migrations are split on a semicolon at end of
-- line before comments are stripped, so one here would cut the file mid-comment and hand SQLite a
-- statement with no SQL in it.
alter table global_settings
    add column hudHideInMap boolean default false;
alter table global_settings
    add column hudHideInStationServices boolean default false;
alter table global_settings
    add column hudHideWhenGameUnfocused boolean default false;
