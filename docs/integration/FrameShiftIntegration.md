# FrameShift Command Integration

**Status:** built for V1.2 (branch `V1.2-frameshift-integration`), 2026-11-26. FrameShift Command's side is
theirs: they open the connection from an optional setting on their own Settings page, and they own the code that
opens the page. Elite Intel has no UI for this.

It works in three ways:

- **Page opening.** The user says "open materials in FrameShift", or "show the manufactured materials tab in
  FrameShift". VEGA calls one tool, `frameshift_open_page`. Elite Intel sends the call to FrameShift over a local
  WebSocket and waits for the answer. Then it says what happened.
- **Announcements.** FrameShift sends a line of text, and Elite Intel speaks it at once in the active ship's voice.
- **HGE search (V2.0).** The user says "use FrameShift to find pharmaceutical isolators within 200 light years".
  FrameShift runs the search on its HGE Finder page, where the user sees it as if typed by hand, and answers with
  the candidate systems. Elite Intel shows them numbered on the HUD overlay, and "navigate to candidate 3" plots a
  route to one. See [HGE search](#hge-search).
- **Ship-build parts (V2.0).** The user picks one of their FrameShift ship builds, and Elite Intel finds where to
  buy the parts it is still missing, plots the route, and keeps the shopping list on the overlay. See
  [Ship-build parts](#ship-build-parts).
- **Saved routes (V2.0).** The user lists the carrier and neutron routes they imported from Spansh into FrameShift,
  picks one by number, and Elite Intel flies it with its own route handling while FrameShift tracks it. See
  [Saved routes](#saved-routes).
- **Tactical HUD (V2.0).** The user says "turn off the FrameShift HUD" or "turn on the FrameShift HUD", and
  FrameShift turns its whole Tactical HUD off or on. See [Tactical HUD](#tactical-hud).
- **Tactical HUD layouts (V2.0).** The user says "switch to the mining HUD", "show the combat HUD for a minute" or
  "put the FrameShift HUD back on automatic", and FrameShift draws that layout, saved or for a minute. See
  [Tactical HUD layouts](#tactical-hud-layouts).
- **Cockpit mirror (V2.1).** In VR, FrameShift can show its own window as a panel in the cockpit. The user says "show
  the mirror", "hide the mirror" or "capture my seat position", and scrolls the open page with "scroll down". See
  [Cockpit mirror](#cockpit-mirror).
- **Build engineering (V2.0).** The user picks one of their FrameShift ship builds, and Elite Intel says what
  engineering it still needs, at which engineers, flies to the first, and keeps the plan on the overlay. See
  [Build engineering](#build-engineering).
- **Find an engineer (V2.0).** The user asks who can engineer a module fitted on their ship, optionally to a grade.
  FrameShift lists the engineers who offer it, Elite Intel numbers them on the overlay, and "navigate to engineer 2"
  plots the route and sets the reminder. See [Find an engineer](#find-an-engineer).
- **Take me there (V2.0).** When a FrameShift market alert names a station in another system, FrameShift tells
  Elite Intel which system, and for two minutes "take me there" plots the route to it. See
  [Take me there](#take-me-there).
- **Powerplay targets (V2.0).** A pledged user asks for the target systems they saved on FrameShift's Powerplay page.
  Elite Intel numbers them on the overlay, and "navigate to power target 2" plots the route. See
  [Powerplay targets](#powerplay-targets).

---

## The socket

`elite.intel.integration.IntegrationSocket` listens on **`ws://127.0.0.1:7497`**, on loopback only. Connect to
`127.0.0.1`, not `localhost`: on some systems `localhost` resolves to `::1` first, and nothing listens there.

This socket used to stream debug dumps: LLM prompts, journal events, and Spansh/EDSM requests and replies. That was
left over from V1.0 debugging, nobody used it, and it is gone. The socket now carries only the typed messages
below. Anything else a client sends is ignored.

It refuses a handshake whose `Origin` header names a web page served from another host. A browser lets any site
open a socket to localhost, so the origin is how such a page gives itself away. A desktop program sends no origin,
`null`, a non-web scheme (`file:`, `app:`, `tauri:`), or a page on `localhost`/`127.0.0.1`/`[::1]` or any
`*.localhost` name. All of those connect. The last one covers Tauri's WebView2 on Windows, which sends
`http://tauri.localhost`. Under RFC 6761 such a name never reaches DNS, and browsers resolve it to loopback.

## Messages

Every message is one JSON object with `"version": 1` and a `type`.

### FrameShift registers

```json
{"version": 1, "type": "integration.register", "client": "frameshift-command",
 "pages": [{"id": "materials", "label": "Materials",
            "tabs": [{"id": "raw", "label": "Raw"}, {"id": "manufactured", "label": "Manufactured"}]},
           {"id": "dashboard", "label": "Dashboard"}]}
```

`tabs` is optional. A page that has none opens as it is.

`tools` is optional too. FrameShift lists in it the tools beyond page opening that it can run, each by its name.
Each section below names its own. The HGE search also lists the materials it can search for:

```json
"tools": [{"name": "frameshift_find_hge", "materials": ["Pharmaceutical Isolators", "Military Grade Alloys"]}]
```

A material keeps the label rules below, and at most 16 are kept, since each is a value the model is offered. A
FrameShift that declares no such tool is never offered the search.

The reply:

```json
{"version": 1, "type": "integration.registered", "client": "frameshift-command", "ok": true, "speechLifecycle": true}
```

`speechLifecycle` says this Elite Intel reports when each announcement has finished and takes cancellations (see
[FrameShift sends an announcement](#frameshift-sends-an-announcement)). A refused registration does not carry it.

The page list goes into the LLM prompt, so Elite Intel keeps it short and plain:

- An `id` must match `[A-Za-z0-9_-]{1,32}`. A page with any other id, or a repeated id, is dropped.
- A `label` keeps letters, digits, spaces and `& ' . / ( ) -`, and is cut to 40 characters. A missing or empty
  label becomes the id.
- At most 32 pages are kept.
- A tab follows the same `id` and `label` rules. A page keeps at most 8 tabs, and a repeated tab id is dropped.
- Pages and tabs together are capped at 64, because each one is a value the model is offered. Once the cap is
  reached, later tabs and pages are dropped.

A refused registration replies `"ok": false` with `"error": {"code", "message"}`:

| code | when |
|---|---|
| `unknown_client` | `client` is not `frameshift-command` |
| `unsupported_version` | `version` is not `1` |
| `no_valid_pages` | no page survived the rules above |

If FrameShift registers again, the new registration replaces the old one, even on another connection. When the
registered connection closes, the registration is forgotten.

A page's or tab's `label` is its name in FrameShift's display language, as FrameShift's sidebar or tab button shows
it, or English where it has no translation. When the user changes FrameShift's display language, FrameShift registers again on the same connection with
the new labels. See [Languages](#languages).

The user hears when FrameShift connects and when it drops (`handler.frameshift.connected` /
`.disconnected`), in the active ship's voice, because the page tool exists only while FrameShift is registered.
Without that, "open materials in FrameShift" just goes to another tool and nothing says why. Only a real change is
spoken: a registration while none is held is "connected", and FrameShift closing the registered connection is
"disconnected". A re-registration, a replacement, an old replaced connection closing, or Elite Intel closing the
socket on shutdown says nothing. Both are also logged at info (`elite.intel.integration`), so a support bundle shows
whether FrameShift was connected.

### Elite Intel calls a tool

```json
{"version": 1, "type": "tool_call", "id": "<uuid>", "target": "frameshift-command",
 "tool": "frameshift_open_page", "arguments": {"page": "materials", "tab": "manufactured"}}
```

`tab` is sent only when the user named a tab. Without it, FrameShift opens the page and leaves whatever tab it
was on.

### FrameShift answers

```json
{"version": 1, "type": "tool_result", "id": "<same uuid>", "source": "frameshift-command", "ok": true,
 "data": {"page": "materials", "label": "Materials"}}
```

or, if it failed:

```json
{"version": 1, "type": "tool_result", "id": "<same uuid>", "source": "frameshift-command", "ok": false,
 "error": {"code": "page_unavailable", "message": "..."}}
```

Replies are matched to calls by `id`. A reply counts only if it arrives on the connection the call was sent on.

### FrameShift sends an announcement

```json
{"version": 1, "type": "announce", "id": "a-17", "source": "frameshift-command",
 "text": "Materials restocked. You can craft the module now.", "lang": "en", "critical": false,
 "category": "other"}
```

Elite Intel speaks `text` word for word, in the active ship's voice, through its own speech queue. No LLM sees it,
and nothing rewords or translates it. On foot or in an SRV it is heard the way VEGA's own speech is: through the
transmission effect when the user has turned it on for VEGA away from the ship.

- `lang` is the language `text` is written in: `en`, `ru`, `uk`, `de`, `fr`, `es`, `pt`, `pt-BR`, `it` or `pl` (from V2.1), exactly as
  written. Elite Intel reads the line in that language whatever the user's own is. Without `lang` it reads it
  in the user's language. The Google voice reads every line in the user's language, `lang` or not.
- Without `critical`, or with `false`, the line is ordinary system speech: the user's voice can interrupt it.
- With `critical: true` it is mission-critical, like Elite Intel's own safety callouts: the user's voice
  cannot interrupt it. It stops interruptible speech in progress and drops queued interruptible speech (VEGA's
  answers among them), exactly as the user's voice does, unless a mission-critical line is playing; then it
  waits behind that line. Only a JSON `true` counts.
- `category` is optional: what the line is about, as FrameShift files it (`hge`, `exobiology`, `mining`, `other`).
  Elite Intel narrates exobiology itself, the science officer calling out each sample, so an `exobiology` line is
  accepted and at once reported finished (`ok: true`) without being spoken. It uses none of the rate cap. Any other
  category, or none, is spoken.

The reply means the line was accepted and queued for speech, not that it has been heard:

```json
{"version": 1, "type": "announce_result", "id": "a-17", "ok": true}
```

`id` is optional, and is echoed when it is sent. The rules:

- Control characters become spaces, runs of white space become one space, and the text is trimmed.
- At most 300 characters after that. A longer line is refused, not cut.
- At most 5 accepted ordinary announcements in any 10 seconds, and, counted apart, at most 3 critical ones. A line
  past its cap is refused. Nothing is queued for later. Ordinary lines never use up the critical lines' room, and a
  refused line is not counted.
- An `id` may not be reused while the line that carried it has not finished. Once its `announce_finished` is sent,
  the `id` is free again.

A refused line replies `"ok": false` with `"error": {"code", "message"}`:

| code | when |
|---|---|
| `not_registered` | the connection has not registered, or another one has registered since |
| `empty_text` | `text` is missing, or nothing is left after cleaning |
| `text_too_long` | more than 300 characters |
| `unsupported_language` | `lang` is not one of the codes above |
| `duplicate_id` | a line with this `id` was accepted and has not finished |
| `rate_limited` | 5 ordinary lines, or 3 critical ones, were already accepted in the last 10 seconds |

#### Finished

Once an accepted line with an `id` has left the speech queue, whether spoken to the end, interrupted or
cancelled, Elite Intel sends exactly one:

```json
{"version": 1, "type": "announce_finished", "id": "a-17", "ok": true}
```

`ok` is `false` only when speech failed: no speech engine took the line, or synthesis or playback failed. A line
without an `id` gets none. A line that fails at once still gets its `announce_result` first.

#### Cancel

FrameShift withdraws a line that went stale before it was heard:

```json
{"version": 1, "type": "announce_cancel", "id": "a-17", "source": "frameshift-command"}
```

A queued line is dropped and a playing one stops, and its `announce_finished` follows. Only the registered
connection may cancel, and only its own lines. A critical line cannot be cancelled. An unknown or finished `id` is
ignored, and nothing is answered. When a connection closes, Elite Intel cancels its unfinished ordinary lines the
same way and sends it nothing more; its critical lines play on.

## What the user hears after a tool call

Elite Intel queues nothing. It speaks one line from `responses*.properties`, `handler.frameshift.*`:

| outcome | when |
|---|---|
| `opened` | `ok: true` |
| `refused` | `ok: false`. The error code and message are logged, not spoken, because they are English text from another program |
| `offline` | no FrameShift registered, or the connection dropped while the call waited |
| `timedOut` | no reply within 5 seconds |
| `unknownPage` | the page, or the tab of that page, is not in the registered list |

The spoken name is the page's label, or the page's and the tab's joined: "Materials, Manufactured".

`FrameShiftLink` hands an announcement to its `Speech`, which returns the line's `VocalisationHandle`; the link
sends `announce_finished` when that handle settles and cancels a line through it. The app's `Speech` is
`MouthSpeech`: it builds the `VocalisationRequestEvent` itself (`systemSpeech`, interruptible, or `missionCritical`,
after a global `TTSInterruptEvent` for a critical line), with the line's language and no voice named, so the Mouth
uses the active ship's voice, and hands it over through `VocalisationRouter.publishToMouth`. Cancelling publishes a
`TTSInterruptEvent` for the request's id. The link takes the speech and the clock as constructor arguments, so its
tests can check what was spoken, settle lines and step the rate window without a TTS engine or a wait.

## How the tool reaches the model

`FrameShiftOpenPageCommand` is an ordinary `@RegisterCommand`:

- `isVisibleForLLM` is true only while FrameShift is registered. A user without FrameShift is never offered
  the tool.
- `parameters()` is read every turn. The model picks **one** value, a page or a page's tab, and never pairs two
  arguments: the `page` parameter's `enum` is every page id, each followed by its tabs as `page/tab`
  (`materials`, `materials/raw`, `materials/manufactured`, ...). One value means a small local model cannot pair a
  tab with the wrong page. Elite Intel splits the value again before it sends the call. The description names only the
  destinations whose name says nothing their id says, with the label FrameShift registered, in its display language
  (`navigation = Routenplaner`). A pair for every label would cost every turn in every language but English, so a
  destination joins `FrameShiftOpenPageCommand.NAMED` only when the routing diagnostic shows the model missing it.
  The German runs of 2026-12-08 added `navigation`, `mining`, `commodities`, `explorer/system-bodies` and
  `materials/trade-planner`.
- Alias phrases (`frameshift_open_page` in `ai_action_aliases*.properties`) carry a variable `{page:X}`. The
  reflex never fires for this command, so the LLM always picks the page.

## Languages

**Status:** built on both sides 2026-12-08 (FrameShift `2.0.0-elite-intel-integration`, Elite Intel
`V2.0-frameshift-integration`). Elite Intel sends `language` on every call that takes it, from `GameLanguage`, and
leaves it out while no journal has named the client language. `materialName` is the HGE card's subtitle, and part
names go on `BuildPartsCard` as they come. A label keeps a typographic apostrophe (`’`) as well as a straight one.

Two kinds of name cross the socket, and each follows the screen the user sees it on:

- **Names of game things** (modules, materials) are in the **game client's language**, so a part on Elite Intel's
  card reads as on the outfitting screen. A tool that answers such names takes an optional `language`: the client
  language Elite Intel reads from the journal header (`GameLanguage`), one of `en`, `fr`, `de`, `es`, `ru` and
  `pt-BR`. Any other value is `invalid_arguments`, and without one FrameShift answers in English. Today
  `frameshift_find_hge`, `frameshift_build_parts`, `frameshift_build_engineering` and `frameshift_find_engineer`
  take it.
- **FrameShift's own words** (page labels) are in **FrameShift's display language** (see
  [FrameShift registers](#frameshift-registers)).

FrameShift names a module or material from, in order: the name the game wrote in journals of that language (module
and material events, the newest; never a `$...;` token), EDDI's translation, the game's English name (FDevIDs), and
its own catalog name. EDDI's translations are community-made, so a name the user has not yet bought, stored or
collected may differ slightly from the game's.

Values the model picks stay English: page ids and the declared HGE materials are what the prompt offers and the
alias phrases match. Display names travel beside them. System, station and engineer names are proper nouns, and
names the user chose (builds, routes) are their own text: neither is translated. Elite Intel translates nothing
FrameShift sends.

Italian, Ukrainian, Polish and European Portuguese users run a game client in one of the six, usually English (Russian for
some Ukrainian players), so they get the client's names, exactly as for the names Elite Intel learns from the
journal (`NameColumns`).

## HGE search

Elite Intel calls:

```json
{"version": 1, "type": "tool_call", "id": "<uuid>", "target": "frameshift-command",
 "tool": "frameshift_find_hge", "arguments": {"material": "Pharmaceutical Isolators", "radius": 200, "language": "de"}}
```

`material` is one FrameShift declared, in its spelling (English in every language). `language` is the game
client's ([Languages](#languages)). `radius` is the range the user named, in light years, and
is left out when they named none, so FrameShift keeps its own setting. FrameShift searches only a few fixed radii
(100, 250, 500, 1000, 5000) and takes the smallest that covers the one asked for.

FrameShift answers with the systems in the order its page shows them:

```json
{"version": 1, "type": "tool_result", "id": "<same uuid>", "source": "frameshift-command", "ok": true,
 "data": {"material": "Pharmaceutical Isolators", "materialName": "Pharmazeutische Isolatoren",
          "reference": "Sol", "radius": 250,
          "systems": [{"name": "La Rochelle", "distance": 16.1}, {"name": "FN Virginis", "distance": 26.5}]}}
```

Elite Intel waits 30 seconds for it (`DEFAULT_SEARCH_TIMEOUT`), because FrameShift paces its Spansh requests.
FrameShift gives up at 25 seconds and answers `search_timeout`, so the user hears why. What the reply may hold:

- `materialName` names the material in `language`, for the card's subtitle. `material` stays the declared name.
- `radius` is the radius searched. A reply without one is refused (`invalid_result`), since the list could not say
  what range it covers.
- The list is cut back to the range the user named (200 of a 250 LY search). Without a named range, it covers
  `radius`.
- A system name is typed into the galaxy map's search box when the user picks it, so it must look like one:
  letters, digits, spaces and `' + . ( ) * / -`, at most 64 characters. A row with any other name, no finite
  distance, a distance past the range, or a repeated name is dropped rather than cleaned, because a cleaned name
  is a different system. At most 50 rows are kept.

### What the user hears and sees

`FrameShiftFindHgeCommand` first says it is asking FrameShift (`handler.frameshift.hge.searching`), then one line. A
HUD display is the overlay or V2.0's phone app with a phone connected (`HudFeed.anyDisplayShowing`), and the same
test decides every list card's wording (ship builds, routes) and whether bookmarks and the HGE list open at all:

| outcome | line |
|---|---|
| systems found, a HUD display on | `found`: the range, and that they are on screen |
| systems found, no HUD display | `foundOverlayOff`: they are on FrameShift's HGE Finder page |
| none in range | `none` |
| `searches_disabled` / `location_unknown` | `searchesOff` / `locationUnknown`: the two the user can fix |
| any other refusal | `refused`; the code and message are logged |
| offline, timed out | `handler.frameshift.offline` / `.timedOut` |
| a material FrameShift did not declare | `unknownMaterial` |

The list itself is never read aloud, for the reason bookmarks are not: a run of catalogue names is noise. It goes
on `HgeCandidatesCard`, a `TemporaryHudCard` like the bookmark card: eight rows a page, each the number, the
system and its distance, with the material and page in the subtitle. It is held in memory until the next search
replaces it. Closing the card, or its two-minute idle close, keeps the list, so a number still navigates.

The commands that work the list:

| command | offered |
|---|---|
| `navigate_to_hge_candidate` | while a list is held, unless the bookmark card is on screen |
| `show_hge_candidates` | while a list is held and its card is not on screen |
| `next_list_page`, `previous_list_page` (shared by every numbered list), `close_hge_candidates` | while its card is on screen |

A numbered list on screen owns "navigate to number 3" (`navigate_to_list_number`, shared by every numbered list). While
the HGE card is up, `navigate_to_location_bookmark` is not offered, and while the bookmark card is up,
`navigate_to_hge_candidate` is not.

## Ship-build parts

**Status:** built for V2.0, 2026-11-29 (Elite Intel `V2.0-ship-build-fsc`, FrameShift `elite-intel-integration`).
Not yet tested live with both apps running.

FrameShift's Ships & Builds page keeps the user's saved builds. A build is a hull and a module for each slot, with
optional engineering. FrameShift owns the build and works out what is still missing, because it has the catalog,
the fleet and the stored modules. Elite Intel owns where to buy: it knows the location, ranks, pledge, credits and
current ship, and it has the Spansh station search, route plotting, reminders and the overlay. Buying the parts and
engineering them are separate jobs. This covers buying only.

### The two tools

FrameShift declares both at registration, with no further fields, as it does `frameshift_find_hge`. Elite Intel
offers the ship-build commands only when both are declared. The protocol stays at `version: 1`.

```json
"tools": [{"name": "frameshift_list_builds"}, {"name": "frameshift_build_parts"}]
```

```json
{"version": 1, "type": "tool_call", "id": "<uuid>", "target": "frameshift-command",
 "tool": "frameshift_list_builds", "arguments": {"hull": "anaconda"}}
```

`hull` is optional. It is the hull as the journal names it, and FrameShift matches it to its own catalog, since the
two name some hulls differently (`type9`, `type_9_heavy`). FrameShift shows Saved Builds and answers with its saved
builds, never the unsaved draft, newest first:

```json
{"version": 1, "type": "tool_result", "id": "<same uuid>", "source": "frameshift-command", "ok": true,
 "data": {"fid": "F1234567", "builds": [
   {"id": "<build id>", "name": "Core mining", "hull": "anaconda", "shipId": 12, "updatedAt": "2026-11-20T18:02:00Z"},
   {"id": "<build id>", "name": "Laser mining", "hull": "anaconda", "shipId": 31, "updatedAt": "2026-11-18T09:40:00Z"}]}}
```

`shipId` is the game's ShipID when the build was made from that ship's recorded loadout, and is left out when the
build began as an empty hull. `fid` is the game account FrameShift is following.

```json
{"version": 1, "type": "tool_call", "id": "<uuid>", "target": "frameshift-command",
 "tool": "frameshift_build_parts", "arguments": {"buildId": "<build id>", "shipId": 12, "language": "de"}}
```

`language` is the game client's, which the part names come back in ([Languages](#languages)). `shipId` is the ship to compare the build with. Elite Intel sends the ship the build was made from, or else the
ship being flown. FrameShift answers `hull_mismatch` for a ship of another hull and `unknown_ship` for one no
longer in the fleet, and Elite Intel then asks again without a ship, which prices the whole build. FrameShift shows
Saved Builds and answers:

```json
{"version": 1, "type": "tool_result", "id": "<same uuid>", "source": "frameshift-command", "ok": true,
 "data": {"fid": "F1234567", "parts": {
          "build": {"id": "<build id>", "name": "Core mining", "hull": "anaconda"},
          "hullOwned": true,
          "toBuy": [{"slot": "internal:3", "symbol": "Int_Refinery_Size4_Class5", "name": "Refinery",
                     "size": 4, "rating": "A", "cost": 1658581, "kind": "standard"}],
          "inStorage": [{"symbol": "Int_DroneControl_Prospector_Size3_Class5", "name": "Prospector Limpet Controller",
                         "system": "Borann"}],
          "engineeringOnly": 3}}}
```

- `toBuy` lists the base modules that are neither fitted on the compared ship (in any slot) nor in storage, and the
  bulkheads when they differ. `symbol` is the game's module symbol. `mount` (`F`, `G`, `T`) is added for a weapon.
  `kind` is `standard`, `guardian` or `powerplay`, because those two are sold under conditions of their own.
- `inStorage` lists modules the user already owns. They are told, not sent shopping for them.
- `engineeringOnly` counts the fitted modules that are the right base but not yet engineered as the build asks.

FrameShift does not load the build into its planner, because that would replace a draft the user may not have
saved. Its refusals: `simulated`, `not_ready`, `no_commander`, `unknown_build`, `build_needs_review`,
`unknown_ship`, `hull_mismatch`, `loadout_unknown`, `lookup_failed` and `invalid_arguments`.

What Elite Intel keeps of a reply (`FrameShiftLink`): build ids of letters, digits, `_` and `-`, hulls of lower-case
letters, digits and `_`, module symbols of letters, digits and `_`, at most 40 builds and 64 parts. Build and part
names are held to plain labels, like page labels. A stored module's system is kept only if it looks like a system
name. A reply without `fid`, or a parts reply without its build, is refused as `invalid_result`. Both calls use the
5-second page timeout, because FrameShift reads its own database.

### What the user says

| user says | command | what happens |
|---|---|---|
| "show my ship builds" | `show_frameshift_ship_builds` | A numbered overlay card (`ShipBuildsCard`). Builds made from the ship being flown come first. |
| "get parts for build 2" | `get_parts_for_frameshift_build` | `frameshift_build_parts` for that build, then the shop search below. Offered while a builds list is held. |
| "use FrameShift to get parts for this ship" | `get_frameshift_parts_for_current_ship` | Lists this hull's builds. The one made from this ShipID is used; otherwise a single build of the hull is used. Several go on the numbered card. None means "no FrameShift build for this ship", and FrameShift opens its Build Planner. |
| "next page", "previous builds page", "close the builds list" | `next_list_page`, `previous_list_page` (shared by every numbered list), `close_ship_builds` | While the builds card is on screen. Closing it keeps the numbers working. |
| "clear the shopping list" | `close_build_parts_list` | While the shopping list has parts on it. |

Builds are picked by number, as bookmarks are. The names are the user's own text, are often alike ("Anaconda core
mining", "Anaconda laser mining"), and the speech engine may not say them well. Two builds for one hull are normal.
To see what is left, the user asks for the build's parts again, which also makes a fresh list.

### Choosing the shop

The user does not have to fly the ship the parts are for. A module can be bought and stored at the station that
sold it, then transferred for a fee to wherever the ship is, or to the user's carrier. So the shop is chosen for
the ship being flown: its pad size and its jump range. `BuildPartsShops` plans at most three stops:

1. **Pledged to a power:** the nearest stronghold carrier of that power, if it is within 6 jumps. There is exactly
   one in each of that power's stronghold systems.
2. **Elite in any profession:** Jameson Memorial in Shinrarta Dezhra, if it is within 6 jumps.
3. **Otherwise,** or for what those stops do not stock: the nearest 40 static stations with fresh outfitting (7
   days), within 500 ly, each picked for the most remaining parts, nearest first among equals. The current system,
   another power's stronghold carrier, a station with no large pad for a large ship, and systems the user cannot
   enter are left out, as in the other station searches.

"6 jumps" is the straight-line distance over the current ship's maximum jump range. An unknown jump range rules out
both discount stops.

Parts are matched on the module symbol, which Spansh lists as `ed_symbol` for every module, so no name is ever
guessed. One request gets each list of candidate stations. Each station carries its whole outfitting list, so a
page of 40 is a few megabytes. Spansh's `modules` filter matches only by name, class and rating, and needs a station
to stock every module asked for, so it cannot find "the shop with the most of these".

Spansh lists each stronghold carrier as a station named `Stronghold Carrier`, in a system whose
`system_power_state` is `Stronghold` and whose `system_controlling_power` is the power (checked 2026-11-29: 806
listed). The power is checked in the reply, because Spansh's power filter matched nothing when tried. The station
type Spansh gives it is wrong (`Planetary Outpost`), so the search does not filter on type. Some listings are
months old, so no freshness window applies to them.

### Guardian and Powerplay modules

- **Guardian** modules are unlocked once, at a Guardian Technology Broker, by handing in parts. The broker does not
  sell them. Once unlocked, they are sold with the other modules at stronghold carriers, Jameson Memorial and any
  station with a Guardian broker. Spansh never lists them, so they count as stocked at the first two stops and
  otherwise go on the list as found nowhere. Elite Intel cannot prove a module was unlocked, so it says the module
  must be unlocked first.
- **Powerplay** modules are sold only at stronghold carriers, and only to a user pledged to that power with enough
  merits. The merits needed differ by power and are not known here, so Elite Intel says the purchase depends on the
  user's Powerplay rank. A user who is not pledged hears that only pledged users can buy them there.

### What the user hears and sees

`FrameShiftBuildShopping` says it is asking FrameShift, and then that it is looking for shops. Then it speaks one
summary, made of these lines where they apply (`handler.frameshift.builds.*`):

- how many parts and what they cost in all, and the credit balance when it is short;
- the first stop and how many of the parts it stocks, how many further stops there are, and how many parts no stop
  stocks;
- the Guardian and Powerplay conditions above;
- how many parts are already in storage, how many fitted modules need engineering only, and that the hull must be
  bought first when the user owns none.

It sets an outfitting reminder for the first stop and plots the route there, unless the ship is already in that
system.

The shopping list goes on `BuildPartsCard`: a heading row per stop that still has parts, the parts under it, then
the parts no stop stocks, at most 8 rows. It stays until the last part is bought or the user closes it. On the
trip to a stop with parts left (the plotted route ends at one, or the ship is in a stop's system) it ranks with the
commodity-search card (`STANDING`, registered after it). Between stops it ranks `BACKGROUND`, below every other card,
so it never hides the mining, exobiology or combat card of what the user is doing meanwhile (changed
2026-12-13: it used to disappear between stops). `ModuleBuy` and `ModuleBuyAndStore` tick a part off by its symbol,
without a word.
`ModuleBuyAndStore` is a journal event registered for this, and the finance ledger now counts its cost too. Part
names on the card are FrameShift's English catalog names.

### Refusals and warnings

| case | what the user hears |
|---|---|
| FrameShift's `fid` is not the account the game is running | FrameShift is following a different commander. Nothing is searched. FrameShift follows one account and one game installation. |
| no saved builds | There are none. Make one in Ships & Builds. |
| none for this hull | There is none, and FrameShift opens its Build Planner. |
| `loadout_unknown`, `simulated`, `build_needs_review`, `not_ready` | A line of its own. Other codes get one general line, and the link logs them. |
| `hullOwned` is false | The hull must be bought at a shipyard first. |
| the parts cost more than the credit balance | The balance is said after the total. |
| nothing left to buy | Nothing is left to buy, with the storage and engineering counts. |
| FrameShift not connected, or no answer | `handler.frameshift.offline`, `handler.frameshift.timedOut`. The commands are offered only while FrameShift is registered with both tools. |

---

## Saved routes

**Status:** built for V2.0, 2026-11-30 (Elite Intel `V2.0-fsc-routes`, FrameShift `2.0.0-ei-routes`). Not yet tested
live with both apps running. The proposal and Dominique's answers are in `FrameShiftRoutesProposal.md`.

A user plots a route on Spansh, imports it into FrameShift's Route Planner, and keeps it there: FrameShift keeps up
to 20, until the user deletes them. Elite Intel reads them and flies one. It never writes a route into FrameShift.
Each app follows the journal on its own, so if one gets the route wrong, the other is not affected.

### The three tools

FrameShift declares all three at registration, with no further fields. Elite Intel offers the route commands only
when all three are declared. The protocol stays at `version: 1`.

```json
"tools": [{"name": "frameshift_list_routes"}, {"name": "frameshift_route_waypoints"}, {"name": "frameshift_track_route"}]
```

`frameshift_list_routes` takes no arguments. FrameShift answers with the carrier and neutron routes in the order its
Navigation screen lists them, so "route 3" is the same route in both apps. Galaxy Plotter routes are left out,
because Elite Intel cannot put a route into the game.

```json
{"fid": "F1234567", "routes": [
  {"id": "<route id>", "name": "Bubble to Colonia", "kind": "carrier", "origin": "Sol", "destination": "Colonia", "waypoints": 46}]}
```

`frameshift_route_waypoints` takes `{"id": "<route id>"}` and answers with every waypoint from origin to destination,
whatever progress FrameShift saved, because a reused route's progress can be weeks old:

```json
{"fid": "F1234567", "id": "<route id>", "kind": "carrier", "waypoints": [
  {"system": "Sol", "address": "10477373803", "coords": [0, 0, 0], "distance": null, "fuel": null,
   "neutron": false, "refuel": false, "jumps": null, "icy_ring": false, "pristine": false}]}
```

`address` is a string of digits, so no digit is lost above 2^53. `icy_ring` and `pristine` are null when unknown (a
route saved before FrameShift kept them, or a neutron route).

`frameshift_track_route` takes `{"id": "<route id>"}` and does what FrameShift's Track button does. A refusal comes
back as `track_refused` with FrameShift's own sentence ("Switch to the plan's ship or duplicate it for the current
ship", "This plan belongs to another carrier"), which Elite Intel adds to what it says. The route is flown either
way. Tracking a completed route starts it over, and tracking a route pauses the one tracked before it.

FrameShift's refusals: `simulated`, `not_ready`, `no_commander`, `unknown_route`, `track_refused`, `lookup_failed`
and `invalid_arguments`.

What Elite Intel keeps of a reply (`FrameShiftLink`): route ids of letters, digits, `_` and `-`, at most 20 routes,
of `carrier` or `neutron` kind, with origin and destination that look like system names. A waypoint list with any
system that does not look like a system name is refused whole, as `invalid_result`: a route flown with a system
dropped would jump past a stop the user planned. All three calls use the 5-second page timeout.

### Every waypoint needs its address and coordinates

Elite Intel flies a route only when every waypoint has its system address and coordinates. Spansh's CSV export has
neither, so a CSV route is refused, and the user is told to download the route from Spansh as JSON and import it
again. Elite Intel does not look the systems up on Spansh: a bubble-to-Colonia route is 40 to 50 jumps, and one
route would cost Spansh as many calls. FrameShift warns at import that a CSV route cannot be flown by Elite Intel.

### What the user says

| user says | command | what happens |
|---|---|---|
| "list FrameShift routes" | `show_frameshift_routes` | A numbered overlay card (`FrameShiftRoutesCard`), each row the route's name and CARRIER or NEUTRON. |
| "use FrameShift route 3" | `use_frameshift_route` | Reads the waypoints and flies the route (`FrameShiftRouteFlight`), below. Offered while a routes list is held. |
| "next page", "previous routes page", "close the routes list" | `next_list_page`, `previous_list_page` (shared by every numbered list), `close_frameshift_routes` | While the routes card is on screen. Closing it keeps the numbers working. |

### Flying a carrier route

A carrier route goes to the user's own fleet carrier only. It replaces the plotted fleet carrier route, the
same table "calculate the carrier route" writes, and is flown the same way ("enter the next carrier destination").
Squadron carriers are not offered: nothing in Elite Intel plots a squadron carrier route, and FrameShift's carrier
plans belong to the user's own carrier.

- **The carrier is on the route** (by system name, its last visit when the route passes a system twice): the legs
  after it are the route.
- **The carrier is somewhere else:** Spansh plots the approach from the carrier to the route's origin, one call,
  with the carrier's own tritium and load, and the route follows it. When the carrier's coordinates are known and
  the origin is more than 2,000 light years away, nothing is plotted and the user is told how far it is.
- **The carrier is at the destination:** there is nothing to fly.

Tritium per jump is Spansh's `fuel_used` from the file (0 when the file had none), and the tritium left after each
jump is counted down from what the carrier holds now. Each jump keeps its icy ring and pristine flags, unknown
reading as no.

### Flying a neutron route

The route replaces the plotted neutron route and is flown the same way ("plot the route to the next neutron star").
When the ship is on the route (by system address, at its last visit), the waypoints after it are the route.
When the ship is elsewhere, the origin is the first waypoint, so the first plot takes the ship to the start.

### What the user hears

The carrier route's own line (destination, jumps, tritium), how many jumps the approach takes when there is one,
whether FrameShift tracks it, then the usual next step. For a neutron route: the destination and how many
waypoints, that the first is the origin when it is, and whether FrameShift tracks it.

| case | what the user hears |
|---|---|
| FrameShift's `fid` is not the account the game is running | FrameShift is following a different commander. Nothing is loaded. |
| no saved carrier or neutron routes | There are none. Import one from Spansh in the Route Planner. |
| a waypoint without address or coordinates | Download the route from Spansh as JSON, not CSV, and import it again. |
| `unknown_route` | The route is no longer saved. Ask for the list again. |
| `simulated`, `not_ready`, `no_commander` | The ship-build lines, which say the same. Other codes get one general line. |
| carrier location unknown | The carrier route's own line. |
| origin too far, approach not plotted | How far it is, or that the approach could not be plotted. |
| already at the destination | There is nothing to fly. |
| FrameShift not connected, or no answer | `handler.frameshift.offline`, `handler.frameshift.timedOut`. |

---

## Tactical HUD

**Status:** built for V2.0 (EI `V2.0-frameshift-integration-hud`, FSC `2.0.0-elite-intel-integration-hud`),
2026-12-03. Not yet tested live with both apps running.

FrameShift declares `{"name": "frameshift_tactical_hud"}` in `tools`. Elite Intel offers the two commands only while
it is declared, so a FrameShift without the switch, or none, is never offered them.

For Elite Intel the choice is whether to use FrameShift's HUD at all: the whole HUD, never single cards or other
settings, which the user sets up in FrameShift. Elite Intel's own overlay and its
`show_hud_overlay`/`hide_hud_overlay` commands are separate and untouched. Every phrase names FrameShift or the
Tactical HUD, so neither pair shadows the other.

```json
{"version": 1, "type": "tool_call", "id": "<uuid>", "target": "frameshift-command",
 "tool": "frameshift_tactical_hud", "arguments": {"action": "hide"}}
```

`action` is `hide` (off) or `show` (on). FrameShift changes its **Enable Tactical HUD** setting, exactly as the switch
on its Tactical HUD page does, so the page shows the same state. Turning it on starts the live renderer, as that
switch does, and clears an Emergency hide left on from earlier. Emergency hide is FrameShift's own panic key and has
no voice command. The answer:

```json
{"enabled": true, "visible": true}
```

`enabled` is the setting, `visible` whether the HUD draws right now, on the desktop or in a headset. After turning it
on it may not, with the galaxy map open or the HUD suppressed in that context; FrameShift waits up to 3 seconds for
the renderer to start and report drawing before it answers. No `fid`: the HUD is not commander data. A reply missing
either boolean is refused as `invalid_result`. The call uses the 5-second page timeout.

FrameShift's refusals: `invalid_arguments`, `not_ready` (settings still loading, or FrameShift running outside its
desktop app), `hud_failed` (the setting could not be saved) and `emergency_hidden` (turning it on saved the setting,
but an Emergency hide could not be cleared and still keeps the HUD off screen: the user presses **Resume when
eligible** on FrameShift's Tactical HUD page). Their messages are logged (`elite.intel.integration` logs at info),
never spoken.

| user says | command |
|---|---|
| "turn off the FrameShift HUD", "hide the tactical HUD", "stop using the FrameShift HUD" | `hide_frameshift_hud` |
| "turn on the FrameShift HUD", "show the tactical HUD", "use the FrameShift HUD" | `show_frameshift_hud` |

Like every command they need the game loaded and in focus (`needsGameInFocus()`), although the HUD belongs to
another app.

| outcome | the user hears |
|---|---|
| off | `handler.frameshift.hud.off` |
| on, drawing | `handler.frameshift.hud.on` |
| on, not drawing yet | `handler.frameshift.hud.onWhenAllowed`: it appears once this screen allows it |
| `not_ready` | `handler.frameshift.hud.notReady` |
| `emergency_hidden` | `handler.frameshift.hud.emergencyHidden`: on, but Emergency hide keeps it off screen; press Resume when eligible in FrameShift |
| any other refusal | `handler.frameshift.hud.refused` |
| FrameShift not connected, or no answer | `handler.frameshift.offline`, `handler.frameshift.timedOut` |

The commands are `HideFrameShiftHudCommand` and `ShowFrameShiftHudCommand`; `FrameShiftTacticalHud` picks the line.

### Tactical HUD layouts

**Status:** built for V2.0 (EI `V2.0-frameshift-hud-modes`, FSC `2.0.0-frameshift-hud-modes`), 2026-12-13. Not yet
tested live with both apps running. Requested by FrameShift's maintainer; FrameShift's side is in its
`docs/ELITE-INTEL.md` ("Select a Tactical HUD layout by voice") and `src/lib/hud-voice.ts`.

FrameShift declares `{"name": "frameshift_set_hud_mode"}` in `tools`, beside the on/off switch. Elite Intel offers the
two layout commands only while it is declared; the on/off commands above still need `frameshift_tactical_hud` and are
unchanged.

```json
{"version": 1, "type": "tool_call", "id": "<uuid>", "target": "frameshift-command",
 "tool": "frameshift_set_hud_mode", "arguments": {"mode": "combat", "temporary": true}}
```

`mode` is `automatic`, `mining`, `exobiology`, `combat`, `notifications` or `minimal`. `temporary` is optional and
false by default, so Elite Intel sends it only when it is true, and never with `automatic` (FrameShift refuses that
pair as `invalid_arguments`, so Elite Intel does not ask). A saved choice turns the HUD on, saves the layout and ends
any temporary one; `automatic` hands the choice back to FrameShift's activity detection. A temporary one is
FrameShift's 60-second override, after which the saved layout returns; it needs the HUD on and a live game session.
The answer:

```json
{"enabled": true, "visible": false, "requestedMode": "automatic", "effectiveMode": "combat", "temporaryMode": "combat"}
```

`requestedMode` is the saved layout, `effectiveMode` the one drawn now and `temporaryMode` the override or `null`.
`visible` is whether the HUD draws right now (false with the galaxy map open, a menu, Emergency hide or another rule
hiding it) or `null` when FrameShift could not read its renderer. A reply without `enabled` or a `requestedMode`
Elite Intel knows is refused as `invalid_result`. The call uses the 5-second page timeout, and the user hears
nothing until FrameShift answers.

Two commands rather than one with a boolean, for the reason the on/off pair is two: a phrase that pins the layout as
a literal reflexes without the model, and "for a minute" never has to be read out as `temporary: true`. Phrases that
do not name FrameShift say "mining HUD", "exobiology HUD" and the like; combat always names FrameShift or the tactical
HUD, or says "for a minute", because "combat mode" and "analysis HUD" are the game's own cockpit modes
(`switch_to_combat_mode`, `switch_to_analysis_mode`).

| user says | command | arguments |
|---|---|---|
| "switch to the mining HUD", "FrameShift combat HUD", "minimal HUD" | `set_frameshift_hud_layout` | `{"mode": "<layout>"}` |
| "put the FrameShift HUD back on automatic" | `set_frameshift_hud_layout` | `{"mode": "automatic"}` |
| "show the combat HUD for a minute" | `show_frameshift_hud_layout_for_a_minute` | `{"mode": "<layout>", "temporary": true}` |

The model's parameter is `layout`; `automatic` is not among the one-minute command's values.

What the user hears comes from the answer, never the request: the override when there is one
(`handler.frameshift.hudLayout.forAMinute`), automatic when that is what FrameShift keeps
(`handler.frameshift.hudLayout.automatic`), the saved layout otherwise (`handler.frameshift.hudLayout.saved`). Layout
names are `handler.frameshift.hudLayout.name.<mode>`, in FrameShift's own words for each language where it has them.
Then, unless `visible` is true, `handler.frameshift.hudLayout.hidden` (false: the layout is chosen, the HUD is hidden
right now) or `handler.frameshift.hudLayout.visibilityUnknown` (`null`).

| refusal | the user hears |
|---|---|
| `hud_disabled` | `handler.frameshift.hudLayout.hudOff`: turn the HUD on first |
| `not_ready`, for a minute | `handler.frameshift.hudLayout.notLive`: only during a live game |
| `not_ready`, saved | `handler.frameshift.hud.notReady` |
| any other, with a message | `handler.frameshift.hudLayout.refusedBecause` with FrameShift's sentence, made plain and capped as for a route it would not track |
| any other, no message | `handler.frameshift.hudLayout.refused` |
| FrameShift not connected, or no answer | `handler.frameshift.offline`, `handler.frameshift.timedOut` |

The two codes the user can act on get Elite Intel's own sentence in their language, because FrameShift's
messages cross the socket in English. The commands are `SetFrameShiftHudLayoutCommand` and
`ShowFrameShiftHudLayoutForAMinuteCommand`; `FrameShiftHudLayouts` reads the parameter and picks the line.

---

## Cockpit mirror

**Status:** the mirror tool is built for V2.1 (EI `V2.1`, FSC `2.1.0`), 2026-12-23. Not yet tested with both apps
running, nor in a headset. [Capturing the seat position](#seat-position) is built too.
So are [scrolling](#scrolling) and the rules for [keeping the phrases apart](#keeping-the-phrases-apart).

FrameShift 2.1.0 can show its own window as a panel fixed in the VR cockpit (Windows and SteamVR only; its
`docs/tactical-hud/COCKPIT-MIRROR.md`). The user works it by voice while flying: open a page with `frameshift_open_page`,
and it changes on the panel. Everything goes over the socket. Elite Intel presses no key for it, neither in the game
nor in FrameShift.

FrameShift declares `{"name": "frameshift_mirror"}` in `tools` only while the user has the mirror enabled in its
Virtual reality settings. It registers again on the same connection when that changes, so a user without the mirror is
never offered the command.

```json
{"version": 1, "type": "tool_call", "id": "<uuid>", "target": "frameshift-command",
 "tool": "frameshift_mirror", "arguments": {"action": "show"}}
```

`action` is `show`, `hide`, `toggle` or `status`, which changes nothing. The answer:

```json
{"requested": true, "visible": false, "reason": "suppressed"}
```

`requested` is whether the mirror is switched on, `visible` whether it draws right now, and `reason` says why.
FrameShift waits up to 3 seconds for its renderer to act before it answers, so the answer is what the user sees. Elite
Intel reads `requested` and `reason`; a reply without a `reason` it knows is refused as `invalid_result`. The call uses
the 5-second page timeout.

One command, `control_frameshift_mirror`, with the action as its parameter. Four tools with nearly the same words would
compete for every phrase. The aliases name the action (`show the mirror {action:show}`), so they run without the model.

| user says | `action` |
|---|---|
| "show the mirror", "open the mirror", "turn on the mirror" | `show` |
| "hide the mirror", "close the mirror", "turn off the mirror" | `hide` |
| "toggle the mirror" | `toggle` |
| "is the mirror on" | `status` |

What the user hears comes from the answer, never the request. After `hide`, a mirror that is no longer requested is
simply hidden, whatever else would have kept it off screen.

| `reason` | the user hears (`handler.frameshift.mirror.*`) |
|---|---|
| `visible`, `hidden`, `starting` | the line of that name |
| `suppressed` (a panel, map or the SteamVR dashboard is open, or the game is minimised) | `suppressed`: on, and it appears once this screen allows it |
| `calibration_required` | `calibrationRequired`: capture the seat position first |
| `emergency_hidden` | `emergencyHidden`: press Resume when eligible in FrameShift |
| `hud_off`, `vr_off` | `hudOff`, `vrOff`: what to turn on first |
| `headset_unavailable`, `not_in_cockpit`, `window_unavailable` | `headsetUnavailable`, `notInCockpit`, `windowUnavailable` |
| `shortcut_busy` (`requested` and `visible` are `null`) | `shortcutBusy`: another program holds the mirror shortcut, so FrameShift cannot tell |
| `failed`, or a refusal with `mirror_failed` or any other code | `failed` |
| `unavailable`, or a refusal with `not_ready` | `handler.frameshift.hud.notReady` |
| FrameShift not connected, or no answer | `handler.frameshift.offline`, `handler.frameshift.timedOut` |

The command is `ControlFrameShiftMirrorCommand`, which picks the line too; FrameShift's side is
`src/lib/mirror-voice.ts` and "VR cockpit mirror" in its `docs/ELITE-INTEL.md`.

### Seat position

**Status:** built for V2.1, 2026-12-23. Not yet tested with both apps running, nor in a headset.

FrameShift 2.1.0 fixes both the mirror and its Tactical HUD cards in the cockpit, relative to the seat position the
user captures while looking straight ahead. It forgets the position with every new flight, and its own button for it
cannot be pressed from inside a headset. Without a position, neither the mirror nor the cards appear.

FrameShift declares `{"name": "frameshift_capture_seat_position"}` while its Tactical HUD is set to show in a headset,
with the mirror on or off, and registers again when that changes. It is its own tool and not an action of the mirror,
because the cards need it too. It takes no arguments:

```json
{"version": 1, "type": "tool_call", "id": "<uuid>", "target": "frameshift-command",
 "tool": "frameshift_capture_seat_position", "arguments": {}}
```

FrameShift captures where the head is at that moment and answers within about 3 seconds. Elite Intel reads `reason`; a
reply without one it knows is refused as `invalid_result`.

```json
{"captured": true, "reason": "captured"}
```

A mirror that was on before the capture comes back by itself in its new place.

| user says | command |
|---|---|
| "capture my seat position", "calibrate my seat", "set the FrameShift HUD position" | `capture_frameshift_seat_position` |

It has no parameters, so its phrases run without the model. No phrase is "center view", "recenter view" or "reset":
those are `reset_head_look_ahead`, which presses a key in the game. When the mirror needs the position, VEGA names the
phrase to say, and a test holds that sentence to a phrase that works in every language.

| `reason` | the user hears |
|---|---|
| `captured` | `handler.frameshift.seat.captured` |
| `suppressed` (a panel, map or the SteamVR dashboard is open, or on foot) | `handler.frameshift.seat.suppressed`: go back to the cockpit view and try again |
| `not_in_cockpit`, `emergency_hidden`, `hud_off` | `handler.frameshift.seat.notInCockpit`, `.emergencyHidden`, `.hudOff` |
| `vr_off`, `headset_unavailable` | the mirror's lines |
| `failed`, or a refusal with any code but `not_ready` | `handler.frameshift.seat.failed` |
| `unavailable`, or a refusal with `not_ready` | `handler.frameshift.hud.notReady` |
| FrameShift not connected, or no answer | `handler.frameshift.offline`, `handler.frameshift.timedOut` |

The command is `CaptureFrameShiftSeatPositionCommand`; FrameShift's side is `src/lib/seat-voice.ts` and "Seat position"
in its `docs/ELITE-INTEL.md`.

### Scrolling

**Status:** built for V2.1 (EI `V2.1`, FSC `2.1.0`), 2026-12-23. Not yet tested with both apps running.

FrameShift declares `{"name": "frameshift_scroll"}` whenever it connects. It moves the page FrameShift has open:

```json
{"version": 1, "type": "tool_call", "id": "<uuid>", "target": "frameshift-command",
 "tool": "frameshift_scroll", "arguments": {"direction": "down"}}
```

`direction` is `up`, `down`, `top` or `bottom`; `up` and `down` move by most of a screen. FrameShift answers whether
anything moved. A reply without `moved` is refused as `invalid_result`. The call uses the 5-second page timeout.

```json
{"moved": true}
```

| user says | command |
|---|---|
| "scroll FrameShift down", "scroll up in FrameShift", "scroll FrameShift to the top" | `scroll_frameshift_page` |
| "scroll down", "scroll up", "scroll to the top", "scroll the list to the end" | `scroll_list_or_frameshift_page` |

Two commands, because only the words tell whether the user means FrameShift. The first always scrolls FrameShift. The
second decides in code: a numbered list on the overlay or a connected phone turns its page (`top` and `bottom` go to its
first and last page, where `next_list_page` turns a single one), and without one FrameShift's page scrolls. A phrase belongs to one action, or the reflex gives it up
(`AliasPhraseCollisionTest`), so "scroll down" could not be an alias of both. `navigate_to_list_number` decides the
same way.

A page that moved is its own answer, so nothing is said.

| answer | the user hears |
|---|---|
| `moved` false, for `up` and `top` | `handler.frameshift.scroll.atTop` |
| `moved` false, for `down` and `bottom` | `handler.frameshift.scroll.atEnd` |
| any refusal | `handler.frameshift.scroll.failed` |
| FrameShift not connected, or no answer | `handler.frameshift.offline`, `handler.frameshift.timedOut` |

The commands are `ScrollFrameShiftPageCommand` and `ScrollListOrFrameShiftPageCommand`; FrameShift's side is
`src/lib/scroll-voice.ts` and "Scrolling" in its `docs/ELITE-INTEL.md`, which says what scrolls when a dialog or a list
with its own scroll bar is open.

### Keeping the phrases apart

FrameShift's mirror and scrolling share their verbs with the game's panels and with Elite Intel's own overlay. These
rules keep them apart.

1. **The noun decides.** A command is offered only when its word was said (`ai_action_cues*.properties`): "mirror" for
   the mirror, the seat, calibrating or FrameShift for the seat position, "scroll" for scrolling, FrameShift for
   scrolling FrameShift whatever else is open, "overlay" or "HUD" for moving Elite Intel's overlay.
2. **No bare directions.** "Up", "down", "top" and "bottom" alone belong to nobody.
3. **A command needs the display it works on.** `move_hud_overlay_to_screen_section` is offered only while the overlay
   is showing, and does not open a hidden one. `show_hud_overlay` is the exception: it is for a hidden overlay.
   `next_list_page` and `previous_list_page` are offered only while a numbered list is open and a display shows it
   (`NumberedCards.onDisplay`): the overlay, or a phone that is connected. A phone that is paired but not connected does
   not count. The phone has no pages of its own, and scrolls to the rows of the page turned to.
4. **An open list owns plain scrolling.** While the overlay or a connected phone shows a numbered list, "scroll down"
   turns its page. Otherwise it scrolls FrameShift. "Scroll FrameShift down" always scrolls FrameShift. "Next page"
   stays with the list and the game. Whether the user is wearing a headset, and so cannot see the phone, is not known. A
   list they stopped using closes by itself after two minutes, and naming FrameShift gets past it at once.

`ScrollCommandsTest` routes these phrases with everything offered at once, and `ActionCueGateTest` holds every language to
the cue words.

---

## Build engineering

**Status:** built for V2.0, 2026-12-08 (Elite Intel `V2.0-frameshift-integration`, FrameShift
`2.0.0-elite-intel-integration`). Not yet tested live with both apps running. Slice 2 of the
[build plan](FrameShiftIntegrationPlan.md).

The step after the shopping list. FrameShift knows the blueprints, their material costs, which engineer offers which
module at which grade, where each works, and the user's access to each from `EngineerProgress`. Elite Intel knows
where the ship is, plots the route, sets the reminder, keeps the card and reads each `EngineerCraft`. FrameShift
says what is left and who can do it; Elite Intel does the flying.

### The tool

FrameShift declares `{"name": "frameshift_build_engineering"}` in `tools`. Elite Intel offers the engineering
commands only while it is declared together with the two ship-build tools, because a build is picked from their list.

```json
{"version": 1, "type": "tool_call", "id": "<uuid>", "target": "frameshift-command",
 "tool": "frameshift_build_engineering", "arguments": {"buildId": "<build id>", "shipId": 12, "language": "de"}}
```

`buildId` and `shipId` are as for `frameshift_build_parts`: the ship the build was made from, else the ship being
flown, and Elite Intel asks again without a ship on `hull_mismatch` or `unknown_ship`. `language` is the game
client's ([Languages](#languages)). FrameShift opens Engineering on its Engineering Planner tab while it answers. It
reads and changes nothing: no goal is created and no blueprint pinned.

```json
{"version": 1, "type": "tool_result", "id": "<same uuid>", "source": "frameshift-command", "ok": true,
 "data": {"fid": "F1234567", "engineering": {
   "build": {"id": "<build id>", "name": "Core mining", "hull": "anaconda"},
   "modules": [
     {"slot": "core:2", "journalSlot": "frameshiftdrive", "symbol": "Int_Hyperdrive_Size5_Class5",
      "name": "Frameshift-Antrieb", "blueprint": "FSD_LongRange", "blueprintName": "Erhöhte Reichweite", "grade": 5,
      "experimental": "special_fsd_heavy", "experimentalName": "Mass manager",
      "fittedBlueprint": "FSD_LongRange", "fittedGrade": 3,
      "engineer": {"name": "Felicity Farseer", "system": "Deciat", "address": "6681123623626",
                   "station": "Farseer Inc", "access": "unlocked", "rank": 5, "maxGrade": 5, "distance": 92.4},
      "materials": [{"symbol": "dataminedwake", "required": 9}]}],
   "materials": [
     {"symbol": "dataminedwake", "name": "Datamined Wake Exceptions", "category": "encoded", "grade": 5,
      "required": 9, "owned": 4, "missing": 5}],
   "trades": [
     {"category": "encoded", "from": "scandatabanks", "fromName": "Classified Scan Fragment", "give": 36,
      "to": "dataminedwake", "toName": "Datamined Wake Exceptions", "get": 5}]}}}
```

- **`modules`** are the build's engineered modules that are not yet engineered as it asks, compared with the ship
  `shipId` names: a fitted module in that slot with the same base module, the same blueprint, at least the grade, and
  the experimental effect when one is asked, is left out. With no ship, every engineered module of the build is
  listed. What is fitted is the ship's recorded `Loadout`, except in a slot where an `EngineerCraft` on that ship is
  newer: the game writes no `Loadout` after crafting, so until the next one the last craft is what is fitted (fixed
  2026-12-13, report 946YTE: finished modules came back as still to do). `slot` is FrameShift's slot id, `journalSlot` the slot as the journal names it, lower case (`frameshiftdrive`,
  `slot03_size5`, `largehardpoint1`), which Elite Intel matches `EngineerCraft` on. `blueprint` and `experimental`
  are the game's symbols, as `EngineerCraft` writes them; `experimental` is there only while the effect is still to
  apply. `fittedBlueprint` and `fittedGrade` are the engineering on the same base module in that slot now, absent
  when there is none. The `*Name` fields are display names in `language`; experimental effects have no translation
  source yet, so they come in English.
- **`engineer`** is who FrameShift's planner picks for that module: an engineer who offers that module up to the grade
  and works that blueprint, unlocked first, then nearest. It is absent when no engineer FrameShift knows of can do
  it. `access` is the journal's `EngineerProgress` state in lower case: `unlocked`, `acquainted`, `invited`,
  `known`, `barred`, or `unknown` when no record was seen. `rank` is the user's workshop grade with that engineer
  from the journal, absent when unknown. `maxGrade` is the highest grade that engineer offers for the module.
  `distance` is in light years from the user's current system, absent when either position is unknown. `address` is
  the system's address, a string of digits.
- **A module's `materials`** is what its own engineering still costs, for the grades and effect counted below: every
  material by its journal symbol with its `required` count, short or not. Elite Intel sums one engineer's modules and
  checks them against the materials it tracks from the journal (added 2026-12-13; additive, and a FrameShift that
  sends none leaves Elite Intel saying nothing about the next engineer's materials).
- **`materials`** is the shortfall across every listed module: the blueprint's grades above the fitted one on the
  same blueprint (all of them otherwise), at the rolls the build plans, plus the experimental effect. Only materials
  that are short, or whose count FrameShift does not know, are listed. `owned` and `missing` are absent when the count
  is unknown. `category` is `raw`, `manufactured`, `encoded` or `other`.
- **`trades`** are suggested trades at a material trader, one per short material at most: from a material of the
  same category that the plan does not need, that the user holds enough of, for the fewest given up. One source is
  not spent twice.

Refusals are the build-parts codes: `simulated`, `not_ready`, `no_commander`, `unknown_build`,
`build_needs_review`, `unknown_ship`, `hull_mismatch`, `loadout_unknown`, `lookup_failed` and `invalid_arguments`.

What Elite Intel keeps of a reply (`FrameShiftLink`): at most 64 modules, 64 materials and 16 trades, and 32
materials per module (symbols lower-cased, counts of at least 1); symbols,
blueprints and experimental effects of letters, digits and `_`; journal slots of lower-case letters, digits and `_`;
grades 1 to 5; names held to plain labels; an engineer only with a plain name, a system that looks like a system
name and an address of digits, and a known `access` (anything else counts as `unknown`). A reply without `fid` or
its build is refused as `invalid_result`. The call uses the 5-second page timeout.

### What the user says

| user says | command | what happens |
|---|---|---|
| "engineer build 2" | `engineer_frameshift_build` | `frameshift_build_engineering` for that build. Offered while a builds list is held. |
| "what engineering is left on this ship?", "use FrameShift to engineer this ship" | `get_frameshift_engineering_for_current_ship` | The build of the ship being flown, chosen as the parts command chooses it. |
| "find a trader for my engineering materials" | `find_trader_for_frameshift_engineering` | The nearest material trader of the first suggested trade's kind (the existing trader search), with that kind's trades in the arrival reminder. Offered while the plan has trades. |
| "take me to the next engineer" | `navigate_to_next_build_engineer` | The next unlocked engineer on the plan with modules left, other than the one in the ship's system, in the plan's order. Says whether the materials for that engineer's modules are held, sets the reminder and plots the route. From the plan held: FrameShift is not asked. Offered while there is such an engineer. |
| "clear the engineering plan" | `close_build_engineering_list` | While the plan has modules on it. |

### What the user hears and sees

`FrameShiftBuildEngineering` says it is asking FrameShift, then speaks one summary of these lines where they apply
(`handler.frameshift.engineering.*`):

- how many modules are left to engineer, at how many engineers;
- the first stop: the nearest unlocked engineer with work, its base and system, and how many modules there;
- that no engineer it needs is unlocked yet, or how many must be unlocked first, and that FrameShift's unlock tree
  shows how;
- the first module no engineer can do, with its grade, and how many more;
- how many materials are short, and how many trades cover some of them.

It sets a reminder at the first stop's base naming the blueprints and grades, and plots the route there unless the
ship is already in that system.

The plan goes on `BuildEngineeringCard`: a heading row per engineer stop with modules left (the engineer, the
system), its modules under it as blueprint and grade, then the modules no engineer can do, then the short materials
with what is held, then the trades, at most 8 rows. Like `BuildPartsCard`, it stays until the last module is done or
the user closes it, ranking `STANDING` on the trip to an engineer with work left (the plotted route ends at one,
or the ship is in one's system) and `BACKGROUND` between engineers. Nothing moves on by itself when an engineer is
finished: the user may have materials to gather first, and says "take me to the next engineer" when ready
(decided 2026-12-13, report 946YTE, where the card went blank after the first engineer). An `EngineerCraft` on the
compared ship (by ShipID, or any ship when the build has none) whose slot, blueprint and level meet a module, with
its experimental effect when one is asked, ticks that module off, without a word. Each craft is logged
(`elite.intel.ui.overlay` logs at info): what it ticked off, or that it matched nothing, or that no plan was held.

"Take me to the next engineer" speaks the stop (`nextStop`), then either that every material its modules need is
held (`materialsReady`) or how many are short, the first three named with what is held and needed
(`materialsShortFor`, `materialHeld`, `materialsShortMore`). It still plots the route: going to trade or gather first
is the user's choice. With no such engineer it says `noNextEngineer`.

| outcome | the user hears |
|---|---|
| plan found | the summary above |
| nothing left to engineer | `nothingLeft` |
| FrameShift's `fid` is not the game's | the build commands' different-commander line |
| build-parts refusals | the build-parts lines |
| FrameShift not connected, or no answer | `handler.frameshift.offline`, `handler.frameshift.timedOut` |

## Find an engineer

**Status:** built for V2.0, 2026-12-08 (Elite Intel `V2.0-frameshift-integration`, FrameShift
`2.0.0-elite-intel-integration`). Not yet tested live with both apps running. Slice 3 of the
[build plan](FrameShiftIntegrationPlan.md).

"Who can engineer my FSD to grade 5?" FrameShift knows which engineer offers which module at which grade, where each
works and the user's access to each. Elite Intel knows what is fitted, so it names the module the way the game does,
by the fitted module's journal symbol, and the prompt needs no list of module names.

### The tool

FrameShift declares `{"name": "frameshift_find_engineer"}` in `tools`.

```json
{"version": 1, "type": "tool_call", "id": "<uuid>", "target": "frameshift-command",
 "tool": "frameshift_find_engineer", "arguments": {"symbol": "Int_Hyperdrive_Size5_Class5", "grade": 5, "language": "de"}}
```

`symbol` is a module's journal symbol as the `Loadout` event names it, in any case. `grade` is optional, 1 to 5: the
grade the user wants. Without it, every engineer who offers the module at any grade is listed. `language` is the game
client's ([Languages](#languages)). FrameShift opens Engineering on its Overview tab while it answers, and changes
nothing.

```json
{"version": 1, "type": "tool_result", "id": "<same uuid>", "source": "frameshift-command", "ok": true,
 "data": {"fid": "F1234567",
   "module": {"symbol": "Int_Hyperdrive_Size5_Class5", "name": "Frameshift-Antrieb"},
   "engineers": [
     {"name": "Felicity Farseer", "system": "Deciat", "address": "6681123623626", "station": "Farseer Inc",
      "access": "unlocked", "rank": 5, "maxGrade": 5, "distance": 92.4},
     {"name": "Mel Brandon", "system": "Luchtaine", "address": "2827992680811", "station": "The Brig",
      "access": "known", "maxGrade": 5, "distance": 21.7}]}}
```

- **`module.name`** is the module in `language`, as the outfitting screen names it.
- **`engineers`** are the ship engineers who offer that kind of module at `grade` or above, unlocked first, then
  nearest, at most 12. Each has the fields of a [build engineering](#build-engineering) `engineer`; `maxGrade` is the
  highest grade they offer for this module. An empty list means none offers it at that grade.

Refusals: `unknown_module` (no module has that symbol), `not_engineerable` (no engineer works on that module at
all), and the shared `simulated`, `not_ready`, `no_commander`, `lookup_failed` and `invalid_arguments`.

What Elite Intel keeps of a reply (`FrameShiftLink`): at most 12 engineers, each held to the build-engineering
engineer rules, and the module's name as a plain label (the symbol stands in without one). A reply without `fid` is
refused as `invalid_result`. The call uses the 5-second page timeout.

### What the user says

| user says | command | what happens |
|---|---|---|
| "who can engineer my FSD to grade 5?", "nearest engineer for my shields" | `find_frameshift_engineer` | The module named is matched against the fitted ones (below), and `frameshift_find_engineer` asked for its symbol. |
| "navigate to engineer 2" | `navigate_to_engineer` | Plots the route to that engineer and sets the reminder. Offered while a list is held, unless the bookmark or HGE card is on screen. |
| "next page", "next page of engineers", "previous engineer page" | `next_list_page`, `previous_list_page` | While the card is on screen. Shared by every numbered list: they turn whichever one is on screen. |
| "close the engineer list" | `close_engineers_list` | Takes the card down. The list is kept, so a number still works. |

**Which fitted module.** The model passes the module as the user named it, in English where it can. Elite Intel
compares it with the readable names of the modules on the ship (`ModuleNames`): the common short forms first (FSD,
AFMU, SCB, HRP, MRP, DSS), then word by word, where a plural or a word cut short still counts, then through the
module catalogue, which also knows the names in the user's and the game client's language. When several modules
match, the one whose name the words cover best wins ("shields" is the shield generator, not the shield cell bank),
then the first on the ship. A module that is not fitted is said to be not fitted: FrameShift's Engineering pages
cover the modules the user does not own.

### What the user hears and sees

| outcome | the user hears |
|---|---|
| engineers found | how many offer the module (at the grade, when one was named), the nearest unlocked one with its system and distance, or that none is unlocked yet and the unlock tree shows how; then to say "navigate to engineer" and a number |
| one engineer | the same, and the route is plotted to them at once, with the reminder set |
| none at that grade | `handler.frameshift.findEngineer.noneAtGrade` |
| no such module fitted | `handler.frameshift.findEngineer.notFitted` |
| `unknown_module`, `not_engineerable` | `handler.frameshift.findEngineer.notEngineerable` |
| FrameShift's `fid` is not the game's | the build commands' different-commander line |
| FrameShift not connected, or no answer | `handler.frameshift.offline`, `handler.frameshift.timedOut` |

The list goes on `EngineersCard` under the module's name: each row is the number, the engineer, the grade they offer,
the system and distance, and `LOCKED` on one not yet unlocked. It is temporary, like the HGE card. "Navigate to
engineer 3" closes it, plots the route and sets a reminder at the engineer's base that names the module and grade. A
locked engineer is said to be locked as the route is plotted.

## Take me there

**Status:** built for V2.0, 2026-12-08 (Elite Intel `V2.0-frameshift-integration`, FrameShift
`2.0.0-elite-intel-integration`). Not yet tested live with both apps running. Slice 4 of the
[build plan](FrameShiftIntegrationPlan.md).

A FrameShift market alert names a station in another system, and the user wants to go. The game plots a route only
to a system; the user picks the station on the left panel once there. So "take me there" plots to the alert's system,
and nothing more.

### The message

FrameShift sends it on its own; it is not spoken and gets no reply:

```json
{"version": 1, "type": "alert_destination", "source": "frameshift-command", "fid": "F1234567",
 "system": "Diaguandri", "address": "670417429889"}
```

- `address` is the system's address (id64) as digits, a string because FrameShift's JavaScript would lose digits of
  a number past 2^53. It comes from the market search: Spansh's `system_id64`, EDData's `systemAddress`. A market row
  without one sends nothing.
- FrameShift sends it when it shows a market alert's pop-up (Market Alerts on, the alert enabled, a new match), for a
  system other than the user's, by address or by name, and only while Elite Intel has accepted its registration.
  Nothing is kept to send later. FrameShift does not speak market alerts or put them on the overlay; the pop-up in
  its window is the alert.
- Elite Intel ignores the message from a connection that has not registered, or with a game account, system name or
  address it cannot use (the HGE candidates' rules; an address that is not a 64-bit number). There is no answer
  either way.

### What Elite Intel does with it

`FrameShiftLink` holds the last destination for two minutes, through a disconnection: the alert was delivered either
way. While it holds one for the game account playing and the ship is not in that system (by address; by name before
the journal has given an address), `navigate_to_frameshift_destination` is offered:

| The user says | Elite Intel |
|---|---|
| "take me there", "plot it", "set a course there" | Plots the route to the system and says "Plotting a route to Diaguandri. Pick the station on the left panel when we arrive." It then forgets the destination, so the phrase is not held after it has been answered. |

There is no reminder: nothing in Elite Intel can steer the user to the station inside the system. A market alert has
the station's name in FrameShift's pop-up, and that is where the user reads it.

## Powerplay targets

**Status:** built for V2.0, 2026-12-08 (Elite Intel `V2.0-frameshift-integration`, FrameShift
`2.0.0-elite-intel-integration`). Not yet tested live with both apps running. Slice 5 of the
[build plan](FrameShiftIntegrationPlan.md).

FrameShift's Powerplay page keeps up to 200 target systems the user saved, each with a priority and what it was
saved for. Elite Intel knows the pledge and finds power conflict zones, but keeps no target list.

### The tool

FrameShift declares `{"name": "frameshift_list_power_targets"}` in `tools`. It takes no arguments; FrameShift opens
its Powerplay page while it answers, and changes nothing:

```json
{"fid": "F1234567", "count": 2,
 "targets": [{"system": "Diaguandri", "address": "670417429889", "priority": "high", "type": "acquisition",
              "distance": 18.7}]}
```

- Every saved target, whatever the Targets view filters: highest priority first, then nearest to the user, then by
  name. The page sorts by its own filters from its own reference system, and a list read out by voice must not leave
  out a target a forgotten page filter hides. `count` is every saved target; `targets` holds the first 50.
- `address` is the system's address as digits, or null. `priority` is `high`, `normal` or `low`. `type` is
  `acquisition`, `reinforcement`, `undermining`, `defence` or null. `distance` is light years from the user, or null.
- Not sent: the note (the user's own text), and the system's power and state, which Elite Intel does not show.

Elite Intel keeps a target whose system name passes the HGE candidates' rules; an unknown priority is normal, an
unknown type or a bad address or distance is left out. Refusals: the shared `simulated`, `not_ready`,
`no_commander`, `lookup_failed` and `invalid_arguments`.

### What the user says

| The user says | Elite Intel | Offered |
|---|---|---|
| "show my Powerplay targets" | `show_frameshift_power_targets`: lists them on the card and says how many, and how many more FrameShift keeps when it has over 50 | While FrameShift declares the tool and the user is pledged (not while the pledge is unknown) |
| "navigate to power target 2" | `navigate_to_power_target`: closes the card and plots the route, or says the ship is already there (by address; by name for a target without one) | While a list is held and no other numbered list is on screen |
| "next page", "next page of power targets" | `next_list_page`, `previous_list_page` | While the card is on screen. Shared by every numbered list. |
| "close the power target list" | `close_power_targets_list`: the list is kept, so the numbers still work | While the card is on screen |

### The card

Titled POWERPLAY TARGETS under the power pledged to, a temporary card like the HGE candidates. Each row is the
number, the system, HIGH or LOW (normal is not marked), what it was saved for, and the distance.

The four numbered lists with a "navigate to ... N" of their own (bookmarks, HGE candidates, engineers, Powerplay
targets) each step aside while another of them is on screen (`NumberedCards`), so the list in front of the user owns
"navigate to number 3": `navigate_to_list_number` hands the number to that list's own command, so it means exactly
what "navigate to engineer 3" would. Every numbered list, the builds and routes too, shares one "next page" and "previous page"
(`next_list_page`, `previous_list_page`): only one is on screen at a time, and that is the one turned.
