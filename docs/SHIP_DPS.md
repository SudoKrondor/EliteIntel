# Ship DPS

**Status:** V2.0. Spec written 2026-12-07. All five slices built 2026-12-07 (`CraftedEngineering`, `WeaponStats`,
`ShipDps`, the loadout query's DPS, the fleet grid); slice 4's routing check passed in English and is still to run in
one other language. Follows the tester report of 2026-12-06 (VEGA described
the wrong ship after a swap), whose fixes made the loadout query hand the model readable modules, blueprints and
modifier values.

VEGA can say how much damage the commander's ship deals per second, from the build alone, with no partner app
running: "what's our DPS", "how hard do we hit", "which gun does the most damage".

---

## What the commander gets

- **Total raw DPS** of the ship being flown: every fitted weapon firing at once, before the target's resistances.
  This is the "DPS" figure Coriolis and EDSY show, and the one FrameShift Command shows: the same build gives the
  same number in both apps.
- **Each weapon's DPS**, so VEGA can answer "which gun hits hardest" or "what does the rail gun do".
- An honest answer when a figure cannot be known: "about 410, not counting the torpedo pylon, whose damage per
  second I can't tell from the build", never a guess dressed as a fact.

It is answered by the existing **ship-loadout query** (`query_ship_loadout`), not a new one. A second ship query
would be a sibling the reflex and the model must choose between ("what can you tell me about my ship" vs "what's
my DPS"), which is how sibling tools defeat the reflex. The query's description gains "damage per second" and its
aliases gain DPS phrases in every language.

### The fleet grid

Commander → Fleet Management has a **DPS** column for every ship in the fleet: its raw DPS rounded to a whole
number, with a "+" when some weapon's DPS cannot be told (the figure is then a floor) and "?" when none can. A ship
with no weapon that damages ships shows **(Mining Rig)** when it has a refinery and a mining tool, otherwise
**(Civilian)**. A mining build with a defensive weapon shows its DPS. Carriers show nothing.

Only the ship being flown had a stored loadout, so each ship's latest build is now kept too (`ship_build` in the
commander's file, written by `ShipLoadoutManager.save`, so a live `Loadout`, a pre-scan replay and an engineering
craft all reach it). A ship not boarded since this was added shows nothing until the commander next boards it.
Older journals are not read back for it: the pre-scan reads only the last two, and the journal import
deliberately learns nothing about the commander's present.

### Not in this spec

- **Sustained DPS** (how long the weapons capacitor lasts, ammo and reload). Needs the power distributor's
  capacity and recharge and each weapon's distributor draw; the same data source has them. A later slice if
  commanders ask.
- **Effective DPS against a target** (shield and hull resistances, armour hardness against piercing, falloff with
  range, experimental effects that act on the target). Depends on the target, which the build does not know.
- A HUD card. The figure is spoken on request; a card can come later and read the same number.

---

## Where the numbers come from

### The journal, for engineered weapons

The `Loadout` event lists, for every engineered module, each value the engineering changed, as the module's new
absolute value. When engineering changes a weapon's damage or rate of fire, that list includes
**`DamagePerSecond`**, and that figure is used as it stands.

Checked against the 2017-2026 journal archive (one count per distinct weapon, blueprint, grade and experimental
effect):

```text
Engineered weapon, damage or rate of fire changed, DamagePerSecond present   29
Engineered weapon, damage or rate of fire changed, DamagePerSecond absent     0
Engineered weapon, neither changed, DamagePerSecond present                   5
Engineered weapon, neither changed, DamagePerSecond absent                   24
```

So: a weapon whose `Loadout` gives `DamagePerSecond` uses it; an engineered weapon that gives none had neither
damage nor rate of fire changed, and its stock DPS still holds. If a future journal breaks that rule (damage or
rate of fire listed, `DamagePerSecond` not), the weapon's DPS is **unknown**, never recomputed from a stock figure
the engineering has already changed.

### A bundled stock table, for everything else

The journal gives no stats for a stock weapon. They come from **coriolis-data** (EDCD, the data behind Coriolis.io),
pinned to one commit, trimmed to the fields DPS needs, and shipped as
`app/src/main/resources/ship-data/weapon-stats.json`:

```text
symbol         journal code, lower case             hpt_beamlaser_gimbal_large
damage         damage per shot (per second, beams)  20.28
fireint        seconds between shots                (absent on beams)
burst          shots per burst                      (default 1)
burstrof       shots per second inside a burst      (burst weapons only)
roundspershot  projectiles per shot                 (default 1, fragment cannons more)
charge         charge time before a shot            (rail guns)
continuous     true for beams: beam and mining lasers   (no fireint)
```

160 weapons: the stock rows of every coriolis-data hardpoint that does damage. Every weapon code the journal
archive's `Loadout` events show in a hardpoint slot (89 of them, the Mk II Plasma Shock Accelerator included) is in
it, at the commit FrameShift pins (`0db9234b`, retrieved 2026-10-11), so both apps compute from the same numbers.

**Pre-engineered weapons are not in it.** coriolis-data lists each one (the Community Goal multi-cannon, the
pre-engineered Guardian weapons) under the same journal code as the stock weapon, so a code cannot tell them apart;
the table keeps the stock row, as FrameShift's catalogue does. A fitted pre-engineered weapon arrives in the
`Loadout` with its engineering, and its `DamagePerSecond` when that changed.

The table is made by `scripts/build_weapon_stats.py` from a local checkout of coriolis-data, which refuses any
commit but the pinned one. It is run by hand when the table needs refreshing (a new weapon in a game update), never
at build time, and the commit it read is written into the file's header. `WeaponStats`
(`elite.intel.gameapi.weapons`) reads it on first use, by journal code in either spelling.

### The formula

Ported from FrameShift's `weaponDps` (`src/lib/ship-readings.ts`), so the two agree:

```text
continuous (beam):        dps = damage
otherwise:                dps = damage x roundspershot x burst / (fireint + charge + burstGap)
                          burstGap = (burst - 1) / burstrof   when burst > 1, else 0
```

A weapon's DPS is **unknown** when it is not in the table, when the table lacks a figure the formula needs, when
the journal lists `Damage`, `RateOfFire` or `BurstRateOfFire` without `DamagePerSecond`, or when its experimental
effect changes damage or rate of fire and the journal gives no `DamagePerSecond`.

That last case is real: **the journal lists only what the blueprint changes.** Inertial Impact adds half again to a
weapon's damage, but on a Long Range blueprint the archive's `Loadout`s show no damage figure at all (three builds),
so the stock figure would be too low. The table carries the 16 experimental effects coriolis-data's
`modifierActions.json` gives a damage, rate-of-fire or burst change, and a weapon carrying one of them without a
`DamagePerSecond` is unknown. Effects that leave damage alone (Thermal Vent, Flow Control, Corrosive Shell...)
keep the stock figure; the stored engineering now keeps the effect's code to tell them apart. A loadout stored
before that, with only the effect's display name, counts the weapon unknown until the next `Loadout` or craft.

Where FrameShift has a total, the two apps agree, apart from the mining tools, to within 0.02 DPS on every distinct weapon build in the
2017-2026 journals (163 of them; the difference is the journal's float figures). FrameShift has none for the other
66: 31 carry a mining laser and 35 an experimental effect without `DamagePerSecond`, which FrameShift counts unknown
whatever the effect. Elite-Intel gives a total for all but the three Inertial Impact builds.

**One deliberate difference from FrameShift: a mining tool counts as zero.** Every mining tool (mining laser,
abrasion blaster, seismic charge launcher, sub-surface displacement missile, mining volley repeater) has a damage
figure in coriolis-data, but it measures mining, not combat: in the game none of them damages a ship, however it is
engineered. A mining laser's yield also depends on the rock. An abrasion blaster only breaks off surface deposits
where an asteroid has them, and a seismic charge must be placed in an asteroid's fissure. Here each is listed with zero and the reason
(`NO_SHIP_DAMAGE`), so VEGA can say why. Coriolis and FrameShift count the figure; FrameShift, which treats only
beam lasers as continuous, makes the whole total unknown when a mining laser is fitted. The exception is the
Powerplay **Mining Lance** (`hpt_mininglaser_fixed_small_advanced`), which mines and fights: it counts as the beam
it is, with its stock figure.

### Which modules count

Modules in a hardpoint slot (`Small/Medium/Large/HugeHardpoint`), switched on, with health above zero, exactly as
FrameShift counts them. Utility mounts (shield boosters, heat sinks, point defence) are not in hardpoint slots and
never count. Mining tools count as zero, all but the Mining Lance (above).

---

## Keeping the build current after engineering

The stored loadout is the newest `Loadout` event. **The game rarely writes one after engineering.** In the journal
archive, of 130 visits to an engineer (a run of `EngineerCraft` events on fitted modules, 3552 crafts in all), 10
ended with a `Loadout`; 106 ended in undocking and 14 in quitting, with none. Until the next `Loadout` (the next ship swap, outfitting change or game
load) the stored loadout describes the module as it was before the craft. That is already wrong today for the
loadout query's engineering lines, and it would make the new DPS figure wrong right after the commander engineered
their guns, which is exactly when they ask.

`EngineerCraft` carries the module's **complete new engineering**: `Slot`, `BlueprintName`, `Level`, `Quality`,
`ExperimentalEffect_Localised` and the full `Modifiers` list, in the same shape as `Loadout`'s. So on each
`EngineerCraft` with a `Slot`, the stored loadout's module in that slot gets that engineering in place of its own
(through `LoadoutConverter`, so it is stored exactly as a `Loadout` would store it). The next `Loadout` replaces the
whole record as before. A craft on a module the stored loadout does not have in that slot (stored on the wrong
ship, the module swapped, a loadout not yet stored) changes nothing. Pre-scan replays crafts too, so a restart
keeps them.

Checked against the archive: wherever a later `Loadout` still held the crafted module in that slot (78 cases), its
engineering matched the craft's exactly. Every mismatch (21) had a different module, or a later blueprint, in the
slot, which is why the patch checks the module as well as the slot.

This lands first, on its own: it fixes the loadout query's engineering answers whether or not DPS is built.

---

## What the model is given

Two additions to the ship-loadout query's data, nothing to its instructions beyond one field line:

- Each weapon's module entry gains `dps` (one decimal), `unknown`, or `0 (mining tool)`. Other modules have none.
- `totalDps`: the sum, when every counted weapon is known. When any is unknown, `totalDps` is the known sum and
  `dpsUnknownFor` names the weapons it leaves out (readable names), so VEGA can say "about N, not counting X".

A ship with no weapons gets none of these fields. The instructions gain the field lines and one response pattern
for a damage-output question ("give totalDps"), placed before the damage-taken one and worded apart from it, since
"how much damage" could otherwise send the model to `damagedModules`.

Prompt cost: one short field per weapon plus two at the top, under 100 tokens on a ten-weapon ship.

---

## Data and licence

coriolis-data's JSON is game data: its README and licence state it is Frontier's intellectual property under
Frontier's terms, and only the Coriolis code is MIT. FrameShift Command already ships the full catalogue with that
notice (`data/CORIOLIS-LICENSE.md`, `data/SHIP-CATALOG-NOTICES.md`), and EDCD tools commonly redistribute it on the
same terms. Elite-Intel ships only the trimmed weapon figures, with:

- `META-INF/licenses/coriolis-data.txt` (beside the other bundled licences): source repository and pinned commit,
  the Frontier ownership statement, that Elite-Intel is not endorsed by Frontier, and coriolis-data's own licence
  text.
- An entry in `distribution/THIRD_PARTY_NOTICES.md`.

The owners confirmed bundling on these terms on 2026-12-07.

---

## Slices

1. **Engineering keeps the loadout current.** `EngineerCraftEvent` (add `ExperimentalEffect_Localised` and the
   modifiers' `OriginalValue` / `ValueStr_Localised` if missing) patches the stored loadout's module by slot.
   Tests: a craft after a `Loadout` changes that slot's engineering and nothing else; a craft on an empty or
   different slot changes nothing; the next `Loadout` replaces it.
2. **Weapon stats table.** The script, the trimmed JSON at the pinned commit, the notices, and a `WeaponStats`
   reader (symbol to stats, loaded once). Test: every weapon code in the journal archive's `Loadout` events resolves
   (the list is pasted into the test, like `BlueprintNamesTest`'s modifier labels).
3. **DPS calculation.** Built. `ShipDps` (in `gameapi.weapons`, beside `WeaponStats`): per-weapon DPS, where each
   figure came from, and the total from a `ShipLoadOutDto`. Tests: the formula's burst, rounds and charge terms;
   the journal's `DamagePerSecond` wins over the stock figure; each unknown case; switched-off, destroyed and utility
   modules left out. **Parity fixture with FrameShift** (`ship-dps/frameshift-parity.jsonl`): 46 archive builds,
   trimmed to their hardpoints, that together fit every weapon the journals show, stock and engineered, each with
   the total FrameShift's own `shipReadings` gave on the same `Loadout`. Five of them carry stock mining tools; the test adds back
   the mining figure FrameShift counts for each before comparing.
4. **VEGA answers it.** Built. The loadout query's `dps`, `totalDps` and `dpsUnknownFor` fields, "damage per
   second (DPS)" in its description, and DPS phrases in all nine `ai_action_aliases*.properties` (none clashes with
   another action's; Russian and Ukrainian avoid "огневая/вогнева", which the fire-group commands use). The English
   diagnostic run of 2026-12-07 sent "what's our DPS", "how much damage do we do" and "how much firepower does this
   ship have" to `query_ship_loadout`. Still to do: the same check in one other language.
5. **The fleet grid.** Built. The `ship_build` table (commander tree, `20000__ship_build.sql`), written by
   `ShipLoadoutManager.save` and read by `builds()`; `Armament` (in `gameapi.weapons`) says what each build is; the
   **DPS** column in Commander → Fleet Management (`CommanderTabPanel.armamentCell`). Tests: every saved build is
   kept under its ship, a newer one replaces it, an engineering update reaches it; each cell form (figure, "+", "?",
   (Mining Rig), (Civilian), empty).
