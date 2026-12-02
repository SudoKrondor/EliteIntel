# Refuel Stops for a Ship Without a Fuel Scoop

**Status:** spec for V2.0, branch `V2.0-refuel-stops` (to open from `V2.0`). Written 2026-12-01. Nothing is
built yet.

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

Plotting it replaces the game's route (the galaxy map takes only one destination). VEGA remembers the journey's
real destination, and after the ship refuels at the stop (`RefuelAll` / `RefuelPartial` in that system) it
offers:

> "Refuelled. Say 'resume the route' to plot to Colonia."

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

**No migration.** The fuel model and the plan live in memory. The journey destination is kept beside
`finalDestination` in `PlayerSession`, which is already persisted.

---

## How fuel use is known

There are two sources, and the design uses both: a formula from the loadout gives an answer before the first
jump, and what the ship actually burns corrects it from then on.

### 1. The jump fuel formula, from the loadout

The game's jump fuel cost is public, and Coriolis and Spansh both use it:

```
fuel = linearConst × (distance × totalMass / optimalMass) ^ powerConst      capped at maxFuelPerJump
```

| Input | Where it comes from |
|---|---|
| `powerConst` | The drive's **size**, from the FSD module item (`int_hyperdrive_size5_class5`). A static table. |
| `linearConst` | The drive's **rating** (class 1–5 = E–A). A static table. |
| `optimalMass`, `maxFuelPerJump` | The static table for a stock drive. An engineered drive lists its own values under `Engineering.Modifiers` (labels `FSDOptimalMass`, `MaxFuelPerJump`), and those win. |
| `totalMass` | `UnladenMass` (Loadout) + main and reservoir fuel (`Status.json` `Fuel`) + cargo (`Status.json` `Cargo`, in tons). |
| `distance` | Each leg's coordinates in `ShipRouteManager` (x, y, z), so the distance from one leg to the next. |

The constants table (`FsdConstants`) is built from the published Coriolis data, one row per drive item, and
each row is checked against real `FSDJump` lines before it is trusted. Approximate values for orientation
(**to be verified when the table is built**): `powerConst` 2.00 / 2.15 / 2.30 / 2.45 / 2.60 / 2.75 for sizes
2–7, and `linearConst` 0.011 / 0.010 / 0.008 / 0.010 / 0.012 for ratings E / D / C / B / A.

Fuel is part of the ship's mass, so each jump costs a little less than the last. The planner therefore steps
through the route one leg at a time and never uses a single average.

**Fuel use is not linear in distance.** It grows with distance raised to a power of 2 to 2.75. A first jump of
10 ly must not be scaled up linearly to predict a 30 ly jump: that one costs roughly 9 to 20 times as much,
not 3 times.

**Known gaps in the formula** (each one falls back to calibration, below):
- **Guardian FSD Booster** (`int_guardianfsdbooster_*`) adds a fixed range bonus, which bends the curve. The
  exact form has to be confirmed against Coriolis before it is used.
- **SCO drives** (`int_hyperdrive_overcharge_*`) have their own constants, and an overcharged jump burns more
  than a normal one.
- **An FSD item the table does not know** (a drive Frontier added later). The model then starts with no
  formula and relies on calibration alone (see [Before the first jump](#before-the-first-jump-with-an-unknown-drive)).

### 2. Calibration, from every jump

`FSDJumpEvent` already gives `JumpDist`, `FuelUsed` and `FuelLevel` for every jump. That is the real cost of
a real jump, and it corrects whatever the formula got wrong.

With `powerConst` taken from the drive's size, each observed jump gives one effective factor:

```
k = FuelUsed / (JumpDist × massBeforeJump) ^ powerConst
```

`k` stands in for `linearConst / optimalMass ^ powerConst`, so it absorbs engineering the table does not know
about, a booster's effect at the distances this route uses, and any error in the table. The model keeps a
running average of `k` over the ship's recent jumps (most recent weighted most) and blends it with the
formula's own `k`. After about three jumps the observed value dominates.

**Jumps that must not calibrate:**
- A jump boosted by a neutron star or white dwarf. `JetConeBoost` arrives before that `FSDJump`, and the
  reported distance is the boosted one while the fuel is not.
- A jump whose `FuelUsed` is 0 or absent.
- Any jump made before the current `Loadout`. A new `Loadout` with a different FSD item or different FSD
  engineering clears the calibration. A `Loadout` with the same drive (a refit of something else) keeps it.

Calibration lives in memory per ship (`ShipID`). Losing it on restart costs only the first few jumps of
accuracy, because the formula is still there.

### Before the first jump with an unknown drive

If the drive is not in the table and there are no observed jumps yet, there is no estimate. The planner says
nothing at plot time and plans after the first jump. If that first jump already leaves the tank below 50%, the
first plan is made then, on the observed value alone.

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
   refuelling. Each system in the window is searched with a radius of 0.
2. **One jump off the route, from the window.** A search around each window system, latest first, with a
   radius of the ship's jump range at the predicted fuel level, checking with the model that the detour jump
   can be made and leaves at least 10%.
3. **On the route, before the window.** A stop above 50% wastes some of the tank but is safe. Latest leg
   first.
4. **Around the ship now.** `RefuelStationSearch.nearest` from the current position, as `find_fuel_station`
   does.
5. **Nothing:** the dry-point warning.

**Request budget.** Every Spansh station result carries the station's whole market (about 65 KB each), so
the searches are capped: page size 3 for the on-route searches, and at most 12 requests per plan. In the bubble
nearly every system has a station, so step 1 normally ends with the first request. Out in the black, most
requests find nothing and the cap matters.

**Possible shortcut, to check:** if Spansh's station search accepts a list of system names as a filter, step 1
becomes one request per pad filter instead of one per system. Check this live before building; if it does not
work, the per-system search above stands.

### Re-planning

The plan is made again (from the current fuel, with the latest calibration):

| Event | Why |
|---|---|
| `NavRoute` plotted | A new route. |
| `FSDJump` | The calibration has changed, and the fuel is known exactly. |
| `Loadout` | A new ship or a different drive. Also a scoop just fitted, which ends planning. |
| `RefuelAll`, `RefuelPartial` | The tank is full or fuller. |
| `NavRouteClear` | Plan dropped, silently. |

A re-plan is spoken **only if the outcome changed**: a different stop, a stop that is now needed where none
was, or a route that has become impossible. A re-plan that confirms the same stop is silent.

---

## The journey destination

When the commander plots an off-route stop, the game's route is replaced and
`ShipRouteManager.getDestination()` now names the stop. The real destination is kept as the **journey
destination**, stored in `PlayerSession` beside `finalDestination`.

- It is set when `plot_refuel_stop` runs, to the destination of the route being replaced.
- `resume_route` plots to it, through the existing `RoutePlotter.plotRoute`, and then clears it.
- A route the commander plots to somewhere else clears it. They have changed their plans.
- Arriving at the journey destination clears it.

---

## New commands

Both are `@RegisterCommand` classes in `ai.brain.actions.handlers.commands.builtin`, with aliases in every
`ai_action_aliases*.properties`.

| Id | Does | Visible to the LLM when |
|---|---|---|
| `plot_refuel_stop` | Plots a route to the current plan's off-route stop and remembers the journey destination. | A plan exists and its stop is off the route. |
| `resume_route` | Plots a route to the journey destination. | A journey destination is set. |

Neither is dangerous (`isDangerous()` stays false): both only plot a route, which the commander can plot again.

---

## Where it goes

New package `elite.intel.gameapi.fuel`. Everything that decides is pure and unit-tested without Spansh or the
event bus.

| Class | Role |
|---|---|
| `FsdConstants` | The static table: FSD item → size, rating, `powerConst`, `linearConst`, stock `optimalMass`, `maxFuelPerJump`. Resolves engineered values from the module's modifiers. |
| `FuelModel` | Pure. Given the drive, the mass and a distance, the fuel a jump costs. Holds the calibrated `k`. |
| `FuelCalibration` | Keeps the observed `k` per ship. Takes `FSDJump`, ignores boosted and pre-loadout jumps, and is reset by an FSD change. |
| `RefuelPlanner` | Pure. Route legs + current fuel + `FuelModel` → the window, the dry point, the list of systems to try in order. |
| `RefuelStopFinder` | Walks that list against Spansh through `RefuelStationSearch`, within the request budget. |
| `RefuelPlan` | The result: a stop (system, station, leg, on or off the route, arrival fuel) or "unreachable after jump N". |
| `RefuelPlanSubscriber` | Listens to the events in [Re-planning](#re-planning), runs the planner off the event thread, keeps the current plan and speaks the changes. |

`RefuelStationSearch` gains a radius-0, small-page entry point for searching one system. Its pad filters and
ranking are reused as they are.

**The HUD:** `ShipRouteObjectiveSource` already draws the next stars as a track of dots. The refuel stop's dot
is marked, and a row shows "Refuel: station, system, jump N". This is optional for the first slice.

**`FuelStateSubscriber`'s 25% warning stays.** When a plan exists, the warning names the stop.

---

## Tests

- `FuelModel` against real `FSDJump` lines from journals, for at least a small, a medium and a large ship,
  stock and engineered drives. The prediction must land within 5% of `FuelUsed` once calibrated.
- `FsdConstants`: every row resolves, and engineered modifiers override the stock values.
- `FuelCalibration`: a `JetConeBoost`-boosted jump is ignored, a new FSD resets, and a refit with the same
  drive keeps.
- `RefuelPlanner`: no stop needed, a stop in the window (latest chosen), only off-route stops, only stops
  before the window, an impossible route (dry point named), a leg longer than `maxFuelPerJump`.
- `RefuelStopFinder`: the order of searches and the request cap, with a stubbed search.
- The search criteria's wire shape, as `RefuelStationSearch` already does. No live Spansh calls in unit tests.

---

## Decisions to confirm

1. **The "announce fuel" setting.** Recommendation: the routine plan ("refuel at X") follows
   `getAnnounceFuelAvailable`, because a commander who switched fuel talk off asked for that. The
   **unreachable** warning always speaks, because it is about not being stranded.
2. **Re-plotting after an off-route stop.** Recommendation: the commander says "resume the route" rather than
   VEGA plotting automatically. Automatic plotting opens the galaxy map with keystrokes while the commander may
   be in a station menu.
3. **The window bounds.** 50% to 20% as requested. The 10% floor for an off-route detour jump is a proposal.

## Open questions

- Does Spansh's station search accept a list of system names? (This decides the request count. See
  [Where to look](#where-to-look-in-order).)
- The exact Guardian FSD Booster fuel formula, and how much more fuel an SCO overcharged jump uses. Both fall
  back to calibration in the meantime.
- Can an overcharged SCO jump be told apart from a normal one in the journal, so that it can be kept out of
  calibration?
