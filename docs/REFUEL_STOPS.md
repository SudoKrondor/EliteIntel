# Refuel Stops for a Ship Without a Fuel Scoop

**Status:** V2.0, branch `V2.0-refuel-stops`. Spec written 2026-12-01; first slice built the same day and
not yet tried in the game.

When the commander plots a route in a ship with no fuel scoop, VEGA works out where the tank will run low and
names a station on the way where the ship can land and buy fuel. If no such station is within reach, VEGA says
so **before the jump that cannot be undone**, rather than after the commander is stranded.

---

## Why this is needed

Today a scoopless ship gets no fuel planning at all:

- `FuelScoop.announceFuelStars()` already stops VEGA from calling out scoopable stars to a ship that cannot
  use them. That is correct, but it leaves nothing in their place.
- `FuelStateSubscriber` warns at 25% of the main tank. By then it is often too late: the next station may be
  several jumps behind or off the route.
- `FindFuelStationCommand` answers "find me fuel" when the commander asks, but only around where the ship is
  now, and only when asked.

Long errand routes make this worse: a trip to a shop for ship-build parts (FrameShift, V2.0) or a 20-jump
route to a trade destination can run a small tank dry in the middle of nowhere.

---

## What the commander experiences

### The route is fine

The ship will reach the destination with at least **20%** of the main tank left. VEGA says nothing about fuel.

### The route needs a stop on the way

Right after the route is plotted, VEGA says one sentence:

> "Without a fuel scoop you will need fuel on the way. Refuel at Jameson Memorial in Shinrarta Dezhra, jump 6
> of 14."

When the ship arrives in that system, VEGA reminds the commander once:

> "Refuel stop. Jameson Memorial, 350 light seconds."

The plotted route passes through the system, so nothing needs re-plotting. The game keeps the route plotted
while the ship is docked, and the commander carries on after refuelling.

### The stop is one jump off the route

No system on the route has a suitable station, but one is a jump to the side. VEGA names it and offers to plot
it:

> "No station on the route sells fuel to this ship. The nearest is Hutton Orbital in Alpha Centauri, one jump
> off the route after jump 6. Say 'plot the refuel stop' to go there."

Plotting it replaces the game's route (the galaxy map takes only one destination), so VEGA remembers the
**destination star** of the route it replaced. After the ship refuels at the stop (`RefuelAll` /
`RefuelPartial` in that system), VEGA reminds the commander once:

> "Refuelled. Say 're-plot the route' to continue to Colonia."

**Nothing is ever plotted automatically** (decided by Krondor, 2026-12-01). Going off the route and coming back
to it are both the commander's decision, made with a command. "Re-plot the route" plots from wherever the ship
is now to the remembered destination. The game picks the best jumps from there, so there is no need to rejoin
the old route: only the destination matters.

### Nothing is reachable

VEGA says so immediately, naming the jump after which the tank runs out:

> "Warning: this route runs out of fuel after jump 9 and I found no station within reach to refuel. Do not
> start this route without a fuel scoop."

The warning is spoken **at plot time**, while the commander can still turn back or refit, and again before
the last jump that the fuel model says the ship can make. It is never left for the 25% warning to discover.

### Asking about it

"How is my fuel?" (`AnalyzeFuelStatusHandler`) also reports the plan: the stop, how many jumps away it is, and
the fuel expected on arrival. No new query is added. The plan is added to the existing fuel answer.

---

## Scope

**In:**
- Ships with no fuel scoop (`FuelScoop.isFitted()` is false), on a route plotted in the game, which arrives as
  `NavRoute.json` and is stored by `RoutePlottedSubscriber` in `ShipRouteManager`.
- The main tank. The reservoir (`FuelReservoir`) powers the ship's systems, not the drive, and is ignored.

**Out:**
- Ships with a scoop. A scoop ship's route is the game's business and the existing scoopable-star callouts.
- Neutron and FrameShift multi-segment routes beyond the segment currently plotted in the game. The planner
  sees only what is in `NavRoute.json`. Each new segment is plotted and planned like any other route.
- Fleet carriers as refuel stops. `RefuelStationSearch` already refuses them: a carrier's position is only
  where Spansh last saw it, and its owner can switch refuelling off.
- The return trip.
- Buying fuel limpets or calling the Fuel Rats on the commander's behalf.

**No new setting.** A scoopless ship gets the plan automatically, following the project rule that the app
reads the game state and decides rather than adding an expert toggle. See the decision on the "announce fuel"
setting under [Decisions to confirm](#decisions-to-confirm).

**No migration.** The fuel model, the plan and the remembered destination all live in memory.

---

## How fuel use is known

**Solved from Alan's journal archive** (checked 2026-12-01 against `~/projects/journal-archive`: 3,777
journal files from 2017 to 2026, 10,320 `FSDJump`s, 9,322 of them usable, 4,121 of those with a Guardian FSD
Booster fitted). One formula predicts every ship's jump fuel from numbers the game already gives us, booster
or not. No engineering knowledge and no optimal-mass table is needed.

### The formula

```
R(M)    = (MaxJumpRange − B) × (UnladenMass + maxFuel) / M  +  B
fuel(d) = maxFuel × (d / R(M)) ^ p
```

| Symbol | Meaning | Where it comes from |
|---|---|---|
| `d` | The jump's distance | Leg coordinates in `ShipRouteManager` |
| `M` | The ship's mass before the jump | `UnladenMass` (Loadout) + main-tank fuel (`Status.json` `Fuel.FuelMain`) + cargo (`Status.json` `Cargo`, tons) |
| `MaxJumpRange` | The game's own range, booster and engineering included | Loadout |
| `B` | The booster's fixed bonus: 4.0 / 6.0 / 7.75 / 9.25 / 10.5 ly for sizes 1–5, or 0 without one | `int_guardianfsdbooster_sizeN` in the Loadout's modules |
| `maxFuel` | The most fuel one jump can use | The FSD's `MaxFuelPerJump` modifier when engineered, else the table below, else solved from the first jump |
| `p` | The drive's power constant | The FSD's size (table below) |
| `R(M)` | The ship's real maximum range at mass `M` | Computed |

In words: the Loadout's `MaxJumpRange` is the range at `UnladenMass` plus one jump's worth of fuel. The
unboosted part of it scales with 1/mass, the booster's part is a fixed number of light years added on top, and
a jump of distance `d` costs `maxFuel` times `(d / max range)` to the power `p`.

**Why this is the right shape:** without a booster it is exactly the published Coriolis/Spansh formula
(`linearConst × (d × M / optimalMass) ^ p`), rewritten so that `optimalMass` and `linearConst` are replaced by
`MaxJumpRange` and `maxFuel`, which the game hands us. With a booster, the booster's range is not mass-scaled,
and the data confirms it.

**Fuel use is not linear in distance.** A first jump of 10 ly must never be scaled up linearly to predict a
30 ly jump: with `p` = 2.45 the longer one costs about 15 times as much, not 3 times.

### How well it fits

Prediction error against the logged `FuelUsed`:

| Ships | Jumps | Median | 95% of jumps | 99% of jumps |
|---|---|---|---|---|
| With a Guardian FSD Booster | 4,121 | 0.00% | within 0.02% | within 1.1% |
| Without | 5,201 | 0.00% | within 0.02% | within 3.2% |
| Booster ships, booster **ignored** (`B` = 0) | 4,121 | 0.37% | within 4.7% | within 18% |

The game rounds `FuelUsed` to the third decimal place, so 0.02% is exact. Ignoring the booster is wrong by up
to 18% on the long jumps that matter, so `B` is required.

**The booster bonus was fitted, not assumed:** for every booster ship, `B` was searched from 0 to 15 ly in
0.25 ly steps. Size 5 fitted at exactly 10.5 ly (15 separate loadouts) and size 3 at exactly 7.75 ly. Sizes 1,
2 and 4 are not in the archive in enough jumps to fit and use the published values.

**The outliers** (under 1% of jumps, more than 5% off) are the Loadout being out of date, not the formula.
Example: on 2020-12-25 the Anaconda's FSD was engineered remotely (57 `EngineerCraft` events) and the next
jumps used about 9% less fuel than the last Loadout predicts, because no new Loadout had been written. The
check after each jump (below) covers this.

### The drive tables

**Power constant `p`**, by FSD size, for standard and SCO drives alike (every loadout in the archive fits these
exactly):

| Size | 2 | 3 | 4 | 5 | 6 | 7 | 8 (SCO Mk II) |
|---|---|---|---|---|---|---|---|
| `p` | 2.00 | 2.15 | 2.30 | 2.45 | 2.60 | 2.75 | 2.50 |

Size 8 does not follow the pattern of the others (+0.15 per size would give 2.90): 2.50 is fitted on the Type-11
Prospector's (`explorer_nx`) `int_hyperdrive_overcharge_size8_class5_overchargebooster_mkii`, over 115 jumps.

**Stock `maxFuel`**, as fitted from the archive (class 5 = A, class 1 = E). The table is needed only before the
first jump; an engineered drive carries its own `MaxFuelPerJump`, and any drive can be solved from one jump.

| Drive | `maxFuel` | Drive | `maxFuel` |
|---|---|---|---|
| 2E, 2D | 0.6 | SCO 4A | 3.2 |
| 2B | 0.8 | SCO 5C, 5B | 5.0 |
| 3C | 1.2 | SCO 5A | 5.2 |
| 3B | 1.5 | SCO 6A | 8.3 or 8.57 (two loadouts disagree) |
| 4A | 3.0 | SCO 7E | 8.5 |
| 5B | 4.1 | SCO 7A | 13.1 |
| 5A | 5.0 | | |
| 6E | 5.3 | | |
| 6B | 6.6 | | |
| 6A | 8.0 | | |
| 7A | 12.8 | | |

Missing rows, and the SCO 6A disagreement, are filled from the published module data when the table is built.
A drive with no row just waits for its first jump.

### The check after every jump

`FSDJumpEvent` gives `JumpDist`, `FuelUsed` and `FuelLevel`. After each jump the model predicts that jump and
compares:

- **Within 2%:** the model stands. This is the normal case.
- **Further off:** the Loadout is out of date (remote engineering, a module change the journal has not caught
  up with). The model solves `maxFuel` from this jump (one equation, one unknown), uses that until the next
  Loadout, and re-plans.
- **No row in the table and not engineered:** the first jump is solved the same way, and planning starts then.

The fuel left is never predicted from the start of the route again: every plan starts from the fuel the ship
has now.

**Jumps that are not checked:**
- A jump boosted by a neutron star or white dwarf cone (neutron routes: usually between the bubble and Colonia,
  sometimes across the bubble). The reported distance is the boosted one while the fuel is not. Two signs, and
  either one is enough: a `JetConeBoost` event since the last `FSDJump`, or a `JumpDist` longer than the
  Loadout's `MaxJumpRange`, which an unboosted jump cannot be.
- A jump after an FSD injection (`Synthesis` of "FSD Basic", "FSD Standard" or "FSD Premium"), for the same
  reason. The archive has five.
- A jump whose `FuelUsed` is 0 or absent.

### What the model does not cover

- **A cone-boosted leg in a route being planned.** The planner does not predict one. The game's own route
  plotter does not plan through neutron cones, so this matters only if a route is plotted that way.

---

## How the stop is chosen

### The refuel window

Starting from the main tank's current level, the planner steps through the remaining legs, predicting the fuel
left on arrival at each one. The **refuel window** is the run of legs where the predicted arrival fuel is
**between 50% and 20%** of the main tank. Twenty percent is the safety margin, not the target: the model's
error, a cargo pickup or a detour all eat into it.

- If the ship reaches the destination at or above 20%: no plan, nothing said.
- If the prediction ever has a leg the ship cannot make (more than `maxFuelPerJump`, or more fuel than is
  left): that leg is the **dry point**, and every search below must find a stop before it.

### Where to look, in order

The first source that finds a usable station wins. A usable station is one that `RefuelStationSearch` would
accept: the Refuel service, a pad this ship fits (`ShipPadSizes.canDock`: small fits any pad, medium fits
medium or large, large needs large), not a fleet carrier, not in a permit-locked system, and within
25,000 ls of arrival.

1. **On the route, in the window, latest leg first.** The latest stop makes the most progress before
   refuelling. All the window's systems go into **one** search, as a list of names (see
   [Searching a list of systems](#searching-a-list-of-systems)). The planner then picks the hit on the latest
   leg.
2. **One jump off the route, from the window.** A search around each window system, latest first, with a
   radius of the ship's jump range at the predicted fuel level, checking with the model that the detour jump
   can be made and leaves at least 10%.
3. **On the route, outside the window.** The same list search over every other system the ship reaches:
   first those above 50%, latest first (a stop there wastes some of the tank but is safe), then those already
   under 20%, earliest first (a stop there is late, but better than none).
4. **One jump from where the ship is now**, if the ship is not already in the window (then step 2 covered it).
5. **Nothing:** the dry-point warning, if the ship runs out of fuel on the way. A ship that reaches the
   destination under 20% with no station found is told nothing; the 25% warning still speaks.

A station that a detour search finds in one of the route's own systems is an on-route stop, not a detour.

**Request budget.** Every Spansh station result carries the station's whole market (about 65 KB each). Steps 1
and 3 are one request per pad filter each (two for a medium ship), whatever the route's length. Steps 2 and 4
search around one system at a time and are capped at 4 searches together (`RefuelStopFinder.MAX_DETOUR_SEARCHES`).

### Searching a list of systems

Checked live against `POST /api/stations/search` on 2026-12-01. The `system_name` filter takes a list:

```json
"filters": { "system_name": { "value": ["Synuefe XO-P c22-17", "Col 285 Sector AG-O d6-122", "Shinrarta Dezhra"] } }
```

- **A list is an exact match on each name.** Four names (Alpha Centauri, Barnard's Star, Wolf 359, LHS 3447)
  returned 17 stations, all in those four systems. Procedurally generated names with hyphens work, a name with
  an apostrophe works, and a name that does not exist is ignored without an error.
- **A single string is NOT exact.** `"value": "Alpha Centauri"` returned 129 stations in 41 systems (V857
  Centauri, Alpha Fornacis, ...): it matches on words. So the search always sends a list, even for one system.
- A partial name in a list matches nothing (`"Jameson"` did not find Shinrarta Dezhra's stations).

The rest of the request is `RefuelStationSearch`'s as it is: the station types (which keep fleet carriers out),
the Refuel service and the pad filters. The distance filter is dropped, because the names do the limiting. The
reference point is the latest system in the list, sorted by distance, so the stations on the latest legs come
first in a page of 15.

### Re-planning

The plan is made again (from the current fuel, with the latest model):

| Event | Why |
|---|---|
| `NavRoute` plotted | A new route. |
| `FSDJump` | The fuel is known exactly, and the check may have corrected `maxFuel`. |
| `Loadout` | A new ship or a different drive. Also a scoop just fitted, which ends planning. |
| `RefuelAll`, `RefuelPartial` | The tank is full or fuller. |
| `NavRouteClear` | Plan dropped, silently. |

A re-plan is spoken **only if the outcome changed**: a different stop, a stop that is now needed where none
was, or a route that has become impossible. A re-plan that confirms the same stop is silent.

---

## The remembered destination

When the commander plots an off-route stop, the game's route is replaced and
`ShipRouteManager.getDestination()` now names the stop. The destination star of the replaced route is kept as
the **remembered destination**, held in memory by `RefuelPlanState`. An app restart in the middle of a detour
forgets it, and the commander names the destination again.

- It is set when `plot_refuel_stop` runs, to the destination of the route being replaced.
- `replot_route` plots from the ship's current position to it, through the existing `RoutePlotter.plotRoute`,
  and then clears it. The game picks the jumps; the old route is not rejoined.
- A route the commander plots to somewhere else clears it. They have changed their plans.
- Arriving at the remembered destination clears it.
- Nothing plots to it automatically. After refuelling, VEGA only reminds the commander that the command exists.

---

## New commands

Both are `@RegisterCommand` classes in `ai.brain.actions.handlers.commands.builtin`, with aliases in every
`ai_action_aliases*.properties`.

| Id | Does | Visible to the LLM when |
|---|---|---|
| `plot_refuel_stop` | Plots a route to the current plan's off-route stop and remembers the destination star. | A plan exists and its stop is off the route. |
| `replot_route` | "Re-plot the route": plots from where the ship is to the remembered destination. | A destination is remembered. |

Neither is dangerous (`isDangerous()` stays false): both only plot a route, which the commander can plot again.

---

## Where it goes

Package `elite.intel.gameapi.fuel`. Everything that decides is pure and unit-tested without Spansh or the
event bus.

| Class | Role |
|---|---|
| `FsdConstants` | The static tables: `p` by FSD size (and the size 8 Mk II), stock `maxFuel` by drive item, booster bonus `B` by size. |
| `JumpDrive` | The drive as the Loadout describes it: `p`, `MaxJumpRange`, `UnladenMass`, `B`, and `maxFuel` when known (an engineered `MaxFuelPerJump` modifier, else the stock table). Solves `maxFuel` from one observed jump. |
| `FuelModel` | [The formula](#the-formula): the fuel a jump of a distance costs at a mass, and the maximum range at a mass. |
| `FuelCheck` | [The check after every jump](#the-check-after-every-jump): predicts the jump just made, skips boosted and injected jumps, and replaces `maxFuel` until the next Loadout when the prediction is more than 2% off. |
| `RouteStop`, `RoutePrediction` | The route's systems, and the fuel on arrival at each one walked jump by jump: the window, the systems outside it, and how many jumps the fuel covers. |
| `RefuelStopFinder` | [Where to look, in order](#where-to-look-in-order), against Spansh through `RefuelStationSearch`, within the request budget. |
| `RefuelPlan` | The result: `NoStop`, `OnRoute`, `Detour` or `Unreachable`. |
| `RefuelPlanState` | The current plan and the remembered destination, for the commands and the fuel status answer. |

`RefuelPlanSubscriber` (in `gameapi.journal.subscribers`) listens to the events in [Re-planning](#re-planning)
and to `JetConeBoost` and FSD-injection `Synthesis` for the check. It keeps its own copy of the route and the
ship's position, built from the events themselves rather than read from `ShipRouteManager`, which other
subscribers write on their own threads. Events are handled in order on one worker thread, because planning
waits on Spansh. The out-of-fuel warning is spoken with the non-interruptible voice.

`RefuelStationSearch` gains `inSystems` (a list of system names) and `within` (one radius, no widening), and
`TradeStationSearchCriteria.SystemName` always serializes as a list. That also makes the Jameson Memorial
lookup in `BuildPartsShops` an exact match. The pad filters and ranking are reused as they are.

`AnalyzeFuelStatusHandler` gets one field, `refuelPlan`: the plan in one English sentence.

**The HUD:** `ShipRouteObjectiveSource` adds one row under the jumps track of the plotted-route card, and
colours the stop's dot on the track amber (the track's other dots are green, red, blue and white, so amber
reads as the stop). The jump is counted on the route the card shows, by system name, so the card and the
track never disagree with a plan made a moment earlier.

| Plan | Row label | Value | Colour |
|---|---|---|---|
| Stop on the route | `REFUEL · JUMP 6` | the system | amber, and its dot |
| Stop where the ship is | `REFUEL HERE` | the station | amber |
| Detour after a jump | `DETOUR · JUMP 6` | the system off the route | amber, and the dot it leaves from |
| Detour from here | `REFUEL DETOUR` | the system off the route | amber |
| Runs out of fuel | `FUEL RUNS OUT` | `AFTER JUMP 9`, or `NEXT JUMP` | red |
| No stop needed | no row | | |

**The 25% warning:** `FuelStateSubscriber` keeps its quarter-tank warning and adds the stop when one is
planned: "Fuel warning: 24% remaining. Refuel at Jameson Memorial in Shinrarta Dezhra." (or "Refuel here at
..." when the stop is the current system). An unreachable route adds nothing there, because it has a warning
of its own.

---

## Tests

- `FuelModel` against real `FSDJump` lines from Alan's journal archive, kept as a small test fixture: a stock drive,
  an engineered drive, an SCO drive, the size 8 Mk II, and booster sizes 3 and 5. Every prediction within
  0.1% of `FuelUsed`.
- `FuelModel` solves `maxFuel` back from one jump.
- `FsdConstants`: every row resolves, an engineered `MaxFuelPerJump` overrides the stock value, and an unknown
  drive has no `maxFuel` rather than a guess.
- `FuelCheck`: a jump after `JetConeBoost` or an FSD injection is skipped, a jump longer than `MaxJumpRange` is
  skipped, and a jump more than 2% off replaces `maxFuel` until the next Loadout (the 2020-12-25 remote
  engineering case).
- The `system_name` filter serializes as a list for one name and for several.
- `RoutePrediction`: each jump costs what the model says at the mass then, the walk stops at the first jump
  the fuel cannot pay for or the range cannot reach, and the window is half to a fifth of the tank, latest
  first.
- `RefuelStopFinder`, with a stubbed search: no stop needed (and no search), the latest window stop chosen in
  one search, a detour, a detour too far to jump, a radius hit on the route counted as on-route, an earlier
  stop, an impossible route, a ship that arrives low but arrives, and the detour cap.
- `RefuelPlanState`: the detour's own route keeps the remembered destination, any other route or arriving at
  the destination ends it.
- `RefuelPlanSubscriber`: when a plan is news, and every spoken line and command answer rendering whole in all
  nine languages (the MessageFormat apostrophe trap).
- The search criteria's wire shape, as `RefuelStationSearch` already does. No live Spansh calls in unit tests.

---

## Decisions to confirm

1. **The "announce fuel" setting.** Built as recommended, still to confirm: the routine plan ("refuel at X")
   and the arrival reminder follow `getAnnounceFuelAvailable`, because a commander who switched fuel talk off
   asked for that. The **unreachable** warning always speaks, because it is about not being stranded.
2. **The window bounds.** 50% to 20% as requested. The 10% floor for an off-route detour jump is a proposal.

**Decided** (Krondor, 2026-12-01): nothing is re-plotted automatically. Going off the route and back are both
commands the commander gives. "Re-plot the route" goes to the remembered destination star from wherever the
ship is.

## Open questions

- What a cone-boosted leg costs when planning a route that includes one. The planner does not predict it yet;
  the check after a jump only knows to skip it.
- The missing stock `maxFuel` rows, and SCO 6A (8.3 or 8.57), from published module data.

**Answered** (2026-12-01, from Alan's journal archive): the Guardian FSD Booster adds its fixed bonus to a range
that otherwise scales with 1/mass. See [The formula](#the-formula).
