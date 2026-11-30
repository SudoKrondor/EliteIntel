-- The system each combat bond was earned in, by name.
--
-- A massacre contract counts only kills made in the system it names, and the contract names its system by name
-- (MissionAccepted carries no address). Bonds already kept the address, which cannot be matched to that name
-- without a lookup, so the name is now kept beside it. Rows from before this stay NULL and are not ruled out
-- of any contract.
--
-- NOTE: no semicolon may appear inside these comments. Migrations are split on a semicolon at end of line before
-- comments are stripped.
ALTER TABLE combat_bond ADD COLUMN starSystem TEXT;
