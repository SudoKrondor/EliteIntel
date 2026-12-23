-- Headphones mode (2026-12-22). Hands-free, VEGA drops whatever the microphone hears while she or the radio is
-- speaking, apart from the exact interrupt phrase, because on speakers the microphone hears her own voice and would
-- take it for an order. A commander on headphones has no such echo, and with this switch on anything they say over
-- her that transcribes to words stops her and goes on as an order, just as it does under push-to-talk.
-- Mission-critical callouts still finish. Noise that makes no words still interrupts nothing.
--
-- headphonesMode is 1 when it is on. Off for everyone to begin with: it is only safe on headphones, and the app
-- cannot tell headphones from speakers.
--
-- NOTE: no semicolon may appear inside these comments. Migrations are split on a semicolon at end of line before
-- comments are stripped, so one here would cut the file mid-comment and hand SQLite a statement with no SQL in it.
ALTER TABLE game_session
    ADD COLUMN headphonesMode INTEGER NOT NULL DEFAULT 0;
