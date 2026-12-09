# FrameShift Command Integration: Build Plan

**Status:** plan, 2026-12-02. Nothing here is built yet. What is already built (page opening, announcements, HGE
search, ship-build parts, saved routes) is in [FrameShiftIntegration.md](FrameShiftIntegration.md).
**Target:** Elite Intel V2.0, FrameShift Command 2.0.0. Protocol `version: 1`, additive only.
**Starts after:** FrameShift's localization. Its maintainer finishes the Tactical HUD overlays, then localizes
FrameShift into the languages the game supports (stated 2026-12-02). The slices are built on top of that, so every
name FrameShift sends can be in the right language from the first build. See "Languages".
**Who builds it:** the integration is built on both sides by the Elite Intel side, which has the FrameShift
maintainer's permission and owns the integration code in both projects. The FrameShift maintainer works on the
Tactical HUD overlays now, and on Colonization after that. Nothing here changes those features, except slice 1,
which only flips the HUD's existing Enable switch.

## The goal

Let the user benefit from what they already did in FrameShift: the builds they planned, the engineers they unlocked,
the systems they saved. Two kinds of benefit:

- **Passive.** Elite Intel answers better or does more because FrameShift knows something it does not.
- **Interactive.** The user says something to Elite Intel, FrameShift supplies the plan, and Elite Intel does the
  flying part: route, reminder, overlay card, tick-off from the journal. The ship-build shopping list is the model.

## The slices

One integration at a time, each finished in both apps before the next starts: built, unit-tested on both sides, and
its routing checked with the diagnostic harness. A live test with the game and both apps running is done when it can
be, by the user or by a tester where it needs play the user cannot do quickly (a flight far out of the bubble, say).
The next slice does not wait for it (decided 2026-12-08). Each slice records whether it has been tested live.

| Slice | What the user gets | Size |
|---|---|---|
| 1 | Show and hide the FrameShift Tactical HUD by voice. **Built 2026-12-03** (EI `V2.0-frameshift-integration-hud`, FSC `2.0.0-elite-intel-integration-hud`), live test pending | S |
| 2 | Engineer a saved build: the engineers, the route, the short materials and trades, ticked off from the journal. **Built 2026-12-08** (EI `V2.0-frameshift-integration`, FSC `2.0.0-elite-intel-integration`), EN routing passed after a phrase fix, live test pending | L |
| 3 | Find an engineer for a fitted module, and fly there. **Built 2026-12-08** (EI `V2.0-frameshift-integration`, FSC `2.0.0-elite-intel-integration`), EN routing passed, live test pending | M |
| 4 | "Take me there" after a FrameShift market alert. **Built 2026-12-08** (same branches), routing diagnostic and live test pending | S |
| 5 | Powerplay saved targets: list and navigate. **Built 2026-12-08** (same branches), routing diagnostic and live test pending | S |
| 6 | Favourite systems and stations: list and navigate. **Shelved 2026-12-08**, see [Shelved](#shelved) | S |

Slice 2 is the big one. Engineering is the largest thing FrameShift knows and Elite Intel does not: Elite Intel's
`EngineerProgressSubscriber` is an empty stub. Slice 3 reuses slice 2's engineer data. Slices 4 to 6 stand alone and
can be reordered.

## Rules every slice keeps

These are what the built tools already follow.

1. **Elite Intel pulls.** It asks with a `tool_call` when the user or a journal event needs something. There is no
   state stream between the apps: each follows the journal on its own, so a mistake in one does not spread to the
   other. FrameShift sends only `announce` (its spoken lines, see [FrameShift sends an announcement](FrameShiftIntegration.md#frameshift-sends-an-announcement)) and, from
   slice 4, alert destinations.
2. **A tool exists only when FrameShift declares it** in `tools` at registration. Elite Intel offers the commands
   that use it only then, so a user with an older FrameShift, or none, is never offered them.
3. **Each answer names its `fid`.** Elite Intel refuses to act on another commander's data, as the build and route
   tools do.
4. **Lists are numbered on an overlay card and picked by number**, never by name: the names are the user's own text
   and the speech engine says them badly. While one numbered card is on screen, the other cards' "navigate to number"
   commands are not offered.
5. **Identifiers, not prose.** FrameShift answers with game symbols, system names and addresses, numbers and closed
   codes, plus display names where a card needs them. Elite Intel says the sentence in the user's language. A
   refusal's `message` is logged, never spoken.
6. **The prompt stays small.** Each command is offered only where it makes sense (a list is held, a card is on
   screen, the user is pledged). No parameter carries an enum longer than the HGE material list (16).
7. **What Elite Intel already does well stays Elite Intel's.** See "Left out".
8. **Names follow the language they are seen in.** See "Languages" below.

## Languages

FrameShift is English today. It will be localized into the languages the game client ships in: English, French,
German, Spanish, Russian and Brazilian Portuguese (the six `GameLanguage.CLIENT_LANGUAGES` knows). Elite Intel speaks
more: also Italian, Ukrainian and European Portuguese, which no game client ships in.

Two kinds of name cross the socket, and each follows the screen the user sees it on:

- **Names of game things** (modules, blueprints, experimental effects, materials, commodities) are in the **game
  client's language**, so a part on Elite Intel's card reads as it does on the outfitting screen. Every tool that
  answers such names takes a `language` argument: the client language Elite Intel reads from the journal header
  (`GameLanguage`), as `en`, `fr`, `de`, `es`, `ru` or `pt-BR`. FrameShift answers in it, or in English for a name
  it has no translation of. Absent (client language not yet known), FrameShift answers in English.
- **FrameShift's own words** (page and tab labels) are in **FrameShift's display language**, the one the user set in
  FrameShift, so "opened Materials" names the page as FrameShift shows it. FrameShift sends them as it shows them, and
  registers again when the user changes its language.

System, station and engineer names are proper nouns and never translated.

**Italian, Ukrainian, European Portuguese.** Handled as Elite Intel handles them now. The game client of such a user
runs in one of the six (Italian players usually English, Ukrainian players English or Russian), so names of game
things come in that client language, exactly as the names Elite Intel learns from the journal do (`NameColumns`).
Elite Intel speaks its own sentences in the user's language around them. FrameShift's labels are in whatever language
the user chose in FrameShift. Elite Intel translates nothing FrameShift sends.

**Values the model picks stay English.** An enum offered to the LLM (page ids, HGE materials) is not a display name:
the prompt is English, and the alias phrases match English values. Display names travel beside them.

**Retrofit of the built tools**, as the first piece of work once FrameShift's localization is in. FrameShift's side
**built 2026-12-08** (`2.0.0-elite-intel-integration`), Elite Intel's the same day (`V2.0-frameshift-integration`,
routing checked in German, see `FrameShiftOpenPageCommand.NAMED`); the protocol is in
[FrameShiftIntegration.md](FrameShiftIntegration.md#languages). Module names come from the game's own journal names
first, then EDDI's translations, then English (decided 2026-12-08: FrameShift had no module translations at all).

| Built tool | Change |
|---|---|
| `frameshift_open_page` | Labels arrive localized; nothing else changes. Check that a re-registration after a language change replaces the labels without a spoken "connected" (it is a re-registration, which is silent today). |
| `frameshift_find_hge` | `materials` stay English: they are the values the model picks. Add a display name per material for the HGE card's subtitle, in the client language. |
| `frameshift_build_parts` | Takes `language`. Part names on `BuildPartsCard` are then the client's, as the outfitting screen shows them. |
| `frameshift_list_builds`, routes | Names are the user's own text and proper nouns. No change. |

## How each slice is built

The same steps every time, in this order. The protocol is written first, so both sides build to one text.

**1. Protocol.** Write the slice's messages, validation limits and refusal codes into both contracts:
`docs/integration/FrameShiftIntegration.md` here and `docs/ELITE-INTEL.md` in FrameShift.

**2. FrameShift** (branch `2.0.0-ei-<topic>` off `2.0.0`, as `2.0.0-ei-routes` was):

- A voice adapter in `src/lib/<topic>-voice.ts`, as `ship-build-voice.ts` and `route-voice.ts` are: it reads the
  active game account, refuses with the shared codes (`simulated`, `not_ready`, `no_commander`), and answers in
  identifiers. Its logic is pure and tested beside it (`<topic>-voice.test.ts`).
- `src/lib/elite-intel.ts`: the tool name constant, the optional dependency in the client's `deps`, its entry in
  `tools()`, and the dispatch with strict argument checks (unknown keys are `invalid_arguments`).
- Wire the adapter in `src/components/EliteIntelIntegration.tsx`.
- Tests: `src/lib/elite-intel.test.ts`, `src/components/EliteIntelIntegration.test.tsx`,
  `tests/ui/elite-intel.spec.ts`, and the synthetic server `tests/elite-intel-server.mjs`.
- Data that only Rust holds gets a command in the matching `*_desktop.rs` and `npm run types`, never a hand-mirrored
  type (FrameShift's `ARCHITECTURE.md`, "Where a change goes").
- Gates: `npm run check`, `npm run lint`, `npm run format:check`, `npm test`, and `cargo fmt --check` and
  `cargo clippy --all-targets --all-features -- -D warnings` when Rust changed.

**3. Elite Intel** (branch `V2.0-<topic>` off `V2.0`):

- `FrameShiftLink`: the call, the reply parsing and its validation, the declared-tool check. Tests in
  `FrameShiftLinkTest`.
- The commands, `@RegisterCommand` under `commands/builtin`, offered only while the tool is declared, plus their
  aliases in every `ai_action_aliases*.properties` and their lines (`handler.frameshift.<topic>.*`) in every
  `responses*.properties`.
- A card, when the slice has one: a `HudObjectiveSource` registered in `HudFeed.defaultSources()`, with
  its labels localized and a test beside `ShipBuildsCardTest`.
- Journal tick-off, when the slice has one: a subscriber, as `BuildPartsPurchaseSubscriber` is.
- `./gradlew app:test`, the whole suite.

**4. Live test** with both apps running against the real game: every spoken path in the slice's table, including
FrameShift closed mid-call and a second game account.

**5. Close the slice:** mark its row here as built, with the date and both branches, and merge both branches.

---

## Slice 1. Show and hide the Tactical HUD

**Built 2026-12-03**, live test pending. The contract is in
[FrameShiftIntegration.md](FrameShiftIntegration.md#tactical-hud).

**The user says:** "turn off the FrameShift HUD", "turn on the FrameShift HUD".

For Elite Intel the choice is whether to use FrameShift's HUD at all, so the switch is FrameShift's **Enable Tactical
HUD** setting, not Emergency hide (decided 2026-12-03: Emergency hide is FrameShift's own panic key, a latch with no
use from Elite Intel's side). The whole HUD, never single cards: the user sets up the cards in FrameShift. Elite
Intel's own overlay and its show/hide commands stay as they are, independent of FrameShift.

**Protocol.** `{"name": "frameshift_tactical_hud"}`, `arguments: {"action": "hide" | "show"}`, answered
`{"enabled", "visible"}`. Refusals `not_ready`, `hud_failed`, `invalid_arguments`. No `fid`.

**FrameShift.** `src/lib/hud-voice.ts` saves the setting through `saveHudSettings`, as the settings page's switch
does; turning it on starts the renderer and clears a leftover Emergency hide.

**Elite Intel.** Two commands, `hide_frameshift_hud` and `show_frameshift_hud`, not one boolean: a boolean alias
needs the literal state in every phrase, and two commands reflex cleanly.

**Done when:** both phrases work in game, the FrameShift HUD settings page shows the same state, and FrameShift
closed means neither command is offered.

## Slice 2. Engineer a saved build

**Built 2026-12-08**, live test pending. EN routing diagnostic 2026-12-08: 11 of 12 on this slice's four
commands (one recall miss on "engineer build N"), the cards held by the harness's `@seed frameshift`. Its misses,
and three on the older shopping commands, were fixed with English phrases and re-run the same day: every miss passed
and 8 of 9 new phrasings did (one picked the command but asked for the build number). The plain module search
(`find_commodity`) still wins with the FrameShift cards up. The contract is in
[FrameShiftIntegration.md](FrameShiftIntegration.md#build-engineering); it supersedes the sketch below where they
differ. What changed while building it:

- `access` is the journal's own `EngineerProgress` set (`unlocked`, `acquainted`, `invited`, `known`, `barred`), plus
  `unknown` with no record: FrameShift never treats a missing record as locked. `rank` (the workshop grade unlocked)
  and `distance` were added, so Elite Intel picks the nearest unlocked engineer without coordinates of its own.
- Modules carry `journalSlot`, the slot as `EngineerCraft` names it, so a craft ticks off the right one of two alike
  modules. A craft counts only on the compared ship.
- `experimental` is sent only while it is still to apply; `fittedBlueprint` joined `fittedGrade`.
- Materials cost only the grades above the fitted one on the same blueprint, as the build plans its rolls.
- Trades never give up a material the plan needs, and never spend one source twice.
- FrameShift's engineer pick is `engineersFor` in `engineer-planner.ts`, now shared with `buildEngineerPlan`.
- The trader search (`find_trader_for_frameshift_engineering`) uses the plain trader search with the trades as its
  reminder; `close_build_engineering_list` was added for parity with the shopping list.

The original sketch:

The step after the shopping list. `frameshift_build_parts` already returns `engineeringOnly`: the fitted modules
that are the right base but not yet engineered as the build asks. Today Elite Intel only says the count.

**The user says:** "engineer build 2", "what engineering is left on this ship?".

FrameShift has the blueprint costs, each engineer's services and grades, their bases, and the user's access to each
from `EngineerProgress` (`buildEngineerPlan`, `materialPlan` and `planTrade` in `src/lib/engineer-planner.ts` and
`intelligence.ts`).

**Protocol.** Declared as `{"name": "frameshift_build_engineering"}`.

```json
{"tool": "frameshift_build_engineering", "arguments": {"buildId": "<build id>", "shipId": 12, "language": "de"}}
```

`shipId` is chosen as for `frameshift_build_parts`. The answer:

```json
{"fid": "F1234567",
 "build": {"id": "<build id>", "name": "Core mining", "hull": "anaconda"},
 "modules": [
   {"slot": "internal:0", "symbol": "Int_Hyperdrive_Size5_Class5", "name": "Frameshift-Antrieb",
    "blueprint": "FSD_LongRange", "blueprintName": "Erhöhte Reichweite", "grade": 5,
    "experimental": "special_fsd_heavy", "experimentalName": "Massenmanager", "fittedGrade": 3,
    "engineer": {"name": "Felicity Farseer", "system": "Deciat", "address": "6681123623626", "station": "Farseer Inc",
                 "access": "unlocked", "maxGrade": 5}}],
 "materials": [
   {"symbol": "dataminedwake", "name": "Datamined Wake Exceptions", "category": "encoded", "grade": 5,
    "required": 9, "owned": 4, "missing": 5}],
 "trades": [
   {"from": "unknownenergysource", "give": 18, "to": "dataminedwake", "get": 3}]}
```

- A module already engineered as asked is left out. `fittedGrade` is what is fitted now, absent when none.
- `blueprint` and `experimental` are the game's symbols, as `EngineerCraft` writes them, so Elite Intel can match the
  journal. The `*name` fields are display names in `language` (see "Languages"). The example's German names are
  illustrative; FrameShift's translations decide them.
- `access` is a closed set: `unlocked`, `invited`, `known`, `locked`, `barred`. `engineer` is absent when no engineer
  FrameShift knows of can do that grade. `address` is a string of digits.
- `materials` is the shortfall across every module, with what the user holds now. `trades` are the suggested trades
  at a material trader from what the user holds in surplus.
- Refusals: the build-parts codes (`unknown_build`, `unknown_ship`, `hull_mismatch`, `loadout_unknown`,
  `build_needs_review`, ...).
- Limits Elite Intel keeps: at most 64 modules, 64 materials, 16 trades. Symbols of letters, digits and `_`.

**FrameShift.** `src/lib/engineering-voice.ts` builds the answer from the saved build and the active game account with
the planner's existing functions. It reads, it changes nothing: no goal is created, no pin is set. It opens the
Engineering Planner tab while it answers, as the build tools open Saved Builds.

**Elite Intel.**

- `engineer_frameshift_build` (by number, while a builds list is held, as `get_parts_for_frameshift_build` is) and
  `get_frameshift_engineering_for_current_ship` (the build of the ship being flown, chosen the way the parts command
  chooses it).
- A spoken summary: how many modules, how many engineers, the first stop, how many materials are short, and that an
  engineer is locked when one is.
- `BuildEngineeringCard`: a row per engineer stop with its modules and grades, then the short materials and the
  trades. Shown while the route ends at an engineer's system or the ship is in one, as `BuildPartsCard` is.
- The route to the nearest unlocked engineer with work, and an arrival reminder naming the blueprints.
- "Trade for the wake exceptions": the nearest trader of the right kind (the existing trader searches), with the
  trade in the arrival reminder.
- Tick-off: `EngineerCraft` names the module, blueprint and level. `EngineerCraftEventSubscriber` already reads it,
  today only to subtract the materials spent. A module reaching its grade leaves the card, without a word.
- Module, blueprint and material names on the card are FrameShift's, in the game client's language (rule 8).

| outcome | the user hears |
|---|---|
| plan found | the summary above |
| nothing left to engineer | `nothingLeft` |
| no engineer can do a module | it is named, with the grade |
| a stop's engineer is locked | that the engineer must be unlocked, and that FrameShift's unlock tree shows how |
| FrameShift's `fid` is not the game's | the existing different-commander line |
| build-parts refusals | the existing build-parts lines |

**Done when:** a real build with two engineers plots to the first, the card shows both, crafting at the first ticks
its modules off, and the materials list matches FrameShift's Engineering Planner.

## Slice 3. Find an engineer for a module

**Built 2026-12-08**, live test pending. EN routing diagnostic 2026-12-08: every command passed, the find command
with the right module and grade, after one phrase fix ("scroll engineers down"). A bare "next page" then belonged
to the bookmark list alone; since 2026-12-08 one "next page" and "previous page" turn whichever numbered list is on
screen (`next_list_page`, `previous_list_page` replaced the twelve per-list page commands). The
contract is in [FrameShiftIntegration.md](FrameShiftIntegration.md#find-an-engineer) and FrameShift's `docs/ELITE-INTEL.md`.
What changed while building it:

- **Engineers by module kind, not blueprint.** FrameShift lists the ship engineers whose services include the
  module's kind at the grade or above (`engineersOffering`, beside slice 2's `engineersFor`), as the game's own
  engineer list reads. A `blueprint` argument can be added later without breaking anything.
- **The answer names the module** (`module.symbol`, `module.name` in the client language), so the card and the
  speech use the game client's word for it.
- **`not_engineerable`** joins `unknown_module`: a module no engineer works on at all (a Guardian FSD Booster) is
  said plainly instead of an empty list.
- **Fitted modules only.** Elite Intel matches the module named against the ship's modules (`FittedModuleMatch`:
  short forms, word by word, then the localized module catalogue; best coverage wins, "shields" is the shield
  generator). A module not fitted is said to be not fitted.
- **One engineer is flown to at once**, as sketched. "Navigate to engineer N" sets a reminder at the engineer's base
  naming the module and grade, and a locked engineer is said to be locked.
- **The numbered cards step aside for each other:** bookmark, HGE and engineer "navigate to N" are offered only while
  no other numbered card is on screen.

The original sketch:

**The user says:** "who can engineer my FSD to grade 5?", "nearest engineer for my shields".

FrameShift's catalog has 87 engineering module groups, far too many for a parameter's enum. So Elite Intel names the
module the way the game does: it resolves "my FSD" against the ship's fitted modules (it has the loadout and its
module catalogue) and sends the game symbol. FrameShift already maps a symbol to its group for build parts.

**Protocol.** Declared as `{"name": "frameshift_find_engineer"}`.

```json
{"tool": "frameshift_find_engineer", "arguments": {"symbol": "Int_Hyperdrive_Size5_Class5", "grade": 5, "language": "de"}}
```

`grade` is optional. The answer: `{"fid", "engineers": [...]}`, each with the `engineer` fields of slice 2 plus
`distance` in light years, unlocked first, then nearest. At most 12. Refusal `unknown_module`.

**FrameShift.** Added to `engineering-voice.ts`, from the same engineer data as slice 2.

**Elite Intel.** `find_frameshift_engineer` (`symbol` from the fitted module the user named, `grade` optional), a
numbered card (`EngineersCard`) with its page and close commands, and `navigate_to_engineer` by number, which plots
the route and sets the reminder. A single answer plots straight away. A locked engineer is said to be locked, and
"open the unlock tree in FrameShift" already opens the page that says how to unlock it.

**Done when:** "who can engineer my FSD" lists the engineers in FrameShift's order, and picking one plots to it.

## Slice 4. "Take me there" after a market alert

**Built 2026-12-08**, routing diagnostic and live test pending. The contract is in
[FrameShiftIntegration.md](FrameShiftIntegration.md#take-me-there) and FrameShift's `docs/ELITE-INTEL.md`. What
changed while building it:

- **Market alerts are not spoken.** The sketch below assumed they were. FrameShift shows a market alert only as a
  pop-up in its own window (Market Alerts on), never by voice or on the overlay, so that pop-up is what sends the
  destination. Speaking it in Elite Intel's voice would be a change to FrameShift's alerts, left out as the sketch
  says.
- **Market rows had no address.** FrameShift's Rust market search now keeps it, as a string: Spansh's
  `system_id64`, and EDData's `systemAddress` (that field name is assumed, not yet checked against a live EDData
  answer; a row without it sends nothing, so a wrong name only means EDData alerts send no destination).
- **"Not in that system" by name too**, before the journal has given an address, on both sides.
- **Plotting forgets the destination**, so "take me there" is not held for the rest of the two minutes once
  answered. The two minutes outlive a disconnection.
- **The diagnostics `@seed frameshift` holds one** (Diaguandri), for routing runs.

The original sketch:

A FrameShift market alert names a station in another system. The user hears or sees it and wants to go.

The game navigates only to a star system. Once the ship is in that system, the user picks the station as FSD target
on the left panel themselves. So "take me there" plots a route to the alert's system, and is offered only when the
ship is not already in it.

FrameShift's alerts are spoken as before, when the user turned them on there: in Elite Intel's voice while it is
connected, in FrameShift's otherwise. This slice does not change that. It only tells Elite Intel where the last
alert pointed. Most of FrameShift's other notices are about the
current system, so market alerts are what this is for. Any other notice that names a different system can use it.

**Protocol.** A new message from FrameShift, not spoken, no reply:

```json
{"version": 1, "type": "alert_destination", "source": "frameshift-command", "fid": "F1234567",
 "system": "Diaguandri", "address": "670417429889"}
```

Sent when FrameShift delivers an alert in any place the user sees or hears it (app, game overlay, voice) and the
alert names a system other than the current one. Both `system` and `address` are required. Elite Intel ignores the
message from an unregistered connection, for another game account, or with a system name that breaks the HGE
candidates' rules.

**FrameShift.** First check that market alert rows carry the system's address (Spansh's `system_id64`). If they do
not, keep it from the search result. Then send from the market-alert check (`checkMarketAlert` in
`src/components/MarketAlerts.tsx`), through a sender on the client.

**Elite Intel.** `FrameShiftLink` keeps the last destination for two minutes. While it holds one and the ship is not
in that system (by address), `navigate_to_frameshift_destination` ("take me there", "plot it") is offered, and plots
the route. No station reminder: nothing in Elite Intel can steer the user to the station inside the system.

**Done when:** a market alert in FrameShift, then "take me there", plots to its system. In that system, the command
is not offered.

## Slice 5. Powerplay saved targets

**Built 2026-12-08**, routing diagnostic and live test pending. The contract is in
[FrameShiftIntegration.md](FrameShiftIntegration.md#powerplay-targets) and FrameShift's `docs/ELITE-INTEL.md`. What
changed while building it:

- **Not the page's order.** The Targets view applies the user's filters (a name search, power, state, freshness) and
  sorts from its own reference system, so it can hide saved targets and its order moves with its settings. The tool
  sends every saved target, highest priority first, then nearest to the user, then by name. The Done-when below is
  met as "the same targets", not "the same order".
- **The answer carries `count` and `distance`.** `count` says how many FrameShift keeps when over 50, and Elite
  Intel says so. The system's power and state were left out: Elite Intel shows neither.
- **The address is the target's id.** FrameShift keys a saved target by the system's address, so `address` is null
  only for an odd one saved without; Elite Intel then checks "already there" by name.
- **Navigating plots only**, with no reminder: a target is a system, with nothing to do at a port.
- **`NumberedCards`** now decides which numbered list owns "navigate to number N" for all four lists, instead of each
  command naming the others.
- **The diagnostics `@seed powerplay`** puts a target list on screen. Showing the list needs the user pledged,
  which no seed changes.

The original sketch:

FrameShift's Powerplay page keeps up to 200 saved target systems, each with a priority and a note
(`powerplay-workspace.ts`). Elite Intel knows the pledge and finds power conflict zones, but keeps no target list.

**Protocol.** `frameshift_list_power_targets`, no arguments. The answer: `{"fid", "targets": [...]}` in the order its
page shows them, each `system`, `address`, `priority` and `type` (closed sets). The note is the user's own text and is
not sent. At most 50.

**Elite Intel.** `show_frameshift_power_targets`, a numbered card with its page and close commands, and
`navigate_to_power_target` by number. Offered only while the user is pledged.

**Done when:** the list matches FrameShift's Targets view, and a number plots to it.

## Slice 6. Favourite systems and stations

**Shelved 2026-12-08, not built.** Why is in [Shelved](#shelved). The sketch is kept for when it is taken up.

FrameShift keeps favourite systems and stations (`favoriteSystems`, `favoriteStations` in `src/lib/store.ts`). Elite
Intel has its own location bookmarks, but those are bodies and surface points marked by voice. FrameShift's are what
the user starred while planning.

**Protocol.** `frameshift_list_favourites`, no arguments. The answer: `{"fid", "favourites": [...]}`, each a `system`
with its `address`, and a `station` when it is a station. Check first that FrameShift keeps the address with a
favourite. If it keeps names only, Elite Intel plots by name, as it does for a navigation by place name.

**Elite Intel.** `show_frameshift_favourites`, a numbered card with its page and close commands, and
`navigate_to_frameshift_favourite` by number.

**Done when:** the list matches FrameShift's favourites, and a number plots to it.

---

## Shelved

| Idea | Why it waits |
|---|---|
| Exobiology predictions | Later. Elite Intel's biome analysis is often off the mark, and FrameShift has a condition table of 91 species checked against OD Explorer's prediction code. When we take it up: score Elite Intel, FrameShift's table and OD Explorer's conditions against real scans in the journal archive, then decide between asking FrameShift when coupled and a table of Elite Intel's own for stand-alone use. OD Explorer is a desktop app (WarmedxMints/OD-Explorer), not a service, so stand-alone means our own table: check its licence first. |
| FrameShift's material sites, with surface coordinates | Elite Intel could fly to a site and guide the SRV to it, but FrameShift ships 10 sites, and whether users record their own is unknown: the project is about three months old, has no telemetry and few users yet. Its 2.0 release is promoted on our YouTube channel. Revisit when there are users to ask. Material trades are not shelved: they are in slice 2. |
| Market alerts the user notices while playing | Not part of this integration. FrameShift shows a market alert only as a pop-up in its own window, so a user in the game knows of it only if that window is in view, and "take me there" (slice 4) is only as useful as that. A pop-up that raises FrameShift's window would take focus from the game, which is unacceptable for anyone not running FrameShift on a second screen; speaking the alert in the ship's voice is the likely way, and it is a change to FrameShift's alerts, not to the protocol. |
| Favourite systems and stations (slice 6) | FrameShift's favourites are too thin to list. A favourite system is a name only, with no address, starred on the panel of the system the user is in. A favourite station is stored as `System:MarketID`, without its name when it has a market id, starred only while docked there. FrameShift never lists them: the stars are toggles in two places, with no favourites page. They are in FrameShift's app-wide settings, so every game account shares them. And a separate "favourites" list would compete with Elite Intel's "show my bookmarks", "navigate to bookmark N" and the bookmark list's bare "next page". Revisit if FrameShift gets a favourites list that keeps addresses and station names; then weigh merging them into the bookmark list, with no new phrases, against a list of their own. |
| Checking EDData's system address | FrameShift's second market source (`api.eddata.dev`, since FrameShift's 2026-10-16 commodity providers) is unknown to us: what it is and how accurate it is. Slice 4 reads a `systemAddress` field from it by an assumed name. A row without one sends no destination, so the worst case is that EDData alerts never offer "take me there". Check a live EDData answer, or drop the read and keep Spansh's `system_id64` only. |

## Left out, and why

| FrameShift has | Why we leave it |
|---|---|
| Commodity market search, trade routes | Elite Intel has its own, with the trade profile and first-hand market data. Two answers would disagree. |
| Mining hotspots and live mining | Elite Intel has mining site search, targets and prospector announcements. |
| Combat sessions, bounties | Elite Intel already counts bounties. |
| Missions and the destination planner | Elite Intel tracks missions and navigates to their targets. |
| Fleet carrier status and jump countdown | Elite Intel tracks the carrier and its route. The countdown is FrameShift's overlay. |
| Exploration value estimates, route EDSM coverage | Elite Intel has its own estimates. The coverage colours are a screen feature, not something to say. |
| AI Search | A second LLM behind the first. |
| Material favourites (watchlist) | Too thin to act on alone. Slice 2 covers the materials that matter. |
| A state stream for VEGA's memory facts | Rule 1. A fact source that waited for FrameShift on every turn would slow each answer. If a FrameShift fact proves worth it (the tracked route's progress, say), it pays for its slot by cutting another (`MergedFactCandidates`, 6 facts). |
