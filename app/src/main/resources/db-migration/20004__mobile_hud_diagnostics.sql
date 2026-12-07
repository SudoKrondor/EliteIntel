-- What each paired phone last told the PC about itself and its way there, as the JSON object of its hud.hello
-- (see docs/integration/MobileHudProtocol.md, "Diagnostics"), with the app version added. Read only by the support
-- bundle. Null for a phone that has not connected since this column was added.
ALTER TABLE mobile_hud_device ADD COLUMN diagnostics TEXT;
