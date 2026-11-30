# Proposal: Saved Routes for Elite Intel

**To:** Dominique, FrameShift Command maintainer
**From:** Elite Intel
**Status:** built on both sides, 2026-11-30 (Elite Intel `V2.0-fsc-routes`, FrameShift `2.0.0-ei-routes`), not yet
tested live with both apps running. As built, the tools take no `fid`: FrameShift answers for the commander the game
is running and names its `fid` in every reply, as the ship-build tools do. Carrier routes go to the commander's own
carrier only. The protocol as built is in `FrameShiftIntegration.md`, "Saved routes".
**Target:** Elite Intel V2.0, protocol `version: 1` (additive only)

## What we want to do

A user who plotted a route on Spansh and imported it into FrameShift's Navigation screen should be able
to fly it with Elite Intel by voice:

1. "List FrameShift routes": Elite Intel reads the saved routes and shows them numbered, with their type
   (carrier or neutron), origin and destination.
2. "Use FrameShift route 3": Elite Intel reads that route's waypoints and takes them into its own route
   handling. A carrier route is plotted from where the carrier is now to the route's origin (refused when the
   origin is more than 2,000 LY away), then the route itself. A neutron route starts with the in-game plot to
   the origin.
3. Elite Intel then asks FrameShift to track that route, so both apps show the same voyage. Only for a route
   FrameShift can track itself: the ship route, or a carrier route flown by the user's own carrier (see
   "Tracking" below).

Elite Intel never writes a route into FrameShift and never sends our own routes there. Each app follows the
journal on its own, so if either one gets it wrong, the other is not affected.

Saved routes stay until the user deletes them, which fits this well: a user can keep a "usual" route
(bubble to Colonia, say) and use it again and again.

## Every waypoint needs its system address

Elite Intel runs a route only when every waypoint has its system address (`id64`) and coordinates. A route
with a waypoint missing either is refused, and Elite Intel tells the user to re-import it from Spansh
as JSON. We will not look the missing systems up: a bubble-to-Colonia route is 40 to 50 jumps, so one route
would cost Spansh 40 to 50 calls, and we keep our load on Spansh as small as we can. Users will be told
a few times and learn to export JSON.

Whether FrameShift keeps the CSV import at all, or accepts JSON only, is your call.

## What stops us today: missing waypoint data

We compared a real Spansh Fleet Carrier export (Sol to Colonia, 46 jumps, JSON and CSV) with what
`importNavigationFile` keeps:

| Spansh field (JSON / CSV) | Kept by FrameShift | Elite Intel needs it for |
|---|---|---|
| `name` / `System Name` | yes, `system` | everything |
| `id64` (JSON only) | yes, `address` | finding a waypoint by system address |
| `x`, `y`, `z` (JSON only) | yes, `coords` | distances, the approach plot |
| `distance` / `Distance` | yes, `distance` | the voyage summary |
| `fuel_used` / `Fuel Used` | yes, `fuel` | the tritium plan |
| `must_restock` / `Restock Tritium` | yes, `refuel` | restock warnings |
| `has_icy_ring` / `Icy Ring` | **no** | where to mine tritium along the way |
| `is_system_pristine` / `Pristine` | **no** | where to mine tritium along the way |

`fuel_in_tank` is not needed. Elite Intel works out the tank from the carrier's actual fuel (Spansh's JSON
reports 1,000 on every row, and the CSV leaves it blank).

### Proposed change

Add two optional fields to `Waypoint` (Rust `navigation.rs` and TS `navigation-plan.ts`), filled for carrier
routes from both JSON and CSV:

```rust
pub icy_ring: Option<bool>,   // has_icy_ring / "Icy Ring"
pub pristine: Option<bool>,   // is_system_pristine / "Pristine"
```

They have to be `Option`, not `bool`. Routes saved before the change, and files that don't have the column,
must read as "unknown", not "no". With `#[serde(default)]` this needs no database change, because routes live in
the per-account projection JSON. Saved routes load with both fields `None`. The `frameshift-navigation` export
and import should carry them too.

### Two import issues

- **Large `id64` values are dropped (a bug, and it blocks us).** Spansh's neutron JSON gives `id64` as a
  number. Values above 2^53 lose precision in `JSON.parse`, so the import drops them, with the warning "An
  imprecise numeric system address was omitted". With the rule above, every such route is refused by Elite
  Intel even though the user imported JSON, the right file. If the importer read `id64` straight from the file
  text (for example by pulling the digits out before parsing), no address would be lost.
- **CSV exports have no addresses or coordinates.** That is a limitation of Spansh's CSV, not a bug, but Elite
  Intel cannot run such a route. If you keep the CSV import, a note at import ("JSON keeps system addresses
  and coordinates. CSV does not, and Elite Intel cannot fly a route without them.") would steer users to the
  better file before they find out mid-voyage.

## Proposed tools (registered the same way as `frameshift_find_hge`)

The first two are read-only. As built, none takes a `fid`: every reply names it, as `frameshift_list_builds` does.

**`frameshift_list_routes`** `{}` →

```json
{ "fid": "F1", "routes": [
  { "id": "...", "name": "Spansh carrier route", "kind": "carrier",
    "origin": "Sol", "destination": "Colonia", "waypoints": 46 }
] }
```

Your order on screen, so "route 3" means the same thing in both apps. `galaxy` routes are left out, because
Elite Intel cannot put a route into the game.

**`frameshift_route_waypoints`** `{ id }` → the route's `kind` and the full waypoint list, from origin to
destination, with every field above.

We ask for the full list, not just the waypoints from your `next` onward. A saved route can be reused, so its
progress can be weeks old. Elite Intel decides where to join from the carrier's or the ship's current position.

**`frameshift_track_route`** `{ id }` → `{ "fid": "F1", "id": "..." }`, or the error `track_refused` with
your own refusal text ("Switch to the plan's ship or duplicate it for the current ship", "This plan belongs to
another carrier", a range error). It does exactly what the Track button does, and Elite Intel speaks the
refusal as it is. The route still flies in Elite Intel when FrameShift refuses to track it.

## Tracking: fleet carrier or squadron carrier

**As built: the user's own carrier only.** Elite Intel has a squadron carrier route table but nothing ever
plots one, so a FrameShift carrier route goes to the user's own carrier. The rest of this section stays as
the reason squadron tracking would need more from FrameShift.

FrameShift's carrier plans belong to the user's own carrier only (`carrier::owned` skips squadron
carriers), and `track` binds an unbound plan to that carrier. So:

- **Ship route, fleet carrier route:** Elite Intel calls `frameshift_track_route`.
- **Squadron carrier route:** Elite Intel does not call it. Tracking it today would bind the plan to the
  user's own carrier, and FrameShift would follow the wrong carrier. If you want squadron carriers
  tracked later, that is a new field on the route (which carrier) and a new tool argument, and we will send it
  then.

## Needed in `navigation.rs` now that Elite Intel calls `track`

These were side notes in the first draft. With Elite Intel calling `track` on routes used again and again,
the first two decide whether tracking works at all:

- `activate` / `track` sets `active` to the new route without pausing the old one, so the old one still shows
  `"status": "active"`.
- Tracking a route that is already `completed` doesn't reset `next`, so a reused route stays completed and never
  moves forward. `save` and `duplicate` do reset it.

## Noticed while reading `navigation.rs` (for you to weigh, not needed for this)

- Carrier arrivals are counted from `CarrierJump`, `Location` and `Docked`, but not `CarrierLocation`. Only
  `CarrierLocation` is written for every arrival, including when the user is away from the carrier (it is
  also written once at game start with the carrier standing still).
- `reverse` clears `fuel` and `refuel`. That is safe, but a reversed carrier route comes to Elite Intel without a
  tritium plan.

## Settled

1. **Field names:** `icy_ring` and `pristine`, as proposed. Dominique had no preference.
2. **Tracking:** Dominique left it to us. Elite Intel asks FrameShift to track the route it picked
   (`frameshift_track_route`), except a squadron carrier route, as above.

## Open questions

1. Will FrameShift keep the CSV import, with the note above, or take JSON only?
2. Do you want squadron carrier routes tracked some day? Not needed for this proposal.
