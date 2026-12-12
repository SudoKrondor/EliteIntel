-- A de-esser per Supertonic voice (2026-12-12). Some voices, mostly female, have sibilants loud enough to sound
-- harsh on good speakers, and others do not, so it is switched on voice by voice rather than for the whole cast.
-- Off for every voice to begin with: a voice already tuned keeps sounding as it did.
--
-- de_esser is 1 when the voice's sibilants are tamed, 0 when they are left as the model renders them.
--
-- NOTE: no semicolon may appear inside these comments. Migrations are split on a semicolon at end of
-- line before comments are stripped, so one here would cut the file mid-comment and hand SQLite a
-- statement with no SQL in it.
ALTER TABLE supertonic_voice_tuning
    ADD COLUMN de_esser INTEGER NOT NULL DEFAULT 0;
