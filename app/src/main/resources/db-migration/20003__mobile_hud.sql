-- The phone HUD (V2.0, docs/MOBILE_HUD.md): an Android app that shows the overlay's cards on a phone on the LAN.
--
-- Shared, not in a commander file: the phones and the switch belong to the user and this PC, not to a commander.
-- Kept in the database rather than in a file of their own so a backup carries them: restored on a new PC, the
-- same certificate and tokens mean a paired phone keeps working.
--
-- mobile_hud is one row. enabled is the "Show the HUD on my phone" switch, off by default. identity is the PC's
-- certificate and its private key as a PKCS12 keystore, made the first time the switch is turned on. A phone pins
-- that certificate when it pairs.
--
-- mobile_hud_device is one row per paired phone. token_hash is the SHA-256 of the phone's token, hex, never the
-- token itself. name is what the phone calls itself. paired_at and last_seen are epoch milliseconds.
--
-- NOTE: no semicolon may appear inside these comments. Migrations are split on a semicolon at end of line before
-- comments are stripped, so one here would cut the file mid-comment and hand SQLite a statement with no SQL in it.
CREATE TABLE IF NOT EXISTS mobile_hud
(
    id       INTEGER PRIMARY KEY CHECK (id = 1),
    enabled  BOOLEAN NOT NULL DEFAULT 0,
    identity BLOB
);

INSERT OR IGNORE INTO mobile_hud (id, enabled) VALUES (1, 0);

CREATE TABLE IF NOT EXISTS mobile_hud_device
(
    token_hash TEXT PRIMARY KEY,
    name       TEXT    NOT NULL,
    paired_at  INTEGER NOT NULL,
    last_seen  INTEGER
);
